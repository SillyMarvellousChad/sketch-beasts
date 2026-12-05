package io.github.sillymarvellouschad.sketchbeasts.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/** How many wiggles the underline has from end to end. */
private const val UNDERLINE_WAVES = 5

/** How many straight pieces make up the wiggly underline. */
private const val UNDERLINE_PIECES = 40

/** The new-best stamp leans like a rubber stamp pressed on in a hurry. */
private const val STAMP_TILT = -8f

/**
 * A heading in capitals with a wobbly, hand-drawn ink line under it, like a title written
 * on the paper: LEARNING…, COURSE 2: LOG HOP, ROCKET WINS!
 */
@Composable
internal fun InkHeader(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = INK_COLOR,
) {
    Column(modifier = modifier.width(IntrinsicSize.Max).semantics { heading() }) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
            fontWeight = FontWeight.Black,
            color = color,
        )
        Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
            val wiggle =
                Path().apply {
                    for (piece in 0..UNDERLINE_PIECES) {
                        val along = piece.toFloat() / UNDERLINE_PIECES
                        val x = along * size.width
                        val y = size.height / 2 + sin(along * UNDERLINE_WAVES * 2 * PI).toFloat() * size.height / 4
                        if (piece == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
            drawPath(wiggle, color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

/** A green "NEW BEST!" stamp with the new distance, that pops on and then fades away. */
@Composable
internal fun NewBestStamp(
    visible: Boolean,
    distance: String,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = visible, modifier = modifier, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
        Column(
            modifier =
                Modifier
                    .rotate(STAMP_TILT)
                    .background(PAPER_COLOR, RoundedCornerShape(8.dp))
                    .border(3.dp, FOREST_GREEN, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("NEW BEST!", color = FOREST_GREEN, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(distance, color = FOREST_GREEN, fontWeight = FontWeight.Bold)
        }
    }
}
