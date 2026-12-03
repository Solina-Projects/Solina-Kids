# Solina Kids — release obfuscation (R8 / ProGuard).
#
# Billing, Media3, Biometric and Compose ship their own consumer rules, and
# app code uses no reflection (DataStore keys are plain strings), so nothing
# of the app itself is kept: AntiTamper, SecureStore and Billing logic must
# be obfuscated too, otherwise R8 gives no protection for them.

# EncryptedSharedPreferences uses Tink (protobuf lite, reflective field
# access). Without these rules a minified build can fail to open the keyset
# and silently fall back to plain preferences.
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {
    <fields>;
}
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.checkerframework.**
# Tink's optional key-download helper references these libraries, which are
# not part of the app (and never used offline).
-dontwarn com.google.api.client.**
-dontwarn org.joda.time.**
