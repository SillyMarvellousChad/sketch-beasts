package io.github.sillymarvellouschad.sketchbeasts.creature

import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import kotlin.math.sqrt

/** How far in from the edge of the drawing the eyes sit: far enough that both clear the ink in a square corner. */
private const val FACE_INSET = 3 * GooglyEyes.EYE_RADIUS

/** Half the distance between the two eyes' middles, so they nearly touch. */
private const val HALF_GAP = GooglyEyes.EYE_RADIUS + 1.0

/** How much of its speed a pupil keeps each step. Real googly eyes slosh, then settle. */
private const val PUPIL_DAMPING = 0.98

/** Pull of gravity on a pupil, in units per second², the same as the world's. */
private const val PUPIL_GRAVITY = 980.0

/**
 * Two googly eyes that ride on a creature's head. They're added to every beast
 * automatically, and their loose pupils roll around as it moves, like real googly eyes.
 *
 * The head is the bit of ink furthest up and forward (beasts walk to the right). The
 * eyes sit just inside it, side by side across the line from the core to the head, so
 * they turn as the body tumbles. The eyes are only for show: they never push the
 * creature, so they can't change how it walks or learns.
 */
class GooglyEyes(
    creature: Creature,
) {
    private val head: Particle =
        creature.inkChains.flatten().maxBy { (it.x - creature.core.x) + (creature.core.y - it.y) }

    val eyes: List<Eye> = listOf(Eye(head, creature.core, side = 1.0), Eye(head, creature.core, side = -1.0))

    /** Moves the pupils on by one step of [stepSeconds]: they keep rolling, fall, and stay inside their eyes. */
    fun step(stepSeconds: Double) {
        eyes.forEach { it.step(stepSeconds) }
    }

    /** One eye. Its middle is worked out from the body each time, so it always moves with it. */
    class Eye internal constructor(
        private val head: Particle,
        private val core: Particle,
        private val side: Double,
    ) {
        val centerX: Double get() = faceX() - towardsCoreY() * side * HALF_GAP
        val centerY: Double get() = faceY() + towardsCoreX() * side * HALF_GAP

        /** Where the pupil is. Like the creature's particles, it remembers where it was a step ago. */
        var pupilX: Double = centerX
            private set
        var pupilY: Double = centerY
            private set
        private var previousX = pupilX
        private var previousY = pupilY

        internal fun step(stepSeconds: Double) {
            val moveX = (pupilX - previousX) * PUPIL_DAMPING
            val moveY = (pupilY - previousY) * PUPIL_DAMPING
            previousX = pupilX
            previousY = pupilY
            pupilX += moveX
            pupilY += moveY + PUPIL_GRAVITY * stepSeconds * stepSeconds
            keepInside()
        }

        /** Pushes the pupil back to the rim if it rolled past it. */
        private fun keepInside() {
            val offX = pupilX - centerX
            val offY = pupilY - centerY
            val off = sqrt(offX * offX + offY * offY)
            val furthest = EYE_RADIUS - PUPIL_RADIUS
            if (off > furthest) {
                pupilX = centerX + offX * furthest / off
                pupilY = centerY + offY * furthest / off
            }
        }

        private fun faceX() = head.x + towardsCoreX() * FACE_INSET

        private fun faceY() = head.y + towardsCoreY() * FACE_INSET

        private fun towardsCoreX() = (core.x - head.x) / headToCore()

        private fun towardsCoreY() = (core.y - head.y) / headToCore()

        private fun headToCore(): Double {
            val dx = core.x - head.x
            val dy = core.y - head.y
            return sqrt(dx * dx + dy * dy)
        }
    }

    companion object {
        /** How big each eye is, in world units. */
        const val EYE_RADIUS = 9.0

        /** How big each pupil is. Half the eye leaves room to roll around. */
        const val PUPIL_RADIUS = 4.5
    }
}
