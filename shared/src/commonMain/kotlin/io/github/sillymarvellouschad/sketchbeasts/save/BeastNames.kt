package io.github.sillymarvellouschad.sketchbeasts.save

/** The first word of a beast's default name. */
private val ADJECTIVES =
    listOf(
        "Wobbly",
        "Speedy",
        "Sleepy",
        "Jolly",
        "Brave",
        "Fuzzy",
        "Clumsy",
        "Mighty",
        "Tiny",
        "Grumpy",
        "Bouncy",
        "Sneaky",
        "Lazy",
        "Happy",
        "Zippy",
        "Dizzy",
    )

/** The second word of a beast's default name. */
private val NOUNS =
    listOf(
        "Noodle",
        "Pickle",
        "Biscuit",
        "Muffin",
        "Pebble",
        "Waffle",
        "Nugget",
        "Bean",
        "Sprout",
        "Dumpling",
        "Pancake",
        "Turnip",
        "Button",
        "Squash",
        "Taco",
        "Bagel",
    )

/** Multiplier for mixing a code's letters into a number, as in many string hashes. */
private const val MIX = 31

/** Names for beasts: the one each beast starts with, and tidying the ones players give them. */
object BeastNames {
    /** The longest name a beast can have, so it fits on a card. */
    const val LONGEST = 24

    /**
     * The name a beast has until the player gives it one, like "Wobbly Noodle". It comes from
     * the beast's code, so the same beast has the same name on every device.
     */
    fun defaultFor(code: String): String {
        // Int arithmetic wraps the same way on every platform, so every platform gets the same number.
        var mixed = 0
        for (letter in code) mixed = mixed * MIX + letter.code
        val adjective = ADJECTIVES[mixed.mod(ADJECTIVES.size)]
        val noun = NOUNS[(mixed / ADJECTIVES.size).mod(NOUNS.size)]
        return "$adjective $noun"
    }

    /**
     * A name as the player typed it, made safe to keep: line breaks and semicolons become
     * spaces, it's trimmed and cut to [LONGEST] letters. Gives null if nothing is left.
     */
    fun tidy(name: String): String? =
        name
            .map { if (it == ';' || it == '\n' || it == '\r') ' ' else it }
            .joinToString("")
            .trim()
            .take(LONGEST)
            .trim()
            .takeIf { it.isNotEmpty() }
}
