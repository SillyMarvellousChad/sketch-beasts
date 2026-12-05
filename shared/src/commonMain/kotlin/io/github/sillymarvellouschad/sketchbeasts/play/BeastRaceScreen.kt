package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.feel.Buzz
import io.github.sillymarvellouschad.sketchbeasts.feel.rememberBuzzer
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPicture
import io.github.sillymarvellouschad.sketchbeasts.race.BeastRace
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.RaceState
import io.github.sillymarvellouschad.sketchbeasts.race.Racer
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.race.finishingOrder
import io.github.sillymarvellouschad.sketchbeasts.race.places
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RACER_INKS
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** How long the end of a beast race stays on screen before the finishing order appears. */
private val PAUSE_BEFORE_ORDER = 1500.milliseconds

/** Tenths in one second, for showing times with one decimal place. */
private const val TENTHS_PER_SECOND = 10

/** How the names over the racing beasts look. Each is drawn in its beast's ink. */
private val NAME_TAG_STYLE = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)

/**
 * Races two to four of the player's beasts against each other on course [courseNumber],
 * each with the walk it learned and in its own ink, with its name over it. The camera
 * follows the leader, and the track along the top shows where everyone is. As each beast
 * finishes, a card shows its place, and the player can see the results without waiting
 * for the slowest beast.
 *
 * @param racers the beasts, in the order they were picked, which gives their inks.
 * @param onRaceOver called with how each beast did, a moment after the last one finishes,
 *   when time runs out, or when the player asks for the results.
 */
@Composable
fun BeastRaceScreen(
    racers: List<Racer>,
    courseNumber: Int,
    onRaceOver: (List<RaceOutcome>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val race = remember(racers, courseNumber) { BeastRace(racers, courseNumbered(courseNumber)) }
    val eyes = remember(race) { race.races.map { GooglyEyes(it.creature) } }
    // The racers' numbers in the order they crossed the line.
    val finishers = remember(race) { mutableStateListOf<Int>() }
    var tenths by remember(race) { mutableIntStateOf(0) }
    // Who's where right now: each racer's number and place, leader first.
    var standings by remember(race) { mutableStateOf(standingsOf(race, courseNumber)) }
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
        BeastRaceTopBar(
            courseNumber = courseNumber,
            tenths = tenths,
            canSeeResults = finishers.isNotEmpty() && !over,
            onBack = onBack,
            onSeeResults = { currentOnRaceOver(race.outcomes(courseNumber)) },
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)) {
            PhysicsView(
                stepSeconds = race.stepSeconds,
                onStep = {
                    val wasRacing = race.races.map { it.state == RaceState.Racing }
                    race.step()
                    eyes.forEach { it.step(race.stepSeconds) }
                    race.races.forEachIndexed { index, beast ->
                        if (wasRacing[index] && beast.state == RaceState.Finished) {
                            finishers += index
                            buzzer.buzz(Buzz.Tap)
                        }
                    }
                    tenths = (race.races.maxOf { it.seconds } * TENTHS_PER_SECOND).toInt()
                    val now = standingsOf(race, courseNumber)
                    if (now != standings) standings = now
                    if (!over && race.isOver) {
                        over = true
                        buzzer.buzz(Buzz.Cheer)
                    }
                },
                modifier = Modifier.fillMaxSize().semantics { contentDescription = "Your beasts racing each other over the hills" },
            ) {
                drawBeastRace(race, racers, eyes, textMeasurer)
            }
            Column(
                modifier = Modifier.align(Alignment.TopStart).padding(top = 44.dp, start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CourseHeader(courseNumber)
                Standings(standings, racers)
            }
            FinishCards(finishers, racers, race, Modifier.align(Alignment.TopEnd).padding(top = 150.dp, end = 12.dp))
        }
    }
}

/** Back, the course and time, and See results once someone has finished. */
@Composable
private fun BeastRaceTopBar(
    courseNumber: Int,
    tenths: Int,
    canSeeResults: Boolean,
    onBack: () -> Unit,
    onSeeResults: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
            Text("Back")
        }
        Text("Course $courseNumber · ${tenthsText(tenths)}", modifier = Modifier.weight(1f))
        if (canSeeResults) {
            RoleButton(onClick = onSeeResults, role = ButtonRole.Success) {
                Text("See results")
            }
        }
    }
}

/** Each racer's number and place right now, leader first: finishers by time, then the rest by how far they've got. */
private fun standingsOf(
    race: BeastRace,
    courseNumber: Int,
): List<Pair<Int, Int>> {
    val outcomes = race.outcomes(courseNumber)
    val places = places(outcomes)
    return finishingOrder(outcomes).map { it to places[it] }
}

/** A key to the racers in the order they're in now, each in its ink: 1st · Rocket, 2nd · Brave Bean. */
@Composable
private fun Standings(
    standings: List<Pair<Int, Int>>,
    racers: List<Racer>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.background(PAPER_COLOR.copy(alpha = 0.85f), RoundedCornerShape(8.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for ((index, place) in standings) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).background(RACER_INKS[index].color, CircleShape))
                Text(
                    "${ordinal(place)} · ${racers[index].name}",
                    color = RACER_INKS[index].color,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** A card for each beast that has finished, in the order they crossed the line: place, picture, name and time. */
@Composable
private fun FinishCards(
    finishers: List<Int>,
    racers: List<Racer>,
    race: BeastRace,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
        for (index in finishers) {
            val seconds = race.races[index].finishSeconds ?: continue
            // Beasts that crossed in exactly the same time share a place.
            val place = 1 + finishers.count { other -> (race.races[other].finishSeconds ?: seconds) < seconds }
            val ink = RACER_INKS[index]
            Card(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(ordinal(place), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    BeastPicture(racers[index].code, Modifier.size(36.dp), color = ink.color)
                    Column {
                        Text(
                            racers[index].name,
                            color = ink.color,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(secondsText(seconds), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

/** Draws the course and every beast in its own ink with its name over it, following the leader, and the track along the top. */
private fun DrawScope.drawBeastRace(
    race: BeastRace,
    racers: List<Racer>,
    eyes: List<GooglyEyes>,
    textMeasurer: TextMeasurer,
) {
    val leader = race.leader
    drawCourse(race.course, leader.start, leader.creature.core.x, textMeasurer) {
        // The first beast picked is drawn last, so it's on top when beasts pass through each other.
        for (index in race.races.indices.reversed()) {
            val creature = race.races[index].creature
            drawCreature(creature, RACER_INKS[index].color)
            drawEyes(eyes[index])
            drawNameTag(textMeasurer, racers[index].name, RACER_INKS[index].color, creature)
        }
    }
    drawTrack(race)
}

/** Writes a beast's name just above the top of its drawing, so you can tell who's who. */
private fun DrawScope.drawNameTag(
    textMeasurer: TextMeasurer,
    name: String,
    color: Color,
    creature: Creature,
) {
    val top =
        creature.inkChains
            .flatten()
            .minOf { it.y }
            .toFloat() * density
    val layout = textMeasurer.measure(name, NAME_TAG_STYLE.copy(color = color))
    val left = creature.core.x.toFloat() * density - layout.size.width / 2f
    drawText(layout, topLeft = Offset(left, top - layout.size.height - 8.dp.toPx()))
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
