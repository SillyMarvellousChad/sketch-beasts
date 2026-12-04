package io.github.sillymarvellouschad.sketchbeasts.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SoftBodyGridTest {
    private fun sampleGrid() =
        SoftBody.grid(
            left = 10.0,
            top = 20.0,
            width = 30.0,
            height = 60.0,
            columns = 4,
            rows = 3,
            stiffness = 0.5,
        )

    @Test
    fun gridSpreadsParticlesEvenlyAcrossTheRectangle() {
        val grid = sampleGrid()

        assertEquals(12, grid.particles.size)
        assertEquals(
            listOf(10.0, 20.0, 30.0, 40.0),
            grid.particles
                .map { it.x }
                .distinct()
                .sorted(),
        )
        assertEquals(
            listOf(20.0, 50.0, 80.0),
            grid.particles
                .map { it.y }
                .distinct()
                .sorted(),
        )
    }

    @Test
    fun gridStartsWithEverySpringRelaxed() {
        val grid = sampleGrid()

        assertTrue(grid.springs.isNotEmpty())
        grid.springs.forEach { spring ->
            assertEquals(distance(spring.a, spring.b), spring.restLength, absoluteTolerance = 1e-9)
        }
    }

    @Test
    fun gridConnectsEveryParticle() {
        val grid = sampleGrid()

        assertTrue(grid.particles.isNotEmpty())
        grid.particles.forEach { particle ->
            val links = grid.springs.count { it.a === particle || it.b === particle }
            assertTrue(links >= 3, "a particle has only $links springs")
        }
    }

    @Test
    fun gridNeedsAtLeastTwoColumnsAndTwoRows() {
        assertFailsWith<IllegalArgumentException> {
            SoftBody.grid(left = 0.0, top = 0.0, width = 10.0, height = 10.0, columns = 1, rows = 3, stiffness = 0.5)
        }
        assertFailsWith<IllegalArgumentException> {
            SoftBody.grid(left = 0.0, top = 0.0, width = 10.0, height = 10.0, columns = 3, rows = 1, stiffness = 0.5)
        }
    }
}
