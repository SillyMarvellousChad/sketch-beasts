package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/** On Desktop, sharing copies the message, so the player can paste it into any app. */
@Composable
actual fun rememberSharer(): Sharer =
    remember {
        Sharer { message ->
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(message), null)
            "Link copied"
        }
    }
