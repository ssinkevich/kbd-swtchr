package com.ssinkevich.kbdswtchr.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class IncomingTextsTest {

    @Test
    fun `short text is kept as is`() {
        val text = "ghbdtn"
        assertSame(text, IncomingTexts.limit(text))
    }

    @Test
    fun `long text is truncated`() {
        val text = "x".repeat(IncomingTexts.MAX_LENGTH * 2)
        assertEquals(IncomingTexts.MAX_LENGTH, IncomingTexts.limit(text).length)
    }

    @Test
    fun `truncation does not split a surrogate pair`() {
        val text = "x".repeat(IncomingTexts.MAX_LENGTH - 1) + "🙂" + "tail"
        val limited = IncomingTexts.limit(text)
        assertEquals(IncomingTexts.MAX_LENGTH - 1, limited.length)
        assertEquals('x', limited.last())
    }
}
