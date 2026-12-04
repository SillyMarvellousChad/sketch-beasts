package io.github.sillymarvellouschad.sketchbeasts.save

import androidx.compose.runtime.Composable

/** Somewhere to keep the beast book between visits. Each platform supplies its own. */
interface Storage {
    /** The text saved last time, or null if nothing has been saved yet. */
    fun read(): String?

    /** Saves [text] in place of whatever was saved before. */
    fun write(text: String)
}

/** This platform's [Storage]. */
@Composable
expect fun rememberStorage(): Storage
