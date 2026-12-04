package io.github.sillymarvellouschad.sketchbeasts.save

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** On Desktop, the book is a text file in a folder called `.sketch-beasts` in your home folder. */
@Composable
actual fun rememberStorage(): Storage = remember { FileStorage(File(System.getProperty("user.home"), ".sketch-beasts/beasts.txt")) }

internal class FileStorage(
    private val file: File,
) : Storage {
    override fun read(): String? = runCatching { file.readText() }.getOrNull()

    /** Writes a new file and then swaps it in, so a crash halfway can't spoil the old one. */
    override fun write(text: String) {
        runCatching {
            file.parentFile.mkdirs()
            val newFile = File(file.parentFile, "${file.name}.new")
            newFile.writeText(text)
            Files.move(newFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        }
    }
}
