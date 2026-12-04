package io.github.sillymarvellouschad.sketchbeasts.creature

import androidx.compose.ui.geometry.Offset
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.World
import io.github.sillymarvellouschad.sketchbeasts.engine.distance
import io.github.sillymarvellouschad.sketchbeasts.engine.runSteps
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CreatureBuilderTest {
    /** A flat line 500 long. At target size 140 it shrinks to 140 long. */
    private val line = stroke(0f to 0f, 500f to 0f)

    @Test
    fun creatureIsScaledToTheTargetSizeAndPlacedOnItsBottomCentre() {
        val creature = buildCreature(listOf(line), centerX = 200.0, bottomY = 300.0, targetSize = 140.0)

        val particles = creature.body.particles
        assertTrue(particles.isNotEmpty())
        assertEquals(130.0, particles.minOf { it.x }, absoluteTolerance = 1e-9) // 200 - 140 / 2
        assertEquals(270.0, particles.maxOf { it.x }, absoluteTolerance = 1e-9) // 200 + 140 / 2
        particles.forEach { assertEquals(300.0, it.y, absoluteTolerance = 1e-9) }
    }

    @Test
    fun particlesAreEvenlySpacedAlongTheInk() {
        val creature = buildCreature(listOf(line), centerX = 200.0, bottomY = 300.0, targetSize = 140.0, minSpacing = 10.0)

        assertEquals(1, creature.inkChains.size)
        val chain = creature.inkChains.single()
        assertEquals(15, chain.size) // 140 long, 10 apart = 14 gaps = 15 particles
        chain.zipWithNext().forEach { (a, b) -> assertEquals(10.0, distance(a, b), absoluteTolerance = 1e-6) }
    }

    @Test
    fun inkChainsRunInTheDirectionTheStrokeWasDrawn() {
        val creature = buildCreature(listOf(line), centerX = 200.0, bottomY = 300.0, targetSize = 140.0)

        assertEquals(1, creature.inkChains.size)
        val chain = creature.inkChains.single()
        assertEquals(130.0, chain.first().x, absoluteTolerance = 1e-9)
        assertEquals(270.0, chain.last().x, absoluteTolerance = 1e-9)
    }

    @Test
    fun bigDrawingsStayWithinTheParticleBudget() {
        // A zigzag of 20 lines, each 100 long: 2000 units of ink. Scaled to 400 wide it's 800 long.
        val zigzag = stroke(*Array(21) { i -> (i * 50f) to (if (i % 2 == 0) 0f else 86.6f) })

        val creature = buildCreature(listOf(zigzag), centerX = 0.0, bottomY = 0.0, targetSize = 400.0, maxParticles = 40)

        val count = creature.body.particles.size
        assertTrue(count in 30..40, "$count particles for a budget of 40")
    }

    @Test
    fun crossingStrokesBecomeOneBody() {
        val plus = listOf(stroke(0f to 50f, 100f to 50f), stroke(50f to 0f, 50f to 100f))

        val creature = buildCreature(plus, centerX = 0.0, bottomY = 0.0)

        assertTrue(isConnected(creature.body), "the two lines of the plus fell apart")
    }

    @Test
    fun separateStrokesAreTiedTogether() {
        val twoBars = listOf(stroke(0f to 0f, 100f to 0f), stroke(0f to 100f, 100f to 100f))

        val creature = buildCreature(twoBars, centerX = 0.0, bottomY = 0.0)

        assertTrue(isConnected(creature.body), "the two separate bars aren't joined")
    }

    @Test
    fun creatureStartsWithEverySpringRelaxed() {
        val creature = buildCreature(listOf(stroke(0f to 0f, 80f to 40f, 20f to 100f)), centerX = 0.0, bottomY = 0.0)

        assertTrue(creature.body.springs.isNotEmpty())
        creature.body.springs.forEach { spring ->
            assertEquals(distance(spring.a, spring.b), spring.restLength, absoluteTolerance = 1e-9)
        }
    }

    @Test
    fun aDrawnSquareLandsAndKeepsMostOfItsHeight() {
        val square = stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)
        val world = World(groundY = 400.0)
        val creature = buildCreature(listOf(square), centerX = 200.0, bottomY = 200.0, targetSize = 140.0)
        world.add(creature.body)

        world.runSteps(360) // 3 seconds

        val ys = creature.body.particles.map { it.y }
        assertTrue(ys.isNotEmpty())
        assertEquals(400.0, ys.max(), absoluteTolerance = 0.5) // landed
        val height = ys.max() - ys.min()
        assertTrue(height >= 0.8 * 140, "square sagged to $height tall, drawn 140 tall")
    }

    @Test
    fun aDrawnBeastStandsOnItsLegs() {
        // An oval body, two legs and a tail, like a player might draw.
        val body =
            InkStroke(
                (0..16).map { i ->
                    val angle = i / 16.0 * 2 * PI
                    Offset((672 + 250 * cos(angle)).toFloat(), (1300 + 150 * sin(angle)).toFloat())
                },
            )
        val beast =
            listOf(
                body,
                stroke(560f to 1440f, 530f to 1550f, 500f to 1660f),
                stroke(790f to 1440f, 820f to 1550f, 850f to 1660f),
                stroke(420f to 1270f, 300f to 1180f, 240f to 1060f),
            )
        val world = World(groundY = 400.0)
        val creature = buildCreature(beast, centerX = 200.0, bottomY = 200.0)
        val drawnHeight = creature.body.particles.maxOf { it.y } - creature.body.particles.minOf { it.y }
        world.add(creature.body)

        world.runSteps(360) // 3 seconds

        // If the legs buckled, the beast would be sitting on its belly.
        val height = creature.body.particles.maxOf { it.y } - creature.body.particles.minOf { it.y }
        assertTrue(height >= 0.8 * drawnHeight, "beast is $height tall, drawn $drawnHeight tall")
    }

    @Test
    fun separatePiecesDontFoldUpAroundTheCore() {
        // Two legs and a tail that don't touch each other: three separate pieces.
        val pieces =
            listOf(
                stroke(560f to 1440f, 530f to 1550f, 500f to 1660f),
                stroke(790f to 1440f, 820f to 1550f, 850f to 1660f),
                stroke(420f to 1270f, 300f to 1180f, 240f to 1060f),
            )
        val world = World(groundY = 400.0)
        val creature = buildCreature(pieces, centerX = 200.0, bottomY = 200.0)
        val ink = creature.inkChains.flatten()
        val drawnPositions = ink.map { it.x to it.y }
        world.add(creature.body)

        world.runSteps(360) // 3 seconds

        // Joined only through the core, the pieces swing round it like a hinge and fold into a heap.
        // (Height alone can't tell that apart from the creature simply toppling onto its side,
        // so this compares the distances between every pair of ink particles instead.)
        val change = averageShapeChange(drawnPositions, ink)
        assertTrue(change < 0.15, "distances between particles changed by ${(change * 100).toInt()}% on average")
    }

    /** How much the distances between particles changed, on average, as a fraction (0.1 = 10%). */
    private fun averageShapeChange(
        before: List<Pair<Double, Double>>,
        after: List<Particle>,
    ): Double {
        var total = 0.0
        var pairs = 0
        for (i in before.indices) {
            for (j in i + 1 until before.size) {
                val was = hypot(before[j].first - before[i].first, before[j].second - before[i].second)
                if (was < 1e-6) continue
                total += abs(distance(after[i], after[j]) - was) / was
                pairs++
            }
        }
        return total / pairs
    }

    @Test
    fun aDroppedDrawingSettlesWithoutWanderingOff() {
        val square = stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f)
        val world = World(groundY = 400.0)
        val creature = buildCreature(listOf(square), centerX = 200.0, bottomY = 200.0, targetSize = 140.0)
        world.add(creature.body)

        world.runSteps(360) // 3 seconds

        // Dropped straight down, it should land roughly where it fell, not bounce or roll away.
        val drift = creature.body.particles.minOf { it.x } - 130.0
        assertTrue(abs(drift) < 10.0, "drifted $drift units sideways")
    }

    @Test
    fun needsAtLeastOneStroke() {
        assertFailsWith<IllegalArgumentException> {
            buildCreature(emptyList(), centerX = 0.0, bottomY = 0.0)
        }
    }
}
