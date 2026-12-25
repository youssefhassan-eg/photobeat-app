package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage

/**
 * Français : des phrases courtes, une idée par phrase, écrites pour être entendues.
 */
object FrenchStrings : Strings {
    override val language = AppLanguage.FRENCH
    override val appName = "PhotoBeat"

    // Écran principal
    override val songSection = "Chanson"
    override val noSong = "Aucune chanson choisie"
    override fun songStatus(name: String, duration: String) = "Chanson : $name, $duration"
    override val chooseSong = "Choisir une chanson"
    override val photosSection = "Photos"
    override val noPhotos = "Aucune photo choisie"
    override fun photoCount(count: Int) = when (count) {
        0 -> "Aucune photo"
        1 -> "1 photo"
        else -> "$count photos"
    }
    override val choosePhotos = "Choisir des photos"
    override fun videoLength(duration: String) = "La vidéo durera environ $duration"
    override val readingSong = "Lecture de la chanson"
    override val start = "Commencer"
    override val startDisabledNoSongNoPhotos = "Commencer, indisponible. Choisissez d'abord une chanson et des photos"
    override val startDisabledNoSong = "Commencer, indisponible. Choisissez d'abord une chanson"
    override val startDisabledNoPhotos = "Commencer, indisponible. Choisissez d'abord des photos"
    override val startDisabledReading = "Commencer, indisponible. La chanson est en cours de lecture"
    override val startDisabledUnreadableSong = "Commencer, indisponible. Cette chanson n'a pas pu être lue"
    override fun songReady(duration: String) = "Chanson prête, $duration"
    override fun photosAdded(count: Int) = when (count) {
        1 -> "1 photo ajoutée"
        else -> "$count photos ajoutées"
    }
    override val myProjects = "Mes projets"
    override val myProjectsSpoken = "Mes projets, bouton, les vidéos que vous avez créées"
    override val usageGuide = "Mode d'emploi"
    override val usageGuideSpoken = "Mode d'emploi, bouton, explications pas à pas"
    override val aboutApp = "À propos de l'application"
    override val aboutAppSpoken = "À propos de l'application, bouton, informations sur l'application et sa version"
    override val lastError = "Dernière erreur"
    override val lastErrorSummary = "Une erreur a été enregistrée à la dernière fermeture de l'application"
    override val readLastError = "Lire le texte de la dernière erreur"
    override val shareLastError = "Partager le texte de l'erreur"
    override val clearLastError = "Effacer le texte de l'erreur"
    override val shareErrorChooser = "Partager le texte de l'erreur"

    // Réglages
    override val settingsTitle = "Réglages de la vidéo"
    override val themeSection = "Apparence de l'application"
    override val themeSystem = "Automatique"
    override val themeLight = "Clair"
    override val themeDark = "Sombre"
    override val languageSection = "Langue de l'application"
    override val languageSelectedMark = "sélectionnée"
    override val videoSizeSection = "Taille de la vidéo"
    override val distributionSection = "Répartition"
    override val transitionSection = "Transition"
    override val colorFilterSection = "Filtre de couleur"
    override val shapeSection = "Forme de la photo"
    override val overlaysSection = "Calques sur la photo"
    override val vignetteOption = "Léger assombrissement des bords"
    override val gradientOption = "Léger dégradé de couleur"
    override val zoomSection = "Vitesse du zoom"
    override val photoDurationSection = "Durée de départ de chaque photo"
    override val previewSection = "Aperçu"
    override val previewEmpty = "Choisissez une photo pour voir l'aperçu."
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("Aperçu : $filter, $shape")
        if (vignette) parts.append(", avec bords assombris")
        if (gradient) parts.append(", avec un dégradé de couleur")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label, option, sélectionnée" else "$label, option, non sélectionnée"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name, langue, sélectionnée" else "$name, langue"
    override val next = "Suivant"
    override val back = "Retour"
    override val selectedState = "sélectionnée"
    override val notSelectedState = "non sélectionnée"

    override val syncEven = "Réparties également"
    override val syncBeat = "Sur le rythme"
    override val transitionCut = "Coupe"
    override val transitionFade = "Fondu"
    override val sizePortrait = "9:16 portrait"
    override val sizeLandscape = "16:9 paysage"
    override val sizeSquare = "1:1 carré"
    override val filterOriginal = "Original"
    override val filterBlackAndWhite = "Noir et blanc"
    override val filterWarm = "Chaud"
    override val filterCool = "Froid"
    override val filterVintage = "Ancien"
    override val filterHighContrast = "Contraste élevé"
    override val shapeFull = "Plein écran"
    override val shapeCircle = "Cercle"
    override val shapeRounded = "Coins arrondis"
    override val shapeThinBorder = "Fine bordure colorée"
    override val zoomStill = "Fixe"
    override val zoomSlow = "Plus lente"
    override val zoomNormal = "Normale"
    override val zoomFast = "Plus rapide"

    override fun number(value: Int) = value.toString()
    override fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "$minutes min $seconds s"
            minutes > 0 -> "$minutes min"
            else -> "$seconds s"
        }
    }
    override fun megabytes(bytes: Long) = "${kotlin.math.round(bytes / (1024.0 * 1024.0)).toInt()} Mo"
    override fun percent(value: Int) = "$value %"

    // Répartition
    override val distributionTitle = "Répartition des photos"
    override val noPhotosYet = "Aucune photo choisie"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)} sur $song. Chaque photo environ $average"
    override val distributeEvenly = "Répartir également"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "Photo $index sur $total, durée $duration"
    override fun photoNumber(index: String) = "Photo $index"
    override fun durationBecame(duration: String) = "La durée est maintenant $duration"
    override fun photoOf(index: String, total: String) = "Photo $index sur $total"
    override fun durationLabel(duration: String) = "Durée : $duration"
    override val addSecond = "Ajouter une seconde"
    override val removeSecond = "Retirer une seconde"
    override val moveUp = "Monter"
    override val moveDown = "Descendre"
    override val deletePhoto = "Supprimer la photo"
    override val done = "Terminé"

    // Export et résultat
    override val exportStarted = "Exportation lancée"
    override val exportingTitle = "Préparation de la vidéo"
    override val videoReady = "La vidéo est prête"
    override fun durationValue(duration: String) = "Durée $duration"
    override fun sizeValue(size: String) = "Taille $size"
    override val savedToGallery = "Enregistrée dans la galerie"
    override val savedAlreadySpoken = "Enregistrer dans la galerie, déjà enregistrée"
    override val needsStoragePermission = "L'autorisation de stockage est nécessaire pour enregistrer dans la galerie"
    override val nothingToShare = "Aucun fichier à partager"
    override val shareChooser = "Partager la vidéo"
    override val startNewVideo = "Commencer une nouvelle vidéo"

    // Projets
    override val projectsTitle = "Mes projets"
    override val noProjects = "Aucun projet pour le moment"
    override val noProjectsHint = "Chaque vidéo que vous créez apparaît ici. Vous pouvez l'ouvrir, la partager ou la supprimer."
    override fun deleteProjectQuestion(name: String) = "Supprimer $name ?"
    override val deleteProjectBody = "La vidéo sera supprimée définitivement de l'application. La copie dans votre galerie n'est pas touchée."
    override fun deletedAnnouncement(name: String) = "$name supprimée"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name, $duration, $size, $date"
    override val cannotOpenVideo = "Cette vidéo n'a pas pu être ouverte"
    override val noSharingApp = "Aucune application ne peut partager la vidéo"
    override val cannotDeleteVideo = "Cette vidéo n'a pas pu être supprimée"
    override fun openingAnnouncement(name: String) = "Ouverture de $name"
    override val shareChooserAnnouncement = "Ouverture des options de partage"

    // À propos et mode d'emploi
    override val aboutTitle = "À propos de l'application"
    override val aboutParagraphs = listOf(
        "PhotoBeat transforme une chanson et un ensemble de vos photos en une seule vidéo. Vous " +
            "choisissez la chanson, vous choisissez les photos, l'application répartit les photos " +
            "sur la durée de la chanson, puis produit un fichier vidéo que vous trouverez sur votre téléphone.",
        "L'application est conçue pour fonctionner avec un lecteur d'écran dès le premier instant : " +
            "chaque bouton a un nom parlé, chaque étape vous dit ce qui s'est passé, et vous n'avez " +
            "jamais besoin de regarder l'écran.",
        "L'application n'a besoin ni de compte ni d'internet, et elle n'envoie jamais vos photos ni " +
            "vos chansons ailleurs. Tout le travail se fait dans votre téléphone, et vous pouvez " +
            "l'utiliser hors connexion.",
        "Vous pouvez répartir les photos également, ou sur les temps de la chanson quand le rythme est clair.",
        "Vous pouvez aussi changer l'ordre et la durée des photos, et ajouter des effets de couleur " +
            "ou un cadre autour de la photo avant l'exportation."
    )
    override val aboutMaker = "Par Yousef Hassan"
    override val aboutVersionPrefix = "Version"
    override val guideTitle = "Mode d'emploi"
    override val guideSections = listOf(
        GuideSection(
            "Première étape : choisir la chanson",
            listOf("Appuyez sur le bouton choisir une chanson, puis prenez un fichier audio sur votre téléphone. L'application lit la durée de la chanson et vous la dit quand elle a terminé.")
        ),
        GuideSection(
            "Deuxième étape : choisir les photos",
            listOf("Appuyez sur le bouton choisir des photos, puis prenez les photos que vous voulez. Vous pouvez en choisir beaucoup, et l'application vous dit combien elle en a.")
        ),
        GuideSection(
            "Troisième étape : répartir les photos",
            listOf(
                "Appuyez sur le bouton commencer pour ouvrir l'écran de répartition. Vous y trouvez chaque photo et sa durée d'affichage.",
                "Vous pouvez changer l'ordre des photos, en supprimer une, ou allonger et raccourcir une photo. Un bouton répartit aussi les durées également.",
                "Si vous avez choisi sur le rythme dans les réglages et que l'application ne trouve pas de rythme clair, elle vous le dit et répartit les photos également."
            )
        ),
        GuideSection(
            "Quatrième étape : les réglages",
            listOf(
                "Dans l'écran des réglages, vous réglez la taille de la vidéo, la transition entre les photos et la durée de départ de chaque photo.",
                "Vous réglez aussi le filtre de couleur, la forme de la photo, l'assombrissement ou le dégradé, et la vitesse du zoom. Par défaut, la photo reste originale, sans effet.",
                "L'écran des réglages montre un aperçu de votre première photo telle que vous l'avez choisie, avant l'exportation."
            )
        ),
        GuideSection(
            "Cinquième étape : l'exportation",
            listOf(
                "Appuyez sur le bouton suivant pour lancer l'exportation. L'application annonce le progrès au quart, à la moitié, aux trois quarts et à la fin.",
                "Vous pouvez quitter l'application pendant l'exportation. Le travail continue en arrière-plan avec une notification de progrès."
            )
        ),
        GuideSection(
            "Sixième étape : le résultat",
            listOf(
                "À la fin, vous arrivez sur l'écran du résultat, où vous pouvez enregistrer la vidéo dans la galerie ou la partager.",
                "Chaque vidéo est ajoutée automatiquement à Mes projets, avec sa durée, sa taille et sa date, et vous pouvez l'ouvrir, la partager ou la supprimer depuis là."
            )
        )
    )

    // Messages
    override val errorExportStopped = "L'exportation s'est arrêtée. Réessayez."
    override val errorExportInterrupted = "L'exportation a été interrompue avant la fin. Réessayez."
    override val errorCannotReadSong = "Cette chanson n'a pas pu être lue. Essayez un autre fichier audio."
    override val errorCannotComputeDistribution = "La répartition n'a pas pu être calculée. Vérifiez que la chanson et les photos sont toujours sur le téléphone."
    override val errorCannotStartExport = "L'exportation n'a pas pu démarrer sur cet appareil. Fermez l'application, ouvrez-la et réessayez."
    override val errorCannotSaveToGallery = "L'enregistrement dans la galerie a échoué."
    override val noticeBeatDetectionFailed = "La détection du rythme n'a pas fonctionné sur cette chanson, les photos seront donc réparties également."
    override val noticeNoClearBeat = "Je n'ai pas trouvé de rythme clair dans cette chanson, je vais donc répartir les photos également."
    override fun noticeMorePhotosThanSong(count: Int) =
        "Il y a plus de photos que la chanson ne peut en contenir, donc seulement ${photoCount(count)} seront utilisées."
    override val noticeDistributionAdjusted = "La répartition a été ajustée à la durée de la chanson."
    override val noticeDistributionEvened = "La répartition a été faite également."
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "La vidéo dure $video et la chanson $song. Réessayez l'exportation."
    override val defaultVideoName = "Vidéo"
    override val defaultSongName = "Chanson"
    override val defaultPhotoName = "Photo"
    override val defaultFileName = "Fichier"

    override val notificationChannelName = "Exportation vidéo"
    override val notificationTitle = "Préparation de la vidéo"
    override val notificationCancel = "Annuler"
    override val errorIoFileNotFound = "Un des fichiers est introuvable. Vérifiez que la chanson et les photos sont toujours sur le téléphone."
    override val errorIoNoPermission = "L'application ne peut pas lire un des fichiers."
    override val errorDecodingFailed = "Un fichier n'a pas pu être lu. Essayez une autre photo ou une autre chanson."
    override val errorEncodingFailed = "Cet appareil ne peut pas encoder la vidéo à cette taille. Essayez une taille plus petite."
    override val errorExportFailed = "L'exportation s'est arrêtée. Réessayez."
    override val errorExportTimeout = "L'exportation a pris plus de temps que permis. Essayez une vidéo plus courte."
    override val exportCancelledMessage = "L'exportation a été annulée."

    // Commun
    override val cancel = "Annuler"
    override val retry = "Réessayer"
    override val delete = "Supprimer"
    override val share = "Partager"
    override val open = "Ouvrir"
    override val saveToGallery = "Enregistrer dans la galerie"
}
