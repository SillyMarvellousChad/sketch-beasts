package io.github.sillymarvellouschad.sketchbeasts.share

import io.github.sillymarvellouschad.sketchbeasts.creature.stroke
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreatureCodeTest {
    private val beast =
        listOf(
            stroke(0f to 0f, 90f to 10f, 100f to 70f, 10f to 60f, 0f to 0f),
            stroke(20f to 60f, 5f to 110f),
            stroke(80f to 65f, 95f to 115f),
        )

    @Test
    fun aCodeUnpacksToTheSameShape() {
        val unpacked = assertNotNull(CreatureCode.decode(CreatureCode.encode(beast)))

        assertEquals(3, unpacked.size)
        // The drawing is 100 wide and 115 tall, so it is scaled by 255 / 115 to fill 0 to 255.
        val scale = 255f / 115f
        for ((original, copy) in beast.zip(unpacked)) {
            assertClose(original.points.first().x * scale, copy.points.first().x)
            assertClose(original.points.first().y * scale, copy.points.first().y)
            assertClose(original.points.last().x * scale, copy.points.last().x)
            assertClose(original.points.last().y * scale, copy.points.last().y)
        }
    }

    @Test
    fun codesOnlyUseCharactersThatAreSafeInALink() {
        val code = CreatureCode.encode(beast)

        assertTrue(Regex("[A-Za-z0-9_-]+").matches(code), "Unsafe characters in $code")
    }

    @Test
    fun theSameDrawingGivesTheSameCodeOnEveryPlatform() {
        assertEquals(EXPECTED_CODE, CreatureCode.encode(beast))
    }

    @Test
    fun sizeAndPositionOnThePadDoNotChangeTheCode() {
        val biggerAndMoved = beast.map { s -> stroke(*s.points.map { 2 * it.x + 100f to 2 * it.y + 40f }.toTypedArray()) }

        assertEquals(CreatureCode.encode(beast), CreatureCode.encode(biggerAndMoved))
    }

    @Test
    fun aLongScribbleStillMakesAShortCode() {
        // A zigzag 2,000 points long, with lots of tiny wiggles.
        val scribble = stroke(*Array(2000) { i -> i * 0.5f to (i % 7) * 3f + i * 0.1f })

        val code = CreatureCode.encode(listOf(scribble))

        assertTrue(code.length <= 500, "Code is ${code.length} characters long")
        assertNotNull(CreatureCode.decode(code))
    }

    @Test
    fun dotsAreLeftOutBecauseTheyCantBecomeACreature() {
        val withDot = beast + stroke(50f to 50f)

        assertEquals(CreatureCode.encode(beast), CreatureCode.encode(withDot))
    }

    @Test
    fun aDrawingWithOnlyDotsHasNoCreature() {
        assertNull(CreatureCode.decode(CreatureCode.encode(listOf(stroke(5f to 5f), stroke(9f to 9f)))))
    }

    @Test
    fun textThatIsNotACodeGivesNothing() {
        val code = CreatureCode.encode(beast)

        assertNull(CreatureCode.decode(""), "empty")
        assertNull(CreatureCode.decode("hello there!"), "not Base64")
        assertNull(CreatureCode.decode(code.dropLast(3)), "cut short")
        assertNull(CreatureCode.decode("B" + code.drop(1)), "wrong version")
    }

    @Test
    fun findsTheCodeInsideALinkOrMessage() {
        val code = CreatureCode.encode(beast)
        val message = "My beast learned to walk! Can yours beat it? ${CreatureCode.link(code)}"

        assertEquals(code, CreatureCode.findIn(message))
        assertEquals(code, CreatureCode.findIn("  $code\n"))
        assertNull(CreatureCode.findIn("no beast here"))
    }

    @Test
    fun linksOpenTheWebDemo() {
        assertEquals("https://sillymarvellouschad.github.io/sketch-beasts/?beast=abc", CreatureCode.link("abc"))
    }

    private fun assertClose(
        expected: Float,
        actual: Float,
    ) {
        assertTrue(abs(expected - actual) <= 0.5f, "Expected about $expected but got $actual")
    }

    private companion object {
        /** Recorded on Desktop (JVM). */
        const val EXPECTED_CODE = "AQUAAMgW3psWhQAAAiyFC_QCsZDT_w"
    }
}
