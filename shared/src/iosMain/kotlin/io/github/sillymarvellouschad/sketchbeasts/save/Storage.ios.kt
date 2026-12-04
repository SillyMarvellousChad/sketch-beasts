package io.github.sillymarvellouschad.sketchbeasts.save

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private const val KEY = "beasts"

/** On iOS, the book is kept in the app's user defaults. */
@Composable
actual fun rememberStorage(): Storage =
    remember {
        val defaults = NSUserDefaults.standardUserDefaults
        object : Storage {
            override fun read(): String? = defaults.stringForKey(KEY)

            override fun write(text: String) {
                defaults.setObject(text, forKey = KEY)
            }
        }
    }
