package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage

/**
 * 日本語：読み上げで聞き取れるように、短い文で一つずつ伝えます。
 */
object JapaneseStrings : Strings {
    override val language = AppLanguage.JAPANESE
    override val appName = "PhotoBeat"

    // メイン画面
    override val songSection = "曲"
    override val noSong = "曲がまだ選ばれていません"
    override fun songStatus(name: String, duration: String) = "曲：$name、$duration"
    override val chooseSong = "曲を選ぶ"
    override val photosSection = "写真"
    override val noPhotos = "写真がまだ選ばれていません"
    override fun photoCount(count: Int) = when (count) {
        0 -> "写真はありません"
        else -> "$count 枚の写真"
    }
    override val choosePhotos = "写真を選ぶ"
    override fun videoLength(duration: String) = "動画の長さはおよそ $duration になります"
    override val readingSong = "曲を読み込んでいます"
    override val start = "開始"
    override val startDisabledNoSongNoPhotos = "開始、利用できません。先に曲と写真を選んでください"
    override val startDisabledNoSong = "開始、利用できません。先に曲を選んでください"
    override val startDisabledNoPhotos = "開始、利用できません。先に写真を選んでください"
    override val startDisabledReading = "開始、利用できません。曲を読み込んでいます"
    override val startDisabledUnreadableSong = "開始、利用できません。この曲を読み込めませんでした"
    override fun songReady(duration: String) = "曲の準備ができました。$duration"
    override fun photosAdded(count: Int) = "$count 枚の写真を追加しました"
    override val myProjects = "マイプロジェクト"
    override val myProjectsSpoken = "マイプロジェクト、ボタン、作成した動画"
    override val usageGuide = "使い方"
    override val usageGuideSpoken = "使い方、ボタン、順を追った説明"
    override val aboutApp = "アプリについて"
    override val aboutAppSpoken = "アプリについて、ボタン、アプリとバージョンの情報"
    override val lastError = "最後のエラー"
    override val lastErrorSummary = "前回アプリを閉じたときにエラーが記録されました"
    override val readLastError = "最後のエラーの内容を読む"
    override val shareLastError = "エラーの内容を共有する"
    override val clearLastError = "エラーの内容を消す"
    override val shareErrorChooser = "エラーの内容を共有する"

    // 設定
    override val settingsTitle = "動画の設定"
    override val themeSection = "アプリの外観"
    override val themeSystem = "自動"
    override val themeLight = "ライト"
    override val themeDark = "ダーク"
    override val languageSection = "アプリの言語"
    override val languageSelectedMark = "選択中"
    override val videoSizeSection = "動画の大きさ"
    override val distributionSection = "写真の配分"
    override val transitionSection = "切り替え"
    override val colorFilterSection = "色のフィルター"
    override val shapeSection = "写真の形"
    override val overlaysSection = "写真の重ね"
    override val vignetteOption = "周囲を少し暗くする"
    override val gradientOption = "色のグラデーションを少し重ねる"
    override val zoomSection = "ズームの速さ"
    override val photoDurationSection = "各写真の最初の長さ"
    override val previewSection = "プレビュー"
    override val previewEmpty = "写真を選ぶとプレビューが見られます。"
    override fun previewSpoken(filter: String, shape: String, vignette: Boolean, gradient: Boolean): String {
        val parts = StringBuilder("プレビュー：$filter、$shape")
        if (vignette) parts.append("、周囲を暗くする")
        if (gradient) parts.append("、色のグラデーションあり")
        return parts.toString()
    }
    override fun optionSpoken(label: String, selected: Boolean) =
        if (selected) "$label、選択肢、選択中" else "$label、選択肢、未選択"
    override fun languageSpoken(name: String, selected: Boolean) =
        if (selected) "$name、言語、選択中" else "$name、言語"
    override val next = "次へ"
    override val back = "戻る"
    override val selectedState = "選択中"
    override val notSelectedState = "未選択"

    override val syncEven = "均等に"
    override val syncBeat = "ビートに合わせて"
    override val transitionCut = "切り替え"
    override val transitionFade = "フェード"
    override val sizePortrait = "9:16 縦"
    override val sizeLandscape = "16:9 横"
    override val sizeSquare = "1:1 正方形"
    override val filterOriginal = "そのまま"
    override val filterBlackAndWhite = "白黒"
    override val filterWarm = "暖かい色"
    override val filterCool = "冷たい色"
    override val filterVintage = "昔の色"
    override val filterHighContrast = "強いコントラスト"
    override val shapeFull = "画面いっぱい"
    override val shapeCircle = "円"
    override val shapeRounded = "角を丸く"
    override val shapeThinBorder = "細い色の枠"
    override val zoomStill = "動かさない"
    override val zoomSlow = "遅め"
    override val zoomNormal = "普通"
    override val zoomFast = "速め"

    override fun number(value: Int) = value.toString()
    override fun duration(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            minutes > 0 && seconds > 0 -> "$minutes 分 $seconds 秒"
            minutes > 0 -> "$minutes 分"
            else -> "$seconds 秒"
        }
    }
    override fun megabytes(bytes: Long) = "${kotlin.math.round(bytes / (1024.0 * 1024.0)).toInt()} MB"
    override fun percent(value: Int) = "$value パーセント"

    // 配分
    override val distributionTitle = "写真の配分"
    override val noPhotosYet = "写真がまだ選ばれていません"
    override fun distributionSummary(count: Int, song: String, average: String) =
        "${photoCount(count)}を $song に。1枚あたりおよそ $average"
    override val distributeEvenly = "均等に配分する"
    override fun slotSpoken(index: String, total: String, duration: String) =
        "$total 枚中の $index 枚目、長さ $duration"
    override fun photoNumber(index: String) = "$index 枚目の写真"
    override fun durationBecame(duration: String) = "長さは $duration になりました"
    override fun photoOf(index: String, total: String) = "$total 枚中の $index 枚目"
    override fun durationLabel(duration: String) = "長さ：$duration"
    override val addSecond = "1秒増やす"
    override val removeSecond = "1秒減らす"
    override val moveUp = "上へ移動"
    override val moveDown = "下へ移動"
    override val deletePhoto = "写真を削除"
    override val done = "完了"

    // 書き出しと結果
    override val exportStarted = "書き出しを始めました"
    override val exportingTitle = "動画を準備しています"
    override val videoReady = "動画ができました"
    override fun durationValue(duration: String) = "長さ $duration"
    override fun sizeValue(size: String) = "大きさ $size"
    override val savedToGallery = "ギャラリーに保存しました"
    override val savedAlreadySpoken = "ギャラリーに保存、保存済み"
    override val needsStoragePermission = "ギャラリーに保存するには保存の許可が必要です"
    override val nothingToShare = "共有するファイルがありません"
    override val shareChooser = "動画を共有する"
    override val startNewVideo = "新しい動画を始める"

    // プロジェクト
    override val projectsTitle = "マイプロジェクト"
    override val noProjects = "プロジェクトはまだありません"
    override val noProjectsHint = "作成した動画はここに表示されます。開く、共有する、削除することができます。"
    override fun deleteProjectQuestion(name: String) = "$name を削除しますか？"
    override val deleteProjectBody = "動画はアプリから完全に削除されます。ギャラリーに保存したものは消えません。"
    override fun deletedAnnouncement(name: String) = "$name を削除しました"
    override fun spokenProject(name: String, duration: String, size: String, date: String) =
        "$name、$duration、$size、$date"
    override val cannotOpenVideo = "この動画を開けませんでした"
    override val noSharingApp = "この動画を共有できるアプリがありません"
    override val cannotDeleteVideo = "この動画を削除できませんでした"
    override fun openingAnnouncement(name: String) = "$name を開いています"
    override val shareChooserAnnouncement = "共有の選択肢を開いています"

    // アプリについてと使い方
    override val aboutTitle = "アプリについて"
    override val aboutParagraphs = listOf(
        "PhotoBeat は、1曲の音楽と何枚かの写真を1つの動画にします。曲を選び、写真を選ぶと、" +
            "アプリが曲の長さに合わせて写真を配分し、スマートフォンに動画ファイルを作ります。",
        "このアプリは最初から画面読み上げで使えるように作られています。どのボタンにも読み上げる名前があり、" +
            "どの手順も何が起きたかを伝えるので、画面を見る必要はありません。",
        "アカウントもインターネットも要りません。写真や曲をどこかへ送ることもありません。" +
            "すべての処理はスマートフォンの中で行われ、通信がなくても使えます。",
        "写真は均等に配分することも、リズムがはっきりしている曲ではビートに合わせて配分することもできます。",
        "書き出す前に、写真の順番や長さを変えたり、色の効果や写真の枠を付けたりすることもできます。"
    )
    override val aboutMaker = "作成：Yousef Hassan"
    override val aboutVersionPrefix = "バージョン"
    override val guideTitle = "使い方"
    override val guideSections = listOf(
        GuideSection(
            "ステップ1：曲を選ぶ",
            listOf("「曲を選ぶ」ボタンを押して、スマートフォンから音声ファイルを選びます。アプリが曲の長さを読み、終わると知らせます。")
        ),
        GuideSection(
            "ステップ2：写真を選ぶ",
            listOf("「写真を選ぶ」ボタンを押して、使いたい写真を選びます。何枚でも選べ、アプリが枚数を知らせます。")
        ),
        GuideSection(
            "ステップ3：写真を配分する",
            listOf(
                "「開始」ボタンを押すと配分の画面になります。写真と、それぞれの表示時間が並びます。",
                "写真の順番を変えたり、1枚を削除したり、長さを増やしたり減らしたりできます。均等に配分するボタンもあります。",
                "設定でビートに合わせるを選んでいて、はっきりしたリズムが見つからないときは、そのことを伝えて均等に配分します。"
            )
        ),
        GuideSection(
            "ステップ4：設定",
            listOf(
                "設定の画面では、動画の大きさ、写真の切り替え方、各写真の最初の長さを決めます。",
                "色のフィルター、写真の形、周囲を暗くするか色を重ねるか、ズームの速さも決めます。はじめは効果なしの元の写真です。",
                "設定の画面では、書き出す前に、選んだとおりの1枚目のプレビューが見られます。"
            )
        ),
        GuideSection(
            "ステップ5：書き出し",
            listOf(
                "「次へ」ボタンを押すと書き出しが始まります。4分の1、半分、4分の3、そして終わったときに進み具合を知らせます。",
                "書き出し中にアプリを離れても大丈夫です。通知で進み具合を知らせながら、裏で処理が続きます。"
            )
        ),
        GuideSection(
            "ステップ6：結果",
            listOf(
                "終わると結果の画面になり、動画をギャラリーに保存したり共有したりできます。",
                "動画は自動でマイプロジェクトに加わり、長さ、大きさ、日付が並びます。そこから開く、共有する、削除することができます。"
            )
        )
    )

    // メッセージ
    override val errorExportStopped = "書き出しが止まりました。もう一度お試しください。"
    override val errorExportInterrupted = "書き出しが途中で中断しました。もう一度お試しください。"
    override val errorCannotReadSong = "この曲を読み込めませんでした。別の音声ファイルをお試しください。"
    override val errorCannotComputeDistribution = "配分を計算できませんでした。曲と写真がスマートフォンに残っているか確認してください。"
    override val errorCannotStartExport = "この端末では書き出しを始められませんでした。アプリを閉じて開き直し、もう一度お試しください。"
    override val errorCannotSaveToGallery = "ギャラリーに保存できませんでした。"
    override val noticeBeatDetectionFailed = "この曲ではビートの検出ができなかったため、写真は均等に配分します。"
    override val noticeNoClearBeat = "この曲にはっきりしたリズムが見つからないため、写真は均等に配分します。"
    override fun noticeMorePhotosThanSong(count: Int) =
        "曲に入りきらないほどの写真があるため、${photoCount(count)}だけを使います。"
    override val noticeDistributionAdjusted = "曲の長さに合わせて配分を調整しました。"
    override val noticeDistributionEvened = "配分を均等にしました。"
    override fun warningVideoLongerThanSong(video: String, song: String) =
        "動画は $video、曲は $song です。もう一度書き出してください。"
    override val defaultVideoName = "動画"
    override val defaultSongName = "曲"
    override val defaultPhotoName = "写真"
    override val defaultFileName = "ファイル"

    override val notificationChannelName = "動画の書き出し"
    override val notificationTitle = "動画を準備しています"
    override val notificationCancel = "中止"
    override val errorIoFileNotFound = "ファイルの1つが見つかりません。曲と写真がスマートフォンに残っているか確認してください。"
    override val errorIoNoPermission = "ファイルの1つを読むことができません。"
    override val errorDecodingFailed = "読めないファイルがありました。別の写真か曲をお試しください。"
    override val errorEncodingFailed = "この端末ではこの大きさで動画を作れません。小さい大きさをお試しください。"
    override val errorExportFailed = "書き出しが止まりました。もう一度お試しください。"
    override val errorExportTimeout = "書き出しに許された時間を超えました。短い動画をお試しください。"
    override val exportCancelledMessage = "書き出しを中止しました。"

    // 共通
    override val cancel = "中止"
    override val retry = "もう一度"
    override val delete = "削除"
    override val share = "共有"
    override val open = "開く"
    override val saveToGallery = "ギャラリーに保存"
}
