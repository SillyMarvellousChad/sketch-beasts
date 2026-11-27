package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.SoftBody
import io.github.sillymarvellouschad.sketchbeasts.engine.Spring
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Particles closer than this many spacings get joined by a spring.
 *
 * Short links only join neighbours along a line, and a line of springs bends freely,
 * so legs buckled at the hip and a drawn beast kept only about 54% of its height.
 * Reaching 5 spacings joins a leg's middle to body particles beside the hip, which
 * makes triangles that brace it: the beast keeps about 90%. At 7 bodies start
 * bouncing and sliding.
 */
private const val LINK_RADIUS_IN_SPACINGS = 5.0

/**
 * Spring stiffness for creatures. Every particle is pulled by many springs at once
 * (the core by dozens of spokes), so stiff springs keep over-correcting each other:
 * dropped shapes bounce and roll away, and at 0.9 the numbers blow up. With the
 * links above, 0.15 lets every test shape settle where it lands.
 */
private const val DEFAULT_STIFFNESS = 0.15

/** Tiny allowance so rounding errors don't lose a particle. */
private const val ROUNDING_SLACK = 1e-9

/**
 * Turns the player's [strokes] into a soft-body creature.
 *
 * 1. The drawing is scaled so its bigger side is [targetSize] and moved so its bottom
 *    centre sits at ([centerX], [bottomY]). Every beast ends up a similar size,
 *    however big or small it was drawn.
 * 2. Particles are placed evenly along the ink, spaced at least [minSpacing] apart and
 *    never more than [maxParticles] in total, which keeps the physics fast.
 * 3. Springs join neighbours along each stroke, and any particles near each other, so
 *    crossing lines become joints and legs are braced against the body.
 * 4. A hidden **core** particle sits in the middle, joined to every ink particle like
 *    the spokes of a bicycle wheel. Springs along a straight line can't stop it
 *    bending, but spokes make triangles, and triangles hold their shape. The core
 *    also holds separate pieces of the drawing together.
 */
fun buildCreature(
    strokes: List<InkStroke>,
    centerX: Double,
    bottomY: Double,
    targetSize: Double = 140.0,
    maxParticles: Int = 60,
    minSpacing: Double = 8.0,
    stiffness: Double = DEFAULT_STIFFNESS,
): Creature {
    val paths = strokes
        .map { stroke -> stroke.points.map { Point(it.x.toDouble(), it.y.toDouble()) } }
        .filter { it.size >= 2 }
    require(paths.isNotEmpty()) { "A creature needs at least one stroke" }

    val placed = scaleAndPlace(paths, centerX, bottomY, targetSize)
    val totalLength = placed.sumOf { lengthOf(it) }
    val particlesForInk = (maxParticles - placed.size - 1).coerceAtLeast(1) // 1 is kept for the core
    val spacing = max(minSpacing, totalLength / particlesForInk)

    val inkChains = placed.map { path -> resample(path, spacing).map { Particle(it.x, it.y) } }
    val inkParticles = inkChains.flatten()
    val core = Particle(
        x = inkParticles.sumOf { it.x } / inkParticles.size,
        y = inkParticles.sumOf { it.y } / inkParticles.size,
    )
    val particles = inkParticles + core

    val springs = SpringSet(particles, stiffness)
    inkChains.forEach { chain -> chain.zipWithNext().forEach { (a, b) -> springs.join(a, b) } }
    springs.joinEverythingWithin(LINK_RADIUS_IN_SPACINGS * spacing)
    inkParticles.forEach { springs.join(core, it) }

    return Creature(SoftBody(particles, springs.all), inkChains, core)
}

private data class Point(val x: Double, val y: Double)

private fun distanceBetween(ax: Double, ay: Double, bx: Double, by: Double): Double {
    val dx = bx - ax
    val dy = by - ay
    return sqrt(dx * dx + dy * dy)
}

private fun distanceBetween(a: Point, b: Point) = distanceBetween(a.x, a.y, b.x, b.y)

private fun distanceBetween(a: Particle, b: Particle) = distanceBetween(a.x, a.y, b.x, b.y)

private fun lengthOf(path: List<Point>): Double = path.zipWithNext().sumOf { (a, b) -> distanceBetween(a, b) }

private fun scaleAndPlace(paths: List<List<Point>>, centerX: Double, bottomY: Double, targetSize: Double): List<List<Point>> {
    val all = paths.flatten()
    val minX = all.minOf { it.x }
    val maxX = all.maxOf { it.x }
    val minY = all.minOf { it.y }
    val maxY = all.maxOf { it.y }
    val biggestSide = max(maxX - minX, maxY - minY)
    val scale = if (biggestSide > 0.0) targetSize / biggestSide else 1.0
    val middleX = (minX + maxX) / 2
    return paths.map { path ->
        path.map { Point((it.x - middleX) * scale + centerX, (it.y - maxY) * scale + bottomY) }
    }
}

/** Points spaced evenly along [path], at least [spacing] apart, keeping both ends. */
private fun resample(path: List<Point>, spacing: Double): List<Point> {
    val length = lengthOf(path)
    val gaps = max(1, floor(length / spacing + ROUNDING_SLACK).toInt())
    val step = length / gaps
    val points = mutableListOf(path.first())
    var nextAt = step
    var travelled = 0.0
    for ((a, b) in path.zipWithNext()) {
        val segment = distanceBetween(a, b)
        if (segment == 0.0) continue
        while (points.size < gaps && travelled + segment >= nextAt - ROUNDING_SLACK) {
            val t = (nextAt - travelled) / segment
            points += Point(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
            nextAt += step
        }
        travelled += segment
    }
    points += path.last()
    return points
}

/** Collects springs between [particles], never joining the same pair twice. */
private class SpringSet(private val particles: List<Particle>, private val stiffness: Double) {
    val all = mutableListOf<Spring>()
    private val joinedPairs = mutableSetOf<Pair<Int, Int>>()
    private val indexOf = particles.withIndex().associate { (index, particle) -> particle to index }

    fun join(a: Particle, b: Particle) {
        val i = indexOf.getValue(a)
        val j = indexOf.getValue(b)
        if (i == j || !joinedPairs.add(minOf(i, j) to maxOf(i, j))) return
        all += Spring.between(a, b, stiffness)
    }

    fun joinEverythingWithin(radius: Double) {
        for (i in particles.indices) {
            for (j in i + 1 until particles.size) {
                if (distanceBetween(particles[i], particles[j]) <= radius) join(particles[i], particles[j])
            }
        }
    }
}
