package com.photobeat.app.data.export

import android.content.Context
import android.os.Build
import com.photobeat.app.CrashLog
import androidx.media3.common.util.UnstableApi
import com.photobeat.app.domain.export.ExportRequest
import com.photobeat.app.service.ExportService

/**
 * Starts and cancels the export; the screens never talk to the encoder themselves.
 *
 * The foreground service is tried first, because it survives the app leaving the screen. If
 * Android refuses to start it at all, the export runs inside the app process instead, so the
 * button always does something. Either way the failure is recorded for the user to send.
 */
@androidx.annotation.OptIn(UnstableApi::class)
class ExportController(
    private val context: Context,
    private val runner: ExportRunner
) {

    fun start(request: ExportRequest) {
        val intent = ExportService.startIntent(context, request)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (error: Throwable) {
            CrashLog.record(context, "بدء خدمة التصدير", error)
            runner.start(request)
        }
    }

    fun cancel() {
        runCatching { context.startService(ExportService.cancelIntent(context)) }
        runner.cancel()
    }
}
