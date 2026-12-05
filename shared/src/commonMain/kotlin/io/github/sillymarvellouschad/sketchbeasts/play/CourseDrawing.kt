package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.race.Course
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import kotlin.math.roundToInt

/** Space kept below the start of the course, so valleys stay on screen. */
private val ROOM_BELOW_START = 120.dp

/**
 * Draws [course]: its scenery, hills, obstacles, metre marks, signpost and start and
 * finish flags, with the camera centred on [cameraX], then [onTop] in the same place, for
 * the beasts.
 *
 * @param start the x where the race started.
 */
internal fun DrawScope.drawCourse(
    course: Course,
    start: Double,
    cameraX: Double,
    textMeasurer: TextMeasurer,
    onTop: DrawScope.() -> Unit,
) {
    val ground = course.ground
    val halfWidth = size.width / 2 / density
    val leftEdge = cameraX - halfWidth
    val rightEdge = cameraX + halfWidth

    fun onGround(x: Double) = Offset(x.toFloat() * density, ground.heightAt(x).toFloat() * density)

    drawSun(course)
    translate(left = size.width / 2 - cameraX.toFloat() * density, top = size.height - ROOM_BELOW_START.toPx()) {
        drawScenery(course, leftEdge, rightEdge)
        val hills =
            Path().apply {
                val first = onGround(leftEdge)
                moveTo(first.x, first.y)
                for (point in ground.points) {
                    if (point.x > leftEdge && point.x < rightEdge) lineTo(point.x.toFloat() * density, point.y.toFloat() * density)
                }
                val last = onGround(rightEdge)
                lineTo(last.x, last.y)
            }
        drawPath(hills, INK_COLOR, style = Stroke(width = 3.dp.toPx()))
        drawObstacles(course, leftEdge, rightEdge)

        val lastMetre = (course.length / UNITS_PER_METRE).roundToInt()
        for (metre in 1 until lastMetre) {
            val x = start + metre * UNITS_PER_METRE
            if (x < leftEdge || x > rightEdge) continue
            val mark = onGround(x)
            drawLine(INK_COLOR, mark, mark + Offset(0f, 8.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLabel(textMeasurer, "$metre m", centreX = mark.x, top = mark.y + 12.dp.toPx())
        }
        if (course.name.isNotEmpty()) drawSignpost(course, start, textMeasurer)
        drawFlag(onGround(start), "start", textMeasurer)
        drawFlag(onGround(start + course.length), "finish", textMeasurer)
        onTop()
    }
}
