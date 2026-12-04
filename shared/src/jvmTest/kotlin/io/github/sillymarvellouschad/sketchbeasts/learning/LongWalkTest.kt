package io.github.sillymarvellouschad.sketchbeasts.learning

import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * A learned walk has to last a whole race. When practice runs were only 4 seconds long,
 * learning found quick lunges: a square went 4.7 m, then rolled back past its start.
 *
 * This runs only on Desktop because it simulates several minutes of walking.
 */
class LongWalkTest {
    private val drawings =
        mapOf(
            "lumpy beast" to
                listOf(
                    stroke(0f to 0f, 90f to 10f, 100f to 70f, 10f to 60f, 0f to 0f),
                    stroke(20f to 60f, 5f to 110f),
                    stroke(80f to 65f, 95f to 115f),
                ),
            "square" to listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)),
            "worm" to listOf(stroke(*Array(13) { i -> (i * 40f) to (if (i % 2 == 0) 0f else 25f) })),
            "stick figure" to
                listOf(
                    stroke(50f to 0f, 50f to 60f),
                    stroke(20f to 25f, 80f to 25f),
                    stroke(50f to 60f, 25f to 100f),
                    stroke(50f to 60f, 75f to 100f),
                ),
        )

    @Test
    fun learnedWalksKeepGoingForAWholeRace() {
        for ((name, strokes) in drawings) {
            val trainer = GaitTrainer(strokes, seed = 2026)
            repeat(60) { trainer.runAttempt() }
            val walker = trainer.newWalker(checkNotNull(trainer.best).gait)
            val start = walker.creature.core.x

            repeat(10 * 120) { walker.step() }
            val afterTenSeconds = walker.creature.core.x - start
            repeat(30 * 120) { walker.step() }
            val afterFortySeconds = walker.creature.core.x - start

            assertTrue(afterTenSeconds > 100.0, "$name: only $afterTenSeconds units after 10 s")
            assertTrue(
                afterFortySeconds > afterTenSeconds + 300.0,
                "$name: $afterTenSeconds units after 10 s, $afterFortySeconds after 40 s",
            )
        }
    }
}
