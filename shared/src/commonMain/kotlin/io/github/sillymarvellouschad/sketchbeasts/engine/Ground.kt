package io.github.sillymarvellouschad.sketchbeasts.engine

/**
 * The shape of the ground: one height for every x, so it can have hills and valleys but
 * no caves or overhangs. Remember that y grows downwards, so a *smaller* y is *higher*.
 */
interface Ground {
    /** The y of the ground's surface at [x]. */
    fun heightAt(x: Double): Double

    /** How much the surface's y changes per unit of x at [x]: negative climbs to the right, positive drops. */
    fun slopeAt(x: Double): Double
}

/** Flat ground at [y] that goes on forever. */
class FlatGround(
    private val y: Double,
) : Ground {
    override fun heightAt(x: Double): Double = y

    override fun slopeAt(x: Double): Double = 0.0
}

/** One corner of a [HillyGround]. */
data class GroundPoint(
    val x: Double,
    val y: Double,
)

/**
 * Ground made of straight slopes joining [points], which go from left to right. Beyond
 * the first and last points it carries on flat.
 */
class HillyGround(
    val points: List<GroundPoint>,
) : Ground {
    init {
        require(points.size >= 2) { "Hilly ground needs at least 2 points" }
        require(points.zipWithNext().all { (a, b) -> a.x < b.x }) { "Ground points must go from left to right" }
    }

    override fun heightAt(x: Double): Double =
        when {
            x <= points.first().x -> {
                points.first().y
            }

            x >= points.last().x -> {
                points.last().y
            }

            else -> {
                val from = points[slopeStartingBefore(x)]
                from.y + slopeAt(x) * (x - from.x)
            }
        }

    override fun slopeAt(x: Double): Double {
        if (x <= points.first().x || x >= points.last().x) return 0.0
        val index = slopeStartingBefore(x)
        val from = points[index]
        val to = points[index + 1]
        return (to.y - from.y) / (to.x - from.x)
    }

    /** The index of the last point at or before [x], found by halving the search each time. */
    private fun slopeStartingBefore(x: Double): Int {
        var low = 0
        var high = points.size - 2
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (points[middle].x <= x) low = middle else high = middle - 1
        }
        return low
    }
}
