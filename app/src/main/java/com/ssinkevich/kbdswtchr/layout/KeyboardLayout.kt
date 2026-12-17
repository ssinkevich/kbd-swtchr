package com.ssinkevich.kbdswtchr.layout

/**
 * Where a character lives on a physical keyboard: the index of the key in [PhysicalKeyboard]
 * order and whether Shift is held.
 */
data class KeyPosition(val keyIndex: Int, val shifted: Boolean)

/** The rows of the main alphanumeric block of an ANSI keyboard, top to bottom. */
object PhysicalKeyboard {
    /** `~ 1..0 - =`, `Q..P [ ] \`, `A..L ; '`, `Z..M , . /` */
    val rowSizes: List<Int> = listOf(13, 13, 11, 10)
    val keyCount: Int = rowSizes.sum()
}

/**
 * One row of a layout. Character `i` of [unshifted] and [shifted] is what key `i` of the row
 * types without and with Shift.
 */
data class KeyRow(val unshifted: String, val shifted: String)

/**
 * A keyboard layout described purely as data: for every physical key, the character it types
 * with and without Shift.
 *
 * Every character must be unique within a layout, which makes the character-to-key lookup
 * unambiguous and the conversion between any two layouts reversible.
 */
class KeyboardLayout(
    /** Stable identifier, e.g. `en-us-qwerty`. */
    val id: String,
    /** BCP 47 language tag used for display, e.g. `en` or `ru`. */
    val languageTag: String,
    rows: List<KeyRow>,
) {
    private val unshifted: String
    private val shifted: String
    private val positions: Map<Char, KeyPosition>

    init {
        require(rows.size == PhysicalKeyboard.rowSizes.size) {
            "Layout $id must define ${PhysicalKeyboard.rowSizes.size} rows, got ${rows.size}"
        }
        rows.forEachIndexed { index, row ->
            val expected = PhysicalKeyboard.rowSizes[index]
            require(row.unshifted.length == expected && row.shifted.length == expected) {
                "Row $index of layout $id must have $expected keys in both levels"
            }
        }
        unshifted = rows.joinToString(separator = "") { it.unshifted }
        shifted = rows.joinToString(separator = "") { it.shifted }

        val map = HashMap<Char, KeyPosition>(PhysicalKeyboard.keyCount * 2)
        for (keyIndex in 0 until PhysicalKeyboard.keyCount) {
            for ((char, isShifted) in listOf(unshifted[keyIndex] to false, shifted[keyIndex] to true)) {
                val previous = map.put(char, KeyPosition(keyIndex, isShifted))
                require(previous == null) { "Character '$char' appears twice in layout $id" }
            }
        }
        positions = map
    }

    /** Every character this layout can type. */
    val characters: Set<Char> get() = positions.keys

    fun positionOf(char: Char): KeyPosition? = positions[char]

    fun charAt(position: KeyPosition): Char =
        if (position.shifted) shifted[position.keyIndex] else unshifted[position.keyIndex]

    override fun toString(): String = "KeyboardLayout($id)"
}
