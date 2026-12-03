package io.github.sillymarvellouschad.sketchbeasts.learning

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SeededRandomTest {

    @Test
    fun sameSeedGivesTheSameNumbers() {
        val a = SeededRandom(seed = 42)
        val b = SeededRandom(seed = 42)

        repeat(100) { assertEquals(a.nextLong(), b.nextLong()) }
    }

    @Test
    fun differentSeedsGiveDifferentNumbers() {
        val a = SeededRandom(seed = 1)
        val b = SeededRandom(seed = 2)

        assertNotEquals(List(5) { a.nextLong() }, List(5) { b.nextLong() })
    }

    @Test
    fun doublesAreFromZeroUpToButNotIncludingOne() {
        val random = SeededRandom(seed = 7)

        repeat(10_000) {
            val value = random.nextDouble()
            assertTrue(value >= 0.0 && value < 1.0, "got $value")
        }
    }

    @Test
    fun doublesInARangeStayInsideIt() {
        val random = SeededRandom(seed = 7)

        repeat(10_000) {
            val value = random.nextDouble(from = -0.1, until = 0.1)
            assertTrue(value >= -0.1 && value < 0.1, "got $value")
        }
    }

    @Test
    fun doublesAreSpreadAcrossTheWholeRange() {
        val random = SeededRandom(seed = 7)
        val values = List(10_000) { random.nextDouble() }

        // Each tenth of the range should get roughly a tenth of the values.
        for (bucket in 0 until 10) {
            val count = values.count { (it * 10).toInt() == bucket }
            assertTrue(count in 850..1150, "bucket $bucket got $count of 10000")
        }
    }

    /**
     * Learning has to behave identically on every platform. These values were recorded
     * on Desktop (JVM). The test runs on every target.
     */
    @Test
    fun givesTheSameNumbersOnEveryPlatform() {
        val random = SeededRandom(seed = 2026)

        assertEquals(listOf(-2622126769270649565L, 8699989649721214301L, -6136402475954816882L), List(3) { random.nextLong() })
    }
}
