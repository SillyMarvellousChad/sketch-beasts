package io.github.sillymarvellouschad.sketchbeasts.gallery

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.play.metres
import io.github.sillymarvellouschad.sketchbeasts.play.secondsText
import io.github.sillymarvellouschad.sketchbeasts.save.BeastNames
import io.github.sillymarvellouschad.sketchbeasts.save.SavedBeast
import io.github.sillymarvellouschad.sketchbeasts.share.LoadDialog
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.CORAL
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.PAPER_COLOR
import io.github.sillymarvellouschad.sketchbeasts.ui.RACER_INKS
import io.github.sillymarvellouschad.sketchbeasts.ui.RacerInk
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleButton
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleTextButton

/** The narrowest a beast's card gets. As many fit side by side as the screen allows. */
private val CARD_WIDTH = 150.dp

/** A beast race needs at least this many beasts. */
private const val FEWEST_RACERS = 2

/** How see-through a beast is while picking racers, if it can't race yet. */
private const val CANT_RACE_ALPHA = 0.4f

/**
 * Every beast the player has kept, newest first, with its records. Tapping one brings it
 * back to learn and race again. Once two beasts have learned to walk, they can race each
 * other: press Race beasts, tap two to four of them, then Race! Until then, the bar at the
 * bottom says what to do.
 *
 * @param beasts the beasts to show.
 * @param onPick called with a beast's code when the player taps it.
 * @param onForget called with a beast's code once the player has said to forget it.
 * @param onRename called with a beast's code and the name the player gave it.
 * @param onLoad called with a friend's creature code when the player loads one.
 * @param onRace called with the codes of the beasts picked to race, in the order they were picked.
 */
@Composable
fun GalleryScreen(
    beasts: List<SavedBeast>,
    onPick: (String) -> Unit,
    onForget: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onLoad: (String) -> Unit,
    onRace: (List<String>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var loading by remember { mutableStateOf(false) }
    var forgetting by remember { mutableStateOf<String?>(null) }
    var renaming by remember { mutableStateOf<SavedBeast?>(null) }
    var picking by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf(emptyList<String>()) }

    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onBack = onBack, onLoadCode = { loading = true })
        val paper = Modifier.weight(1f).fillMaxWidth().background(PAPER_COLOR)
        if (beasts.isEmpty()) {
            Box(paper.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Every beast you make is kept here.\nDraw one and press Go!", textAlign = TextAlign.Center)
            }
        } else {
            BeastGrid(
                beasts = beasts,
                picking = picking,
                picked = picked,
                onClick = { beast -> if (picking) picked = picked.toggling(beast) else onPick(beast.code) },
                onForget = { beast -> forgetting = beast.code },
                onRename = { beast -> renaming = beast },
                modifier = paper,
            )
        }
        if (beasts.isNotEmpty()) {
            RaceBar(
                beastCount = beasts.size,
                racerCount = beasts.count { it.canRace },
                picking = picking,
                pickedCount = picked.size,
                onStart = { picking = true },
                onCancel = {
                    picking = false
                    picked = emptyList()
                },
                onRace = { onRace(picked) },
            )
        }
    }
    GalleryDialogs(
        loading = loading,
        forgetting = forgetting,
        renaming = renaming,
        onLoad = onLoad,
        onForget = onForget,
        onRename = onRename,
        onClose = {
            loading = false
            forgetting = null
            renaming = null
        },
    )
}

/** Whichever dialog is open: loading a code, forgetting a beast or naming one. */
@Composable
private fun GalleryDialogs(
    loading: Boolean,
    forgetting: String?,
    renaming: SavedBeast?,
    onLoad: (String) -> Unit,
    onForget: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onClose: () -> Unit,
) {
    if (loading) {
        LoadDialog(
            onLoad = { code ->
                onClose()
                onLoad(code)
            },
            onDismiss = onClose,
        )
    }
    forgetting?.let { code ->
        ForgetDialog(
            onForget = {
                onClose()
                onForget(code)
            },
            onDismiss = onClose,
        )
    }
    renaming?.let { beast ->
        RenameDialog(
            current = beast.displayName,
            onRename = { name ->
                onClose()
                onRename(beast.code, name)
            },
            onDismiss = onClose,
        )
    }
}

/**
 * Asks for a new name for a beast. Leaving it blank gives back the name it started with.
 * The old name starts selected, so typing replaces it.
 */
@Composable
private fun RenameDialog(
    current: String,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(TextFieldValue(current, selection = TextRange(0, current.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Name your beast") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.copy(text = it.text.take(BeastNames.LONGEST)) },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.focusRequester(focus),
            )
        },
        confirmButton = {
            RoleTextButton(onClick = { onRename(name.text) }, role = ButtonRole.Forward) {
                Text("Save")
            }
        },
        dismissButton = {
            RoleTextButton(onClick = onDismiss, role = ButtonRole.Quiet) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun TopBar(
    onBack: () -> Unit,
    onLoadCode: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoleButton(onClick = onBack, role = ButtonRole.Quiet) {
            Text("Back")
        }
        Text("My beasts", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        RoleButton(onClick = onLoadCode, role = ButtonRole.Info) {
            Text("Load code")
        }
    }
}

/** The beasts' cards, as many side by side as fit. */
@Composable
private fun BeastGrid(
    beasts: List<SavedBeast>,
    picking: Boolean,
    picked: List<String>,
    onClick: (SavedBeast) -> Unit,
    onForget: (SavedBeast) -> Unit,
    onRename: (SavedBeast) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(CARD_WIDTH),
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(beasts, key = { it.code }) { beast ->
            BeastCard(
                beast = beast,
                picking = picking,
                pickedAs = picked.indexOf(beast.code).takeIf { it >= 0 }?.let { RACER_INKS[it] },
                onClick = { onClick(beast) },
                onForget = { onForget(beast) },
                onRename = { onRename(beast) },
            )
        }
    }
}

/** Picks [beast] if it isn't picked, or unpicks it if it is. Only beasts that can race, and at most four. */
private fun List<String>.toggling(beast: SavedBeast): List<String> =
    when {
        beast.code in this -> this - beast.code
        beast.canRace && size < RACER_INKS.size -> this + beast.code
        else -> this
    }

/**
 * The bar under the beasts for starting a beast race, and for picking who races. Until
 * two beasts can race, it says what to do, so racing is never a hidden secret.
 *
 * @param beastCount how many beasts there are.
 * @param racerCount how many of them have learned a walk, so they can race.
 */
@Composable
private fun RaceBar(
    beastCount: Int,
    racerCount: Int,
    picking: Boolean,
    pickedCount: Int,
    onStart: () -> Unit,
    onCancel: () -> Unit,
    onRace: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (picking) {
            Text(if (pickedCount == 0) "Pick 2 to 4 beasts" else "$pickedCount picked", modifier = Modifier.weight(1f))
            RoleButton(onClick = onCancel, role = ButtonRole.Quiet) {
                Text("Cancel")
            }
            RoleButton(onClick = onRace, role = ButtonRole.Forward, enabled = pickedCount >= FEWEST_RACERS) {
                Text("Race!")
            }
        } else {
            val ready = racerCount >= FEWEST_RACERS
            val message =
                when {
                    ready -> "Race your beasts against each other"
                    beastCount < FEWEST_RACERS -> "Make another beast, then race them against each other"
                    else -> "Beasts race once they've learned to walk. Tap a beast to teach it, then come back."
                }
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (ready) {
                RoleButton(onClick = onStart, role = ButtonRole.Forward) {
                    Text("Race beasts")
                }
            }
        }
    }
}

/**
 * One beast: its picture, its best walk, and its best time on each course it has finished.
 * While picking racers, a picked beast turns its racer's ink.
 *
 * @param pickedAs the ink it will race in, if it's been picked.
 */
@Composable
private fun BeastCard(
    beast: SavedBeast,
    picking: Boolean,
    pickedAs: RacerInk?,
    onClick: () -> Unit,
    onForget: () -> Unit,
    onRename: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cantRace = picking && !beast.canRace
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.alpha(if (cantRace) CANT_RACE_ALPHA else 1f).semantics { selected = pickedAs != null },
        border = if (pickedAs != null) BorderStroke(3.dp, pickedAs.color) else CardDefaults.outlinedCardBorder(),
    ) {
        BeastPicture(beast.code, Modifier.fillMaxWidth().aspectRatio(1f).padding(8.dp), color = pickedAs?.color ?: INK_COLOR)
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                beast.displayName,
                color = pickedAs?.color ?: INK_COLOR,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(rememberTitle(beast), style = MaterialTheme.typography.bodySmall, color = CORAL, fontWeight = FontWeight.Bold)
            when {
                pickedAs != null -> {
                    Text("Racing in ${pickedAs.name}", color = pickedAs.color, style = MaterialTheme.typography.bodyMedium)
                }

                cantRace -> {
                    Text("Needs to learn first", style = MaterialTheme.typography.bodyMedium)
                }

                else -> {
                    Text(
                        beast.bestDistance?.let { "Walked ${metres(it)}" } ?: "Hasn't walked yet",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            for ((course, seconds) in beast.bestTimes.entries.sortedBy { it.key }) {
                Text("Course $course: ${secondsText(seconds)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (!picking) {
            Row(modifier = Modifier.align(Alignment.End)) {
                RoleTextButton(onClick = onRename, role = ButtonRole.Playful) {
                    Text("Rename")
                }
                RoleTextButton(onClick = onForget, role = ButtonRole.Danger) {
                    Text("Forget")
                }
            }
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
            RoleTextButton(onClick = onForget, role = ButtonRole.Danger) {
                Text("Forget")
            }
        },
        dismissButton = {
            RoleTextButton(onClick = onDismiss, role = ButtonRole.Quiet) {
                Text("Keep it")
            }
        },
    )
}
