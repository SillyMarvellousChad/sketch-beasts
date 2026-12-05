package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import kotlin.math.abs
import kotlin.math.roundToInt

/** World units per metre (with 980 units/s² gravity, a unit is about a centimetre). */
internal const val UNITS_PER_METRE = 100.0

/** Tenths in one metre or one second, for showing numbers with one decimal place. */
private const val TENTHS = 10

/** How labels on the paper look. */
internal val LABEL_STYLE = TextStyle(color = INK_COLOR, fontSize = 11.sp)

/** Where [particle] appears on screen, in pixels, before any camera move. One world unit is one dp. */
internal fun DrawScope.toScreen(particle: Particle): Offset = Offset(particle.x.toFloat() * density, particle.y.toFloat() * density)

/** A distance in world units as metres with one decimal place, like "3.1 m". */
internal fun metres(units: Double): String {
    val tenths = (units / UNITS_PER_METRE * TENTHS).roundToInt()
    val sign = if (tenths < 0) "-" else ""
    return "$sign${abs(tenths) / TENTHS}.${abs(tenths) % TENTHS} m"
}

/** How people say the first places. After these, it's 4th, 5th and so on. */
private val FIRST_PLACES = listOf("1st", "2nd", "3rd")

/** A place as people say it: 1st, 2nd, 3rd, 4th. */
internal fun ordinal(place: Int): String = FIRST_PLACES.getOrElse(place - 1) { "${place}th" }

/** A time given in tenths of a second, like "18.3 s". */
internal fun tenthsText(tenths: Int): String = "${tenths / TENTHS}.${tenths % TENTHS} s"

/** A time in seconds with one decimal place, rounded down like a stopwatch, like "18.3 s". */
internal fun secondsText(seconds: Double): String = tenthsText((seconds * TENTHS).toInt())

/** Draws googly eyes: white with an ink rim, and a black pupil wherever it has rolled to. */
internal fun DrawScope.drawEyes(eyes: GooglyEyes) {
    val rim = Stroke(width = 2.dp.toPx())
    val eyeRadius = GooglyEyes.EYE_RADIUS.toFloat() * density
    val pupilRadius = GooglyEyes.PUPIL_RADIUS.toFloat() * density
    for (eye in eyes.eyes) {
        val middle = Offset(eye.centerX.toFloat() * density, eye.centerY.toFloat() * density)
        drawCircle(Color.White, eyeRadius, middle)
        drawCircle(INK_COLOR, eyeRadius, middle, style = rim)
        drawCircle(INK_COLOR, pupilRadius, Offset(eye.pupilX.toFloat() * density, eye.pupilY.toFloat() * density))
    }
}

/** Draws the creature's strokes as smooth ink lines through its particles. */
internal fun DrawScope.drawCreature(
    creature: Creature,
    color: Color = INK_COLOR,
) {
    val ink = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (chain in creature.inkChains) {
        val path =
            Path().apply {
                val start = toScreen(chain.first())
                moveTo(start.x, start.y)
                for (particle in chain.drop(1)) {
                    val point = toScreen(particle)
                    lineTo(point.x, point.y)
                }
            }
        drawPath(path, color, style = ink)
    }
}

/** A little flag labelled [label], on a pole standing at [foot]. */
internal fun DrawScope.drawFlag(
    foot: Offset,
    label: String,
    textMeasurer: TextMeasurer,
) {
    val poleTop = foot.y - 48.dp.toPx()
    drawLine(INK_COLOR, foot, Offset(foot.x, poleTop), strokeWidth = 2.dp.toPx())
    val flag =
        Path().apply {
            moveTo(foot.x, poleTop)
            lineTo(foot.x + 18.dp.toPx(), poleTop + 7.dp.toPx())
            lineTo(foot.x, poleTop + 14.dp.toPx())
            close()
        }
    drawPath(flag, INK_COLOR)
    drawLabel(textMeasurer, label, centreX = foot.x, top = poleTop - 16.dp.toPx())
}

/**
 * Draws [text] centred on [centreX]. The text is measured first with no width limit:
 * drawing it directly would squeeze it into the space between its position and the
 * canvas edge, and with the camera moved far along that space can shrink to nothing,
 * wrapping "best" one letter per line.
 */
internal fun DrawScope.drawLabel(
    textMeasurer: TextMeasurer,
    text: String,
    centreX: Float,
    top: Float,
) {
    val layout = textMeasurer.measure(text, LABEL_STYLE)
    drawText(layout, topLeft = Offset(centreX - layout.size.width / 2f, top))
}
