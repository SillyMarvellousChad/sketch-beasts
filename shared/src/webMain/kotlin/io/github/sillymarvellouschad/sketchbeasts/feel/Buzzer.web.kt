package io.github.sillymarvellouschad.sketchbeasts.feel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** In a browser, buzzes use the vibrate call, which works on Android phones. Elsewhere nothing happens. */
@Composable
actual fun rememberBuzzer(): Buzzer =
    remember {
        Buzzer { buzz ->
            when (buzz) {
                Buzz.Tap -> vibrate("[25]")
                Buzz.Cheer -> vibrate("[50, 70, 50, 70, 120]")
            }
        }
    }

/** Vibrates with [timings], a JSON list of milliseconds: buzz, wait, buzz… */
@OptIn(ExperimentalWasmJsInterop::class)
private fun vibrate(timings: String): Unit = js("{ if (navigator.vibrate) navigator.vibrate(JSON.parse(timings)); }")
