package io.github.sillymarvellouschad.sketchbeasts.draw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.ui.CORAL

/** A row of buttons for choosing what to draw with: the pen, or a shape to drag out. */
@Composable
internal fun ToolBar(
    tool: Tool,
    onTool: (Tool) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        for (each in Tool.entries) {
            OutlinedIconToggleButton(
                checked = each == tool,
                onCheckedChange = { onTool(each) },
                colors =
                    IconButtonDefaults.outlinedIconToggleButtonColors(
                        checkedContainerColor = CORAL,
                        checkedContentColor = Color.White,
                    ),
                modifier = Modifier.semantics { contentDescription = nameOf(each) },
            ) {
                ToolIcon(each, Modifier.size(24.dp))
            }
        }
    }
}

/** What to call each tool, for screen readers. */
private fun nameOf(tool: Tool): String =
    when (tool) {
        Tool.Pen -> "Pen"
        Tool.Line -> "Straight line"
        Tool.Box -> "Box"
        Tool.Oval -> "Oval"
        Tool.Triangle -> "Triangle"
    }

/** A little picture of what the tool draws, in the button's text colour. */
@Suppress("MagicNumber") // Where each icon's lines go, as fractions of its size.
@Composable
private fun ToolIcon(
    tool: Tool,
    modifier: Modifier = Modifier,
) {
    val color = LocalContentColor.current
    Canvas(modifier) {
        val line = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        when (tool) {
            Tool.Pen -> {
                val squiggle =
                    Path().apply {
                        moveTo(0.1f * w, 0.7f * h)
                        cubicTo(0.3f * w, 0.05f * h, 0.55f * w, 1.05f * h, 0.9f * w, 0.3f * h)
                    }
                drawPath(squiggle, color, style = line)
            }

            Tool.Line -> {
                drawLine(color, Offset(0.15f * w, 0.85f * h), Offset(0.85f * w, 0.15f * h), strokeWidth = line.width, cap = StrokeCap.Round)
            }

            Tool.Box -> {
                drawRect(color, topLeft = Offset(0.15f * w, 0.2f * h), size = Size(0.7f * w, 0.6f * h), style = line)
            }

            Tool.Oval -> {
                drawOval(color, topLeft = Offset(0.1f * w, 0.2f * h), size = Size(0.8f * w, 0.6f * h), style = line)
            }

            Tool.Triangle -> {
                val triangle =
                    Path().apply {
                        moveTo(0.5f * w, 0.15f * h)
                        lineTo(0.9f * w, 0.85f * h)
                        lineTo(0.1f * w, 0.85f * h)
                        close()
                    }
                drawPath(triangle, color, style = line)
            }
        }
    }
}
