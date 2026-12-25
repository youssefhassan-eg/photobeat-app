package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage

/**
 * Deutsch: kurze Sätze, ein Gedanke pro Satz, zum Hören geschrieben.
 */
object GermanStrings : Strings {
    override val language = AppLanguage.GERMAN
    override val appName = "PhotoBeat"

    // Hauptbildschirm
    override val songSection = "Lied"
    override val noSong = "Noch kein Lied gewählt"
    override fun songStatus(name: String, duration: String) = "Lied: $name, $duration"
    override val chooseSong = "Lied wählen"
    override val photosSection = "Fotos"
    override val noPhotos = "Noch keine Fotos gewählt"
    override fun photoCount(count: Int) = when (count) {
        0 -> "Keine Fotos"
        1 -> "1 Foto"
        else -> "$count Fotos"
    }
    override val choosePhotos = "Fotos wählen"
    override fun videoLength(duration: String) = "Das Video wird etwa $duration lang"
    override val readingSong = "Das Lied wird gelesen"
    override val start = "Starten"
    override val startDisabledNoSongNoPhotos = "Starten, nicht verfügbar. Wähle zuerst ein Lied und Fotos"
    override val startDisabledNoSong = "Starten, nicht verfügbar. Wähle zuerst ein Lied"
    override val startDisabledNoPhotos = "Starten, nicht verfügbar. Wähle zuerst Fotos"
    override val startDisabledReading = "Starten, nicht verfügbar. Das Lied wird noch gelesen"
    override val startDisabledUnreadableSong = "Starten, nicht verfügbar. Dieses Lied konnte nicht gelesen werden"
    override fun songReady(duration: String) = "Lied bereit, $duration"
    override fun photosAdded(count: Int) = when (count) {
        1 -> "1 Foto hinzugefügt"
        else -> "$count Fotos hinzugefügt"
    }
    override val myProjects = "Meine Projekte"
    override val myProjectsSpoken = "Meine Projekte, Schaltfläche, die Videos, die du erstellt hast"
    override val usageGuide = "Anleitung"
    override val usageGuideSpoken = "Anleitung, Schaltfläche, Schritt für Schritt erklärt"
    override val aboutApp = "Über die App"
    override val aboutAppSpoken = "Über die App, Schaltfläche, Informationen zur App und ihrer Version"
    override val lastError = "Letzter Fehler"
    override val lastErrorSummary = "Beim letzten Schließen der App wurde ein Fehler aufgezeichnet"
    override val readLastError = "Text des letzten Fehlers lesen"
    override val shareLastError = "Fehlertext teilen"
    override val clearLastError = "Fehlertext löschen"
    override val shareErrorChooser = "Fehlertext teilen"

    // Einstellungen
    override val settingsTitle = "Video-Einstellungen"
    override val themeSection = "Erscheinungsbild"
    override val themeSystem = "Automatisch"
    override val themeLight = "Hell"
    override val themeDark = "Dunkel"
    override val languageSection = "Sprache der App"
    override val languageSelectedMark = "ausgewählt"
    override val videoSizeSection = "Videogröße"
    override val distributionSection = "Verteilung"
    override val transitionSection = "Übergang"
    override val colorFilterSection = "Farbfilter"
    override val shapeSection = "Form des Fotos"
    override val overlaysSection = "Ebenen auf dem Foto"
    override val vignetteOption = "Sanfte Abdunklung an den Rändern"
    override val gradientOption = "Sanfter Farbverlauf"
    override val zoomSection = "Zoomgeschwindigkeit"
    override val photoDurationSection = "Startlänge jedes Fotos"
    override val previewSection = "Vorschau"
    override val previewEmpty = "Wähle ein Foto, um die Vorschau zu sehen."
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("Vorschau: $filter, $shape")
        if (vignette) parts.append(", mit abgedunkelten Rändern")
        if (gradient) parts.append(", mit Farbverlauf")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label, Option, ausgewählt" else "$label, Option, nicht ausgewählt"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name, Sprache, ausgewählt" else "$name, Sprache"
    override val next = "Weiter"
    override val back = "Zurück"
    override val selectedState = "ausgewählt"
    override val notSelectedState = "nicht ausgewählt"

    override val syncEven = "Gleichmäßig"
    override val syncBeat = "Auf den Takt"
    override val transitionCut = "Schnitt"
    override val transitionFade = "Überblendung"
    override val sizePortrait = "9:16 hochkant"
    override val sizeLandscape = "16:9 quer"
    override val sizeSquare = "1:1 quadratisch"
    override val filterOriginal = "Original"
    override val filterBlackAndWhite = "Schwarzweiß"
    override val filterWarm = "Warm"
    override val filterCool = "Kühl"
    override val filterVintage = "Alt"
    override val filterHighContrast = "Hoher Kontrast"
    override val shapeFull = "Vollbild"
    override val shapeCircle = "Kreis"
    override val shapeRounded = "Abgerundete Ecken"
    override val shapeThinBorder = "Dünner farbiger Rahmen"
    override val zoomStill = "Unbewegt"
    override val zoomSlow = "Langsamer"
    override val zoomNormal = "Normal"
    override val zoomFast = "Schneller"

    override fun number(value: Int) = value.toString()
    override fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "$minutes Minute${plural(minutes)} $seconds Sekunde${plural(seconds)}"
            minutes > 0 -> "$minutes Minute${plural(minutes)}"
            else -> "$seconds Sekunde${plural(seconds)}"
        }
    }
    override fun megabytes(bytes: Long) = "${kotlin.math.round(bytes / (1024.0 * 1024.0)).toInt()} MB"
    override fun percent(value: Int) = "$value %"

    private fun plural(count: Long) = if (count == 1L) "" else "n"

    // Verteilung
    override val distributionTitle = "Fotos verteilen"
    override val noPhotosYet = "Noch keine Fotos gewählt"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)} auf $song. Jedes Foto etwa $average"
    override val distributeEvenly = "Gleichmäßig verteilen"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "Foto $index von $total, Dauer $duration"
    override fun photoNumber(index: String) = "Foto $index"
    override fun durationBecame(duration: String) = "Die Dauer ist jetzt $duration"
    override fun photoOf(index: String, total: String) = "Foto $index von $total"
    override fun durationLabel(duration: String) = "Dauer: $duration"
    override val addSecond = "Eine Sekunde dazu"
    override val removeSecond = "Eine Sekunde weniger"
    override val moveUp = "Nach oben"
    override val moveDown = "Nach unten"
    override val deletePhoto = "Foto löschen"
    override val done = "Fertig"

    // Export und Ergebnis
    override val exportStarted = "Export gestartet"
    override val exportingTitle = "Das Video wird vorbereitet"
    override val videoReady = "Das Video ist fertig"
    override fun durationValue(duration: String) = "Dauer $duration"
    override fun sizeValue(size: String) = "Größe $size"
    override val savedToGallery = "In der Galerie gespeichert"
    override val savedAlreadySpoken = "In Galerie speichern, bereits gespeichert"
    override val needsStoragePermission = "Zum Speichern in der Galerie wird die Speicherberechtigung gebraucht"
    override val nothingToShare = "Es gibt keine Datei zum Teilen"
    override val shareChooser = "Video teilen"
    override val startNewVideo = "Neues Video starten"

    // Projekte
    override val projectsTitle = "Meine Projekte"
    override val noProjects = "Noch keine Projekte"
    override val noProjectsHint = "Jedes Video, das du erstellst, erscheint hier. Du kannst es öffnen, teilen oder löschen."
    override fun deleteProjectQuestion(name: String) = "$name löschen?"
    override val deleteProjectBody = "Das Video wird endgültig aus der App gelöscht. Die Kopie in deiner Galerie bleibt bestehen."
    override fun deletedAnnouncement(name: String) = "$name gelöscht"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name, $duration, $size, $date"
    override val cannotOpenVideo = "Dieses Video konnte nicht geöffnet werden"
    override val noSharingApp = "Keine App kann das Video teilen"
    override val cannotDeleteVideo = "Dieses Video konnte nicht gelöscht werden"
    override fun openingAnnouncement(name: String) = "$name wird geöffnet"
    override val shareChooserAnnouncement = "Die Teilen-Optionen werden geöffnet"

    // Über die App und Anleitung
    override val aboutTitle = "Über die App"
    override val aboutParagraphs = listOf(
        "PhotoBeat macht aus einem Lied und einer Reihe deiner Fotos ein einziges Video. Du wählst " +
            "das Lied, du wählst die Fotos, die App verteilt die Fotos über die Länge des Liedes und " +
            "erzeugt dann eine Videodatei, die du auf deinem Telefon findest.",
        "Die App ist von Anfang an für Screenreader gebaut: Jede Schaltfläche hat einen gesprochenen " +
            "Namen, jeder Schritt sagt dir, was passiert ist, und du musst nie auf den Bildschirm sehen.",
        "Die App braucht kein Konto und kein Internet und lädt deine Fotos oder Lieder nirgendwohin " +
            "hoch. Alle Arbeit geschieht in deinem Telefon, und du kannst sie ohne Verbindung nutzen.",
        "Du kannst die Fotos gleichmäßig verteilen oder auf die Schläge des Liedes, wenn der Rhythmus klar ist.",
        "Du kannst auch die Reihenfolge und die Länge der Fotos ändern und vor dem Export Farbeffekte " +
            "oder einen Rahmen um das Foto legen."
    )
    override val aboutMaker = "Von Yousef Hassan"
    override val aboutVersionPrefix = "Version"
    override val guideTitle = "Anleitung"
    override val guideSections = listOf(
        GuideSection(
            "Erster Schritt: das Lied wählen",
            listOf("Drücke die Schaltfläche Lied wählen und nimm dann eine Audiodatei von deinem Telefon. Die App liest die Länge des Liedes und sagt sie dir, wenn sie fertig ist.")
        ),
        GuideSection(
            "Zweiter Schritt: die Fotos wählen",
            listOf("Drücke die Schaltfläche Fotos wählen und nimm dann die Fotos, die du willst. Du kannst viele Fotos wählen, und die App sagt dir, wie viele es sind.")
        ),
        GuideSection(
            "Dritter Schritt: die Fotos verteilen",
            listOf(
                "Drücke die Schaltfläche Starten, um den Bildschirm zum Verteilen zu öffnen. Dort findest du jedes Foto und wie lange es zu sehen ist.",
                "Du kannst die Fotos umsortieren, eines löschen oder ein Foto länger und kürzer machen. Es gibt auch eine Schaltfläche, die die Längen gleichmäßig verteilt.",
                "Wenn du in den Einstellungen auf den Takt gewählt hast und die App keinen klaren Rhythmus findet, sagt sie es dir und verteilt die Fotos gleichmäßig."
            )
        ),
        GuideSection(
            "Vierter Schritt: die Einstellungen",
            listOf(
                "Im Bildschirm der Einstellungen stellst du die Videogröße, den Übergang zwischen den Fotos und die Startlänge jedes Fotos ein.",
                "Du stellst auch den Farbfilter, die Form des Fotos, die Abdunklung oder den Farbverlauf und die Zoomgeschwindigkeit ein. Standard ist dein Originalfoto ohne Effekte.",
                "Der Bildschirm der Einstellungen zeigt eine Vorschau deines ersten Fotos so, wie du es gewählt hast, vor dem Export."
            )
        ),
        GuideSection(
            "Fünfter Schritt: der Export",
            listOf(
                "Drücke die Schaltfläche Weiter, um den Export zu starten. Die App sagt den Fortschritt bei einem Viertel, der Hälfte, drei Vierteln und am Ende an.",
                "Du kannst die App während des Exports verlassen. Die Arbeit läuft im Hintergrund weiter, mit einer Mitteilung zum Fortschritt."
            )
        ),
        GuideSection(
            "Sechster Schritt: das Ergebnis",
            listOf(
                "Wenn es fertig ist, kommt der Ergebnisbildschirm, in dem du das Video in der Galerie speichern oder teilen kannst.",
                "Jedes Video kommt automatisch zu Meine Projekte, mit Dauer, Größe und Datum, und du kannst es von dort öffnen, teilen oder löschen."
            )
        )
    )

    // Meldungen
    override val errorExportStopped = "Der Export wurde angehalten. Versuche es erneut."
    override val errorExportInterrupted = "Der Export wurde vor dem Ende unterbrochen. Versuche es erneut."
    override val errorCannotReadSong = "Dieses Lied konnte nicht gelesen werden. Versuche eine andere Audiodatei."
    override val errorCannotComputeDistribution = "Die Verteilung konnte nicht berechnet werden. Prüfe, ob das Lied und die Fotos noch auf dem Telefon sind."
    override val errorCannotStartExport = "Der Export konnte auf diesem Gerät nicht starten. Schließe die App, öffne sie wieder und versuche es erneut."
    override val errorCannotSaveToGallery = "Das Speichern in der Galerie ist fehlgeschlagen."
    override val noticeBeatDetectionFailed = "Die Takterkennung hat bei diesem Lied nicht funktioniert, die Fotos werden deshalb gleichmäßig verteilt."
    override val noticeNoClearBeat = "Ich habe in diesem Lied keinen klaren Rhythmus gefunden, ich verteile die Fotos deshalb gleichmäßig."
    override fun noticeMorePhotosThanSong(count: Int) =
        "Es gibt mehr Fotos, als das Lied aufnehmen kann, deshalb werden nur ${photoCount(count)} verwendet."
    override val noticeDistributionAdjusted = "Die Verteilung wurde an die Länge des Liedes angepasst."
    override val noticeDistributionEvened = "Die Verteilung wurde gleichmäßig gemacht."
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "Das Video ist $video lang und das Lied $song. Versuche den Export erneut."
    override val defaultVideoName = "Video"
    override val defaultSongName = "Lied"
    override val defaultPhotoName = "Foto"
    override val defaultFileName = "Datei"

    override val notificationChannelName = "Videoexport"
    override val notificationTitle = "Das Video wird vorbereitet"
    override val notificationCancel = "Abbrechen"
    override val errorIoFileNotFound = "Eine der Dateien wurde nicht gefunden. Prüfe, ob das Lied und die Fotos noch auf dem Telefon sind."
    override val errorIoNoPermission = "Die App kann eine der Dateien nicht lesen."
    override val errorDecodingFailed = "Eine Datei konnte nicht gelesen werden. Versuche ein anderes Foto oder Lied."
    override val errorEncodingFailed = "Dieses Gerät kann das Video in dieser Größe nicht kodieren. Versuche eine kleinere Größe."
    override val errorExportFailed = "Der Export wurde angehalten. Versuche es erneut."
    override val errorExportTimeout = "Der Export hat länger gedauert als erlaubt. Versuche ein kürzeres Video."
    override val exportCancelledMessage = "Der Export wurde abgebrochen."

    // Gemeinsam
    override val cancel = "Abbrechen"
    override val retry = "Erneut versuchen"
    override val delete = "Löschen"
    override val share = "Teilen"
    override val open = "Öffnen"
    override val saveToGallery = "In Galerie speichern"
}
