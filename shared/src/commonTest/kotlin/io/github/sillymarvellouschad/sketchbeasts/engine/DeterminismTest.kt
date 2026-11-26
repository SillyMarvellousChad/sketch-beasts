package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The learning feature relies on physics giving *exactly* the same numbers on every
 * platform, so the same doodle learns the same way on a phone, a desktop and in a
 * browser. These expected numbers were recorded on Desktop (JVM). The test runs on
 * every target, so if any platform's maths drifts by even one bit, it fails there.
 */
class DeterminismTest {

    @Test
    fun physicsGivesBitForBitTheSameResultOnEveryPlatform() {
        val world = World(groundY = 200.0)
        val box = SoftBody.grid(left = 0.0, top = 0.0, width = 60.0, height = 40.0, columns = 4, rows = 3, stiffness = 0.4)
        world.add(box)
        box.particles.first().setVelocity(150.0, -80.0, world.config.stepSeconds) // a kick, so it tumbles and slides

        world.runSteps(240) // 2 seconds: falling, landing, squashing, sliding

        val fingerprint = listOf(box.particles.first().x, box.particles.first().y, box.particles.last().x, box.particles.last().y)
        assertEquals(listOf(-13.161843312850884, 160.05419740486724, 46.87055509082736, 200.0), fingerprint)
    }
}
