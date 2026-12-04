package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.Spring

/**
 * A spring that can squeeze and stretch on its own, like a muscle.
 *
 * @property spring the spring whose length the muscle changes.
 * @property group which of the [Gait.MUSCLE_GROUPS] groups it belongs to, so it follows
 *   that group's [Rhythm].
 */
class Muscle(
    val spring: Spring,
    val group: Int,
) {
    /** The spring's length when the muscle is relaxed. */
    internal val relaxedLength: Double = spring.restLength
}

/**
 * Which eighth of the circle the offset ([dx], [dy]) points into, numbered 0–7
 * clockwise on screen starting from the right: 0 is right-and-slightly-down,
 * 2 is down-and-slightly-left, 4 is left-and-slightly-up, 6 is up-and-slightly-right.
 *
 * It only compares numbers (no angles or `atan2`), so every platform puts every
 * muscle in exactly the same group.
 */
@Suppress("MagicNumber") // 0 to 7 are the group numbers described above.
internal fun directionGroup(
    dx: Double,
    dy: Double,
): Int =
    when {
        dx >= 0 && dy >= 0 -> if (dx >= dy) 0 else 1
        dx < 0 && dy >= 0 -> if (dy >= -dx) 2 else 3
        dx < 0 -> if (-dx >= -dy) 4 else 5
        else -> if (-dy >= dx) 6 else 7
    }
