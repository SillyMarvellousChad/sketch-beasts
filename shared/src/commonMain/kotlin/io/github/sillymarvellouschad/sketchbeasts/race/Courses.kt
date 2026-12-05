// Each course is a design made of measurements, in world units (100 to a metre).
@file:Suppress("MagicNumber")

package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.engine.GroundPoint
import io.github.sillymarvellouschad.sketchbeasts.engine.HillyGround
import io.github.sillymarvellouschad.sketchbeasts.learning.SeededRandom
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** How many courses there are. "Next course" after the last one goes back to the first. */
const val COURSE_COUNT = 10

/** No course climbs higher than this, so the ground stays on the screen. Remember that up is smaller y. */
const val HIGHEST_GROUND = -260.0

/** No course dips lower than this, so the ground stays on the screen. */
const val LOWEST_GROUND = 90.0

/** Flat ground behind the start line, so a beast never starts near an edge. */
private const val RUN_UP = 300.0

/** Every course starts with this much flat ground after the start line. */
private const val START_FLAT = 300.0

/** Every course finishes with at least this much flat ground before the line. */
private const val FINISH_FLAT = 100.0

/** Flat ground past the finish line, so a beast that crosses it has somewhere to stand. */
private const val RUN_OUT = 300.0

/** How many straight pieces make up a log's round top. */
private const val LOG_PIECES = 8

/** How steep a wall's sides are: it rises this many units for every one along. */
private const val WALL_STEEPNESS = 4.0

/**
 * Course number [number], from 1 to [COURSE_COUNT]. Numbers past the last course go round
 * again, so course 11 is course 1. Every course is designed by hand, so the same number is
 * always the same course, on every device.
 */
fun courseNumbered(number: Int): Course = COURSES[(number - 1).mod(COURSE_COUNT)]()

private val COURSES: List<() -> Course> =
    listOf(
        ::meadowStroll,
        ::logHop,
        ::rollingHills,
        ::staircase,
        ::rockyRoad,
        ::theBigDip,
        ::skiJump,
        ::speedBumps,
        ::wallClimb,
        ::grandFinale,
    )

/** 1. A gentle warm-up: two soft hills, flowers and sunshine. */
private fun meadowStroll(): Course =
    Track()
        .flat(150.0)
        .climb(300.0, 30.0)
        .flat(200.0)
        .drop(300.0, 30.0)
        .climb(200.0, 15.0)
        .drop(200.0, 15.0)
        .scatter(Prop.Grass, every = 130.0)
        .place(Prop.Sun, Prop.Flower to 380.0, Prop.Flower to 900.0, Prop.Flower to 1500.0)
        .place(Prop.Tree to 600.0, Prop.Tree to 1300.0, Prop.Cloud to 200.0, Prop.Cloud to 900.0, Prop.Cloud to 1600.0)
        .build("Meadow Stroll", length = 2000.0)

/** 2. Flat, but with four logs lying across the path. */
private fun logHop(): Course =
    Track()
        .flat(100.0)
        .log(16.0)
        .flat(330.0)
        .log(18.0)
        .flat(330.0)
        .log(16.0)
        .flat(330.0)
        .log(20.0)
        .scatter(Prop.Grass, every = 150.0)
        .place(Prop.Tree to 250.0, Prop.Tree to 700.0, Prop.Tree to 1100.0, Prop.Tree to 1700.0, Prop.Cloud to 500.0, Prop.Cloud to 1400.0)
        .build("Log Hop", length = 2000.0)

/** 3. Hills made by chance, the same every time. */
private fun rollingHills(): Course =
    Track()
        .hills(seed = 3, until = 1850.0)
        .scatter(Prop.Grass, every = 170.0)
        .place(Prop.Cloud to 300.0, Prop.Cloud to 1000.0, Prop.Cloud to 1700.0, Prop.Tree to 900.0)
        .build("Rolling Hills", length = 2000.0)

/** 4. Three steps up, with a flag on each, then a long slope down. */
private fun staircase(): Course =
    Track()
        .flat(100.0)
        .climb(8.0, 25.0)
        .flat(170.0)
        .climb(8.0, 25.0)
        .flat(170.0)
        .climb(8.0, 25.0)
        .flat(250.0)
        .drop(450.0, 75.0)
        .place(Prop.Flag to 480.0, Prop.Flag to 660.0, Prop.Flag to 850.0, Prop.Cloud to 400.0, Prop.Cloud to 1300.0)
        .build("Staircase", length = 2200.0)

/** 5. A desert track scattered with rocks of every size. */
private fun rockyRoad(): Course =
    Track()
        .flat(80.0)
        .rock(70.0, 22.0)
        .flat(180.0)
        .rock(90.0, 30.0)
        .flat(140.0)
        .rock(50.0, 16.0)
        .flat(60.0)
        .rock(60.0, 20.0)
        .flat(200.0)
        .climb(200.0, 30.0)
        .rock(80.0, 28.0)
        .drop(250.0, 30.0)
        .rock(60.0, 18.0)
        .place(Prop.Sun, Prop.Cactus to 300.0, Prop.Cactus to 800.0, Prop.Cactus to 1300.0, Prop.Cactus to 1950.0)
        .build("Rocky Road", length = 2200.0)

/** 6. Down into a deep hollow with a puddle at the bottom, and out again. */
private fun theBigDip(): Course =
    Track()
        .flat(250.0)
        .dip(slope = 260.0, depth = 80.0, bottom = 140.0)
        .scatter(Prop.Grass, every = 160.0)
        .place(Prop.Tree to 450.0, Prop.Tree to 1300.0, Prop.Cloud to 700.0, Prop.Cloud to 1500.0)
        .build("The Big Dip", length = 2000.0)

/** 7. Up a long snowy ramp and off the edge, then a little jump to finish. */
private fun skiJump(): Course =
    Track()
        .flat(100.0)
        .climb(600.0, 120.0)
        .flat(60.0)
        .drop(100.0, 120.0)
        .flat(250.0)
        .climb(300.0, 35.0)
        .drop(60.0, 35.0)
        .scatter(Prop.Snowflake, every = 90.0)
        .place(Prop.Pine to 250.0, Prop.Pine to 1100.0, Prop.Pine to 1350.0, Prop.Pine to 2000.0)
        .build("Ski Jump", length = 2400.0)

/** 8. Ten little bumps in a row. */
private fun speedBumps(): Course =
    Track()
        .flat(100.0)
        .bumps(count = 10, width = 50.0, height = 12.0, gap = 60.0)
        .scatter(Prop.Grass, every = 140.0)
        .place(Prop.Flag to 380.0, Prop.Flag to 1520.0, Prop.Cloud to 600.0, Prop.Cloud to 1300.0)
        .build("Speed Bumps", length = 2000.0)

/** 9. Two brick walls, the second one higher. Save a hop for each. */
private fun wallClimb(): Course =
    Track()
        .flat(350.0)
        .wall(45.0, top = 60.0)
        .flat(450.0)
        .wall(60.0, top = 80.0)
        .place(Prop.Cloud to 300.0, Prop.Cloud to 1000.0, Prop.Cloud to 1700.0, Prop.Flag to 1850.0)
        .build("Wall Climb", length = 2000.0)

/** 10. A bit of everything: a log, a rock, a hollow, a wall and a jump. */
private fun grandFinale(): Course =
    Track()
        .flat(100.0)
        .log(14.0)
        .flat(220.0)
        .rock(60.0, 18.0)
        .flat(150.0)
        .dip(slope = 220.0, depth = 40.0, bottom = 100.0)
        .flat(200.0)
        .wall(35.0, top = 60.0)
        .flat(200.0)
        .climb(200.0, 30.0)
        .drop(80.0, 30.0)
        .scatter(Prop.Grass, every = 200.0)
        .place(Prop.Tree to 300.0, Prop.Cactus to 1000.0, Prop.Pine to 1750.0, Prop.Flag to 2420.0, Prop.Flag to 2480.0)
        .place(Prop.Cloud to 600.0, Prop.Cloud to 1500.0, Prop.Cloud to 2300.0)
        .build("Grand Finale", length = 2600.0)

/**
 * Builds a course from left to right, one piece at a time: flat ground, slopes and
 * obstacles. Each piece starts where the last one ended. In y, down is positive, so a
 * climb makes y smaller.
 */
@Suppress("TooManyFunctions") // A builder has one function for each kind of piece.
private class Track {
    private val points = mutableListOf(GroundPoint(-RUN_UP, 0.0), GroundPoint(START_FLAT, 0.0))
    private val obstacles = mutableListOf<Obstacle>()
    private val scenery = mutableListOf<Scenery>()

    private val x: Double get() = points.last().x
    private val y: Double get() = points.last().y

    private fun to(
        along: Double,
        down: Double,
    ) = apply { points += GroundPoint(x + along, y + down) }

    fun flat(width: Double) = to(width, 0.0)

    fun climb(
        width: Double,
        height: Double,
    ) = to(width, -height)

    fun drop(
        width: Double,
        depth: Double,
    ) = to(width, depth)

    /** A log lying across the path, half sunk into the ground: a round bump. */
    fun log(radius: Double) =
        apply {
            val base = y
            val middle = x + radius
            obstacles += Obstacle(ObstacleKind.Log, middle, 2 * radius, radius)
            for (piece in 1..LOG_PIECES) {
                val angle = PI - PI * piece / LOG_PIECES
                points += GroundPoint(middle + radius * cos(angle), base - radius * sin(angle))
            }
        }

    /** A rock: a lumpy bump, steeper on the near side. */
    fun rock(
        width: Double,
        height: Double,
    ) = apply {
        val start = x
        val base = y
        obstacles += Obstacle(ObstacleKind.Rock, start + width / 2, width, height)
        for ((along, up) in ROCK_SHAPE) points += GroundPoint(start + along * width, base - up * height)
    }

    /** A wall with steep sides and a flat top, [top] wide. */
    fun wall(
        height: Double,
        top: Double,
    ) = apply {
        val side = height / WALL_STEEPNESS
        obstacles += Obstacle(ObstacleKind.Wall, x + side + top / 2, top + 2 * side, height)
        climb(side, height)
        flat(top)
        drop(side, height)
    }

    /** Down a slope into a hollow with a puddle in the flat bottom, and back up again. */
    fun dip(
        slope: Double,
        depth: Double,
        bottom: Double,
    ) = apply {
        drop(slope, depth)
        obstacles += Obstacle(ObstacleKind.Puddle, x + bottom / 2, bottom, depth)
        flat(bottom)
        climb(slope, depth)
    }

    /** A row of [count] little bumps, [gap] apart. */
    fun bumps(
        count: Int,
        width: Double,
        height: Double,
        gap: Double,
    ) = apply {
        repeat(count) {
            climb(width / 2, height)
            drop(width / 2, height)
            flat(gap)
        }
    }

    /** Random hills up to [until], made from [seed], so they're the same every time. */
    fun hills(
        seed: Long,
        until: Double,
    ) = apply {
        val random = SeededRandom(seed)
        var climbing = true
        while (until - x >= SHORTEST_HILL) {
            val width = random.nextDouble(SHORTEST_HILL, LONGEST_HILL).coerceAtMost(until - x)
            val change = width * random.nextDouble(STEEPEST_SLOPE / 3, STEEPEST_SLOPE)
            val newY = (if (climbing) y - change else y + change).coerceIn(-HIGHEST_HILL, DEEPEST_DIP)
            points += GroundPoint(x + width, newY)
            climbing = !climbing
        }
    }

    /** [prop] every [every] units along the whole course. */
    fun scatter(
        prop: Prop,
        every: Double,
    ) = apply {
        var at = 0.0
        while (at < x + RUN_OUT) {
            scenery += Scenery(prop, at)
            at += every
        }
    }

    /** Props at set places along the course. */
    fun place(vararg props: Pair<Prop, Double>) = apply { props.forEach { (prop, at) -> scenery += Scenery(prop, at) } }

    /** A prop that isn't anywhere in particular, like the sun, plus props at set places. */
    fun place(
        everywhere: Prop,
        vararg props: Pair<Prop, Double>,
    ) = apply {
        scenery += Scenery(everywhere, 0.0)
        place(*props)
    }

    /** Finishes the course [length] units from the start, with flat ground before and past the line. */
    fun build(
        name: String,
        length: Double,
    ): Course {
        check(x <= length - FINISH_FLAT) { "$name is too long for its finish at $length" }
        points += GroundPoint(length + RUN_OUT, y)
        return Course(HillyGround(points), length, name, obstacles.toList(), scenery.toList())
    }

    private companion object {
        /** A rock's outline, as fractions of its width along and its height up. */
        val ROCK_SHAPE = listOf(0.12 to 0.55, 0.3 to 0.9, 0.5 to 1.0, 0.68 to 0.8, 0.86 to 0.45, 1.0 to 0.0)
        const val SHORTEST_HILL = 80.0
        const val LONGEST_HILL = 180.0
        const val HIGHEST_HILL = 120.0
        const val DEEPEST_DIP = 60.0
    }
}
