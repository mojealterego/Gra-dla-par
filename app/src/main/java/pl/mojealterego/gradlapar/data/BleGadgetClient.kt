package pl.mojealterego.gradlapar.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import pl.mojealterego.gradlapar.domain.BleCommand
import pl.mojealterego.gradlapar.domain.BleDeviceInfo
import pl.mojealterego.gradlapar.domain.BleError
import pl.mojealterego.gradlapar.domain.BleGadgetLogic
import pl.mojealterego.gradlapar.domain.GadgetPattern
import pl.mojealterego.gradlapar.domain.GadgetTransport
import java.util.UUID

// Punkt 119 AAA: klient BLE gadżetów (Android). Skanowanie BluetoothLeScanner,
// połączenie GATT, generyczny transport zgodny z GadgetTransport: zapis
// payloadu BleGadgetLogic na pierwszą zapisywalną charakterystykę spoza usług
// standardowych (GAP/GATT/Device Information/Battery). BEZ protokołów
// własnościowych producentów — żadnego reverse-engineeringu; urządzenie,
// które nie akceptuje generycznego zapisu, po prostu nie zadziała i panel
// pokaże błąd. Decyzje (limit właściciela, zgoda, STOP, wygaśnięcie) zapada
// wyłącznie BleGadgetLogic/GadgetControl; klient tylko wykonuje komendy.
// Uprawnienia runtime proszone wyłącznie po akcji użytkownika w panelu.
// WYMAGA TESTU NA PRAWDZIWYM SPRZĘCIE (różne stosy BLE producentów telefonów).

class BleGadgetClient(
    private val context: Context,
    private val ownerId: String = "owner",
    private val onLogicChanged: (BleGadgetLogic) -> Unit
) : GadgetTransport {

    @Volatile var logic: BleGadgetLogic = BleGadgetLogic()
        private set

    private val handler = Handler(Looper.getMainLooper())
    private var gatt: BluetoothGatt? = null
    private var writable: BluetoothGattCharacteristic? = null
    private var scanning = false

    private val adapter: BluetoothAdapter?
        get() = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    val bluetoothAvailable: Boolean get() = adapter != null
    val bluetoothEnabled: Boolean get() = adapter?.isEnabled == true

    private fun update(next: BleGadgetLogic) {
        logic = next
        handler.post { onLogicChanged(next) }
    }

    fun hasPermissions(): Boolean =
        BleGadgetLogic.requiredPermissions(Build.VERSION.SDK_INT).all {
            context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
        }

    // --- Skanowanie (tylko po akcji użytkownika i przyznanych uprawnieniach).
    @SuppressLint("MissingPermission")
    fun startScan() {
        val scanner = adapter?.bluetoothLeScanner
        if (adapter?.isEnabled != true || scanner == null) {
            update(logic.onError(BleError.BLUETOOTH_OFF)); return
        }
        if (!hasPermissions()) { update(logic.onError(BleError.PERMISSION_DENIED)); return }
        update(logic.startScan())
        scanning = true
        try {
            scanner.startScan(null,
                ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                scanCallback)
        } catch (e: SecurityException) {
            scanning = false; update(logic.onError(BleError.PERMISSION_DENIED)); return
        }
        handler.postDelayed({ stopScan() }, SCAN_TIMEOUT_MS)
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!scanning) return
        scanning = false
        try { adapter?.bluetoothLeScanner?.stopScan(scanCallback) }
        catch (e: SecurityException) { /* uprawnienie cofnięte w trakcie — skan i tak martwy */ }
        update(logic.stopScan())
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val name = try { result.device.name ?: "" } catch (e: SecurityException) { "" }
            update(logic.onDeviceFound(
                BleDeviceInfo(result.device.address, name, result.rssi)))
        }
        override fun onScanFailed(errorCode: Int) {
            scanning = false; update(logic.onScanFailed())
        }
    }

    // --- Połączenie GATT / parowanie.
    @SuppressLint("MissingPermission")
    fun connect(deviceId: String) {
        stopScan()
        val device: BluetoothDevice? = try { adapter?.getRemoteDevice(deviceId) }
            catch (e: IllegalArgumentException) { null }
        if (device == null) { update(logic.onError(BleError.CONNECT_FAILED)); return }
        if (!hasPermissions()) { update(logic.onError(BleError.PERMISSION_DENIED)); return }
        update(logic.connect(deviceId))
        try {
            gatt = device.connectGatt(context, false, gattCallback,
                BluetoothDevice.TRANSPORT_LE)
        } catch (e: SecurityException) {
            update(logic.onError(BleError.PERMISSION_DENIED))
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            when {
                newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS -> {
                    update(logic.onGattConnected())
                    try { g.discoverServices() }
                    catch (e: SecurityException) { update(logic.onError(BleError.PERMISSION_DENIED)) }
                }
                newState == BluetoothProfile.STATE_DISCONNECTED -> {
                    writable = null
                    update(logic.onDisconnected())
                    try { g.close() } catch (e: SecurityException) { }
                    if (gatt === g) gatt = null
                }
                status != BluetoothGatt.GATT_SUCCESS ->
                    update(logic.onError(BleError.CONNECT_FAILED))
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            writable = if (status == BluetoothGatt.GATT_SUCCESS)
                findGenericWritable(g) else null
            update(logic.onServicesDiscovered(
                writable != null, ownerId, System.currentTimeMillis()))
            if (writable == null) disconnect()
        }
    }

    /** Pierwsza zapisywalna charakterystyka spoza usług standardowych Bluetooth SIG. */
    private fun findGenericWritable(g: BluetoothGatt): BluetoothGattCharacteristic? {
        for (service in g.services) {
            if (service.uuid in STANDARD_SERVICES) continue
            for (ch in service.characteristics) {
                val p = ch.properties
                if (p and BluetoothGattCharacteristic.PROPERTY_WRITE != 0 ||
                    p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) return ch
            }
        }
        return null
    }

    // --- GadgetTransport: zapis ograniczony wcześniej przez logikę domenową.
    override fun send(deviceId: String, intensityPercent: Int, pattern: GadgetPattern) {
        if (deviceId != logic.connectedDeviceId) return
        writePayload(BleGadgetLogic.encodeIntensityPayload(
            intensityPercent.coerceIn(0, logic.session.ownerLimit), pattern))
    }

    /** STOP lokalny natychmiastowy: zapis bez kolejki, niezależnie od zgody. */
    override fun stop(deviceId: String) {
        writePayload(BleGadgetLogic.encodeStopPayload())
    }

    @SuppressLint("MissingPermission", "Deprecated")
    private fun writePayload(payload: ByteArray) {
        val g = gatt ?: return
        val ch = writable ?: return
        val writeType = if (ch.properties and
                BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0)
            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        else BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(ch, payload, writeType)
            } else {
                ch.writeType = writeType
                ch.value = payload
                g.writeCharacteristic(ch)
            }
        } catch (e: SecurityException) {
            update(logic.onError(BleError.PERMISSION_DENIED))
        }
    }

    // --- Komendy z logiki domenowej (panel / zegar zgody).
    fun execute(command: BleCommand) {
        when (command) {
            is BleCommand.WriteIntensity ->
                send(command.deviceId, command.intensityPercent, command.pattern)
            is BleCommand.WriteStop -> stop(command.deviceId)
            is BleCommand.Disconnect -> disconnect()
        }
    }

    fun requestIntensity(controllerId: String, requestedPercent: Int,
                         pattern: GadgetPattern) {
        val (next, command) = logic.requestIntensity(
            controllerId, requestedPercent, pattern, System.currentTimeMillis())
        update(next)
        command?.let { execute(it) }
    }

    fun stopLocal(actorId: String) {
        val (next, command) = logic.stopLocal(actorId, System.currentTimeMillis())
        update(next)
        command?.let { execute(it) }
    }

    fun grantConsent(controllers: Set<String>, maxIntensity: Int, durationMillis: Long) {
        val now = System.currentTimeMillis()
        update(logic.grantConsent(ownerId, controllers, maxIntensity, now + durationMillis, now))
    }

    fun revokeConsent() {
        val (next, command) = logic.revokeConsent(ownerId, System.currentTimeMillis())
        update(next)
        command?.let { execute(it) }
    }

    /** Wołane co sekundę z panelu: wygaśnięcie zgody = stop + rozłączenie. */
    fun tick() {
        val (next, commands) = logic.tick(System.currentTimeMillis())
        if (commands.isNotEmpty() || next != logic) {
            update(next)
            commands.forEach { execute(it) }
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        // Najpierw stop (jeśli się da), potem rozłącz i zamknij GATT.
        writePayload(BleGadgetLogic.encodeStopPayload())
        try { gatt?.disconnect() } catch (e: SecurityException) { }
        try { gatt?.close() } catch (e: SecurityException) { }
        gatt = null; writable = null
        if (logic.isConnected) update(logic.onDisconnected())
    }

    fun close() { stopScan(); disconnect() }

    companion object {
        const val SCAN_TIMEOUT_MS = 15_000L
        // Usługi standardowe SIG pomijane przy szukaniu charakterystyki generycznej:
        // GAP, GATT, Device Information, Battery.
        private val STANDARD_SERVICES = setOf(
            UUID.fromString("00001800-0000-1000-8000-00805f9b34fb"),
            UUID.fromString("00001801-0000-1000-8000-00805f9b34fb"),
            UUID.fromString("0000180a-0000-1000-8000-00805f9b34fb"),
            UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb"))
    }
}
