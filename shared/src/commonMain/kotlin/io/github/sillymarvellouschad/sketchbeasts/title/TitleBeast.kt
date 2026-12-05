package io.github.sillymarvellouschad.sketchbeasts.title

import io.github.sillymarvellouschad.sketchbeasts.creature.Gait
import io.github.sillymarvellouschad.sketchbeasts.creature.Rhythm
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.learning.GaitTrainer
import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode

/**
 * A ready-made beast for players who want to see the game before drawing: a dog with a box
 * body, a round head, four legs and a tail.
 */
internal const val STARTER_BEAST_CODE = "AQUnKsQqxGsnaycqDf8d-yvvNt46zjbCK74dwg7OBN4A7wT7Dv8dAjtrNK0CXGtZrQKWa5qtArdrvq0CJzAACQ"

/**
 * The bug that walks across the title screen: a flat oval body on five short legs.
 *
 * Nobody wrote its walk by hand. It was taught by the same [GaitTrainer] as every
 * player's beast (60 attempts, seed 2), and the best gait it found is written down here,
 * so the title screen doesn't have to spend a minute learning before anything moves.
 * Seed 2 was picked from eight tries because it learned to walk the right way up, where
 * some of the others rolled along on their backs.
 */
internal object TitleBeast {
    /** The bug's drawing, as a creature code. */
    const val CODE = "ARH_I_Ux2jywRIBHT0QlPAoxACMKFiUKTwOAALAD2gr1Fv8jAis9HGoCVUROagKAR4BqAqpEsWoC1T3jag"

    /** The walk the bug learned. */
    @Suppress("MagicNumber") // Learned numbers, copied from the trainer.
    val GAIT =
        Gait(
            cyclesPerSecond = 2.11715763860597,
            rhythms =
                listOf(
                    Rhythm(phase = 0.07562130467636198, strength = 0.30853059520086823),
                    Rhythm(phase = 0.220154342064244, strength = 0.3339725909419874),
                    Rhythm(phase = 0.4943168089120291, strength = 0.31495922561499984),
                    Rhythm(phase = 0.21396512476700227, strength = 0.28487922552852885),
                    Rhythm(phase = 0.3349694176619173, strength = 0.2619063057553528),
                    Rhythm(phase = 0.714366944887643, strength = 0.2985514677400388),
                    Rhythm(phase = 0.7416613794373481, strength = 0.2762710550026496),
                    Rhythm(phase = 0.8720096773954513, strength = 0.3820836557846069),
                ),
        )

    /** A fresh bug standing on flat ground, set up exactly as it was while it learned. */
    fun newWalker(): Walker = GaitTrainer(checkNotNull(CreatureCode.decode(CODE)), seed = 0L).newWalker(GAIT)
}
