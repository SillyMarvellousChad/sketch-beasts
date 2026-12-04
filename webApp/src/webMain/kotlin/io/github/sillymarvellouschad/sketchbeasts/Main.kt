package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        App(startCode = beastInPageAddress())
    }
}

/** The beast in the page's address, as in `?beast=CODE`, or null if there isn't one. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun beastInPageAddress(): String? = js("new URLSearchParams(window.location.search).get('beast')")
