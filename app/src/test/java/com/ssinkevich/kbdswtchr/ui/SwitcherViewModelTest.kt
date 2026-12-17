package com.ssinkevich.kbdswtchr.ui

import androidx.lifecycle.SavedStateHandle
import com.ssinkevich.kbdswtchr.layout.Direction
import com.ssinkevich.kbdswtchr.platform.IncomingText
import com.ssinkevich.kbdswtchr.platform.IncomingTexts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwitcherViewModelTest {

    private val savedState = SavedStateHandle()
    private val viewModel = SwitcherViewModel(savedState)
    private val state get() = viewModel.uiState.value

    @Test
    fun `starts empty in auto mode`() {
        assertEquals("", state.input)
        assertEquals("", state.output)
        assertTrue(state.autoDetect)
        assertEquals("en", state.sourceLanguageTag)
        assertEquals("ru", state.targetLanguageTag)
    }

    @Test
    fun `auto-detects English gibberish`() {
        viewModel.onInputChange("ghbdtn")
        assertEquals("привет", state.output)
        assertEquals(Direction.FirstToSecond, state.direction)
    }

    @Test
    fun `auto-detects Russian gibberish`() {
        viewModel.onInputChange("руддщ")
        assertEquals("hello", state.output)
        assertEquals(Direction.SecondToFirst, state.direction)
        assertEquals("ru", state.sourceLanguageTag)
        assertEquals("en", state.targetLanguageTag)
    }

    @Test
    fun `keeps the last direction when input has no evidence`() {
        viewModel.onInputChange("руддщ")
        viewModel.onInputChange("123")
        assertEquals(Direction.SecondToFirst, state.direction)
    }

    @Test
    fun `manual swap overrides detection until auto is re-enabled`() {
        viewModel.onInputChange("ghbdtn")
        viewModel.onSwapDirection()
        assertFalse(state.autoDetect)
        assertEquals(Direction.SecondToFirst, state.direction)
        assertEquals("ghbdtn", state.output)

        viewModel.onInputChange("ghbdtn vbh")
        assertEquals(Direction.SecondToFirst, state.direction)

        viewModel.onAutoDetectChange(true)
        assertTrue(state.autoDetect)
        assertEquals("привет мир", state.output)
    }

    @Test
    fun `clearing returns to auto mode`() {
        viewModel.onInputChange("ghbdtn")
        viewModel.onSwapDirection()
        viewModel.onClear()
        assertEquals("", state.input)
        assertTrue(state.autoDetect)
    }

    @Test
    fun `incoming text is converted and remembers whether it can be replaced`() {
        viewModel.onIncomingText(IncomingText("Ghbdtn? rfr ltkf&", canReplace = true))
        assertEquals("Привет, как дела?", state.output)
        assertTrue(state.canReplace)
    }

    @Test
    fun `input is capped`() {
        viewModel.onInputChange("a".repeat(IncomingTexts.MAX_LENGTH + 10))
        assertEquals(IncomingTexts.MAX_LENGTH, state.input.length)
    }

    @Test
    fun `state survives process death through SavedStateHandle`() {
        viewModel.onIncomingText(IncomingText("ghbdtn", canReplace = true))
        viewModel.onSwapDirection()

        val restored = SwitcherViewModel(SavedStateHandle(savedState.keys().associateWith { savedState.get<Any>(it) }))
        assertEquals(state, restored.uiState.value)
    }
}
