package io.github.sillymarvellouschad.sketchbeasts.creature

/**
 * One muscle group's rhythm.
 *
 * @property phase when in each cycle the group stretches the most, as a fraction of a
 *   cycle (0.25 = a quarter of the way through). Groups with different phases take
 *   turns, which is what makes a body move along instead of just pulsing.
 * @property strength how far the muscles stretch and squeeze, as a fraction of their
 *   relaxed length: 0.2 means from 20% shorter to 20% longer.
 */
data class Rhythm(
    val phase: Double,
    val strength: Double,
)

/**
 * How a creature moves: a rhythm for each of the [MUSCLE_GROUPS] muscle groups, all
 * beating [cyclesPerSecond] times a second. This is what the learning feature tunes.
 */
data class Gait(
    val cyclesPerSecond: Double,
    val rhythms: List<Rhythm>,
) {
    init {
        require(rhythms.size == MUSCLE_GROUPS) { "A gait needs one rhythm per muscle group ($MUSCLE_GROUPS)" }
    }

    companion object {
        /** Muscles are grouped by which eighth of the circle around the core they point into. */
        const val MUSCLE_GROUPS = 8
    }
}
