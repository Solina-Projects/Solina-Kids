package app.solina.kids.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AccentColor
import app.solina.kids.data.AppBackground
import app.solina.kids.data.AppFont
import app.solina.kids.data.AppStrings
import app.solina.kids.data.AppTheme
import app.solina.kids.data.CustomiseStore
import app.solina.kids.data.FontSize
import app.solina.kids.data.SECTION_COLORS
import app.solina.kids.data.SectionKey
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.sectionIcon
import app.solina.kids.ui.sectionIconChoices
import kotlinx.coroutines.launch

/**
 * Customise — open to kids too (big buttons, NOT behind the parent gate).
 * Purchase / parent settings stay behind the gate. Everything here is
 * stored in DataStore, applies instantly, and survives restarts.
 * Theme choices are shown as colour dots (no words), so the page needs no
 * translation for colour names.
 */

private fun sectionName(section: SectionKey, s: AppStrings): String = when (section) {
    SectionKey.READING -> s.reading
    SectionKey.WRITING -> s.writing
    SectionKey.MATH -> s.math
    SectionKey.BRAIN -> s.brainGames
    SectionKey.STORIES -> s.stories
    SectionKey.RELIGIOUS -> s.religious
    SectionKey.DRAWING -> s.drawing
}

@Composable
fun CustomiseScreen(
    s: AppStrings,
    customiseStore: CustomiseStore,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by customiseStore.settingsFlow.collectAsState(initial = app.solina.kids.data.CustomiseSettings())

    fun update(action: suspend () -> Unit) {
        scope.launch { action() }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("🎨 ${s.customise}", onBack)

        // ---- Font ----
        SectionHeader(s.font)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                AppFont.VAZIRMATN to "Vazirmatn",
                AppFont.ROUND to "Baloo 2",
                AppFont.SYSTEM to "System",
            ).forEach { (font, label) ->
                Card(
                    onClick = { update { customiseStore.setFont(font) } },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (settings.font == font) MaterialTheme.colorScheme.primaryContainer
                        else Color.White,
                    ),
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (settings.font == font) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(12.dp).align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(s.fontSize, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                FontSize.SMALL to s.sizeSmall,
                FontSize.MEDIUM to s.sizeMedium,
                FontSize.LARGE to s.sizeLarge,
                FontSize.EXTRA_LARGE to s.sizeExtraLarge,
            ).forEach { (size, label) ->
                Button(
                    onClick = { update { customiseStore.setFontSize(size) } },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        label,
                        fontWeight = if (settings.fontSize == size) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        ToggleRow(s.bold, settings.bold) { update { customiseStore.setBold(it) } }
        Spacer(Modifier.height(8.dp))
        Text(s.speechRate, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.75f, 1.0f, 1.25f).forEach { rate ->
                Button(
                    onClick = { update { customiseStore.setSpeechRate(rate) } },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        "${rate}×",
                        fontWeight = if (settings.speechRate == rate) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }

        // ---- Theme (colour dots only — no words to translate) ----
        SectionHeader(s.themes)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                AppTheme.PURPLE to Color(0xFF7C4DFF),
                AppTheme.BLUE to Color(0xFF1E88E5),
                AppTheme.GREEN to Color(0xFF2E9E5B),
                AppTheme.PINK to Color(0xFFE91E63),
                AppTheme.ORANGE to Color(0xFFEF6C00),
                AppTheme.DARK to Color(0xFF121212),
            ).forEach { (theme, color) ->
                ColorDot(
                    color = color,
                    selected = settings.theme == theme,
                    onClick = { update { customiseStore.setTheme(theme) } },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(s.accentColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccentColor.entries.forEach { accent ->
                ColorDot(
                    color = accent.color,
                    selected = settings.accent == accent,
                    onClick = { update { customiseStore.setAccent(accent) } },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(s.backgroundColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppBackground.entries.forEach { bg ->
                ColorDot(
                    color = bg.color,
                    selected = settings.background == bg,
                    onClick = { update { customiseStore.setBackground(bg) } },
                )
            }
        }

        // ---- Per-section card colour + icon ----
        SectionHeader(s.sectionColor)
        SectionKey.entries.forEach { section ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(sectionName(section, s), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SECTION_COLORS.forEach { color ->
                            ColorDot(
                                color = color,
                                selected = settings.sectionColors[section] == color,
                                onClick = { update { customiseStore.setSectionColor(section, color) } },
                                size = 36,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        sectionIconChoices(section).forEachIndexed { idx, icon ->
                            val selected = (settings.sectionIcons[section] ?: 0) == idx
                            Card(
                                onClick = { update { customiseStore.setSectionIcon(section, idx) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else Color(0xFFF0F0F0),
                                ),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.padding(10.dp).size(28.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---- Sound / music / animations ----
        ToggleRow(s.sound, settings.soundEnabled) { update { customiseStore.setSound(it) } }
        ToggleRow(s.music, settings.musicEnabled) { update { customiseStore.setMusic(it) } }
        ToggleRow(s.animations, settings.animationsEnabled) { update { customiseStore.setAnimations(it) } }

        Spacer(Modifier.height(16.dp))
        KidButton(text = "↩️ ${s.resetDefaults}", onClick = { update { customiseStore.resetToDefaults() } })
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Spacer(Modifier.height(16.dp))
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ColorDot(color: Color, selected: Boolean, onClick: () -> Unit, size: Int = 48) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFCCCCCC),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Text("✓", color = Color.White)
        }
    }
}
