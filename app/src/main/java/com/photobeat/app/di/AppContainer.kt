package com.photobeat.app.di

import android.content.Context
import com.photobeat.app.data.SessionStore
import com.photobeat.app.data.project.ProjectStore
import com.photobeat.app.data.SettingsRepository
import com.photobeat.app.data.export.ExportController
import com.photobeat.app.data.export.ExportSession
import com.photobeat.app.data.export.ExportStateStore
import com.photobeat.app.engine.BeatDetector
import com.photobeat.app.data.export.ExportRunner
import androidx.media3.common.util.UnstableApi

/**
 * One container, built once in [com.photobeat.app.PhotoBeatApp] and handed to the screens
 * and the export service. No singletons, no global state, no hidden second instances.
 */
@androidx.annotation.OptIn(UnstableApi::class)
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val settingsRepository = SettingsRepository(appContext)
    val sessionStore = SessionStore(appContext)
    val projectStore = ProjectStore(appContext)
    val beatDetector = BeatDetector(appContext)
    val exportStateStore = ExportStateStore(appContext)
    val exportSession = ExportSession(exportStateStore)
    val exportRunner = ExportRunner(appContext, exportSession)
    val exportController = ExportController(appContext, exportRunner)
}
