package io.github.sillymarvellouschad.sketchbeasts.save

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm

/** The first line of a saved book, so old or foreign text isn't mistaken for one. */
private const val HEADER = "sketch-beasts 1"

/** Splits a beast's line into its code, best distance, best times, walk, name and wins. */
private const val FIELD_GAP = ';'

/** Splits the best times from each other. */
private const val TIME_GAP = ','

/** Splits a course number from its time. */
private const val COURSE_GAP = '='

/** Splits the numbers of a walk from each other. */
private const val NUMBER_GAP = ' '

/** How many parts each beast's line has now. */
private const val FIELDS = 6

/** How many parts lines had before walks were kept. They still read, without a walk or a name. */
private const val FIELDS_BEFORE_WALKS = 3

/** Which part of a line is the walk. Lines from before names have no part after it. */
private const val WALK_FIELD = 3

/** Which part of a line is the name. */
private const val NAME_FIELD = 4

/** Which part of a line is how many beast races it has won. */
private const val WINS_FIELD = 5

/** A walk is written as its beat, then a phase and a strength for each muscle group. */
private const val NUMBERS_IN_A_WALK = 1 + 2 * Gait.MUSCLE_GROUPS

/**
 * A beast the player has made, and its records.
 *
 * @param code the beast's creature code, which is everything needed to build it again.
 * @param bestDistance the furthest it has walked while learning, in world units.
 * @param bestTimes its fastest time on each course it has finished, in seconds.
 * @param gait the walk that took it [bestDistance], so it can race without learning again.
 * @param name the name the player gave it, or null if they haven't.
 * @param wins how many beast races it has won.
 */
data class SavedBeast(
    val code: String,
    val bestDistance: Double? = null,
    val bestTimes: Map<Int, Double> = emptyMap(),
    val gait: Gait? = null,
    val name: String? = null,
    val wins: Int = 0,
) {
    /** A beast can race other beasts once it has learned a walk. */
    val canRace: Boolean get() = gait != null

    /** What to call the beast: the player's name for it, or the one it started with. */
    val displayName: String get() = name ?: BeastNames.defaultFor(code)
}

/**
 * Every beast the player has kept, newest first, with their records.
 *
 * A book never changes: each change gives back a new book. It turns into text to be
 * saved, one line for each beast: its code, best distance, best times, walk and name, like
 * `CODE;1880.25;1=26.4,3=41.1;2.1 0.07 0.3 …;Sir Wobbles`.
 */
data class BeastBook(
    val beasts: List<SavedBeast> = emptyList(),
) {
    operator fun get(code: String): SavedBeast? = beasts.find { it.code == code }

    /** Keeps the beast with [code] at the front. One made before keeps its records. */
    fun with(code: String): BeastBook {
        val beast = get(code) ?: SavedBeast(code)
        return BeastBook((listOf(beast) + beasts.filter { it.code != code }).take(MAX_BEASTS))
    }

    /**
     * Remembers that the beast walked [distance] with [gait], if that's its furthest yet.
     *
     * A record kept before walks were saved has no walk to race with. Learning always comes
     * out the same, so learning again would only ever equal that record, never beat it, and
     * its walk would never be saved. So the first walk learned replaces such a record.
     */
    fun withDistance(
        code: String,
        distance: Double,
        gait: Gait? = null,
    ): BeastBook =
        changing(code) { beast ->
            val furthest = beast.bestDistance
            val replacesRecordWithoutWalk = gait != null && beast.gait == null
            if (furthest != null && distance <= furthest && !replacesRecordWithoutWalk) {
                beast
            } else {
                beast.copy(bestDistance = distance, gait = gait ?: beast.gait)
            }
        }

    /** Remembers that the beast finished [course] in [seconds], if that's its fastest yet. */
    fun withTime(
        code: String,
        course: Int,
        seconds: Double,
    ): BeastBook =
        changing(code) { beast ->
            beast.copy(bestTimes = beast.bestTimes + (course to minOf(seconds, beast.bestTimes[course] ?: seconds)))
        }

    /** Gives the beast the name [name]. A blank name means it goes back to the one it started with. */
    fun withName(
        code: String,
        name: String,
    ): BeastBook = changing(code) { it.copy(name = BeastNames.tidy(name)) }

    /** Remembers that the beast won a beast race. */
    fun withWin(code: String): BeastBook = changing(code) { it.copy(wins = it.wins + 1) }

    fun without(code: String): BeastBook = BeastBook(beasts.filter { it.code != code })

    fun toText(): String =
        buildString {
            appendLine(HEADER)
            for (beast in beasts) {
                val times = beast.bestTimes.entries.joinToString("$TIME_GAP") { (course, seconds) -> "$course$COURSE_GAP$seconds" }
                val walk = beast.gait?.let(::walkText).orEmpty()
                val wins = if (beast.wins > 0) beast.wins.toString() else ""
                val fields = listOf(beast.code, beast.bestDistance?.toString().orEmpty(), times, walk, beast.name.orEmpty(), wins)
                appendLine(fields.joinToString("$FIELD_GAP"))
            }
        }

    private fun changing(
        code: String,
        change: (SavedBeast) -> SavedBeast,
    ): BeastBook = BeastBook(beasts.map { if (it.code == code) change(it) else it })

    companion object {
        /** The most beasts a book keeps. Making another lets the oldest go. */
        const val MAX_BEASTS = 40

        /** Reads a book saved with [toText]. Lines that don't make sense are skipped. */
        fun fromText(text: String?): BeastBook {
            val lines = text?.lines().orEmpty()
            if (lines.firstOrNull() != HEADER) return BeastBook()
            return BeastBook(lines.drop(1).mapNotNull(::readBeast).take(MAX_BEASTS))
        }

        /** Reads one beast's line, or gives null if any part of it doesn't make sense. */
        private fun readBeast(line: String): SavedBeast? =
            runCatching {
                val fields = line.split(FIELD_GAP)
                require(fields.size in FIELDS_BEFORE_WALKS..FIELDS && fields[0].isNotEmpty())
                val (code, distance, times) = fields
                val walk = fields.getOrNull(WALK_FIELD)?.takeIf { it.isNotEmpty() }?.let(::readWalk)
                val name = fields.getOrNull(NAME_FIELD)?.let(BeastNames::tidy)
                val wins = fields.getOrNull(WINS_FIELD)?.takeIf { it.isNotEmpty() }?.toInt() ?: 0
                SavedBeast(code, distance.takeIf { it.isNotEmpty() }?.toDouble(), readTimes(times), walk, name, wins)
            }.getOrNull()

        /** Reads best times like `1=26.4,3=41.1`. Throws if they don't make sense. */
        private fun readTimes(text: String): Map<Int, Double> =
            if (text.isEmpty()) {
                emptyMap()
            } else {
                text.split(TIME_GAP).associate { entry ->
                    val parts = entry.split(COURSE_GAP)
                    require(parts.size == 2)
                    parts[0].toInt() to parts[1].toDouble()
                }
            }

        /** Writes a walk as its numbers. Each is written in full, so it reads back exactly. */
        private fun walkText(gait: Gait): String =
            (listOf(gait.cyclesPerSecond) + gait.rhythms.flatMap { listOf(it.phase, it.strength) }).joinToString("$NUMBER_GAP")

        /** Reads a walk written by [walkText]. Throws if it doesn't make sense. */
        private fun readWalk(text: String): Gait {
            val numbers = text.split(NUMBER_GAP).map { it.toDouble() }
            require(numbers.size == NUMBERS_IN_A_WALK)
            return Gait(numbers[0], List(Gait.MUSCLE_GROUPS) { Rhythm(phase = numbers[1 + 2 * it], strength = numbers[2 + 2 * it]) })
        }
    }
}
