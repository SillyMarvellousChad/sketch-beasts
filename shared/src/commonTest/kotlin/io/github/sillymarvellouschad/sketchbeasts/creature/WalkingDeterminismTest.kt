package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.World
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Learning tries many gaits and keeps the one that walks furthest. For the same doodle
 * to learn the same way on every device, a walking creature has to give *exactly* the
 * same numbers everywhere: building it from strokes, its muscles and their wave, and
 * the physics. These numbers were recorded on Desktop (JVM), and the test runs on
 * every platform.
 */
class WalkingDeterminismTest {
    @Test
    fun aWalkingCreatureMovesBitForBitTheSameOnEveryPlatform() {
        val strokes =
            listOf(
                stroke(0f to 0f, 90f to 10f, 100f to 70f, 10f to 60f, 0f to 0f), // a lumpy body
                stroke(20f to 60f, 5f to 110f), // leg
                stroke(80f to 65f, 95f to 115f), // leg
            )
        val world = World(groundY = 400.0)
        val creature = buildCreature(strokes, centerX = 200.0, bottomY = 400.0)
        world.add(creature.body)
        val walker = Walker(world, creature, waveGait(strength = 0.3))

        repeat(360) { walker.step() } // 3 seconds of walking

        val foot = creature.inkChains[1].last()
        val fingerprint = listOf(creature.core.x, creature.core.y, foot.x, foot.y)
        assertEquals(listOf(495.0394390487564, 312.28632931527477, 465.4839979061557, 254.14399879108205), fingerprint)
    }
}
