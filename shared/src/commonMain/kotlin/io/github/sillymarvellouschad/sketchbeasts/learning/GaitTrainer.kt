package io.github.sillymarvellouschad.sketchbeasts.learning

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.creature.buildCreature
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.World

/** One gait that was tried, and how far right it carried the creature, in world units. */
data class Attempt(
    val number: Int,
    val gait: Gait,
    val distance: Double,
)

/**
 * Teaches a drawing to walk.
 *
 * It tries a few sensible starting gaits, then keeps making small random changes to the
 * best gait so far. Each attempt drops a fresh copy of the creature, runs it for a while
 * seconds without drawing anything, and measures how far right it got. A tweak that
 * goes further becomes the new best. This is called **hill climbing**: always step
 * uphill, a little at a time.
 *
 * The random tweaks come from a [SeededRandom], so the same drawing and [seed] learn
 * exactly the same way on every platform.
 *
 * @param strokes the player's drawing.
 */
class GaitTrainer(
    private val strokes: List<InkStroke>,
    seed: Long,
    private val trialSteps: Int = TRIAL_STEPS,
) {
    private val random = SeededRandom(seed)
    private var trial: Trial? = null

    /** The furthest attempt so far, or null before the first attempt finishes. */
    var best: Attempt? = null
        private set

    /** How many attempts have finished. */
    var attemptCount: Int = 0
        private set

    /**
     * Runs up to [maxSteps] physics steps of learning and returns any attempts that
     * finished. An attempt can be spread over many calls, so the screen can learn a
     * little each frame without freezing.
     */
    fun work(maxSteps: Int): List<Attempt> {
        val finished = mutableListOf<Attempt>()
        var stepsLeft = maxSteps
        while (stepsLeft > 0) {
            val current = trial ?: startTrial(nextGait()).also { trial = it }
            val steps = minOf(stepsLeft, trialSteps - current.stepsDone)
            repeat(steps) { current.walker.step() }
            current.stepsDone += steps
            stepsLeft -= steps
            if (current.stepsDone == trialSteps) {
                finished += finish(current)
                trial = null
            }
        }
        return finished
    }

    /** Finishes the attempt in progress, or runs a whole new one, and returns it. */
    fun runAttempt(): Attempt = work(trialSteps - (trial?.stepsDone ?: 0)).single()

    /** How far right [gait] carries a fresh copy of the creature in one attempt. */
    fun evaluate(gait: Gait): Double {
        val trial = startTrial(gait)
        repeat(trialSteps) { trial.walker.step() }
        return trial.distance
    }

    /**
     * A fresh copy of the creature, standing on flat ground at y = 0, ready to walk with
     * [gait]. Every attempt starts like this, so running [trialSteps] steps of it
     * replays an attempt exactly.
     */
    fun newWalker(gait: Gait): Walker {
        val world = World(groundY = 0.0)
        val creature = buildCreature(strokes, centerX = 0.0, bottomY = 0.0)
        world.add(creature.body)
        return Walker(world, creature, gait)
    }

    private fun startTrial(gait: Gait): Trial = Trial(gait, newWalker(gait))

    private fun finish(trial: Trial): Attempt {
        attemptCount++
        val attempt = Attempt(attemptCount, trial.gait, trial.distance)
        if (attempt.distance > (best?.distance ?: Double.NEGATIVE_INFINITY)) best = attempt
        return attempt
    }

    private fun nextGait(): Gait = if (attemptCount < STARTING_GAITS.size) STARTING_GAITS[attemptCount] else tweak(checkNotNull(best).gait)

    /** A copy of [gait] where each setting has an even chance of being nudged a little. */
    private fun tweak(gait: Gait): Gait {
        val beat =
            if (random.nextDouble() < CHANCE_TO_TWEAK) {
                (gait.cyclesPerSecond * (1.0 + random.nextDouble(-BEAT_TWEAK, BEAT_TWEAK))).coerceIn(SLOWEST_BEAT, FASTEST_BEAT)
            } else {
                gait.cyclesPerSecond
            }
        val rhythms =
            gait.rhythms.map { rhythm ->
                val phase =
                    if (random.nextDouble() < CHANCE_TO_TWEAK) {
                        rhythm.phase + random.nextDouble(-PHASE_TWEAK, PHASE_TWEAK)
                    } else {
                        rhythm.phase
                    }
                val strength =
                    if (random.nextDouble() < CHANCE_TO_TWEAK) {
                        (rhythm.strength + random.nextDouble(-STRENGTH_TWEAK, STRENGTH_TWEAK)).coerceIn(0.0, STRONGEST)
                    } else {
                        rhythm.strength
                    }
                Rhythm(phase, strength)
            }
        return Gait(beat, rhythms)
    }

    /** A creature being tried out with a gait. */
    private class Trial(
        val gait: Gait,
        val walker: Walker,
    ) {
        private val startX = walker.creature.core.x
        var stepsDone = 0

        /** How far right the creature's core has moved since the trial started. */
        val distance: Double get() = walker.creature.core.x - startX
    }

    companion object {
        /** Slowest muscle beat allowed, in cycles per second. */
        const val SLOWEST_BEAT = 0.5

        /** Fastest muscle beat allowed, in cycles per second. */
        const val FASTEST_BEAT = 3.0

        /** Strongest muscle stretch allowed, as a fraction of its relaxed length. */
        const val STRONGEST = 0.45

        /**
         * Each attempt runs for this many physics steps: 16 seconds of simulated time.
         * Shorter attempts teach quick lunges that stall or roll back soon afterwards.
         */
        const val TRIAL_STEPS = 1920

        private const val CHANCE_TO_TWEAK = 0.5
        private const val BEAT_TWEAK = 0.2
        private const val PHASE_TWEAK = 0.15
        private const val STRENGTH_TWEAK = 0.1

        private fun wave(direction: Int) =
            Gait(
                cyclesPerSecond = 1.5,
                rhythms =
                    List(
                        Gait.MUSCLE_GROUPS,
                    ) { group -> Rhythm(phase = direction * group / Gait.MUSCLE_GROUPS.toDouble(), strength = 0.3) },
            )

        /** Sensible first guesses: a wave travelling round the body each way, and the whole body pulsing together. */
        private val STARTING_GAITS =
            listOf(
                wave(direction = 1),
                wave(direction = -1),
                Gait(cyclesPerSecond = 1.5, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = 0.0, strength = 0.3) }),
            )
    }
}
