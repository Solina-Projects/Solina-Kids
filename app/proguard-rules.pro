# Solina Kids — release obfuscation (R8 / ProGuard).
# The libraries below ship their own keep rules; these are the extras
# this app needs so R8 does not break runtime behaviour.

# DataStore / Preferences keys are accessed by name — keep the data classes.
-keep class app.solina.kids.data.** { *; }

# BillingClient is used through its public API; keep its callbacks.
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# BiometricPrompt + security-crypto (EncryptedSharedPreferences / MasterKey).
-keep class androidx.biometric.** { *; }
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**

# Media3 / ExoPlayer.
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Compose / navigation (no reflection in app code, but keep safe).
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# org.json is used for the activity log (no reflection, keep anyway).
-keep class org.json.** { *; }
