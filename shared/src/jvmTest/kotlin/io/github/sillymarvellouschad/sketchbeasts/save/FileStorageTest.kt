package io.github.sillymarvellouschad.sketchbeasts.save

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FileStorageTest {
    private val folder: File = Files.createTempDirectory("sketch-beasts-test").toFile()
    private val file = File(folder, "inner/beasts.txt")

    @AfterTest
    fun tidyUp() {
        folder.deleteRecursively()
    }

    @Test
    fun nothingIsReadBeforeAnythingIsSaved() {
        assertNull(FileStorage(file).read())
    }

    @Test
    fun whatIsWrittenIsReadBackEvenByANewStorage() {
        FileStorage(file).write("sketch-beasts 1\nAAAA;;\n")

        assertEquals("sketch-beasts 1\nAAAA;;\n", FileStorage(file).read())
    }

    @Test
    fun writingAgainReplacesTheOldTextAndLeavesNoSpareFile() {
        val storage = FileStorage(file)
        storage.write("first")
        storage.write("second")

        assertEquals("second", storage.read())
        assertFalse(File(file.parentFile, "beasts.txt.new").exists(), "The new file should have been swapped in")
    }
}
