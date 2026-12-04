package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.draw.DrawScreen
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.play.LearnScreen
import io.github.sillymarvellouschad.sketchbeasts.play.RaceScreen

/** The screens of the game. */
private enum class Screen { Draw, Learn, Race }

/** Every drawing learns from the same seed, so the same drawing learns the same way anywhere. */
private const val LEARNING_SEED = 2026L

/** The whole game. Each platform's launcher shows this. */
@Composable
fun App(modifier: Modifier = Modifier) {
    MaterialTheme {
        var screen by remember { mutableStateOf(Screen.Draw) }
        val strokes = remember { mutableStateListOf<InkStroke>() }
        // What the creature has learned so far. It lives here so it survives a race.
        var trainer by remember { mutableStateOf<GaitTrainer?>(null) }
        var raceGait by remember { mutableStateOf<Gait?>(null) }
        var courseNumber by remember { mutableIntStateOf(1) }
        val bestTimes = remember { mutableStateMapOf<Int, Double>() }
        val screenModifier =
            modifier
                .background(MaterialTheme.colorScheme.surface)
                .safeContentPadding()

        val currentTrainer = trainer
        val currentGait = raceGait
        when {
            screen == Screen.Learn && currentTrainer != null -> {
                LearnScreen(
                    trainer = currentTrainer,
                    onRace = { gait ->
                        raceGait = gait
                        screen = Screen.Race
                    },
                    onBack = { screen = Screen.Draw },
                    modifier = screenModifier,
                )
            }

            screen == Screen.Race && currentGait != null -> {
                RaceScreen(
                    strokes = strokes,
                    gait = currentGait,
                    courseNumber = courseNumber,
                    bestSeconds = bestTimes[courseNumber],
                    onFinish = { seconds -> bestTimes[courseNumber] = minOf(seconds, bestTimes[courseNumber] ?: seconds) },
                    onNextCourse = { courseNumber++ },
                    onBack = { screen = Screen.Learn },
                    modifier = screenModifier,
                )
            }

            else -> {
                DrawScreen(
                    strokes = strokes,
                    onGo = {
                        trainer = GaitTrainer(strokes.toList(), LEARNING_SEED)
                        screen = Screen.Learn
                    },
                    modifier = screenModifier,
                )
            }
        }
    }
}
