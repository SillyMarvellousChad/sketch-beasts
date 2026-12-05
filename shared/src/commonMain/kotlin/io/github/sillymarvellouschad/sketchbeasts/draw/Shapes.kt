package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** A drag shorter than this, in pixels, is a slip of the finger, not a shape. */
private const val SMALLEST_SHAPE = 8f

/** How many points go round an oval. Enough to look round, few enough to stay quick. */
private const val OVAL_POINTS = 32

/** What the player draws with: freehand, or a shape they drag out, like in a paint program. */
enum class Tool {
    /** Freehand: the line follows the finger. */
    Pen,

    /** A straight line from where the drag starts to where it ends. */
    Line,

    /** A box with corners where the drag starts and ends. */
    Box,

    /** An oval that fills the drag, like a box with its corners rounded right off. */
    Oval,

    /** A triangle pointing up, filling the drag. */
    Triangle,
}

/**
 * The stroke [tool] makes when the player drags from [start] to [end], or null if the drag
 * was too small to be anything. The pen draws freely instead, so it gives null too.
 */
fun shapeStroke(
    tool: Tool,
    start: Offset,
    end: Offset,
): InkStroke? {
    if (tool == Tool.Pen || (end - start).getDistance() < SMALLEST_SHAPE) return null
    val left = min(start.x, end.x)
    val right = max(start.x, end.x)
    val top = min(start.y, end.y)
    val bottom = max(start.y, end.y)
    val middleX = (left + right) / 2
    val points =
        when (tool) {
            Tool.Pen, Tool.Line -> listOf(start, end)
            Tool.Box -> listOf(Offset(left, top), Offset(right, top), Offset(right, bottom), Offset(left, bottom), Offset(left, top))
            Tool.Triangle -> listOf(Offset(middleX, top), Offset(right, bottom), Offset(left, bottom), Offset(middleX, top))
            Tool.Oval -> ovalPoints(left, top, right, bottom)
        }
    return InkStroke(points)
}

/** Points round the oval that fits the box from ([left], [top]) to ([right], [bottom]), ending where it began. */
private fun ovalPoints(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
): List<Offset> {
    val middle = Offset((left + right) / 2, (top + bottom) / 2)
    val halfWidth = (right - left) / 2
    val halfHeight = (bottom - top) / 2
    val round =
        List(OVAL_POINTS) { step ->
            val angle = 2 * PI * step / OVAL_POINTS
            Offset(middle.x + halfWidth * cos(angle).toFloat(), middle.y + halfHeight * sin(angle).toFloat())
        }
    return round + round.first()
}
