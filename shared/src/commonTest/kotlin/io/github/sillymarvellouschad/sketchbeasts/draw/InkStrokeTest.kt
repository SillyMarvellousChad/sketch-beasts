package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals

class InkStrokeTest {

    @Test
    fun straightLineLengthIsDistanceBetweenEnds() {
        val stroke = InkStroke(listOf(Offset(0f, 0f), Offset(3f, 4f)))
        assertEquals(5f, stroke.length, absoluteTolerance = 0.001f)
    }

    @Test
    fun lengthAddsUpEverySegment() {
        val stroke = InkStroke(listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(10f, 10f)))
        assertEquals(20f, stroke.length, absoluteTolerance = 0.001f)
    }

    @Test
    fun singlePointHasZeroLength() {
        val stroke = InkStroke(listOf(Offset(5f, 5f)))
        assertEquals(0f, stroke.length)
    }
}
