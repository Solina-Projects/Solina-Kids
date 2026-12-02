package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.BRAIN_STAGES
import app.solina.kids.data.BrainGame
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.LogKind
import app.solina.kids.data.MEMORY_SYMBOLS
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.attentionRoundFor
import app.solina.kids.data.brainStageDifficulty
import app.solina.kids.data.isBrainStageUnlocked
import app.solina.kids.data.logicQuestionFor
import app.solina.kids.data.memoryPairsForStage
import app.solina.kids.data.patternQuestionFor
import app.solina.kids.data.starsForScore
import app.solina.kids.ui.Celebration
import app.solina.kids.ui.MascotBubble
import app.solina.kids.ui.MascotMood
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun brainGameTitle(game: BrainGame, s: AppStrings): String = when (game) {
    BrainGame.MEMORY -> s.memoryGame
    BrainGame.PATTERN -> s.patternGame
    BrainGame.ATTENTION -> s.attentionGame
    BrainGame.LOGIC -> s.logicGame
}

fun brainGameDesc(game: BrainGame, s: AppStrings): String = when (game) {
    BrainGame.MEMORY -> s.memoryDesc
    BrainGame.PATTERN -> s.patternDesc
    BrainGame.ATTENTION -> s.attentionDesc
    BrainGame.LOGIC -> s.logicDesc
}

fun brainGameEmoji(game: BrainGame): String = when (game) {
    BrainGame.MEMORY -> "🃏"
    BrainGame.PATTERN -> "🔶"
    BrainGame.ATTENTION -> "👀"
    BrainGame.LOGIC -> "🧩"
}

fun difficultyLabel(difficulty: Int, s: AppStrings): String = when (difficulty) {
    0 -> s.easyAge
    1 -> s.mediumAge
    else -> s.hardAge
}

/** Brain games home: 4 game cards (extracurricular, no grade). */
@Composable
fun BrainHomeScreen(s: AppStrings, onBack: () -> Unit, onGame: (BrainGame) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(s.brainGames, onBack, worldEmoji = "🧠")
        Text(s.brainDesc, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(BrainGame.entries) { game ->
                Card(
                    onClick = { onGame(game) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(brainGameEmoji(game), fontSize = 48.sp)
                        Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                            Text(brainGameTitle(game, s), style = MaterialTheme.typography.titleLarge)
                            Text(brainGameDesc(game, s), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

/** Stage picker for one brain game: 6 stages, first 3 free, rest Unlock All. */
@Composable
fun BrainStagesScreen(
    s: AppStrings,
    game: BrainGame,
    store: ProgressStore,
    onBack: () -> Unit,
    onStage: (Int) -> Unit,
    onStore: () -> Unit,
) {
    val purchased by store.purchasedFlow.collectAsState(initial = emptySet())
    var starsMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    LaunchedEffect(game) {
        val stars = mutableMapOf<Int, Int>()
        for (stage in 0 until BRAIN_STAGES) stars[stage] = store.brainStarsFor(game, stage)
        starsMap = stars
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(brainGameTitle(game, s), onBack, worldEmoji = brainGameEmoji(game))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items((0 until BRAIN_STAGES).toList()) { stage ->
                val unlocked = isBrainStageUnlocked(purchased, stage)
                val stars = starsMap[stage] ?: 0
                Card(
                    onClick = { if (unlocked) onStage(stage) else onStore() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Color.White else Color(0xFFEDEDED),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${s.stage} ${stage + 1}", style = MaterialTheme.typography.titleLarge)
                            Text(
                                difficultyLabel(brainStageDifficulty(stage), s),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            StarRow(stars)
                        }
                        if (unlocked) {
                            androidx.compose.material3.Icon(
                                Icons.Filled.PlayArrow, null, tint = SolinaPurple,
                                modifier = Modifier.size(36.dp),
                            )
                        } else {
                            androidx.compose.material3.Icon(
                                Icons.Filled.Lock, s.locked, tint = Color.Gray,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One brain game stage. */
@Composable
fun BrainGameScreen(
    s: AppStrings,
    game: BrainGame,
    stage: Int,
    store: ProgressStore,
    logStore: ActivityLogStore,
    customise: CustomiseSettings,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val startTime = remember { System.currentTimeMillis() }
    fun finish(score: Int, total: Int, mismatches: Int = 0) {
        val stars = if (game == BrainGame.MEMORY) {
            when {
                mismatches <= 2 -> 3
                mismatches <= 5 -> 2
                else -> 1
            }
        } else {
            starsForScore(score, total)
        }
        val seconds = (System.currentTimeMillis() - startTime) / 1000
        scope.launch {
            store.saveBrainStars(game, stage, stars)
            logStore.log(
                LogKind.BRAIN, "brain",
                "${brainGameTitle(game, s)} — ${s.stage} ${stage + 1} — $score/$total — ${seconds}s",
                stars = stars,
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(
            "${brainGameTitle(game, s)} — ${s.stage} ${stage + 1}",
            onBack,
            worldEmoji = brainGameEmoji(game),
        )
        when (game) {
            BrainGame.MEMORY -> MemoryGame(s, stage, customise.animationsEnabled, onFinish = { mismatches ->
                finish(0, 0, mismatches)
            }, onHome)
            BrainGame.PATTERN -> QuizGame(
                s, stage, customise.animationsEnabled,
                totalRounds = 6,
                question = { round -> patternQuestionFor(stage, round) },
                onFinish = { score, total -> finish(score, total) },
                onHome,
            )
            BrainGame.ATTENTION -> AttentionGame(s, stage, customise.animationsEnabled,
                onFinish = { score, total -> finish(score, total) }, onHome)
            BrainGame.LOGIC -> QuizGame(
                s, stage, customise.animationsEnabled,
                totalRounds = 6,
                question = { round ->
                    val lq = logicQuestionFor(stage, round)
                    // LogicQuestion has the same shape (prompt/options/answer).
                    app.solina.kids.data.PatternQuestion(listOf(lq.prompt), lq.options, lq.answer)
                },
                onFinish = { score, total -> finish(score, total) },
                onHome,
            )
        }
    }
}

@Composable
private fun GameFinish(
    s: AppStrings,
    score: Int,
    total: Int,
    stars: Int,
    animationsEnabled: Boolean,
    onHome: () -> Unit,
    onAgain: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Celebration(animationsEnabled)
        Text("🎉", fontSize = 64.sp)
        Text(s.greatJob, style = MaterialTheme.typography.displayMedium, color = SolinaPurple)
        if (total > 0) {
            Text("${s.score}: $score / $total", style = MaterialTheme.typography.headlineMedium)
        }
        StarRow(stars, modifier = Modifier.padding(12.dp))
        MascotBubble(MascotMood.HAPPY, s.greatJob, animationsEnabled)
        Spacer(Modifier.height(16.dp))
        KidButton(s.playAgain, onClick = onAgain)
        Spacer(Modifier.height(12.dp))
        KidButton(s.home, onClick = onHome, containerColor = SolinaGreen)
    }
}

/** Generic 6-round pick-the-answer game (pattern + logic). */
@Composable
private fun QuizGame(
    s: AppStrings,
    stage: Int,
    animationsEnabled: Boolean,
    totalRounds: Int,
    question: (Int) -> app.solina.kids.data.PatternQuestion,
    onFinish: (Int, Int) -> Unit,
    onHome: () -> Unit,
) {
    // PatternQuestion and LogicQuestion share shape (sequence/options/answer);
    // logic uses its own data class, so this handles PatternQuestion only.
    // LogicGame is routed here via an adapter below.
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }
    val q = remember(round) { question(round) }

    if (finished) {
        GameFinish(s, score, totalRounds, starsForScore(score, totalRounds), animationsEnabled, onHome) {
            round = 0; score = 0; picked = null; finished = false
        }
        return
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Text(s.questionOf(round + 1, totalRounds), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Text(q.sequence.joinToString("  "), fontSize = 40.sp, color = SolinaPurple, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(s.whichNext, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            q.options.forEach { option ->
                val isPicked = picked == option
                val bg = when {
                    !isPicked -> Color.White
                    option == q.answer -> SolinaGreen
                    else -> Color(0xFFFFE0B2)
                }
                Card(
                    onClick = {
                        if (picked == null) {
                            picked = option
                            if (option == q.answer) score++
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    modifier = Modifier.size(88.dp),
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(option, fontSize = 36.sp, color = if (isPicked && option == q.answer) Color.White else SolinaPurple)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        if (picked != null) {
            if (picked == q.answer) Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            else MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, animationsEnabled)
            Spacer(Modifier.height(16.dp))
            KidButton(
                text = if (round == totalRounds - 1) s.done else s.next,
                onClick = {
                    if (round == totalRounds - 1) {
                        onFinish(score, totalRounds)
                        finished = true
                    } else {
                        round++
                        picked = null
                    }
                },
            )
        }
    }
}

/** Memory match: flip cards, find pairs. */
@Composable
private fun MemoryGame(
    s: AppStrings,
    stage: Int,
    animationsEnabled: Boolean,
    onFinish: (Int) -> Unit,
    onHome: () -> Unit,
) {
    val pairs = memoryPairsForStage(stage)
    val cards = remember(stage) {
        (MEMORY_SYMBOLS.take(pairs) + MEMORY_SYMBOLS.take(pairs)).shuffled()
    }
    var flipped by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var matched by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var mismatches by remember { mutableIntStateOf(0) }
    var lock by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            lock = true
            delay(700)
            val (a, b) = flipped.toList()
            if (cards[a] == cards[b]) {
                matched = matched + a + b
            } else {
                mismatches++
            }
            flipped = emptySet()
            lock = false
            if (matched.size == cards.size) {
                onFinish(mismatches)
                finished = true
            }
        }
    }

    if (finished) {
        val stars = when {
            mismatches <= 2 -> 3
            mismatches <= 5 -> 2
            else -> 1
        }
        GameFinish(s, 0, 0, stars, animationsEnabled, onHome) {
            flipped = emptySet(); matched = emptySet(); mismatches = 0; finished = false
        }
        return
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(s.findPairs, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (cards.size <= 6) 2 else 3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(cards) { index, symbol ->
                val faceUp = index in flipped || index in matched
                Card(
                    onClick = {
                        if (!lock && !faceUp) flipped = flipped + index
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (faceUp) Color.White else SolinaPurple,
                    ),
                    modifier = Modifier.size(96.dp),
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(if (faceUp) symbol else "❓", fontSize = 44.sp)
                    }
                }
            }
        }
    }
}

/** Attention: tap the one different emoji. */
@Composable
private fun AttentionGame(
    s: AppStrings,
    stage: Int,
    animationsEnabled: Boolean,
    onFinish: (Int, Int) -> Unit,
    onHome: () -> Unit,
) {
    val totalRounds = 6
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }
    val current = remember(round) { attentionRoundFor(stage) }

    if (finished) {
        GameFinish(s, score, totalRounds, starsForScore(score, totalRounds), animationsEnabled, onHome) {
            round = 0; score = 0; picked = null; finished = false
        }
        return
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Text(s.questionOf(round + 1, totalRounds), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Text(s.findDifferent, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(20.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(current.items) { index, emoji ->
                val isPicked = picked == index
                val bg = when {
                    !isPicked -> Color.White
                    index == current.oddIndex -> SolinaGreen
                    else -> Color(0xFFFFE0B2)
                }
                Card(
                    onClick = {
                        if (picked == null) {
                            picked = index
                            if (index == current.oddIndex) score++
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    modifier = Modifier.size(96.dp),
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(emoji, fontSize = 44.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (picked != null) {
            if (picked == current.oddIndex) Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            else MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, animationsEnabled)
            Spacer(Modifier.height(16.dp))
            KidButton(
                text = if (round == totalRounds - 1) s.done else s.next,
                onClick = {
                    if (round == totalRounds - 1) {
                        onFinish(score, totalRounds)
                        finished = true
                    } else {
                        round++
                        picked = null
                    }
                },
            )
        }
    }
}
