package io.github.sillymarvellouschad.sketchbeasts.title

import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TitleBeastTest {
    /** 20 seconds of walking. */
    private val steps = 2400

    @Test
    fun theTitleBeastsCodeIsAProperBeast() {
        assertNotNull(CreatureCode.decode(TitleBeast.CODE))
    }

    @Test
    fun theTitleBeastWalksAlong() {
        val walker = TitleBeast.newWalker()
        val startX = walker.creature.core.x

        repeat(steps) { walker.step() }

        val metres = (walker.creature.core.x - startX) / 100
        assertTrue(metres >= 15, "The title beast only walked $metres m in 20 seconds")
    }

    @Test
    fun theTitleBeastStaysTheRightWayUp() {
        val walker = TitleBeast.newWalker()
        val creature = walker.creature
        val head = creature.inkChains.flatten().maxBy { (it.x - creature.core.x) + (creature.core.y - it.y) }
        var upright = 0

        repeat(steps) {
            walker.step()
            if (head.y < creature.core.y) upright++
        }

        assertTrue(upright >= steps * 8 / 10, "The title beast was upright for only $upright of $steps steps")
    }
}
