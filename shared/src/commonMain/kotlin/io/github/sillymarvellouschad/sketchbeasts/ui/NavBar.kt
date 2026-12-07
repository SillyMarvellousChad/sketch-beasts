package io.github.sillymarvellouschad.sketchbeasts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Back and Home are the same width, so the page name sits in the middle. */
private val NAV_BUTTON_WIDTH = 96.dp

/** How faint the line under the bar is. */
private const val DIVIDER_ALPHA = 0.15f

/**
 * The bar at the top of every page but the title, always in the same place: Back to the
 * page the player came from, the page's name, and Home to go straight to the title.
 */
@Composable
internal fun NavBar(
    pageName: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoleButton(onClick = onBack, role = ButtonRole.Quiet, modifier = Modifier.widthIn(min = NAV_BUTTON_WIDTH)) {
                Text("‹ Back")
            }
            Text(
                pageName,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            RoleButton(onClick = onHome, role = ButtonRole.Quiet, modifier = Modifier.widthIn(min = NAV_BUTTON_WIDTH)) {
                Text("Home")
            }
        }
        HorizontalDivider(color = QUIET_INK.copy(alpha = DIVIDER_ALPHA))
    }
}
