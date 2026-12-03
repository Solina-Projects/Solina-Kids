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
 *    SHA-256 with the Solina release key(s). EMPTY in Phase 1 (no release
 *    keystore exists yet) → the check is skipped and logged, so debug
 *    testing never breaks. Before the first release, put the SHA-256 of
 *    EVERY certificate the app is distributed with into
 *    [EXPECTED_SIGNATURE_SHA256]:
 *      - Google Play with Play App Signing: the *app signing key* hash
 *        (Play Console → App integrity), NOT your upload key;
 *      - Cafe Bazaar / Myket / direct APK: your own release keystore
 *        (`apksigner verify --print-certs app.apk`).
 *    A re-signed APK is then closed with a polite message.
 *    If the certificates simply cannot be read (rare OS quirk), the check
 *    reports [SignatureResult.UNKNOWN] and the app keeps running: a healthy
 *    user must never be locked out by a failed lookup.
 * 2. Risk detection (root / unofficial installer): NEVER fully locks the
 *    app — it warns the parent in the Parent area, logs a technical event,
 *    and disables purchases while risky.
 * 3. Purchases are only trusted from the store itself (Play / Bazaar
 *    callbacks + acknowledgement). The app never trusts a local flag
 *    alone. Full server-side verification (Play RTDN / Bazaar verify API)
 *    needs a backend — Phase 2.
 * 4. R8 / ProGuard obfuscation + minify in the release build (build.gradle).
 */
val EXPECTED_SIGNATURE_SHA256: Set<String> = emptySet()

enum class SignatureResult {
    OK,
    DEBUG_BUILD,
    NOT_CONFIGURED,
    UNKNOWN,
    MISMATCH,
}

/** Pure comparison, split out so it can be unit-tested without a device. */
fun signatureMatches(actualHex: String, expected: Set<String>): Boolean =
    expected.any { it.replace(":", "").equals(actualHex, ignoreCase = true) }

fun verifyAppSignature(context: Context): SignatureResult {
    if (BuildConfig.DEBUG) return SignatureResult.DEBUG_BUILD
    if (EXPECTED_SIGNATURE_SHA256.isEmpty()) return SignatureResult.NOT_CONFIGURED
    return try {
        val pm = context.packageManager
        val certs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        if (certs.isNullOrEmpty()) return SignatureResult.UNKNOWN
        // Hash each certificate on its own (this is the value apksigner and
        // the Play Console print); the app is genuine if any signer matches.
        val matched = certs.any { cert ->
            val hex = MessageDigest.getInstance("SHA-256")
                .digest(cert.toByteArray())
                .joinToString("") { "%02x".format(it) }
            signatureMatches(hex, EXPECTED_SIGNATURE_SHA256)
        }
        if (matched) SignatureResult.OK else SignatureResult.MISMATCH
    } catch (_: Exception) {
        SignatureResult.UNKNOWN
    }
}

data class DeviceRisk(val id: String, val detail: String)

/** Stores whose installs are trusted. */
val TRUSTED_INSTALLERS: Set<String> = setOf(
    "com.android.vending", // Google Play
    "com.farsitel.bazaar", // Cafe Bazaar
    "ir.mservices.market", // Myket
)

/** Pure rule, split out so it can be unit-tested without a device. */
fun isTrustedInstaller(installer: String?): Boolean = installer in TRUSTED_INSTALLERS

/** Root indicators + install source. Warning only — never locks the app. */
fun detectDeviceRisks(context: Context): List<DeviceRisk> {
    val risks = mutableListOf<DeviceRisk>()
    // Debug builds are installed with adb / Android Studio (no store), which
    // would otherwise disable purchases while testing.
    if (!BuildConfig.DEBUG) {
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
        if (!isTrustedInstaller(installer)) {
            risks += DeviceRisk(
                "unofficial_source",
                "Installed from ${installer ?: "unknown source"} (not Play / Bazaar / Myket)",
            )
        }
    }
    // Only real su binaries count. "test-keys" was removed on purpose: it is
    // also set on harmless custom ROMs and would block purchases for honest
    // users.
    val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk",
        "/data/local/bin/su",
        "/data/local/xbin/su",
    )
    if (suPaths.any { File(it).exists() }) {
        risks += DeviceRisk("root", "Root indicators found on this device")
    }
    return risks
}
