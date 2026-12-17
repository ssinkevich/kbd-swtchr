package com.ssinkevich.kbdswtchr.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class KeyboardLayoutTest {

    private val rows = listOf(
        KeyRow("`1234567890-=", "~!@#$%^&*()_+"),
        KeyRow("qwertyuiop[]\\", "QWERTYUIOP{}|"),
        KeyRow("asdfghjkl;'", "ASDFGHJKL:\""),
        KeyRow("zxcvbnm,./", "ZXCVBNM<>?"),
    )

    @Test
    fun `built-in layouts cover every physical key on both levels`() {
        for (layout in KeyboardLayouts.all) {
            assertEquals(layout.id, PhysicalKeyboard.keyCount * 2, layout.characters.size)
        }
    }

    @Test
    fun `positions round-trip through charAt`() {
        for (layout in KeyboardLayouts.all) {
            for (char in layout.characters) {
                assertEquals(char, layout.charAt(layout.positionOf(char)!!))
            }
        }
    }

    @Test
    fun `layout ids are unique`() {
        val ids = KeyboardLayouts.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `shift level is reported`() {
        val en = KeyboardLayouts.EnglishUs
        assertEquals(KeyPosition(keyIndex = 1, shifted = false), en.positionOf('1'))
        assertEquals(KeyPosition(keyIndex = 1, shifted = true), en.positionOf('!'))
        assertNull(en.positionOf(' '))
    }

    @Test
    fun `rejects wrong number of rows`() {
        assertThrows(IllegalArgumentException::class.java) {
            KeyboardLayout("bad", "xx", rows.dropLast(1))
        }
    }

    @Test
    fun `rejects rows of the wrong length`() {
        val broken = rows.toMutableList().apply { this[3] = KeyRow("zxcvbnm,.", "ZXCVBNM<>") }
        assertThrows(IllegalArgumentException::class.java) {
            KeyboardLayout("bad", "xx", broken)
        }
    }

    @Test
    fun `rejects mismatched shift levels`() {
        val broken = rows.toMutableList().apply { this[3] = KeyRow("zxcvbnm,./", "ZXCVBNM<>") }
        assertThrows(IllegalArgumentException::class.java) {
            KeyboardLayout("bad", "xx", broken)
        }
    }

    @Test
    fun `rejects duplicate characters`() {
        val broken = rows.toMutableList().apply { this[3] = KeyRow("zxcvbnm,.a", "ZXCVBNM<>?") }
        assertThrows(IllegalArgumentException::class.java) {
            KeyboardLayout("bad", "xx", broken)
        }
    }
}
