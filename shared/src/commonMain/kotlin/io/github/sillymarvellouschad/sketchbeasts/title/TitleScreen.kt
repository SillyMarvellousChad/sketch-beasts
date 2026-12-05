package io.github.sillymarvellouschad.sketchbeasts.title

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.creature.GooglyEyes
import io.github.sillymarvellouschad.sketchbeasts.creature.Walker
import io.github.sillymarvellouschad.sketchbeasts.play.PhysicsView
import io.github.sillymarvellouschad.sketchbeasts.play.UNITS_PER_METRE
import io.github.sillymarvellouschad.sketchbeasts.play.drawCreature
import io.github.sillymarvellouschad.sketchbeasts.play.drawEyes
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import kotlin.math.ceil
import kotlin.math.floor

/** After this many steps (30 seconds) the bug starts again from a standstill. */
private const val DEMO_STEPS = 3600

/** The bug is drawn this many times bigger than in the game, to show it off. */
private const val DEMO_SCALE = 1.5f

/** How far down its space the ground is drawn, from 0 (top) to 1 (bottom). */
private const val GROUND_HEIGHT = 0.65f

/** The widest the buttons get, so they don't stretch right across a desktop window. */
private val BUTTON_WIDTH = 320.dp

/**
 * The first screen: the name of the game, what it's about, and a bug walking along to
 * show it. The bug's walk was learned, not written by hand, just like the player's will be.
 *
 * @param newPlayer whether the player hasn't made a beast yet, so it suggests How to play.
 */
@Composable
fun TitleScreen(
    onDraw: () -> Unit,
    onBeasts: () -> Unit,
    onLeaderboard: () -> Unit,
    onHowToPlay: () -> Unit,
    modifier: Modifier = Modifier,
    newPlayer: Boolean = false,
) {
    val demo = remember { Demo() }
    val buttonSize = Modifier.widthIn(max = BUTTON_WIDTH).fillMaxWidth()

    Column(
        modifier = modifier.fillMaxSize().background(PAPER_COLOR).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "Sketch Beasts",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = INK_COLOR,
            modifier = Modifier.padding(top = 32.dp),
        )
        Text(
            "Draw a creature. Watch it teach itself to walk. Then race it!",
            style = MaterialTheme.typography.bodyLarge,
            color = INK_COLOR,
            textAlign = TextAlign.Center,
        )
        PhysicsView(
            stepSeconds = demo.walker.world.config.stepSeconds,
            onStep = demo::step,
            modifier = Modifier.weight(1f).fillMaxWidth().semantics { contentDescription = "A bug with googly eyes walking along" },
        ) {
            drawDemo(demo)
        }
        Text("This bug taught itself to walk. Yours will too.", style = MaterialTheme.typography.bodySmall, color = INK_COLOR)
        if (newPlayer) {
            Text(
                "New here? Start with How to play.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Button(onClick = onDraw, modifier = buttonSize) {
            Text("Draw a beast")
        }
        OutlinedButton(onClick = onBeasts, modifier = buttonSize) {
            Text("My beasts")
        }
        Row(modifier = buttonSize, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onLeaderboard, modifier = Modifier.weight(1f)) {
                Text("Leaderboard")
            }
            OutlinedButton(onClick = onHowToPlay, modifier = Modifier.weight(1f)) {
                Text("How to play")
            }
        }
    }
}

/** The bug and its googly eyes, walking, and starting again every so often. */
private class Demo {
    var walker: Walker = TitleBeast.newWalker()
        private set
    var eyes: GooglyEyes = GooglyEyes(walker.creature)
        private set
    private var steps = 0

    fun step() {
        walker.step()
        eyes.step(walker.world.config.stepSeconds)
        steps++
        if (steps >= DEMO_STEPS) {
            walker = TitleBeast.newWalker()
            eyes = GooglyEyes(walker.creature)
            steps = 0
        }
    }
}

/** Draws the ground with a mark every metre, so you can see it moving, and the bug, with the camera following it. */
private fun DrawScope.drawDemo(demo: Demo) {
    val creature = demo.walker.creature
    val halfWidth = size.width / 2 / density / DEMO_SCALE
    val leftEdge = creature.core.x - halfWidth
    val rightEdge = creature.core.x + halfWidth
    val cameraLeft = size.width / 2 - creature.core.x.toFloat() * density * DEMO_SCALE
    val groundTop = size.height * GROUND_HEIGHT
    withTransform({
        translate(left = cameraLeft, top = groundTop)
        scale(DEMO_SCALE, DEMO_SCALE, pivot = Offset.Zero)
    }) {
        drawLine(INK_COLOR, Offset(leftEdge.toFloat() * density, 0f), Offset(rightEdge.toFloat() * density, 0f), strokeWidth = 3.dp.toPx())
        for (metre in ceil(leftEdge / UNITS_PER_METRE).toInt()..floor(rightEdge / UNITS_PER_METRE).toInt()) {
            val x = (metre * UNITS_PER_METRE).toFloat() * density
            drawLine(INK_COLOR, Offset(x, 0f), Offset(x, 8.dp.toPx()), strokeWidth = 2.dp.toPx())
        }
        drawCreature(creature)
        drawEyes(demo.eyes)
    }
}
