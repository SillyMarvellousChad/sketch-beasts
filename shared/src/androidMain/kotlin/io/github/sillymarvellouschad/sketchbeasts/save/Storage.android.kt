package io.github.sillymarvellouschad.sketchbeasts.save

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val FILE_NAME = "sketch-beasts"
private const val KEY = "beasts"

/** On Android, the book is kept in the app's private settings (SharedPreferences). */
@Composable
actual fun rememberStorage(): Storage {
    val context = LocalContext.current
    return remember(context) {
        val settings = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        object : Storage {
            override fun read(): String? = settings.getString(KEY, null)

            override fun write(text: String) {
                settings.edit().putString(KEY, text).apply()
            }
        }
    }
}
