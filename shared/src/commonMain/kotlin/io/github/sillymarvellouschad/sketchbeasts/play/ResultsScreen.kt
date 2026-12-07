package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPassport
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPicture
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.Star
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.save.SavedBeast
import io.github.sillymarvellouschad.sketchbeasts.share.ShareButton
import io.github.sillymarvellouschad.sketchbeasts.share.shareMessage
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.FOREST_GREEN
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.InkHeader
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The colour of an earned star. */
private val STAR_COLOR = Color(0xFFF5B800)

/** Hundredths in a whole, for percentages. */
private const val PERCENT = 100

/** A star has five points. */
private const val STAR_POINTS = 5

/** How far in the star's inner corners are, compared with its points. */
private const val STAR_INNER_RADIUS = 0.45f

/**
 * Shows how a race went: the time, whether it beat the beast's best, and the stars it
 * earned. It appears a moment after the race ends.
 *
 * @param previousBest the beast's best time on this course before this race, or null.
 * @param creatureCode the beast's code, for its picture and for sharing.
 * @param beastName what the beast is called, for sharing.
 * @param onLearn called when the player wants the beast to learn some more.
 * @param beast the beast's records, for its passport, if it's kept.
 */
@Composable
fun ResultsScreen(
    outcome: RaceOutcome,
    previousBest: Double?,
    creatureCode: String,
    beastName: String,
    onRaceAgain: () -> Unit,
    onNextCourse: () -> Unit,
    onLearn: () -> Unit,
    modifier: Modifier = Modifier,
    beast: SavedBeast? = null,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Course ${outcome.course}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            RoleButton(onClick = onLearn, role = ButtonRole.Quiet) {
                Text("Learn more")
            }
            ShareButton(message = { shareMessage(boastAbout(outcome, beastName), creatureCode) })
        }
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)) {
            // Centred in the space when it fits, and scrollable when it doesn't, such as on a phone turned sideways.
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                BeastPicture(creatureCode, Modifier.size(160.dp))
                InkHeader(headlineOf(outcome), color = if (outcome.finishSeconds != null) FOREST_GREEN else INK_COLOR)
                Text(courseNumbered(outcome.course).name, style = MaterialTheme.typography.titleSmall, color = INK_COLOR)
                RecordLine(outcome, previousBest)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (star in Star.entries) {
                        StarLine(star, earned = star in outcome.stars)
                    }
                }
                if (outcome.finishSeconds != null) CheerDoodle()
                if (beast != null) BeastPassport(beast)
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

private fun headlineOf(outcome: RaceOutcome): String {
    val seconds = outcome.finishSeconds
    return if (seconds != null) "Finished in ${secondsText(seconds)}!" else "Time's up at ${percentOf(outcome)}%"
}

/** Says whether this race set a new best time, or what the best time is. */
@Composable
private fun RecordLine(
    outcome: RaceOutcome,
    previousBest: Double?,
) {
    when {
        outcome.isNewBest(previousBest) -> {
            Text("New best time!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }

        previousBest != null -> {
            Text("Best time: ${secondsText(previousBest)}", color = INK_COLOR)
        }

        else -> {
            Text("Try hopping over the hills, or let it learn some more.", color = INK_COLOR)
        }
    }
}

/** One star, filled in if it was earned, and what it's for. */
@Composable
private fun StarLine(
    star: Star,
    earned: Boolean,
) {
    // A screen reader can't see the gold, so it's told whether the star was earned.
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) { stateDescription = if (earned) "Earned" else "Not earned yet" },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StarShape(earned, Modifier.size(32.dp))
        val label =
            when (star) {
                Star.Finished -> "Reach the finish"
                Star.Quick -> "Finish in under ${RaceOutcome.QUICK_SECONDS.toInt()} seconds"
                Star.NoHops -> "Finish without hopping"
            }
        Text(label, color = if (earned) INK_COLOR else INK_COLOR.copy(alpha = 0.5f))
    }
}

/** A five-pointed star with an ink outline, gold inside if it was earned. */
@Composable
private fun StarShape(
    earned: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val outline = 2.dp.toPx()
        val outer = size.minDimension / 2 - outline
        val middle = Offset(size.width / 2, size.height / 2)
        val star =
            Path().apply {
                for (corner in 0 until STAR_POINTS * 2) {
                    val radius = if (corner % 2 == 0) outer else outer * STAR_INNER_RADIUS
                    val angle = PI * corner / STAR_POINTS - PI / 2
                    val x = middle.x + radius * cos(angle).toFloat()
                    val y = middle.y + radius * sin(angle).toFloat()
                    if (corner == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
        if (earned) drawPath(star, STAR_COLOR)
        drawPath(star, INK_COLOR, style = Stroke(width = outline, join = StrokeJoin.Round))
    }
}

private fun percentOf(outcome: RaceOutcome): Int = (outcome.progress * PERCENT).toInt()

/** What sharing a race result says about it. */
private fun boastAbout(
    outcome: RaceOutcome,
    name: String,
): String {
    val seconds = outcome.finishSeconds
    return if (seconds != null) {
        "My Sketch Beast $name finished course ${outcome.course}, ${courseNumbered(
            outcome.course,
        ).name}, in ${secondsText(seconds)} and earned " +
            "${outcome.stars.size} of ${Star.entries.size} stars! Can yours beat it?"
    } else {
        "My Sketch Beast $name got ${percentOf(
            outcome,
        )}% of the way along course ${outcome.course}, ${courseNumbered(outcome.course).name}. Can yours do better?"
    }
}
