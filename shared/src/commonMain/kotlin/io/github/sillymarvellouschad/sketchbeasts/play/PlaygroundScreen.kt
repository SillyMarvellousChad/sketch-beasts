package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.buildCreature
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.engine.World
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR

private const val GROUND_MARGIN = 24.0

/** The creature starts with its feet halfway down the screen, so you see it fall. */
private const val START_HEIGHT = 0.5

/** How fast a tap throws the creature, in dp per second. */
private const val FLING_SPEED = 700.0

/**
 * Brings the player's [strokes] to life: the drawing becomes a soft-body creature that
 * drops onto the ground. Tapping flings it towards your finger.
 */
@Composable
fun PlaygroundScreen(strokes: List<InkStroke>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text("Tap to fling your beast")
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PAPER_COLOR),
        ) {
            val width = maxWidth.value.toDouble()
            val groundY = maxHeight.value.toDouble() - GROUND_MARGIN
            val (world, creature) = remember(strokes, width, groundY) {
                val creature = buildCreature(strokes, centerX = width / 2, bottomY = groundY * START_HEIGHT)
                World(groundY, leftWall = 0.0, rightWall = width).apply { add(creature.body) } to creature
            }

            PhysicsView(
                world = world,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(creature) {
                        detectTapGestures { tap ->
                            creature.fling(
                                towardX = tap.x / density.toDouble(),
                                towardY = tap.y / density.toDouble(),
                                speed = FLING_SPEED,
                                stepSeconds = world.config.stepSeconds,
                            )
                        }
                    },
            ) {
                drawCreature(creature)
            }
        }
    }
}

/** Draws the creature's strokes as smooth ink lines through its particles. */
private fun DrawScope.drawCreature(creature: Creature) {
    val ink = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (chain in creature.inkChains) {
        val path = Path().apply {
            val start = toScreen(chain.first())
            moveTo(start.x, start.y)
            for (particle in chain.drop(1)) {
                val point = toScreen(particle)
                lineTo(point.x, point.y)
            }
        }
        drawPath(path, INK_COLOR, style = ink)
    }
}
