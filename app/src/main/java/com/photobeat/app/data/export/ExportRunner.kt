package com.photobeat.app.data.export

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.ExportException
import com.photobeat.app.data.LanguageStore
import com.photobeat.app.domain.export.ExportRequest
import com.photobeat.app.domain.export.ExportStatus
import com.photobeat.app.engine.VideoComposer
import com.photobeat.app.ui.i18n.Catalogues
import com.photobeat.app.ui.i18n.Strings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Runs the export inside the app process, for the devices where Android refuses to put the
 * service in the foreground. The work, the progress and the result are the same; only the
 * lifetime is shorter, and the screen keeps itself awake while it runs.
 */
@UnstableApi
class ExportRunner(
    context: Context,
    private val session: ExportSession
) {
    private val appContext = context.applicationContext

    private val words: Strings get() = Catalogues.of(LanguageStore(appContext).current())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var composer: VideoComposer? = null
    private var token = 0L
    private var lastNotified = -1

    fun start(request: ExportRequest) {
        job?.cancel()
        composer?.cancel()
        token = session.newRun(request.songDurationMs)
        ensureChannel()
        lastNotified = -1
        notifyProgress(0)
        val engine = VideoComposer(appContext).also { composer = it }
        job = scope.launch {
            session.markRunning(token, request.songDurationMs)
            try {
                val output = engine.compose(
                    slots = request.slots,
                    audio = Uri.parse(request.audioUri),
                    settings = request.settings,
                    onProgress = { percent ->
                        session.reportProgress(token, percent)
                        notifyProgress(percent)
                    }
                )
                session.finish(token, ExportStatus.DONE, output.absolutePath, null)
                clearNotification()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exportError: ExportException) {
                session.finish(token, ExportStatus.FAILED, null, messageFor(exportError))
                clearNotification()
            } catch (error: Throwable) {
                session.finish(token, ExportStatus.FAILED, null, words.errorExportStopped)
                clearNotification()
            } finally {
                composer = null
            }
        }
    }

    fun cancel() {
        composer?.cancel()
        job?.cancel()
        clearNotification()
        if (token != 0L) {
            scope.launch {
                session.finish(token, ExportStatus.CANCELLED, null, words.exportCancelledMessage)
            }
        }
    }

    /** Keeps the progress visible when the user leaves the app while the export runs. */
    private fun notifyProgress(percent: Int) {
        if (percent < 100 && percent / 5 == lastNotified / 5) return
        lastNotified = percent
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching {
            val open = PendingIntent.getActivity(
                appContext,
                0,
                Intent(appContext, com.photobeat.app.MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_upload)
                .setContentTitle(words.notificationTitle)
                .setContentText(words.percent(percent))
                .setContentIntent(open)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, percent.coerceIn(0, 100), false)
                .build()
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun clearNotification() {
        runCatching { NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID) }
    }

    private fun ensureChannel() {
        // NotificationChannelCompat is safe below API 26, where channels do not exist.
        runCatching {
            val channel = NotificationChannelCompat
                .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(words.notificationChannelName)
                .build()
            NotificationManagerCompat.from(appContext).createNotificationChannel(channel)
        }
    }

    private fun messageFor(error: ExportException): String = when (error.errorCode) {
        ExportException.ERROR_CODE_IO_FILE_NOT_FOUND -> words.errorIoFileNotFound
        ExportException.ERROR_CODE_IO_NO_PERMISSION -> words.errorIoNoPermission
        ExportException.ERROR_CODE_DECODING_FAILED -> words.errorDecodingFailed
        ExportException.ERROR_CODE_ENCODING_FAILED -> words.errorEncodingFailed
        else -> words.errorExportStopped
    }

    private companion object {
        const val CHANNEL_ID = "export"
        const val NOTIFICATION_ID = 1002
    }
}
