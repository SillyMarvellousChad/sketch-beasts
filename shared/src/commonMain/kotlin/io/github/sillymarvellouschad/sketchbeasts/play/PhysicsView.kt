package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.engine.FixedTimestep
import io.github.sillymarvellouschad.sketchbeasts.engine.Particle
import io.github.sillymarvellouschad.sketchbeasts.engine.World
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import kotlinx.coroutines.isActive

private const val NANOS_PER_SECOND = 1_000_000_000.0

/**
 * Runs [world] in real time and draws it: springs as ink lines, particles as dots,
 * and the ground as a line across the bottom.
 *
 * One world unit is drawn as one dp, so things look the same size on every screen.
 */
@Composable
fun PhysicsView(world: World, modifier: Modifier = Modifier) {
    // Counts frames. The Canvas reads it, so every new frame triggers a redraw.
    var frame by remember { mutableLongStateOf(0L) }

    LaunchedEffect(world) {
        val timestep = FixedTimestep(world.config.stepSeconds)
        var lastFrameNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { frameNanos ->
                timestep.advance((frameNanos - lastFrameNanos) / NANOS_PER_SECOND) { world.step() }
                lastFrameNanos = frameNanos
                frame++
            }
        }
    }

    Canvas(modifier = modifier) {
        if (frame >= 0) drawWorld(world)
    }
}

private fun DrawScope.drawWorld(world: World) {
    fun Particle.toScreen() = Offset(x.toFloat() * density, y.toFloat() * density)

    val groundY = world.groundY.toFloat() * density
    drawLine(INK_COLOR, Offset(0f, groundY), Offset(size.width, groundY), strokeWidth = 3.dp.toPx())

    for (spring in world.springs) {
        drawLine(
            color = INK_COLOR,
            start = spring.a.toScreen(),
            end = spring.b.toScreen(),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    for (particle in world.particles) {
        drawCircle(INK_COLOR, radius = 3.dp.toPx(), center = particle.toScreen())
    }
}
