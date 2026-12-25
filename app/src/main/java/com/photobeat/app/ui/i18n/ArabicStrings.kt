package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage
import com.photobeat.app.ui.ArabicText

/**
 * Arabic, in modern standard Arabic: clear, direct, and short enough to be heard once.
 * Written to be read by a screen reader, not to be skimmed by eye.
 */
object ArabicStrings : Strings {
    override val language = AppLanguage.ARABIC
    override val appName = "PhotoBeat"

    // Main screen
    override val songSection = "الأغنية"
    override val noSong = "لم تُختَر أغنية بعد"
    override fun songStatus(name: String, duration: String) = "الأغنية: $name، $duration"
    override val chooseSong = "اختيار أغنية"
    override val photosSection = "الصور"
    override val noPhotos = "لم تُختَر صور بعد"
    override fun photoCount(count: Int) = when {
        count == 0 -> "لا صور"
        count == 1 -> "صورة واحدة"
        count == 2 -> "صورتان"
        count in 3..10 -> "${ArabicText.number(count)} صور"
        else -> "${ArabicText.number(count)} صورة"
    }
    override val choosePhotos = "اختيار صور"
    override fun videoLength(duration: String) = "ستكون مدة الفيديو حوالي $duration"
    override val readingSong = "جارٍ قراءة الأغنية"
    override val start = "ابدأ"
    override val startDisabledNoSongNoPhotos = "ابدأ، غير متاح. اختر أغنية وصورًا أولًا"
    override val startDisabledNoSong = "ابدأ، غير متاح. اختر أغنية أولًا"
    override val startDisabledNoPhotos = "ابدأ، غير متاح. اختر صورًا أولًا"
    override val startDisabledReading = "ابدأ، غير متاح. يجري قراءة الأغنية"
    override val startDisabledUnreadableSong = "ابدأ، غير متاح. تعذّرت قراءة هذه الأغنية"
    override fun songReady(duration: String) = "الأغنية جاهزة، $duration"
    override fun photosAdded(count: Int) = when {
        count == 1 -> "أُضيفت صورة واحدة"
        count == 2 -> "أُضيفت صورتان"
        count in 3..10 -> "أُضيفت ${ArabicText.number(count)} صور"
        else -> "أُضيفت ${ArabicText.number(count)} صورة"
    }
    override val myProjects = "مشاريعي"
    override val myProjectsSpoken = "مشاريعي، زر، الفيديوهات التي أنشأتها"
    override val usageGuide = "دليل الاستخدام"
    override val usageGuideSpoken = "دليل الاستخدام، زر، شرح خطوة بخطوة"
    override val aboutApp = "حول التطبيق"
    override val aboutAppSpoken = "حول التطبيق، زر، معلومات عن التطبيق وإصداره"
    override val lastError = "آخر خطأ"
    override val lastErrorSummary = "سُجّل خطأ عند آخر إغلاق للتطبيق"
    override val readLastError = "قراءة نص آخر خطأ"
    override val shareLastError = "مشاركة نص الخطأ"
    override val clearLastError = "محو نص الخطأ"
    override val shareErrorChooser = "مشاركة نص الخطأ"

    // Settings
    override val settingsTitle = "إعدادات الفيديو"
    override val themeSection = "مظهر التطبيق"
    override val themeSystem = "تلقائي"
    override val themeLight = "فاتح"
    override val themeDark = "ليلي"
    override val languageSection = "لغة التطبيق"
    override val languageSelectedMark = "المحددة"
    override val videoSizeSection = "مقاس الفيديو"
    override val distributionSection = "التوزيع"
    override val transitionSection = "الانتقال"
    override val colorFilterSection = "فلتر اللون"
    override val shapeSection = "شكل الصورة"
    override val overlaysSection = "طبقات على الصورة"
    override val vignetteOption = "تظليل خفيف على الأطراف"
    override val gradientOption = "تدرّج لوني خفيف"
    override val zoomSection = "سرعة الزووم"
    override val photoDurationSection = "مدة البداية لكل صورة"
    override val previewSection = "معاينة"
    override val previewEmpty = "اختر صورة لعرض المعاينة."
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("معاينة: $filter، $shape")
        if (vignette) parts.append("، مع تظليل الأطراف")
        if (gradient) parts.append("، مع تدرّج لوني")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label، اختيار، مختار" else "$label، اختيار، غير مختار"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name، لغة، المحددة" else "$name، لغة"
    override val next = "التالي"
    override val back = "رجوع"
    override val selectedState = "مختار"
    override val notSelectedState = "غير مختار"

    override val syncEven = "بالتساوي"
    override val syncBeat = "على الإيقاع"
    override val transitionCut = "قطع"
    override val transitionFade = "تلاشي"
    override val sizePortrait = "٩:١٦ رأسية"
    override val sizeLandscape = "١٦:٩ أفقية"
    override val sizeSquare = "١:١ مربعة"
    override val filterOriginal = "أصلي"
    override val filterBlackAndWhite = "أبيض وأسود"
    override val filterWarm = "دافئ"
    override val filterCool = "بارد"
    override val filterVintage = "قديم"
    override val filterHighContrast = "تباين عالٍ"
    override val shapeFull = "ملء الشاشة"
    override val shapeCircle = "دائرة"
    override val shapeRounded = "زوايا مدوّرة"
    override val shapeThinBorder = "إطار ملوّن رفيع"
    override val zoomStill = "ثابتة"
    override val zoomSlow = "أبطأ"
    override val zoomNormal = "عادية"
    override val zoomFast = "أسرع"

    override fun number(value: Int) = ArabicText.number(value)
    override fun duration(ms: Long) = ArabicText.duration(ms)
    override fun megabytes(bytes: Long) = ArabicText.megabytes(bytes)
    override fun percent(value: Int) = ArabicText.percent(value)

    // Distribution
    override val distributionTitle = "توزيع الصور"
    override val noPhotosYet = "لم تُختَر صور بعد"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)} على $song. كل صورة حوالي $average"
    override val distributeEvenly = "وزّع بالتساوي"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "صورة $index من $total، المدة $duration"
    override fun photoNumber(index: String) = "صورة $index"
    override fun durationBecame(duration: String) = "المدة أصبحت $duration"
    override fun photoOf(index: String, total: String) = "الصورة رقم $index من $total"
    override fun durationLabel(duration: String) = "المدة: $duration"
    override val addSecond = "زد ثانية"
    override val removeSecond = "أنقص ثانية"
    override val moveUp = "انقلها لأعلى"
    override val moveDown = "انقلها لأسفل"
    override val deletePhoto = "احذف الصورة"
    override val done = "تم"

    // Export and result
    override val exportStarted = "بدأ التصدير"
    override val exportingTitle = "جارٍ تجهيز الفيديو"
    override val videoReady = "الفيديو جاهز"
    override fun durationValue(duration: String) = "المدة $duration"
    override fun sizeValue(size: String) = "الحجم $size"
    override val savedToGallery = "حُفظ في المعرض"
    override val savedAlreadySpoken = "حفظ في المعرض، محفوظ بالفعل"
    override val needsStoragePermission = "يلزم إذن التخزين للحفظ في المعرض"
    override val nothingToShare = "لا يوجد ملف لمشاركته"
    override val shareChooser = "مشاركة الفيديو"
    override val startNewVideo = "ابدأ فيديو جديد"

    // Projects
    override val projectsTitle = "مشاريعي"
    override val noProjects = "لا توجد مشاريع بعد"
    override val noProjectsHint = "كل فيديو تنشئه يظهر هنا، ويمكنك فتحه أو مشاركته أو حذفه."
    override fun deleteProjectQuestion(name: String) = "حذف $name؟"
    override val deleteProjectBody = "سيُحذف الفيديو من التطبيق نهائيًا. النسخة المحفوظة في المعرض لا تتأثر."
    override fun deletedAnnouncement(name: String) = "حُذف $name"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name، $duration، $size، $date"
    override val cannotOpenVideo = "تعذّر فتح هذا الفيديو"
    override val noSharingApp = "لا يوجد تطبيق لمشاركة الفيديو"
    override val cannotDeleteVideo = "تعذّر حذف هذا الفيديو"
    override fun openingAnnouncement(name: String) = "جارٍ فتح $name"
    override val shareChooserAnnouncement = "جارٍ فتح اختيار تطبيق المشاركة"

    // About and guide
    override val aboutTitle = "حول التطبيق"
    override val aboutParagraphs = listOf(
        "يحوّل PhotoBeat أغنية واحدة ومجموعة من صورك إلى فيديو واحد. تختار الأغنية، وتختار الصور، " +
            "ويوزّع التطبيق الصور على مدة الأغنية، ثم ينتج ملف فيديو تجده في هاتفك.",
        "التطبيق مصمم ليعمل مع قارئ الشاشة من أول لحظة: كل زر له اسم مسموع، وكل خطوة تخبرك بما حدث، " +
            "ولا تحتاج إلى النظر إلى الشاشة في أي مرحلة.",
        "لا يحتاج التطبيق إلى حساب ولا إلى إنترنت، ولا يرفع صورك أو أغانيك إلى أي مكان. كل العمل يحدث " +
            "داخل هاتفك، ويمكنك استخدامه بلا اتصال.",
        "يمكنك اختيار توزيع الصور بالتساوي، أو على ضربات الأغنية إذا كان الإيقاع واضحًا.",
        "ويمكنك تعديل ترتيب الصور ومدتها، وإضافة مؤثرات لونية أو إطار للصورة قبل التصدير."
    )
    override val aboutMaker = "بواسطة يوسف حسن"
    override val aboutVersionPrefix = "الإصدار"
    override val guideTitle = "دليل الاستخدام"
    override val guideSections = listOf(
        GuideSection(
            "الخطوة الأولى: اختيار الأغنية",
            listOf("اضغط زر اختيار أغنية، ثم اختر ملفًا صوتيًا من هاتفك. يقرأ التطبيق مدة الأغنية، ويخبرك بها عند الانتهاء.")
        ),
        GuideSection(
            "الخطوة الثانية: اختيار الصور",
            listOf("اضغط زر اختيار صور، ثم اختر الصور التي تريدها. يمكنك اختيار صور كثيرة، ويخبرك التطبيق بعددها.")
        ),
        GuideSection(
            "الخطوة الثالثة: توزيع الصور",
            listOf(
                "اضغط زر ابدأ لتنتقل إلى شاشة التوزيع. تجد فيها كل صورة ومدة ظهورها.",
                "يمكنك ترتيب الصور، أو حذف صورة، أو زيادة مدة صورة وتقليلها. ويوجد زر يوزّع المدد بالتساوي.",
                "إذا اخترت التوزيع على الإيقاع من الإعدادات، ولم يجد التطبيق إيقاعًا واضحًا، فسيخبرك بذلك ويوزّع الصور بالتساوي."
            )
        ),
        GuideSection(
            "الخطوة الرابعة: الإعدادات",
            listOf(
                "في شاشة الإعدادات تضبط مقاس الفيديو، ونوع الانتقال بين الصور، ومدة البداية لكل صورة.",
                "وتضبط أيضًا فلتر اللون، وشكل الصورة، والتظليل أو التدرج، وسرعة الزووم. الافتراضي هو الصورة الأصلية بلا مؤثرات.",
                "تعرض شاشة الإعدادات معاينة لأول صورة بالشكل الذي اخترته، قبل التصدير."
            )
        ),
        GuideSection(
            "الخطوة الخامسة: التصدير",
            listOf(
                "اضغط زر التالي لبدء التصدير. يخبرك التطبيق بالتقدم عند الربع والنصف والثلاثة أرباع وعند الانتهاء.",
                "يمكنك ترك التطبيق أثناء التصدير، وسيستمر العمل في الخلفية مع إشعار بالتقدم."
            )
        ),
        GuideSection(
            "الخطوة السادسة: النتيجة",
            listOf(
                "بعد الانتهاء تجد شاشة النتيجة، وفيها حفظ الفيديو في المعرض أو مشاركته.",
                "يحفظ التطبيق كل فيديو في قسم مشاريعي تلقائيًا، فتجد فيه المدة والحجم والتاريخ، ويمكنك فتحه أو مشاركته أو حذفه."
            )
        )
    )

    // Messages
    override val errorExportStopped = "توقف التصدير. حاول مرة أخرى."
    override val errorExportInterrupted = "انقطع التصدير قبل أن يكتمل. حاول مرة أخرى."
    override val errorCannotReadSong = "تعذّرت قراءة هذه الأغنية. جرّب ملفًا صوتيًا آخر."
    override val errorCannotComputeDistribution = "تعذّر حساب التوزيع. تأكد من أن الأغنية والصور ما زالت على الهاتف."
    override val errorCannotStartExport = "تعذّر بدء التصدير على هذا الجهاز. أغلق التطبيق وافتحه ثم حاول مرة أخرى."
    override val errorCannotSaveToGallery = "تعذّر الحفظ في المعرض."
    override val noticeBeatDetectionFailed = "لم يعمل كشف الإيقاع على هذه الأغنية، فستُوزّع الصور بالتساوي."
    override val noticeNoClearBeat = "لم أجد إيقاعًا واضحًا في هذه الأغنية، وسأوزّع الصور بالتساوي."
    override fun noticeMorePhotosThanSong(count: Int) =
        "الصور أكثر من طاقة الأغنية، لذلك ستُستخدم ${photoCount(count)} فقط."
    override val noticeDistributionAdjusted = "عُدّل التوزيع ليطابق مدة الأغنية."
    override val noticeDistributionEvened = "عُدّل التوزيع بالتساوي."
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "مدة الفيديو $video، ومدة الأغنية $song. جرّب التصدير مرة أخرى."
    override val defaultVideoName = "فيديو"
    override val defaultSongName = "الأغنية"
    override val defaultPhotoName = "صورة"
    override val defaultFileName = "ملف"

    override val notificationChannelName = "تصدير الفيديو"
    override val notificationTitle = "جارٍ تجهيز الفيديو"
    override val notificationCancel = "إلغاء"
    override val errorIoFileNotFound = "لم يُعثر على أحد الملفات. تأكد من أن الأغنية والصور ما زالت على الهاتف."
    override val errorIoNoPermission = "لا يستطيع التطبيق قراءة أحد الملفات."
    override val errorDecodingFailed = "هناك ملف تعذّرت قراءته. جرّب صورة أو أغنية أخرى."
    override val errorEncodingFailed = "تعذّر على الجهاز ترميز الفيديو بهذا المقاس. جرّب مقاسًا أصغر."
    override val errorExportFailed = "توقف التصدير. حاول مرة أخرى."
    override val errorExportTimeout = "استغرق التصدير وقتًا أطول من المسموح. جرّب فيديو أقصر."
    override val exportCancelledMessage = "أُلغي التصدير."

    // Shared
    override val cancel = "إلغاء"
    override val retry = "حاول مرة أخرى"
    override val delete = "حذف"
    override val share = "مشاركة"
    override val open = "فتح"
    override val saveToGallery = "حفظ في المعرض"
}
