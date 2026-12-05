package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.feel.Buzz
import io.github.sillymarvellouschad.sketchbeasts.feel.rememberBuzzer
import io.github.sillymarvellouschad.sketchbeasts.learning.Attempt
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.share.ShareButton
import io.github.sillymarvellouschad.sketchbeasts.share.shareMessage
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.FOREST_GREEN
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.InkHeader
import io.github.sillymarvellouschad.sketchbeasts.ui.NewBestStamp
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/** How many attempts learning makes before it stops. */
private const val MAX_ATTEMPTS = 60

/** Learning gets at most this much time per frame, so the screen stays smooth. */
private val LEARNING_TIME_PER_FRAME = 8.milliseconds

/** Physics steps learning runs between checks of the clock. */
private const val STEPS_PER_SLICE = 40

/** A short pause after each attempt, so you can watch learning happen. */
private val PAUSE_AFTER_ATTEMPT = 100.milliseconds

/** A replay plays for at least this many steps (4 seconds) before a better gait replaces it. */
private const val SHORTEST_REPLAY_STEPS = 480

/** After a replay finishes, it holds still this many steps (1 second) before starting again. */
private const val HOLD_STEPS = 120

/** How long the new-best stamp stays on screen. */
private val STAMP_TIME = 1600.milliseconds

/** What the tip for new players says while their beast learns. */
private const val LEARNING_TIP = "Each attempt tries a new rhythm. The best walk so far is replayed here."

/** Tips are written in softer ink than the rest. */
private val TIP_COLOR = INK_COLOR.copy(alpha = 0.7f)

/** Space below the ground for the distance labels. */
private val GROUND_MARGIN = 40.dp

/** Before the first attempt finishes, the creature just rests. */
private val RESTING = Gait(cyclesPerSecond = 1.0, rhythms = List(Gait.MUSCLE_GROUPS) { Rhythm(phase = 0.0, strength = 0.0) })

/**
 * Lets [trainer] teach a drawing to walk, and shows it happening.
 *
 * Learning runs a little each frame. Meanwhile the creature on screen replays the best
 * attempt so far, from a standing start, again and again, so you can watch it get
 * better. A flag marks the best distance and the camera follows the creature.
 *
 * @param creatureCode the code of the beast, sent when the player shares it.
 * @param beastName what the beast is called, for sharing.
 * @param onNewBest called with the attempt each time the beast walks further than before.
 * @param onRace called with the best gait so far when the player presses Race.
 * @param showTips whether to explain what's happening, for players new to the game.
 */
@Composable
fun LearnScreen(
    trainer: GaitTrainer,
    creatureCode: String,
    beastName: String,
    onNewBest: (Attempt) -> Unit,
    onRace: (Gait) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showTips: Boolean = false,
) {
    var attemptCount by remember(trainer) { mutableIntStateOf(trainer.attemptCount) }
    var best by remember(trainer) { mutableStateOf(trainer.best) }
    val replay = remember(trainer) { Replay(trainer) }
    val buzzer = rememberBuzzer()
    val currentOnNewBest by rememberUpdatedState(onNewBest)
    // The new-best stamp: what it says, and a count that goes up each time it should show.
    var stampText by remember(trainer) { mutableStateOf("") }
    var stamps by remember(trainer) { mutableIntStateOf(0) }
    var stampShown by remember(trainer) { mutableStateOf(false) }

    LaunchedEffect(stamps) {
        if (stamps > 0) {
            stampShown = true
            delay(STAMP_TIME)
            stampShown = false
        }
    }

    LaunchedEffect(trainer) {
        while (trainer.attemptCount < MAX_ATTEMPTS) {
            withFrameNanos { } // wait for the next frame
            val started = TimeSource.Monotonic.markNow()
            var finished = emptyList<Attempt>()
            while (finished.isEmpty() && started.elapsedNow() < LEARNING_TIME_PER_FRAME) {
                finished = trainer.work(maxSteps = STEPS_PER_SLICE)
            }
            if (finished.isNotEmpty()) {
                trainer.best?.takeIf { it != best }?.let { newBest ->
                    currentOnNewBest(newBest)
                    val before = best
                    if (before != null && newBest.distance > before.distance) {
                        stampText = metres(newBest.distance)
                        stamps++
                    }
                }
                when {
                    trainer.attemptCount >= MAX_ATTEMPTS -> buzzer.buzz(Buzz.Cheer)
                    trainer.best != best -> buzzer.buzz(Buzz.Tap)
                }
                attemptCount = trainer.attemptCount
                best = trainer.best
                replay.bestGait = trainer.best?.gait
                delay(PAUSE_AFTER_ATTEMPT)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LearnTopBar(attemptCount, best, onBack = onBack, onRace = onRace, shareMessage = {
            shareMessage(boastAbout(best, beastName), creatureCode)
        })
        LearningPaper(
            replay = replay,
            best = best,
            learned = attemptCount >= MAX_ATTEMPTS,
            showTips = showTips,
            stampShown = stampShown,
            stampText = stampText,
            modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR),
        )
    }
}

/** Back, how learning is going, Share, and Race once there's a walk to race with. */
@Composable
private fun LearnTopBar(
    attemptCount: Int,
    best: Attempt?,
    onBack: () -> Unit,
    onRace: (Gait) -> Unit,
    shareMessage: () -> String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
            Text("Back")
        }
        Text(statusText(attemptCount, best), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        ShareButton(message = shareMessage)
        RoleButton(onClick = { best?.let { onRace(it.gait) } }, role = ButtonRole.Success, enabled = best != null) {
            Text("Race")
        }
    }
}

/** The paper the replay plays on, with its header, a tip for new players, and the new-best stamp. */
@Composable
private fun LearningPaper(
    replay: Replay,
    best: Attempt?,
    learned: Boolean,
    showTips: Boolean,
    stampShown: Boolean,
    stampText: String,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = modifier) {
        PhysicsView(
            stepSeconds = replay.walker.world.config.stepSeconds,
            onStep = { replay.step() },
            modifier = Modifier.fillMaxSize().semantics { contentDescription = "Your beast trying its best walk so far" },
        ) {
            drawReplay(replay, best, textMeasurer)
        }
        Column(modifier = Modifier.align(Alignment.TopStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            InkHeader(if (learned) "Learned!" else "Learning…", color = if (learned) FOREST_GREEN else INK_COLOR)
            if (showTips) {
                Text(
                    LEARNING_TIP,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TIP_COLOR,
                    modifier = Modifier.widthIn(max = 300.dp),
                )
            }
        }
        NewBestStamp(stampShown, stampText, Modifier.align(Alignment.TopEnd).padding(top = 120.dp, end = 24.dp))
    }
}

private fun statusText(
    attemptCount: Int,
    best: Attempt?,
): String =
    when {
        best == null -> "Learning\nto walk…"
        attemptCount >= MAX_ATTEMPTS -> "Learned!\nBest ${metres(best.distance)}"
        else -> "Attempt $attemptCount\nBest ${metres(best.distance)}"
    }

/** What sharing the beast says about it. */
private fun boastAbout(
    best: Attempt?,
    name: String,
): String =
    if (best == null || best.distance <= 0) {
        "Meet my Sketch Beast, $name! Can you teach it to walk?"
    } else {
        "My Sketch Beast $name taught itself to walk ${metres(best.distance)}! Can yours beat it?"
    }

/**
 * Plays the best attempt so far on a loop: a fresh creature walks for one attempt's
 * length, holds still for a moment, then starts again with the newest best gait. A better gait cuts a replay short.
 */
private class Replay(
    private val trainer: GaitTrainer,
) {
    var bestGait: Gait? = trainer.best?.gait
    private var playingGait: Gait = bestGait ?: RESTING
    var walker: Walker = trainer.newWalker(playingGait)
        private set
    var startX: Double = walker.creature.core.x
        private set
    var eyes: GooglyEyes = GooglyEyes(walker.creature)
        private set
    private var steps = 0

    fun step() {
        if (steps < GaitTrainer.TRIAL_STEPS) walker.step()
        eyes.step(walker.world.config.stepSeconds)
        steps++
        val betterGaitWaiting = bestGait != null && bestGait != playingGait
        if (steps >= GaitTrainer.TRIAL_STEPS + HOLD_STEPS || (betterGaitWaiting && steps >= SHORTEST_REPLAY_STEPS)) {
            playingGait = bestGait ?: RESTING
            walker = trainer.newWalker(playingGait)
            startX = walker.creature.core.x
            eyes = GooglyEyes(walker.creature)
            steps = 0
        }
    }
}

/** Draws the ground, metre markers, the best-distance flag and the creature, with the camera following it. */
private fun DrawScope.drawReplay(
    replay: Replay,
    best: Attempt?,
    textMeasurer: TextMeasurer,
) {
    val creature = replay.walker.creature
    val halfWidth = size.width / 2 / density
    val leftEdge = creature.core.x - halfWidth
    val rightEdge = creature.core.x + halfWidth

    // Move the camera so the creature is centred and the ground (y = 0) sits near the bottom.
    translate(left = size.width / 2 - creature.core.x.toFloat() * density, top = size.height - GROUND_MARGIN.toPx()) {
        drawLine(INK_COLOR, Offset(leftEdge.toFloat() * density, 0f), Offset(rightEdge.toFloat() * density, 0f), strokeWidth = 3.dp.toPx())

        val firstMetre = ceil((leftEdge - replay.startX) / UNITS_PER_METRE).toInt()
        val lastMetre = floor((rightEdge - replay.startX) / UNITS_PER_METRE).toInt()
        for (metre in firstMetre..lastMetre) {
            val x = (replay.startX + metre * UNITS_PER_METRE).toFloat() * density
            drawLine(INK_COLOR, Offset(x, 0f), Offset(x, 8.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLabel(textMeasurer, "$metre m", centreX = x, top = 12.dp.toPx())
        }

        drawMeadow(leftEdge, rightEdge)
        if (best != null) drawFlag(Offset((replay.startX + best.distance).toFloat() * density, 0f), "best", textMeasurer)
        drawCreature(creature)
        drawEyes(replay.eyes)
    }
}
