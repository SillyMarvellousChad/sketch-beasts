package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/** How long the button shows a note like "Link copied" before saying "Share" again. */
private val NOTE_TIME = 2.5.seconds

/**
 * A button that shares the text from [message] with this platform's [Sharer]. If the
 * platform has no share screen of its own, the button shows what happened for a moment.
 */
@Composable
fun ShareButton(
    message: () -> String,
    modifier: Modifier = Modifier,
) {
    val sharer = rememberSharer()
    var note by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(note) {
        if (note != null) {
            delay(NOTE_TIME)
            note = null
        }
    }
    RoleButton(onClick = { note = sharer.share(message()) }, role = ButtonRole.Info, modifier = modifier) {
        Text(note ?: "Share")
    }
}

/** The message sent with a beast: a [boast] and a link that opens the beast. */
fun shareMessage(
    boast: String,
    creatureCode: String,
): String = "$boast ${CreatureCode.link(creatureCode)}"
