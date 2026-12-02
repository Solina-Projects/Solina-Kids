package app.solina.kids.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

/**
 * Sensitive data, encrypted with Android Keystore.
 *
 * Uses EncryptedSharedPreferences (MasterKey AES256_GCM, key encryption
 * AES256_SIV, value encryption AES256_GCM). Stored here, NOT in plain
 * DataStore:
 *  - owned purchases (grade packs + Unlock All)
 *  - the 4-digit PIN (only its SHA-256 hash — the PIN itself is never stored)
 *  - the app-lock on/off flag
 *
 * If the Keystore is unavailable on a device, it falls back to plain
 * SharedPreferences (still better than nothing; the fallback is rare and
 * the app keeps working). Stars / progress are NOT sensitive and stay in
 * plain DataStore (ProgressStore).
 */
class SecureStore(context: Context) {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                "solina_kids_secure",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (_: Exception) {
            appContext.getSharedPreferences("solina_kids_secure_fallback", Context.MODE_PRIVATE)
        }
    }

    // ---------- Purchases (encrypted) ----------

    private val _purchased = MutableStateFlow(loadPurchased())
    val purchasedFlow: StateFlow<Set<String>> = _purchased.asStateFlow()

    fun purchasedNow(): Set<String> {
        val fresh = loadPurchased()
        if (fresh != _purchased.value) _purchased.value = fresh
        return fresh
    }

    fun addPurchase(productId: String) {
        val updated = purchasedNow() + productId
        prefs.edit().putStringSet("purchased", updated).apply()
        _purchased.value = updated
    }

    private fun loadPurchased(): Set<String> =
        prefs.getStringSet("purchased", emptySet())?.toSet() ?: emptySet()

    // ---------- PIN (hash only) ----------

    fun isPinSet(): Boolean = prefs.contains("pin_hash")

    fun setPin(pin: String) {
        prefs.edit().putString("pin_hash", sha256(pin)).apply()
    }

    fun verifyPin(pin: String): Boolean {
        val stored = prefs.getString("pin_hash", null) ?: return false
        return stored == sha256(pin)
    }

    fun clearPin() {
        prefs.edit().remove("pin_hash").apply()
    }

    // ---------- App lock flag ----------

    private val _appLockEnabled = MutableStateFlow(prefs.getBoolean("app_lock", false))
    val appLockEnabledFlow: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    var appLockEnabled: Boolean
        get() = _appLockEnabled.value
        set(value) {
            prefs.edit().putBoolean("app_lock", value).apply()
            _appLockEnabled.value = value
        }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
