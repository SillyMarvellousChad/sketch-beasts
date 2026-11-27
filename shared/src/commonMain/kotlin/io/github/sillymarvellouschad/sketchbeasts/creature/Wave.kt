package io.github.sillymarvellouschad.sketchbeasts.creature

import kotlin.math.floor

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
    return if (position < 0.5) {
        16.0 * position * (0.5 - position) // the hump above zero
    } else {
        -16.0 * (position - 0.5) * (1.0 - position) // the dip below zero
    }
}
