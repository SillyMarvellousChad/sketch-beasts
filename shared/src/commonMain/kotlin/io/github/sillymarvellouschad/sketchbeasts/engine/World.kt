package io.github.sillymarvellouschad.sketchbeasts.engine

/**
 * Everything that moves, plus a flat ground at [groundY].
 *
 * Coordinates work like the screen: x grows to the right and y grows *downwards*,
 * so gravity is positive and the ground is the largest y anything can reach.
 */
class World(val groundY: Double, val config: PhysicsConfig = PhysicsConfig()) {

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
            keepAboveGround()
        }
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

    private fun keepAboveGround() {
        for (particle in allParticles) {
            if (particle.y > groundY) particle.y = groundY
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
