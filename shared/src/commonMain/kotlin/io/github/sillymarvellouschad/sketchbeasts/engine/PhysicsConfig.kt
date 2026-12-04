package io.github.sillymarvellouschad.sketchbeasts.engine

/** How many physics steps make one second. */
private const val STEPS_PER_SECOND = 120.0

/**
 * Settings shared by everything in a [World].
 *
 * @property stepSeconds length of one physics step. Every step is the same length,
 *   which keeps the simulation stable and repeatable.
 * @property gravity downward acceleration in units per second². With 1 unit ≈ 1 cm,
 *   980 is Earth's gravity.
 * @property iterations how many times per step the springs and ground are corrected.
 *   More passes make bodies stiffer and more accurate, but cost more time.
 * @property groundFriction how much sideways speed a particle touching the ground
 *   loses each step: 0 is ice, 1 is glue. High grip is what lets creatures crawl.
 */
data class PhysicsConfig(
    val stepSeconds: Double = 1.0 / STEPS_PER_SECOND,
    val gravity: Double = 980.0,
    val iterations: Int = 8,
    val groundFriction: Double = 0.8,
)
