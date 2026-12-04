package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.World
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GooglyEyesTest {
    private val step = 1.0 / 120.0

    private fun boxBeast() =
        buildCreature(
            listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)),
            centerX = 0.0,
            bottomY = 0.0,
        )

    @Test
    fun twoEyesSitAtTheTopFrontOfTheBeast() {
        val beast = boxBeast()

        val eyes = GooglyEyes(beast).eyes

        assertEquals(2, eyes.size)
        for (eye in eyes) {
            assertTrue(eye.centerX > beast.core.x, "The eye should be in front of the middle")
            assertTrue(eye.centerY < beast.core.y, "The eye should be above the middle")
        }
    }

    @Test
    fun theEyesSitSideBySideWithoutOverlapping() {
        val (left, right) = GooglyEyes(boxBeast()).eyes

        val apart = distance(left.centerX, left.centerY, right.centerX, right.centerY)

        assertTrue(apart >= 2 * GooglyEyes.EYE_RADIUS, "The eyes overlap: $apart apart")
        assertTrue(apart <= 3 * GooglyEyes.EYE_RADIUS, "The eyes are too far apart: $apart")
    }

    @Test
    fun theEyesFitInsideASquareCorner() {
        val beast = boxBeast()
        val ink = beast.inkChains.flatten()
        val top = ink.minOf { it.y }
        val right = ink.maxOf { it.x }

        for (eye in GooglyEyes(beast).eyes) {
            assertTrue(eye.centerY - top >= GooglyEyes.EYE_RADIUS, "The eye pokes out of the top: ${eye.centerY - top}")
            assertTrue(right - eye.centerX >= GooglyEyes.EYE_RADIUS, "The eye pokes out of the front: ${right - eye.centerX}")
        }
    }

    @Test
    fun theEyesMoveWithTheBody() {
        val beast = boxBeast()
        val eyes = GooglyEyes(beast).eyes
        val before = eyes.map { it.centerX to it.centerY }

        beast.body.particles.forEach {
            it.x += 50.0
            it.y -= 20.0
        }

        for ((eye, place) in eyes.zip(before)) {
            assertClose(place.first + 50.0, eye.centerX)
            assertClose(place.second - 20.0, eye.centerY)
        }
    }

    @Test
    fun pupilsFallToTheBottomOfStillEyes() {
        val eyes = GooglyEyes(boxBeast())

        repeat(240) { eyes.step(step) }

        for (eye in eyes.eyes) {
            assertClose(eye.centerX, eye.pupilX)
            assertClose(eye.centerY + GooglyEyes.EYE_RADIUS - GooglyEyes.PUPIL_RADIUS, eye.pupilY)
        }
    }

    @Test
    fun pupilsAreLeftBehindWhenTheBeastLurches() {
        val beast = boxBeast()
        val eyes = GooglyEyes(beast)
        repeat(240) { eyes.step(step) }

        beast.body.particles.forEach { it.x += 6.0 }
        eyes.step(step)

        for (eye in eyes.eyes) assertTrue(eye.pupilX < eye.centerX, "The pupil should lag behind, to the left")
    }

    @Test
    fun pupilsNeverLeaveTheirEyes() {
        val beast = boxBeast()
        val world = World(groundY = 0.0).apply { add(beast.body) }
        val eyes = GooglyEyes(beast)
        beast.fling(towardX = 100.0, towardY = -200.0, speed = 600.0, stepSeconds = world.config.stepSeconds)

        repeat(600) {
            world.step()
            eyes.step(world.config.stepSeconds)
            for (eye in eyes.eyes) {
                val off = distance(eye.centerX, eye.centerY, eye.pupilX, eye.pupilY)
                assertTrue(off <= GooglyEyes.EYE_RADIUS - GooglyEyes.PUPIL_RADIUS + 1e-9, "Pupil is $off from the middle")
            }
        }
    }

    private fun distance(
        ax: Double,
        ay: Double,
        bx: Double,
        by: Double,
    ) = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay))

    private fun assertClose(
        expected: Double,
        actual: Double,
    ) = assertTrue(abs(expected - actual) < 0.01, "Expected about $expected but got $actual")
}
