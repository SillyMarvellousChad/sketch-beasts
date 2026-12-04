package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.World

/**
 * Runs a [creature]'s muscles with a [gait] while the [world] steps forward.
 *
 * This is all a simulation needs, with no screen involved, so the learning feature can
 * run many of these very quickly to try out different gaits.
 */
class Walker(
    val world: World,
    val creature: Creature,
    var gait: Gait,
) {
    private var stepsTaken = 0L

    /** How long this walker has been running, in seconds. */
    val timeSeconds: Double get() = stepsTaken * world.config.stepSeconds

    /** Flexes the muscles for the current moment, then moves the world one step. */
    fun step() {
        creature.flex(gait, timeSeconds)
        world.step()
        stepsTaken++
    }
}
