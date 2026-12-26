package com.example.untlcwidget.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.nio.charset.StandardCharsets

object FkgWebhookSecretStore {

    private const val PREFS_FILE = "fkg_webhook_secure_prefs"
    private const val KEY_WEBHOOK_SECRET = "hmac_webhook_secret"

    @Volatile
    private var cachedPrefs: SharedPreferences? = null

    private fun getEncryptedPrefs(context: Context): SharedPreferences {
        return cachedPrefs ?: synchronized(this) {
            cachedPrefs ?: run {
                val appContext = context.applicationContext
                val masterKey = MasterKey.Builder(appContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                EncryptedSharedPreferences.create(
                    appContext,
                    PREFS_FILE,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                ).also { cachedPrefs = it }
            }
        }
    }

    /**
     * Speichert das Webhook-Secret verschlüsselt im Android-Keystore-Kontext.
     * Leere Strings entfernen das gespeicherte Secret sauber.
     */
    fun saveSecret(context: Context, secret: String) {
        val trimmed = secret.trim()
        if (trimmed.isEmpty()) {
            clearSecret(context)
            return
        }
        getEncryptedPrefs(context)
            .edit()
            .putString(KEY_WEBHOOK_SECRET, trimmed)
            .apply()
    }

    /**
     * Lädt das Secret als UTF-8-ByteArray zur direkten Übergabe an FkgWebhookHmac.sign().
     * Gibt null zurück, falls kein Secret konfiguriert ist.
     */
    fun loadSecretBytes(context: Context): ByteArray? {
        val secret = getEncryptedPrefs(context).getString(KEY_WEBHOOK_SECRET, null)
        if (secret.isNullOrBlank()) return null
        return secret.toByteArray(StandardCharsets.UTF_8)
    }

    fun hasSecret(context: Context): Boolean {
        return !getEncryptedPrefs(context).getString(KEY_WEBHOOK_SECRET, null).isNullOrBlank()
    }

    fun clearSecret(context: Context) {
        getEncryptedPrefs(context)
            .edit()
            .remove(KEY_WEBHOOK_SECRET)
            .apply()
    }
}
