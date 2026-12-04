package io.github.sillymarvellouschad.sketchbeasts.save

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BeastBookTest {
    private fun codes(book: BeastBook) = book.beasts.map { it.code }

    @Test
    fun aNewBeastGoesFirst() {
        val book = BeastBook().with("AAAA").with("BBBB")

        assertEquals(listOf("BBBB", "AAAA"), codes(book))
    }

    @Test
    fun aBeastMadeAgainMovesToTheFrontWithoutCopying() {
        val book =
            BeastBook()
                .with("AAAA")
                .withDistance("AAAA", 500.0)
                .with("BBBB")
                .with("AAAA")

        assertEquals(listOf("AAAA", "BBBB"), codes(book))
        assertEquals(500.0, book["AAAA"]?.bestDistance, "Making it again shouldn't forget its records")
    }

    @Test
    fun theLongestWalkIsKept() {
        val book =
            BeastBook()
                .with("AAAA")
                .withDistance("AAAA", 500.0)
                .withDistance("AAAA", 300.0)

        assertEquals(500.0, book["AAAA"]?.bestDistance)
        assertEquals(700.0, book.withDistance("AAAA", 700.0)["AAAA"]?.bestDistance)
    }

    @Test
    fun theFastestTimeOnEachCourseIsKept() {
        val book =
            BeastBook()
                .with("AAAA")
                .withTime("AAAA", course = 1, seconds = 30.0)
                .withTime("AAAA", course = 1, seconds = 25.0)
                .withTime("AAAA", course = 1, seconds = 28.0)
                .withTime("AAAA", course = 2, seconds = 40.0)

        assertEquals(mapOf(1 to 25.0, 2 to 40.0), book["AAAA"]?.bestTimes)
    }

    @Test
    fun recordsOnlyChangeTheirOwnBeast() {
        val book =
            BeastBook()
                .with("AAAA")
                .with("BBBB")
                .withDistance("AAAA", 500.0)
                .withTime("AAAA", course = 1, seconds = 30.0)

        assertNull(book["BBBB"]?.bestDistance)
        assertEquals(emptyMap(), book["BBBB"]?.bestTimes)
    }

    @Test
    fun recordsForABeastThatIsNotKeptAreIgnored() {
        val book = BeastBook().withDistance("AAAA", 500.0).withTime("AAAA", course = 1, seconds = 30.0)

        assertEquals(emptyList(), book.beasts)
    }

    @Test
    fun aForgottenBeastIsGone() {
        val book = BeastBook().with("AAAA").with("BBBB").without("AAAA")

        assertEquals(listOf("BBBB"), codes(book))
    }

    @Test
    fun theOldestBeastIsLetGoWhenTheBookIsFull() {
        var book = BeastBook()
        repeat(BeastBook.MAX_BEASTS + 1) { book = book.with("BEAST$it") }

        assertEquals(BeastBook.MAX_BEASTS, book.beasts.size)
        assertEquals("BEAST${BeastBook.MAX_BEASTS}", book.beasts.first().code)
        assertNull(book["BEAST0"], "The oldest beast should have gone")
    }

    @Test
    fun aBookWrittenAsTextReadsBackTheSame() {
        val book =
            BeastBook()
                .with("AQUAAMgW3psWhQAAAiyFC_QCsZDT_w")
                .withDistance("AQUAAMgW3psWhQAAAiyFC_QCsZDT_w", 1880.25)
                .withTime("AQUAAMgW3psWhQAAAiyFC_QCsZDT_w", course = 1, seconds = 26.4)
                .withTime("AQUAAMgW3psWhQAAAiyFC_QCsZDT_w", course = 3, seconds = 41.125)
                .with("AQIABQoU-w")

        assertEquals(book, BeastBook.fromText(book.toText()))
    }

    @Test
    fun savedTextFromEarlierStillReads() {
        val text =
            """
            sketch-beasts 1
            AQIABQoU-w;;
            AQUAAMgW3psWhQAAAiyFC_QCsZDT_w;1880.25;1=26.4,3=41.125
            """.trimIndent()

        val book = BeastBook.fromText(text)

        assertEquals(listOf("AQIABQoU-w", "AQUAAMgW3psWhQAAAiyFC_QCsZDT_w"), codes(book))
        assertNull(book["AQIABQoU-w"]?.bestDistance)
        assertEquals(1880.25, book["AQUAAMgW3psWhQAAAiyFC_QCsZDT_w"]?.bestDistance)
        assertEquals(mapOf(1 to 26.4, 3 to 41.125), book["AQUAAMgW3psWhQAAAiyFC_QCsZDT_w"]?.bestTimes)
    }

    @Test
    fun nothingSavedMeansAnEmptyBook() {
        assertEquals(BeastBook(), BeastBook.fromText(null))
        assertEquals(BeastBook(), BeastBook.fromText(""))
        assertEquals(BeastBook(), BeastBook.fromText("not a beast book at all"))
    }

    @Test
    fun brokenLinesAreSkippedAndTheRestIsKept() {
        val text =
            """
            sketch-beasts 1
            AQIABQoU-w;;
            this line is broken
            AAAA;lots;
            BBBB;12.5;1=oops
            DDDD;;;
            EEEE;;1=2=3
            CCCC;;
            """.trimIndent()

        val book = BeastBook.fromText(text)

        assertEquals(listOf("AQIABQoU-w", "CCCC"), codes(book))
    }
}
