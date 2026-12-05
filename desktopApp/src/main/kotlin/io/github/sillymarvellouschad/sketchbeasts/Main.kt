package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.jetbrains.skia.Image

fun main() =
    application {
        val icon = remember { appIcon() }
        Window(
            onCloseRequest = ::exitApplication,
            title = "Sketch Beasts",
            icon = icon,
        ) {
            App()
        }
    }

/** The game's icon, a beast with googly eyes, for the window's corner and the taskbar. */
private fun appIcon(): BitmapPainter? =
    object {}.javaClass.getResourceAsStream("/icon.png")?.use { stream ->
        BitmapPainter(Image.makeFromEncoded(stream.readBytes()).toComposeImageBitmap())
    }
