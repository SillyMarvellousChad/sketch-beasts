package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPicture
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.Racer
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.race.finishingOrder
import io.github.sillymarvellouschad.sketchbeasts.race.places
import io.github.sillymarvellouschad.sketchbeasts.share.ShareButton
import io.github.sillymarvellouschad.sketchbeasts.share.shareMessage
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.FOREST_GREEN
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.InkHeader
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RACER_INKS
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton

/** Hundredths in a whole, for percentages. */
private const val PERCENT = 100

/**
 * Shows how a beast race ended: who won, and every beast in finishing order with its time,
 * or how far it got if time ran out.
 *
 * @param racers the beasts, in the order they were picked.
 * @param outcomes how each beast did, in the same order as [racers].
 * @param onBack called to go back to the player's beasts.
 */
@Composable
fun BeastRaceResultsScreen(
    racers: List<Racer>,
    outcomes: List<RaceOutcome>,
    onRaceAgain: () -> Unit,
    onNextCourse: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val order = finishingOrder(outcomes)
    val places = places(outcomes)
    val winner = order.first()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
                Text("My beasts")
            }
            Text("Course ${outcomes[winner].course}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            ShareButton(message = { shareMessage(boastAbout(racers[winner].name, outcomes[winner]), racers[winner].code) })
        }
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                val someoneFinished = outcomes[winner].finishSeconds != null
                InkHeader(headlineOf(racers[winner].name, outcomes[winner]), color = if (someoneFinished) FOREST_GREEN else INK_COLOR)
                Text(courseNumbered(outcomes[winner].course).name, style = MaterialTheme.typography.titleSmall, color = INK_COLOR)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (index in order) {
                        PlaceLine(places[index], index, racers[index], outcomes[index])
                    }
                }
                if (someoneFinished) CheerDoodle()
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
            RoleButton(onClick = onRaceAgain, role = ButtonRole.Quiet) {
                Text("Race again")
            }
            RoleButton(onClick = onNextCourse, role = ButtonRole.Forward) {
                Text("Next course")
            }
        }
    }
}

/** One beast's place: 1st, 2nd and so on, its picture in its ink, and how it did. */
@Composable
private fun PlaceLine(
    place: Int,
    index: Int,
    racer: Racer,
    outcome: RaceOutcome,
) {
    val ink = RACER_INKS[index]
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(ordinal(place), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.width(56.dp))
        BeastPicture(racer.code, Modifier.size(72.dp), color = ink.color)
        Column {
            Text(racer.name, color = ink.color, fontWeight = FontWeight.Bold)
            Text(howItDid(outcome), color = INK_COLOR)
        }
    }
}

private fun headlineOf(
    name: String,
    outcome: RaceOutcome,
): String = if (outcome.finishSeconds != null) "$name wins!" else "Time's up! $name got furthest."

private fun howItDid(outcome: RaceOutcome): String {
    val seconds = outcome.finishSeconds
    return if (seconds != null) "Finished in ${secondsText(seconds)}" else "Got ${percentOf(outcome)}% of the way"
}

private fun percentOf(outcome: RaceOutcome): Int = (outcome.progress * PERCENT).toInt()

/** What sharing a beast race says. The link is to the winner. */
private fun boastAbout(
    name: String,
    outcome: RaceOutcome,
): String {
    val seconds = outcome.finishSeconds
    return if (seconds != null) {
        "My Sketch Beasts raced on course ${outcome.course}, ${courseNumbered(
            outcome.course,
        ).name}, and $name won in ${secondsText(seconds)}! Can yours beat it?"
    } else {
        "My Sketch Beasts raced on course ${outcome.course}, ${courseNumbered(
            outcome.course,
        ).name}, and $name got ${percentOf(outcome)}% of the way. Can yours do better?"
    }
}
