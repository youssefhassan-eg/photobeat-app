package com.photobeat.app

import android.app.Application
import com.photobeat.app.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PhotoBeatApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Installed first: a failure anywhere below is still recorded for the user to send.
        CrashLog.install(this)
        container = AppContainer(this)
        // Restores the export state once: an interrupted export becomes a clear failure,
        // and a finished one does not reopen the app on an old result.
        appScope.launch { runCatching { container.exportSession.restore() } }
    }
}
