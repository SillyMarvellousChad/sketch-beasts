package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPicture
import io.github.sillymarvellouschad.sketchbeasts.title.TitleBeast
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR

/** How faint the doodle is, so it stays a doodle. */
private const val DOODLE_ALPHA = 0.6f

/** A tiny doodle of the title bug cheering, for the empty space on a results screen. It's only decoration. */
@Composable
internal fun CheerDoodle(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.alpha(DOODLE_ALPHA).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BeastPicture(TitleBeast.CODE, Modifier.size(48.dp))
        Text("Hooray!", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic, color = INK_COLOR)
    }
}
