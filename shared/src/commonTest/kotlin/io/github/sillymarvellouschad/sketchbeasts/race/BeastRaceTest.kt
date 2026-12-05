package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BeastRaceTest {
    private val box = listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f))
    private val triangle = listOf(stroke(0f to 100f, 50f to 0f, 100f to 100f, 0f to 100f))
    private val wiggle = Gait(cyclesPerSecond = 1.5, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = it / 8.0, strength = 0.3) })
    private val resting = Gait(cyclesPerSecond = 1.0, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = 0.0, strength = 0.0) })

    private fun finished(seconds: Double) = RaceOutcome(course = 1, finishSeconds = seconds, progress = 1.0, hopsUsed = 0)

    private fun stopped(progress: Double) = RaceOutcome(course = 1, finishSeconds = null, progress = progress, hopsUsed = 0)

    @Test
    fun finishersComeFirstFastestFirstThenTheRestByHowFarTheyGot() {
        val outcomes = listOf(stopped(0.5), finished(30.0), finished(20.0), stopped(0.9))

        assertEquals(listOf(2, 1, 3, 0), finishingOrder(outcomes))
    }

    @Test
    fun aDeadHeatSharesThePlace() {
        val outcomes = listOf(finished(20.0), finished(25.0), finished(20.0), stopped(0.7))

        assertEquals(listOf(1, 3, 1, 4), places(outcomes))
    }

    @Test
    fun beastsRaceExactlyTheSameAloneOrTogether() {
        val alone = BeastRace(listOf(Racer("BOX", box, wiggle)), makeCourse(1))
        val together = BeastRace(listOf(Racer("TRI", triangle, wiggle), Racer("BOX", box, wiggle)), makeCourse(1))

        repeat(1200) {
            alone.step()
            together.step()
        }

        assertEquals(
            alone.races[0]
                .creature.core.x,
            together.races[1]
                .creature.core.x,
            "Other beasts shouldn't push this one",
        )
        assertEquals(
            alone.races[0]
                .creature.core.y,
            together.races[1]
                .creature.core.y,
        )
    }

    @Test
    fun theRaceIsOverOnceEveryBeastHasFinishedOrRunOutOfTime() {
        val race = BeastRace(listOf(Racer("BOX", box, resting), Racer("TRI", triangle, resting)), makeCourse(1))
        val stepsInTheTimeLimit = (Race.TIME_LIMIT_SECONDS / race.stepSeconds).toInt()

        repeat(stepsInTheTimeLimit - 1) { race.step() }
        assertFalse(race.isOver, "Nobody has finished and there's still time")

        race.step()
        assertTrue(race.isOver)
    }

    @Test
    fun theLeaderIsTheBeastFurthestAlong() {
        val race = BeastRace(listOf(Racer("BOX", box, resting), Racer("TRI", triangle, wiggle)), makeCourse(1))

        repeat(1200) { race.step() }

        val furthest = race.races.maxBy { it.progress }
        assertEquals(furthest, race.leader)
    }

    @Test
    fun outcomesListTheRacersInTheOrderTheyWerePicked() {
        val race = BeastRace(listOf(Racer("BOX", box, resting), Racer("TRI", triangle, wiggle)), makeCourse(4))

        repeat(600) { race.step() }

        assertEquals(race.races.map { it.progress }, race.outcomes(course = 4).map { it.progress })
        assertTrue(race.outcomes(course = 4).all { it.course == 4 })
    }
}
