package app.solina.kids.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.ui.theme.SquircleShape
import kotlin.random.Random

/**
 * Joy & Play — the design law for the whole app.
 *
 * Mascot: Lino the fox (🦊 "لینو"). He encourages the child, celebrates
 * successes, and gently guides on mistakes — never blames. On a wrong
 * answer there is NO sad sound and NO harsh red — only Lino smiling and
 * saying "try again".
 *
 * Celebration: after every correct answer a star pops; after finishing a
 * stage a bigger confetti celebration with balloons. All motion respects
 * the animations switch in Customise (for sensitive kids).
 */

enum class MascotMood {
    HAPPY,      // smiling, celebrating
    ENCOURAGE,  // gentle "try again"
    THINKING,   // thinking / waiting
    WAVE,       // greeting
}

@Composable
fun Mascot(
    mood: MascotMood,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val emoji = when (mood) {
        MascotMood.HAPPY -> "🦊🎉"
        MascotMood.ENCOURAGE -> "🦊💛"
        MascotMood.THINKING -> "🦊🤔"
        MascotMood.WAVE -> "🦊👋"
    }
    var angle = 0f
    if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "mascot-wiggle")
        val wiggle by transition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(600),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "wiggle",
        )
        angle = wiggle
    }
    Text(
        text = emoji,
        fontSize = 56.sp,
        modifier = modifier.rotate(angle),
    )
}

/** Mascot + a speech bubble with his message. */
@Composable
fun MascotBubble(
    mood: MascotMood,
    message: String,
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Mascot(mood, animationsEnabled)
        Card(
            shape = SquircleShape(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.padding(start = 8.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

/** Falling confetti (stars + dots) for finishing a stage. Static when animations are off. */
@Composable
fun Celebration(
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val pieces = remember {
        List(40) {
            ConfettiPiece(
                x = Random.nextFloat(),
                delay = Random.nextFloat(),
                color = listOf(
                    Color(0xFF7C4DFF), Color(0xFFFF6EC7), Color(0xFFFFC93C),
                    Color(0xFF3DDC84), Color(0xFF40C4FF), Color(0xFFFF8A3C),
                ).random(),
                size = Random.nextFloat() * 14f + 6f,
                star = Random.nextBoolean(),
            )
        }
    }
    var progress = 0f
    if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "confetti")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000),
                repeatMode = RepeatMode.Restart,
            ),
            label = "fall",
        )
        progress = p
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        for (piece in pieces) {
            val y = ((piece.delay + progress) % 1f) * h
            val x = piece.x * w
            if (piece.star) {
                drawCircle(color = piece.color, radius = piece.size / 2, center = androidx.compose.ui.geometry.Offset(x, y))
            } else {
                drawCircle(color = piece.color, radius = piece.size / 2, center = androidx.compose.ui.geometry.Offset(x, y))
            }
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val delay: Float,
    val color: Color,
    val size: Float,
    val star: Boolean,
)

/** A garden that grows with the child's total stars (collection mechanic). */
@Composable
fun GardenBadge(totalStars: Int, modifier: Modifier = Modifier) {
    val (emoji, _) = when {
        totalStars >= 30 -> "🌳🦊" to 3
        totalStars >= 15 -> "🌷🌼" to 2
        totalStars >= 5 -> "🌱🌸" to 1
        else -> "🌱" to 0
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(text = emoji, fontSize = 48.sp)
    }
}
