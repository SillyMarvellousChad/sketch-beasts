package io.github.sillymarvellouschad.sketchbeasts.creature

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WaveTest {

    @Test
    fun waveRisesToOneAQuarterOfTheWayThroughEachCycle() {
        assertEquals(0.0, smoothWave(0.0), absoluteTolerance = 1e-12)
        assertEquals(1.0, smoothWave(0.25), absoluteTolerance = 1e-12)
        assertEquals(0.0, smoothWave(0.5), absoluteTolerance = 1e-12)
        assertEquals(-1.0, smoothWave(0.75), absoluteTolerance = 1e-12)
    }

    @Test
    fun waveRepeatsEveryWholeCycle() {
        assertEquals(1.0, smoothWave(3.25), absoluteTolerance = 1e-12)
        assertEquals(-1.0, smoothWave(10.75), absoluteTolerance = 1e-12)
    }

    @Test
    fun waveWorksForNegativeTimes() {
        assertEquals(1.0, smoothWave(-0.75), absoluteTolerance = 1e-12) // -0.75 is a quarter into a cycle
    }

    @Test
    fun waveStaysBetweenMinusOneAndOne() {
        for (i in 0..1000) {
            val value = smoothWave(i / 137.0)
            assertTrue(value in -1.0..1.0, "wave(${i / 137.0}) = $value")
        }
    }
}
