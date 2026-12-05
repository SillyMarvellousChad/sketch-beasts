package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.feel.Buzz
import io.github.sillymarvellouschad.sketchbeasts.feel.rememberBuzzer
import io.github.sillymarvellouschad.sketchbeasts.race.Race
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.RaceState
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.race.outcome
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.InkHeader
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** Tenths in one second, for showing times with one decimal place. */
private const val TENTHS_PER_SECOND = 10

/** How long the end of a race stays on screen before the results appear. */
private val PAUSE_BEFORE_RESULTS = 1500.milliseconds

/** What the top bar shows. It only changes ten times a second, however often the screen redraws. */
private data class RaceStatus(
    val state: RaceState,
    val tenths: Int,
    val hopsLeft: Int,
    val percent: Int,
    val canHop: Boolean,
)

private fun statusOf(race: Race) =
    RaceStatus(
        state = race.state,
        tenths = (race.seconds * TENTHS_PER_SECOND).toInt(),
        hopsLeft = race.hopsLeft,
        percent = (race.progress * 100).toInt(),
        canHop = race.canHop,
    )

/**
 * Races the player's creature along course number [courseNumber], walking with the
 * [gait] it learned. Tapping the paper, or the Hop button, makes it hop.
 *
 * @param onRaceOver called with how the race went, a moment after it finishes or time runs out.
 */
@Composable
fun RaceScreen(
    strokes: List<InkStroke>,
    gait: Gait,
    courseNumber: Int,
    onRaceOver: (RaceOutcome) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showTips: Boolean = false,
) {
    val race = remember(strokes, gait, courseNumber) { Race(strokes, gait, courseNumbered(courseNumber)) }
    var status by remember(race) { mutableStateOf(statusOf(race)) }
    val textMeasurer = rememberTextMeasurer()
    val buzzer = rememberBuzzer()
    val eyes = remember(race) { GooglyEyes(race.creature) }
    val hop = { if (race.hop()) buzzer.buzz(Buzz.Tap) }
    val currentOnRaceOver by rememberUpdatedState(onRaceOver)

    LaunchedEffect(race, status.state) {
        if (status.state != RaceState.Racing) {
            delay(PAUSE_BEFORE_RESULTS)
            currentOnRaceOver(race.outcome(courseNumber))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
                Text("Back")
            }
            Text("${tenthsText(status.tenths)} · ${status.percent}%", modifier = Modifier.weight(1f))
            RoleButton(onClick = hop, role = ButtonRole.Playful, enabled = status.canHop) {
                Text("Hop (${status.hopsLeft})")
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)) {
            PhysicsView(
                stepSeconds = race.stepSeconds,
                onStep = {
                    val wasRacing = race.state == RaceState.Racing
                    race.step()
                    eyes.step(race.stepSeconds)
                    status = statusOf(race)
                    if (wasRacing && race.state == RaceState.Finished) buzzer.buzz(Buzz.Cheer)
                },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .pointerInput(race) { detectTapGestures { hop() } }
                        .semantics { contentDescription = "Your beast racing over the hills. Tap to hop." },
            ) {
                drawRace(race, eyes, textMeasurer)
            }
            val showHopTip = showTips && status.state == RaceState.Racing && status.hopsLeft == Race.HOPS_PER_RACE
            CourseHeader(courseNumber, hopTip = if (showHopTip) status.hopsLeft else null, modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * The course's number and name as a header, like COURSE 2: LOG HOP. For new players it
 * also says when to hop, until they first do.
 *
 * @param hopTip how many hops are left, to show the tip, or null for no tip.
 */
@Composable
internal fun CourseHeader(
    courseNumber: Int,
    modifier: Modifier = Modifier,
    hopTip: Int? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        InkHeader("Course $courseNumber: ${courseNumbered(courseNumber).name}")
        if (hopTip != null) {
            Text(
                "Tap Hop when your beast gets stuck · $hopTip hops left",
                style = MaterialTheme.typography.bodyMedium,
                color = INK_COLOR.copy(alpha = 0.7f),
            )
        }
    }
}

/** Draws the hills, the metre marks, the start and finish flags and the creature, following it. */
private fun DrawScope.drawRace(
    race: Race,
    eyes: GooglyEyes,
    textMeasurer: TextMeasurer,
) {
    drawCourse(race.course, race.start, race.creature.core.x, textMeasurer) {
        drawCreature(race.creature)
        drawEyes(eyes)
    }
}
