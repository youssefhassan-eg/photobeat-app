package com.photobeat.app.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.photobeat.app.PhotoBeatApp
import com.photobeat.app.data.SessionStore
import com.photobeat.app.data.project.Project
import com.photobeat.app.data.project.ProjectStore
import com.photobeat.app.data.SettingsRepository
import com.photobeat.app.data.export.ExportController
import com.photobeat.app.data.export.ExportSession
import com.photobeat.app.domain.export.ExportRequest
import com.photobeat.app.domain.export.ExportStatus
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.AudioTrack
import com.photobeat.app.domain.model.BeatAnalysis
import com.photobeat.app.domain.model.DistributionPlan
import com.photobeat.app.domain.model.PhotoRef
import com.photobeat.app.domain.model.PlannedSlot
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.schedule.AdaptiveScheduler
import com.photobeat.app.domain.schedule.DistributionEditor
import com.photobeat.app.engine.BeatDetector
import com.photobeat.app.ui.i18n.Catalogues
import com.photobeat.app.ui.i18n.Strings
import com.photobeat.app.engine.GallerySaver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PhotoBeatViewModel(application: Application) : AndroidViewModel(application) {

    enum class Screen { HOME, DISTRIBUTION, SETTINGS, EXPORTING, RESULT, PROJECTS, ABOUT, GUIDE }

    data class UiState(
        val screen: Screen = Screen.HOME,
        val audio: AudioTrack? = null,
        val photos: List<PhotoRef> = emptyList(),
        val settings: AppSettings = AppSettings(),
        val analysis: BeatAnalysis? = null,
        val analyzing: Boolean = false,
        val analysisNotice: String? = null,
        val plan: DistributionPlan? = null,
        val slots: List<PlannedSlot> = emptyList(),
        val planNotice: String? = null,
        val progress: Int = 0,
        val songDurationMs: Long = 0L,
        val outputFile: File? = null,
        val savedToGallery: Boolean = false,
        val savedAnnouncement: Boolean = false,
        val projects: List<Project> = emptyList(),
        val error: String? = null
    ) {
        val canStart: Boolean
            get() = audio != null &&
                audio.durationMs > 0L &&
                photos.isNotEmpty() &&
                !analyzing
    }

    private val container = (application as PhotoBeatApp).container
    private val settingsRepository: SettingsRepository = container.settingsRepository
    private val sessionStore: SessionStore = container.sessionStore
    private val projectStore: ProjectStore = container.projectStore
    private val beatDetector: BeatDetector = container.beatDetector
    private val exportSession: ExportSession = container.exportSession
    private val exportController: ExportController = container.exportController

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var planInvalidated = false

    /** The words in force: the chosen language, or the phone's when it is one the app speaks. */
    private val words: Strings
        get() = Catalogues.words(_state.value.settings.appLanguage)

    init {
        viewModelScope.launch {
            runCatching {
                settingsRepository.settings.collect { settings ->
                    _state.update { it.copy(settings = settings) }
                }
            }
        }
        // One source of truth for the export: the session that the service also writes to.
        viewModelScope.launch {
            runCatching {
                exportSession.state.collect { export ->
                    _state.update { current ->
                        when (export.status) {
                            ExportStatus.DONE -> if (current.screen == Screen.EXPORTING) {
                                export.outputPath?.let { path ->
                                    viewModelScope.launch {
                                        runCatching { verifyOutputDuration(File(path), export.songDurationMs) }
                                    }
                                    viewModelScope.launch {
                                        runCatching { registerProject(File(path), export.songDurationMs) }
                                    }
                                }
                                current.copy(
                                    screen = Screen.RESULT,
                                    progress = 100,
                                    outputFile = export.outputPath?.let { File(it) },
                                    songDurationMs = export.songDurationMs,
                                    error = null
                                )
                            } else {
                                current
                            }
                            ExportStatus.FAILED -> when {
                                current.screen == Screen.EXPORTING -> current.copy(
                                    screen = Screen.DISTRIBUTION,
                                    progress = 0,
                                    error = export.message ?: words.errorExportStopped
                                )
                                // Opening the app after the export died must say so; silence
                                // would look like the export never happened.
                                current.error == null -> current.copy(
                                    error = export.message ?: words.errorExportInterrupted
                                )
                                else -> current
                            }
                            ExportStatus.CANCELLED -> if (current.screen == Screen.EXPORTING) {
                                current.copy(screen = Screen.DISTRIBUTION, progress = 0, error = null)
                            } else {
                                current
                            }
                            else -> current
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                exportSession.progress.collect { percent ->
                    _state.update { it.copy(progress = percent) }
                }
            }
        }
        // Coming back to the app finds the song, the photos and the place he was in.
        viewModelScope.launch { runCatching { restoreSession() } }
        // Cleanup of old exports is deliberately off until Projects keeps its own copies:
        // deleting a video the user meant to keep is worse than a few megabytes of cache.
    }

    fun pickAudio(uri: Uri) {
        val context = getApplication<Application>()
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (error: Exception) {
            // The picker did not offer a persistent grant; the read still works this session.
        }
        val name = displayName(context, uri)
        _state.update {
            it.copy(
                audio = AudioTrack(uri, name, 0L),
                analysis = null,
                analyzing = true,
                analysisNotice = null,
                plan = null,
                slots = emptyList(),
                error = null
            )
        }
        analyzeSong(uri, name)
    }

    fun pickPhotos(uris: List<Uri>) {
        val context = getApplication<Application>()
        _state.update {
            it.copy(
                photos = uris.map { uri -> PhotoRef(uri, uri.lastPathSegment ?: words.defaultPhotoName) },
                plan = null,
                slots = emptyList(),
                planNotice = null
            )
        }
        viewModelScope.launch {
            // Reading a display name is a content provider query; with hundreds of photos it
            // belongs off the main thread.
            val refs = withContext(Dispatchers.IO) {
                uris.map { uri -> PhotoRef(uri, displayName(context, uri)) }
            }
            _state.update { it.copy(photos = refs) }
            saveSession()
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = _state.value
        val updated = transform(current.settings)
        val timingChanged = updated.syncMode != current.settings.syncMode ||
            updated.initialPhotoMs != current.settings.initialPhotoMs
        if (timingChanged) planInvalidated = true
        _state.update { it.copy(settings = updated) }
        viewModelScope.launch {
            runCatching { settingsRepository.update(updated) }
            saveSession()
        }
    }

    fun openDistribution() {
        if (!_state.value.canStart) return
        rebuildPlan(keepNotice = false)
        _state.update { it.copy(screen = Screen.DISTRIBUTION, error = null) }
        viewModelScope.launch { saveSession() }
    }

    fun openSettings() {
        if (_state.value.plan == null) rebuildPlan(keepNotice = false)
        _state.update { it.copy(screen = Screen.SETTINGS, error = null) }
        viewModelScope.launch { saveSession() }
    }

    fun goBack() {
        when (_state.value.screen) {
            Screen.HOME -> Unit
            Screen.PROJECTS, Screen.ABOUT, Screen.GUIDE ->
                _state.update { it.copy(screen = Screen.HOME, error = null) }
            Screen.DISTRIBUTION -> _state.update { it.copy(screen = Screen.HOME, error = null) }
            Screen.SETTINGS -> {
                if (planInvalidated) {
                    planInvalidated = false
                    rebuildPlan(keepNotice = false)
                }
                _state.update { it.copy(screen = Screen.DISTRIBUTION, error = null) }
            }
            Screen.EXPORTING -> _state.update { it.copy(screen = Screen.HOME, progress = 0) }
            Screen.RESULT -> startNew()
        }
        viewModelScope.launch { saveSession() }
    }

    private fun analyzeSong(uri: Uri, name: String) {
        viewModelScope.launch {
            // The whole analysis is guarded: a codec that refuses the file, a device that runs
            // out of memory, or anything else must end in a spoken message and even timing,
            // never in a stopped app.
            val analysis = try {
                beatDetector.analyze(uri)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                null
            }
            val durationMs = analysis?.durationMs?.takeIf { it > 0L }
                ?: try {
                    beatDetector.durationOf(uri)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Throwable) {
                    0L
                }
            if (durationMs <= 0L) {
                _state.update {
                    it.copy(
                        analyzing = false,
                        analysisNotice = null,
                        error = words.errorCannotReadSong
                    )
                }
                return@launch
            }
            val notice = if (analysis == null) {
                words.noticeBeatDetectionFailed
            } else {
                null
            }
            val safeAnalysis = analysis ?: BeatAnalysis.empty(durationMs)
            _state.update {
                it.copy(
                    audio = AudioTrack(uri, name, durationMs),
                    analysis = safeAnalysis,
                    analyzing = false,
                    analysisNotice = notice,
                    error = null
                )
            }
            saveSession()
        }
    }

    private fun rebuildPlan(keepNotice: Boolean) {
        val current = _state.value
        val audio = current.audio ?: return
        val analysis = current.analysis ?: BeatAnalysis.empty(audio.durationMs)
        val plan = try {
            AdaptiveScheduler.plan(
                photoCount = current.photos.size,
                songMs = audio.durationMs,
                beatsMs = analysis.beatsMs,
                beatConfident = analysis.isConfident,
                settings = current.settings
            )
        } catch (error: Throwable) {
            null
        }
        if (plan == null) {
            _state.update { it.copy(plan = null, slots = emptyList(), error = words.errorCannotComputeDistribution) }
            return
        }
        val slots = plan.timings.mapIndexedNotNull { index, timing ->
            val photo = current.photos.getOrNull(index) ?: return@mapIndexedNotNull null
            PlannedSlot(
                photo = photo,
                startMs = timing.startMs,
                durationMs = timing.durationMs,
                zoomIn = timing.zoomIn
            )
        }
        val notice = when {
            current.settings.syncMode == SyncMode.BEAT && !plan.usedBeats ->
                words.noticeNoClearBeat
            plan.droppedPhotos > 0 ->
                words.noticeMorePhotosThanSong(plan.timings.size)
            else -> if (keepNotice) current.planNotice else null
        }
        _state.update { it.copy(plan = plan, slots = slots, planNotice = notice) }
    }

    fun adjustSlot(index: Int, deltaMs: Long) {
        val current = _state.value
        val plan = current.plan ?: return
        if (index !in current.slots.indices) return
        val durations = current.slots.map { it.durationMs }
        val edited = try {
            DistributionEditor.adjust(durations, index, deltaMs, plan.songDurationMs)
        } catch (error: Throwable) {
            return
        }
        val notice = if (edited.rebalanced) words.noticeDistributionAdjusted else current.planNotice
        _state.update { it.copy(slots = rebuild(current.slots, edited.durations), planNotice = notice) }
    }

    fun moveSlot(index: Int, delta: Int) {
        val current = _state.value
        val target = index + delta
        if (index !in current.slots.indices || target !in current.slots.indices) return
        val slots = current.slots.toMutableList()
        val moved = slots.removeAt(index)
        slots.add(target, moved)
        _state.update { it.copy(slots = rebuild(slots, slots.map { slot -> slot.durationMs })) }
    }

    fun deleteSlot(index: Int) {
        val current = _state.value
        val plan = current.plan ?: return
        if (current.slots.size <= 1 || index !in current.slots.indices) return
        val slots = current.slots.toMutableList()
        slots.removeAt(index)
        val durations = try {
            DistributionEditor.rebalance(slots.map { it.durationMs }, plan.songDurationMs)
        } catch (error: Throwable) {
            slots.map { it.durationMs }
        }
        _state.update { it.copy(slots = rebuild(slots, durations)) }
    }

    fun distributeEvenly() {
        val current = _state.value
        val plan = current.plan ?: return
        if (current.slots.isEmpty()) return
        val even = plan.songDurationMs / current.slots.size
        val durations = MutableList(current.slots.size) { even }
        durations[durations.lastIndex] = plan.songDurationMs - even * (current.slots.size - 1)
        _state.update { it.copy(slots = rebuild(current.slots, durations), planNotice = words.noticeDistributionEvened) }
    }

    private fun rebuild(slots: List<PlannedSlot>, durations: List<Long>): List<PlannedSlot> {
        var start = 0L
        return durations.mapIndexedNotNull { index, duration ->
            val photo = slots.getOrNull(index)?.photo ?: return@mapIndexedNotNull null
            PlannedSlot(
                photo = photo,
                startMs = start,
                durationMs = duration.coerceAtLeast(0L),
                zoomIn = index % 2 == 0
            ).also { start += duration.coerceAtLeast(0L) }
        }
    }

    /** Leaving the settings screen: any setting that changes the timing is applied first. */
    fun startExportFromSettings() {
        if (planInvalidated) {
            planInvalidated = false
            rebuildPlan(keepNotice = false)
        }
        if (_state.value.plan == null) rebuildPlan(keepNotice = false)
        startExport()
    }

    fun startExport() {
        val current = _state.value
        val audio = current.audio ?: return
        if (current.slots.isEmpty()) return
        val request = ExportRequest(
            audioUri = audio.uri.toString(),
            slots = current.slots,
            songDurationMs = current.slots.sumOf { it.durationMs },
            settings = current.settings
        )
        val started = try {
            exportController.start(request)
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            false
        }
        if (!started) {
            _state.update {
                it.copy(
                    screen = Screen.DISTRIBUTION,
                    progress = 0,
                    error = words.errorCannotStartExport
                )
            }
            return
        }
        _state.update {
            it.copy(screen = Screen.EXPORTING, progress = 0, error = null, savedToGallery = false, savedAnnouncement = false)
        }
        viewModelScope.launch { saveSession() }
    }

    fun cancelExport() {
        runCatching { exportController.cancel() }
        _state.update { it.copy(screen = Screen.DISTRIBUTION, progress = 0) }
    }

    fun saveToGallery() {
        val file = _state.value.outputFile ?: return
        viewModelScope.launch {
            val saved = try {
                withContext(Dispatchers.IO) { GallerySaver.save(getApplication(), file) }
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                false
            }
            _state.update {
                if (saved) {
                    it.copy(savedToGallery = true, savedAnnouncement = true, error = null)
                } else {
                    it.copy(error = words.errorCannotSaveToGallery)
                }
            }
        }
    }

    fun openAbout() {
        _state.update { it.copy(screen = Screen.ABOUT, error = null) }
    }

    fun openGuide() {
        _state.update { it.copy(screen = Screen.GUIDE, error = null) }
    }

    fun openProjects() {
        _state.update { it.copy(screen = Screen.PROJECTS, error = null) }
        viewModelScope.launch { runCatching { loadProjects() } }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            val removed = runCatching { projectStore.delete(project) }.getOrDefault(false)
            if (!removed) {
                _state.update { it.copy(error = words.cannotDeleteVideo) }
            }
            runCatching { loadProjects() }
        }
    }

    private suspend fun loadProjects() {
        val projects = runCatching { projectStore.list() }.getOrDefault(emptyList())
        _state.update { it.copy(projects = projects) }
    }

    /** A finished video becomes a project the moment it exists. */
    private suspend fun registerProject(file: File, songMs: Long) {
        val songName = _state.value.audio?.displayName ?: words.defaultVideoName
        val project = runCatching { projectStore.add(file, songName, songMs) }.getOrNull() ?: return
        _state.update { it.copy(outputFile = projectStore.fileOf(project)) }
        loadProjects()
    }

    fun startNew() {
        exportSession.clearTerminal()
        sessionStore.clear()
        // Not cleared here: a finished video may belong to the Projects section, which keeps
        // its own durable copies. Cleanup waits until that separation exists.

        _state.update {
            UiState(settings = it.settings, screen = Screen.HOME)
        }
    }

    /**
     * A video that is shorter than the song is a silent failure: the user cannot watch it to
     * find out. Read the length back and say it when it does not match.
     */
    private suspend fun verifyOutputDuration(file: File, songMs: Long) {
        val actual = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = android.media.MediaMetadataRetriever()
                try {
                    retriever.setDataSource(file.absolutePath)
                    retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                } finally {
                    runCatching { retriever.release() }
                }
            }.getOrDefault(0L)
        }
        if (actual > 0L && songMs > 0L && kotlin.math.abs(actual - songMs) > 1_500L) {
            _state.update {
                it.copy(
                    error = words.warningVideoLongerThanSong(words.duration(actual), words.duration(songMs))
                )
            }
        }
    }


    private suspend fun saveSession() {
        val current = _state.value
        val audio = current.audio
        withContext(Dispatchers.IO) {
            if (audio == null) {
                sessionStore.clear()
            } else {
                sessionStore.save(
                    SessionStore.SavedSession(
                        audioUri = audio.uri.toString(),
                        audioName = audio.displayName,
                        durationMs = audio.durationMs,
                        photoUris = current.photos.map { it.uri.toString() },
                        // The edited distribution is part of what the user did; losing it on a
                        // process kill would silently undo his work.
                        slots = current.slots.map { slot ->
                            SessionStore.SavedSlot(
                                uri = slot.photo.uri.toString(),
                                startMs = slot.startMs,
                                durationMs = slot.durationMs,
                                zoomIn = slot.zoomIn
                            )
                        },
                        screen = current.screen.name
                    )
                )
            }
        }
    }

    private suspend fun restoreSession() {
        val saved = withContext(Dispatchers.IO) { sessionStore.load() } ?: return
        val context = getApplication<Application>()
        val audioUri = saved.audioUri?.let { Uri.parse(it) }
        val audioReadable = withContext(Dispatchers.IO) { isReadable(context, audioUri) }
        if (audioUri == null || !audioReadable) {
            withContext(Dispatchers.IO) { sessionStore.clear() }
            return
        }
        val readablePhotos = withContext(Dispatchers.IO) {
            saved.photoUris.map { Uri.parse(it) }.filter { uri -> isReadable(context, uri) }
        }
        val refs = withContext(Dispatchers.IO) {
            readablePhotos.map { uri -> PhotoRef(uri, displayName(context, uri)) }
        }
        _state.update {
            it.copy(
                audio = AudioTrack(audioUri, saved.audioName ?: words.defaultSongName, saved.durationMs),
                photos = refs,
                analyzing = saved.durationMs <= 0L
            )
        }
        if (saved.durationMs <= 0L) {
            analyzeSong(audioUri, saved.audioName ?: words.defaultSongName)
        } else {
            val screen = if (refs.isNotEmpty() && saved.screen == "DISTRIBUTION") Screen.DISTRIBUTION else Screen.HOME
            if (refs.isNotEmpty()) rebuildPlan(keepNotice = false)
            if (saved.slots.isNotEmpty()) {
                val byUri = refs.associateBy { it.uri.toString() }
                val restoredSlots = saved.slots.mapNotNull { slot ->
                    val photo = byUri[slot.uri] ?: return@mapNotNull null
                    PlannedSlot(
                        photo = photo,
                        startMs = slot.startMs,
                        durationMs = slot.durationMs,
                        zoomIn = slot.zoomIn
                    )
                }
                if (restoredSlots.isNotEmpty()) {
                    _state.update { it.copy(slots = restoredSlots) }
                }
            }
            _state.update { it.copy(screen = screen) }
        }
    }

    private fun isReadable(context: Context, uri: Uri?): Boolean {
        if (uri == null) return false
        return try {
            context.contentResolver.openInputStream(uri)?.use { true } ?: false
        } catch (error: Exception) {
            false
        }
    }

    private fun displayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: uri.lastPathSegment ?: words.defaultFileName
        } catch (error: Exception) {
            uri.lastPathSegment ?: words.defaultFileName
        }
    }
}
