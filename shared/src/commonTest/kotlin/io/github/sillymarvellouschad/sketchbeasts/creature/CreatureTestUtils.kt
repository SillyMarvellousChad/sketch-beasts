package io.github.sillymarvellouschad.sketchbeasts.creature

import androidx.compose.ui.geometry.Offset
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.SoftBody

/** A stroke through the given (x, y) points, as if drawn on the pad. */
internal fun stroke(vararg points: Pair<Float, Float>): InkStroke =
    InkStroke(points.map { (x, y) -> Offset(x, y) })

/** True if every particle can reach every other particle by following springs. */
internal fun isConnected(body: SoftBody): Boolean {
    if (body.particles.isEmpty()) return false
    val neighbours = body.particles.associateWith { mutableListOf<Particle>() }
    for (spring in body.springs) {
        neighbours.getValue(spring.a) += spring.b
        neighbours.getValue(spring.b) += spring.a
    }
    val reached = mutableSetOf(body.particles.first())
    val toVisit = ArrayDeque(reached)
    while (toVisit.isNotEmpty()) {
        for (next in neighbours.getValue(toVisit.removeFirst())) {
            if (reached.add(next)) toVisit += next
        }
    }
    return reached.size == body.particles.size
}
