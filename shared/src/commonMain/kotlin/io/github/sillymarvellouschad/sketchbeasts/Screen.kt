package io.github.sillymarvellouschad.sketchbeasts

/** The screens of the game. */
internal enum class Screen { Title, Draw, Gallery, Learn, Race, Results, BeastRace, BeastRaceResults, Leaderboard, HowToPlay }

/**
 * Where Back goes from this screen: the phone's back gesture, the Back buttons on screen,
 * or Esc on Desktop. Null means there's nowhere to go back to, so the platform decides
 * (on Android, that means leaving the app).
 *
 * The results go back to learning rather than to the race, and a beast race's finishing
 * order goes back to the beasts, because going back to a race would only start it again.
 *
 * @param beforeGallery the screen the gallery was opened from.
 */
internal fun Screen.back(beforeGallery: Screen): Screen? =
    when (this) {
        Screen.Title -> null
        Screen.Draw -> Screen.Title
        Screen.Gallery -> beforeGallery
        Screen.Learn -> Screen.Draw
        Screen.Race -> Screen.Learn
        Screen.Results -> Screen.Learn
        Screen.BeastRace, Screen.BeastRaceResults -> Screen.Gallery
        Screen.Leaderboard -> Screen.Title
        Screen.HowToPlay -> Screen.Title
    }
