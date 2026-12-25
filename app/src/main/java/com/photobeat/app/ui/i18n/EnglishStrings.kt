package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage

/**
 * English: short sentences, one idea each, written to be heard rather than read.
 */
object EnglishStrings : Strings {
    override val language = AppLanguage.ENGLISH
    override val appName = "PhotoBeat"

    // Main screen
    override val songSection = "Song"
    override val noSong = "No song chosen yet"
    override fun songStatus(name: String, duration: String) = "Song: $name, $duration"
    override val chooseSong = "Choose a song"
    override val photosSection = "Photos"
    override val noPhotos = "No photos chosen yet"
    override fun photoCount(count: Int) = when (count) {
        0 -> "No photos"
        1 -> "1 photo"
        else -> "$count photos"
    }
    override val choosePhotos = "Choose photos"
    override fun videoLength(duration: String) = "The video will be about $duration long"
    override val readingSong = "Reading the song"
    override val start = "Start"
    override val startDisabledNoSongNoPhotos = "Start, unavailable. Choose a song and photos first"
    override val startDisabledNoSong = "Start, unavailable. Choose a song first"
    override val startDisabledNoPhotos = "Start, unavailable. Choose photos first"
    override val startDisabledReading = "Start, unavailable. The song is still being read"
    override val startDisabledUnreadableSong = "Start, unavailable. This song could not be read"
    override fun songReady(duration: String) = "Song ready, $duration"
    override fun photosAdded(count: Int) = when (count) {
        1 -> "1 photo added"
        else -> "$count photos added"
    }
    override val myProjects = "My projects"
    override val myProjectsSpoken = "My projects, button, the videos you have made"
    override val usageGuide = "How to use"
    override val usageGuideSpoken = "How to use, button, step by step instructions"
    override val aboutApp = "About the app"
    override val aboutAppSpoken = "About the app, button, information about the app and its version"
    override val lastError = "Last error"
    override val lastErrorSummary = "An error was recorded the last time the app closed"
    override val readLastError = "Read the last error"
    override val shareLastError = "Share the error text"
    override val clearLastError = "Clear the error text"
    override val shareErrorChooser = "Share the error text"

    // Settings
    override val settingsTitle = "Video settings"
    override val themeSection = "App appearance"
    override val themeSystem = "Automatic"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val languageSection = "App language"
    override val languageSelectedMark = "selected"
    override val videoSizeSection = "Video size"
    override val distributionSection = "Distribution"
    override val transitionSection = "Transition"
    override val colorFilterSection = "Colour filter"
    override val shapeSection = "Photo shape"
    override val overlaysSection = "Layers on the photo"
    override val vignetteOption = "Soft shading at the edges"
    override val gradientOption = "Soft colour gradient"
    override val zoomSection = "Zoom speed"
    override val photoDurationSection = "Starting length of each photo"
    override val previewSection = "Preview"
    override val previewEmpty = "Choose a photo to see the preview."
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("Preview: $filter, $shape")
        if (vignette) parts.append(", with shaded edges")
        if (gradient) parts.append(", with a colour gradient")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label, option, selected" else "$label, option, not selected"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name, language, selected" else "$name, language"
    override val next = "Next"
    override val back = "Back"
    override val selectedState = "selected"
    override val notSelectedState = "not selected"

    override val syncEven = "Evenly"
    override val syncBeat = "On the beat"
    override val transitionCut = "Cut"
    override val transitionFade = "Fade"
    override val sizePortrait = "9:16 portrait"
    override val sizeLandscape = "16:9 landscape"
    override val sizeSquare = "1:1 square"
    override val filterOriginal = "Original"
    override val filterBlackAndWhite = "Black and white"
    override val filterWarm = "Warm"
    override val filterCool = "Cool"
    override val filterVintage = "Vintage"
    override val filterHighContrast = "High contrast"
    override val shapeFull = "Full screen"
    override val shapeCircle = "Circle"
    override val shapeRounded = "Rounded corners"
    override val shapeThinBorder = "Thin coloured border"
    override val zoomStill = "Still"
    override val zoomSlow = "Slower"
    override val zoomNormal = "Normal"
    override val zoomFast = "Faster"

    override fun number(value: Int) = value.toString()
    override fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "$minutes minute${plural(minutes)} $seconds second${plural(seconds)}"
            minutes > 0 -> "$minutes minute${plural(minutes)}"
            else -> "$seconds second${plural(seconds)}"
        }
    }
    override fun megabytes(bytes: Long) = "${kotlin.math.round(bytes / (1024.0 * 1024.0)).toInt()} MB"
    override fun percent(value: Int) = "$value%"

    private fun plural(count: Long) = if (count == 1L) "" else "s"

    // Distribution
    override val distributionTitle = "Photo distribution"
    override val noPhotosYet = "No photos chosen yet"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)} across $song. Each photo about $average"
    override val distributeEvenly = "Distribute evenly"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "Photo $index of $total, lasting $duration"
    override fun photoNumber(index: String) = "Photo $index"
    override fun durationBecame(duration: String) = "The length is now $duration"
    override fun photoOf(index: String, total: String) = "Photo $index of $total"
    override fun durationLabel(duration: String) = "Length: $duration"
    override val addSecond = "Add a second"
    override val removeSecond = "Remove a second"
    override val moveUp = "Move up"
    override val moveDown = "Move down"
    override val deletePhoto = "Delete the photo"
    override val done = "Done"

    // Export and result
    override val exportStarted = "Export started"
    override val exportingTitle = "Preparing the video"
    override val videoReady = "The video is ready"
    override fun durationValue(duration: String) = "Length $duration"
    override fun sizeValue(size: String) = "Size $size"
    override val savedToGallery = "Saved to the gallery"
    override val savedAlreadySpoken = "Save to gallery, already saved"
    override val needsStoragePermission = "Storage permission is needed to save to the gallery"
    override val nothingToShare = "There is no file to share"
    override val shareChooser = "Share the video"
    override val startNewVideo = "Start a new video"

    // Projects
    override val projectsTitle = "My projects"
    override val noProjects = "No projects yet"
    override val noProjectsHint = "Every video you make appears here. You can open it, share it or delete it."
    override fun deleteProjectQuestion(name: String) = "Delete $name?"
    override val deleteProjectBody = "The video will be deleted from the app for good. The copy in your gallery is not affected."
    override fun deletedAnnouncement(name: String) = "$name deleted"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name, $duration, $size, $date"
    override val cannotOpenVideo = "This video could not be opened"
    override val noSharingApp = "No app can share the video"
    override val cannotDeleteVideo = "This video could not be deleted"
    override fun openingAnnouncement(name: String) = "Opening $name"
    override val shareChooserAnnouncement = "Opening the share options"

    // About and guide
    override val aboutTitle = "About the app"
    override val aboutParagraphs = listOf(
        "PhotoBeat turns one song and a set of your photos into one video. You choose the song, " +
            "you choose the photos, the app spreads the photos across the length of the song, and " +
            "then it produces a video file you will find on your phone.",
        "The app is built to work with a screen reader from the first moment: every button has a " +
            "spoken name, every step tells you what happened, and you never need to look at the screen.",
        "The app needs no account and no internet, and it never uploads your photos or songs anywhere. " +
            "All the work happens inside your phone, and you can use it offline.",
        "You can spread the photos evenly, or on the beats of the song when the rhythm is clear.",
        "You can also change the order and length of the photos, and add colour effects or a frame " +
            "around the photo before exporting."
    )
    override val aboutMaker = "Made by Yousef Hassan"
    override val aboutVersionPrefix = "Version"
    override val guideTitle = "How to use"
    override val guideSections = listOf(
        GuideSection(
            "Step one: choose the song",
            listOf("Press the choose a song button, then pick an audio file from your phone. The app reads the song's length and tells you when it has finished.")
        ),
        GuideSection(
            "Step two: choose the photos",
            listOf("Press the choose photos button, then pick the photos you want. You can choose many photos, and the app tells you how many it has.")
        ),
        GuideSection(
            "Step three: distribute the photos",
            listOf(
                "Press the start button to open the distribution screen. There you find every photo and how long it shows.",
                "You can reorder the photos, delete one, or make one longer or shorter. There is also a button that spreads the lengths evenly.",
                "If you chose on the beat in the settings and the app finds no clear rhythm, it says so and spreads the photos evenly instead."
            )
        ),
        GuideSection(
            "Step four: the settings",
            listOf(
                "In the settings screen you set the video size, the transition between photos, and the starting length of each photo.",
                "You also set the colour filter, the photo shape, the shading or gradient, and the zoom speed. The default is your original photo with no effects.",
                "The settings screen shows a preview of your first photo as you have chosen it, before exporting."
            )
        ),
        GuideSection(
            "Step five: exporting",
            listOf(
                "Press the next button to start exporting. The app announces progress at a quarter, a half, three quarters, and when it is done.",
                "You can leave the app while it exports. The work continues in the background with a progress notification."
            )
        ),
        GuideSection(
            "Step six: the result",
            listOf(
                "When it finishes you get the result screen, where you can save the video to the gallery or share it.",
                "Every video is added to My projects automatically, with its length, size and date, and you can open it, share it or delete it from there."
            )
        )
    )

    // Messages
    override val errorExportStopped = "The export stopped. Please try again."
    override val errorExportInterrupted = "The export was interrupted before it finished. Please try again."
    override val errorCannotReadSong = "This song could not be read. Try another audio file."
    override val errorCannotComputeDistribution = "The distribution could not be worked out. Check that the song and photos are still on the phone."
    override val errorCannotStartExport = "The export could not start on this device. Close the app, open it again, and try once more."
    override val errorCannotSaveToGallery = "The video could not be saved to the gallery."
    override val noticeBeatDetectionFailed = "Beat detection did not work on this song, so the photos will be spread evenly."
    override val noticeNoClearBeat = "I could not find a clear rhythm in this song, so I will spread the photos evenly."
    override fun noticeMorePhotosThanSong(count: Int) =
        "There are more photos than the song can hold, so only ${photoCount(count)} will be used."
    override val noticeDistributionAdjusted = "The distribution was adjusted to match the song's length."
    override val noticeDistributionEvened = "The distribution was spread evenly."
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "The video is $video, and the song is $song. Try exporting again."
    override val defaultVideoName = "Video"
    override val defaultSongName = "Song"
    override val defaultPhotoName = "Photo"
    override val defaultFileName = "File"

    override val notificationChannelName = "Video export"
    override val notificationTitle = "Preparing the video"
    override val notificationCancel = "Cancel"
    override val errorIoFileNotFound = "One of the files was not found. Check that the song and photos are still on the phone."
    override val errorIoNoPermission = "The app cannot read one of the files."
    override val errorDecodingFailed = "One file could not be read. Try another photo or song."
    override val errorEncodingFailed = "This device cannot encode the video at this size. Try a smaller size."
    override val errorExportFailed = "The export stopped. Please try again."
    override val errorExportTimeout = "The export took longer than allowed. Try a shorter video."
    override val exportCancelledMessage = "The export was cancelled."

    // Shared
    override val cancel = "Cancel"
    override val retry = "Try again"
    override val delete = "Delete"
    override val share = "Share"
    override val open = "Open"
    override val saveToGallery = "Save to gallery"
}
