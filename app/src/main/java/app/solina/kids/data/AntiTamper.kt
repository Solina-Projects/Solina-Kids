package app.solina.kids.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import app.solina.kids.BuildConfig
import java.io.File
import java.security.MessageDigest

/**
 * Anti-tamper — honest, layered, and safe for testing.
 *
 * There is NO such thing as "100% unmoddable" on Android. These layers
 * make modding meaningfully harder; they do not claim the impossible.
 *
 * 1. Signature check: compares the running APK's signing-certificate
 *    SHA-256 with the Solina release key. EMPTY in Phase 1 (no release
 *    keystore exists yet) → the check is skipped and logged, so debug
 *    testing on Nasser's POCO F3 never breaks. Before the first release,
 *    put the release keystore's SHA-256 in [EXPECTED_SIGNATURE_SHA256]
 *    (from `apksigner verify --print-certs`); a re-signed APK will then
 *    be closed with a polite message.
 * 2. Risk detection (root / unofficial installer): NEVER fully locks the
 *    app (testing must keep working) — it warns the parent in the Parent
 *    area, logs a technical event, and disables purchases while risky.
 * 3. Purchases are only trusted from the store itself (Play / Bazaar
 *    callbacks + acknowledgement). The app never trusts a local flag
 *    alone. Full server-side verification (Play RTDN / Bazaar verify API)
 *    needs a backend — Phase 2.
 * 4. R8 / ProGuard obfuscation + minify in the release build (build.gradle).
 */
const val EXPECTED_SIGNATURE_SHA256 = ""

enum class SignatureResult {
    OK,
    DEBUG_BUILD,
    NOT_CONFIGURED,
    MISMATCH,
}

fun verifyAppSignature(context: Context): SignatureResult {
    if (BuildConfig.DEBUG) return SignatureResult.DEBUG_BUILD
    if (EXPECTED_SIGNATURE_SHA256.isBlank()) return SignatureResult.NOT_CONFIGURED
    return try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        }
        val certs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        val digest = MessageDigest.getInstance("SHA-256")
        certs?.forEach { digest.update(it.toByteArray()) }
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        if (hex.equals(EXPECTED_SIGNATURE_SHA256, ignoreCase = true)) {
            SignatureResult.OK
        } else {
            SignatureResult.MISMATCH
        }
    } catch (_: Exception) {
        SignatureResult.MISMATCH
    }
}

data class DeviceRisk(val id: String, val detail: String)

/** Root indicators + install source. Warning only — never locks the app. */
fun detectDeviceRisks(context: Context): List<DeviceRisk> {
    val risks = mutableListOf<DeviceRisk>()
    val installer = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getInstallerPackageName(context.packageName)
        }
    } catch (_: Exception) {
        null
    }
    val trustedInstallers = setOf(
        "com.android.vending", // Google Play
        "com.farsitel.bazaar", // Cafe Bazaar
    )
    if (installer !in trustedInstallers) {
        risks += DeviceRisk(
            "unofficial_source",
            "Installed from ${installer ?: "unknown source"} (not Play / Bazaar)",
        )
    }
    val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk",
    )
    val rooted = suPaths.any { File(it).exists() } ||
        (Build.TAGS?.contains("test-keys") == true)
    if (rooted) {
        risks += DeviceRisk("root", "Root indicators found on this device")
    }
    return risks
}
