package com.photobeat.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.ExportException
import com.photobeat.app.MainActivity
import com.photobeat.app.CrashLog
import com.photobeat.app.PhotoBeatApp
import com.photobeat.app.di.AppContainer
import com.photobeat.app.domain.export.ExportRequest
import com.photobeat.app.domain.export.ExportStatus
import com.photobeat.app.engine.VideoComposer
import com.photobeat.app.data.LanguageStore
import com.photobeat.app.ui.i18n.Catalogues
import com.photobeat.app.ui.i18n.Strings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Owns the export. The screens watch [com.photobeat.app.data.export.ExportSession]; leaving
 * or recreating a screen never stops the work, and the state survives the app being closed.
 */
@androidx.annotation.OptIn(UnstableApi::class)
class ExportService : Service() {

    /** What the notification and every failure message say, in the language in force. */
    private val words: Strings get() = Catalogues.of(LanguageStore(this).current())

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var container: AppContainer
    private var job: Job? = null
    private var composer: VideoComposer? = null
    private var token = 0L
    private var cancelled = false

    override fun onCreate() {
        super.onCreate()
        container = (application as PhotoBeatApp).container
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            when (intent?.action) {
                ACTION_CANCEL -> cancelExport()
                ACTION_START -> {
                    val request = androidx.core.content.IntentCompat.getParcelableExtra(
                        intent,
                        EXTRA_REQUEST,
                        ExportRequest::class.java
                    )
                    if (request != null) startExport(request) else stopSelf()
                }
            }
        } catch (error: Throwable) {
            // Nothing the system throws while starting the service may stop the app.
            scope.launch {
                runCatching {
                    container.exportSession.finish(
                        token,
                        ExportStatus.FAILED,
                        null,
                        words.errorCannotStartExport
                    )
                }
                runCatching { finishForeground() }
            }
        }
        return START_NOT_STICKY
    }

    /**
     * Android 15 ends a media processing service after six hours in a day. Stopping ourselves
     * turns that into a normal failure with a message instead of a system exception.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        cancelled = true
        composer?.cancel()
        job?.cancel()
        scope.launch {
            runCatching {
                container.exportSession.finish(
                    token,
                    ExportStatus.FAILED,
                    null,
                    words.errorExportTimeout
                )
            }
            runCatching { finishForeground() }
        }
    }

    private fun startExport(request: ExportRequest) {
        cancelled = false
        token = container.exportSession.newRun(request.songDurationMs)
        if (!startInForeground()) {
            // Android refused to keep the service in the foreground. Recorded above; the export
            // still has to happen, so it runs inside the app process instead.
            container.exportRunner.start(request)
            stopSelf()
            return
        }
        job?.cancel()
        job = scope.launch {
            container.exportSession.markRunning(token, request.songDurationMs)
            val heartbeat = launch {
                while (isActive) {
                    delay(HEARTBEAT_MS)
                    container.exportSession.heartbeat(token)
                }
            }
            val engine = VideoComposer(applicationContext).also { composer = it }
            try {
                val output = engine.compose(
                    slots = request.slots,
                    audio = request.audioUri.toUri(),
                    settings = request.settings,
                    onProgress = { percent ->
                        container.exportSession.reportProgress(token, percent)
                        updateNotification(container.exportSession.progress.value)
                    }
                )
                container.exportSession.finish(token, ExportStatus.DONE, output.absolutePath, null)
            } catch (cancelledJob: CancellationException) {
                throw cancelledJob
            } catch (exportError: ExportException) {
                if (!cancelled) {
                    container.exportSession.finish(token, ExportStatus.FAILED, null, messageFor(exportError))
                }
            } catch (error: Exception) {
                if (!cancelled) {
                    container.exportSession.finish(token, ExportStatus.FAILED, null, words.errorExportStopped)
                }
            } finally {
                heartbeat.cancel()
                finishForeground()
            }
        }
    }

    private fun cancelExport() {
        cancelled = true
        composer?.cancel()
        job?.cancel()
        scope.launch {
            runCatching {
                container.exportSession.finish(token, ExportStatus.CANCELLED, null, words.exportCancelledMessage)
            }
            runCatching { finishForeground() }
        }
    }

    private fun finishForeground() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startInForeground(): Boolean {
        val notification = buildNotification(0)
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
                )
                return true
            } catch (error: Throwable) {
                CrashLog.record(this, "نوع خدمة mediaProcessing", error)
            }
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
                return true
            } catch (error: Throwable) {
                CrashLog.record(this, "نوع خدمة dataSync", error)
            }
        }
        return try {
            startForeground(NOTIFICATION_ID, notification)
            true
        } catch (error: Throwable) {
            CrashLog.record(this, "startForeground", error)
            false
        }
    }

    private fun messageFor(error: ExportException): String = when (error.errorCode) {
        ExportException.ERROR_CODE_IO_FILE_NOT_FOUND -> words.errorIoFileNotFound
        ExportException.ERROR_CODE_IO_NO_PERMISSION -> words.errorIoNoPermission
        ExportException.ERROR_CODE_DECODING_FAILED -> words.errorDecodingFailed
        ExportException.ERROR_CODE_ENCODING_FAILED -> words.errorEncodingFailed
        else -> words.errorExportFailed
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(CHANNEL_ID, words.notificationChannelName, NotificationManager.IMPORTANCE_LOW)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(progress: Int): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancel = PendingIntent.getService(
            this,
            1,
            Intent(this, ExportService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(words.notificationTitle)
            .setContentText(words.percent(progress))
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setContentIntent(openApp)
            .addAction(0, words.notificationCancel, cancel)
            .build()
    }

    private fun updateNotification(progress: Int) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(progress))
    }

    companion object {
        const val ACTION_START = "com.photobeat.app.action.START_EXPORT"
        const val ACTION_CANCEL = "com.photobeat.app.action.CANCEL_EXPORT"
        const val EXTRA_REQUEST = "request"
        private const val CHANNEL_ID = "export"
        private const val NOTIFICATION_ID = 41
        private const val HEARTBEAT_MS = 30_000L

        fun startIntent(context: Context, request: ExportRequest): Intent =
            Intent(context, ExportService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_REQUEST, request)

        fun cancelIntent(context: Context): Intent =
            Intent(context, ExportService::class.java).setAction(ACTION_CANCEL)
    }
}
