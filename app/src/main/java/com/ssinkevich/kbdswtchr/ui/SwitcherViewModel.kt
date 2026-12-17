package com.ssinkevich.kbdswtchr.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.ssinkevich.kbdswtchr.layout.Direction
import com.ssinkevich.kbdswtchr.layout.KeyboardLayouts
import com.ssinkevich.kbdswtchr.layout.LayoutPair
import com.ssinkevich.kbdswtchr.platform.IncomingText
import com.ssinkevich.kbdswtchr.platform.IncomingTexts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SwitcherUiState(
    val input: String = "",
    val output: String = "",
    val direction: Direction = Direction.FirstToSecond,
    /** False once the user picked a direction manually; [direction] then stays fixed. */
    val autoDetect: Boolean = true,
    val sourceLanguageTag: String = "",
    val targetLanguageTag: String = "",
    /** The app was opened from an editable text selection and can write the result back. */
    val canReplace: Boolean = false,
)

class SwitcherViewModel(private val savedState: SavedStateHandle) : ViewModel() {

    private val pair: LayoutPair = KeyboardLayouts.EnglishRussian

    private val _uiState = MutableStateFlow(
        compute(
            input = savedState[KEY_INPUT] ?: "",
            autoDetect = savedState[KEY_AUTO_DETECT] ?: true,
            previous = savedState.get<String>(KEY_DIRECTION)
                ?.let { name -> Direction.entries.firstOrNull { it.name == name } }
                ?: Direction.FirstToSecond,
            canReplace = savedState[KEY_CAN_REPLACE] ?: false,
        ),
    )
    val uiState: StateFlow<SwitcherUiState> = _uiState.asStateFlow()

    fun onInputChange(text: String) {
        val current = _uiState.value
        val autoDetect = current.autoDetect || text.isEmpty()
        update(compute(IncomingTexts.limit(text), autoDetect, current.direction, current.canReplace))
    }

    fun onIncomingText(incoming: IncomingText) {
        update(compute(incoming.text, autoDetect = true, _uiState.value.direction, incoming.canReplace))
    }

    /** Manually reverses the direction and turns auto-detection off. */
    fun onSwapDirection() {
        val current = _uiState.value
        update(compute(current.input, autoDetect = false, current.direction.reversed(), current.canReplace))
    }

    fun onAutoDetectChange(enabled: Boolean) {
        val current = _uiState.value
        update(compute(current.input, enabled, current.direction, current.canReplace))
    }

    fun onClear() {
        val current = _uiState.value
        update(compute("", autoDetect = true, current.direction, current.canReplace))
    }

    private fun compute(
        input: String,
        autoDetect: Boolean,
        previous: Direction,
        canReplace: Boolean,
    ): SwitcherUiState {
        // With nothing to go on (empty, digits only, a tie) keep the last direction so the
        // labels do not flicker while typing.
        val direction = if (autoDetect) pair.detect(input) ?: previous else previous
        return SwitcherUiState(
            input = input,
            output = pair.convert(input, direction),
            direction = direction,
            autoDetect = autoDetect,
            sourceLanguageTag = pair.source(direction).languageTag,
            targetLanguageTag = pair.target(direction).languageTag,
            canReplace = canReplace,
        )
    }

    private fun update(state: SwitcherUiState) {
        _uiState.value = state
        savedState[KEY_INPUT] = state.input
        savedState[KEY_AUTO_DETECT] = state.autoDetect
        savedState[KEY_DIRECTION] = state.direction.name
        savedState[KEY_CAN_REPLACE] = state.canReplace
    }

    private companion object {
        const val KEY_INPUT = "input"
        const val KEY_AUTO_DETECT = "auto_detect"
        const val KEY_DIRECTION = "direction"
        const val KEY_CAN_REPLACE = "can_replace"
    }
}
