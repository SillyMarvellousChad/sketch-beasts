package io.github.sillymarvellouschad.sketchbeasts.title

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.gallery.BeastPicture
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR

/** The widest the guide gets, so it stays easy to read across a desktop window. */
private val GUIDE_WIDTH = 600.dp

/** A beast to show in the guide's pictures: a dog drawn with a box body, a round head, four legs and a tail. */
private const val EXAMPLE_BEAST = "AQUnKsQqxGsnaycqDf8d-yvvNt46zjbCK74dwg7OBN4A7wT7Dv8dAjtrNK0CXGtZrQKWa5qtArdrvq0CJzAACQ"

/** One step of the guide. */
private class GuideStep(
    val title: String,
    val text: String,
)

private val STEPS =
    listOf(
        GuideStep(
            "Draw a beast",
            "Press Draw a beast and draw a creature with your finger or mouse: a body, some legs and a tail. " +
                "Use the buttons above the paper for straight lines, boxes, ovals and triangles. Lines don't have to touch.",
        ),
        GuideStep(
            "Watch it learn to walk",
            "Press Go. Your drawing becomes a wobbly jelly beast with googly eyes. Nobody tells it how to move: it tries " +
                "different wiggles, keeps whatever goes furthest, and gets better while you watch. After 60 attempts it has learned.",
        ),
        GuideStep(
            "Race it",
            "Press Race at any time. Your beast walks the way it learned, over hills, logs, rocks and walls. Tap the paper or " +
                "press Hop to throw it forwards: you get five hops and 60 seconds. There are ten courses, from Meadow Stroll to " +
                "the Grand Finale.",
        ),
        GuideStep(
            "Earn three stars",
            "Each race can earn a star for reaching the finish, one for finishing in under 30 seconds, and one for finishing " +
                "without a single hop.",
        ),
        GuideStep(
            "Keep your beasts",
            "Every beast you make is kept in My beasts, with its best walk and race times. Tap one to bring it back. " +
                "Each starts with a funny name; press Rename to give it your own.",
        ),
        GuideStep(
            "Race your beasts against each other",
            "In My beasts, press Race beasts, tap two to four beasts that have learned to walk, and press Race! " +
                "A card shows each one's place as it crosses the line.",
        ),
        GuideStep(
            "Climb the leaderboard",
            "The Leaderboard shows which of your beasts walked furthest, and which is fastest on each course.",
        ),
        GuideStep(
            "Share with friends",
            "Press Share to send your beast as a link. Your friend gets exactly the same beast, and it learns exactly the same way.",
        ),
    )

private val TIPS =
    listOf(
        "Chunky bodies with legs usually walk better than thin wiggly lines.",
        "Save your hops for walls, steps and steep hills.",
        "Try racing early, then again once your beast has learned: you'll see the difference.",
        "Press Back, or use your phone's back gesture, to go back a screen.",
    )

/** A guide for new players: how to play, step by step, with a few tips. */
@Composable
fun HowToPlayScreen(
    onDraw: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text("How to play", style = MaterialTheme.typography.titleMedium)
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = GUIDE_WIDTH).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        BeastPicture(EXAMPLE_BEAST, Modifier.size(72.dp))
                        Text(
                            "Draw a creature, watch it teach itself to walk, then race it. Here's how.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = INK_COLOR,
                        )
                    }
                }
                items(STEPS.size) { index -> StepCard(index + 1, STEPS[index]) }
                item {
                    Text(
                        "Tips",
                        style = MaterialTheme.typography.titleMedium,
                        color = INK_COLOR,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                items(TIPS) { tip -> Text("• $tip", color = INK_COLOR) }
                item {
                    Button(onClick = onDraw, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text("Draw my first beast")
                    }
                }
            }
        }
    }
}

/** One step: its number in a circle, a title and what to do. */
@Composable
private fun StepCard(
    number: Int,
    step: GuideStep,
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text("$number", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = INK_COLOR,
                    modifier = Modifier.semantics { heading() },
                )
                Text(step.text, style = MaterialTheme.typography.bodyMedium, color = INK_COLOR)
            }
        }
    }
}
