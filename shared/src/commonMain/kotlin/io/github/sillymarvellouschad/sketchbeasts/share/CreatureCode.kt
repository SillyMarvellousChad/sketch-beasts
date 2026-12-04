package io.github.sillymarvellouschad.sketchbeasts.share

import androidx.compose.ui.geometry.Offset
import io.github.sillymarvellouschad.sketchbeasts.draw.InkStroke
import kotlin.io.encoding.Base64
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Packs a drawing into a short piece of text that can be sent to a friend, and unpacks
 * it again, so they get the same beast on any platform.
 *
 * 1. The drawing is scaled so its bigger side fills a grid from 0 to 255. Then every
 *    coordinate fits in one byte, and it doesn't matter how big it was drawn.
 * 2. Points closer together than [SHORTEST_STEP] are left out (the creature builder
 *    spaces its particles further apart than that anyway). Very long drawings keep
 *    about [MOST_POINTS] points, so the code stays short.
 * 3. The bytes are: a version number, then for each stroke its number of points and
 *    an x and a y byte for each point. They're written in URL-safe Base64, so a code
 *    can go in a link.
 *
 * The game always builds a creature from an unpacked code, even your own. Then your
 * beast and your friend's copy are exactly the same, and learn exactly the same way.
 */
object CreatureCode {
    /** The web demo. Opening it with `?beast=CODE` loads that beast. */
    private const val WEB_DEMO = "https://sillymarvellouschad.github.io/sketch-beasts/"
    private const val LINK_KEY = "beast="

    /** Changes if the code format ever changes, so old codes aren't misread. */
    private const val VERSION: Byte = 1

    /** Points are stored on a grid from 0 to this, so each coordinate fits in a byte. */
    private const val GRID_MAX = 255

    /** Points kept from a stroke are at least this far apart on the grid... */
    private const val SHORTEST_STEP = 8.0

    /** ...or further apart, so that a whole drawing keeps about this many points. */
    private const val MOST_POINTS = 150

    /** A stroke's number of points is stored in one byte. */
    private const val MOST_POINTS_PER_STROKE = 255

    /** Reads a byte as 0 to 255 instead of -128 to 127. */
    private const val UNSIGNED = 0xFF

    private val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

    /** Packs [strokes] into a code. Dots are left out, because they can't become part of a creature. */
    fun encode(strokes: List<InkStroke>): String {
        val lines = strokes.map { it.points }.filter { it.size >= 2 }
        val bytes = mutableListOf(VERSION)
        if (lines.isNotEmpty()) {
            val grid = onGrid(lines)
            val step = max(SHORTEST_STEP, grid.sumOf { lengthOf(it) } / MOST_POINTS)
            for (line in grid) {
                val kept = thinOut(line, step)
                if (kept.size < 2) continue
                bytes += kept.size.toByte()
                kept.forEach { point ->
                    bytes += point.x.toByte()
                    bytes += point.y.toByte()
                }
            }
        }
        return base64.encode(bytes.toByteArray())
    }

    /** Unpacks a [code] into strokes on the 0 to 255 grid, or null if it isn't a code with a creature in it. */
    fun decode(code: String): List<InkStroke>? {
        val bytes = runCatching { base64.decode(code) }.getOrNull()
        if (bytes == null || bytes.isEmpty() || bytes[0] != VERSION) return null
        return readStrokes(bytes)?.ifEmpty { null }
    }

    /** A link that opens the web demo with the beast in [code]. */
    fun link(code: String): String = "$WEB_DEMO?$LINK_KEY$code"

    /** Finds a creature code in [text], which can be the code itself or a message with a link in it. */
    fun findIn(text: String): String? {
        val candidate =
            if (LINK_KEY in text) {
                text.substringAfter(LINK_KEY).takeWhile { it.isCodeCharacter() }
            } else {
                text.trim()
            }
        return candidate.takeIf { decode(it) != null }
    }

    /** Reads the strokes after the version byte, or null if the bytes stop part-way through one. */
    private fun readStrokes(bytes: ByteArray): List<InkStroke>? {
        val strokes = mutableListOf<InkStroke>()
        var next = 1
        while (next < bytes.size) {
            val count = bytes[next].toInt() and UNSIGNED
            val start = next + 1
            next = start + 2 * count
            if (count < 2 || next > bytes.size) return null
            strokes += InkStroke(List(count) { i -> Offset(unsigned(bytes[start + 2 * i]), unsigned(bytes[start + 2 * i + 1])) })
        }
        return strokes
    }

    private data class GridPoint(
        val x: Int,
        val y: Int,
    )

    private fun onGrid(lines: List<List<Offset>>): List<List<GridPoint>> {
        val all = lines.flatten()
        val minX = all.minOf { it.x.toDouble() }
        val minY = all.minOf { it.y.toDouble() }
        val biggestSide = max(all.maxOf { it.x.toDouble() } - minX, all.maxOf { it.y.toDouble() } - minY)
        val scale = if (biggestSide > 0.0) GRID_MAX / biggestSide else 0.0
        return lines.map { line ->
            line.map { GridPoint(((it.x - minX) * scale).roundToInt(), ((it.y - minY) * scale).roundToInt()) }
        }
    }

    /** Keeps the first and last points, and points at least [step] from the last one kept. */
    private fun thinOut(
        line: List<GridPoint>,
        step: Double,
    ): List<GridPoint> {
        val kept = mutableListOf(line.first())
        for (point in line.drop(1)) {
            if (distanceBetween(point, kept.last()) >= step) kept += point
        }
        if (line.last() != kept.last()) kept += line.last()
        if (kept.size <= MOST_POINTS_PER_STROKE) return kept
        return List(MOST_POINTS_PER_STROKE) { i -> kept[i * (kept.size - 1) / (MOST_POINTS_PER_STROKE - 1)] }
    }

    private fun lengthOf(line: List<GridPoint>): Double = line.zipWithNext().sumOf { (a, b) -> distanceBetween(a, b) }

    private fun distanceBetween(
        a: GridPoint,
        b: GridPoint,
    ): Double {
        val dx = (b.x - a.x).toDouble()
        val dy = (b.y - a.y).toDouble()
        return sqrt(dx * dx + dy * dy)
    }

    private fun unsigned(byte: Byte): Float = (byte.toInt() and UNSIGNED).toFloat()

    private fun Char.isCodeCharacter() = this in 'A'..'Z' || this in 'a'..'z' || this in '0'..'9' || this == '-' || this == '_'
}
