package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.ui.geometry.Offset

/**
 * One continuous line drawn by the player, from the moment their finger
 * (or mouse button) goes down until it lifts.
 */
data class InkStroke(
    val points: List<Offset>,
) {
    /** Total length of the line: the distances between neighbouring points, added up. */
    val length: Float
        get() = points.zipWithNext { a, b -> (b - a).getDistance() }.sum()
}
