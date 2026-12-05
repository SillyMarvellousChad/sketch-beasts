package io.github.sillymarvellouschad.sketchbeasts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScreenTest {
    @Test
    fun thereIsNothingBeforeTheTitle() {
        assertNull(Screen.Title.back(beforeGallery = Screen.Title))
    }

    @Test
    fun theDrawingGoesBackToTheTitle() {
        assertEquals(Screen.Title, Screen.Draw.back(beforeGallery = Screen.Title))
    }

    @Test
    fun theGalleryGoesBackToWhereverItWasOpenedFrom() {
        assertEquals(Screen.Title, Screen.Gallery.back(beforeGallery = Screen.Title))
        assertEquals(Screen.Draw, Screen.Gallery.back(beforeGallery = Screen.Draw))
    }

    @Test
    fun learningGoesBackToTheDrawing() {
        assertEquals(Screen.Draw, Screen.Learn.back(beforeGallery = Screen.Title))
    }

    @Test
    fun aRaceGoesBackToLearning() {
        assertEquals(Screen.Learn, Screen.Race.back(beforeGallery = Screen.Title))
    }

    @Test
    fun theResultsGoBackToLearningRatherThanStartingTheRaceAgain() {
        assertEquals(Screen.Learn, Screen.Results.back(beforeGallery = Screen.Title))
    }

    @Test
    fun aBeastRaceGoesBackToTheBeasts() {
        assertEquals(Screen.Gallery, Screen.BeastRace.back(beforeGallery = Screen.Title))
    }

    @Test
    fun aBeastRacesFinishingOrderGoesBackToTheBeastsRatherThanRacingAgain() {
        assertEquals(Screen.Gallery, Screen.BeastRaceResults.back(beforeGallery = Screen.Title))
    }

    @Test
    fun theLeaderboardGoesBackToTheTitle() {
        assertEquals(Screen.Title, Screen.Leaderboard.back(beforeGallery = Screen.Draw))
    }

    @Test
    fun howToPlayGoesBackToTheTitle() {
        assertEquals(Screen.Title, Screen.HowToPlay.back(beforeGallery = Screen.Draw))
    }
}
