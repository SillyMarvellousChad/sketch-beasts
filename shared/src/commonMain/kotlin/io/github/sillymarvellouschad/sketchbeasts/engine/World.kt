package io.github.sillymarvellouschad.sketchbeasts.engine

/**
 * Everything that moves, plus a flat ground at [groundY] and optional side walls at
 * [leftWall] and [rightWall] (none by default).
 *
 * Coordinates work like the screen: x grows to the right and y grows *downwards*,
 * so gravity is positive and the ground is the largest y anything can reach.
 */
class World(
    val groundY: Double,
    val config: PhysicsConfig = PhysicsConfig(),
    val leftWall: Double = Double.NEGATIVE_INFINITY,
    val rightWall: Double = Double.POSITIVE_INFINITY,
) {

    private val allParticles = mutableListOf<Particle>()
    private val allSprings = mutableListOf<Spring>()

    /** Every particle in the world, in the order bodies were added. */
    val particles: List<Particle> get() = allParticles

    /** Every spring in the world, in the order bodies were added. */
    val springs: List<Spring> get() = allSprings

    /** Puts [body] into the world so it takes part in every [step]. */
    fun add(body: SoftBody) {
        allParticles += body.particles
        allSprings += body.springs
    }

    /** Moves the world forward by one fixed step of [PhysicsConfig.stepSeconds]. */
    fun step() {
        moveParticles()
        repeat(config.iterations) {
            allSprings.forEach { it.satisfy() }
            keepInside()
        }
        applyWallContact()
        applyGroundContact()
    }

    /** Verlet integration: each particle repeats last step's movement, plus gravity. */
    private fun moveParticles() {
        val fallPerStep = config.gravity * config.stepSeconds * config.stepSeconds
        for (particle in allParticles) {
            val moveX = particle.x - particle.previousX
            val moveY = particle.y - particle.previousY
            particle.previousX = particle.x
            particle.previousY = particle.y
            particle.x += moveX
            particle.y += moveY + fallPerStep
        }
    }

    /** Puts anything that went through the ground or a wall back on its surface. */
    private fun keepInside() {
        for (particle in allParticles) {
            if (particle.y > groundY) particle.y = groundY
            if (particle.x < leftWall) particle.x = leftWall
            if (particle.x > rightWall) particle.x = rightWall
        }
    }

    /** Particles touching a wall stop moving into it. */
    private fun applyWallContact() {
        for (particle in allParticles) {
            if (particle.x <= leftWall && particle.previousX > leftWall) particle.previousX = leftWall
            if (particle.x >= rightWall && particle.previousX < rightWall) particle.previousX = rightWall
        }
    }

    /** Particles touching the ground stop falling and lose most of their sideways speed. */
    private fun applyGroundContact() {
        for (particle in allParticles) {
            if (particle.y < groundY) continue // in the air

            particle.y = groundY
            if (particle.previousY < groundY) particle.previousY = groundY // cancel the downward speed

            val slide = particle.x - particle.previousX
            particle.previousX = particle.x - slide * (1.0 - config.groundFriction)
        }
    }
}
