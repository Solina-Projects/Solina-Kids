package app.solina.kids.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Solina design language — the same one as the other Solina apps:
 * expressive purple + frosted glass + fluid wave + squircle + Persian-first.
 *
 * - SQUIRCLE: cards and buttons use a superellipse (rounded square), not a
 *   plain rounded rectangle. [SquircleShape] draws it with a path.
 * - FROSTED GLASS: [GlassCard] is a translucent card with a soft light
 *   border, meant to sit on the gradient background. (Compose has no true
 *   backdrop blur, so translucency + border is the honest approximation.)
 * - FLUID WAVE: [WaveHeader] draws a soft animated wave at the top of
 *   Home; it freezes when animations are turned off in Customise.
 * - DYNAMIC COLOUR: the gradient + glass use the theme's primary colour,
 *   so a Customise theme change repaints the whole design language instead
 *   of breaking it. Dark and light both work — the glass stays translucent
 *   and the text stays on the theme's onSurface colour.
 */

// ---------- Squircle (superellipse, exponent 4) ----------

class SquircleShape(private val exponent: Float = 4f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val steps = 72
        for (i in 0..steps) {
            val t = (i.toFloat() / steps) * 2f * PI.toFloat()
            val c = cos(t)
            val s = sin(t)
            val x = cx + cx * signOf(c) * abs(c).pow(2f / exponent)
            val y = cy + cy * signOf(s) * abs(s).pow(2f / exponent)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }

    private fun signOf(v: Float): Float = if (v >= 0f) 1f else -1f
}

/** Solina corner system — squircle everywhere, bigger for bigger cards. */
object SolinaShapes {
    val small: Shape = SquircleShape()
    val medium: Shape = SquircleShape()
    val large: Shape = SquircleShape()
    /** Fallback rounded corners where a Shape is not accepted (e.g. some APIs). */
    val roundedSmall = RoundedCornerShape(16.dp)
    val roundedMedium = RoundedCornerShape(24.dp)
    val roundedLarge = RoundedCornerShape(32.dp)
}

// ---------- Frosted glass card ----------

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val container = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)
    val borderColor = Color.White.copy(alpha = 0.45f)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.border(1.dp, borderColor, SquircleShape()),
            shape = SquircleShape(),
            colors = CardDefaults.cardColors(containerColor = container),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) { content() }
    } else {
        Card(
            modifier = modifier.border(1.dp, borderColor, SquircleShape()),
            shape = SquircleShape(),
            colors = CardDefaults.cardColors(containerColor = container),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) { content() }
    }
}

// ---------- Gradient background ----------

/** Soft vertical gradient from the theme primary to the theme background. */
fun Modifier.solinaGradientBackground(): Modifier {
    return this.background(
        Brush.verticalGradient(
            listOf(
                SolinaPurple.copy(alpha = 0.16f),
                SolinaPink.copy(alpha = 0.08f),
                Color.Transparent,
            ),
        ),
    )
}

// ---------- Fluid wave header ----------

/**
 * Animated fluid wave for the top of Home. Two overlapping sine waves in
 * the theme's primary / secondary colours. Frozen when [animationsEnabled]
 * is false (Customise → animations off, for sensitive kids).
 */
@Composable
fun WaveHeader(
    modifier: Modifier = Modifier,
    height: Dp = 132.dp,
    animationsEnabled: Boolean = true,
) {
    val phase = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "wave")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave-phase",
        )
        p
    } else {
        0f
    }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(
        modifier = modifier.fillMaxWidth().height(height),
    ) {
        val w = size.width
        val h = size.height
        fun wavePath(amplitude: Float, baseY: Float, phaseShift: Float): Path {
            val path = Path()
            path.moveTo(0f, baseY)
            var x = 0f
            while (x <= w) {
                val y = baseY + amplitude * sin((x / w) * 2f * PI.toFloat() + phase + phaseShift)
                path.lineTo(x, y)
                x += 8f
            }
            path.lineTo(w, h)
            path.lineTo(0f, h)
            path.close()
            return path
        }
        drawPath(wavePath(h * 0.22f, h * 0.45f, 0f), secondary.copy(alpha = 0.35f))
        drawPath(wavePath(h * 0.28f, h * 0.62f, PI.toFloat()), primary.copy(alpha = 0.45f))
    }
}

/** Small decorative wave divider between sections. */
@Composable
fun WaveDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                    ),
                ),
            ),
    )
}
