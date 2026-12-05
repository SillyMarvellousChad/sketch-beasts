package io.github.sillymarvellouschad.sketchbeasts.save

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BeastNamesTest {
    private val dogCode = "AQUnKsQqxGsnaycqDf8d-yvvNt46zjbCK74dwg7OBN4A7wT7Dv8dAjtrNK0CXGtZrQKWa5qtArdrvq0CJzAACQ"

    @Test
    fun aBeastAlwaysGetsTheSameNameOnEveryDevice() {
        // Recorded once. Every platform must agree, so a friend's copy has the same name.
        assertEquals(EXPECTED_DOG_NAME, BeastNames.defaultFor(dogCode))
        assertEquals(BeastNames.defaultFor(dogCode), BeastNames.defaultFor(dogCode))
    }

    @Test
    fun differentBeastsUsuallyGetDifferentNames() {
        val names = (1..20).map { BeastNames.defaultFor("CODE$it") }.toSet()

        assertTrue(names.size >= 15, "Only ${names.size} different names for 20 beasts")
    }

    @Test
    fun aDefaultNameIsTwoWords() {
        assertEquals(2, BeastNames.defaultFor(dogCode).split(" ").size)
    }

    @Test
    fun aBeastWithoutItsOwnNameUsesItsDefault() {
        val beast = SavedBeast("AAAA")

        assertEquals(BeastNames.defaultFor("AAAA"), beast.displayName)
    }

    @Test
    fun aBeastCanBeNamedAndRenamed() {
        val book = BeastBook().with("AAAA").withName("AAAA", "Sir Wobbles")

        assertEquals("Sir Wobbles", book["AAAA"]?.displayName)
        assertEquals("Zoom", book.withName("AAAA", "Zoom")["AAAA"]?.displayName)
    }

    @Test
    fun aBlankNameGoesBackToTheDefault() {
        val book = BeastBook().with("AAAA").withName("AAAA", "Sir Wobbles").withName("AAAA", "   ")

        assertNull(book["AAAA"]?.name)
        assertEquals(BeastNames.defaultFor("AAAA"), book["AAAA"]?.displayName)
    }

    @Test
    fun namesAreTidiedSoTheyCantBreakTheSavedText() {
        val book = BeastBook().with("AAAA").withName("AAAA", "  Sir;Wob\nbles  ")

        assertEquals("Sir Wob bles", book["AAAA"]?.name)
        assertEquals(book, BeastBook.fromText(book.toText()))
    }

    @Test
    fun namesAreKeptShort() {
        val book = BeastBook().with("AAAA").withName("AAAA", "A".repeat(40))

        assertEquals(BeastNames.LONGEST, book["AAAA"]?.name?.length)
    }

    @Test
    fun namesAreSavedAndReadBack() {
        val book = BeastBook().with("AAAA").withName("AAAA", "Sir Wobbles").with("BBBB")

        val readBack = BeastBook.fromText(book.toText())

        assertEquals("Sir Wobbles", readBack["AAAA"]?.name)
        assertNull(readBack["BBBB"]?.name)
    }

    @Test
    fun linesSavedBeforeNamesStillRead() {
        val book = BeastBook.fromText("sketch-beasts 1\nAAAA;12.5;;\n")

        assertEquals(12.5, book["AAAA"]?.bestDistance)
        assertNull(book["AAAA"]?.name)
    }

    private companion object {
        const val EXPECTED_DOG_NAME = "Sneaky Bagel"
    }
}
