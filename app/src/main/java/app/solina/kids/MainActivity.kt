package app.solina.kids

import android.graphics.Bitmap
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.BillingProviderFactory
import app.solina.kids.data.BrainGame
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.CustomiseStore
import app.solina.kids.data.DrawingStore
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.ReligiousBook
import app.solina.kids.data.SavedDrawing
import app.solina.kids.data.SignatureResult
import app.solina.kids.data.Subject
import app.solina.kids.data.detectDeviceRisks
import app.solina.kids.data.isTextGrade
import app.solina.kids.data.isWordGrade
import app.solina.kids.data.quranSurahs
import app.solina.kids.data.stories
import app.solina.kids.data.stringsFor
import app.solina.kids.data.verifyAppSignature
import app.solina.kids.data.videoLessons
import app.solina.kids.ui.components.LocalAppStrings
import app.solina.kids.ui.screens.AppLockScreen
import app.solina.kids.ui.screens.BrainGameScreen
import app.solina.kids.ui.screens.BrainHomeScreen
import app.solina.kids.ui.screens.BrainStagesScreen
import app.solina.kids.ui.screens.ColoringScreen
import app.solina.kids.ui.screens.CustomiseScreen
import app.solina.kids.ui.screens.DrawingHomeScreen
import app.solina.kids.ui.screens.EthicsScreen
import app.solina.kids.ui.screens.FreeDrawScreen
import app.solina.kids.ui.screens.GalleryScreen
import app.solina.kids.ui.screens.GradeScreen
import app.solina.kids.ui.screens.HomeScreen
import app.solina.kids.ui.screens.LanguageScreen
import app.solina.kids.ui.screens.LessonScreen
import app.solina.kids.ui.screens.MafatihListScreen
import app.solina.kids.ui.screens.MathScreen
import app.solina.kids.ui.screens.NahjListScreen
import app.solina.kids.ui.screens.ParentGateScreen
import app.solina.kids.ui.screens.ParentHomeScreen
import app.solina.kids.ui.screens.ParentLogScreen
import app.solina.kids.ui.screens.ParentReportScreen
import app.solina.kids.ui.screens.PlacementScreen
import app.solina.kids.ui.screens.WorksheetScreen
import app.solina.kids.ui.screens.ParentSettingsScreen
import app.solina.kids.ui.screens.PinSetupScreen
import app.solina.kids.ui.screens.ProphetsScreen
import app.solina.kids.ui.screens.QuranListScreen
import app.solina.kids.ui.screens.QuranReaderScreen
import app.solina.kids.ui.screens.ReadingScreen
import app.solina.kids.ui.screens.ReligiousHomeScreen
import app.solina.kids.ui.screens.RitualScreen
import app.solina.kids.ui.screens.StoreScreen
import app.solina.kids.ui.screens.StoryListScreen
import app.solina.kids.ui.screens.StoryReaderScreen
import app.solina.kids.ui.screens.VideoListScreen
import app.solina.kids.ui.screens.VideoPlayerScreen
import app.solina.kids.ui.screens.WordReadingScreen
import app.solina.kids.ui.screens.WritingScreen
import app.solina.kids.ui.theme.SolinaKidsTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Content security (Nasser's order): screenshots are BLOCKED by default
        // (FLAG_SECURE). The parent can allow them in Parent Settings; the flag
        // is then cleared live (see the LaunchedEffect below). This is
        // intentional, not a bug: with the default setting, no screenshot can
        // be taken while testing on the phone.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
        val store = ProgressStore(applicationContext)
        val logStore = ActivityLogStore(applicationContext)
        val customiseStore = CustomiseStore(applicationContext)
        val drawingStore = DrawingStore(applicationContext)
        // Fake (free) purchases only in debug builds: a release build always
        // talks to the real store, so it can never hand out purchases for free.
        val billing = BillingProviderFactory.create(
            applicationContext,
            store,
            testMode = BuildConfig.DEBUG,
        )
        // Anti-tamper, computed once at launch (see data/AntiTamper.kt).
        val signatureResult = verifyAppSignature(applicationContext)
        val risks = detectDeviceRisks(applicationContext)
        setContent {
            val scope = rememberCoroutineScope()
            val savedLanguage by store.languageFlow.collectAsState(initial = null)
            // Customise settings (theme, font, size, colours, toggles) — applied
            // instantly across the whole app, and they survive restarts.
            val customiseSettings by customiseStore.settingsFlow.collectAsState(
                initial = CustomiseSettings(),
            )
            // True on first launch (nothing saved) or when the user taps "change language".
            var showPicker by remember { mutableStateOf(false) }
            // App lock (fingerprint/PIN, parent-controlled, default OFF).
            val lockEnabled by store.secureStore.appLockEnabledFlow.collectAsState(initial = false)
            var unlocked by remember { mutableStateOf(false) }
            // Screenshot toggle: applied live, no restart needed.
            val screenshotsAllowed by store.screenshotsAllowedFlow.collectAsState(initial = false)
            LaunchedEffect(screenshotsAllowed) {
                if (screenshotsAllowed) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE,
                    )
                }
            }
            // Log the security state once (technical log, parent-visible).
            LaunchedEffect(Unit) {
                logStore.logTech("app", "Signature check: $signatureResult")
                risks.forEach { risk -> logStore.logTech("app", "Device risk: ${risk.id} — ${risk.detail}") }
            }
            // Re-read owned products from the store at launch, so purchases
            // come back after a reinstall or if the secure store was reset.
            LaunchedEffect(Unit) {
                try {
                    billing.restore()
                } catch (e: Exception) {
                    logStore.logTech("billing", "Restore at launch failed: ${e.message}")
                }
            }
            // A re-signed APK (release build with a configured expected hash)
            // is closed with a polite message. In Phase 1 the expected hash is
            // empty and debug builds skip the check, so testing never breaks.
            var signatureBlocked by remember { mutableStateOf(signatureResult == SignatureResult.MISMATCH) }
            // Drawing to continue from the gallery (null = fresh drawing).
            var continueDrawing by remember { mutableStateOf<Pair<SavedDrawing, Bitmap>?>(null) }

            SolinaKidsTheme(settings = customiseSettings) {
                if (signatureBlocked) {
                    AlertDialog(
                        onDismissRequest = { /* must tap the button */ },
                        title = { Text("Solina Kids") },
                        text = { Text("⚠️ This copy of the app is not the official Solina build and cannot run.") },
                        confirmButton = {
                            Button(onClick = { signatureBlocked = false; finish() }) {
                                Text("OK")
                            }
                        },
                    )
                    return@SolinaKidsTheme
                }
                if (savedLanguage == null || showPicker) {
                    LanguageScreen(
                        onPick = { picked ->
                            scope.launch { store.setLanguage(picked) }
                            showPicker = false
                        },
                    )
                    return@SolinaKidsTheme
                }

                val language = savedLanguage ?: AppLanguage.FA
                val s = stringsFor(language)
                // Full direction switch: FA/AR are RTL (mirrored layout), EN is LTR.
                // Applies instantly when the language changes inside the app.
                val direction =
                    if (language == AppLanguage.EN) LayoutDirection.Ltr else LayoutDirection.Rtl

                if (lockEnabled && !unlocked) {
                    // Inner theme with the real language → correct font
                    // (Vazirmatn for FA/AR, Baloo 2 for EN).
                    SolinaKidsTheme(settings = customiseSettings, language = language) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides direction,
                            LocalAppStrings provides s,
                        ) {
                            AppLockScreen(
                                strings = s,
                                secureStore = store.secureStore,
                                onUnlocked = { unlocked = true },
                            )
                        }
                    }
                    return@SolinaKidsTheme
                }

                SolinaKidsTheme(settings = customiseSettings, language = language) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides direction,
                        LocalAppStrings provides s,
                    ) {
                        val nav = rememberNavController()
                        Scaffold(modifier = Modifier.fillMaxSize()) { inner ->
                            NavHost(
                                navController = nav,
                                startDestination = "home",
                                modifier = Modifier.padding(inner),
                            ) {
                                composable("home") {
                                    HomeScreen(
                                        s = s,
                                        language = language,
                                        store = store,
                                        customise = customiseSettings,
                                        onSubject = { subject ->
                                            nav.navigate("grades/${subject.key}")
                                        },
                                        onBrain = { nav.navigate("brain") },
                                        onStories = { nav.navigate("stories") },
                                        onReligious = { nav.navigate("religious") },
                                        onDrawing = { nav.navigate("drawing") },
                                        onVideos = { nav.navigate("videos") },
                                        onCustomise = { nav.navigate("customise") },
                                        onParent = { nav.navigate("parentGate") },
                                        onChangeLanguage = { showPicker = true },
                                        onPlacement = { nav.navigate("placement") },
                                        onWorksheets = { nav.navigate("worksheets") },
                                        onReview = { weak ->
                                            nav.navigate("${weak.subject.key}/${weak.grade}/${weak.lesson}")
                                        },
                                    )
                                }
                                composable(
                                    "grades/{subject}",
                                    arguments = listOf(navArgument("subject") { type = NavType.StringType }),
                                ) { backStack ->
                                    val subjectKey = backStack.arguments?.getString("subject") ?: "reading"
                                    val subject = Subject.entries.firstOrNull { it.key == subjectKey }
                                        ?: Subject.READING
                                    GradeScreen(
                                        s = s,
                                        language = language,
                                        subject = subject,
                                        store = store,
                                        onBack = { nav.popBackStack() },
                                        onGrade = { grade ->
                                            nav.navigate("lessons/${subject.key}/$grade")
                                        },
                                        onStore = { nav.navigate("store") },
                                    )
                                }
                                composable(
                                    "lessons/{subject}/{grade}",
                                    arguments = listOf(
                                        navArgument("subject") { type = NavType.StringType },
                                        navArgument("grade") { type = NavType.IntType },
                                    ),
                                ) { backStack ->
                                    val subjectKey = backStack.arguments?.getString("subject") ?: "reading"
                                    val subject = Subject.entries.firstOrNull { it.key == subjectKey }
                                        ?: Subject.READING
                                    val grade = backStack.arguments?.getInt("grade") ?: 0
                                    LessonScreen(
                                        s = s,
                                        language = language,
                                        subject = subject,
                                        grade = grade,
                                        store = store,
                                        onBack = { nav.popBackStack() },
                                        onLesson = { lesson ->
                                            nav.navigate("${subject.key}/$grade/$lesson")
                                        },
                                        onStore = { nav.navigate("store") },
                                    )
                                }
                                composable(
                                    "reading/{grade}/{lesson}",
                                    arguments = listOf(
                                        navArgument("grade") { type = NavType.IntType },
                                        navArgument("lesson") { type = NavType.IntType },
                                    ),
                                ) { backStack ->
                                    val grade = backStack.arguments?.getInt("grade") ?: 0
                                    val lesson = backStack.arguments?.getInt("lesson") ?: 0
                                    if (isWordGrade(grade) || isTextGrade(grade)) {
                                        // Grades 1-2: words and sentences (data/WordContent.kt);
                                        // grades 3-6: short texts + questions (data/Passages.kt).
                                        WordReadingScreen(
                                            s = s,
                                            language = language,
                                            grade = grade,
                                            lesson = lesson,
                                            store = store,
                                            logStore = logStore,
                                            customise = customiseSettings,
                                            onBack = { nav.popBackStack() },
                                            onHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                                        )
                                    } else {
                                        ReadingScreen(
                                            s = s,
                                            language = language,
                                            grade = grade,
                                            lesson = lesson,
                                            store = store,
                                            logStore = logStore,
                                            customise = customiseSettings,
                                            onBack = { nav.popBackStack() },
                                            onHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                                        )
                                    }
                                }
                                composable(
                                    "writing/{grade}/{lesson}",
                                    arguments = listOf(
                                        navArgument("grade") { type = NavType.IntType },
                                        navArgument("lesson") { type = NavType.IntType },
                                    ),
                                ) { backStack ->
                                    val grade = backStack.arguments?.getInt("grade") ?: 0
                                    val lesson = backStack.arguments?.getInt("lesson") ?: 0
                                    WritingScreen(
                                        s = s,
                                        language = language,
                                        grade = grade,
                                        lesson = lesson,
                                        store = store,
                                        logStore = logStore,
                                        customise = customiseSettings,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable(
                                    "math/{grade}/{lesson}",
                                    arguments = listOf(
                                        navArgument("grade") { type = NavType.IntType },
                                        navArgument("lesson") { type = NavType.IntType },
                                    ),
                                ) { backStack ->
                                    val grade = backStack.arguments?.getInt("grade") ?: 0
                                    val lesson = backStack.arguments?.getInt("lesson") ?: 0
                                    MathScreen(
                                        s = s,
                                        language = language,
                                        grade = grade,
                                        lesson = lesson,
                                        store = store,
                                        logStore = logStore,
                                        customise = customiseSettings,
                                        onBack = { nav.popBackStack() },
                                        onHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                                    )
                                }
                                composable("store") {
                                    StoreScreen(
                                        s = s,
                                        language = language,
                                        billing = billing,
                                        store = store,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                        purchasesDisabled = risks.isNotEmpty(),
                                    )
                                }
                                // ---------- Brain games ----------
                                composable("brain") {
                                    BrainHomeScreen(
                                        s = s,
                                        onBack = { nav.popBackStack() },
                                        onGame = { game -> nav.navigate("brainStages/${game.key}") },
                                    )
                                }
                                composable(
                                    "brainStages/{game}",
                                    arguments = listOf(navArgument("game") { type = NavType.StringType }),
                                ) { backStack ->
                                    val key = backStack.arguments?.getString("game") ?: "memory"
                                    val game = BrainGame.entries.firstOrNull { it.key == key }
                                        ?: BrainGame.MEMORY
                                    BrainStagesScreen(
                                        s = s,
                                        game = game,
                                        store = store,
                                        onBack = { nav.popBackStack() },
                                        onStage = { stage -> nav.navigate("brainPlay/${game.key}/$stage") },
                                        onStore = { nav.navigate("store") },
                                    )
                                }
                                composable(
                                    "brainPlay/{game}/{stage}",
                                    arguments = listOf(
                                        navArgument("game") { type = NavType.StringType },
                                        navArgument("stage") { type = NavType.IntType },
                                    ),
                                ) { backStack ->
                                    val key = backStack.arguments?.getString("game") ?: "memory"
                                    val game = BrainGame.entries.firstOrNull { it.key == key }
                                        ?: BrainGame.MEMORY
                                    val stage = backStack.arguments?.getInt("stage") ?: 0
                                    BrainGameScreen(
                                        s = s,
                                        game = game,
                                        stage = stage,
                                        store = store,
                                        logStore = logStore,
                                        customise = customiseSettings,
                                        onBack = { nav.popBackStack() },
                                        onHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                                    )
                                }
                                // ---------- Stories & Books ----------
                                composable("stories") {
                                    StoryListScreen(
                                        s = s,
                                        language = language,
                                        store = store,
                                        onBack = { nav.popBackStack() },
                                        onStory = { story -> nav.navigate("storyReader/${story.id}") },
                                    )
                                }
                                composable(
                                    "storyReader/{storyId}",
                                    arguments = listOf(navArgument("storyId") { type = NavType.StringType }),
                                ) { backStack ->
                                    val storyId = backStack.arguments?.getString("storyId") ?: ""
                                    val story = stories.firstOrNull { it.id == storyId }
                                    if (story != null) {
                                        StoryReaderScreen(
                                            s = s,
                                            language = language,
                                            story = story,
                                            store = store,
                                            logStore = logStore,
                                            soundEnabled = customiseSettings.soundEnabled,
                                            speechRate = customiseSettings.speechRate,
                                            onBack = { nav.popBackStack() },
                                            onHome = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                                        )
                                    }
                                }
                                // ---------- Religious ----------
                                composable("religious") {
                                    ReligiousHomeScreen(
                                        s = s,
                                        language = language,
                                        onBook = { book ->
                                            when (book) {
                                                ReligiousBook.QURAN -> nav.navigate("quran")
                                                ReligiousBook.NAHJ -> nav.navigate("nahj")
                                                ReligiousBook.MAFATIH -> nav.navigate("mafatih")
                                            }
                                        },
                                        onWudu = { nav.navigate("ritual/wudu") },
                                        onPrayer = { nav.navigate("ritual/prayer") },
                                        onProphets = { nav.navigate("prophets") },
                                        onEthics = { nav.navigate("ethics") },
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("quran") {
                                    QuranListScreen(
                                        s = s,
                                        language = language,
                                        onSurah = { surah -> nav.navigate("quranReader/${surah.number}") },
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable(
                                    "quranReader/{surah}",
                                    arguments = listOf(navArgument("surah") { type = NavType.IntType }),
                                ) { backStack ->
                                    val number = backStack.arguments?.getInt("surah") ?: 1
                                    val surah = quranSurahs.firstOrNull { it.number == number }
                                    if (surah != null) {
                                        QuranReaderScreen(
                                            s = s,
                                            language = language,
                                            surah = surah,
                                            store = store,
                                            logStore = logStore,
                                            soundEnabled = customiseSettings.soundEnabled,
                                            speechRate = customiseSettings.speechRate,
                                            onBack = { nav.popBackStack() },
                                        )
                                    }
                                }
                                composable("nahj") {
                                    NahjListScreen(s = s, language = language, onBack = { nav.popBackStack() })
                                }
                                composable("mafatih") {
                                    MafatihListScreen(s = s, language = language, onBack = { nav.popBackStack() })
                                }
                                composable(
                                    "ritual/{kind}",
                                    arguments = listOf(navArgument("kind") { type = NavType.StringType }),
                                ) { backStack ->
                                    val kind = backStack.arguments?.getString("kind") ?: "wudu"
                                    RitualScreen(
                                        s = s,
                                        language = language,
                                        kind = kind,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("prophets") {
                                    ProphetsScreen(s = s, language = language, onBack = { nav.popBackStack() })
                                }
                                composable("ethics") {
                                    EthicsScreen(
                                        s = s,
                                        language = language,
                                        store = store,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                // ---------- Videos ----------
                                composable("videos") {
                                    VideoListScreen(
                                        s = s,
                                        language = language,
                                        onBack = { nav.popBackStack() },
                                        onVideo = { video -> nav.navigate("videoPlayer/${video.id}") },
                                    )
                                }
                                composable(
                                    "videoPlayer/{videoId}",
                                    arguments = listOf(navArgument("videoId") { type = NavType.StringType }),
                                ) { backStack ->
                                    val videoId = backStack.arguments?.getString("videoId") ?: ""
                                    val video = videoLessons.firstOrNull { it.id == videoId }
                                    if (video != null) {
                                        VideoPlayerScreen(
                                            video = video,
                                            s = s,
                                            language = language,
                                            customise = customiseSettings,
                                            onBack = { nav.popBackStack() },
                                        )
                                    }
                                }
                                // ---------- Drawing ----------
                                composable("drawing") {
                                    DrawingHomeScreen(
                                        s = s,
                                        onBack = { nav.popBackStack() },
                                        onFreeDraw = {
                                            continueDrawing = null
                                            nav.navigate("freedraw")
                                        },
                                        onColoring = { nav.navigate("coloring") },
                                        onGallery = { nav.navigate("gallery") },
                                    )
                                }
                                composable("freedraw") {
                                    FreeDrawScreen(
                                        s = s,
                                        drawingStore = drawingStore,
                                        progressStore = store,
                                        logStore = logStore,
                                        background = continueDrawing?.second,
                                        existingId = continueDrawing?.first?.id,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("coloring") {
                                    ColoringScreen(
                                        s = s,
                                        language = language,
                                        drawingStore = drawingStore,
                                        progressStore = store,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("gallery") {
                                    GalleryScreen(
                                        s = s,
                                        drawingStore = drawingStore,
                                        onBack = { nav.popBackStack() },
                                        onContinue = { drawing, bitmap ->
                                            continueDrawing = drawing to bitmap
                                            nav.navigate("freedraw")
                                        },
                                    )
                                }
                                // ---------- Customise ----------
                                composable("customise") {
                                    CustomiseScreen(
                                        s = s,
                                        customiseStore = customiseStore,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                // ---------- Parent area (always behind the gate) ----------
                                composable("parentGate") {
                                    ParentGateScreen(
                                        s = s,
                                        onBack = { nav.popBackStack() },
                                        onPassed = {
                                            nav.navigate("parentHome") {
                                                popUpTo("parentGate") { inclusive = true }
                                            }
                                        },
                                    )
                                }
                                composable("parentHome") {
                                    ParentHomeScreen(
                                        s = s,
                                        language = language,
                                        risks = risks,
                                        onSettings = { nav.navigate("parentSettings") },
                                        onLog = { nav.navigate("parentLog") },
                                        onReport = { nav.navigate("parentReport") },
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("worksheets") {
                                    WorksheetScreen(
                                        s = s,
                                        language = language,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("placement") {
                                    PlacementScreen(
                                        s = s,
                                        language = language,
                                        store = store,
                                        onGrades = {
                                            nav.popBackStack()
                                            nav.navigate("grades/math")
                                        },
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("parentReport") {
                                    ParentReportScreen(
                                        s = s,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("parentSettings") {
                                    ParentSettingsScreen(
                                        s = s,
                                        store = store,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                        onSetPin = { nav.navigate("pinSetup") },
                                    )
                                }
                                composable("parentLog") {
                                    ParentLogScreen(
                                        s = s,
                                        language = language,
                                        logStore = logStore,
                                        onBack = { nav.popBackStack() },
                                    )
                                }
                                composable("pinSetup") {
                                    PinSetupScreen(
                                        strings = s,
                                        secureStore = store.secureStore,
                                        onBack = { nav.popBackStack() },
                                        onDone = { nav.popBackStack() },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
