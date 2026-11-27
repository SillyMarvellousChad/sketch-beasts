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
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.engine.FixedTimestep
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.World
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import kotlinx.coroutines.isActive

private const val NANOS_PER_SECOND = 1_000_000_000.0

/**
 * Runs [world] in real time. Each fixed step calls [stepWorld] (normally just
 * `world.step()`, but a walker also flexes muscles first). Each frame it draws the
 * ground, then calls [drawBodies] to draw whatever lives in the world.
 *
 * One world unit is drawn as one dp, so things look the same size on every screen.
 */
@Composable
fun PhysicsView(
    world: World,
    modifier: Modifier = Modifier,
    stepWorld: () -> Unit = { world.step() },
    drawBodies: DrawScope.() -> Unit,
) {
    // Counts frames. The Canvas reads it, so every new frame triggers a redraw.
    var frame by remember { mutableLongStateOf(0L) }
    // The frame loop below starts once, so it always calls the newest stepWorld.
    val latestStepWorld by rememberUpdatedState(stepWorld)

    LaunchedEffect(world) {
        val timestep = FixedTimestep(world.config.stepSeconds)
        var lastFrameNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { frameNanos ->
                timestep.advance((frameNanos - lastFrameNanos) / NANOS_PER_SECOND) { latestStepWorld() }
                lastFrameNanos = frameNanos
                frame++
            }
        }
    }

    Canvas(modifier = modifier.clipToBounds()) {
        if (frame >= 0) {
            val groundY = world.groundY.toFloat() * density
            drawLine(INK_COLOR, Offset(0f, groundY), Offset(size.width, groundY), strokeWidth = 3.dp.toPx())
            drawBodies()
        }
    }
}

/** Where [particle] appears on screen, in pixels. */
internal fun DrawScope.toScreen(particle: Particle): Offset =
    Offset(particle.x.toFloat() * density, particle.y.toFloat() * density)
