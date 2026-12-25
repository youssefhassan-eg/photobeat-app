package com.photobeat.app.data.export

import com.photobeat.app.domain.export.ExportState
import com.photobeat.app.domain.export.ExportStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The single owner of the export state. One instance lives in the app container and is
 * shared by the service and the screens, so there is never a second opinion about what the
 * export is doing.
 *
 * Progress stays in memory: it is a screen value, not a stored fact. Only state changes are
 * persisted, plus a slow heartbeat so a killed service can be detected later.
 */
class ExportSession(private val store: ExportStateStore) {

    private val _state = MutableStateFlow(ExportState())
    val state: StateFlow<ExportState> = _state.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private var runId: Long = 0L

    suspend fun restore() {
        val stored = store.load()
        val settled = when (stored.status) {
            // A finished or cancelled export is not something to reopen the app on. A failed
            // one is kept: the user has to hear that the export did not finish.
            ExportStatus.DONE, ExportStatus.CANCELLED -> stored.copy(status = ExportStatus.IDLE)
            ExportStatus.FAILED -> stored
            ExportStatus.RUNNING -> {
                val stale = System.currentTimeMillis() - stored.updatedAtMs > STALE_AFTER_MS
                if (stale) {
                    stored.copy(
                        status = ExportStatus.FAILED,
                        message = "التصدير اتقطع قبل ما يخلص. جرّب تاني.",
                        updatedAtMs = System.currentTimeMillis()
                    )
                } else {
                    stored
                }
            }
            ExportStatus.IDLE -> stored
        }
        _state.value = settled
        _progress.value = settled.progress
        if (settled != stored) store.save(settled)
    }

    fun newRun(songDurationMs: Long): Long {
        runId += 1
        _progress.value = 0
        return runId
    }

    suspend fun markRunning(token: Long, songDurationMs: Long) {
        if (token != runId) return
        val state = ExportState(
            status = ExportStatus.RUNNING,
            progress = 0,
            songDurationMs = songDurationMs,
            updatedAtMs = System.currentTimeMillis()
        )
        _state.value = state
        store.save(state)
    }

    fun reportProgress(token: Long, percent: Int) {
        if (token != runId) return
        val next = percent.coerceIn(0, 100)
        if (next > _progress.value) _progress.value = next
    }

    suspend fun finish(token: Long, status: ExportStatus, outputPath: String?, message: String?) {
        if (token != runId) return
        // Only a running export can settle; a late write never overwrites a finished one.
        if (_state.value.status != ExportStatus.RUNNING) return
        val current = _state.value
        val state = current.copy(
            status = status,
            progress = if (status == ExportStatus.DONE) 100 else _progress.value,
            outputPath = outputPath,
            message = message,
            updatedAtMs = System.currentTimeMillis()
        )
        _state.value = state
        store.save(state)
    }

    suspend fun heartbeat(token: Long) {
        if (token != runId) return
        val current = _state.value
        if (current.status != ExportStatus.RUNNING) return
        val state = current.copy(updatedAtMs = System.currentTimeMillis())
        _state.value = state
        store.save(state)
    }

    fun clearTerminal() {
        val current = _state.value
        if (current.status == ExportStatus.IDLE) return
        _state.value = current.copy(status = ExportStatus.IDLE, progress = 0, outputPath = null, message = null)
    }

    private companion object {
        const val STALE_AFTER_MS = 3 * 60 * 1000L
    }
}
