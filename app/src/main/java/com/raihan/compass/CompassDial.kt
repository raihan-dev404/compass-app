package com.raihan.compass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * The rotating dial (tick ring + labels) with a fixed needle on top.
 * [heading] is read while drawing, so only the canvas redraws on each frame.
 */
@Composable
fun CompassDial(side: Dp, heading: () -> Float, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current

    // Labels are measured once (not every frame).
    val labels = remember(scheme, side, density) {
        val cardinals = mapOf(0 to "N", 90 to "E", 180 to "S", 270 to "W")
        (0 until 360 step 30).map { deg ->
            val cardinal = cardinals[deg]
            val color = when {
                deg == 0 -> scheme.error
                cardinal != null -> scheme.onSurface
                else -> scheme.onSurfaceVariant
            }
            val fontSize = with(density) {
                (if (cardinal != null) side * 0.085f else side * 0.04f).toSp()
            }
            deg to (measurer.measure(
                text = cardinal ?: "$deg",
                style = TextStyle(
                    fontSize = fontSize,
                    fontWeight = if (cardinal != null) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = color,
                    fontFeatureSettings = "tnum",
                ),
            ) to (cardinal != null))
        }
    }

    Canvas(modifier.size(side)) {
        val h = heading()
        val c = center
        val r = size.minDimension / 2f - 14.dp.toPx()

        // Soft dial background
        drawCircle(scheme.surfaceContainerHigh, r, c)
        drawCircle(scheme.surfaceContainerLow, r * 0.55f, c)
        drawCircle(scheme.outlineVariant, r, c, style = Stroke(width = 2.dp.toPx()))

        // ---- Rotating part ----
        rotate(degrees = -h, pivot = c) {
            for (deg in 0 until 360 step 5) {
                val isCardinal = deg % 90 == 0
                val isMajor = deg % 30 == 0
                val len = (if (isCardinal) 20.dp else if (isMajor) 15.dp else 8.dp).toPx()
                val width = (if (isCardinal) 4.dp else if (isMajor) 2.6.dp else 1.6.dp).toPx()
                val color = when {
                    deg == 0 -> scheme.error
                    isMajor -> scheme.onSurface
                    else -> scheme.onSurfaceVariant.copy(alpha = 0.6f)
                }
                val a = Math.toRadians(deg.toDouble())
                val dir = Offset(sin(a).toFloat(), -cos(a).toFloat())
                val outer = c + dir * (r - 10.dp.toPx())
                val inner = c + dir * (r - 10.dp.toPx() - len)
                drawLine(color, inner, outer, strokeWidth = width, cap = StrokeCap.Round)
            }

            // Labels sit just inside the ticks and rotate with the dial.
            for ((deg, pair) in labels) {
                val (layout, isCardinal) = pair
                rotate(degrees = deg.toFloat(), pivot = c) {
                    val inset = (if (isCardinal) 38.dp else 36.dp).toPx()
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(c.x - layout.size.width / 2f, c.y - r + inset),
                    )
                }
            }
        }

        // ---- Fixed part: needle + rim arrow ----
        val needleLen = r * 0.5f
        val tail = r * 0.2f
        val w = r * 0.075f

        val head = Path().apply {
            moveTo(c.x, c.y - needleLen)
            lineTo(c.x + w, c.y)
            lineTo(c.x - w, c.y)
            close()
        }
        drawPath(head, scheme.primary)

        val back = Path().apply {
            moveTo(c.x, c.y + tail)
            lineTo(c.x + w, c.y)
            lineTo(c.x - w, c.y)
            close()
        }
        drawPath(back, scheme.outline.copy(alpha = 0.8f))

        drawCircle(scheme.surface, w * 0.95f, c)
        drawCircle(scheme.primary, w * 0.55f, c)

        val marker = Path().apply {
            moveTo(c.x, c.y - r + 6.dp.toPx())
            lineTo(c.x + 9.dp.toPx(), c.y - r - 8.dp.toPx())
            lineTo(c.x - 9.dp.toPx(), c.y - r - 8.dp.toPx())
            close()
        }
        drawPath(marker, scheme.primary)
    }
}
