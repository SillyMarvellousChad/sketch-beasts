package io.github.sillymarvellouschad.sketchbeasts.save

/** The first line of a saved book, so old or foreign text isn't mistaken for one. */
private const val HEADER = "sketch-beasts 1"

/** Splits a beast's line into its code, best distance and best times. */
private const val FIELD_GAP = ';'

/** Splits the best times from each other. */
private const val TIME_GAP = ','

/** Splits a course number from its time. */
private const val COURSE_GAP = '='

/** How many parts each beast's line has. */
private const val FIELDS = 3

/**
 * A beast the player has made, and its records.
 *
 * @param code the beast's creature code, which is everything needed to build it again.
 * @param bestDistance the furthest it has walked while learning, in world units.
 * @param bestTimes its fastest time on each course it has finished, in seconds.
 */
data class SavedBeast(
    val code: String,
    val bestDistance: Double? = null,
    val bestTimes: Map<Int, Double> = emptyMap(),
)

/**
 * Every beast the player has kept, newest first, with their records.
 *
 * A book never changes: each change gives back a new book. It turns into text to be
 * saved, one line for each beast, like `CODE;1880.25;1=26.4,3=41.1`.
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

    /** Remembers that the beast walked [distance], if that's its furthest yet. */
    fun withDistance(
        code: String,
        distance: Double,
    ): BeastBook =
        changing(code) { beast ->
            beast.copy(bestDistance = maxOf(distance, beast.bestDistance ?: distance))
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

    fun without(code: String): BeastBook = BeastBook(beasts.filter { it.code != code })

    fun toText(): String =
        buildString {
            appendLine(HEADER)
            for (beast in beasts) {
                val times = beast.bestTimes.entries.joinToString("$TIME_GAP") { (course, seconds) -> "$course$COURSE_GAP$seconds" }
                appendLine(listOf(beast.code, beast.bestDistance?.toString().orEmpty(), times).joinToString("$FIELD_GAP"))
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
                require(fields.size == FIELDS && fields[0].isNotEmpty())
                val (code, distance, times) = fields
                SavedBeast(code, distance.takeIf { it.isNotEmpty() }?.toDouble(), readTimes(times))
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
    }
}
