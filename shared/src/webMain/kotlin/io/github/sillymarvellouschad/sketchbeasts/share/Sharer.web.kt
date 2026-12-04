package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * In a browser, sharing copies the message, so the player can paste it anywhere. If the
 * browser won't allow that, the message is shown in a box for the player to copy.
 */
@Composable
actual fun rememberSharer(): Sharer =
    remember {
        Sharer { message ->
            copyToClipboard(message)
            "Link copied"
        }
    }

@OptIn(ExperimentalWasmJsInterop::class)
private fun copyToClipboard(text: String): Unit =
    js(
        """{
        var showInstead = function () { window.prompt('Copy this and send it to a friend:', text); };
        try { navigator.clipboard.writeText(text).catch(showInstead); } catch (e) { showInstead(); }
    }""",
    )
