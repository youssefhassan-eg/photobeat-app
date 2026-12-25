package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage

/**
 * Español: frases cortas, una idea por frase, escritas para escucharse.
 */
object SpanishStrings : Strings {
    override val language = AppLanguage.SPANISH
    override val appName = "PhotoBeat"

    // Pantalla principal
    override val songSection = "Canción"
    override val noSong = "Todavía no hay canción elegida"
    override fun songStatus(name: String, duration: String) = "Canción: $name, $duration"
    override val chooseSong = "Elegir una canción"
    override val photosSection = "Fotos"
    override val noPhotos = "Todavía no hay fotos elegidas"
    override fun photoCount(count: Int) = when (count) {
        0 -> "Ninguna foto"
        1 -> "1 foto"
        else -> "$count fotos"
    }
    override val choosePhotos = "Elegir fotos"
    override fun videoLength(duration: String) = "El vídeo durará unos $duration"
    override val readingSong = "Leyendo la canción"
    override val start = "Empezar"
    override val startDisabledNoSongNoPhotos = "Empezar, no disponible. Elige primero una canción y fotos"
    override val startDisabledNoSong = "Empezar, no disponible. Elige primero una canción"
    override val startDisabledNoPhotos = "Empezar, no disponible. Elige primero fotos"
    override val startDisabledReading = "Empezar, no disponible. La canción se está leyendo"
    override val startDisabledUnreadableSong = "Empezar, no disponible. No se pudo leer esta canción"
    override fun songReady(duration: String) = "Canción lista, $duration"
    override fun photosAdded(count: Int) = when (count) {
        1 -> "1 foto añadida"
        else -> "$count fotos añadidas"
    }
    override val myProjects = "Mis proyectos"
    override val myProjectsSpoken = "Mis proyectos, botón, los vídeos que has creado"
    override val usageGuide = "Cómo se usa"
    override val usageGuideSpoken = "Cómo se usa, botón, explicación paso a paso"
    override val aboutApp = "Acerca de la aplicación"
    override val aboutAppSpoken = "Acerca de la aplicación, botón, información sobre la aplicación y su versión"
    override val lastError = "Último error"
    override val lastErrorSummary = "Se registró un error la última vez que se cerró la aplicación"
    override val readLastError = "Leer el texto del último error"
    override val shareLastError = "Compartir el texto del error"
    override val clearLastError = "Borrar el texto del error"
    override val shareErrorChooser = "Compartir el texto del error"

    // Ajustes
    override val settingsTitle = "Ajustes del vídeo"
    override val themeSection = "Aspecto de la aplicación"
    override val themeSystem = "Automático"
    override val themeLight = "Claro"
    override val themeDark = "Oscuro"
    override val languageSection = "Idioma de la aplicación"
    override val languageSelectedMark = "elegido"
    override val videoSizeSection = "Tamaño del vídeo"
    override val distributionSection = "Reparto"
    override val transitionSection = "Transición"
    override val colorFilterSection = "Filtro de color"
    override val shapeSection = "Forma de la foto"
    override val overlaysSection = "Capas sobre la foto"
    override val vignetteOption = "Sombreado suave en los bordes"
    override val gradientOption = "Degradado de color suave"
    override val zoomSection = "Velocidad del zoom"
    override val photoDurationSection = "Duración inicial de cada foto"
    override val previewSection = "Vista previa"
    override val previewEmpty = "Elige una foto para ver la vista previa."
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("Vista previa: $filter, $shape")
        if (vignette) parts.append(", con bordes sombreados")
        if (gradient) parts.append(", con degradado de color")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label, opción, elegido" else "$label, opción, no elegido"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name, idioma, elegido" else "$name, idioma"
    override val next = "Siguiente"
    override val back = "Atrás"
    override val selectedState = "elegido"
    override val notSelectedState = "no elegido"

    override val syncEven = "A partes iguales"
    override val syncBeat = "Al ritmo"
    override val transitionCut = "Corte"
    override val transitionFade = "Fundido"
    override val sizePortrait = "9:16 vertical"
    override val sizeLandscape = "16:9 horizontal"
    override val sizeSquare = "1:1 cuadrado"
    override val filterOriginal = "Original"
    override val filterBlackAndWhite = "Blanco y negro"
    override val filterWarm = "Cálido"
    override val filterCool = "Frío"
    override val filterVintage = "Antiguo"
    override val filterHighContrast = "Contraste alto"
    override val shapeFull = "Pantalla completa"
    override val shapeCircle = "Círculo"
    override val shapeRounded = "Esquinas redondeadas"
    override val shapeThinBorder = "Borde fino de color"
    override val zoomStill = "Fijo"
    override val zoomSlow = "Más lento"
    override val zoomNormal = "Normal"
    override val zoomFast = "Más rápido"

    override fun number(value: Int) = value.toString()
    override fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "$minutes ${if (minutes == 1L) "minuto" else "minutos"} $seconds ${if (seconds == 1L) "segundo" else "segundos"}"
            minutes > 0 -> "$minutes ${if (minutes == 1L) "minuto" else "minutos"}"
            else -> "$seconds ${if (seconds == 1L) "segundo" else "segundos"}"
        }
    }
    override fun megabytes(bytes: Long) = "${kotlin.math.round(bytes / (1024.0 * 1024.0)).toInt()} MB"
    override fun percent(value: Int) = "$value %"

    // Reparto
    override val distributionTitle = "Reparto de las fotos"
    override val noPhotosYet = "Todavía no hay fotos elegidas"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)} en $song. Cada foto unos $average"
    override val distributeEvenly = "Repartir a partes iguales"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "Foto $index de $total, dura $duration"
    override fun photoNumber(index: String) = "Foto $index"
    override fun durationBecame(duration: String) = "La duración ahora es $duration"
    override fun photoOf(index: String, total: String) = "Foto $index de $total"
    override fun durationLabel(duration: String) = "Duración: $duration"
    override val addSecond = "Añadir un segundo"
    override val removeSecond = "Quitar un segundo"
    override val moveUp = "Subir"
    override val moveDown = "Bajar"
    override val deletePhoto = "Borrar la foto"
    override val done = "Listo"

    // Exportación y resultado
    override val exportStarted = "Exportación iniciada"
    override val exportingTitle = "Preparando el vídeo"
    override val videoReady = "El vídeo está listo"
    override fun durationValue(duration: String) = "Duración $duration"
    override fun sizeValue(size: String) = "Tamaño $size"
    override val savedToGallery = "Guardado en la galería"
    override val savedAlreadySpoken = "Guardar en la galería, ya guardado"
    override val needsStoragePermission = "Hace falta el permiso de almacenamiento para guardar en la galería"
    override val nothingToShare = "No hay ningún archivo que compartir"
    override val shareChooser = "Compartir el vídeo"
    override val startNewVideo = "Empezar un vídeo nuevo"

    // Proyectos
    override val projectsTitle = "Mis proyectos"
    override val noProjects = "Todavía no hay proyectos"
    override val noProjectsHint = "Cada vídeo que creas aparece aquí. Puedes abrirlo, compartirlo o borrarlo."
    override fun deleteProjectQuestion(name: String) = "¿Borrar $name?"
    override val deleteProjectBody = "El vídeo se borrará de la aplicación para siempre. La copia de tu galería no se toca."
    override fun deletedAnnouncement(name: String) = "$name borrado"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name, $duration, $size, $date"
    override val cannotOpenVideo = "No se pudo abrir este vídeo"
    override val noSharingApp = "Ninguna aplicación puede compartir el vídeo"
    override val cannotDeleteVideo = "No se pudo borrar este vídeo"
    override fun openingAnnouncement(name: String) = "Abriendo $name"
    override val shareChooserAnnouncement = "Abriendo las opciones para compartir"

    // Acerca de y guía
    override val aboutTitle = "Acerca de la aplicación"
    override val aboutParagraphs = listOf(
        "PhotoBeat convierte una canción y un grupo de tus fotos en un solo vídeo. Eliges la " +
            "canción, eliges las fotos, la aplicación reparte las fotos por la duración de la canción " +
            "y después crea un archivo de vídeo que encontrarás en tu teléfono.",
        "La aplicación está hecha para funcionar con un lector de pantalla desde el primer momento: " +
            "cada botón tiene un nombre hablado, cada paso te dice lo que ha pasado y nunca necesitas mirar la pantalla.",
        "La aplicación no necesita cuenta ni internet, y nunca sube tus fotos ni tus canciones a " +
            "ningún sitio. Todo el trabajo ocurre dentro de tu teléfono y puedes usarla sin conexión.",
        "Puedes repartir las fotos a partes iguales, o al ritmo de la canción cuando el ritmo es claro.",
        "También puedes cambiar el orden y la duración de las fotos, y añadir efectos de color o un " +
            "marco alrededor de la foto antes de exportar."
    )
    override val aboutMaker = "Hecho por Yousef Hassan"
    override val aboutVersionPrefix = "Versión"
    override val guideTitle = "Cómo se usa"
    override val guideSections = listOf(
        GuideSection(
            "Primer paso: elegir la canción",
            listOf("Pulsa el botón elegir una canción y después escoge un archivo de audio de tu teléfono. La aplicación lee la duración de la canción y te la dice al terminar.")
        ),
        GuideSection(
            "Segundo paso: elegir las fotos",
            listOf("Pulsa el botón elegir fotos y después escoge las fotos que quieras. Puedes elegir muchas fotos y la aplicación te dice cuántas hay.")
        ),
        GuideSection(
            "Tercer paso: repartir las fotos",
            listOf(
                "Pulsa el botón empezar para abrir la pantalla del reparto. Allí encuentras cada foto y cuánto tiempo se ve.",
                "Puedes cambiar el orden de las fotos, borrar una, o alargar y acortar una foto. También hay un botón que reparte las duraciones a partes iguales.",
                "Si elegiste al ritmo en los ajustes y la aplicación no encuentra un ritmo claro, te lo dice y reparte las fotos a partes iguales."
            )
        ),
        GuideSection(
            "Cuarto paso: los ajustes",
            listOf(
                "En la pantalla de ajustes pones el tamaño del vídeo, la transición entre fotos y la duración inicial de cada foto.",
                "También pones el filtro de color, la forma de la foto, el sombreado o el degradado y la velocidad del zoom. Lo normal es tu foto original sin efectos.",
                "La pantalla de ajustes muestra una vista previa de tu primera foto tal como la has elegido, antes de exportar."
            )
        ),
        GuideSection(
            "Quinto paso: la exportación",
            listOf(
                "Pulsa el botón siguiente para empezar a exportar. La aplicación anuncia el progreso en un cuarto, la mitad, tres cuartos y al terminar.",
                "Puedes salir de la aplicación mientras exporta. El trabajo sigue en segundo plano con un aviso de progreso."
            )
        ),
        GuideSection(
            "Sexto paso: el resultado",
            listOf(
                "Al terminar aparece la pantalla del resultado, donde puedes guardar el vídeo en la galería o compartirlo.",
                "Cada vídeo se añade solo a Mis proyectos, con su duración, tamaño y fecha, y puedes abrirlo, compartirlo o borrarlo desde allí."
            )
        )
    )

    // Mensajes
    override val errorExportStopped = "La exportación se detuvo. Inténtalo otra vez."
    override val errorExportInterrupted = "La exportación se interrumpió antes de terminar. Inténtalo otra vez."
    override val errorCannotReadSong = "No se pudo leer esta canción. Prueba con otro archivo de audio."
    override val errorCannotComputeDistribution = "No se pudo calcular el reparto. Comprueba que la canción y las fotos siguen en el teléfono."
    override val errorCannotStartExport = "La exportación no pudo empezar en este dispositivo. Cierra la aplicación, ábrela otra vez e inténtalo de nuevo."
    override val errorCannotSaveToGallery = "No se pudo guardar en la galería."
    override val noticeBeatDetectionFailed = "La detección del ritmo no funcionó con esta canción, así que las fotos se repartirán a partes iguales."
    override val noticeNoClearBeat = "No he encontrado un ritmo claro en esta canción, así que repartiré las fotos a partes iguales."
    override fun noticeMorePhotosThanSong(count: Int) =
        "Hay más fotos de las que caben en la canción, así que solo se usarán ${photoCount(count)}."
    override val noticeDistributionAdjusted = "El reparto se ajustó a la duración de la canción."
    override val noticeDistributionEvened = "El reparto se hizo a partes iguales."
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "El vídeo dura $video y la canción $song. Prueba a exportar otra vez."
    override val defaultVideoName = "Vídeo"
    override val defaultSongName = "Canción"
    override val defaultPhotoName = "Foto"
    override val defaultFileName = "Archivo"

    override val notificationChannelName = "Exportación de vídeo"
    override val notificationTitle = "Preparando el vídeo"
    override val notificationCancel = "Cancelar"
    override val errorIoFileNotFound = "No se encontró uno de los archivos. Comprueba que la canción y las fotos siguen en el teléfono."
    override val errorIoNoPermission = "La aplicación no puede leer uno de los archivos."
    override val errorDecodingFailed = "No se pudo leer un archivo. Prueba con otra foto o canción."
    override val errorEncodingFailed = "Este dispositivo no puede codificar el vídeo con este tamaño. Prueba un tamaño menor."
    override val errorExportFailed = "La exportación se detuvo. Inténtalo otra vez."
    override val errorExportTimeout = "La exportación tardó más de lo permitido. Prueba un vídeo más corto."
    override val exportCancelledMessage = "La exportación se canceló."

    // Comunes
    override val cancel = "Cancelar"
    override val retry = "Intentar otra vez"
    override val delete = "Borrar"
    override val share = "Compartir"
    override val open = "Abrir"
    override val saveToGallery = "Guardar en la galería"
}
