package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RaceOutcomeTest {
    private fun finished(
        seconds: Double,
        hopsUsed: Int,
    ) = RaceOutcome(course = 1, finishSeconds = seconds, progress = 1.0, hopsUsed = hopsUsed)

    @Test
    fun runningOutOfTimeEarnsNoStars() {
        val outcome = RaceOutcome(course = 1, finishSeconds = null, progress = 0.4, hopsUsed = 0)

        assertEquals(emptySet(), outcome.stars)
    }

    @Test
    fun finishingSlowlyWithHopsEarnsOneStar() {
        assertEquals(setOf(Star.Finished), finished(seconds = 45.0, hopsUsed = 3).stars)
    }

    @Test
    fun finishingInUnderThirtySecondsEarnsTheQuickStar() {
        assertEquals(setOf(Star.Finished, Star.Quick), finished(seconds = 25.0, hopsUsed = 2).stars)
    }

    @Test
    fun exactlyThirtySecondsIsNotQuick() {
        assertEquals(setOf(Star.Finished), finished(seconds = 30.0, hopsUsed = 2).stars)
    }

    @Test
    fun finishingWithoutHoppingEarnsTheNoHopsStar() {
        assertEquals(setOf(Star.Finished, Star.NoHops), finished(seconds = 45.0, hopsUsed = 0).stars)
    }

    @Test
    fun aQuickFinishWithoutHopsEarnsAllThree() {
        assertEquals(Star.entries.toSet(), finished(seconds = 20.0, hopsUsed = 0).stars)
    }

    @Test
    fun aFirstFinishIsANewBest() {
        assertTrue(finished(seconds = 45.0, hopsUsed = 3).isNewBest(previousBest = null))
    }

    @Test
    fun onlyAFasterTimeIsANewBest() {
        assertTrue(finished(seconds = 20.0, hopsUsed = 0).isNewBest(previousBest = 25.0))
        assertFalse(finished(seconds = 25.0, hopsUsed = 0).isNewBest(previousBest = 25.0))
        assertFalse(finished(seconds = 30.0, hopsUsed = 0).isNewBest(previousBest = 25.0))
    }

    @Test
    fun runningOutOfTimeIsNeverANewBest() {
        val outcome = RaceOutcome(course = 1, finishSeconds = null, progress = 0.4, hopsUsed = 0)

        assertFalse(outcome.isNewBest(previousBest = null))
    }

    @Test
    fun aRaceReportsHowItWent() {
        val resting = Gait(cyclesPerSecond = 1.0, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = 0.0, strength = 0.0) })
        val race = Race(listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)), resting, makeCourse(3))
        race.hop()
        repeat(200) { race.step() }
        race.hop()

        val outcome = race.outcome(course = 3)

        assertEquals(3, outcome.course)
        assertEquals(2, outcome.hopsUsed)
        assertNull(outcome.finishSeconds)
        assertEquals(race.progress, outcome.progress)
    }
}
