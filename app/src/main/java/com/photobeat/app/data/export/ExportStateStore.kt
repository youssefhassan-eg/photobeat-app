package com.photobeat.app.data.export

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.photobeat.app.domain.export.ExportState
import com.photobeat.app.domain.export.ExportStatus
import kotlinx.coroutines.flow.first

private val Context.exportStore: DataStore<Preferences> by preferencesDataStore(name = "photobeat_export")

/**
 * Persistence for the export. Progress is deliberately not stored here: it belongs in
 * memory (see [ExportSession]). Only state changes and a slow heartbeat are written.
 */
class ExportStateStore(private val context: Context) {

    suspend fun load(): ExportState {
        val preferences = context.exportStore.data.first()
        return ExportState(
            status = preferences[KEY_STATUS]?.let { parseStatus(it) } ?: ExportStatus.IDLE,
            progress = preferences[KEY_PROGRESS] ?: 0,
            outputPath = preferences[KEY_OUTPUT],
            message = preferences[KEY_MESSAGE],
            songDurationMs = preferences[KEY_SONG_MS] ?: 0L,
            updatedAtMs = preferences[KEY_UPDATED] ?: 0L
        )
    }

    suspend fun save(state: ExportState) {
        context.exportStore.edit { preferences ->
            preferences[KEY_STATUS] = state.status.name
            preferences[KEY_PROGRESS] = state.progress
            state.outputPath?.let { preferences[KEY_OUTPUT] = it } ?: preferences.remove(KEY_OUTPUT)
            state.message?.let { preferences[KEY_MESSAGE] = it } ?: preferences.remove(KEY_MESSAGE)
            preferences[KEY_SONG_MS] = state.songDurationMs
            preferences[KEY_UPDATED] = state.updatedAtMs
        }
    }

    private fun parseStatus(value: String): ExportStatus? = try {
        ExportStatus.valueOf(value)
    } catch (error: IllegalArgumentException) {
        null
    }

    private companion object {
        val KEY_STATUS = stringPreferencesKey("status")
        val KEY_PROGRESS = intPreferencesKey("progress")
        val KEY_OUTPUT = stringPreferencesKey("output_path")
        val KEY_MESSAGE = stringPreferencesKey("message")
        val KEY_SONG_MS = longPreferencesKey("song_ms")
        val KEY_UPDATED = longPreferencesKey("updated_at")
    }
}
