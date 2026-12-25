package com.photobeat.app.ui

/** Arabic-Indic digits and spoken durations, so every label reads naturally in Arabic. */
object ArabicText {

    private val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun number(value: Int): String = value.toString().map { char ->
        if (char.isDigit()) digits[char - '0'] else char
    }.joinToString("")

    fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "${number(minutes.toInt())} دقيقة و${number(seconds.toInt())} ثانية"
            minutes > 0 -> "${number(minutes.toInt())} دقيقة"
            else -> "${number(seconds.toInt())} ثانية"
        }
    }

    fun percent(value: Int): String = "${number(value)}٪"

    fun megabytes(bytes: Long): String {
        val mb = (bytes / (1024.0 * 1024.0))
        val rounded = kotlin.math.round(mb).toInt()
        return "${number(rounded)} ميجا"
    }
}
