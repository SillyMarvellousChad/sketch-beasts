package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GroundTest {

    @Test
    fun hillyGroundIsStraightBetweenItsPoints() {
        val ground = HillyGround(listOf(GroundPoint(0.0, 100.0), GroundPoint(10.0, 80.0), GroundPoint(20.0, 80.0)))

        assertEquals(90.0, ground.heightAt(5.0), absoluteTolerance = 1e-9)
        assertEquals(80.0, ground.heightAt(10.0), absoluteTolerance = 1e-9)
        assertEquals(80.0, ground.heightAt(15.0), absoluteTolerance = 1e-9)
        assertEquals(-2.0, ground.slopeAt(5.0), absoluteTolerance = 1e-9) // y falls 20 over 10, so it climbs
        assertEquals(0.0, ground.slopeAt(15.0), absoluteTolerance = 1e-9)
    }

    @Test
    fun hillyGroundStaysFlatBeyondItsEnds() {
        val ground = HillyGround(listOf(GroundPoint(0.0, 100.0), GroundPoint(10.0, 80.0)))

        assertEquals(100.0, ground.heightAt(-500.0), absoluteTolerance = 1e-9)
        assertEquals(80.0, ground.heightAt(500.0), absoluteTolerance = 1e-9)
        assertEquals(0.0, ground.slopeAt(-500.0), absoluteTolerance = 1e-9)
        assertEquals(0.0, ground.slopeAt(500.0), absoluteTolerance = 1e-9)
    }

    @Test
    fun hillyGroundNeedsPointsFromLeftToRight() {
        assertFailsWith<IllegalArgumentException> { HillyGround(listOf(GroundPoint(0.0, 0.0))) }
        assertFailsWith<IllegalArgumentException> { HillyGround(listOf(GroundPoint(5.0, 0.0), GroundPoint(5.0, 1.0))) }
    }

    @Test
    fun aParticleLandsOnASlopeAndStaysAboveIt() {
        val ground = HillyGround(listOf(GroundPoint(0.0, 100.0), GroundPoint(1000.0, 400.0)))
        val world = World(ground)
        val particle = world.addParticle(200.0, 0.0)

        repeat(360) {
            world.step()
            assertTrue(particle.y <= ground.heightAt(particle.x) + 1e-9, "sank into the slope at ${particle.x}")
        }

        assertEquals(ground.heightAt(particle.x), particle.y, absoluteTolerance = 0.5)
    }

    @Test
    fun iceSlidesDownhillAndGripHolds() {
        fun slide(friction: Double): Double {
            val ground = HillyGround(listOf(GroundPoint(0.0, 0.0), GroundPoint(10_000.0, 5_000.0))) // right is downhill
            val world = World(ground, PhysicsConfig(groundFriction = friction))
            val particle = world.addParticle(100.0, ground.heightAt(100.0))
            world.runSteps(120) // 1 second
            return particle.x - 100.0
        }

        val onIce = slide(friction = 0.0)
        val withGrip = slide(friction = 0.8)

        assertTrue(onIce > 100.0, "slid only $onIce on ice")
        assertTrue(withGrip in 0.0..onIce / 10, "slid $withGrip with grip, $onIce on ice")
    }

    @Test
    fun hillyGroundThatIsFlatBehavesExactlyLikeFlatGround() {
        fun fingerprint(world: World): List<Double> {
            val box = SoftBody.grid(left = 0.0, top = 0.0, width = 60.0, height = 40.0, columns = 4, rows = 3, stiffness = 0.4)
            world.add(box)
            box.particles.first().setVelocity(150.0, -80.0, world.config.stepSeconds)
            world.runSteps(240)
            return box.particles.flatMap { listOf(it.x, it.y) }
        }

        val flat = fingerprint(World(groundY = 200.0))
        val hilly = fingerprint(World(HillyGround(listOf(GroundPoint(-900.0, 200.0), GroundPoint(0.0, 200.0), GroundPoint(900.0, 200.0)))))

        assertEquals(flat, hilly)
    }
}
