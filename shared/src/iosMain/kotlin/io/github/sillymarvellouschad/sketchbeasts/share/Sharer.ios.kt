package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.popoverPresentationController

/** On iOS, sharing opens the system share sheet, so the player can pick any app. */
@Composable
actual fun rememberSharer(): Sharer {
    val screen = LocalUIViewController.current
    return remember(screen) {
        Sharer { message ->
            val sheet = UIActivityViewController(activityItems = listOf(message), applicationActivities = null)
            // On an iPad the sheet pops out of something on screen, so say what.
            sheet.popoverPresentationController?.sourceView = screen.view
            screen.presentViewController(sheet, animated = true, completion = null)
            null
        }
    }
}
