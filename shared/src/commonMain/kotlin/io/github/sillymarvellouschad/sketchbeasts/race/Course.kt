package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.engine.GroundPoint
import io.github.sillymarvellouschad.sketchbeasts.engine.HillyGround
import io.github.sillymarvellouschad.sketchbeasts.learning.SeededRandom

/**
 * The steepest slope a course may have: how far it rises or drops per unit along. At 0.2,
 * test creatures finished 15 of 48 races by walking alone and 35 of 48 with five hops.
 */
const val STEEPEST_SLOPE = 0.2

private const val LENGTH = 2000.0
private const val FLAT_START = 300.0
private const val FLAT_FINISH = 150.0
private const val SHORTEST_SLOPE = 80.0
private const val LONGEST_SLOPE = 180.0
private const val HIGHEST_HILL = -120.0
private const val DEEPEST_VALLEY = 60.0

/**
 * A race track: [ground] to cross, and the [length] a creature has to travel to finish.
 *
 * @param name what the course is called, like "Log Hop".
 * @param obstacles the logs, rocks and walls in the way. They're part of the [ground]'s
 *   shape; this list says what to draw on top of them.
 * @param scenery things drawn along the course that the beasts never touch.
 */
class Course(
    val ground: HillyGround,
    val length: Double,
    val name: String = "",
    val obstacles: List<Obstacle> = emptyList(),
    val scenery: List<Scenery> = emptyList(),
)

/**
 * Makes a hilly course from a [seed]. The same seed always makes the same course.
 *
 * It starts and finishes on flat ground. In between, slopes alternate between climbing
 * and dropping, each a random width and steepness, and never go above or below set limits.
 */
fun makeCourse(seed: Long): Course {
    val random = SeededRandom(seed)
    val points = mutableListOf(GroundPoint(-FLAT_START, 0.0), GroundPoint(FLAT_START, 0.0))
    val hillsEnd = LENGTH - FLAT_FINISH
    var climbing = random.nextDouble() < 0.5
    while (hillsEnd - points.last().x >= SHORTEST_SLOPE) {
        val from = points.last()
        val width = random.nextDouble(SHORTEST_SLOPE, LONGEST_SLOPE).coerceAtMost(hillsEnd - from.x)
        val change = width * random.nextDouble(STEEPEST_SLOPE / 3, STEEPEST_SLOPE)
        val y = (if (climbing) from.y - change else from.y + change).coerceIn(HIGHEST_HILL, DEEPEST_VALLEY)
        points += GroundPoint(from.x + width, y)
        climbing = !climbing
    }
    points += GroundPoint(LENGTH + FLAT_START, points.last().y)
    return Course(HillyGround(points), LENGTH)
}
