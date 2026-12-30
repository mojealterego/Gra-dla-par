package pl.mojealterego.gradlapar.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.mojealterego.gradlapar.data.BleGadgetClient
import pl.mojealterego.gradlapar.domain.BleConnectionState
import pl.mojealterego.gradlapar.domain.BleError
import pl.mojealterego.gradlapar.domain.BleGadgetLogic
import pl.mojealterego.gradlapar.domain.GadgetPattern
import pl.mojealterego.gradlapar.domain.PrestigeDesign

// Punkt 119 AAA: panel Prestige gadżetu BLE — skanowanie, lista urządzeń,
// parowanie, limit właściciela, zgoda z wygaśnięciem, STOP zawsze widoczny.
// Stringi PL/EN lokalne (PanelText/GameStringsCatalog to wspólny plik
// edytowany równolegle przez inne punkty — świadomie go nie ruszamy).
// Uprawnienia runtime proszone TYLKO po kliknięciu „Skanuj".
// Podpięcie w GameScreen: item { BleGadgetPanel(language) } — jedna linijka,
// zastępuje/uzupełnia demo GadgetPanel (linia ~447).

private data class BleStrings(
    val title: String, val show: String, val hide: String, val intro: String,
    val scan: String, val scanning: String, val connect: String,
    val disconnect: String, val noDevices: String, val unnamed: String,
    val limit: String, val intensity: String, val apply: String,
    val consent: String, val consentOn: String, val consentOff: String,
    val grant: String, val revoke: String, val stopped: String,
    val state: String, val minutes: String, val permissionDenied: String,
    val bluetoothOff: String, val noWritable: String, val connectFailed: String,
    val scanFailed: String, val consentExpired: String, val hardwareNote: String
)

private fun bleStrings(language: AppLanguage): BleStrings = when (language) {
    AppLanguage.PL -> BleStrings(
        title = "GADŻET BLE", show = "Pokaż", hide = "Ukryj",
        intro = "Połącz własny gadżet Bluetooth. Właściciel ustawia limit i czas zgody; " +
            "STOP działa zawsze, od razu, na tym telefonie. Po wygaśnięciu zgody " +
            "gadżet sam się rozłącza.",
        scan = "Skanuj urządzenia", scanning = "Skanowanie… (15 s)",
        connect = "Połącz", disconnect = "Rozłącz",
        noDevices = "Nie znaleziono urządzeń. Włącz gadżet i spróbuj ponownie.",
        unnamed = "Urządzenie bez nazwy",
        limit = "Limit właściciela: ", intensity = "Intensywność (partner): ",
        apply = "Zastosuj intensywność",
        consent = "Zgoda właściciela", consentOn = "aktywna, pozostało ok. ",
        consentOff = "brak aktywnej zgody",
        grant = "Udziel zgody partnerowi", revoke = "Cofnij zgodę",
        stopped = "Zatrzymano. Ponowny start wymaga nowej zgody właściciela.",
        state = "Stan: ", minutes = " min",
        permissionDenied = "Brak uprawnień Bluetooth — bez nich skanowanie jest niemożliwe.",
        bluetoothOff = "Bluetooth jest wyłączony. Włącz go w ustawieniach telefonu.",
        noWritable = "Urządzenie nie udostępnia generycznej charakterystyki zapisu — " +
            "ten gadżet nie jest obsługiwany (bez protokołów producentów).",
        connectFailed = "Połączenie nie powiodło się. Spróbuj ponownie bliżej gadżetu.",
        scanFailed = "Skanowanie nie powiodło się.",
        consentExpired = "Zgoda wygasła — gadżet zatrzymany i rozłączony.",
        hardwareNote = "Obsługa zależy od gadżetu; wymaga testu na prawdziwym sprzęcie.")
    AppLanguage.EN -> BleStrings(
        title = "BLE GADGET", show = "Show", hide = "Hide",
        intro = "Connect your own Bluetooth gadget. The owner sets the limit and consent " +
            "time; STOP always works, immediately, on this phone. When consent expires " +
            "the gadget disconnects by itself.",
        scan = "Scan for devices", scanning = "Scanning… (15 s)",
        connect = "Connect", disconnect = "Disconnect",
        noDevices = "No devices found. Switch the gadget on and try again.",
        unnamed = "Unnamed device",
        limit = "Owner limit: ", intensity = "Intensity (partner): ",
        apply = "Apply intensity",
        consent = "Owner consent", consentOn = "active, about ",
        consentOff = "no active consent",
        grant = "Grant consent to partner", revoke = "Revoke consent",
        stopped = "Stopped. Restarting requires fresh owner consent.",
        state = "State: ", minutes = " min left",
        permissionDenied = "Bluetooth permission missing — scanning is impossible without it.",
        bluetoothOff = "Bluetooth is off. Turn it on in phone settings.",
        noWritable = "The device exposes no generic writable characteristic — " +
            "this gadget is not supported (no vendor protocols).",
        connectFailed = "Connection failed. Try again closer to the gadget.",
        scanFailed = "Scanning failed.",
        consentExpired = "Consent expired — gadget stopped and disconnected.",
        hardwareNote = "Support depends on the gadget; real-hardware testing required.")
}

@Composable
fun BleGadgetPanel(language: AppLanguage) {
    val s = bleStrings(language)
    val context = LocalContext.current
    var show by remember { mutableStateOf(false) }
    var logic by remember { mutableStateOf(BleGadgetLogic()) }
    var limit by remember { mutableStateOf(50f) }
    var requested by remember { mutableStateOf(0f) }
    var consentMinutes by remember { mutableStateOf(15) }
    val client = remember { BleGadgetClient(context) { logic = it } }

    DisposableEffect(Unit) { onDispose { client.close() } }

    // Zegar zgody: wygaśnięcie = stop + rozłączenie (logika domenowa).
    LaunchedEffect(show) {
        while (show) { client.tick(); delay(1000) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.all { it }) client.startScan()
        else logic = logic.onError(BleError.PERMISSION_DENIED)
    }

    val gold = Color(PrestigeDesign.GOLD)
    val ivory = Color(PrestigeDesign.IVORY)
    val rose = Color(PrestigeDesign.ROSE_PEARL)

    Column(
        modifier = Modifier.fillMaxWidth()
            // Punkt 129: tokeny Prestige zamiast hard-coded 16 dp/1 dp.
            .background(Color(PrestigeDesign.SURFACE),
                RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp))
            .border(PrestigeDesign.HAIRLINE_DP.dp, Color(PrestigeDesign.DIVIDER),
                RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp))
            .padding(PrestigeDesign.PANEL_PADDING_DP.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(s.title, color = gold, fontWeight = FontWeight.Bold,
                letterSpacing = PrestigeDesign.TRACKING_HEADLINE_SP.sp,
                modifier = Modifier.semantics { heading() })
            TextButton(onClick = { show = !show }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (show) s.hide else s.show, color = gold)
            }
        }
        if (!show) return@Column

        Text(s.intro, color = rose, fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
        // Punkt 129: stan po polsku/angielsku, nie nazwa enuma; liveRegion.
        Text(s.state + bleStateLabel(logic.state, language), color = ivory,
            fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        logic.error?.let { err ->
            Text(when (err) {
                BleError.PERMISSION_DENIED -> s.permissionDenied
                BleError.BLUETOOTH_OFF -> s.bluetoothOff
                BleError.NO_WRITABLE_CHARACTERISTIC -> s.noWritable
                BleError.CONNECT_FAILED -> s.connectFailed
                BleError.SCAN_FAILED -> s.scanFailed
                BleError.CONSENT_EXPIRED -> s.consentExpired
            }, color = Color(PrestigeDesign.DANGER), fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
        }

        val scanning = logic.state == BleConnectionState.SCANNING
        Button(
            onClick = {
                // Uprawnienia tylko po akcji użytkownika.
                if (client.hasPermissions()) client.startScan()
                else permissionLauncher.launch(
                    BleGadgetLogic.requiredPermissions(Build.VERSION.SDK_INT).toTypedArray())
            },
            enabled = !scanning && !logic.isConnected,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text(if (scanning) s.scanning else s.scan) }

        if (logic.foundDevices.isEmpty() && !scanning && !logic.isConnected)
            Text(s.noDevices, color = ivory, fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
        logic.foundDevices.forEach { device ->
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text((device.name.ifBlank { s.unnamed }) + "  ·  " + device.rssi + " dBm",
                    color = ivory, fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
                OutlinedButton(onClick = { client.connect(device.deviceId) },
                    modifier = Modifier.heightIn(min = 48.dp)) { Text(s.connect) }
            }
        }

        if (logic.isConnected) {
            OutlinedButton(onClick = { client.disconnect() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(s.disconnect)
            }

            Text(s.limit + limit.toInt() + "%", color = gold,
                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp, fontWeight = FontWeight.Bold)
            Slider(value = limit, onValueChange = { limit = it }, valueRange = 0f..100f,
                modifier = Modifier.semantics {
                    contentDescription = s.limit
                    stateDescription = limit.toInt().toString() + "%"
                })

            val now = System.currentTimeMillis()
            val consentActive = logic.session.consentActive(now)
            Text(s.consent + ": " + if (consentActive)
                s.consentOn + ((logic.session.consentExpiresAtMillis - now) / 60000 + 1) + s.minutes
                else s.consentOff, color = ivory, fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(15, 30, 60).forEach { mins ->
                    FilterChip(selected = consentMinutes == mins,
                        onClick = { consentMinutes = mins },
                        label = { Text("$mins" + s.minutes) },
                        modifier = Modifier.heightIn(min = 48.dp))
                }
            }
            Button(onClick = {
                    client.grantConsent(setOf("partner"), limit.toInt(),
                        consentMinutes * 60_000L)
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(s.grant) }
            OutlinedButton(onClick = { client.revokeConsent() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(s.revoke) }

            Text(s.intensity + logic.session.intensityPercent + "% (" +
                requested.toInt() + "%)", color = ivory, fontSize = PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp)
            Slider(value = requested, onValueChange = { requested = it },
                valueRange = 0f..100f,
                modifier = Modifier.semantics {
                    contentDescription = s.intensity
                    stateDescription = requested.toInt().toString() + "%"
                })
            Button(onClick = {
                    client.requestIntensity("partner", requested.toInt(), GadgetPattern.PULSE)
                },
                enabled = consentActive,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(s.apply) }
        }

        // STOP: zawsze widoczny i aktywny (punkt 129: wcześniej wyłączony
        // bez połączenia, wbrew opisowi „STOP działa zawsze"; stopLocal
        // bez połączenia jest bezpieczny — domena wymusza stopped).
        Button(onClick = { client.stopLocal("owner") },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(PrestigeDesign.DANGER),
                contentColor = Color(PrestigeDesign.ON_GOLD)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text("⛔ STOP", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        if (logic.session.stopped) Text(s.stopped, color = rose, fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
        Text(s.hardwareNote, color = Color(PrestigeDesign.TEXT_FAINT), fontSize = PrestigeDesign.TYPE_OVERLINE_SP.sp)
    }
}

/** Punkt 129: etykieta stanu BLE w języku UI (nie nazwa enuma). */
private fun bleStateLabel(state: BleConnectionState, language: AppLanguage): String =
    when (language) {
        AppLanguage.PL -> when (state) {
            BleConnectionState.IDLE -> "gotowy"
            BleConnectionState.SCANNING -> "skanowanie"
            BleConnectionState.CONNECTING -> "łączenie"
            BleConnectionState.DISCOVERING -> "wykrywanie usług"
            BleConnectionState.READY -> "połączony"
            BleConnectionState.DISCONNECTED -> "rozłączony"
            BleConnectionState.ERROR -> "błąd"
        }
        AppLanguage.EN -> when (state) {
            BleConnectionState.IDLE -> "ready"
            BleConnectionState.SCANNING -> "scanning"
            BleConnectionState.CONNECTING -> "connecting"
            BleConnectionState.DISCOVERING -> "discovering services"
            BleConnectionState.READY -> "connected"
            BleConnectionState.DISCONNECTED -> "disconnected"
            BleConnectionState.ERROR -> "error"
        }
    }
