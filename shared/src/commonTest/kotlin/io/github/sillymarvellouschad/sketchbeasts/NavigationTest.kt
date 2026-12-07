package io.github.sillymarvellouschad.sketchbeasts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigationTest {
    private fun walk(vararg screens: Screen): Navigation = screens.fold(Navigation()) { navigation, screen -> navigation.goTo(screen) }

    @Test
    fun theGameStartsOnTheTitleWithNothingToGoBackTo() {
        val start = Navigation()

        assertEquals(Screen.Title, start.screen)
        assertFalse(start.canGoBack)
    }

    @Test
    fun backFromTheTitleStaysOnTheTitle() {
        assertEquals(Screen.Title, Navigation().back().screen)
    }

    @Test
    fun backReturnsToEachPageInTheOrderTheyWereVisited() {
        var navigation = walk(Screen.Draw, Screen.Gallery, Screen.Learn)

        navigation = navigation.back()
        assertEquals(Screen.Gallery, navigation.screen)
        navigation = navigation.back()
        assertEquals(Screen.Draw, navigation.screen)
        navigation = navigation.back()
        assertEquals(Screen.Title, navigation.screen)
        assertFalse(navigation.canGoBack)
    }

    @Test
    fun theStarterBeastGoesBackToTheTitleRatherThanTheDrawing() {
        assertEquals(Screen.Title, walk(Screen.Learn).back().screen)
    }

    @Test
    fun theResultsGoBackToLearningRatherThanStartingTheRaceAgain() {
        val results = walk(Screen.Draw, Screen.Learn, Screen.Race, Screen.Results)

        assertEquals(Screen.Learn, results.back().screen)
    }

    @Test
    fun racingAgainAndAgainStillGoesBackToLearning() {
        val racing = walk(Screen.Draw, Screen.Learn, Screen.Race, Screen.Results, Screen.Race, Screen.Results, Screen.Race)

        val back = racing.back()
        assertEquals(Screen.Learn, back.screen)
        assertEquals(Screen.Draw, back.back().screen)
    }

    @Test
    fun aBeastRaceAndItsFinishingOrderGoBackToTheBeasts() {
        assertEquals(Screen.Gallery, walk(Screen.Gallery, Screen.BeastRace).back().screen)
        assertEquals(Screen.Gallery, walk(Screen.Gallery, Screen.BeastRace, Screen.BeastRaceResults).back().screen)
    }

    @Test
    fun homeGoesToTheTitleAndForgetsTheWayThere() {
        val home = walk(Screen.Draw, Screen.Learn, Screen.Race).home()

        assertEquals(Screen.Title, home.screen)
        assertFalse(home.canGoBack)
    }

    @Test
    fun goingToAPageAlreadyOnTheWayBackStepsBackToItSoBackNeverGoesRoundInCircles() {
        val navigation = walk(Screen.HowToPlay, Screen.Draw, Screen.Gallery).goTo(Screen.HowToPlay)

        assertEquals(Screen.HowToPlay, navigation.screen)
        assertEquals(Screen.Title, navigation.back().screen)
    }

    @Test
    fun goingToThePageYouAreOnChangesNothing() {
        val drawing = walk(Screen.Draw)

        assertEquals(drawing, drawing.goTo(Screen.Draw))
        assertTrue(drawing.canGoBack)
    }
}
