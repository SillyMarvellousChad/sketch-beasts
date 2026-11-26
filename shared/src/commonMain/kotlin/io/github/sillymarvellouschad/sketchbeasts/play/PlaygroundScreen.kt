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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.engine.SoftBody
import io.github.sillymarvellouschad.sketchbeasts.engine.World
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR

private const val BOX_SIZE = 60.0
private const val GROUND_MARGIN = 24.0

/**
 * A sandbox for trying out the physics engine: squishy boxes fall onto the ground,
 * and tapping drops another one where you tapped.
 */
@Composable
fun PlaygroundScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text("Physics test: tap to drop a box")
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PAPER_COLOR),
        ) {
            val width = maxWidth.value.toDouble()
            val groundY = maxHeight.value.toDouble() - GROUND_MARGIN
            val world = remember(width, groundY) { startingWorld(width, groundY) }

            PhysicsView(
                world = world,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(world) {
                        detectTapGestures { tap ->
                            val x = tap.x / density.toDouble()
                            val y = tap.y / density.toDouble()
                            world.add(box(centerX = x, centerY = y, stiffness = 0.3))
                        }
                    },
            )
        }
    }
}

/** Three boxes, from stiff to wobbly, dropped from different heights. */
private fun startingWorld(width: Double, groundY: Double): World = World(groundY).apply {
    add(box(centerX = width * 0.25, centerY = 60.0, stiffness = 0.9))
    add(box(centerX = width * 0.50, centerY = 140.0, stiffness = 0.3))
    add(box(centerX = width * 0.75, centerY = 220.0, stiffness = 0.08))
}

private fun box(centerX: Double, centerY: Double, stiffness: Double): SoftBody = SoftBody.grid(
    left = centerX - BOX_SIZE / 2,
    top = centerY - BOX_SIZE / 2,
    width = BOX_SIZE,
    height = BOX_SIZE,
    columns = 4,
    rows = 4,
    stiffness = stiffness,
)
