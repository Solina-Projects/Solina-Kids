package app.solina.kids.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.delay
import app.solina.kids.data.AppStrings
import app.solina.kids.data.SecureStore
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.LocalAppStrings
import app.solina.kids.ui.components.KidTopBar

/** True when this device can do biometric unlock (fingerprint / face). */
fun biometricsAvailable(context: android.content.Context): Boolean {
    val manager = BiometricManager.from(context)
    val result = manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK,
    )
    return result == BiometricManager.BIOMETRIC_SUCCESS
}

/** Lock screen shown at app start when the parent turned the app lock on.
 *  Biometrics first (if the device has them), PIN as fallback. On a phone
 *  with no sensor, only the PIN pad is shown — the app never breaks. */
@Composable
fun AppLockScreen(
    strings: AppStrings,
    secureStore: SecureStore,
    onUnlocked: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val hasBiometrics = remember { biometricsAvailable(context) && activity != null }
    var pinMode by remember { mutableStateOf(!hasBiometrics) }
    var pinError by remember { mutableStateOf(false) }
    var biometricFailed by remember { mutableStateOf(false) }
    // Lock-out after repeated wrong PINs (see SecureStore.pinLockoutMillis).
    var lockSeconds by remember { mutableStateOf(secureStore.pinLockRemainingSeconds()) }
    LaunchedEffect(lockSeconds > 0) {
        while (lockSeconds > 0) {
            delay(1000)
            lockSeconds = secureStore.pinLockRemainingSeconds()
        }
    }

    fun promptBiometrics() {
        val act = activity ?: return
        val executor = ContextCompat.getMainExecutor(act)
        val prompt = BiometricPrompt(
            act,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // User tapped "Use PIN" or cancelled → fall back to the PIN pad.
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        pinMode = true
                    } else {
                        biometricFailed = true
                        pinMode = true
                    }
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(strings.unlockTitle)
            .setSubtitle(strings.unlockSubtitle)
            .setNegativeButtonText(strings.enterPin)
            .build()
        prompt.authenticate(info)
    }

    // Auto-prompt biometrics once at launch (only if available).
    LaunchedEffect(hasBiometrics) {
        if (hasBiometrics) promptBiometrics()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🔒", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            strings.unlockTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            strings.unlockSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        if (pinMode) {
            if (lockSeconds > 0) {
                Text(
                    strings.tryAgainIn.format(lockSeconds),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
            } else if (pinError) {
                Text(strings.pinIncorrect, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            PinPad(
                enabled = lockSeconds == 0,
                onPinEntered = { pin ->
                    if (secureStore.verifyPin(pin)) {
                        onUnlocked()
                    } else {
                        pinError = true
                        lockSeconds = secureStore.pinLockRemainingSeconds()
                    }
                },
            )
            if (hasBiometrics) {
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { biometricFailed = false; promptBiometrics() }) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null)
                    Text("  " + strings.useFingerprint)
                }
            }
        } else {
            if (biometricFailed) {
                Text(strings.pinIncorrect, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            KidButton(text = "👆 " + strings.useFingerprint, onClick = { promptBiometrics() })
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { pinMode = true }) {
                Text(strings.enterPin)
            }
        }
    }
}

/** First-time PIN setup (enter twice). Saves the hash and turns the lock on. */
@Composable
fun PinSetupScreen(
    strings: AppStrings,
    secureStore: SecureStore,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    var firstPin by remember { mutableStateOf<String?>(null) }
    var mismatch by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        KidTopBar(title = strings.pinSetupTitle, onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🔐", fontSize = 56.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                if (firstPin == null) strings.enterPin else strings.confirmPin,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                strings.pinSetupDesc,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            if (mismatch) {
                Text(strings.pinMismatch, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            PinPad(
                onPinEntered = { pin ->
                    if (firstPin == null) {
                        firstPin = pin
                    } else if (firstPin == pin) {
                        secureStore.setPin(pin)
                        secureStore.appLockEnabled = true
                        onDone()
                    } else {
                        firstPin = null
                        mismatch = true
                    }
                },
            )
        }
    }
}

/** Big kid-friendly 4-digit PIN pad: dots on top, 1–9 / 0 / delete below. */
@Composable
fun PinPad(enabled: Boolean = true, onPinEntered: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }

    fun press(digit: String) {
        if (!enabled || pin.length >= 4) return
        val next = pin + digit
        pin = next
        if (next.length == 4) {
            onPinEntered(next)
            pin = ""
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape)
                        .background(
                            if (i < pin.length) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { digit ->
                    Button(
                        onClick = { press(digit) },
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        enabled = enabled,
                    ) {
                        Text(digit, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.size(76.dp))
            Button(
                onClick = { press("0") },
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                enabled = enabled,
            ) {
                Text("0", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
                modifier = Modifier.size(76.dp),
            ) {
                Icon(Icons.Filled.Backspace, contentDescription = LocalAppStrings.current?.deleteDigit, modifier = Modifier.size(32.dp))
            }
        }
    }
}
