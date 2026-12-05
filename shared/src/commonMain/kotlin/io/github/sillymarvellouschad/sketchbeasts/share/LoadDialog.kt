package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.sillymarvellouschad.sketchbeasts.ui.ButtonRole
import io.github.sillymarvellouschad.sketchbeasts.ui.RoleTextButton

/**
 * Asks for a friend's beast code or link, and calls [onLoad] with the code in it.
 * Text without a code in it gets a message instead.
 */
@Composable
fun LoadDialog(
    onLoad: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember { mutableStateOf("") }
    var notACode by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Load a friend's beast") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    notACode = false
                },
                label = { Text("Beast code or link") },
                isError = notACode,
                supportingText = if (notACode) ({ Text("That isn't a beast code") }) else null,
                maxLines = 3,
            )
        },
        confirmButton = {
            RoleTextButton(role = ButtonRole.Forward, onClick = {
                val code = CreatureCode.findIn(text)
                if (code == null) notACode = true else onLoad(code)
            }) {
                Text("Load")
            }
        },
        dismissButton = {
            RoleTextButton(onClick = onDismiss, role = ButtonRole.Quiet) {
                Text("Cancel")
            }
        },
        modifier = modifier,
    )
}
