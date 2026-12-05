package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton

/** How see-through the hint on empty paper is, so it looks like a pencil note rather than ink. */
private const val HINT_ALPHA = 0.45f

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
    var tool by remember { mutableStateOf(Tool.Pen) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoleButton(
                onClick = { strokes.removeLastOrNull() },
                role = ButtonRole.Quiet,
                enabled = strokes.isNotEmpty(),
            ) {
                Text("Undo")
            }
            RoleButton(
                onClick = { strokes.clear() },
                role = ButtonRole.Danger,
                enabled = strokes.isNotEmpty(),
            ) {
                Text("Clear")
            }
            Spacer(Modifier.weight(1f))
            RoleButton(onClick = onBeasts, role = ButtonRole.Quiet) {
                Text("Beasts")
            }
            RoleButton(onClick = onGo, role = ButtonRole.Forward, enabled = canGo) {
                Text("Go")
            }
        }
        ToolBar(tool = tool, onTool = { tool = it })
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR),
            contentAlignment = Alignment.Center,
        ) {
            DrawingPad(
                strokes = strokes,
                onStrokeFinish = { stroke -> strokes.add(stroke) },
                modifier = Modifier.fillMaxSize().semantics { contentDescription = "Drawing paper. Draw your beast here." },
                tool = tool,
            )
            // Blank paper can puzzle a new player, so say what to do until the first line is drawn.
            // The hint takes no touches, so drawing over it works.
            if (strokes.isEmpty()) {
                Text(
                    "Draw a body, legs and a tail,\nor use the shape tools above.\nThen press Go.",
                    color = INK_COLOR.copy(alpha = HINT_ALPHA),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(32.dp),
                )
            }
        }
    }
}
