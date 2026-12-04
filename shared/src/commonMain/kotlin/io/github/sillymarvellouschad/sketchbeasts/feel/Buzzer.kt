package io.github.sillymarvellouschad.sketchbeasts.feel

import androidx.compose.runtime.Composable

/** The kinds of buzz the game makes. Each platform decides exactly how each one feels. */
enum class Buzz {
    /** A short, light tap: the beast hops, or walks further than ever while learning. */
    Tap,

    /** A happy little pattern: the beast finishes a race, or finishes learning. */
    Cheer,
}

/** Makes the device vibrate. */
fun interface Buzzer {
    fun buzz(buzz: Buzz)
}

/**
 * The [Buzzer] for this platform: the vibration motor on Android, the haptic engine on
 * iOS, the browser's vibrate call on the web (phones only), and nothing on Desktop.
 */
@Composable
expect fun rememberBuzzer(): Buzzer
