package io.github.sillymarvellouschad.sketchbeasts.save

/**
 * One line of a leaderboard.
 *
 * @param place 1 for the best. Beasts with exactly the same score share a place.
 * @param score how far it walked, in world units, or its time on a course, in seconds.
 */
data class Standing(
    val place: Int,
    val code: String,
    val name: String,
    val score: Double,
)

/** The best of the player's beasts: who walked furthest, and who's fastest on each course. */
object Leaderboard {
    /** How many beasts each list shows. */
    const val TOP = 10

    /** The beasts that walked furthest while learning, furthest first. A tie lists the newer beast first, as in My beasts. */
    fun furthestWalkers(book: BeastBook): List<Standing> =
        ranked(book.beasts.mapNotNull { beast -> beast.bestDistance?.let { beast to it } }, biggestFirst = true)

    /** The beasts that finished [course], fastest first. */
    fun fastestOn(
        book: BeastBook,
        course: Int,
    ): List<Standing> = ranked(book.beasts.mapNotNull { beast -> beast.bestTimes[course]?.let { beast to it } }, biggestFirst = false)

    /** Every course that at least one beast has finished, in order. */
    fun coursesRaced(book: BeastBook): List<Int> =
        book.beasts
            .flatMap { it.bestTimes.keys }
            .distinct()
            .sorted()

    private fun ranked(
        scores: List<Pair<SavedBeast, Double>>,
        biggestFirst: Boolean,
    ): List<Standing> {
        val sorted = if (biggestFirst) scores.sortedByDescending { it.second } else scores.sortedBy { it.second }
        return sorted.take(TOP).map { (beast, score) ->
            val better = sorted.count { (_, other) -> if (biggestFirst) other > score else other < score }
            Standing(place = better + 1, code = beast.code, name = beast.displayName, score = score)
        }
    }
}
