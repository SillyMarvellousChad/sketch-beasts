package io.github.sillymarvellouschad.sketchbeasts.race

/** A star a race can earn. Each is for something different, so there's always a reason to try again. */
enum class Star {
    /** For reaching the finish at all. */
    Finished,

    /** For finishing in under [RaceOutcome.QUICK_SECONDS]. */
    Quick,

    /** For finishing without a single hop: the beast did it all by itself. */
    NoHops,
}

/**
 * How a race went.
 *
 * @param course the number of the course.
 * @param finishSeconds the time it finished in, or null if time ran out first.
 * @param progress how much of the course it covered, from 0 to 1.
 * @param hopsUsed how many hops the player used.
 */
data class RaceOutcome(
    val course: Int,
    val finishSeconds: Double?,
    val progress: Double,
    val hopsUsed: Int,
) {
    /** The stars this race earned. */
    val stars: Set<Star>
        get() {
            val seconds = finishSeconds ?: return emptySet()
            return buildSet {
                add(Star.Finished)
                if (seconds < QUICK_SECONDS) add(Star.Quick)
                if (hopsUsed == 0) add(Star.NoHops)
            }
        }

    /** Whether this race beat [previousBest], the best time before it. A first finish always does. */
    fun isNewBest(previousBest: Double?): Boolean {
        val seconds = finishSeconds ?: return false
        return previousBest == null || seconds < previousBest
    }

    companion object {
        /** Finishing in less than this many seconds earns [Star.Quick]. */
        const val QUICK_SECONDS = 30.0
    }
}

/** How this race went, on course number [course]. */
fun Race.outcome(course: Int): RaceOutcome = RaceOutcome(course, finishSeconds, progress, Race.HOPS_PER_RACE - hopsLeft)
