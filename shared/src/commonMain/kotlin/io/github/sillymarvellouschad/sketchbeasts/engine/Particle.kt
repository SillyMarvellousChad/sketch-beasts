package io.github.sillymarvellouschad.sketchbeasts.engine

/**
 * A point that moves under physics.
 *
 * It doesn't store a speed. Instead it remembers where it was one step ago
 * ([previousX], [previousY]); the difference between "now" and "before" *is* its
 * velocity. This trick is called **Verlet integration**, and it makes springs and
 * collisions simple and stable: to stop a particle, just make "before" equal "now".
 */
class Particle(
    x: Double,
    y: Double,
) {
    var x: Double = x
    var y: Double = y

    internal var previousX: Double = x
    internal var previousY: Double = y

    /** Sideways speed in units per second, for steps of [stepSeconds]. */
    fun velocityX(stepSeconds: Double): Double = (x - previousX) / stepSeconds

    /** Downward speed in units per second, for steps of [stepSeconds]. */
    fun velocityY(stepSeconds: Double): Double = (y - previousY) / stepSeconds

    /** Sets the particle moving at the given speed (units per second). */
    fun setVelocity(
        velocityX: Double,
        velocityY: Double,
        stepSeconds: Double,
    ) {
        previousX = x - velocityX * stepSeconds
        previousY = y - velocityY * stepSeconds
    }
}
