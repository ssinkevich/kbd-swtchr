package com.ssinkevich.kbdswtchr.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle

class Clipboard(context: Context) {

    private val context = context.applicationContext
    private val manager = context.getSystemService(ClipboardManager::class.java)

    /**
     * Copies [text] flagged as sensitive, so Android 13+ hides it from the copy confirmation
     * overlay and keyboard clipboard suggestions. Older versions ignore the flag.
     */
    fun copy(label: CharSequence, text: CharSequence) {
        val clip = ClipData.newPlainText(label, text)
        clip.description.extras = PersistableBundle().apply {
            putBoolean(EXTRA_IS_SENSITIVE, true)
        }
        manager.setPrimaryClip(clip)
    }

    fun readText(): String? {
        val clip = manager.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()
    }

    private companion object {
        /** Value of `ClipDescription.EXTRA_IS_SENSITIVE`, which is API 33+. */
        const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
    }
}
