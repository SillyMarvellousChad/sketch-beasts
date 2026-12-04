package io.github.sillymarvellouschad.sketchbeasts.creature

import kotlin.math.floor

/** Half of one cycle: the wave is above zero before this point and below zero after it. */
private const val HALF_CYCLE = 0.5

/** Makes each parabola peak at exactly 1, because 16 × ¼ × ¼ = 1. */
private const val PEAK_SCALE = 16.0

/**
 * A smooth up-and-down wave that repeats once per cycle, a lot like `sin`:
 * 0 at the start, 1 a quarter of the way through, 0 halfway, −1 at three quarters.
 *
 * It's built from two upside-down parabolas instead of `sin`, because `sin` can give
 * very slightly different answers on different platforms, and the learning feature
 * needs every platform to move a creature in exactly the same way. This version uses
 * only `floor`, +, − and ×, which every platform computes identically.
 */
internal fun smoothWave(cycles: Double): Double {
    val position = cycles - floor(cycles) // how far through the current cycle, 0 up to 1
    return if (position < HALF_CYCLE) {
        PEAK_SCALE * position * (HALF_CYCLE - position) // the hump above zero
    } else {
        -PEAK_SCALE * (position - HALF_CYCLE) * (1.0 - position) // the dip below zero
    }
}
