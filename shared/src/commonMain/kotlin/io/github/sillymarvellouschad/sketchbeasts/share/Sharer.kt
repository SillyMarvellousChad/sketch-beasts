package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.runtime.Composable

/** Sends a message out of the game, in the way that suits each platform. */
fun interface Sharer {
    /**
     * Shares [message]. Returns a short note for the player, like "Link copied", or null
     * if the platform shows its own share screen instead.
     */
    fun share(message: String): String?
}

/**
 * The [Sharer] for this platform: the share sheet on Android and iOS, and the clipboard
 * on Desktop and the web.
 */
@Composable
expect fun rememberSharer(): Sharer
