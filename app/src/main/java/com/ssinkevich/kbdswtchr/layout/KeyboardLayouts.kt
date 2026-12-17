package com.ssinkevich.kbdswtchr.layout

/**
 * Built-in layouts. To add a layout, describe its four rows here in [PhysicalKeyboard] order
 * and add it to [all]; pair it with another layout through [LayoutPair].
 */
object KeyboardLayouts {

    /** US English QWERTY. */
    val EnglishUs = KeyboardLayout(
        id = "en-us-qwerty",
        languageTag = "en",
        rows = listOf(
            KeyRow("`1234567890-=", "~!@#$%^&*()_+"),
            KeyRow("qwertyuiop[]\\", "QWERTYUIOP{}|"),
            KeyRow("asdfghjkl;'", "ASDFGHJKL:\""),
            KeyRow("zxcvbnm,./", "ZXCVBNM<>?"),
        ),
    )

    /** Russian ЙЦУКЕН as shipped with Windows (also macOS "Russian – PC"). */
    val Russian = KeyboardLayout(
        id = "ru-jcuken",
        languageTag = "ru",
        rows = listOf(
            KeyRow("ё1234567890-=", "Ё!\"№;%:?*()_+"),
            KeyRow("йцукенгшщзхъ\\", "ЙЦУКЕНГШЩЗХЪ/"),
            KeyRow("фывапролджэ", "ФЫВАПРОЛДЖЭ"),
            KeyRow("ячсмитьбю.", "ЯЧСМИТЬБЮ,"),
        ),
    )

    val all: List<KeyboardLayout> = listOf(EnglishUs, Russian)

    val EnglishRussian = LayoutPair(EnglishUs, Russian)
}
