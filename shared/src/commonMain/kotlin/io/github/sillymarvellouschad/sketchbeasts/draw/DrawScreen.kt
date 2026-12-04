package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR

/**
 * The screen where the player draws their beast.
 *
 * @param strokes the drawing so far. The caller owns it, so it survives switching
 *   to another screen and back.
 * @param onGo called when the player presses Go.
 * @param onBeasts called when the player wants to see the beasts they've kept.
 */
@Composable
fun DrawScreen(
    strokes: SnapshotStateList<InkStroke>,
    onGo: () -> Unit,
    onBeasts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // A single tap makes a dot, and dots can't become a creature.
    val canGo = strokes.any { it.points.size >= 2 }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { strokes.removeLastOrNull() },
                enabled = strokes.isNotEmpty(),
            ) {
                Text("Undo")
            }
            OutlinedButton(
                onClick = { strokes.clear() },
                enabled = strokes.isNotEmpty(),
            ) {
                Text("Clear")
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = onBeasts) {
                Text("Beasts")
            }
            Button(onClick = onGo, enabled = canGo) {
                Text("Go")
            }
        }
        DrawingPad(
            strokes = strokes,
            onStrokeFinish = { stroke -> strokes.add(stroke) },
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(PAPER_COLOR),
        )
    }
}
