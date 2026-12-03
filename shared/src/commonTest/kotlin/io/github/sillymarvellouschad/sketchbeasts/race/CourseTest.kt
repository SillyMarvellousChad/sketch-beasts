package io.github.sillymarvellouschad.sketchbeasts.race

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CourseTest {

    private val seeds = 1L..50L

    @Test
    fun theSameSeedMakesTheSameCourse() {
        assertEquals(makeCourse(seed = 7).ground.points, makeCourse(seed = 7).ground.points)
    }

    @Test
    fun differentSeedsMakeDifferentCourses() {
        assertNotEquals(makeCourse(seed = 1).ground.points, makeCourse(seed = 2).ground.points)
    }

    @Test
    fun everyCourseStartsAndFinishesOnFlatGround() {
        for (seed in seeds) {
            val course = makeCourse(seed)
            for (x in -300..250 step 10) assertEquals(0.0, course.ground.heightAt(x.toDouble()), "seed $seed, start at $x")
            val finishHeight = course.ground.heightAt(course.length)
            for (x in -50..300 step 10) assertEquals(finishHeight, course.ground.heightAt(course.length + x), "seed $seed, finish + $x")
        }
    }

    @Test
    fun noSlopeIsTooSteepToClimb() {
        for (seed in seeds) {
            for (x in 0..2000 step 5) {
                val slope = makeCourse(seed).ground.slopeAt(x.toDouble())
                assertTrue(abs(slope) <= STEEPEST_SLOPE + 1e-9, "seed $seed has a slope of $slope at $x")
            }
        }
    }

    @Test
    fun everyCourseHasRealHills() {
        for (seed in seeds) {
            val heights = makeCourse(seed).ground.points.map { it.y }
            assertTrue(heights.max() - heights.min() >= 20.0, "seed $seed is almost flat: ${heights.max() - heights.min()}")
        }
    }
}
