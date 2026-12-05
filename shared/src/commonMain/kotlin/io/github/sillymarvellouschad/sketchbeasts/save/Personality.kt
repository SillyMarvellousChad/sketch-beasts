package io.github.sillymarvellouschad.sketchbeasts.save

import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke

/** A beast that has won this many races is a champion. */
private const val CHAMPION_WINS = 3

/** A beast that has finished this many different courses is an explorer. */
private const val EXPLORER_COURSES = 5

/** A drawing this much taller than it is wide is tall. */
private const val TALL = 1.2f

/** A drawing this much wider than it is tall is long. */
private const val LONG = 2.5f

/** A drawing with this many lines or more is leggy. */
private const val LEGGY_LINES = 6

/** Walking less than this far while learning (in world units, 8 m) is wobbly. */
private const val WOBBLY_BELOW = 800.0

/** Walking at least this far while learning (25 m) is speedy. */
private const val SPEEDY_FROM = 2500.0

/** A little character for each beast, worked out from its drawing and its records. */
object Personality {
    /**
     * A short title that sums the beast up, for its card: "Race champion" or "Course explorer"
     * if it has earned it, or else what it looks like and how it walks, like "Tall & wobbly".
     *
     * @param shape the beast's drawing, or null if its code couldn't be read.
     */
    fun titleFor(
        beast: SavedBeast,
        shape: List<InkStroke>?,
    ): String =
        when {
            beast.wins >= CHAMPION_WINS -> "Race champion"
            beast.bestTimes.size >= EXPLORER_COURSES -> "Course explorer"
            else -> "${shapeWord(shape)} & ${walkWord(beast.bestDistance)}"
        }

    /** The course the beast finished fastest, and its time there, or null if it hasn't finished one. */
    fun fastestCourse(beast: SavedBeast): Pair<Int, Double>? = beast.bestTimes.minByOrNull { it.value }?.toPair()

    private fun shapeWord(shape: List<InkStroke>?): String {
        val points = shape?.flatMap { it.points }.orEmpty()
        if (points.isEmpty()) return "Chunky"
        val width = points.maxOf { it.x } - points.minOf { it.x }
        val height = points.maxOf { it.y } - points.minOf { it.y }
        return when {
            shape.orEmpty().size >= LEGGY_LINES -> "Leggy"
            height > width * TALL -> "Tall"
            width > height * LONG -> "Long"
            else -> "Chunky"
        }
    }

    private fun walkWord(distance: Double?): String =
        when {
            distance == null -> "new"
            distance < WOBBLY_BELOW -> "wobbly"
            distance < SPEEDY_FROM -> "steady"
            else -> "speedy"
        }
}
