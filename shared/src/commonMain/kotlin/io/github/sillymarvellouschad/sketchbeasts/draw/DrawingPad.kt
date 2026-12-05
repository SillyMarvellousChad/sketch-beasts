package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR

private const val INK_WIDTH = 10f

/**
 * A surface the player draws on with a finger, stylus or mouse.
 *
 * With the [Tool.Pen] the line follows the finger. With a shape tool, the player drags
 * the shape out from where they first touch, and sees it change as they drag.
 *
 * @param strokes the finished strokes to show.
 * @param onStrokeFinish called when the player lifts their finger after drawing a line or a shape.
 * @param tool what the player draws with.
 */
@Composable
fun DrawingPad(
    strokes: List<InkStroke>,
    onStrokeFinish: (InkStroke) -> Unit,
    modifier: Modifier = Modifier,
    tool: Tool = Tool.Pen,
) {
    // Points of the line being drawn right now. Empty while the finger is up.
    val currentPoints = remember { mutableStateListOf<Offset>() }
    // Always call the newest onStrokeFinish, even though the gesture code below starts only once.
    val latestOnStrokeFinish by rememberUpdatedState(onStrokeFinish)
    val latestTool by rememberUpdatedState(tool)

    Canvas(
        modifier =
            modifier.pointerInput(Unit) {
                awaitEachGesture {
                    // 1. Wait for a finger (or mouse button) to go down.
                    val down = awaitFirstDown()
                    val drawingWith = latestTool
                    var last = down.position
                    currentPoints.add(down.position)

                    // 2. Follow it until it lifts. The pen records every position; a shape is redrawn to reach the finger.
                    val liftedNormally =
                        drag(down.id) { change ->
                            change.consume()
                            last = change.position
                            if (drawingWith == Tool.Pen) {
                                currentPoints.add(last)
                            } else {
                                currentPoints.clear()
                                shapeStroke(drawingWith, down.position, last)?.let { currentPoints.addAll(it.points) }
                            }
                        }

                    // 3. Turn it into a finished stroke.
                    if (liftedNormally) {
                        val stroke =
                            if (drawingWith == Tool.Pen) {
                                InkStroke(currentPoints.toList()).takeIf { it.points.size >= 2 }
                            } else {
                                shapeStroke(drawingWith, down.position, last)
                            }
                        stroke?.let { latestOnStrokeFinish(it) }
                    }
                    currentPoints.clear()
                }
            },
    ) {
        strokes.forEach { stroke -> drawInk(stroke.points) }
        drawInk(currentPoints)
    }
}

/** Draws a smooth line with round ends through [points]. */
private fun DrawScope.drawInk(points: List<Offset>) {
    if (points.size < 2) return
    val path =
        Path().apply {
            moveTo(points.first().x, points.first().y)
            for (point in points.drop(1)) {
                lineTo(point.x, point.y)
            }
        }
    drawPath(
        path = path,
        color = INK_COLOR,
        style = Stroke(width = INK_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
