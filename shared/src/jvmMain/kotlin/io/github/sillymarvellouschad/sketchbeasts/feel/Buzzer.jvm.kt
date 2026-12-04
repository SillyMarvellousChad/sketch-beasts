package io.github.sillymarvellouschad.sketchbeasts.feel

import androidx.compose.runtime.Composable

/** Computers don't vibrate, so on Desktop a buzz does nothing. */
@Composable
actual fun rememberBuzzer(): Buzzer = Buzzer { }
