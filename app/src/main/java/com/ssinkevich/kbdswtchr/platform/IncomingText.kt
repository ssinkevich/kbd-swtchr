package com.ssinkevich.kbdswtchr.platform

import android.content.Intent

/** Text handed to the app by another app through the selection menu or the share sheet. */
data class IncomingText(
    val text: String,
    /** True when the caller accepts replacement text back (editable ACTION_PROCESS_TEXT). */
    val canReplace: Boolean,
)

object IncomingTexts {
    /**
     * Upper bound for any text the app accepts. Keeps conversion instant and the saved
     * instance state well below the Binder transaction limit.
     */
    const val MAX_LENGTH = 20_000

    fun limit(text: CharSequence): String =
        if (text.length <= MAX_LENGTH) text.toString() else text.subSequence(0, safeCut(text)).toString()

    /** Does not split a surrogate pair at the cut point. */
    private fun safeCut(text: CharSequence): Int =
        if (Character.isHighSurrogate(text[MAX_LENGTH - 1])) MAX_LENGTH - 1 else MAX_LENGTH

    fun from(intent: Intent?): IncomingText? {
        intent ?: return null
        return when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
                val readOnly = intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)
                text?.takeIf { it.isNotEmpty() }?.let { IncomingText(limit(it), canReplace = !readOnly) }
            }
            Intent.ACTION_SEND -> {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
                text?.takeIf { it.isNotEmpty() }?.let { IncomingText(limit(it), canReplace = false) }
            }
            else -> null
        }
    }
}
