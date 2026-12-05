package io.github.sillymarvellouschad.sketchbeasts.race

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke

/**
 * A beast lined up for a beast race.
 *
 * @param code the beast's creature code.
 * @param shape its drawing, unpacked from [code].
 * @param gait the walk it learned.
 * @param name what the beast is called.
 */
class Racer(
    val code: String,
    val shape: List<InkStroke>,
    val gait: Gait,
    val name: String = code,
)

/**
 * Several beasts racing each other on the same course, each with the walk it learned.
 *
 * Every beast runs its own [Race] in its own world, so they pass through each other
 * instead of crashing: the race is about who learned to walk best, and a beast races
 * exactly the same whoever it's up against. Nobody hops, so it's fair.
 */
class BeastRace(
    racers: List<Racer>,
    val course: Course,
) {
    /** One race for each beast, in the order they were picked. */
    val races: List<Race> = racers.map { Race(it.shape, it.gait, course) }

    /** Length of one physics step, in seconds. */
    val stepSeconds: Double get() = races.first().stepSeconds

    /** Whether every beast has finished or run out of time. */
    val isOver: Boolean get() = races.all { it.state != RaceState.Racing }

    /** The beast furthest along the course, for the camera to follow. */
    val leader: Race get() = races.maxBy { it.progress }

    /** Moves every beast on by one physics step. */
    fun step() {
        races.forEach { it.step() }
    }

    /** How each beast's race went, in the order they were picked. */
    fun outcomes(course: Int): List<RaceOutcome> = races.map { it.outcome(course) }
}

/**
 * The racers' numbers in finishing order, winner first: everyone who finished, fastest
 * first, then everyone else by how far they got.
 */
fun finishingOrder(outcomes: List<RaceOutcome>): List<Int> =
    outcomes.indices.sortedWith(compareBy({ timeOf(outcomes[it]) }, { -outcomes[it].progress }))

/** Each racer's place, starting at 1. Racers who finished in exactly the same time share a place. */
fun places(outcomes: List<RaceOutcome>): List<Int> =
    outcomes.map { racer ->
        1 + outcomes.count { other -> timeOf(other) < timeOf(racer) || (timeOf(other) == timeOf(racer) && other.progress > racer.progress) }
    }

/** A finishing time to sort by. Not finishing counts as slower than any time. */
private fun timeOf(outcome: RaceOutcome): Double = outcome.finishSeconds ?: Double.MAX_VALUE
