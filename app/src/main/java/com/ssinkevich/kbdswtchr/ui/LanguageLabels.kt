package com.ssinkevich.kbdswtchr.ui

import java.util.Locale

/** "English", "Русский" in the user's own locale, derived from the layout's language tag. */
fun languageDisplayName(languageTag: String, displayLocale: Locale): String =
    Locale.forLanguageTag(languageTag)
        .getDisplayLanguage(displayLocale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(displayLocale) else it.toString() }

/** "EN", "RU". */
fun languageShortName(languageTag: String): String =
    Locale.forLanguageTag(languageTag).language.uppercase(Locale.ROOT)
