package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.draw.DrawScreen
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.play.LearnScreen
import io.github.sillymarvellouschad.sketchbeasts.play.RaceScreen
import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode

/** The screens of the game. */
private enum class Screen { Draw, Learn, Race }

/** Every drawing learns from the same seed, so the same drawing learns the same way anywhere. */
private const val LEARNING_SEED = 2026L

/** How far from the top-left corner of the paper a loaded drawing is shown, in dp. */
private const val LOADED_DRAWING_MARGIN = 32f

/**
 * The whole game. Each platform's launcher shows this.
 *
 * @param startCode a creature code (or text with one in it) to load straight away, such
 *   as the `?beast=` part of a web demo link.
 */
@Composable
fun App(
    modifier: Modifier = Modifier,
    startCode: String? = null,
) {
    MaterialTheme {
        val game = remember { Game() }
        val density = LocalDensity.current.density
        val screenModifier =
            modifier
                .background(MaterialTheme.colorScheme.surface)
                .safeContentPadding()

        LaunchedEffect(startCode) {
            startCode?.let { CreatureCode.findIn(it) }?.let { game.load(it, density) }
        }

        val trainer = game.trainer
        val raceGait = game.raceGait
        when {
            game.screen == Screen.Learn && trainer != null -> {
                LearnScreen(
                    trainer = trainer,
                    creatureCode = game.creatureCode,
                    onRace = game::race,
                    onBack = { game.screen = Screen.Draw },
                    modifier = screenModifier,
                )
            }

            game.screen == Screen.Race && raceGait != null -> {
                RaceScreen(
                    strokes = game.creatureShape,
                    gait = raceGait,
                    creatureCode = game.creatureCode,
                    courseNumber = game.courseNumber,
                    bestSeconds = game.bestTimes[game.courseNumber],
                    onFinish = game::recordTime,
                    onNextCourse = { game.courseNumber++ },
                    onBack = { game.screen = Screen.Learn },
                    modifier = screenModifier,
                )
            }

            else -> {
                DrawScreen(
                    strokes = game.strokes,
                    onGo = game::go,
                    onLoad = { code -> game.load(code, density) },
                    modifier = screenModifier,
                )
            }
        }
    }
}

/** Everything the game remembers while it runs, and the moves between screens. */
private class Game {
    var screen by mutableStateOf(Screen.Draw)

    /** The drawing on the paper. */
    val strokes = mutableStateListOf<InkStroke>()

    /** The beast's code. The beast is always built from it, so a friend's copy is exactly the same. */
    var creatureCode by mutableStateOf("")
        private set

    /** The beast's drawing, unpacked from [creatureCode]. */
    var creatureShape by mutableStateOf(emptyList<InkStroke>())
        private set

    /** What the beast has learned so far. It lives here so it survives a race. */
    var trainer by mutableStateOf<GaitTrainer?>(null)
        private set

    var raceGait by mutableStateOf<Gait?>(null)
        private set
    var courseNumber by mutableIntStateOf(1)
    val bestTimes = mutableStateMapOf<Int, Double>()

    /** A drawing loaded from a friend's code, and that code. */
    private var loaded: Pair<List<InkStroke>, String>? = null

    /** Starts learning with the drawing on the paper. A loaded drawing that wasn't changed keeps its code. */
    fun go() {
        val unchanged = loaded?.takeIf { (drawing, _) -> drawing == strokes.toList() }
        startLearning(unchanged?.second ?: CreatureCode.encode(strokes))
    }

    /** Puts a friend's beast on the paper and starts it learning. */
    fun load(
        code: String,
        density: Float,
    ) {
        val shape = CreatureCode.decode(code) ?: return
        strokes.clear()
        strokes.addAll(shape.onPaper(density))
        loaded = strokes.toList() to code
        startLearning(code)
    }

    fun race(gait: Gait) {
        raceGait = gait
        screen = Screen.Race
    }

    fun recordTime(seconds: Double) {
        bestTimes[courseNumber] = minOf(seconds, bestTimes[courseNumber] ?: seconds)
    }

    private fun startLearning(code: String) {
        val shape = CreatureCode.decode(code) ?: return
        creatureCode = code
        creatureShape = shape
        trainer = GaitTrainer(shape, LEARNING_SEED)
        screen = Screen.Learn
    }
}

/** Places strokes from a code (0 to 255 grid units) on the paper, one grid unit to one dp. */
private fun List<InkStroke>.onPaper(density: Float): List<InkStroke> =
    map { stroke ->
        InkStroke(stroke.points.map { (Offset(LOADED_DRAWING_MARGIN, LOADED_DRAWING_MARGIN) + it) * density })
    }
