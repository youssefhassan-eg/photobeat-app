package com.photobeat.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbDangerButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

private val ANNOUNCE_AT = listOf(25, 50, 75, 100)

@Composable
fun ExportScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val view = LocalView.current
    var announced by remember { mutableIntStateOf(0) }
    val titleFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { titleFocus.requestFocus() } }

    // The screen stays awake while the export runs and never navigates on a timer.
    LaunchedEffect(Unit) { view.keepScreenOn = true }
    LaunchedEffect(Unit) {
        try {
            kotlinx.coroutines.awaitCancellation()
        } finally {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(Unit) { view.announceForAccessibility(words.exportStarted) }

    // One announcement per milestone, never per percent.
    LaunchedEffect(state.progress) {
        val milestone = ANNOUNCE_AT.lastOrNull { state.progress >= it } ?: 0
        if (milestone > announced) {
            announced = milestone
            view.announceForAccessibility(words.percent(milestone))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PbDimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(PbDimens.CardGap)
    ) {
        PbScreenTitle(text = words.exportingTitle, focusRequester = titleFocus)
        Spacer(Modifier.height(PbDimens.Grid))
        Text(
            text = words.percent(state.progress),
            style = PbType.SectionTitle,
            color = PbColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = words.percent(state.progress) }
        )
        LinearProgressIndicator(
            progress = { state.progress / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(PbDimens.Grid)
                .clearAndSetSemantics { }
        )
        Spacer(Modifier.weight(1f))
        PbDangerButton(label = words.cancel) { viewModel.cancelExport() }
    }
}
