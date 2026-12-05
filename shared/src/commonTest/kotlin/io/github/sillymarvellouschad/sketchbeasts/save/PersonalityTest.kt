package io.github.sillymarvellouschad.sketchbeasts.save

import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersonalityTest {
    private val box = listOf(stroke(0f to 0f, 100f to 0f, 100f to 100f, 0f to 100f, 0f to 0f))
    private val tall = listOf(stroke(0f to 0f, 50f to 0f, 50f to 120f, 0f to 120f, 0f to 0f))
    private val long = listOf(stroke(0f to 0f, 200f to 0f, 200f to 50f, 0f to 50f, 0f to 0f))
    private val leggy: List<InkStroke> = box + List(5) { leg -> stroke(leg * 20f to 100f, leg * 20f to 140f) }

    private fun walked(metres: Double) = SavedBeast("AAAA", bestDistance = metres * 100)

    @Test
    fun aBeastThatHasWonThreeRacesIsAChampion() {
        assertEquals("Race champion", Personality.titleFor(SavedBeast("AAAA", wins = 3), box))
    }

    @Test
    fun aBeastThatHasFinishedFiveCoursesIsAnExplorer() {
        val beast = SavedBeast("AAAA", bestTimes = (1..5).associateWith { 30.0 })

        assertEquals("Course explorer", Personality.titleFor(beast, box))
    }

    @Test
    fun theTitleSaysWhatShapeTheBeastIs() {
        assertTrue(Personality.titleFor(walked(10.0), tall).startsWith("Tall"))
        assertTrue(Personality.titleFor(walked(10.0), long).startsWith("Long"))
        assertTrue(Personality.titleFor(walked(10.0), leggy).startsWith("Leggy"))
        assertTrue(Personality.titleFor(walked(10.0), box).startsWith("Chunky"))
    }

    @Test
    fun theTitleSaysHowWellTheBeastWalks() {
        assertEquals("Chunky & new", Personality.titleFor(SavedBeast("AAAA"), box))
        assertEquals("Chunky & wobbly", Personality.titleFor(walked(5.0), box))
        assertEquals("Chunky & steady", Personality.titleFor(walked(15.0), box))
        assertEquals("Chunky & speedy", Personality.titleFor(walked(30.0), box))
    }

    @Test
    fun aBeastWhoseDrawingCantBeReadStillGetsATitle() {
        assertEquals("Chunky & new", Personality.titleFor(SavedBeast("AAAA"), shape = null))
    }

    @Test
    fun winsAreCountedSavedAndReadBack() {
        val book =
            BeastBook()
                .with("AAAA")
                .withWin("AAAA")
                .withWin("AAAA")
                .with("BBBB")

        assertEquals(2, book["AAAA"]?.wins)
        assertEquals(0, book["BBBB"]?.wins)
        assertEquals(book, BeastBook.fromText(book.toText()))
    }

    @Test
    fun theFastestCourseIsTheOneWithTheLowestTime() {
        val beast = SavedBeast("AAAA", bestTimes = mapOf(1 to 20.0, 2 to 12.5, 3 to 40.0))

        assertEquals(2 to 12.5, Personality.fastestCourse(beast))
        assertEquals(null, Personality.fastestCourse(SavedBeast("BBBB")))
    }
}
