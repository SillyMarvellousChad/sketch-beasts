package io.github.sillymarvellouschad.sketchbeasts.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.play.metres
import io.github.sillymarvellouschad.sketchbeasts.play.ordinal
import io.github.sillymarvellouschad.sketchbeasts.play.secondsText
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.save.BeastBook
import io.github.sillymarvellouschad.sketchbeasts.save.Leaderboard
import io.github.sillymarvellouschad.sketchbeasts.save.Standing
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton

/** The widest the lists get, so they stay easy to read across a desktop window. */
private val LIST_WIDTH = 560.dp

/**
 * The best of the player's beasts: who walked furthest while learning, and who's fastest
 * on each course that any beast has finished.
 */
@Composable
fun LeaderboardScreen(
    book: BeastBook,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val walkers = Leaderboard.furthestWalkers(book)
    val courses = Leaderboard.coursesRaced(book)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
                Text("Back")
            }
            Text("Leaderboard", style = MaterialTheme.typography.titleMedium)
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR), contentAlignment = Alignment.TopCenter) {
            if (walkers.isEmpty()) {
                Text(
                    "Teach your beasts to walk and race them, and the best will show here.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.widthIn(max = LIST_WIDTH).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { ListTitle("Furthest walk") }
                    items(walkers, key = { "walk ${it.code}" }) { StandingLine(it, metres(it.score)) }
                    for (course in courses) {
                        item(key = "course $course") { ListTitle("Fastest on course $course: ${courseNumbered(course).name}") }
                        items(
                            Leaderboard.fastestOn(book, course),
                            key = { "course $course ${it.code}" },
                        ) { StandingLine(it, secondsText(it.score)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = INK_COLOR,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** One beast's place, picture, name and score. */
@Composable
private fun StandingLine(
    standing: Standing,
    score: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(ordinal(standing.place), fontWeight = FontWeight.Bold, color = INK_COLOR, modifier = Modifier.width(44.dp))
        BeastPicture(standing.code, Modifier.size(48.dp))
        Text(
            standing.name,
            fontWeight = FontWeight.Bold,
            color = INK_COLOR,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(score, color = INK_COLOR)
    }
}
