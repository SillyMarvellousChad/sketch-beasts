package io.github.sillymarvellouschad.sketchbeasts.engine

/**
 * Turns uneven frame times into a steady number of equal physics steps.
 *
 * Screens redraw at slightly different speeds on every device, but physics is only
 * stable and repeatable when every step is the same length. This class collects real
 * time and hands it out in fixed [stepSeconds] chunks.
 */
class FixedTimestep(
    val stepSeconds: Double,
    val maxStepsPerFrame: Int = 8,
) {
    private var leftoverSeconds = 0.0

    /**
     * Adds [frameSeconds] of real time and calls [step] once for every whole step that
     * now fits. Time that doesn't fill a whole step is kept for the next frame.
     *
     * If the app stalled (say the window was hidden), steps beyond [maxStepsPerFrame]
     * are thrown away so the game doesn't freeze trying to catch up.
     */
    fun advance(
        frameSeconds: Double,
        step: () -> Unit,
    ) {
        leftoverSeconds += frameSeconds
        var steps = 0
        while (leftoverSeconds >= stepSeconds && steps < maxStepsPerFrame) {
            step()
            leftoverSeconds -= stepSeconds
            steps++
        }
        if (leftoverSeconds >= stepSeconds) {
            leftoverSeconds = 0.0
        }
    }
}
