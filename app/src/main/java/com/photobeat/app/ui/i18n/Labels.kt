package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.ColorFilter
import com.photobeat.app.domain.model.FrameShape
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.model.ThemeMode
import com.photobeat.app.domain.model.Transition
import com.photobeat.app.domain.model.VideoSize
import com.photobeat.app.domain.model.ZoomSpeed

/**
 * The spoken name of each choice, taken from the catalogue in force. The models stay free of
 * words, so one model can be described in any language the app speaks.
 */
fun SyncMode.labelIn(words: Strings): String = when (this) {
    SyncMode.EVEN -> words.syncEven
    SyncMode.BEAT -> words.syncBeat
}

fun Transition.labelIn(words: Strings): String = when (this) {
    Transition.CUT -> words.transitionCut
    Transition.FADE -> words.transitionFade
}

fun VideoSize.labelIn(words: Strings): String = when (this) {
    VideoSize.PORTRAIT_1080 -> words.sizePortrait
    VideoSize.LANDSCAPE_1080 -> words.sizeLandscape
    VideoSize.SQUARE_1080 -> words.sizeSquare
}

fun ThemeMode.labelIn(words: Strings): String = when (this) {
    ThemeMode.SYSTEM -> words.themeSystem
    ThemeMode.LIGHT -> words.themeLight
    ThemeMode.DARK -> words.themeDark
}

fun ColorFilter.labelIn(words: Strings): String = when (this) {
    ColorFilter.ORIGINAL -> words.filterOriginal
    ColorFilter.BLACK_AND_WHITE -> words.filterBlackAndWhite
    ColorFilter.WARM -> words.filterWarm
    ColorFilter.COOL -> words.filterCool
    ColorFilter.VINTAGE -> words.filterVintage
    ColorFilter.HIGH_CONTRAST -> words.filterHighContrast
}

fun FrameShape.labelIn(words: Strings): String = when (this) {
    FrameShape.FULL -> words.shapeFull
    FrameShape.CIRCLE -> words.shapeCircle
    FrameShape.ROUNDED -> words.shapeRounded
    FrameShape.THIN_BORDER -> words.shapeThinBorder
}

fun ZoomSpeed.labelIn(words: Strings): String = when (this) {
    ZoomSpeed.NONE -> words.zoomStill
    ZoomSpeed.SLOW -> words.zoomSlow
    ZoomSpeed.NORMAL -> words.zoomNormal
    ZoomSpeed.FAST -> words.zoomFast
}
