package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorldTest {

    private val farBelow = 1_000_000.0

    @Test
    fun particleFallsAboutHalfGTSquaredInOneSecond() {
        val world = World(groundY = farBelow, config = PhysicsConfig(stepSeconds = 0.01, gravity = 100.0))
        val particle = world.addParticle(0.0, 0.0)

        world.runSteps(100) // 1 second

        // Free fall: ½ × g × t² = ½ × 100 × 1² = 50 (y grows downwards, like on screen)
        assertEquals(50.0, particle.y, absoluteTolerance = 1.0)
    }

    @Test
    fun movingParticleKeepsItsSpeedInTheAir() {
        val config = PhysicsConfig(stepSeconds = 0.01, gravity = 0.0)
        val world = World(groundY = farBelow, config = config)
        val particle = world.addParticle(0.0, 0.0)
        particle.setVelocity(30.0, 0.0, config.stepSeconds)

        world.runSteps(100) // 1 second

        assertEquals(30.0, particle.x, absoluteTolerance = 0.001) // 30 units/s for 1 s
    }

    @Test
    fun fallingParticleComesToRestOnTheGround() {
        val config = PhysicsConfig()
        val world = World(groundY = 100.0, config = config)
        val particle = world.addParticle(0.0, 0.0)

        world.runSteps(240) // 2 seconds

        assertEquals(100.0, particle.y, absoluteTolerance = 1e-9)
        assertEquals(0.0, particle.velocityY(config.stepSeconds), absoluteTolerance = 1e-6)
    }

    @Test
    fun groundFrictionStopsASlidingParticle() {
        val config = PhysicsConfig()
        val world = World(groundY = 0.0, config = config)
        val particle = world.addParticle(0.0, 0.0)
        particle.setVelocity(200.0, 0.0, config.stepSeconds)

        world.runSteps(120) // 1 second

        // With no grip it would slide 200 units. With grip it stops after a few.
        assertTrue(particle.x in 0.5..10.0, "slid ${particle.x} units")
        assertEquals(0.0, particle.velocityX(config.stepSeconds), absoluteTolerance = 0.01)
    }

    @Test
    fun leftWallStopsAParticleMovingLeft() {
        val config = PhysicsConfig(gravity = 0.0)
        val world = World(groundY = farBelow, config = config, leftWall = 0.0)
        val particle = world.addParticle(10.0, 0.0)
        particle.setVelocity(-200.0, 0.0, config.stepSeconds)

        world.runSteps(120) // 1 second: without the wall it would reach x = -190

        assertEquals(0.0, particle.x, absoluteTolerance = 1e-9)
        assertEquals(0.0, particle.velocityX(config.stepSeconds), absoluteTolerance = 1e-6)
    }

    @Test
    fun rightWallStopsAParticleMovingRight() {
        val config = PhysicsConfig(gravity = 0.0)
        val world = World(groundY = farBelow, config = config, rightWall = 100.0)
        val particle = world.addParticle(90.0, 0.0)
        particle.setVelocity(200.0, 0.0, config.stepSeconds)

        world.runSteps(120) // 1 second: without the wall it would reach x = 290

        assertEquals(100.0, particle.x, absoluteTolerance = 1e-9)
        assertEquals(0.0, particle.velocityX(config.stepSeconds), absoluteTolerance = 1e-6)
    }

    @Test
    fun fullyStiffSpringRestoresItsLengthInOneStep() {
        val world = World(groundY = farBelow, config = PhysicsConfig(gravity = 0.0))
        val a = Particle(0.0, 0.0)
        val b = Particle(30.0, 0.0)
        world.add(SoftBody(listOf(a, b), listOf(Spring(a, b, restLength = 10.0, stiffness = 1.0))))

        world.step()

        assertEquals(10.0, distance(a, b), absoluteTolerance = 1e-9)
    }

    @Test
    fun halfStiffSpringClosesHalfTheGapPerIteration() {
        val world = World(groundY = farBelow, config = PhysicsConfig(gravity = 0.0, iterations = 1))
        val a = Particle(0.0, 0.0)
        val b = Particle(30.0, 0.0)
        world.add(SoftBody(listOf(a, b), listOf(Spring(a, b, restLength = 10.0, stiffness = 0.5))))

        world.step()

        // The gap is 30 - 10 = 20 too long; half of it (10) is fixed: 30 - 10 = 20
        assertEquals(20.0, distance(a, b), absoluteTolerance = 1e-9)
    }

    @Test
    fun softBoxLandsOnTheGroundAndKeepsItsShape() {
        val world = World(groundY = 300.0)
        val box = SoftBody.grid(left = 0.0, top = 0.0, width = 60.0, height = 60.0, columns = 4, rows = 4, stiffness = 0.5)
        world.add(box)

        world.runSteps(360) // 3 seconds

        val ys = box.particles.map { it.y }
        assertTrue(ys.all { it <= 300.0 + 1e-9 }, "a particle sank into the ground")
        assertEquals(300.0, ys.max(), absoluteTolerance = 0.5) // resting on the ground
        val height = ys.max() - ys.min()
        assertTrue(height in 48.0..63.0, "box is $height tall, started at 60")
    }

    @Test
    fun diagonalSpringsPullAShearedBoxBackIntoASquare() {
        val world = World(groundY = farBelow, config = PhysicsConfig(gravity = 0.0))
        val box = SoftBody.grid(left = 0.0, top = 0.0, width = 60.0, height = 60.0, columns = 2, rows = 2, stiffness = 0.5)
        world.add(box)
        val (topLeft, topRight, bottomLeft, bottomRight) = box.particles
        for (corner in listOf(topLeft, topRight)) {
            corner.x += 25.0 // lean the top edge over to the right...
            corner.setVelocity(0.0, 0.0, world.config.stepSeconds) // ...without flinging it
        }

        world.runSteps(240) // 2 seconds

        // A square's two diagonals are equal; a leaning box's are not.
        val diagonal1 = distance(topLeft, bottomRight)
        val diagonal2 = distance(topRight, bottomLeft)
        assertTrue(abs(diagonal1 - diagonal2) < 1.0, "diagonals $diagonal1 and $diagonal2")
    }
}
