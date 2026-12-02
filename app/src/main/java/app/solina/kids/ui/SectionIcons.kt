package app.solina.kids.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import app.solina.kids.data.SectionKey

/** 3 icon choices per home section (picked in Customise). */
fun sectionIconChoices(section: SectionKey): List<ImageVector> = when (section) {
    SectionKey.READING -> listOf(Icons.Filled.MenuBook, Icons.Filled.AutoStories, Icons.Filled.Book)
    SectionKey.WRITING -> listOf(Icons.Filled.Edit, Icons.Filled.Create, Icons.Filled.Draw)
    SectionKey.MATH -> listOf(Icons.Filled.Calculate, Icons.Filled.Functions, Icons.Filled.GridOn)
    SectionKey.BRAIN -> listOf(Icons.Filled.Psychology, Icons.Filled.Lightbulb, Icons.Filled.EmojiObjects)
    SectionKey.STORIES -> listOf(Icons.Filled.AutoStories, Icons.Filled.LibraryBooks, Icons.Filled.MenuBook)
    SectionKey.RELIGIOUS -> listOf(Icons.Filled.Star, Icons.Filled.Nightlight, Icons.Filled.Favorite)
    SectionKey.DRAWING -> listOf(Icons.Filled.Brush, Icons.Filled.Palette, Icons.Filled.ColorLens)
}

fun sectionIcon(section: SectionKey, index: Int): ImageVector {
    val choices = sectionIconChoices(section)
    return choices[index.coerceIn(0, choices.lastIndex)]
}
