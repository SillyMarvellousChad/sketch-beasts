// The props and obstacles are little drawings, made of measurements in world units,
// with one small function for each kind.
@file:Suppress("MagicNumber", "TooManyFunctions")

package io.github.sillymarvellouschad.sketchbeasts.play

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import io.github.sillymarvellouschad.sketchbeasts.race.Course
import io.github.sillymarvellouschad.sketchbeasts.race.Obstacle
import io.github.sillymarvellouschad.sketchbeasts.race.ObstacleKind
import io.github.sillymarvellouschad.sketchbeasts.race.Prop
import io.github.sillymarvellouschad.sketchbeasts.ui.INK_COLOR

/** Scenery is drawn in faded ink, so it stays in the background behind the beasts. */
private val SCENERY_INK = INK_COLOR.copy(alpha = 0.3f)

private val ROCK_COLOR = Color(0xFFE4DDCF)
private val BRICK_COLOR = Color(0xFFF0D8C0)
private val WATER_COLOR = Color(0xFF8DBCEB)
private val SUN_COLOR = Color(0xFFF5C518)
private val FLAG_COLOR = Color(0xFFD7263D)

/** How high the clouds float, in world units above the start. */
private const val CLOUD_HEIGHT = 330.0

/** How far apart the meadow's grass tufts and clouds are on the learning screen. */
private const val MEADOW_GRASS = 150.0
private const val MEADOW_CLOUDS = 700.0

/** Props this far outside the screen are drawn too, so big ones don't pop in at the edges. */
private const val DRAW_MARGIN = 200.0

/** Draws the sun in the top corner of the screen, on courses that have one. It doesn't move with the camera. */
internal fun DrawScope.drawSun(course: Course) {
    if (course.scenery.none { it.prop == Prop.Sun }) return
    val middle = Offset(size.width - 56.dp.toPx(), 150.dp.toPx())
    val radius = 22.dp.toPx()
    drawCircle(SUN_COLOR, radius, middle)
    for (ray in 0 until 12) {
        val direction = Offset(kotlin.math.cos(ray * kotlin.math.PI / 6).toFloat(), kotlin.math.sin(ray * kotlin.math.PI / 6).toFloat())
        drawLine(
            SUN_COLOR,
            middle + direction * (radius + 6.dp.toPx()),
            middle + direction * (radius + 16.dp.toPx()),
            3.dp.toPx(),
            StrokeCap.Round,
        )
    }
}

/** Draws the scenery between [leftEdge] and [rightEdge], in world units, behind the ground. Call it inside the camera's move. */
internal fun DrawScope.drawScenery(
    course: Course,
    leftEdge: Double,
    rightEdge: Double,
) {
    for (item in course.scenery) {
        if (item.x < leftEdge - DRAW_MARGIN || item.x > rightEdge + DRAW_MARGIN) continue
        val ground = Offset(item.x.toFloat() * density, course.ground.heightAt(item.x).toFloat() * density)
        when (item.prop) {
            Prop.Tree -> drawTree(ground)
            Prop.Pine -> drawPine(ground)
            Prop.Cactus -> drawCactus(ground)
            Prop.Grass -> drawGrass(ground)
            Prop.Flower -> drawFlower(ground)
            Prop.Cloud -> drawCloud(Offset(ground.x, (-CLOUD_HEIGHT).toFloat() * density))
            Prop.Snowflake -> drawSnowflake(Offset(ground.x, ground.y - snowHeight(item.x) * density))
            Prop.Flag -> drawPennant(ground)
            Prop.Sun -> Unit
        }
    }
}

/**
 * Doodles a meadow on flat ground at y = 0 between [leftEdge] and [rightEdge]: grass tufts
 * and a few clouds, so the learning screen isn't bare paper. Call it inside the camera's move.
 */
internal fun DrawScope.drawMeadow(
    leftEdge: Double,
    rightEdge: Double,
) {
    var grass = kotlin.math.floor((leftEdge - DRAW_MARGIN) / MEADOW_GRASS) * MEADOW_GRASS
    while (grass < rightEdge + DRAW_MARGIN) {
        drawGrass(Offset(grass.toFloat() * density, 0f))
        grass += MEADOW_GRASS
    }
    var cloud = kotlin.math.floor((leftEdge - DRAW_MARGIN) / MEADOW_CLOUDS) * MEADOW_CLOUDS
    while (cloud < rightEdge + DRAW_MARGIN) {
        drawCloud(Offset(cloud.toFloat() * density, (-CLOUD_HEIGHT).toFloat() * density))
        cloud += MEADOW_CLOUDS
    }
}

/** Draws what the obstacles are made of on top of their bumps in the ground. Call it inside the camera's move. */
internal fun DrawScope.drawObstacles(
    course: Course,
    leftEdge: Double,
    rightEdge: Double,
) {
    for (obstacle in course.obstacles) {
        if (obstacle.x + obstacle.width < leftEdge || obstacle.x - obstacle.width > rightEdge) continue
        when (obstacle.kind) {
            ObstacleKind.Log -> drawLog(course, obstacle)
            ObstacleKind.Rock -> drawRock(course, obstacle)
            ObstacleKind.Wall -> drawWall(course, obstacle)
            ObstacleKind.Puddle -> drawPuddle(course, obstacle)
        }
    }
}

/** A signpost just behind the start line with the course's name on it. */
internal fun DrawScope.drawSignpost(
    course: Course,
    start: Double,
    textMeasurer: TextMeasurer,
) {
    val x = (start - 130).toFloat() * density
    val ground = course.ground.heightAt(start - 130).toFloat() * density
    val label = textMeasurer.measure(course.name, LABEL_STYLE)
    val padding = 6.dp.toPx()
    val boardTop = ground - 70.dp.toPx()
    val boardWidth = label.size.width + 2 * padding
    val boardHeight = label.size.height + 2 * padding
    val line = Stroke(width = 2.dp.toPx())
    drawLine(INK_COLOR, Offset(x, ground), Offset(x, boardTop + boardHeight), strokeWidth = line.width)
    drawRect(Color.White, Offset(x - boardWidth / 2, boardTop), Size(boardWidth, boardHeight))
    drawRect(INK_COLOR, Offset(x - boardWidth / 2, boardTop), Size(boardWidth, boardHeight), style = line)
    drawText(label, topLeft = Offset(x - label.size.width / 2f, boardTop + padding))
}

private fun DrawScope.scenery(units: Double) = units.toFloat() * density

private fun DrawScope.sceneryLine() = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)

private fun DrawScope.drawTree(ground: Offset) {
    val top = ground - Offset(0f, scenery(45.0))
    drawLine(SCENERY_INK, ground, top, strokeWidth = 3.dp.toPx())
    drawCircle(SCENERY_INK, scenery(26.0), top - Offset(0f, scenery(18.0)), style = sceneryLine())
    drawCircle(SCENERY_INK, scenery(18.0), top + Offset(scenery(-18.0), scenery(-2.0)), style = sceneryLine())
    drawCircle(SCENERY_INK, scenery(18.0), top + Offset(scenery(18.0), scenery(-2.0)), style = sceneryLine())
}

private fun DrawScope.drawPine(ground: Offset) {
    drawLine(SCENERY_INK, ground, ground - Offset(0f, scenery(20.0)), strokeWidth = 3.dp.toPx())
    for ((bottom, width) in listOf(20.0 to 34.0, 50.0 to 26.0)) {
        val tree =
            Path().apply {
                moveTo(ground.x - scenery(width), ground.y - scenery(bottom))
                lineTo(ground.x, ground.y - scenery(bottom + 50))
                lineTo(ground.x + scenery(width), ground.y - scenery(bottom))
                close()
            }
        drawPath(tree, SCENERY_INK, style = sceneryLine())
    }
}

private fun DrawScope.drawCactus(ground: Offset) {
    val line = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(SCENERY_INK, ground, ground - Offset(0f, scenery(60.0)), line.width, StrokeCap.Round)
    for (side in listOf(-1f, 1f)) {
        val elbow = ground + Offset(side * scenery(16.0), scenery(if (side < 0) -28.0 else -36.0))
        drawLine(SCENERY_INK, Offset(ground.x, elbow.y), elbow, line.width, StrokeCap.Round)
        drawLine(SCENERY_INK, elbow, elbow - Offset(0f, scenery(16.0)), line.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawGrass(ground: Offset) {
    for (lean in listOf(-5.0, 0.0, 5.0)) {
        drawLine(
            SCENERY_INK,
            ground,
            ground + Offset(scenery(lean), scenery(-10.0 - kotlin.math.abs(lean))),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawFlower(ground: Offset) {
    val head = ground - Offset(0f, scenery(18.0))
    drawLine(SCENERY_INK, ground, head, strokeWidth = 2.dp.toPx())
    for (petal in 0 until 5) {
        val angle = petal * 2 * kotlin.math.PI / 5
        drawCircle(
            FLAG_COLOR.copy(alpha = 0.5f),
            scenery(4.0),
            head + Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat()) * scenery(5.0),
        )
    }
    drawCircle(SUN_COLOR, scenery(3.0), head)
}

private fun DrawScope.drawCloud(middle: Offset) {
    for ((along, size) in listOf(-28.0 to 18.0, 0.0 to 26.0, 28.0 to 18.0)) {
        drawCircle(SCENERY_INK, scenery(size), middle + Offset(scenery(along), 0f), style = sceneryLine())
    }
}

/** How high a snowflake floats: a different height for each, but the same every time. */
private fun snowHeight(x: Double): Float = (40 + (x * 37).toLong().mod(260)).toFloat()

private fun DrawScope.drawSnowflake(middle: Offset) {
    for (arm in 0 until 3) {
        val angle = arm * kotlin.math.PI / 3
        val reach = Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat()) * scenery(6.0)
        drawLine(SCENERY_INK, middle - reach, middle + reach, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawPennant(ground: Offset) {
    val top = ground - Offset(0f, scenery(55.0))
    drawLine(SCENERY_INK, ground, top, strokeWidth = 2.dp.toPx())
    val pennant =
        Path().apply {
            moveTo(top.x, top.y)
            lineTo(top.x + scenery(26.0), top.y + scenery(8.0))
            lineTo(top.x, top.y + scenery(16.0))
            close()
        }
    drawPath(pennant, FLAG_COLOR.copy(alpha = 0.6f))
}

/** The end of a log: rings in the round bump it makes. */
private fun DrawScope.drawLog(
    course: Course,
    log: Obstacle,
) {
    val middle = Offset(log.x.toFloat() * density, course.ground.heightAt(log.x - log.width / 2).toFloat() * density)
    val radius = log.height.toFloat() * density
    for (ring in listOf(0.6f, 0.3f)) {
        drawArc(
            INK_COLOR,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = middle - Offset(radius * ring, radius * ring),
            size = Size(2 * radius * ring, 2 * radius * ring),
            style = Stroke(width = 1.5.dp.toPx()),
        )
    }
}

/** Fills the bump under the ground line between the obstacle's edges, down to its base. */
private fun DrawScope.fillBump(
    course: Course,
    obstacle: Obstacle,
    color: Color,
): Float {
    val left = obstacle.x - obstacle.width / 2
    val right = obstacle.x + obstacle.width / 2
    val base = course.ground.heightAt(left).toFloat() * density
    val bump =
        Path().apply {
            moveTo(left.toFloat() * density, base)
            for (step in 0..16) {
                val x = left + (right - left) * step / 16
                lineTo(x.toFloat() * density, course.ground.heightAt(x).toFloat() * density)
            }
            lineTo(right.toFloat() * density, base)
            close()
        }
    drawPath(bump, color)
    return base
}

private fun DrawScope.drawRock(
    course: Course,
    rock: Obstacle,
) {
    val base = fillBump(course, rock, ROCK_COLOR)
    val x = rock.x.toFloat() * density
    val crack = rock.height.toFloat() * density
    drawLine(
        INK_COLOR.copy(alpha = 0.5f),
        Offset(x - crack * 0.2f, base - crack * 0.7f),
        Offset(x + crack * 0.1f, base - crack * 0.3f),
        strokeWidth = 1.5.dp.toPx(),
    )
}

private fun DrawScope.drawWall(
    course: Course,
    wall: Obstacle,
) {
    val base = fillBump(course, wall, BRICK_COLOR)
    val left = (wall.x - wall.width / 2).toFloat() * density
    val right = (wall.x + wall.width / 2).toFloat() * density
    val top = base - wall.height.toFloat() * density
    val brick = scenery(12.0)
    val mortar = INK_COLOR.copy(alpha = 0.4f)
    clipRect(left = left + brick / 3, top = top, right = right - brick / 3, bottom = base) {
        var row = 0
        var y = base
        while (y > top) {
            drawLine(mortar, Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
            var x = left + if (row % 2 == 0) 0f else brick
            while (x < right) {
                drawLine(mortar, Offset(x, y), Offset(x, y - brick), strokeWidth = 1.dp.toPx())
                x += 2 * brick
            }
            y -= brick
            row++
        }
    }
}

private fun DrawScope.drawPuddle(
    course: Course,
    puddle: Obstacle,
) {
    val base = course.ground.heightAt(puddle.x).toFloat() * density
    val left = (puddle.x - puddle.width / 2 + 10).toFloat() * density
    val width = (puddle.width - 20).toFloat() * density
    drawOval(WATER_COLOR, Offset(left, base - scenery(5.0)), Size(width, scenery(8.0)))
}
