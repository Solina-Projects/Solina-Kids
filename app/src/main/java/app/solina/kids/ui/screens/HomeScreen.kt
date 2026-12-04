package app.solina.kids.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.SectionKey
import app.solina.kids.data.Subject
import app.solina.kids.data.WeakLesson
import app.solina.kids.data.gradeName
import app.solina.kids.ui.GardenBadge
import app.solina.kids.ui.Mascot
import app.solina.kids.ui.MascotBubble
import app.solina.kids.ui.MascotMood
import app.solina.kids.ui.sectionIcon
import app.solina.kids.ui.theme.GlassCard
import app.solina.kids.ui.theme.WaveDivider
import app.solina.kids.ui.theme.WaveHeader
import app.solina.kids.ui.theme.solinaGradientBackground

/**
 * Home — Solina design language in full:
 * expressive purple + frosted-glass squircle cards on a soft gradient,
 * a fluid wave at the top, Lino the fox waving, and the garden that grows
 * with the child's total stars. Each section keeps its own world feel
 * (reading 🌳 forest, writing 🌊 sea, math 🚀 space) inside one Solina theme.
 * Section colours/icons come from Customise — the design bends to the
 * child's choices instead of breaking.
 */
@Composable
fun HomeScreen(
    s: AppStrings,
    language: AppLanguage,
    store: ProgressStore,
    customise: CustomiseSettings,
    onSubject: (Subject) -> Unit,
    onBrain: () -> Unit,
    onStories: () -> Unit,
    onReligious: () -> Unit,
    onDrawing: () -> Unit,
    onVideos: () -> Unit,
    onCustomise: () -> Unit,
    onParent: () -> Unit,
    onChangeLanguage: () -> Unit,
    onReview: (WeakLesson) -> Unit = {},
    onPlacement: () -> Unit = {},
    onWorksheets: () -> Unit = {},
) {
    val totalStars by store.totalStarsFlow.collectAsState(initial = 0)
    val weakLessons by store.weakLessonsFlow.collectAsState(initial = emptyList())
    val placement by store.placementFlow.collectAsState(initial = null)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .solinaGradientBackground(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            WaveHeader(animationsEnabled = customise.animationsEnabled)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top row: parent lock, customise palette, language.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(onClick = onParent) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = s.parentGateTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    IconButton(onClick = onCustomise) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = s.customise,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    IconButton(onClick = onChangeLanguage) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = s.changeLanguage,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                // Lino the fox waves hello.
                Mascot(MascotMood.WAVE, customise.animationsEnabled)
                MascotBubble(MascotMood.WAVE, "🦊 ${s.helpMascot}", customise.animationsEnabled)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = s.appName,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(s.tagline, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))

                // My Garden — grows with total stars.
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GardenBadge(totalStars)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                s.myGarden,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "⭐ $totalStars",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onPlacement) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            s.findMyLevel,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        placement?.let {
                            Text(
                                "${s.yourLevelIs} ${gradeName(language, it)}",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onWorksheets) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            s.worksheets,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (weakLessons.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                "🔁 ${s.reviewTitle}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            weakLessons.forEach { weak ->
                                val subjectName = when (weak.subject) {
                                    Subject.READING -> "🌳 ${s.reading}"
                                    Subject.WRITING -> "🌊 ${s.writing}"
                                    Subject.MATH -> "🔢 ${s.math}"
                                }
                                TextButton(onClick = { onReview(weak) }) {
                                    Text(
                                        "$subjectName — ${gradeName(language, weak.grade)} — ${s.lesson} ${weak.lesson + 1}  ${"⭐".repeat(weak.stars)}",
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                WaveDivider()
                Spacer(Modifier.height(12.dp))

                // The 7 sections + videos, each its own world.
                SectionCard(
                    emoji = "🌳",
                    title = s.reading,
                    desc = s.readingDesc,
                    section = SectionKey.READING,
                    customise = customise,
                    onClick = { onSubject(Subject.READING) },
                )
                SectionCard(
                    emoji = "🌊",
                    title = s.writing,
                    desc = s.writingDesc,
                    section = SectionKey.WRITING,
                    customise = customise,
                    onClick = { onSubject(Subject.WRITING) },
                )
                SectionCard(
                    emoji = "🚀",
                    title = s.math,
                    desc = s.mathDesc,
                    section = SectionKey.MATH,
                    customise = customise,
                    onClick = { onSubject(Subject.MATH) },
                )
                SectionCard(
                    emoji = "🧠",
                    title = s.brainGames,
                    desc = s.brainDesc,
                    section = SectionKey.BRAIN,
                    customise = customise,
                    onClick = onBrain,
                )
                SectionCard(
                    emoji = "📚",
                    title = s.stories,
                    desc = s.storiesDesc,
                    section = SectionKey.STORIES,
                    customise = customise,
                    onClick = onStories,
                )
                SectionCard(
                    emoji = "🕌",
                    title = s.religious,
                    desc = s.religiousDesc,
                    section = SectionKey.RELIGIOUS,
                    customise = customise,
                    onClick = onReligious,
                )
                SectionCard(
                    emoji = "🎨",
                    title = s.drawing,
                    desc = s.drawingDesc,
                    section = SectionKey.DRAWING,
                    customise = customise,
                    onClick = onDrawing,
                )
                SectionCard(
                    emoji = "🎬",
                    title = s.videos,
                    desc = s.videosDesc,
                    section = null,
                    customise = customise,
                    onClick = onVideos,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(
    emoji: String,
    title: String,
    desc: String,
    section: SectionKey?,
    customise: CustomiseSettings,
    onClick: () -> Unit,
) {
    val cardColor = section?.let { customise.sectionColors[it] }
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 40.sp)
            Column(modifier = Modifier.padding(start = 14.dp).weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(desc, style = MaterialTheme.typography.bodyMedium)
            }
            if (section != null) {
                Icon(
                    imageVector = sectionIcon(section, customise.sectionIcons[section] ?: 0),
                    contentDescription = null,
                    tint = cardColor ?: MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}
