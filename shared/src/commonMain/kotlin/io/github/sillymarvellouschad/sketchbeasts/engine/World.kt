package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.math.sqrt

/**
 * Everything that moves, plus the [ground] and optional side walls at [leftWall] and
 * [rightWall] (none by default).
 *
 * Coordinates work like the screen: x grows to the right and y grows *downwards*,
 * so gravity is positive and the ground is the largest y anything can reach.
 */
class World(
    val ground: Ground,
    val config: PhysicsConfig = PhysicsConfig(),
    val leftWall: Double = Double.NEGATIVE_INFINITY,
    val rightWall: Double = Double.POSITIVE_INFINITY,
) {

    /** A world with flat ground at [groundY]. */
    constructor(
        groundY: Double,
        config: PhysicsConfig = PhysicsConfig(),
        leftWall: Double = Double.NEGATIVE_INFINITY,
        rightWall: Double = Double.POSITIVE_INFINITY,
    ) : this(FlatGround(groundY), config, leftWall, rightWall)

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
            if (particle.x < leftWall) particle.x = leftWall
            if (particle.x > rightWall) particle.x = rightWall
            val depth = particle.y - ground.heightAt(particle.x)
            if (depth > 0.0) {
                // Push out at a right angle to the slope, so slopes make things slide downhill.
                val slope = ground.slopeAt(particle.x)
                particle.x += slope * depth / (1.0 + slope * slope)
                particle.y = ground.heightAt(particle.x)
            }
        }
    }

    /** Particles touching a wall stop moving into it. */
    private fun applyWallContact() {
        for (particle in allParticles) {
            if (particle.x <= leftWall && particle.previousX > leftWall) particle.previousX = leftWall
            if (particle.x >= rightWall && particle.previousX < rightWall) particle.previousX = rightWall
        }
    }

    /**
     * Particles touching the ground stop moving into it and lose most of their speed
     * along it. On a slope, "into" and "along" are tilted to match the slope.
     */
    private fun applyGroundContact() {
        for (particle in allParticles) {
            val groundY = ground.heightAt(particle.x)
            if (particle.y < groundY) continue // in the air
            particle.y = groundY

            val slope = ground.slopeAt(particle.x)
            val length = sqrt(1.0 + slope * slope)
            val alongX = 1.0 / length
            val alongY = slope / length

            val moveX = particle.x - particle.previousX
            val moveY = particle.y - particle.previousY
            val along = (moveX * alongX + moveY * alongY) * (1.0 - config.groundFriction)
            val into = minOf(0.0, moveY * alongX - moveX * alongY) // only keep movement away from the ground

            particle.previousX = particle.x - (along * alongX - into * alongY)
            particle.previousY = particle.y - (along * alongY + into * alongX)
        }
    }
}
