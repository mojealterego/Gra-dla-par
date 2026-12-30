package pl.mojealterego.gradlapar.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Punkt 135: bezpieczne przechowywanie tokenu sesji konta.
 * Brak zależności EncryptedSharedPreferences w projekcie, więc własna
 * implementacja: klucz AES-256 w Android Keystore (nie opuszcza
 * urządzenia), szyfrowanie AES-GCM, w SharedPreferences ląduje tylko
 * IV + szyfrogram (Base64). Hasło nigdy nie jest zapisywane.
 * Fail-closed: każdy błąd Keystore/szyfrowania = brak zapisu/odczytu,
 * NIGDY cichy zapis tokenu w postaci jawnej.
 */
class SecureTokenStore135(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** true = token zaszyfrowany i zapisany. */
    fun save(token: String): Boolean {
        if (token.isBlank()) return false
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val cipherText = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
            prefs.edit()
                .putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .putString(KEY_DATA, Base64.encodeToString(cipherText, Base64.NO_WRAP))
                .apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Token albo null (brak, uszkodzony zapis, klucz unieważniony). */
    fun load(): String? {
        val iv = prefs.getString(KEY_IV, null) ?: return null
        val data = prefs.getString(KEY_DATA, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE, secretKey(),
                GCMParameterSpec(GCM_TAG_BITS, Base64.decode(iv, Base64.NO_WRAP))
            )
            String(
                cipher.doFinal(Base64.decode(data, Base64.NO_WRAP)),
                Charsets.UTF_8
            ).takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            // Klucz mógł zniknąć (np. zmiana blokady ekranu) — kasujemy
            // martwy szyfrogram, użytkownik loguje się ponownie.
            clear()
            null
        }
    }

    fun clear() {
        prefs.edit().remove(KEY_IV).remove(KEY_DATA).apply()
    }

    fun hasToken(): Boolean =
        prefs.contains(KEY_IV) && prefs.contains(KEY_DATA)

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)
            ?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, KEYSTORE
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    companion object {
        private const val PREFS_NAME = "gra_dla_par_account135"
        private const val KEY_ALIAS = "gra_dla_par_account_token135"
        private const val KEY_IV = "token_iv"
        private const val KEY_DATA = "token_data"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
    }
}
