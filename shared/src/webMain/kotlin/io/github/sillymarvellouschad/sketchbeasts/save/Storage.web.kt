package io.github.sillymarvellouschad.sketchbeasts.save

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** In a browser, the book is kept in the page's local storage. Private windows may forget it. */
@Composable
actual fun rememberStorage(): Storage =
    remember {
        object : Storage {
            override fun read(): String? = readSaved()

            override fun write(text: String) = writeSaved(text)
        }
    }

@OptIn(ExperimentalWasmJsInterop::class)
private fun readSaved(): String? =
    js("(function () { try { return localStorage.getItem('sketch-beasts.beasts'); } catch (e) { return null; } })()")

@OptIn(ExperimentalWasmJsInterop::class)
private fun writeSaved(text: String): Unit =
    js("(function () { try { localStorage.setItem('sketch-beasts.beasts', text); } catch (e) { } })()")
