package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.creature.buildCreature
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.World

/** How a race is going. */
enum class RaceState { Racing, Finished, OutOfTime }

/**
 * One race: the player's creature walks along a [course] with the gait it learned.
 * The player helps by making it [hop] over the hard parts.
 *
 * Time is counted in physics steps, so a race takes the same time on a fast or slow device.
 */
class Race(
    strokes: List<InkStroke>,
    gait: Gait,
    val course: Course,
) {
    private val world = World(course.ground)

    /** The creature running the race. */
    val creature: Creature = buildCreature(strokes, centerX = 0.0, bottomY = course.ground.heightAt(0.0))

    private val walker = Walker(world.apply { add(creature.body) }, creature, gait)
    private val startX = creature.core.x
    private var stepsTaken = 0
    private var restSteps = 0

    /** Length of one physics step, in seconds. */
    val stepSeconds: Double get() = world.config.stepSeconds

    /** Whether the race is still going, and how it ended if not. */
    var state: RaceState = RaceState.Racing
        private set

    /** How long the race has been going. It stops counting when the race ends. */
    val seconds: Double get() = stepsTaken * stepSeconds

    /** The finishing time, or null if the creature hasn't finished. */
    val finishSeconds: Double? get() = if (state == RaceState.Finished) seconds else null

    /** How much of the course is done, from 0 to 1. */
    val progress: Double get() = ((creature.core.x - startX) / course.length).coerceIn(0.0, 1.0)

    /** How many hops are left in this race. */
    var hopsLeft: Int = HOPS_PER_RACE
        private set

    /** Whether the creature has a hop left and is rested enough to use it. */
    val canHop: Boolean get() = state == RaceState.Racing && restSteps == 0 && hopsLeft > 0

    /** The x where the race started. */
    val start: Double get() = startX

    /** Moves the race on by one physics step. Does nothing once the race is over. */
    fun step() {
        if (state != RaceState.Racing) return
        walker.step()
        stepsTaken++
        if (restSteps > 0) restSteps--
        if (creature.core.x - startX >= course.length) {
            state = RaceState.Finished
        } else if (seconds >= TIME_LIMIT_SECONDS) {
            state = RaceState.OutOfTime
        }
    }

    /** Throws the creature up and forwards, if it's rested. Returns whether it hopped. */
    fun hop(): Boolean {
        if (!canHop) return false
        creature.fling(creature.core.x + HOP_FORWARDS, creature.core.y - HOP_UP, HOP_SPEED, stepSeconds)
        hopsLeft--
        restSteps = (HOP_REST_SECONDS / stepSeconds).toInt()
        return true
    }

    companion object {
        /** The race ends after this long, finished or not. */
        const val TIME_LIMIT_SECONDS = 60.0

        /**
         * Hops are rare so that walking well matters. With unlimited hops every creature
         * finished in about 13 seconds, whatever it had learned.
         */
        const val HOPS_PER_RACE = 5

        /** How long the creature must rest between hops. */
        const val HOP_REST_SECONDS = 1.5

        private const val HOP_SPEED = 420.0
        private const val HOP_FORWARDS = 60.0
        private const val HOP_UP = 100.0
    }
}
