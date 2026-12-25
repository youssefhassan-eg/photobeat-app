package com.photobeat.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

/** ما يفعله التطبيق، ومن صنعه، وأي إصدار هو. لا حديث عن طريقة البناء. */
@Composable
fun AboutScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val words = strings
    val context = LocalContext.current
    val version = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PbDimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(PbDimens.CardGap)
    ) {
        PbScreenTitle(text = words.aboutTitle)
        PbBackButton(onClick = { viewModel.goBack() })

        words.aboutParagraphs.forEach { paragraph -> Paragraph(paragraph) }

        Text(
            text = words.aboutMaker,
            style = PbType.Body,
            color = PbColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = words.aboutMaker }
        )
        val versionLine = "${words.aboutVersionPrefix} $version"
        Text(
            text = versionLine,
            style = PbType.Body,
            color = PbColors.TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = versionLine }
        )
    }
}

@Composable
internal fun Paragraph(text: String) {
    Text(
        text = text,
        style = PbType.Body,
        color = PbColors.TextPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = text }
    )
}

@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = PbType.SectionTitle,
        color = PbColors.Primary,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                heading()
                contentDescription = text
            }
    )
}
