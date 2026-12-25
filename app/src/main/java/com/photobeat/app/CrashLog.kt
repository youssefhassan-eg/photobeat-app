package com.photobeat.app

import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records the last uncaught exception in a plain text file the user can read with TalkBack
 * and share, so a crash that only happens on one device can still be diagnosed.
 *
 * Everything here is best effort: recording a crash must never become a second crash.
 */
object CrashLog {

    private const val DIR_NAME = "crash"
    private const val FILE_NAME = "last-crash.txt"
    private const val MAX_CHARS = 60_000

    fun file(context: Context): File =
        File(File(context.filesDir, DIR_NAME).apply { runCatching { mkdirs() } }, FILE_NAME)

    fun read(context: Context): String? = runCatching {
        val file = file(context)
        if (file.exists() && file.length() > 0L) file.readText() else null
    }.getOrNull()

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { write(appContext, thread, error) }
            previous?.uncaughtException(thread, error)
        }
    }

    fun write(context: Context, thread: Thread, error: Throwable) {
        record(context, "انهيار التطبيق", error, threadName = thread.name)
    }

    /** Records a failure the app survived, so the user can still send it. */
    fun record(context: Context, label: String, error: Throwable) {
        record(context, label, error, threadName = Thread.currentThread().name)
    }

    private fun record(context: Context, label: String, error: Throwable, threadName: String) {
        val stack = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
        val whenText = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val header = buildString {
            appendLine("الوقت: $whenText")
            appendLine("النوع: $label")
            appendLine("إصدار التطبيق: ${versionName(context)} (${versionCode(context)})")
            appendLine("الجهاز: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("أندرويد: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("الخيط: $threadName")
            appendLine("الاستثناء: ${error.javaClass.name}")
            appendLine("الرسالة: ${error.message}")
            appendLine()
        }
        val text = (header + stack).take(MAX_CHARS)
        file(context).writeText(text)
    }

    private fun versionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
    }.getOrDefault("?")

    private fun versionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else info.versionCode.toLong()
    }.getOrDefault(0L)
}
