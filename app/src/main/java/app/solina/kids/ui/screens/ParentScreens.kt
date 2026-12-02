package app.solina.kids.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.DeviceRisk
import app.solina.kids.data.LogEvent
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.SecureStore
import app.solina.kids.data.formatJalaliDate
import app.solina.kids.data.formatJalaliDateTime
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Parent area — ALWAYS behind the parent gate (a random addition question).
 * The gate never turns off; the app lock (fingerprint/PIN) is a separate,
 * optional lock for entering the app at all.
 */

// ---------- Gate ----------

@Composable
fun ParentGateScreen(
    s: AppStrings,
    onBack: () -> Unit,
    onPassed: () -> Unit,
) {
    val question = remember {
        val a = Random.nextInt(3, 10)
        val b = Random.nextInt(3, 10)
        Triple(a, b, a + b)
    }
    val options = remember(question) {
        val wrong = mutableSetOf<Int>()
        while (wrong.size < 2) {
            val w = question.third + Random.nextInt(-3, 4)
            if (w != question.third && w > 0) wrong += w
        }
        (wrong + question.third).shuffled()
    }
    var wrongPick by remember { mutableStateOf<Int?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        KidTopBar(s.parentGateTitle, onBack)
        Spacer(Modifier.height(24.dp))
        Text(s.parentGateHint, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Text(
            "${question.first} + ${question.second} = ?",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEach { option ->
                Button(
                    onClick = {
                        if (option == question.third) onPassed() else wrongPick = option
                    },
                    modifier = Modifier.weight(1f).height(72.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("$option", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        if (wrongPick != null) {
            Spacer(Modifier.height(16.dp))
            Text("❌", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

// ---------- Parent home ----------

@Composable
fun ParentHomeScreen(
    s: AppStrings,
    language: AppLanguage,
    risks: List<DeviceRisk>,
    onSettings: () -> Unit,
    onLog: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        KidTopBar(s.parentGateTitle, onBack)
        // Persian-first: today's date in the Jalali calendar.
        Text(
            "📅 ${formatJalaliDate(System.currentTimeMillis(), language)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        if (risks.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "⚠️ ${s.securityWarning}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    risks.forEach { risk ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            when (risk.id) {
                                "unofficial_source" -> s.unofficialSourceWarning
                                "root" -> s.rootedWarning
                                else -> risk.detail
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Card(
            onClick = onSettings,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
        ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
                Text(s.parentSettings, style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(
            onClick = onLog,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
        ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("📋  ", style = MaterialTheme.typography.titleLarge)
                Text(s.activityLog, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

// ---------- Parent settings: screenshots + app lock ----------

@Composable
fun ParentSettingsScreen(
    s: AppStrings,
    store: ProgressStore,
    logStore: ActivityLogStore,
    onBack: () -> Unit,
    onSetPin: () -> Unit,
) {
    val secureStore: SecureStore = store.secureStore
    val scope = rememberCoroutineScope()
    val screenshotsAllowed by store.screenshotsAllowedFlow.collectAsState(initial = false)
    val lockEnabled by secureStore.appLockEnabledFlow.collectAsState(initial = false)
    var pinIsSet by remember { mutableStateOf(secureStore.isPinSet()) }

    // Refresh PIN state when returning to this screen.
    LaunchedEffect(Unit) { pinIsSet = secureStore.isPinSet() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        KidTopBar(s.parentSettings, onBack)
        Spacer(Modifier.height(12.dp))

        // Screenshots toggle (default OFF = blocked).
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(s.allowScreenshots, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Switch(
                        checked = screenshotsAllowed,
                        onCheckedChange = { allowed ->
                            scope.launch {
                                store.setScreenshotsAllowed(allowed)
                                logStore.log(LogKind.SETTINGS, "settings", "Screenshots allowed: $allowed")
                            }
                        },
                    )
                }
                Text(s.screenshotsNote, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(12.dp))

        // App lock (fingerprint / PIN). Default OFF so the child enters easily.
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(s.appLock, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Switch(
                        checked = lockEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                if (!secureStore.isPinSet()) {
                                    onSetPin() // set a PIN first; the lock turns on when it is saved
                                } else {
                                    secureStore.appLockEnabled = true
                                    scope.launch { logStore.log(LogKind.SETTINGS, "settings", "App lock enabled") }
                                }
                            } else {
                                secureStore.appLockEnabled = false
                                scope.launch { logStore.log(LogKind.SETTINGS, "settings", "App lock disabled") }
                            }
                        },
                    )
                }
                Text(s.appLockDesc, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KidButton(
                        text = if (pinIsSet) s.changePin else s.setPin,
                        onClick = onSetPin,
                    )
                    if (lockEnabled) {
                        TextButton(onClick = {
                            secureStore.appLockEnabled = false
                            scope.launch { logStore.log(LogKind.SETTINGS, "settings", "App lock disabled") }
                        }) {
                            Icon(Icons.Filled.Lock, contentDescription = null)
                            Text("  🔓")
                        }
                    }
                }
            }
        }
    }
}

/** Section key ("reading", "store", ...) → translated name for the log UI. */
private fun sectionName(section: String, s: AppStrings): String = when (section) {
    "reading" -> s.reading
    "writing" -> s.writing
    "math" -> s.math
    "brain" -> s.brainGames
    "stories" -> s.stories
    "religious" -> s.religious
    "store" -> s.store
    "settings" -> s.parentSettings
    "app" -> s.appName
    else -> section
}

// ---------- Log: child activity + technical, filterable, exportable ----------

@Composable
fun ParentLogScreen(
    s: AppStrings,
    language: AppLanguage,
    logStore: ActivityLogStore,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val events by logStore.eventsFlow.collectAsState(initial = emptyList())
    var showTechnical by remember { mutableStateOf(false) }
    var sectionFilter by remember { mutableStateOf<String?>(null) }

    val sections = listOf(
        null, "reading", "writing", "math", "brain", "stories", "religious", "store", "settings", "app",
    )
    val shown = events.filter { event ->
        val isTech = event.kind == LogKind.TECH || event.kind == LogKind.ERROR
        if (showTechnical != isTech) return@filter false
        if (sectionFilter != null && event.section != sectionFilter) return@filter false
        true
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        KidTopBar(s.activityLog, onBack)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { showTechnical = false },
                shape = RoundedCornerShape(16.dp),
            ) { Text(s.activityLog) }
            Button(
                onClick = { showTechnical = true },
                shape = RoundedCornerShape(16.dp),
            ) { Text(s.technicalLog) }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sections) { section ->
                AssistChip(
                    onClick = { sectionFilter = section },
                    label = { Text(section?.let { sectionName(it, s) } ?: s.allSections) },
                )
            }
        }
        Text(
            "${s.childProfile}: child1",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(8.dp))
        if (shown.isEmpty()) {
            Text(s.noLogsYet, style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(shown) { event ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(event.detail, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                // Jalali date + time (Persian-first).
                                "${formatJalaliDateTime(event.timeMillis, language)}  •  ${sectionName(event.section, s)}" +
                                    if (event.stars > 0) "  •  ⭐${event.stars}" else "",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KidButton(
                text = "📤 ${s.exportLog}",
                onClick = {
                    val text = logStore.exportText(shown)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, s.shareLog))
                },
            )
            TextButton(onClick = { scope.launch { logStore.clear() } }) {
                Text(s.clearLog)
            }
        }
    }
}
