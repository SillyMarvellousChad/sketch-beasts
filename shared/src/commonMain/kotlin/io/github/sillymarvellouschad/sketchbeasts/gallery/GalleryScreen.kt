package io.github.sillymarvellouschad.sketchbeasts.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.play.metres
import io.github.sillymarvellouschad.sketchbeasts.play.secondsText
import io.github.sillymarvellouschad.sketchbeasts.save.SavedBeast
import io.github.sillymarvellouschad.sketchbeasts.share.LoadDialog
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR

/** The narrowest a beast's card gets. As many fit side by side as the screen allows. */
private val CARD_WIDTH = 150.dp

/**
 * Every beast the player has kept, newest first, with its records. Tapping one brings it
 * back to learn and race again.
 *
 * @param beasts the beasts to show.
 * @param onPick called with a beast's code when the player taps it.
 * @param onForget called with a beast's code once the player has said to forget it.
 * @param onLoad called with a friend's creature code when the player loads one.
 */
@Composable
fun GalleryScreen(
    beasts: List<SavedBeast>,
    onPick: (String) -> Unit,
    onForget: (String) -> Unit,
    onLoad: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var loading by remember { mutableStateOf(false) }
    var forgetting by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            Text("My beasts", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { loading = true }) {
                Text("Load code")
            }
        }
        val paper = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)
        if (beasts.isEmpty()) {
            Box(paper.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Every beast you make is kept here.\nDraw one and press Go!", textAlign = TextAlign.Center)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(CARD_WIDTH),
                modifier = paper,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(beasts, key = { it.code }) { beast ->
                    BeastCard(beast, onPick = { onPick(beast.code) }, onForget = { forgetting = beast.code })
                }
            }
        }
    }
    if (loading) {
        LoadDialog(
            onLoad = { code ->
                loading = false
                onLoad(code)
            },
            onDismiss = { loading = false },
        )
    }
    forgetting?.let { code ->
        ForgetDialog(
            onForget = {
                forgetting = null
                onForget(code)
            },
            onDismiss = { forgetting = null },
        )
    }
}

/** One beast: its picture, its best walk, and its best time on each course it has finished. */
@Composable
private fun BeastCard(
    beast: SavedBeast,
    onPick: () -> Unit,
    onForget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(onClick = onPick, modifier = modifier) {
        BeastPicture(beast.code, Modifier.fillMaxWidth().aspectRatio(1f).padding(8.dp))
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            val walked = beast.bestDistance?.let { "Walked ${metres(it)}" } ?: "Hasn't walked yet"
            Text(walked, style = MaterialTheme.typography.bodyMedium)
            for ((course, seconds) in beast.bestTimes.entries.sortedBy { it.key }) {
                Text("Course $course: ${secondsText(seconds)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        TextButton(onClick = onForget, modifier = Modifier.align(Alignment.End)) {
            Text("Forget")
        }
    }
}

/** Checks before a beast is forgotten, because that can't be undone. */
@Composable
private fun ForgetDialog(
    onForget: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Forget this beast?") },
        text = { Text("It will be gone from My beasts for good.") },
        confirmButton = {
            TextButton(onClick = onForget) {
                Text("Forget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep it")
            }
        },
    )
}
