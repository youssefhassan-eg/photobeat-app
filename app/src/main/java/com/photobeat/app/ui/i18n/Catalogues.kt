package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage
import java.util.Locale

/**
 * The one place that turns a language into words. Everything that speaks to the user, in a
 * screen or in a background service, asks here, so a language added in one file is live everywhere.
 */
object Catalogues {

    fun of(language: AppLanguage): Strings = when (language) {
        AppLanguage.ARABIC -> ArabicStrings
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.FRENCH -> FrenchStrings
        AppLanguage.GERMAN -> GermanStrings
        AppLanguage.SPANISH -> SpanishStrings
        AppLanguage.JAPANESE -> JapaneseStrings
    }

    /**
     * The language in force: the one the user chose, or the phone's language when the app speaks
     * it, and English for anything else.
     */
    fun resolved(choice: AppLanguage?, phoneLanguage: String = Locale.getDefault().language): AppLanguage =
        choice ?: AppLanguage.forSystemLanguage(phoneLanguage)

    fun words(choice: AppLanguage?, phoneLanguage: String = Locale.getDefault().language): Strings =
        of(resolved(choice, phoneLanguage))
}
