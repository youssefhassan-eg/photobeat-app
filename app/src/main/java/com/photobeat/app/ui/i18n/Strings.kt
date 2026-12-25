package com.photobeat.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.photobeat.app.domain.model.AppLanguage

/**
 * Every word the user reads or hears, in one place. One implementation per language; the
 * screens never hold a sentence of their own, so adding a language is adding a file.
 */
interface Strings {
    /** Which language this catalogue speaks; dates and digits follow it. */
    val language: AppLanguage

    // Main screen
    val appName: String
    val songSection: String
    val noSong: String
    fun songStatus(name: String, duration: String): String
    val chooseSong: String
    val photosSection: String
    val noPhotos: String
    fun photoCount(count: Int): String
    val choosePhotos: String
    fun videoLength(duration: String): String
    val readingSong: String
    val start: String
    val startDisabledNoSongNoPhotos: String
    val startDisabledNoSong: String
    val startDisabledNoPhotos: String
    val startDisabledReading: String
    val startDisabledUnreadableSong: String
    fun songReady(duration: String): String
    fun photosAdded(count: Int): String
    val myProjects: String
    val myProjectsSpoken: String
    val usageGuide: String
    val usageGuideSpoken: String
    val aboutApp: String
    val aboutAppSpoken: String
    val lastError: String
    val lastErrorSummary: String
    val readLastError: String
    val shareLastError: String
    val clearLastError: String
    val shareErrorChooser: String

    // Settings
    val settingsTitle: String
    val themeSection: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val languageSection: String
    val languageSelectedMark: String
    val videoSizeSection: String
    val distributionSection: String
    val transitionSection: String
    val colorFilterSection: String
    val shapeSection: String
    val overlaysSection: String
    val vignetteOption: String
    val gradientOption: String
    val zoomSection: String
    val photoDurationSection: String
    val previewSection: String
    val previewEmpty: String
    fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String
    fun optionSpoken(label: String, selected: Boolean): String
    fun languageSpoken(name: String, selected: Boolean): String
    val next: String
    val back: String
    val selectedState: String
    val notSelectedState: String

    // Choices inside the settings
    val syncEven: String
    val syncBeat: String
    val transitionCut: String
    val transitionFade: String
    val sizePortrait: String
    val sizeLandscape: String
    val sizeSquare: String
    val filterOriginal: String
    val filterBlackAndWhite: String
    val filterWarm: String
    val filterCool: String
    val filterVintage: String
    val filterHighContrast: String
    val shapeFull: String
    val shapeCircle: String
    val shapeRounded: String
    val shapeThinBorder: String
    val zoomStill: String
    val zoomSlow: String
    val zoomNormal: String
    val zoomFast: String

    // Numbers and durations
    fun number(value: Int): String
    fun duration(ms: Long): String
    fun megabytes(bytes: Long): String
    fun percent(value: Int): String

    // Distribution
    val distributionTitle: String
    val noPhotosYet: String
    fun distributionSummary(count: Int, song: String, average: String): String
    val distributeEvenly: String
    fun slotSpoken(index: String, total: String, duration: String): String
    fun photoNumber(index: String): String
    fun durationBecame(duration: String): String
    fun photoOf(index: String, total: String): String
    fun durationLabel(duration: String): String
    val addSecond: String
    val removeSecond: String
    val moveUp: String
    val moveDown: String
    val deletePhoto: String
    val done: String

    // Export and result
    val exportStarted: String
    val exportingTitle: String
    val videoReady: String
    fun durationValue(duration: String): String
    fun sizeValue(size: String): String
    val savedToGallery: String
    val savedAlreadySpoken: String
    val needsStoragePermission: String
    val nothingToShare: String
    val shareChooser: String
    val startNewVideo: String

    // Projects
    val projectsTitle: String
    val noProjects: String
    val noProjectsHint: String
    fun deleteProjectQuestion(name: String): String
    val deleteProjectBody: String
    fun deletedAnnouncement(name: String): String
    fun spokenProject(name: String, duration: String, size: String, date: String): String
    val cannotOpenVideo: String
    val noSharingApp: String
    val cannotDeleteVideo: String
    fun openingAnnouncement(name: String): String
    val shareChooserAnnouncement: String

    // About and guide
    val aboutTitle: String
    val aboutParagraphs: List<String>
    val aboutMaker: String
    val aboutVersionPrefix: String
    val guideTitle: String
    val guideSections: List<GuideSection>

    // Messages the app speaks when something goes wrong or changes
    val errorExportStopped: String
    val errorExportInterrupted: String
    val errorCannotReadSong: String
    val errorCannotComputeDistribution: String
    val errorCannotStartExport: String
    val errorCannotSaveToGallery: String
    val noticeBeatDetectionFailed: String
    val noticeNoClearBeat: String
    fun noticeMorePhotosThanSong(count: Int): String
    val noticeDistributionAdjusted: String
    val noticeDistributionEvened: String
    fun warningVideoLongerThanSong(video: String, song: String): String
    val defaultVideoName: String
    val defaultSongName: String
    val defaultPhotoName: String
    val defaultFileName: String

    // What the export shows outside the app
    val notificationChannelName: String
    val notificationTitle: String
    val notificationCancel: String
    val errorIoFileNotFound: String
    val errorIoNoPermission: String
    val errorDecodingFailed: String
    val errorEncodingFailed: String
    val errorExportFailed: String
    val errorExportTimeout: String
    val exportCancelledMessage: String

    // Shared
    val cancel: String
    val retry: String
    val delete: String
    val share: String
    val open: String
    val saveToGallery: String
}

/** One heading and its paragraphs in the usage guide. */
data class GuideSection(val heading: String, val paragraphs: List<String>)

/** The catalogue in force. Screens read this instead of writing their own words. */
val LocalStrings = staticCompositionLocalOf<Strings> { ArabicStrings }

/** The words of the screen being drawn. */
val strings: Strings
    @Composable @ReadOnlyComposable
    get() = LocalStrings.current
