package io.github.sillymarvellouschad.sketchbeasts.share

import android.app.Activity
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** On Android, sharing opens the system share sheet, so the player can pick any app. */
@Composable
actual fun rememberSharer(): Sharer {
    val context = LocalContext.current
    return remember(context) {
        Sharer { message ->
            val send =
                Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, message)
            val chooser = Intent.createChooser(send, null)
            // Starting a screen from outside an activity needs a task of its own.
            if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            null
        }
    }
}
