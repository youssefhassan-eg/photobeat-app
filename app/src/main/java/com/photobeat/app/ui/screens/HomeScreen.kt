package com.photobeat.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import com.photobeat.app.CrashLog
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbErrorText
import com.photobeat.app.ui.components.PbInfoCard
import com.photobeat.app.ui.components.PbPrimaryButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.components.PbSecondaryButton
import com.photobeat.app.ui.components.PbTextButton
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType
import androidx.compose.material3.Text

@Composable
fun HomeScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    val titleFocus = remember { FocusRequester() }
    val audioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.pickAudio(uri)
    }
    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 300)
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.pickPhotos(uris)
    }

    val songStatus = state.audio?.let { words.songStatus(it.displayName, words.duration(it.durationMs)) }
        ?: words.noSong
    val photoStatus = if (state.photos.isEmpty()) {
        words.noPhotos
    } else {
        words.photoCount(state.photos.size)
    }
    // The button reads its readiness from the same rule the view model uses to open the
    // distribution screen, so it can never look ready and then do nothing.
    val canStart = state.canStart
    val startDisabledSpoken = when {
        state.analyzing -> words.startDisabledReading
        state.audio == null && state.photos.isEmpty() -> words.startDisabledNoSongNoPhotos
        state.audio == null -> words.startDisabledNoSong
        state.photos.isEmpty() -> words.startDisabledNoPhotos
        else -> words.startDisabledUnreadableSong
    }

    // The screen changes as the song is read and the photos arrive; say so instead of
    // leaving the user to guess why nothing happened.
    val view = LocalView.current
    var announcedSong by remember { mutableStateOf(0L) }
    var announcedPhotos by remember { mutableIntStateOf(-1) }
    LaunchedEffect(state.audio?.durationMs, state.analyzing) {
        val duration = state.audio?.durationMs ?: 0L
        if (!state.analyzing && duration > 0L && duration != announcedSong) {
            announcedSong = duration
            view.announceForAccessibility(words.songReady(words.duration(duration)))
        }
    }
    LaunchedEffect(state.photos.size) {
        val count = state.photos.size
        if (count > 0 && count != announcedPhotos) {
            announcedPhotos = count
            view.announceForAccessibility(words.photosAdded(count))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(PbDimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(PbDimens.CardGap)
        ) {
            PbScreenTitle(text = "PhotoBeat", focusRequester = titleFocus)

            PbInfoCard(label = words.songSection, status = songStatus)
            PbSecondaryButton(
                label = words.chooseSong,
                spokenName = "${words.chooseSong}، زر، $songStatus",
                onClick = { audioLauncher.launch(arrayOf("audio/*")) }
            )

            PbInfoCard(label = words.photosSection, status = photoStatus)
            PbSecondaryButton(
                label = words.choosePhotos,
                spokenName = "${words.choosePhotos}، زر، $photoStatus",
                onClick = {
                    photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            if (state.audio != null && state.photos.isNotEmpty()) {
                val estimate = state.audio.durationMs
                Text(
                    text = words.videoLength(words.duration(estimate)),
                    style = PbType.Body,
                    color = PbColors.TextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = words.videoLength(words.duration(estimate)) }
                )
            }
            if (state.analyzing) {
                Text(text = words.readingSong, style = PbType.Body, color = PbColors.TextSecondary)
            }
            state.analysisNotice?.let { notice ->
                Text(
                    text = notice,
                    style = PbType.Body,
                    color = PbColors.Primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = notice }
                )
            }
            PbSecondaryButton(
                label = words.myProjects,
                spokenName = words.myProjectsSpoken,
                onClick = { viewModel.openProjects() }
            )
            PbSecondaryButton(
                label = words.usageGuide,
                spokenName = words.usageGuideSpoken,
                onClick = { viewModel.openGuide() }
            )
            PbSecondaryButton(
                label = words.aboutApp,
                spokenName = words.aboutAppSpoken,
                onClick = { viewModel.openAbout() }
            )
            CrashPanel()
            state.error?.let { PbErrorText(it) }
        }

        Column(modifier = Modifier.padding(PbDimens.ScreenMargin)) {
            PbPrimaryButton(
                label = words.start,
                enabled = canStart,
                disabledSpokenName = startDisabledSpoken,
                onClick = { viewModel.openDistribution() }
            )
        }
    }

    LaunchedEffect(Unit) {
        runCatching { titleFocus.requestFocus() }
    }
}

/**
 * The last crash, as plain readable text, with a share button: the user can send it to the
 * developer without a computer and without a screenshot.
 */
@Composable
private fun CrashPanel() {
    val words = strings
    val context = LocalContext.current
    var crash by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { crash = CrashLog.read(context) }
    val text = crash ?: return
    val shortText = text.take(4_000)
    PbInfoCard(label = words.lastError, status = words.lastErrorSummary)
    PbSecondaryButton(label = words.readLastError, onClick = { expanded = !expanded })
    if (expanded) {
        Text(
            text = shortText,
            style = PbType.Smallest,
            color = PbColors.TextPrimary,
            modifier = Modifier.fillMaxWidth()
        )
    }
    PbSecondaryButton(label = words.shareLastError, onClick = {
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, text)
        }
        runCatching { context.startActivity(android.content.Intent.createChooser(intent, words.shareErrorChooser)) }
    })
    PbTextButton(label = words.clearLastError, onClick = {
        CrashLog.clear(context)
        crash = null
        expanded = false
    })
}
