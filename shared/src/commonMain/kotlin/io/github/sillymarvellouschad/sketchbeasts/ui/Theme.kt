package io.github.sillymarvellouschad.sketchbeasts.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Moves the player forward: Draw a beast, Go, Next course. */
internal val VIOLET = Color(0xFF6F56B8)

/** Celebrates or confirms: Race once there's a walk, See results, new best. */
internal val FOREST_GREEN = Color(0xFF2F8F62)

/** Playful creation: the shape tools, the starter beast, Rename, Hop. */
internal val CORAL = Color(0xFFE96B4F)

/** Reaches outside the game: How to play, Load code, Share. */
internal val INFO_BLUE = Color(0xFF2C7DA0)

/** Throws something away: Clear, Forget. */
internal val BERRY_RED = Color(0xFFB83B4B)

/** Quiet secondary actions: Back, Cancel, Undo, My beasts. */
internal val QUIET_INK = Color(0xFF47434A)

/** The card and bar colour, a little lighter than the paper. */
private val CARD_COLOR = Color(0xFFFFFCF4)

/**
 * What a button does, which decides how it looks. Colour is kept for meaning, so the
 * paper and ink stay in charge and a colour always says the same thing.
 */
enum class ButtonRole {
    /** Filled violet: moves the player forward. */
    Forward,

    /** Filled green: celebrates an achievement or a finished state. */
    Success,

    /** Filled coral: playful creation and in-race actions. */
    Playful,

    /** Blue outline: help, sharing and loading. */
    Info,

    /** Berry-red outline: actions that throw work away. */
    Danger,

    /** Neutral outline: going back and other optional actions. */
    Quiet,
}

private fun colorOf(role: ButtonRole): Color =
    when (role) {
        ButtonRole.Forward -> VIOLET
        ButtonRole.Success -> FOREST_GREEN
        ButtonRole.Playful -> CORAL
        ButtonRole.Info -> INFO_BLUE
        ButtonRole.Danger -> BERRY_RED
        ButtonRole.Quiet -> QUIET_INK
    }

/** The game's colours: violet for the main path, on warm paper. */
@Composable
internal fun SketchBeastsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme =
            lightColorScheme(
                primary = VIOLET,
                onPrimary = Color.White,
                secondary = CORAL,
                tertiary = INFO_BLUE,
                error = BERRY_RED,
                background = PAPER_COLOR,
                surface = CARD_COLOR,
                onSurface = INK_COLOR,
                onBackground = INK_COLOR,
            ),
        content = content,
    )
}

/** A button coloured by what it does: filled for moving on, celebrating and playing; outlined otherwise. */
@Composable
internal fun RoleButton(
    onClick: () -> Unit,
    role: ButtonRole,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val color = colorOf(role)
    when (role) {
        ButtonRole.Forward, ButtonRole.Success, ButtonRole.Playful -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                content = content,
            )
        }

        ButtonRole.Info, ButtonRole.Danger, ButtonRole.Quiet -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = PAPER_COLOR, contentColor = color),
                border = BorderStroke(1.dp, if (enabled) color else color.copy(alpha = DISABLED_ALPHA)),
                content = content,
            )
        }
    }
}

/** A plain text button coloured by what it does, for dialogs and small card actions. */
@Composable
internal fun RoleTextButton(
    onClick: () -> Unit,
    role: ButtonRole,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(contentColor = colorOf(role)),
        content = content,
    )
}

/** How faint a disabled outline is. */
private const val DISABLED_ALPHA = 0.3f
