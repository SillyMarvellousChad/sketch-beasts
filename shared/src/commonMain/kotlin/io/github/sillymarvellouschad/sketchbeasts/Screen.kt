package io.github.sillymarvellouschad.sketchbeasts

/**
 * The screens of the game.
 *
 * @property pageName what the page is called in the bar at the top, between Back and Home.
 */
internal enum class Screen(
    val pageName: String,
) {
    Title("Sketch Beasts"),
    Draw("Draw a beast"),
    Gallery("My beasts"),
    Learn("Learning to walk"),
    Race("Race"),
    Results("Results"),
    BeastRace("Beast race"),
    BeastRaceResults("Finishing order"),
    Leaderboard("Leaderboard"),
    HowToPlay("How to play"),
    ;

    /** Races and their results are only passed through: going back to one would start the race again. */
    val isPassedThrough: Boolean get() = this == Race || this == Results || this == BeastRace || this == BeastRaceResults
}

/**
 * Which screen the game is on, and the way back to the title: the screens visited to get
 * here, oldest first. Back (the button at the top, the phone's back gesture, or Esc on
 * Desktop) returns to the page the player came from, and Home goes straight to the title.
 *
 * Races and their results are never kept on the way back, because going back to a race
 * would only start it again. So the results go back to learning, and a beast race's
 * finishing order goes back to the beasts. A screen is never on the way back twice: going
 * to one that is there steps back to it, so Back never goes round in circles.
 */
internal data class Navigation(
    val screen: Screen = Screen.Title,
    private val wayBack: List<Screen> = emptyList(),
) {
    /**
     * Whether there's a page to go back to. On the title there isn't, so the platform
     * decides what Back does (on Android, it leaves the app).
     */
    val canGoBack: Boolean get() = wayBack.isNotEmpty()

    fun goTo(next: Screen): Navigation {
        val earlier = wayBack.indexOf(next)
        return when {
            next == screen -> this
            earlier >= 0 -> Navigation(next, wayBack.take(earlier))
            screen.isPassedThrough -> copy(screen = next)
            else -> Navigation(next, wayBack + screen)
        }
    }

    fun back(): Navigation = if (canGoBack) Navigation(wayBack.last(), wayBack.dropLast(1)) else this

    fun home(): Navigation = Navigation()
}
