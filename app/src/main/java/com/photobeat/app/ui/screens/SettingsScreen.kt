package com.photobeat.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.photobeat.app.domain.model.AppLanguage
import com.photobeat.app.domain.model.ColorFilter
import com.photobeat.app.domain.model.FrameShape
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.model.ThemeMode
import com.photobeat.app.domain.model.Transition
import com.photobeat.app.domain.model.VideoSize
import com.photobeat.app.domain.model.ZoomSpeed
import com.photobeat.app.engine.ExifScaledBitmapLoader
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbGroupTitle
import com.photobeat.app.ui.components.PbPrimaryButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.i18n.labelIn
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val titleFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { titleFocus.requestFocus() } }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(PbDimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(PbDimens.Grid)
        ) {
            PbScreenTitle(text = words.settingsTitle, focusRequester = titleFocus)
            PbBackButton(onClick = { viewModel.goBack() })

            PbGroupTitle(words.themeSection)
            ThemeMode.entries.forEach { mode ->
                OptionRow(
                    label = mode.labelIn(words),
                    selected = state.settings.themeMode == mode,
                    onClick = { viewModel.updateSettings { it.copy(themeMode = mode) } }
                )
            }

            PbGroupTitle(words.languageSection)
            AppLanguage.entries.forEach { language ->
                val selected = language == words.language
                OptionRow(
                    label = language.nativeName,
                    selected = selected,
                    spoken = words.languageSpoken(language.nativeName, selected),
                    onClick = { viewModel.updateSettings { it.copy(appLanguage = language) } }
                )
            }
            Text(
                text = "${words.languageSelectedMark}: ${words.language.nativeName}",
                style = PbType.Body,
                color = PbColors.TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription =
                            "${words.languageSelectedMark}: ${words.language.nativeName}"
                    }
            )

            PbGroupTitle(words.videoSizeSection)
            VideoSize.entries.forEach { size ->
                OptionRow(
                    label = size.labelIn(words),
                    selected = state.settings.videoSize == size,
                    onClick = { viewModel.updateSettings { it.copy(videoSize = size) } }
                )
            }

            PbGroupTitle(words.distributionSection)
            SyncMode.entries.forEach { mode ->
                OptionRow(
                    label = mode.labelIn(words),
                    selected = state.settings.syncMode == mode,
                    onClick = { viewModel.updateSettings { it.copy(syncMode = mode) } }
                )
            }

            PbGroupTitle(words.transitionSection)
            Transition.entries.forEach { transition ->
                OptionRow(
                    label = transition.labelIn(words),
                    selected = state.settings.transition == transition,
                    onClick = { viewModel.updateSettings { it.copy(transition = transition) } }
                )
            }

            PhotoPreview(state)

            PbGroupTitle(words.colorFilterSection)
            ColorFilter.entries.forEach { filter ->
                OptionRow(
                    label = filter.labelIn(words),
                    selected = state.settings.colorFilter == filter,
                    onClick = { viewModel.updateSettings { it.copy(colorFilter = filter) } }
                )
            }

            PbGroupTitle(words.shapeSection)
            FrameShape.entries.forEach { shape ->
                OptionRow(
                    label = shape.labelIn(words),
                    selected = state.settings.frameShape == shape,
                    onClick = { viewModel.updateSettings { it.copy(frameShape = shape) } }
                )
            }

            PbGroupTitle(words.overlaysSection)
            OptionRow(
                label = words.vignetteOption,
                selected = state.settings.vignette,
                onClick = { viewModel.updateSettings { it.copy(vignette = !it.vignette) } }
            )
            OptionRow(
                label = words.gradientOption,
                selected = state.settings.gradient,
                onClick = { viewModel.updateSettings { it.copy(gradient = !it.gradient) } }
            )

            PbGroupTitle(words.zoomSection)
            ZoomSpeed.entries.forEach { speed ->
                OptionRow(
                    label = speed.labelIn(words),
                    selected = state.settings.zoomSpeed == speed,
                    onClick = { viewModel.updateSettings { it.copy(zoomSpeed = speed) } }
                )
            }

            PbGroupTitle(words.photoDurationSection)
            listOf(3_000L, 5_000L, 10_000L).forEach { duration ->
                OptionRow(
                    label = words.duration(duration),
                    selected = state.settings.initialPhotoMs == duration,
                    onClick = { viewModel.updateSettings { it.copy(initialPhotoMs = duration) } }
                )
            }
        }
        Column(modifier = Modifier.padding(PbDimens.ScreenMargin)) {
            PbPrimaryButton(label = words.next) { viewModel.startExportFromSettings() }
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    spoken: String? = null,
    onClick: () -> Unit
) {
    val words = strings
    val spokenName = spoken ?: words.optionSpoken(label, selected)
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.PrimaryButtonHeight)
            .background(if (selected) PbColors.Elevated else PbColors.Surface, PbDimens.CardCorner)
            .semantics { contentDescription = spokenName }
    ) {
        Text(
            text = if (selected) "$label ✓" else label,
            style = PbType.Body,
            color = if (selected) PbColors.Primary else PbColors.TextPrimary
        )
    }
}

/**
 * Shows the chosen look on the user's own first photo, without exporting anything. TalkBack
 * hears which choices are on, so the preview is never the only answer.
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun PhotoPreview(state: PhotoBeatViewModel.UiState) {
    val context = LocalContext.current
    val photo = state.photos.firstOrNull()
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(photo?.uri, state.settings.colorFilter, state.settings.frameShape, state.settings.vignette, state.settings.gradient) {
        preview = if (photo == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    ExifScaledBitmapLoader(
                        context = context,
                        maxDimensionPx = 640,
                        videoWidth = 480,
                        videoHeight = 640,
                        settings = state.settings
                    ).loadBitmap(photo.uri).get()
                }.getOrNull()
            }
        }
    }
    val words = strings
    val spoken = words.previewSpoken(
        state.settings.colorFilter.labelIn(words),
        state.settings.frameShape.labelIn(words),
        state.settings.vignette,
        state.settings.gradient
    )
    PbGroupTitle(words.previewSection)
    val image = preview
    if (image == null) {
        Text(
            text = words.previewEmpty,
            style = PbType.Body,
            color = PbColors.TextSecondary,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = spoken,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )
    }
}
