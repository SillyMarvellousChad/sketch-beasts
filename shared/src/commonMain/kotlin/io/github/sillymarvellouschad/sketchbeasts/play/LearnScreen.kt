package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.learning.Attempt
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/** Every drawing learns from the same seed, so the same drawing learns the same way anywhere. */
private const val LEARNING_SEED = 2026L

/** How many attempts learning makes before it stops. */
private const val MAX_ATTEMPTS = 60

/** Learning gets at most this much time per frame, so the screen stays smooth. */
private val LEARNING_TIME_PER_FRAME = 6.milliseconds

/** Physics steps learning runs between checks of the clock. */
private const val STEPS_PER_SLICE = 40

/** A short pause after each attempt, so you can watch learning happen. */
private val PAUSE_AFTER_ATTEMPT = 250.milliseconds

/** After a replay finishes, it holds still this many steps (1 second) before starting again. */
private const val HOLD_STEPS = 120

/** World units per metre (with 980 units/s² gravity, a unit is about a centimetre). */
private const val UNITS_PER_METRE = 100.0

/** Space below the ground for the distance labels. */
private val GROUND_MARGIN = 40.dp

/** Before the first attempt finishes, the creature just rests. */
private val RESTING = Gait(cyclesPerSecond = 1.0, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = 0.0, strength = 0.0) })

/**
 * Teaches the player's [strokes] to walk, and shows it happening.
 *
 * Learning runs a little each frame. Meanwhile the creature on screen replays the best
 * attempt so far, from a standing start, again and again, so you can watch it get
 * better. A flag marks the best distance and the camera follows the creature.
 */
@Composable
fun LearnScreen(strokes: List<InkStroke>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val trainer = remember(strokes) { GaitTrainer(strokes.toList(), LEARNING_SEED) }
    var attemptCount by remember { mutableIntStateOf(0) }
    var best by remember { mutableStateOf<Attempt?>(null) }
    val replay = remember(trainer) { Replay(trainer) }
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(trainer) {
        while (trainer.attemptCount < MAX_ATTEMPTS) {
            withFrameNanos { } // wait for the next frame
            val started = TimeSource.Monotonic.markNow()
            var finished = emptyList<Attempt>()
            while (finished.isEmpty() && started.elapsedNow() < LEARNING_TIME_PER_FRAME) {
                finished = trainer.work(maxSteps = STEPS_PER_SLICE)
            }
            if (finished.isNotEmpty()) {
                attemptCount = trainer.attemptCount
                best = trainer.best
                replay.bestGait = trainer.best?.gait
                delay(PAUSE_AFTER_ATTEMPT)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text(statusText(attemptCount, best))
        }
        PhysicsView(
            stepSeconds = replay.walker.world.config.stepSeconds,
            onStep = { replay.step() },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PAPER_COLOR),
        ) {
            drawReplay(replay, best, textMeasurer)
        }
    }
}

private fun statusText(attemptCount: Int, best: Attempt?): String = when {
    best == null -> "Learning to walk…"
    attemptCount >= MAX_ATTEMPTS -> "Learned! Best ${metres(best.distance)}"
    else -> "Attempt $attemptCount · best ${metres(best.distance)}"
}

/** A distance in world units as metres with one decimal place, like "3.1 m". */
private fun metres(units: Double): String {
    val tenths = (units / UNITS_PER_METRE * 10).roundToInt()
    val sign = if (tenths < 0) "-" else ""
    return "$sign${abs(tenths) / 10}.${abs(tenths) % 10} m"
}

/**
 * Plays the best attempt so far on a loop: a fresh creature walks for one attempt's
 * length, holds still for a moment, then starts again with the newest best gait.
 */
private class Replay(private val trainer: GaitTrainer) {
    var bestGait: Gait? = null
    var walker: Walker = trainer.newWalker(RESTING)
        private set
    var startX: Double = walker.creature.core.x
        private set
    private var steps = 0

    fun step() {
        if (steps < GaitTrainer.TRIAL_STEPS) walker.step()
        steps++
        if (steps >= GaitTrainer.TRIAL_STEPS + HOLD_STEPS) {
            walker = trainer.newWalker(bestGait ?: RESTING)
            startX = walker.creature.core.x
            steps = 0
        }
    }
}

/** Draws the ground, metre markers, the best-distance flag and the creature, with the camera following it. */
private fun DrawScope.drawReplay(replay: Replay, best: Attempt?, textMeasurer: TextMeasurer) {
    val creature = replay.walker.creature
    val halfWidth = size.width / 2 / density
    val leftEdge = creature.core.x - halfWidth
    val rightEdge = creature.core.x + halfWidth
    val labelStyle = TextStyle(color = INK_COLOR, fontSize = 11.sp)

    // Move the camera so the creature is centred and the ground (y = 0) sits near the bottom.
    translate(left = size.width / 2 - creature.core.x.toFloat() * density, top = size.height - GROUND_MARGIN.toPx()) {
        drawLine(INK_COLOR, Offset(leftEdge.toFloat() * density, 0f), Offset(rightEdge.toFloat() * density, 0f), strokeWidth = 3.dp.toPx())

        val firstMetre = ceil((leftEdge - replay.startX) / UNITS_PER_METRE).toInt()
        val lastMetre = floor((rightEdge - replay.startX) / UNITS_PER_METRE).toInt()
        for (metre in firstMetre..lastMetre) {
            val x = (replay.startX + metre * UNITS_PER_METRE).toFloat() * density
            drawLine(INK_COLOR, Offset(x, 0f), Offset(x, 8.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLabel(textMeasurer, "$metre m", centreX = x, top = 12.dp.toPx(), labelStyle)
        }

        if (best != null) drawFlag((replay.startX + best.distance).toFloat() * density, textMeasurer, labelStyle)
        drawCreature(creature)
    }
}

/** A little flag on a pole at [x], marking the best distance so far. */
private fun DrawScope.drawFlag(x: Float, textMeasurer: TextMeasurer, labelStyle: TextStyle) {
    val poleTop = -48.dp.toPx()
    drawLine(INK_COLOR, Offset(x, 0f), Offset(x, poleTop), strokeWidth = 2.dp.toPx())
    val flag = Path().apply {
        moveTo(x, poleTop)
        lineTo(x + 18.dp.toPx(), poleTop + 7.dp.toPx())
        lineTo(x, poleTop + 14.dp.toPx())
        close()
    }
    drawPath(flag, INK_COLOR)
    drawLabel(textMeasurer, "best", centreX = x, top = poleTop - 16.dp.toPx(), labelStyle)
}

/**
 * Draws [text] centred on [centreX]. The text is measured first with no width limit:
 * drawing it directly would squeeze it into the space between its position and the
 * canvas edge, and with the camera moved far along that space can shrink to nothing,
 * wrapping "best" one letter per line.
 */
private fun DrawScope.drawLabel(textMeasurer: TextMeasurer, text: String, centreX: Float, top: Float, style: TextStyle) {
    val layout = textMeasurer.measure(text, style)
    drawText(layout, topLeft = Offset(centreX - layout.size.width / 2f, top))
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
