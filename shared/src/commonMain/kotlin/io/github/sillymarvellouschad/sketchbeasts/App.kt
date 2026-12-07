package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.draw.DrawScreen
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import io.github.sillymarvellouschad.sketchbeasts.gallery.GalleryScreen
import io.github.sillymarvellouschad.sketchbeasts.gallery.LeaderboardScreen
import io.github.sillymarvellouschad.sketchbeasts.learning.Attempt
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.play.BeastRaceResultsScreen
import io.github.sillymarvellouschad.sketchbeasts.play.BeastRaceScreen
import io.github.sillymarvellouschad.sketchbeasts.play.LearnScreen
import io.github.sillymarvellouschad.sketchbeasts.play.RaceScreen
import io.github.sillymarvellouschad.sketchbeasts.play.ResultsScreen
import io.github.sillymarvellouschad.sketchbeasts.race.COURSE_COUNT
import io.github.sillymarvellouschad.sketchbeasts.race.RaceOutcome
import io.github.sillymarvellouschad.sketchbeasts.race.Racer
import io.github.sillymarvellouschad.sketchbeasts.race.places
import io.github.sillymarvellouschad.sketchbeasts.save.BeastBook
import io.github.sillymarvellouschad.sketchbeasts.save.BeastNames
import io.github.sillymarvellouschad.sketchbeasts.save.Storage
import io.github.sillymarvellouschad.sketchbeasts.save.rememberStorage
import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode
import io.github.sillymarvellouschad.sketchbeasts.title.HowToPlayScreen
import io.github.sillymarvellouschad.sketchbeasts.title.STARTER_BEAST_CODE
import io.github.sillymarvellouschad.sketchbeasts.title.TitleScreen
import io.github.sillymarvellouschad.sketchbeasts.ui.NavBar
import io.github.sillymarvellouschad.sketchbeasts.ui.SketchBeastsTheme

/** Every drawing learns from the same seed, so the same drawing learns the same way anywhere. */
private const val LEARNING_SEED = 2026L

/** How far from the top-left corner of the paper a loaded drawing is shown, in dp. */
private const val LOADED_DRAWING_MARGIN = 32f

/**
 * The whole game. Each platform's launcher shows this.
 *
 * @param startCode a creature code (or text with one in it) to load straight away, such
 *   as the `?beast=` part of a web demo link.
 */
@Composable
fun App(
    modifier: Modifier = Modifier,
    startCode: String? = null,
) {
    SketchBeastsTheme {
        val storage = rememberStorage()
        val game = remember(storage) { Game(storage) }
        val density = LocalDensity.current.density

        LaunchedEffect(startCode) {
            startCode?.let { CreatureCode.findIn(it) }?.let { game.load(it, density) }
        }

        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .safeContentPadding(),
        ) {
            if (game.screen != Screen.Title) {
                NavBar(pageName = game.screen.pageName, onBack = game::back, onHome = game::home)
            }
            CurrentScreen(game = game, density = density, modifier = Modifier.weight(1f))
        }
        SystemBack(enabled = game.canGoBack, onBack = game::back)
    }
}

/** Shows a race between the player's beasts, or how it ended. */
@Composable
private fun BeastRaceScreens(
    game: Game,
    modifier: Modifier = Modifier,
) {
    val outcomes = game.beastRaceOutcomes
    if (game.screen == Screen.BeastRaceResults && outcomes.size == game.racers.size) {
        BeastRaceResultsScreen(
            racers = game.racers,
            outcomes = outcomes,
            onRaceAgain = { game.goTo(Screen.BeastRace) },
            onNextCourse = game::nextBeastRaceCourse,
            modifier = modifier,
        )
    } else {
        BeastRaceScreen(
            racers = game.racers,
            courseNumber = game.beastRaceCourse,
            onRaceOver = game::beastRaceOver,
            modifier = modifier,
        )
    }
}

/**
 * Lets the platform's own way of going back step back a screen: the back gesture or
 * button on Android, the swipe from the edge on iOS, and Esc on Desktop.
 */
@Composable
private fun SystemBack(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // Every platform provides somewhere to send back events, but if one ever doesn't,
    // the game should just go without rather than crash.
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(state = state, isBackEnabled = enabled, onBackCompleted = onBack)
}

/** Shows whichever screen the game is on. */
@Composable
private fun CurrentScreen(
    game: Game,
    density: Float,
    modifier: Modifier = Modifier,
) {
    val trainer = game.trainer
    val raceGait = game.raceGait
    val outcome = game.outcome
    when {
        game.screen == Screen.Learn && trainer != null -> {
            LearnScreen(
                trainer = trainer,
                creatureCode = game.creatureCode,
                beastName = game.beastName,
                onNewBest = game::recordBest,
                onRace = game::race,
                modifier = modifier,
                showTips = game.isNewPlayer,
            )
        }

        game.screen == Screen.Race && raceGait != null -> {
            RaceScreen(
                strokes = game.creatureShape,
                gait = raceGait,
                courseNumber = game.courseNumber,
                onRaceOver = game::raceOver,
                modifier = modifier,
                showTips = game.isNewPlayer,
            )
        }

        game.screen == Screen.Results && outcome != null -> {
            ResultsScreen(
                outcome = outcome,
                previousBest = game.previousBest,
                creatureCode = game.creatureCode,
                beastName = game.beastName,
                onRaceAgain = { game.goTo(Screen.Race) },
                onNextCourse = game::nextCourse,
                onLearn = { game.goTo(Screen.Learn) },
                modifier = modifier,
                beast = game.book[game.creatureCode],
            )
        }

        else -> {
            MenuScreen(game, density, modifier)
        }
    }
}

/** Shows the title, the drawing paper or the gallery. */
@Composable
private fun MenuScreen(
    game: Game,
    density: Float,
    modifier: Modifier = Modifier,
) {
    when (game.screen) {
        Screen.Title -> {
            TitleScreen(
                onDraw = { game.goTo(Screen.Draw) },
                onStarter = { game.load(STARTER_BEAST_CODE, density) },
                onBeasts = { game.goTo(Screen.Gallery) },
                onLeaderboard = { game.goTo(Screen.Leaderboard) },
                onHowToPlay = { game.goTo(Screen.HowToPlay) },
                modifier = modifier,
                newPlayer = game.book.beasts.isEmpty(),
            )
        }

        Screen.HowToPlay -> {
            HowToPlayScreen(onDraw = { game.goTo(Screen.Draw) }, modifier = modifier)
        }

        Screen.Leaderboard -> {
            LeaderboardScreen(book = game.book, modifier = modifier)
        }

        Screen.Gallery -> {
            GalleryScreen(
                beasts = game.book.beasts,
                onPick = { code -> game.load(code, density) },
                onForget = game::forget,
                onRename = game::rename,
                onLoad = { code -> game.load(code, density) },
                onRace = game::startBeastRace,
                modifier = modifier,
            )
        }

        Screen.BeastRace, Screen.BeastRaceResults -> {
            BeastRaceScreens(game, modifier)
        }

        else -> {
            DrawScreen(
                strokes = game.strokes,
                onGo = game::go,
                onBeasts = { game.goTo(Screen.Gallery) },
                modifier = modifier,
            )
        }
    }
}

/**
 * Everything the game remembers while it runs, and the moves between screens. Every beast
 * that starts learning is kept in the [book], with its records, and the book is saved in
 * [storage] whenever it changes.
 */
@Suppress("TooManyFunctions") // It's the one place that moves between screens, so every move lives here.
private class Game(
    private val storage: Storage,
) {
    /** Which screen the game is on, and the way back from it. */
    private var navigation by mutableStateOf(Navigation())

    val screen: Screen get() = navigation.screen

    /** Whether there's a page to go back to from this one. */
    val canGoBack: Boolean get() = navigation.canGoBack

    fun goTo(next: Screen) {
        navigation = navigation.goTo(next)
    }

    /** Steps back to the page the player came from, if there is one. */
    fun back() {
        navigation = navigation.back()
    }

    /** Goes straight to the title. */
    fun home() {
        navigation = navigation.home()
    }

    /** The drawing on the paper. */
    val strokes = mutableStateListOf<InkStroke>()

    /** The beast's code. The beast is always built from it, so a friend's copy is exactly the same. */
    var creatureCode by mutableStateOf("")
        private set

    /** The beast's drawing, unpacked from [creatureCode]. */
    var creatureShape by mutableStateOf(emptyList<InkStroke>())
        private set

    /** What the beast has learned so far. It lives here so it survives a race. */
    var trainer by mutableStateOf<GaitTrainer?>(null)
        private set

    var raceGait by mutableStateOf<Gait?>(null)
        private set
    var courseNumber by mutableIntStateOf(1)

    /** How the last race went, and the beast's best time on that course before it. */
    var outcome by mutableStateOf<RaceOutcome?>(null)
        private set
    var previousBest by mutableStateOf<Double?>(null)
        private set

    /** Every beast kept so far, with its records. */
    var book by mutableStateOf(BeastBook.fromText(storage.read()))
        private set

    /** A drawing loaded from a code, and that code. */
    private var loaded: Pair<List<InkStroke>, String>? = null

    /** Starts learning with the drawing on the paper. A loaded drawing that wasn't changed keeps its code. */
    fun go() {
        val unchanged = loaded?.takeIf { (drawing, _) -> drawing == strokes.toList() }
        startLearning(unchanged?.second ?: CreatureCode.encode(strokes))
    }

    /** Puts the beast with [code] on the paper and starts it learning. */
    fun load(
        code: String,
        density: Float,
    ) {
        val shape = CreatureCode.decode(code) ?: return
        strokes.clear()
        strokes.addAll(shape.onPaper(density))
        loaded = strokes.toList() to code
        startLearning(code)
    }

    fun race(gait: Gait) {
        raceGait = gait
        goTo(Screen.Race)
    }

    /** Keeps the beast's furthest walk, and how it did it, so it can race other beasts later. */
    fun recordBest(attempt: Attempt) = changeBook { it.withDistance(creatureCode, attempt.distance, attempt.gait) }

    /** Remembers how a race went, keeps a finishing time, and shows the results. */
    fun raceOver(result: RaceOutcome) {
        previousBest = book[creatureCode]?.bestTimes?.get(result.course)
        result.finishSeconds?.let { seconds -> changeBook { it.withTime(creatureCode, result.course, seconds) } }
        outcome = result
        goTo(Screen.Results)
    }

    fun nextCourse() {
        courseNumber = courseNumber % COURSE_COUNT + 1
        goTo(Screen.Race)
    }

    fun forget(code: String) = changeBook { it.without(code) }

    fun rename(
        code: String,
        name: String,
    ) = changeBook { it.withName(code, name) }

    /** Whether the player is on their first beast, so the screens explain what's happening. */
    val isNewPlayer: Boolean get() = book.beasts.size <= 1

    /** What the beast on the go is called. */
    val beastName: String get() = book[creatureCode]?.displayName ?: BeastNames.defaultFor(creatureCode)

    /** The beasts in the beast race, in the order they were picked, and how they did last time. */
    var racers by mutableStateOf(emptyList<Racer>())
        private set
    var beastRaceOutcomes by mutableStateOf(emptyList<RaceOutcome>())
        private set
    var beastRaceCourse by mutableIntStateOf(1)
        private set

    /** Lines up the beasts with [codes] that have learned a walk, and starts them racing. */
    fun startBeastRace(codes: List<String>) {
        racers =
            codes.mapNotNull { code ->
                val beast = book[code]
                val gait = beast?.gait
                val shape = CreatureCode.decode(code)
                if (gait != null && shape != null) Racer(code, shape, gait, beast.displayName) else null
            }
        if (racers.size >= 2) goTo(Screen.BeastRace)
    }

    /** Keeps each finisher's time, like any race on that course, and shows the finishing order. */
    fun beastRaceOver(outcomes: List<RaceOutcome>) {
        for ((racer, outcome) in racers.zip(outcomes)) {
            outcome.finishSeconds?.let { seconds -> changeBook { it.withTime(racer.code, outcome.course, seconds) } }
        }
        // Every beast in first place that crossed the line wins. Usually there's one; a dead heat shares it.
        val places = places(outcomes)
        for ((index, racer) in racers.withIndex()) {
            if (places[index] == 1 && outcomes[index].finishSeconds != null) changeBook { it.withWin(racer.code) }
        }
        beastRaceOutcomes = outcomes
        goTo(Screen.BeastRaceResults)
    }

    fun nextBeastRaceCourse() {
        beastRaceCourse = beastRaceCourse % COURSE_COUNT + 1
        goTo(Screen.BeastRace)
    }

    private fun startLearning(code: String) {
        val shape = CreatureCode.decode(code) ?: return
        creatureCode = code
        creatureShape = shape
        trainer = GaitTrainer(shape, LEARNING_SEED)
        changeBook { it.with(code) }
        goTo(Screen.Learn)
    }

    private fun changeBook(change: (BeastBook) -> BeastBook) {
        book = change(book)
        storage.write(book.toText())
    }
}

/** Places strokes from a code (0 to 255 grid units) on the paper, one grid unit to one dp. */
private fun List<InkStroke>.onPaper(density: Float): List<InkStroke> =
    map { stroke ->
        InkStroke(stroke.points.map { (Offset(LOADED_DRAWING_MARGIN, LOADED_DRAWING_MARGIN) + it) * density })
    }
