package io.github.sillymarvellouschad.sketchbeasts.gallery

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.sillymarvellouschad.sketchbeasts.creature.Creature
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.creature.buildCreature
import io.github.sillymarvellouschad.sketchbeasts.play.drawCreature
import io.github.sillymarvellouschad.sketchbeasts.play.drawEyes
import io.github.sillymarvellouschad.sketchbeasts.share.CreatureCode
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR

/** Room around the beast in its picture, in world units, so thick lines and eyes fit. */
private const val PICTURE_MARGIN = 12.0

/** Steps of pupil movement before the picture is taken, so the pupils have dropped to the bottom. */
private const val SETTLING_STEPS = 240

/** How long each settling step is, in seconds. */
private const val SETTLING_STEP_SECONDS = 1.0 / 120.0

/** A beast and its eyes, standing still. */
private class Portrait(
    val creature: Creature,
    val eyes: GooglyEyes,
)

/** Builds the beast with [code] the same way the game does, or gives null if the code is broken. */
private fun portraitOf(code: String): Portrait? =
    CreatureCode.decode(code)?.let { strokes ->
        val creature = buildCreature(strokes, centerX = 0.0, bottomY = 0.0)
        val eyes = GooglyEyes(creature)
        repeat(SETTLING_STEPS) { eyes.step(SETTLING_STEP_SECONDS) }
        Portrait(creature, eyes)
    }

/** A small picture of the beast with [code], googly eyes and all, drawn in [color] and made to fit its space. */
@Composable
internal fun BeastPicture(
    code: String,
    modifier: Modifier = Modifier,
    color: Color = INK_COLOR,
) {
    val portrait = remember(code) { portraitOf(code) }
    Canvas(modifier.semantics { contentDescription = "Picture of the beast" }) {
        if (portrait != null) drawPortrait(portrait, color)
    }
}

private fun DrawScope.drawPortrait(
    portrait: Portrait,
    color: Color,
) {
    val ink = portrait.creature.inkChains.flatten()
    val left = ink.minOf { it.x } - PICTURE_MARGIN
    val right = ink.maxOf { it.x } + PICTURE_MARGIN
    val top = ink.minOf { it.y } - PICTURE_MARGIN
    val bottom = ink.maxOf { it.y } + PICTURE_MARGIN
    val shrink = minOf(size.width / ((right - left) * density), size.height / ((bottom - top) * density)).toFloat()
    val middleX = ((left + right) / 2).toFloat() * density
    val middleY = ((top + bottom) / 2).toFloat() * density
    withTransform({
        translate(left = size.width / 2 - middleX * shrink, top = size.height / 2 - middleY * shrink)
        scale(shrink, shrink, pivot = Offset.Zero)
    }) {
        drawCreature(portrait.creature, color)
        drawEyes(portrait.eyes)
    }
}
