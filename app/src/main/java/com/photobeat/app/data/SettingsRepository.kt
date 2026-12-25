package com.photobeat.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.photobeat.app.domain.model.AppLanguage
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.ColorFilter
import com.photobeat.app.domain.model.FrameShape
import com.photobeat.app.domain.model.ZoomSpeed
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.model.ThemeMode
import com.photobeat.app.domain.model.Transition
import com.photobeat.app.domain.model.VideoSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "photobeat_settings")

class SettingsRepository(private val context: Context) {

    val settings: Flow<AppSettings> = context.settingsStore.data.map { preferences ->
        AppSettings(
            syncMode = preferences[KEY_SYNC]?.let { runCatching { SyncMode.valueOf(it) }.getOrNull() } ?: SyncMode.EVEN,
            transition = preferences[KEY_TRANSITION]?.let { stored ->
                runCatching { Transition.valueOf(stored) }.getOrNull()
                    // Older builds stored the fade under its old name.
                    ?: if (stored == "DIP_BLACK") Transition.FADE else null
            } ?: Transition.FADE,
            videoSize = preferences[KEY_SIZE]?.let { runCatching { VideoSize.valueOf(it) }.getOrNull() } ?: VideoSize.PORTRAIT_1080,
            initialPhotoMs = (preferences[KEY_INITIAL_MS] ?: 5000).toLong(),
            kenBurns = preferences[KEY_KEN_BURNS] ?: true,
            fps = preferences[KEY_FPS] ?: 30,
            colorFilter = preferences[KEY_FILTER]?.let { runCatching { ColorFilter.valueOf(it) }.getOrNull() } ?: ColorFilter.ORIGINAL,
            frameShape = preferences[KEY_SHAPE]?.let { runCatching { FrameShape.valueOf(it) }.getOrNull() } ?: FrameShape.FULL,
            vignette = preferences[KEY_VIGNETTE] ?: false,
            gradient = preferences[KEY_GRADIENT] ?: false,
            zoomSpeed = preferences[KEY_ZOOM]?.let { runCatching { ZoomSpeed.valueOf(it) }.getOrNull() } ?: ZoomSpeed.NORMAL,
            themeMode = preferences[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            appLanguage = preferences[KEY_LANGUAGE]?.let { stored ->
                if (stored == LANGUAGE_SYSTEM) null else runCatching { AppLanguage.valueOf(stored) }.getOrNull()
            }
        )
    }

    suspend fun update(settings: AppSettings) {
        context.settingsStore.edit { preferences ->
            preferences[KEY_SYNC] = settings.syncMode.name
            preferences[KEY_TRANSITION] = settings.transition.name
            preferences[KEY_SIZE] = settings.videoSize.name
            preferences[KEY_INITIAL_MS] = settings.initialPhotoMs.toInt()
            preferences[KEY_KEN_BURNS] = settings.kenBurns
            preferences[KEY_FPS] = settings.fps
            preferences[KEY_FILTER] = settings.colorFilter.name
            preferences[KEY_SHAPE] = settings.frameShape.name
            preferences[KEY_VIGNETTE] = settings.vignette
            preferences[KEY_GRADIENT] = settings.gradient
            preferences[KEY_ZOOM] = settings.zoomSpeed.name
            preferences[KEY_THEME] = settings.themeMode.name
            preferences[KEY_LANGUAGE] = settings.appLanguage?.name ?: LANGUAGE_SYSTEM
        }
    }

    private companion object {
        val KEY_SYNC = stringPreferencesKey("sync_mode")
        val KEY_TRANSITION = stringPreferencesKey("transition")
        val KEY_SIZE = stringPreferencesKey("video_size")
        val KEY_INITIAL_MS = intPreferencesKey("initial_photo_ms")
        val KEY_KEN_BURNS = booleanPreferencesKey("ken_burns")
        val KEY_FPS = intPreferencesKey("fps")
        val KEY_FILTER = stringPreferencesKey("color_filter")
        val KEY_SHAPE = stringPreferencesKey("frame_shape")
        val KEY_VIGNETTE = booleanPreferencesKey("vignette")
        val KEY_GRADIENT = booleanPreferencesKey("gradient")
        val KEY_ZOOM = stringPreferencesKey("zoom_speed")
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_LANGUAGE = stringPreferencesKey("app_language")

        /** Nothing stored yet, or the user chose to follow the phone: both mean no fixed language. */
        const val LANGUAGE_SYSTEM = "SYSTEM"
    }
}
