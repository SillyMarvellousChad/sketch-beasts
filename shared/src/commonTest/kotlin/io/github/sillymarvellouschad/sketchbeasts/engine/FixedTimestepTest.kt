package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class FixedTimestepTest {

    @Test
    fun runsOneStepForEachWholeStepOfElapsedTime() {
        val timestep = FixedTimestep(stepSeconds = 0.25)
        var steps = 0

        timestep.advance(frameSeconds = 0.625) { steps++ }

        assertEquals(2, steps) // 0.625 s holds two whole 0.25 s steps
    }

    @Test
    fun carriesLeftoverTimeIntoTheNextFrame() {
        val timestep = FixedTimestep(stepSeconds = 0.25)
        var steps = 0
        timestep.advance(frameSeconds = 0.625) {} // leaves 0.125 s over

        timestep.advance(frameSeconds = 0.125) { steps++ }

        assertEquals(1, steps) // 0.125 left over + 0.125 new = one whole step
    }

    @Test
    fun dropsTimeBeyondTheMaximumStepsPerFrame() {
        val timestep = FixedTimestep(stepSeconds = 0.25, maxStepsPerFrame = 4)
        var firstFrameSteps = 0
        var secondFrameSteps = 0

        timestep.advance(frameSeconds = 10.0) { firstFrameSteps++ }
        timestep.advance(frameSeconds = 0.0) { secondFrameSteps++ }

        assertEquals(4, firstFrameSteps)
        assertEquals(0, secondFrameSteps) // the extra time was thrown away, not saved up
    }
}
