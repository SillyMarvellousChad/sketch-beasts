package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode
import io.github.sillymarvellouschad.sketchbeasts.title.TitleBeast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoursesTest {
    private val numbers = 1..COURSE_COUNT

    @Test
    fun thereAreTenCoursesEachWithItsOwnName() {
        val names = numbers.map { courseNumbered(it).name }

        assertEquals(10, COURSE_COUNT)
        assertEquals(COURSE_COUNT, names.toSet().size, "Names: $names")
        assertTrue(names.none { it.isBlank() })
    }

    @Test
    fun courseNumbersGoRoundAfterTheTenth() {
        assertEquals(courseNumbered(1).name, courseNumbered(11).name)
        assertEquals(courseNumbered(10).name, courseNumbered(20).name)
    }

    @Test
    fun everyCourseIsADifferentShape() {
        assertEquals(COURSE_COUNT, numbers.map { courseNumbered(it).ground.points }.toSet().size)
    }

    @Test
    fun everyCourseStartsAndFinishesOnFlatGround() {
        for (number in numbers) {
            val course = courseNumbered(number)
            for (x in -300..250 step 10) assertEquals(0.0, course.ground.heightAt(x.toDouble()), "course $number, start at $x")
            val finish = course.ground.heightAt(course.length)
            for (x in -50..300 step 10) assertEquals(finish, course.ground.heightAt(course.length + x), "course $number, finish + $x")
        }
    }

    @Test
    fun everyCourseStaysOnTheScreen() {
        for (number in numbers) {
            val heights = courseNumbered(number).ground.points.map { it.y }
            assertTrue(
                heights.min() >= HIGHEST_GROUND && heights.max() <= LOWEST_GROUND,
                "course $number goes from ${heights.min()} to ${heights.max()}",
            )
        }
    }

    @Test
    fun obstaclesAreOnTheCourse() {
        for (number in numbers) {
            val course = courseNumbered(number)
            assertTrue(course.obstacles.all { it.x in 0.0..course.length }, "course $number has an obstacle off the course")
        }
    }

    @Test
    fun everyCourseCanBeFinished() {
        val bug = checkNotNull(CreatureCode.decode(TitleBeast.CODE))
        for (number in numbers) {
            val race = Race(bug, TitleBeast.GAIT, courseNumbered(number))
            var progressBefore = 0.0
            var steps = 0
            while (race.state == RaceState.Racing) {
                race.step()
                steps++
                // Hop whenever it has been stuck for a second, like a player would.
                if (steps % CHECK_STEPS == 0) {
                    if (race.progress - progressBefore < STUCK && race.canHop) race.hop()
                    progressBefore = race.progress
                }
            }
            assertEquals(
                RaceState.Finished,
                race.state,
                "course $number: the title bug only got ${(race.progress * 100).toInt()}% of the way",
            )
        }
    }

    private companion object {
        const val CHECK_STEPS = 120
        const val STUCK = 0.01
    }
}
