package com.photobeat.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Single source of truth for every colour, type size, spacing value and control height.
 * No screen may hard-code a design number.
 */
/** Every colour the app uses, in one shape, so a light and a dark palette stay complete. */
data class PbPalette(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val success: Color,
    val danger: Color,
    val border: Color,
    val divider: Color,
    val focus: Color,
    val disabledSurface: Color,
    val disabledText: Color
)

object PbPalettes {
    val dark = PbPalette(
        background = Color(0xFF0D1117),
        surface = Color(0xFF161B22),
        elevated = Color(0xFF1F2630),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFB8C4D0),
        primary = Color(0xFFFFB300),
        onPrimary = Color(0xFF0D1117),
        success = Color(0xFF3FB950),
        danger = Color(0xFFFF6B6B),
        border = Color(0xFF6E7681),
        divider = Color(0xFF30363D),
        focus = Color(0xFFFFD24A),
        disabledSurface = Color(0xFF1B2027),
        disabledText = Color(0xFF6E7681)
    )

    /** Light palette: every pair below is at least 4.5:1 against its own background. */
    val light = PbPalette(
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFF6F7F9),
        elevated = Color(0xFFECEFF3),
        textPrimary = Color(0xFF0D1117),
        textSecondary = Color(0xFF3E4756),
        primary = Color(0xFF8A5A00),
        onPrimary = Color(0xFFFFFFFF),
        success = Color(0xFF1A7F37),
        danger = Color(0xFFB42318),
        border = Color(0xFF5C6570),
        divider = Color(0xFFD0D7DE),
        focus = Color(0xFF8A5A00),
        disabledSurface = Color(0xFFE7EAEE),
        disabledText = Color(0xFF5C6570)
    )
}

val LocalPbPalette = androidx.compose.runtime.staticCompositionLocalOf { PbPalettes.dark }

/**
 * Single source of truth for every colour. Each value comes from the palette the theme
 * provides, so a screen never decides for itself whether it is light or dark.
 */
object PbColors {
    val Background: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.background
    val Surface: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.surface
    val Elevated: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.elevated
    val TextPrimary: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.textPrimary
    val TextSecondary: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.textSecondary
    val Primary: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.primary
    val OnPrimary: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.onPrimary
    val Success: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.success
    val Danger: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.danger
    val Border: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.border
    val Divider: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.divider
    val Focus: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.focus
    val DisabledSurface: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.disabledSurface
    val DisabledText: Color @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = LocalPbPalette.current.disabledText
}

object PbType {
    val ScreenTitle = TextStyle(fontSize = 32.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold)
    val SectionTitle = TextStyle(fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold)
    val GroupTitle = TextStyle(fontSize = 20.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 20.sp, lineHeight = 32.sp)
    val Button = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
    val Smallest = TextStyle(fontSize = 18.sp, lineHeight = 28.sp)
}

object PbDimens {
    val Grid = 8.dp
    val ScreenMargin = 20.dp
    val CardGap = 16.dp
    val MinGap = 16.dp
    val PrimaryButtonHeight = 72.dp
    val SecondaryButtonHeight = 64.dp
    val TextButtonHeight = 56.dp
    val ListRowMinHeight = 88.dp
    val MinTouch = 56.dp
    val Thumbnail = 72.dp
    val Icon = 32.dp
    val FocusBorder = 3.dp
    val FocusOffset = 2.dp
    val ButtonCorner = RoundedCornerShape(16.dp)
    val CardCorner = RoundedCornerShape(16.dp)
    val ThumbCorner = RoundedCornerShape(12.dp)
    val SheetCorner = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
}
