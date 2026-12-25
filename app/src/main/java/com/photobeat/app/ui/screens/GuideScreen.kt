package com.photobeat.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.theme.PbDimens

/** دليل الاستخدام خطوة بخطوة، من كتالوج النصوص. */
@Composable
fun GuideScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val words = strings
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PbDimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(PbDimens.CardGap)
    ) {
        PbScreenTitle(text = words.guideTitle)
        PbBackButton(onClick = { viewModel.goBack() })

        words.guideSections.forEach { section ->
            SectionHeading(section.heading)
            section.paragraphs.forEach { paragraph -> Paragraph(paragraph) }
        }
    }
}
