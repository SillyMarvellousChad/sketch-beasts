package io.github.sillymarvellouschad.sketchbeasts.creature

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CreatureFlingTest {

    private val stepSeconds = 0.01

    /** A flat line 100 long, centred on (0, 0). */
    private fun lineCreature() =
        buildCreature(listOf(stroke(0f to 0f, 500f to 0f)), centerX = 0.0, bottomY = 0.0, targetSize = 100.0)

    @Test
    fun flingSendsEveryParticleTowardsTheTarget() {
        val creature = lineCreature()

        creature.fling(towardX = 0.0, towardY = -50.0, speed = 300.0, stepSeconds = stepSeconds) // straight up

        assertTrue(creature.body.particles.isNotEmpty())
        creature.body.particles.forEach {
            assertEquals(0.0, it.velocityX(stepSeconds), absoluteTolerance = 1e-6)
            assertEquals(-300.0, it.velocityY(stepSeconds), absoluteTolerance = 1e-6)
        }
    }

    @Test
    fun flingAtTheCreaturesOwnCentreThrowsItStraightUp() {
        val creature = lineCreature()

        creature.fling(towardX = 0.0, towardY = 0.0, speed = 300.0, stepSeconds = stepSeconds)

        assertTrue(creature.body.particles.isNotEmpty())
        creature.body.particles.forEach {
            assertEquals(0.0, it.velocityX(stepSeconds), absoluteTolerance = 1e-6)
            assertEquals(-300.0, it.velocityY(stepSeconds), absoluteTolerance = 1e-6)
        }
    }
}
