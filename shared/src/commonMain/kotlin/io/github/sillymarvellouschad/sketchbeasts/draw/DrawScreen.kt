package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PAPER_COLOR = Color(0xFFFFFBF0)

/** The screen where the player draws their beast. */
@Composable
fun DrawScreen(modifier: Modifier = Modifier) {
    val strokes = remember { mutableStateListOf<InkStroke>() }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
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
        }
        DrawingPad(
            strokes = strokes,
            onStrokeFinished = { stroke -> strokes.add(stroke) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PAPER_COLOR),
        )
    }
}
