package com.ssinkevich.kbdswtchr.layout

import com.ssinkevich.kbdswtchr.layout.Direction.FirstToSecond
import com.ssinkevich.kbdswtchr.layout.Direction.SecondToFirst
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LayoutPairTest {

    private val pair = KeyboardLayouts.EnglishRussian

    private fun enToRu(text: String) = pair.convert(text, FirstToSecond)
    private fun ruToEn(text: String) = pair.convert(text, SecondToFirst)

    @Test
    fun `converts words in both directions`() {
        assertEquals("привет", enToRu("ghbdtn"))
        assertEquals("ghbdtn", ruToEn("привет"))
        assertEquals("руддщ цщкдв", enToRu("hello world"))
        assertEquals("hello world", ruToEn("руддщ цщкдв"))
    }

    @Test
    fun `preserves case`() {
        assertEquals("Привет Мир", enToRu("Ghbdtn Vbh"))
        assertEquals("ПРИВЕТ", enToRu("GHBDTN"))
        assertEquals("Ghbdtn Vbh", ruToEn("Привет Мир"))
    }

    @Test
    fun `maps punctuation by physical key`() {
        assertEquals("Привет, как дела?", enToRu("Ghbdtn? rfr ltkf&"))
        assertEquals("Ghbdtn? rfr ltkf&", ruToEn("Привет, как дела?"))
        assertEquals("хъжэбю.", enToRu("[];',./"))
        assertEquals("ХЪЖЭБЮ,", enToRu("{}:\"<>?"))
        assertEquals("ёЁ", enToRu("`~"))
        assertEquals("\\/", enToRu("\\|"))
        assertEquals("\"№;:?", enToRu("@#$^&"))
    }

    @Test
    fun `digits and shared symbols stay on their keys`() {
        assertEquals("1234567890-=", enToRu("1234567890-="))
        assertEquals("!%*()_+", enToRu("!%*()_+"))
        assertEquals("1234567890-=", ruToEn("1234567890-="))
    }

    @Test
    fun `keeps characters the source layout cannot type`() {
        assertEquals("привет\n\tмир 🙂", enToRu("ghbdtn\n\tvbh 🙂"))
        assertEquals("Привет привет", enToRu("Привет ghbdtn"))
        assertEquals("üиук", enToRu("über"))
    }

    @Test
    fun `mixed text with digits`() {
        assertEquals("Встреча в 10:30 у дома 5", enToRu("Dcnhtxf d 10^30 e ljvf 5"))
        assertEquals("Dcnhtxf d 10^30 e ljvf 5", ruToEn("Встреча в 10:30 у дома 5"))
    }

    @Test
    fun `conversion is reversible for every character of both layouts`() {
        val allEnglish = KeyboardLayouts.EnglishUs.characters.joinToString("")
        val allRussian = KeyboardLayouts.Russian.characters.joinToString("")
        assertEquals(allEnglish, ruToEn(enToRu(allEnglish)))
        assertEquals(allRussian, enToRu(ruToEn(allRussian)))
    }

    @Test
    fun `empty text converts to empty text`() {
        assertEquals("", enToRu(""))
        assertEquals("", ruToEn(""))
    }

    @Test
    fun `detects latin gibberish as typed in English layout`() {
        assertEquals(FirstToSecond, pair.detect("ghbdtn"))
        assertEquals(FirstToSecond, pair.detect("[jhjij"))
        assertEquals(FirstToSecond, pair.detect("Ghbdtn? rfr ltkf&"))
    }

    @Test
    fun `detects cyrillic gibberish as typed in Russian layout`() {
        assertEquals(SecondToFirst, pair.detect("руддщ"))
        assertEquals(SecondToFirst, pair.detect("Ршб рщц фку нщг?"))
        assertEquals(SecondToFirst, pair.detect("№"))
    }

    @Test
    fun `detects layout-only symbols without letters`() {
        assertEquals(FirstToSecond, pair.detect("[];'"))
    }

    @Test
    fun `detection follows the majority in mixed text`() {
        assertEquals(FirstToSecond, pair.detect("ghbdtn мир"))
        assertEquals(SecondToFirst, pair.detect("hi привет"))
    }

    @Test
    fun `no evidence means no detection`() {
        assertNull(pair.detect(""))
        assertNull(pair.detect("12345 ,.!?"))
        assertNull(pair.detect("ab аб"))
    }

    @Test
    fun `source and target follow direction`() {
        assertEquals(KeyboardLayouts.EnglishUs, pair.source(FirstToSecond))
        assertEquals(KeyboardLayouts.Russian, pair.target(FirstToSecond))
        assertEquals(KeyboardLayouts.Russian, pair.source(SecondToFirst))
        assertEquals(KeyboardLayouts.EnglishUs, pair.target(SecondToFirst))
        assertEquals(SecondToFirst, FirstToSecond.reversed())
        assertEquals(FirstToSecond, SecondToFirst.reversed())
    }
}
