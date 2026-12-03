package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import io.github.sillymarvellouschad.sketchbeasts.creature.waveGait
import io.github.sillymarvellouschad.sketchbeasts.engine.GroundPoint
import io.github.sillymarvellouschad.sketchbeasts.engine.HillyGround
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RaceTest {

    private val square = listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f))
    private val resting = waveGait(strength = 0.0)

    private fun flatRace(length: Double) =
        Race(square, resting, Course(HillyGround(listOf(GroundPoint(-500.0, 0.0), GroundPoint(5000.0, 0.0))), length))

    @Test
    fun theClockCountsWhileRacing() {
        val race = flatRace(length = 1000.0)

        repeat(240) { race.step() }

        assertEquals(2.0, race.seconds, absoluteTolerance = 1e-9)
        assertEquals(RaceState.Racing, race.state)
    }

    @Test
    fun reachingTheEndFinishesTheRaceAndStopsTheClock() {
        val race = flatRace(length = 30.0)
        race.hop() // a resting square only moves if it hops

        repeat(240) { race.step() }
        val finishTime = race.seconds
        repeat(240) { race.step() }

        assertEquals(RaceState.Finished, race.state)
        assertTrue(finishTime in 0.01..1.0, "finished after $finishTime s")
        assertEquals(finishTime, race.seconds)
    }

    @Test
    fun runningOutOfTimeEndsTheRace() {
        val race = flatRace(length = 1000.0)

        repeat((Race.TIME_LIMIT_SECONDS * 120).toInt() + 10) { race.step() }

        assertEquals(RaceState.OutOfTime, race.state)
        assertEquals(Race.TIME_LIMIT_SECONDS, race.seconds, absoluteTolerance = 1e-9)
    }

    @Test
    fun hoppingThrowsTheCreatureUpAndForwards() {
        val race = flatRace(length = 1000.0)
        val startX = race.creature.core.x
        val startY = race.creature.core.y

        assertTrue(race.hop())
        repeat(24) { race.step() } // 0.2 seconds

        assertTrue(race.creature.core.x > startX + 10.0, "moved ${race.creature.core.x - startX} forwards")
        assertTrue(race.creature.core.y < startY - 10.0, "rose ${startY - race.creature.core.y}")
    }

    @Test
    fun hoppingNeedsARestInBetween() {
        val race = flatRace(length = 1000.0)

        assertTrue(race.canHop)
        assertTrue(race.hop())
        assertFalse(race.canHop)
        assertFalse(race.hop())

        repeat((Race.HOP_REST_SECONDS * 120).toInt()) { race.step() }
        assertTrue(race.canHop)
        assertTrue(race.hop())
    }

    @Test
    fun hopsRunOut() {
        // With unlimited hops, hopping beat walking: every creature finished in about 13 seconds.
        val race = flatRace(length = 100_000.0)

        repeat(Race.HOPS_PER_RACE) { hop ->
            assertEquals(Race.HOPS_PER_RACE - hop, race.hopsLeft)
            assertTrue(race.hop())
            repeat((Race.HOP_REST_SECONDS * 120).toInt()) { race.step() }
        }

        assertEquals(0, race.hopsLeft)
        assertFalse(race.canHop)
        assertFalse(race.hop())
    }

    @Test
    fun nothingHappensAfterTheRaceEnds() {
        val race = flatRace(length = 30.0)
        race.hop()
        repeat(480) { race.step() }

        assertFalse(race.canHop)
        assertFalse(race.hop())
    }

    @Test
    fun progressGoesFromZeroToOne() {
        val race = flatRace(length = 30.0)

        assertEquals(0.0, race.progress, absoluteTolerance = 1e-9)
        race.hop()
        repeat(240) { race.step() }
        assertEquals(1.0, race.progress)
    }

    @Test
    fun aHopLessRacerHasNotFinished() {
        assertNull(flatRace(length = 30.0).also { race -> repeat(240) { race.step() } }.finishSeconds)
    }
}
