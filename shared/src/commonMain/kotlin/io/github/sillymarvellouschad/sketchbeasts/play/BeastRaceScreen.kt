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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.feel.Buzz
import io.github.sillymarvellouschad.sketchbeasts.feel.rememberBuzzer
import io.github.sillymarvellouschad.sketchbeasts.race.BeastRace
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.Racer
import io.github.sillymarvellouschad.sketchbeasts.race.makeCourse
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RACER_INKS
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** How long the end of a beast race stays on screen before the finishing order appears. */
private val PAUSE_BEFORE_ORDER = 1500.milliseconds

/** Tenths in one second, for showing times with one decimal place. */
private const val TENTHS_PER_SECOND = 10

/**
 * Races two to four of the player's beasts against each other on course [courseNumber],
 * each with the walk it learned and in its own ink. The camera follows the leader, and
 * the track along the top shows where everyone is.
 *
 * @param racers the beasts, in the order they were picked, which gives their inks.
 * @param onRaceOver called with how each beast did, a moment after the last one finishes or time runs out.
 */
@Composable
fun BeastRaceScreen(
    racers: List<Racer>,
    courseNumber: Int,
    onRaceOver: (List<RaceOutcome>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val race = remember(racers, courseNumber) { BeastRace(racers, makeCourse(courseNumber.toLong())) }
    val eyes = remember(race) { race.races.map { GooglyEyes(it.creature) } }
    var tenths by remember(race) { mutableIntStateOf(0) }
    var over by remember(race) { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()
    val buzzer = rememberBuzzer()
    val currentOnRaceOver by rememberUpdatedState(onRaceOver)

    LaunchedEffect(race, over) {
        if (over) {
            delay(PAUSE_BEFORE_ORDER)
            currentOnRaceOver(race.outcomes(courseNumber))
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
            Text("Course $courseNumber · ${tenthsText(tenths)}")
        }
        PhysicsView(
            stepSeconds = race.stepSeconds,
            onStep = {
                race.step()
                eyes.forEach { it.step(race.stepSeconds) }
                tenths = (race.races.maxOf { it.seconds } * TENTHS_PER_SECOND).toInt()
                if (!over && race.isOver) {
                    over = true
                    buzzer.buzz(Buzz.Cheer)
                }
            },
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(PAPER_COLOR)
                    .semantics { contentDescription = "Your beasts racing each other over the hills" },
        ) {
            drawBeastRace(race, eyes, textMeasurer)
        }
    }
}

/** Draws the course and every beast in its own ink, following the leader, and the track along the top. */
private fun DrawScope.drawBeastRace(
    race: BeastRace,
    eyes: List<GooglyEyes>,
    textMeasurer: TextMeasurer,
) {
    val leader = race.leader
    drawCourse(race.course, leader.start, leader.creature.core.x, textMeasurer) {
        // The first beast picked is drawn last, so it's on top when beasts pass through each other.
        for (index in race.races.indices.reversed()) {
            drawCreature(race.races[index].creature, RACER_INKS[index].color)
            drawEyes(eyes[index])
        }
    }
    drawTrack(race)
}

/** A line along the top from start to finish, with a dot in each beast's ink showing how far it has got. */
private fun DrawScope.drawTrack(race: BeastRace) {
    val margin = 32.dp.toPx()
    val y = 24.dp.toPx()
    val left = margin
    val right = size.width - margin
    drawLine(INK_COLOR, Offset(left, y), Offset(right, y), strokeWidth = 2.dp.toPx())
    for (end in listOf(left, right)) {
        drawLine(INK_COLOR, Offset(end, y - 8.dp.toPx()), Offset(end, y + 8.dp.toPx()), strokeWidth = 2.dp.toPx())
    }
    for (index in race.races.indices.reversed()) {
        val x = left + (right - left) * race.races[index].progress.toFloat()
        drawCircle(RACER_INKS[index].color, radius = 7.dp.toPx(), center = Offset(x, y))
    }
}
