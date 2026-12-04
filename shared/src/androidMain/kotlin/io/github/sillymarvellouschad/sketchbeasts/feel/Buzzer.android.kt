package io.github.sillymarvellouschad.sketchbeasts.feel

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Vibration timings in milliseconds: wait, buzz, wait, buzz… */
private val TAP = longArrayOf(0, 25)
private val CHEER = longArrayOf(0, 50, 70, 50, 70, 120)

/** Don't repeat the pattern. */
private const val NO_REPEAT = -1

/** On Android, buzzes come from the vibration motor. */
@Composable
actual fun rememberBuzzer(): Buzzer {
    val context = LocalContext.current
    return remember(context) {
        val vibrator = vibratorOf(context)
        Buzzer { buzz ->
            val timings =
                when (buzz) {
                    Buzz.Tap -> TAP
                    Buzz.Cheer -> CHEER
                }
            if (vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, NO_REPEAT))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(timings, NO_REPEAT)
                }
            }
        }
    }
}

private fun vibratorOf(context: Context): Vibrator =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
