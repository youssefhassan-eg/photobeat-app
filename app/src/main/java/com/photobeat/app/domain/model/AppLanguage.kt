package com.photobeat.app.domain.model

/**
 * The languages the app speaks. [nativeName] is written the way its own readers write it, so the
 * language list can be recognised by someone who cannot read the language the app is showing.
 */
enum class AppLanguage(val code: String, val nativeName: String) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    SPANISH("es", "Español"),
    JAPANESE("ja", "日本語");

    val isRightToLeft: Boolean get() = this == ARABIC

    companion object {
        fun fromCode(code: String?): AppLanguage? = entries.firstOrNull { it.code == code }

        /** The language a phone is set to, when the app speaks it; anything else falls back to English. */
        fun forSystemLanguage(languageCode: String?): AppLanguage =
            fromCode(languageCode?.lowercase()?.substringBefore('-')) ?: ENGLISH
    }
}
