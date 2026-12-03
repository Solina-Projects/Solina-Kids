package app.solina.kids.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

/** Wrong PINs allowed before the lock-out starts. */
const val PIN_FREE_ATTEMPTS = 5

/**
 * Lock-out after repeated wrong PINs: nothing for the first
 * [PIN_FREE_ATTEMPTS] failures, then 30 s, 60 s, 120 s … capped at 15 min.
 * Pure function so it can be unit-tested.
 */
fun pinLockoutMillis(failures: Int): Long {
    if (failures < PIN_FREE_ATTEMPTS) return 0L
    val step = (failures - PIN_FREE_ATTEMPTS).coerceAtMost(5)
    return (30_000L shl step).coerceAtMost(15 * 60_000L)
}

/**
 * Sensitive data, encrypted with Android Keystore.
 *
 * Uses EncryptedSharedPreferences (MasterKey AES256_GCM, key encryption
 * AES256_SIV, value encryption AES256_GCM). Stored here, NOT in plain
 * DataStore:
 *  - owned purchases (grade packs + Unlock All)
 *  - the 4-digit PIN (only its SHA-256 hash — the PIN itself is never stored)
 *  - PIN failure counter / lock-out time
 *  - the app-lock on/off flag
 *
 * If the encrypted file cannot be opened (corrupted keyset, Keystore reset),
 * it is deleted and created again once — owned purchases are then re-read
 * from the store by `BillingProvider.restore()` at launch. Only if that also
 * fails does it fall back to plain SharedPreferences (rare; the app keeps
 * working). Stars / progress are NOT sensitive and stay in plain DataStore
 * (ProgressStore).
 *
 * Note: the 4-digit PIN has only 10 000 combinations, so the hash is not
 * what protects it — the lock-out ([pinLockoutMillis]) is.
 */
class SecureStore(context: Context) {

    private val appContext = context.applicationContext

    private fun openEncrypted(): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private val prefs: SharedPreferences by lazy {
        try {
            openEncrypted()
        } catch (_: Exception) {
            try {
                appContext.deleteSharedPreferences(FILE_NAME)
                openEncrypted()
            } catch (_: Exception) {
                appContext.getSharedPreferences(FALLBACK_FILE_NAME, Context.MODE_PRIVATE)
            }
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

    // ---------- PIN (hash only, with lock-out) ----------

    fun isPinSet(): Boolean = prefs.contains("pin_hash")

    fun setPin(pin: String) {
        prefs.edit()
            .putString("pin_hash", sha256(pin))
            .putInt("pin_failures", 0)
            .putLong("pin_locked_until", 0L)
            .apply()
    }

    /** Seconds left until a new PIN try is allowed (0 = not locked). */
    fun pinLockRemainingSeconds(now: Long = System.currentTimeMillis()): Int {
        val until = prefs.getLong("pin_locked_until", 0L)
        // A lock time absurdly far in the future (clock changed) is ignored.
        val remaining = until - now
        if (remaining <= 0L || remaining > 15 * 60_000L) return 0
        return ((remaining + 999) / 1000).toInt()
    }

    /** False for a wrong PIN, and always false while the lock-out is active. */
    fun verifyPin(pin: String, now: Long = System.currentTimeMillis()): Boolean {
        if (pinLockRemainingSeconds(now) > 0) return false
        val stored = prefs.getString("pin_hash", null) ?: return false
        val ok = MessageDigest.isEqual(stored.toByteArray(), sha256(pin).toByteArray())
        if (ok) {
            prefs.edit().putInt("pin_failures", 0).putLong("pin_locked_until", 0L).apply()
        } else {
            val failures = prefs.getInt("pin_failures", 0) + 1
            prefs.edit()
                .putInt("pin_failures", failures)
                .putLong("pin_locked_until", now + pinLockoutMillis(failures))
                .apply()
        }
        return ok
    }

    fun clearPin() {
        prefs.edit()
            .remove("pin_hash")
            .remove("pin_failures")
            .remove("pin_locked_until")
            .apply()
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

    private companion object {
        const val FILE_NAME = "solina_kids_secure"
        const val FALLBACK_FILE_NAME = "solina_kids_secure_fallback"
    }
}
