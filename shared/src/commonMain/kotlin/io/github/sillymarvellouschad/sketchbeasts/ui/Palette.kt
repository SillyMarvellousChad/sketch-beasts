package io.github.sillymarvellouschad.sketchbeasts.ui

import androidx.compose.ui.graphics.Color

/** Colour of the paper the player draws on. */
internal val PAPER_COLOR = Color(0xFFFFF8E8)

/** Colour of the ink lines. */
internal val INK_COLOR = Color(0xFF1B1B1F)

/**
 * An ink for a beast in a beast race, so you can tell the racers apart.
 *
 * @param name what to call a beast drawn in it, as in "the red one".
 */
internal class RacerInk(
    val name: String,
    val color: Color,
)

/** The inks for up to four racers, in the order they were picked. The first is the usual ink. */
internal val RACER_INKS =
    listOf(
        RacerInk("black", INK_COLOR),
        RacerInk("red", Color(0xFFD7263D)),
        RacerInk("blue", Color(0xFF1B5FC1)),
        RacerInk("green", Color(0xFF2E8540)),
    )
