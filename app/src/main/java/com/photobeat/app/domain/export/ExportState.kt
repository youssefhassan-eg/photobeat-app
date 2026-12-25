package com.photobeat.app.domain.export

enum class ExportStatus { IDLE, RUNNING, DONE, FAILED, CANCELLED }

/**
 * The export lives outside any screen: this is what survives a rotation, a screen change,
 * or the app being sent to the background.
 */
data class ExportState(
    val status: ExportStatus = ExportStatus.IDLE,
    val progress: Int = 0,
    val outputPath: String? = null,
    val message: String? = null,
    val songDurationMs: Long = 0L,
    val updatedAtMs: Long = 0L
) {
    val isRunning: Boolean get() = status == ExportStatus.RUNNING
}
