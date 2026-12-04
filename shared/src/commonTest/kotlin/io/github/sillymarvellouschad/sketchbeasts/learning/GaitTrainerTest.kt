package io.github.sillymarvellouschad.sketchbeasts.learning

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GaitTrainerTest {
    /** A lumpy body with two legs, like a player might draw. */
    private val beast =
        listOf(
            stroke(0f to 0f, 90f to 10f, 100f to 70f, 10f to 60f, 0f to 0f),
            stroke(20f to 60f, 5f to 110f),
            stroke(80f to 65f, 95f to 115f),
        )

    private val shortRun = 480 // 4 seconds keeps these tests quick, even in a browser

    private fun trainer() = GaitTrainer(beast, seed = 2026, trialSteps = shortRun)

    @Test
    fun attemptsAreNumberedInOrder() {
        val trainer = trainer()

        val numbers = List(5) { trainer.runAttempt().number }

        assertEquals(listOf(1, 2, 3, 4, 5), numbers)
        assertEquals(5, trainer.attemptCount)
    }

    @Test
    fun theBestGaitIsTheFurthestAttemptSoFarAndNeverGetsWorse() {
        val trainer = trainer()
        val attempts = mutableListOf<Attempt>()
        var previousBest = Double.NEGATIVE_INFINITY

        repeat(30) {
            attempts += trainer.runAttempt()
            val best = checkNotNull(trainer.best)
            assertTrue(best.distance >= previousBest, "best got worse: $previousBest -> ${best.distance}")
            assertEquals(attempts.maxOf { it.distance }, best.distance)
            previousBest = best.distance
        }
    }

    @Test
    fun learningBeatsTheGaitsItStartedWith() {
        val trainer = trainer()
        val starters = List(3) { trainer.runAttempt() } // the three starting gaits

        repeat(40) { trainer.runAttempt() }

        val bestStarter = starters.maxOf { it.distance }
        val learned = checkNotNull(trainer.best).distance
        assertTrue(learned > bestStarter + 10.0, "learned $learned, best starter was $bestStarter")
    }

    @Test
    fun replayingAGaitWalksExactlyTheSameDistance() {
        // The screen replays the best gait, so what learning measured must be what you'd get again.
        val trainer = trainer()
        repeat(8) { trainer.runAttempt() }
        val best = checkNotNull(trainer.best)

        assertEquals(best.distance, trainer.evaluate(best.gait))
        assertEquals(best.distance, trainer.evaluate(best.gait))
    }

    @Test
    fun aFreshWalkerWithTheBestGaitWalksTheBestDistance() {
        // The screen replays the best attempt with its own walker; it must match what learning measured.
        val trainer = trainer()
        repeat(8) { trainer.runAttempt() }
        val best = checkNotNull(trainer.best)
        val walker = trainer.newWalker(best.gait)
        val start = walker.creature.core.x

        repeat(shortRun) { walker.step() }

        assertEquals(best.distance, walker.creature.core.x - start)
    }

    @Test
    fun learningInSmallSlicesGivesTheSameResultsAsWholeAttempts() {
        // The screen runs learning a little each frame, so slicing must not change anything.
        val whole = trainer()
        val sliced = trainer()

        val wholeDistances = List(10) { whole.runAttempt().distance }
        val slicedDistances = mutableListOf<Double>()
        while (slicedDistances.size < 10) {
            slicedDistances += sliced.work(maxSteps = 37).map { it.distance }
        }

        assertEquals(wholeDistances, slicedDistances.take(10))
    }

    @Test
    fun triedGaitsStayWithinSafeLimits() {
        val trainer = trainer()

        repeat(60) {
            val gait = trainer.runAttempt().gait
            assertTrue(gait.cyclesPerSecond in GaitTrainer.SLOWEST_BEAT..GaitTrainer.FASTEST_BEAT, "beat ${gait.cyclesPerSecond}")
            gait.rhythms.forEach { assertTrue(it.strength in 0.0..GaitTrainer.STRONGEST, "strength ${it.strength}") }
            assertEquals(Gait.MUSCLE_GROUPS, gait.rhythms.size)
        }
    }

    @Test
    fun differentSeedsTryDifferentGaits() {
        val a = GaitTrainer(beast, seed = 1, trialSteps = shortRun)
        val b = GaitTrainer(beast, seed = 2, trialSteps = shortRun)

        val aGaits = List(6) { a.runAttempt().gait }
        val bGaits = List(6) { b.runAttempt().gait }

        assertTrue(aGaits != bGaits)
    }
}
