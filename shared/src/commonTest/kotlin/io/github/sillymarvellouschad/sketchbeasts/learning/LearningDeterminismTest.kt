package io.github.sillymarvellouschad.sketchbeasts.learning

import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The headline promise: the same drawing learns exactly the same way on a phone, a
 * desktop and in a browser. This runs 15 attempts of learning and checks the results
 * to the last digit, against numbers recorded on Desktop (JVM). It runs on every platform.
 */
class LearningDeterminismTest {
    @Test
    fun theSameDrawingLearnsTheSameWayOnEveryPlatform() {
        val beast =
            listOf(
                stroke(0f to 0f, 90f to 10f, 100f to 70f, 10f to 60f, 0f to 0f),
                stroke(20f to 60f, 5f to 110f),
                stroke(80f to 65f, 95f to 115f),
            )
        val trainer = GaitTrainer(beast, seed = 2026, trialSteps = 480)

        val distances = List(15) { trainer.runAttempt().distance }

        // The best distance, and the total of all 15 attempts (so every attempt counts, not just the best).
        assertEquals(listOf(452.9980826062328, 1606.5671409499735), listOf(checkNotNull(trainer.best).distance, distances.sum()))
    }
}
