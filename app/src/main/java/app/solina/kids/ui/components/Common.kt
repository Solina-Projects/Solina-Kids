package app.solina.kids.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AppStrings
import app.solina.kids.ui.theme.SolinaYellow
import app.solina.kids.ui.theme.SquircleShape

/** Current-language strings for small shared widgets (accessibility labels). */
val LocalAppStrings = staticCompositionLocalOf<AppStrings?> { null }

/** Big rounded button for kids: large text, tall hit area, grows a little when touched.
 *  Squircle shape (Solina design language), soft shadow via the button elevation. */
@Composable
fun KidButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        label = "kid-button-press",
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale),
        shape = SquircleShape(),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

/** 3-star display, filled = earned. */
@Composable
fun StarRow(stars: Int, modifier: Modifier = Modifier) {
    val label = LocalAppStrings.current?.starsEarned?.format(stars) ?: "$stars / 3"
    Row(
        modifier = modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(3) { i ->
            Icon(
                imageVector = if (i < stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (i < stars) SolinaYellow else Color(0xFFBDBDBD),
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

/** Simple top bar with a back arrow, an optional world emoji, and a title. */
@Composable
fun KidTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, worldEmoji: String = "") {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = LocalAppStrings.current?.back,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        if (worldEmoji.isNotEmpty()) {
            Text(worldEmoji, style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}
