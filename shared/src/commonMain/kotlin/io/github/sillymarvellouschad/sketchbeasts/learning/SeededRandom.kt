package io.github.sillymarvellouschad.sketchbeasts.learning

/**
 * Random numbers that come out exactly the same for the same [seed], on every platform.
 *
 * Learning picks random tweaks to try, and the same doodle must learn the same way on a
 * phone, a desktop and in a browser. So this uses a small, well-known method called
 * **SplitMix64**: it only adds, multiplies, XORs and shifts whole 64-bit numbers, which
 * every platform does identically. (Floating-point maths or a platform's own random
 * generator might not.)
 */
class SeededRandom(seed: Long) {

    private var state = seed

    /** The next random 64-bit whole number. */
    fun nextLong(): Long {
        state += GOLDEN_GAMMA
        var mixed = state
        mixed = (mixed xor (mixed ushr 30)) * MIX_1
        mixed = (mixed xor (mixed ushr 27)) * MIX_2
        return mixed xor (mixed ushr 31)
    }

    /** A random number from 0 up to, but not including, 1. */
    fun nextDouble(): Double = (nextLong() ushr 11).toDouble() * DOUBLE_UNIT

    /** A random number from [from] up to, but not including, [until]. */
    fun nextDouble(from: Double, until: Double): Double = from + (until - from) * nextDouble()

    private companion object {
        // The standard SplitMix64 constants.
        val GOLDEN_GAMMA = 0x9E3779B97F4A7C15UL.toLong()
        val MIX_1 = 0xBF58476D1CE4E5B9UL.toLong()
        val MIX_2 = 0x94D049BB133111EBUL.toLong()

        /** 1 / 2⁵³: turns the top 53 bits of a Long into a Double from 0 up to 1. */
        const val DOUBLE_UNIT = 1.0 / (1L shl 53)
    }
}
