package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.sillymarvellouschad.sketchbeasts.draw.DrawScreen
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.play.LearnScreen

/** The screens of the game. */
private enum class Screen { Draw, Learn }

@Composable
@Preview
fun App() {
    MaterialTheme {
        var screen by remember { mutableStateOf(Screen.Draw) }
        val strokes = remember { mutableStateListOf<InkStroke>() }
        val screenModifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .safeContentPadding()

        when (screen) {
            Screen.Draw -> DrawScreen(
                strokes = strokes,
                onGo = { screen = Screen.Learn },
                modifier = screenModifier,
            )
            Screen.Learn -> LearnScreen(
                strokes = strokes,
                onBack = { screen = Screen.Draw },
                modifier = screenModifier,
            )
        }
    }
}
