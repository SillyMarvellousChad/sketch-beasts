package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.math.sqrt

/**
 * Tries to keep particles [a] and [b] exactly [restLength] apart.
 *
 * [stiffness] goes from 0 (does nothing) to 1 (fixes the whole error at once).
 * Lower values make squishier bodies.
 */
class Spring(val a: Particle, val b: Particle, val restLength: Double, val stiffness: Double) {

    /**
     * Moves both ends towards (or away from) each other to shrink the gap between
     * the current length and [restLength]. Each end moves half of the correction.
     */
    internal fun satisfy() {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val length = sqrt(dx * dx + dy * dy)
        if (length == 0.0) return

        val share = (length - restLength) / length * stiffness * 0.5
        a.x += dx * share
        a.y += dy * share
        b.x -= dx * share
        b.y -= dy * share
    }

    companion object {
        /** A spring between [a] and [b] whose rest length is their current distance. */
        fun between(a: Particle, b: Particle, stiffness: Double): Spring {
            val dx = b.x - a.x
            val dy = b.y - a.y
            return Spring(a, b, restLength = sqrt(dx * dx + dy * dy), stiffness = stiffness)
        }
    }
}
