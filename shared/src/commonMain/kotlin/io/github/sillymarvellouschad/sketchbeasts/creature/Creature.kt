package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.SoftBody
import kotlin.math.sqrt

/** Aiming within this distance of the core counts as aiming at the core itself. */
private const val CORE_RADIUS = 1.0

/**
 * A drawing brought to life.
 *
 * @property body every particle and spring, ready to add to a World.
 * @property inkChains the player's strokes as chains of particles, in drawing order,
 *   used to draw the creature's ink lines.
 * @property core the hidden particle in the middle that every ink particle is joined to.
 */
class Creature(val body: SoftBody, val inkChains: List<List<Particle>>, val core: Particle) {

    /**
     * Throws the whole creature at [speed] (units per second) from its [core] towards
     * the point ([towardX], [towardY]). Aiming at (or right next to) the core throws it
     * straight up.
     */
    fun fling(towardX: Double, towardY: Double, speed: Double, stepSeconds: Double) {
        val dx = towardX - core.x
        val dy = towardY - core.y
        val distance = sqrt(dx * dx + dy * dy)
        val (directionX, directionY) = if (distance > CORE_RADIUS) dx / distance to dy / distance else 0.0 to -1.0
        body.particles.forEach { it.setVelocity(directionX * speed, directionY * speed, stepSeconds) }
    }
}
