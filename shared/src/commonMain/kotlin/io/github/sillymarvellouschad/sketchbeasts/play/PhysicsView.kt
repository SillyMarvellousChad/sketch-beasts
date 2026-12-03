package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.sillymarvellouschad.sketchbeasts.engine.FixedTimestep
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import kotlinx.coroutines.isActive

private const val NANOS_PER_SECOND = 1_000_000_000.0

/**
 * Runs a simulation in real time: [onStep] is called once per fixed step of
 * [stepSeconds], however fast the screen redraws, and [draw] is called every frame.
 */
@Composable
fun PhysicsView(
    stepSeconds: Double,
    onStep: () -> Unit,
    modifier: Modifier = Modifier,
    draw: DrawScope.() -> Unit,
) {
    // Counts frames. The Canvas reads it, so every new frame triggers a redraw.
    var frame by remember { mutableLongStateOf(0L) }
    // The frame loop below starts once, so it always calls the newest onStep.
    val latestOnStep by rememberUpdatedState(onStep)

    LaunchedEffect(stepSeconds) {
        val timestep = FixedTimestep(stepSeconds)
        var lastFrameNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { frameNanos ->
                timestep.advance((frameNanos - lastFrameNanos) / NANOS_PER_SECOND) { latestOnStep() }
                lastFrameNanos = frameNanos
                frame++
            }
        }
    }

    Canvas(modifier = modifier.clipToBounds()) {
        if (frame >= 0) draw()
    }
}

/** Where [particle] appears on screen, in pixels, before any camera move. One world unit is one dp. */
internal fun DrawScope.toScreen(particle: Particle): Offset =
    Offset(particle.x.toFloat() * density, particle.y.toFloat() * density)
