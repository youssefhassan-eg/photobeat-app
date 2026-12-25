package com.photobeat.app.data

import android.content.Context
import com.photobeat.app.domain.model.AppLanguage
import java.util.Locale

/**
 * The language in force, kept where a background service can read it without waiting for the
 * screens. The screens write it whenever the choice or the phone's language changes.
 */
class LanguageStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("photobeat_prefs", Context.MODE_PRIVATE)

    fun save(language: AppLanguage) {
        prefs.edit().putString(KEY, language.code).apply()
    }

    fun current(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY, null))
            ?: AppLanguage.forSystemLanguage(Locale.getDefault().language)

    private companion object {
        const val KEY = "ui_language"
    }
}
