package com.ssinkevich.kbdswtchr.layout

/**
 * Re-types text as if every key had been pressed with [target] active instead of [source].
 * Characters that [source] cannot type (spaces, line breaks, emoji, other scripts) are kept as is.
 */
class LayoutConverter(val source: KeyboardLayout, val target: KeyboardLayout) {

    private val mapping: Map<Char, Char> = source.characters.associateWith { char ->
        target.charAt(requireNotNull(source.positionOf(char)))
    }

    fun convert(text: CharSequence): String {
        val result = StringBuilder(text.length)
        for (char in text) {
            result.append(mapping[char] ?: char)
        }
        return result.toString()
    }
}

enum class Direction {
    FirstToSecond,
    SecondToFirst;

    fun reversed(): Direction = if (this == FirstToSecond) SecondToFirst else FirstToSecond
}

/** Two layouts the user switches between, with conversion in both directions. */
class LayoutPair(val first: KeyboardLayout, val second: KeyboardLayout) {

    private val forward = LayoutConverter(first, second)
    private val backward = LayoutConverter(second, first)

    private val onlyInFirst: Set<Char> = first.characters - second.characters
    private val onlyInSecond: Set<Char> = second.characters - first.characters

    fun source(direction: Direction): KeyboardLayout =
        if (direction == Direction.FirstToSecond) first else second

    fun target(direction: Direction): KeyboardLayout =
        if (direction == Direction.FirstToSecond) second else first

    fun convert(text: CharSequence, direction: Direction): String =
        if (direction == Direction.FirstToSecond) forward.convert(text) else backward.convert(text)

    /**
     * Guesses which layout [text] was typed in by counting characters that only one of the two
     * layouts can produce (letters of each script, plus symbols such as `[`, `@` or `№`).
     * Returns `null` when there is no evidence either way, e.g. for digits-only input or a tie.
     */
    fun detect(text: CharSequence): Direction? {
        var firstScore = 0
        var secondScore = 0
        for (char in text) {
            when (char) {
                in onlyInFirst -> firstScore++
                in onlyInSecond -> secondScore++
            }
        }
        return when {
            firstScore > secondScore -> Direction.FirstToSecond
            secondScore > firstScore -> Direction.SecondToFirst
            else -> null
        }
    }
}
