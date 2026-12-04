package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.math.hypot

/** Straight-line distance between two particles, worked out independently of the engine. */
internal fun distance(
    a: Particle,
    b: Particle,
): Double = hypot(b.x - a.x, b.y - a.y)

/** Adds a single loose particle to the world and returns it. */
internal fun World.addParticle(
    x: Double,
    y: Double,
): Particle {
    val particle = Particle(x, y)
    add(SoftBody(listOf(particle), emptyList()))
    return particle
}

/** Runs [count] physics steps. */
internal fun World.runSteps(count: Int) = repeat(count) { step() }
