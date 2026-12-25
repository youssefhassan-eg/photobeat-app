package com.photobeat.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.FileProvider
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbErrorText
import com.photobeat.app.ui.components.PbPrimaryButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.components.PbSecondaryButton
import com.photobeat.app.ui.components.PbTextButton
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

@Composable
fun ResultScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    val context = LocalContext.current
    val view = LocalView.current
    val saveLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.saveToGallery() else view.announceForAccessibility(words.needsStoragePermission)
    }
    val file = state.outputFile
    val titleFocus = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { titleFocus.requestFocus() } }

    LaunchedEffect(state.savedAnnouncement) {
        if (state.savedAnnouncement) {
            view.announceForAccessibility(words.savedToGallery)
        }
    }

    androidx.activity.compose.BackHandler { viewModel.startNew() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(PbDimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(PbDimens.CardGap)
    ) {
        PbScreenTitle(text = words.videoReady, focusRequester = titleFocus)
        PbBackButton(onClick = { viewModel.startNew() })

        val durationLabel = words.durationValue(words.duration(state.songDurationMs))
        Text(
            text = durationLabel,
            style = PbType.Body,
            color = PbColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = durationLabel }
        )
        val sizeLabel = words.sizeValue(words.megabytes(file?.length() ?: 0L))
        Text(
            text = sizeLabel,
            style = PbType.Body,
            color = PbColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = sizeLabel }
        )

        Spacer(Modifier.height(PbDimens.CardGap))
        state.error?.let { PbErrorText(it) }
        PbPrimaryButton(
            label = words.saveToGallery,
            enabled = !state.savedToGallery,
            disabledSpokenName = words.savedAlreadySpoken,
            onClick = {
                val needsPermission = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    saveLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    viewModel.saveToGallery()
                }
            }
        )
        PbSecondaryButton(label = words.share) {
            if (file == null || !file.exists()) {
                view.announceForAccessibility(words.nothingToShare)
            } else {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, words.shareChooser))
            }
        }
        PbTextButton(label = words.startNewVideo) { viewModel.startNew() }
        Spacer(Modifier.height(PbDimens.Grid))
    }
}
