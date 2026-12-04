package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.World
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MuscleTest {
    private val square = stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)

    @Test
    fun directionGroupsGoClockwiseFromTheRightInEighths() {
        // Screen coordinates: y grows downwards, so "clockwise" goes right → down → left → up.
        val expected =
            listOf(
                (10.0 to 3.0) to 0, // right, a little down
                (3.0 to 10.0) to 1, // down, a little right
                (-3.0 to 10.0) to 2, // down, a little left
                (-10.0 to 3.0) to 3, // left, a little down
                (-10.0 to -3.0) to 4, // left, a little up
                (-3.0 to -10.0) to 5, // up, a little left
                (3.0 to -10.0) to 6, // up, a little right
                (10.0 to -3.0) to 7, // right, a little up
            )
        for ((offset, group) in expected) {
            assertEquals(group, directionGroup(offset.first, offset.second), "offset $offset")
        }
    }

    @Test
    fun everySpringIsAMuscleInTheGroupItsMiddlePointsInto() {
        val creature = buildCreature(listOf(square), centerX = 0.0, bottomY = 0.0)

        assertTrue(creature.body.springs.isNotEmpty())
        assertEquals(creature.body.springs.size, creature.muscles.size)
        assertEquals(creature.body.springs.toSet(), creature.muscles.map { it.spring }.toSet())
        creature.muscles.forEach { muscle ->
            val middleX = (muscle.spring.a.x + muscle.spring.b.x) / 2
            val middleY = (muscle.spring.a.y + muscle.spring.b.y) / 2
            assertEquals(directionGroup(middleX - creature.core.x, middleY - creature.core.y), muscle.group)
        }
    }

    @Test
    fun flexSetsEachMusclesLengthFromItsGroupsRhythm() {
        val creature = buildCreature(listOf(square), centerX = 0.0, bottomY = 0.0)
        val baseLengths = creature.muscles.map { it.spring.restLength }
        // Group 0 squeezes at the peak of its wave, every other group is relaxed.
        val gait =
            Gait(
                cyclesPerSecond = 1.0,
                rhythms =
                    List(Gait.MUSCLE_GROUPS) {
                        Rhythm(
                            phase = 0.25,
                            strength =
                                if (it ==
                                    0
                                ) {
                                    0.2
                                } else {
                                    0.0
                                },
                        )
                    },
            )

        creature.flex(gait, timeSeconds = 0.0) // wave(0 × 1 + 0.25) = 1

        assertTrue(creature.muscles.any { it.group == 0 }, "test shape has no muscle in group 0")
        creature.muscles.forEachIndexed { i, muscle ->
            val expected = if (muscle.group == 0) baseLengths[i] * 1.2 else baseLengths[i]
            assertEquals(expected, muscle.spring.restLength, absoluteTolerance = 1e-9)
        }
    }

    @Test
    fun gaitNeedsOneRhythmPerMuscleGroup() {
        assertFailsWith<IllegalArgumentException> {
            Gait(cyclesPerSecond = 1.0, rhythms = List(3) { Rhythm(phase = 0.0, strength = 0.1) })
        }
    }

    @Test
    fun relaxedMusclesLeaveTheCreatureWhereItLands() {
        val walker = squareWalker(waveGait(strength = 0.0))
        val start = walker.creature.core.x

        repeat(600) { walker.step() } // 5 seconds

        val moved = walker.creature.core.x - start
        assertTrue(abs(moved) < 10.0, "relaxed creature moved $moved")
    }

    @Test
    fun aTravellingWaveMakesTheCreatureMove() {
        val walker = squareWalker(waveGait(strength = 0.3))
        val start = walker.creature.core.x

        repeat(600) { walker.step() } // 5 seconds

        val moved = walker.creature.core.x - start
        assertTrue(abs(moved) > 40.0, "wave moved the creature only $moved")
    }

    @Test
    fun differentGaitsTakeTheCreatureDifferentDistances() {
        // Learning picks the gait that goes furthest, so the choice of gait has to matter.
        val forwards = squareWalker(waveGait(strength = 0.3))
        val backwards = squareWalker(waveGait(strength = 0.3, reversed = true))
        val forwardsStart = forwards.creature.core.x
        val backwardsStart = backwards.creature.core.x

        repeat(600) {
            forwards.step()
            backwards.step()
        }

        val forwardsMoved = forwards.creature.core.x - forwardsStart
        val backwardsMoved = backwards.creature.core.x - backwardsStart
        assertTrue(abs(forwardsMoved - backwardsMoved) > 40.0, "forwards moved $forwardsMoved, backwards moved $backwardsMoved")
    }

    @Test
    fun walkerClockAdvancesOneStepAtATime() {
        val walker = squareWalker(waveGait(strength = 0.0))

        repeat(240) { walker.step() }

        assertEquals(2.0, walker.timeSeconds, absoluteTolerance = 1e-9) // 240 steps × 1/120 s
    }

    private fun squareWalker(gait: Gait): Walker {
        val world = World(groundY = 400.0)
        val creature = buildCreature(listOf(square), centerX = 200.0, bottomY = 400.0)
        world.add(creature.body)
        return Walker(world, creature, gait)
    }
}
