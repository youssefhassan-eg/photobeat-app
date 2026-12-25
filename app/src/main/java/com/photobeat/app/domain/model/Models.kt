package com.photobeat.app.domain.model

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

enum class SyncMode {
    EVEN,
    BEAT
}

enum class Transition {
    CUT,
    FADE
}

enum class VideoSize(val width: Int, val height: Int) {
    PORTRAIT_1080(1080, 1920),
    LANDSCAPE_1080(1920, 1080),
    SQUARE_1080(1080, 1080)
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class ColorFilter {
    ORIGINAL,
    BLACK_AND_WHITE,
    WARM,
    COOL,
    VINTAGE,
    HIGH_CONTRAST
}

enum class FrameShape {
    FULL,
    CIRCLE,
    ROUNDED,
    THIN_BORDER
}

enum class ZoomSpeed(val delta: Float) {
    NONE(0f),
    SLOW(0.06f),
    NORMAL(0.12f),
    FAST(0.2f)
}

@Parcelize
data class AppSettings(
    val syncMode: SyncMode = SyncMode.EVEN,
    val transition: Transition = Transition.CUT,
    val videoSize: VideoSize = VideoSize.PORTRAIT_1080,
    val initialPhotoMs: Long = 5_000L,
    val kenBurns: Boolean = true,
    val fps: Int = 30,
    val colorFilter: ColorFilter = ColorFilter.ORIGINAL,
    val frameShape: FrameShape = FrameShape.FULL,
    val vignette: Boolean = false,
    val gradient: Boolean = false,
    val zoomSpeed: ZoomSpeed = ZoomSpeed.NORMAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Null follows the phone's language; a chosen language always wins. */
    val appLanguage: AppLanguage? = null
) : Parcelable

data class AudioTrack(
    val uri: Uri,
    val displayName: String,
    val durationMs: Long
)

@Parcelize
data class PhotoRef(
    val uri: Uri,
    val displayName: String
) : Parcelable

/** Pure timing for one photo. Carries no image reference so it can be tested off-device. */
data class SlotTiming(
    val startMs: Long,
    val durationMs: Long,
    val zoomIn: Boolean
) {
    val endMs: Long get() = startMs + durationMs
}

data class DistributionPlan(
    val timings: List<SlotTiming>,
    val songDurationMs: Long,
    val droppedPhotos: Int,
    val beatCount: Int,
    val usedBeats: Boolean
) {
    val averageMs: Long
        get() = if (timings.isEmpty()) 0L else timings.sumOf { it.durationMs } / timings.size

    val totalMs: Long get() = timings.sumOf { it.durationMs }
}

data class BeatAnalysis(
    val durationMs: Long,
    val beatsMs: List<Long>,
    val bpm: Int,
    val confidence: Float
) {
    val isConfident: Boolean get() = confidence >= CONFIDENT_THRESHOLD

    companion object {
        const val CONFIDENT_THRESHOLD = 0.55f
        fun empty(durationMs: Long) = BeatAnalysis(durationMs, emptyList(), 0, 0f)
    }
}
