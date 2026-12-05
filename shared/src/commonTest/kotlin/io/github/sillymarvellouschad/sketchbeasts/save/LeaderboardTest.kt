package io.github.sillymarvellouschad.sketchbeasts.save

import kotlin.test.Test
import kotlin.test.assertEquals

class LeaderboardTest {
    private val book =
        BeastBook()
            .with("AAAA")
            .withDistance("AAAA", 1200.0)
            .withTime("AAAA", course = 1, seconds = 20.0)
            .withName("AAAA", "Zoom")
            .with("BBBB")
            .withDistance("BBBB", 3000.0)
            .withTime("BBBB", course = 1, seconds = 15.0)
            .withTime("BBBB", course = 3, seconds = 40.0)
            .with("CCCC")
            .withDistance("CCCC", 1200.0)
            .with("DDDD")

    @Test
    fun theFurthestWalkerComesFirst() {
        val standings = Leaderboard.furthestWalkers(book)

        assertEquals(listOf("BBBB", "CCCC", "AAAA"), standings.map { it.code }, "A tie lists the newer beast first, as in My beasts")
        assertEquals(listOf(3000.0, 1200.0, 1200.0), standings.map { it.score })
    }

    @Test
    fun beastsThatHaventWalkedAreLeftOut() {
        assertEquals(false, Leaderboard.furthestWalkers(book).any { it.code == "DDDD" })
    }

    @Test
    fun beastsThatWalkedJustAsFarShareAPlace() {
        assertEquals(listOf(1, 2, 2), Leaderboard.furthestWalkers(book).map { it.place })
    }

    @Test
    fun theFastestOnACourseComesFirstAndOnlyFinishersAreListed() {
        val standings = Leaderboard.fastestOn(book, course = 1)

        assertEquals(listOf("BBBB", "AAAA"), standings.map { it.code })
        assertEquals(listOf(15.0, 20.0), standings.map { it.score })
        assertEquals(listOf(1, 2), standings.map { it.place })
    }

    @Test
    fun coursesThatSomeoneFinishedAreListedInOrder() {
        assertEquals(listOf(1, 3), Leaderboard.coursesRaced(book))
    }

    @Test
    fun standingsUseTheBeastsNames() {
        val names = Leaderboard.furthestWalkers(book).associate { it.code to it.name }

        assertEquals("Zoom", names["AAAA"])
        assertEquals(BeastNames.defaultFor("BBBB"), names["BBBB"])
    }

    @Test
    fun onlyTheTopTenAreListed() {
        var big = BeastBook()
        repeat(15) { big = big.with("B$it").withDistance("B$it", 100.0 + it) }

        val standings = Leaderboard.furthestWalkers(big)

        assertEquals(Leaderboard.TOP, standings.size)
        assertEquals("B14", standings.first().code)
    }
}
