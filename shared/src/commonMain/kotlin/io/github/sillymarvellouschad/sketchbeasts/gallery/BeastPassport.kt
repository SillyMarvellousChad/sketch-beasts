package io.github.sillymarvellouschad.sketchbeasts.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.play.metres
import io.github.sillymarvellouschad.sketchbeasts.play.secondsText
import io.github.sillymarvellouschad.sketchbeasts.race.courseNumbered
import io.github.sillymarvellouschad.sketchbeasts.save.Personality
import io.github.sillymarvellouschad.sketchbeasts.save.SavedBeast
import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode
import io.github.sillymarvellouschad.sketchbeasts.ui.CORAL
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR

/** A beast's little title, like "Tall & wobbly", worked out from its drawing and records. */
@Composable
internal fun rememberTitle(beast: SavedBeast): String {
    val shape = remember(beast.code) { CreatureCode.decode(beast.code) }
    return Personality.titleFor(beast, shape)
}

/** A beast's passport: its picture, name and title, best walk, fastest course and race wins. */
@Composable
internal fun BeastPassport(
    beast: SavedBeast,
    modifier: Modifier = Modifier,
) {
    val fastest = Personality.fastestCourse(beast)
    OutlinedCard(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BeastPicture(beast.code, Modifier.size(64.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(beast.displayName, fontWeight = FontWeight.Bold, color = INK_COLOR)
                Text(rememberTitle(beast), style = MaterialTheme.typography.bodySmall, color = CORAL, fontWeight = FontWeight.Bold)
                val walk = beast.bestDistance?.let { "Best walk: ${metres(it)}" } ?: "Hasn't walked yet"
                Text(walk, style = MaterialTheme.typography.bodySmall, color = INK_COLOR)
                val course =
                    fastest?.let { (number, seconds) -> "Fastest course: ${courseNumbered(number).name}, ${secondsText(seconds)}" }
                        ?: "No courses finished yet"
                Text(course, style = MaterialTheme.typography.bodySmall, color = INK_COLOR)
                Text("Race wins: ${beast.wins}", style = MaterialTheme.typography.bodySmall, color = INK_COLOR)
            }
        }
    }
}
