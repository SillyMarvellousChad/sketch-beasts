package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShapesTest {
    private val start = Offset(100f, 200f)
    private val end = Offset(300f, 320f)

    @Test
    fun aLineGoesFromWhereTheDragStartedToWhereItEnded() {
        assertEquals(listOf(start, end), shapeStroke(Tool.Line, start, end)?.points)
    }

    @Test
    fun aBoxHasFourCornersAndCloses() {
        val points = assertNotNull(shapeStroke(Tool.Box, start, end)).points

        assertEquals(listOf(Offset(100f, 200f), Offset(300f, 200f), Offset(300f, 320f), Offset(100f, 320f), Offset(100f, 200f)), points)
    }

    @Test
    fun aBoxIsTheSameWhicheverWayItWasDragged() {
        assertEquals(shapeStroke(Tool.Box, start, end), shapeStroke(Tool.Box, end, start))
    }

    @Test
    fun anOvalFillsTheDragAndCloses() {
        val points = assertNotNull(shapeStroke(Tool.Oval, start, end)).points

        assertEquals(points.first(), points.last(), "An oval should join up")
        assertTrue(points.all { it.x in 99.9f..300.1f && it.y in 199.9f..320.1f }, "Every point should be inside the drag")
        assertTrue(abs(points.maxOf { it.x } - 300f) < 0.5f && abs(points.minOf { it.x } - 100f) < 0.5f, "It should reach both sides")
        assertTrue(
            abs(points.maxOf { it.y } - 320f) < 0.5f && abs(points.minOf { it.y } - 200f) < 0.5f,
            "It should reach the top and bottom",
        )
    }

    @Test
    fun aTrianglePointsUpAndCloses() {
        val points = assertNotNull(shapeStroke(Tool.Triangle, start, end)).points

        assertEquals(listOf(Offset(200f, 200f), Offset(300f, 320f), Offset(100f, 320f), Offset(200f, 200f)), points)
    }

    @Test
    fun aTinyDragMakesNothing() {
        assertNull(shapeStroke(Tool.Box, start, start + Offset(2f, 2f)))
    }

    @Test
    fun thePenDrawsFreelyInsteadOfMakingShapes() {
        assertNull(shapeStroke(Tool.Pen, start, end))
    }
}
