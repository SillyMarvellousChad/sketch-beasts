package io.github.sillymarvellouschad.sketchbeasts.feel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType

/** On iOS, buzzes come from the haptic engine, using the system's own feelings for each. */
@Composable
actual fun rememberBuzzer(): Buzzer =
    remember {
        Buzzer { buzz ->
            when (buzz) {
                Buzz.Tap -> {
                    UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).impactOccurred()
                }

                Buzz.Cheer -> {
                    UINotificationFeedbackGenerator().notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
                }
            }
        }
    }
