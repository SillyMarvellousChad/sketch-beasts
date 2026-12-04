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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.feel.Buzz
import io.github.sillymarvellouschad.sketchbeasts.feel.rememberBuzzer
import io.github.sillymarvellouschad.sketchbeasts.race.Race
import io.github.sillymarvellouschad.sketchbeasts.race.RaceState
import io.github.sillymarvellouschad.sketchbeasts.race.makeCourse
import io.github.sillymarvellouschad.sketchbeasts.share.ShareButton
import io.github.sillymarvellouschad.sketchbeasts.share.shareMessage
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import kotlin.math.roundToInt

/** Tenths in one second, for showing times with one decimal place. */
private const val TENTHS_PER_SECOND = 10

/** Space kept below the start of the course, so valleys stay on screen. */
private val ROOM_BELOW_START = 120.dp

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
 * @param creatureCode the code of the beast, sent when the player shares a result.
 * @param bestSeconds the best time on this course so far, or null.
 * @param onFinish called with the time when the creature reaches the finish.
 */
@Composable
fun RaceScreen(
    strokes: List<InkStroke>,
    gait: Gait,
    creatureCode: String,
    courseNumber: Int,
    bestSeconds: Double?,
    onFinish: (Double) -> Unit,
    onNextCourse: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var tries by remember(courseNumber) { mutableIntStateOf(0) }
    val race = remember(strokes, gait, courseNumber, tries) { Race(strokes, gait, makeCourse(courseNumber.toLong())) }
    var status by remember(race) { mutableStateOf(statusOf(race)) }
    val textMeasurer = rememberTextMeasurer()
    val buzzer = rememberBuzzer()
    val eyes = remember(race) { GooglyEyes(race.creature) }
    val hop = { if (race.hop()) buzzer.buzz(Buzz.Tap) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text("${tenthsText(status.tenths)} · ${status.percent}%", modifier = Modifier.weight(1f))
            Button(onClick = hop, enabled = status.canHop) {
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
                    val finishSeconds = race.finishSeconds
                    if (wasRacing && finishSeconds != null) {
                        buzzer.buzz(Buzz.Cheer)
                        onFinish(finishSeconds)
                    }
                },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .pointerInput(race) { detectTapGestures { hop() } },
            ) {
                drawRace(race, eyes, textMeasurer)
            }
            if (status.state != RaceState.Racing) {
                RaceResult(
                    status = status,
                    creatureCode = creatureCode,
                    courseNumber = courseNumber,
                    bestSeconds = bestSeconds,
                    onRaceAgain = { tries++ },
                    onNextCourse = onNextCourse,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun RaceResult(
    status: RaceStatus,
    creatureCode: String,
    courseNumber: Int,
    bestSeconds: Double?,
    onRaceAgain: () -> Unit,
    onNextCourse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.padding(16.dp)) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Course $courseNumber")
            val headline =
                if (status.state == RaceState.Finished) {
                    "Finished in ${tenthsText(status.tenths)}!"
                } else {
                    "Time's up at ${status.percent}%"
                }
            Text(headline, style = MaterialTheme.typography.headlineSmall)
            if (bestSeconds != null) Text("Best time: ${tenthsText((bestSeconds * TENTHS_PER_SECOND).toInt())}")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRaceAgain) {
                    Text("Race again")
                }
                Button(onClick = onNextCourse) {
                    Text("Next course")
                }
            }
            ShareButton(message = { shareMessage(boastAbout(status, courseNumber), creatureCode) })
        }
    }
}

/** What sharing a race result says about it. */
private fun boastAbout(
    status: RaceStatus,
    courseNumber: Int,
): String =
    if (status.state == RaceState.Finished) {
        "My Sketch Beast finished course $courseNumber in ${tenthsText(status.tenths)}! Can yours beat it?"
    } else {
        "My Sketch Beast got ${status.percent}% of the way along course $courseNumber. Can yours do better?"
    }

/** A time given in tenths of a second, like "18.3 s". */
private fun tenthsText(tenths: Int): String = "${tenths / TENTHS_PER_SECOND}.${tenths % TENTHS_PER_SECOND} s"

/** Draws the hills, the metre marks, the start and finish flags and the creature. */
private fun DrawScope.drawRace(
    race: Race,
    eyes: GooglyEyes,
    textMeasurer: TextMeasurer,
) {
    val ground = race.course.ground
    val halfWidth = size.width / 2 / density
    val leftEdge = race.creature.core.x - halfWidth
    val rightEdge = race.creature.core.x + halfWidth

    fun onGround(x: Double) = Offset(x.toFloat() * density, ground.heightAt(x).toFloat() * density)

    translate(
        left =
            size.width / 2 - race.creature.core.x
                .toFloat() * density,
        top = size.height - ROOM_BELOW_START.toPx(),
    ) {
        val hills =
            Path().apply {
                val start = onGround(leftEdge)
                moveTo(start.x, start.y)
                for (point in ground.points) {
                    if (point.x > leftEdge && point.x < rightEdge) lineTo(point.x.toFloat() * density, point.y.toFloat() * density)
                }
                val end = onGround(rightEdge)
                lineTo(end.x, end.y)
            }
        drawPath(hills, INK_COLOR, style = Stroke(width = 3.dp.toPx()))

        val lastMetre = (race.course.length / UNITS_PER_METRE).roundToInt()
        for (metre in 1 until lastMetre) {
            val x = race.start + metre * UNITS_PER_METRE
            if (x < leftEdge || x > rightEdge) continue
            val mark = onGround(x)
            drawLine(INK_COLOR, mark, mark + Offset(0f, 8.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLabel(textMeasurer, "$metre m", centreX = mark.x, top = mark.y + 12.dp.toPx())
        }
        drawFlag(onGround(race.start), "start", textMeasurer)
        drawFlag(onGround(race.start + race.course.length), "finish", textMeasurer)
        drawCreature(race.creature)
        drawEyes(eyes)
    }
}
