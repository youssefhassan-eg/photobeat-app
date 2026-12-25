package com.photobeat.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.core.content.FileProvider
import com.photobeat.app.data.project.Project
import com.photobeat.app.ui.i18n.Strings
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbDangerButton
import com.photobeat.app.ui.components.PbErrorText
import com.photobeat.app.ui.components.PbGroupTitle
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.components.PbSecondaryButton
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

/**
 * Every video the user has made, newest first, as a list of spoken sentences. Nothing here
 * needs to be seen: each row says its name, length, size and date in one go.
 */
@Composable
fun ProjectsScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val context = LocalContext.current
    val view = LocalView.current
    var pendingDelete by remember { mutableStateOf<Project?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = PbDimens.ScreenMargin)
        ) {
            PbScreenTitle(text = words.projectsTitle)
            PbBackButton(
                onClick = { viewModel.goBack() },
                modifier = Modifier.padding(bottom = PbDimens.Grid)
            )

            if (state.projects.isEmpty()) {
                PbGroupTitle(words.noProjects)
                Text(
                    text = words.noProjectsHint,
                    style = PbType.Body,
                    color = PbColors.TextSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.projects, key = { it.id }) { project ->
                        ProjectRow(
                            project = project,
                            onOpen = {
                                val opened = openVideo(context, project, view, words)
                                if (!opened) view.announceForAccessibility(words.cannotOpenVideo)
                            },
                            onShare = {
                                val shared = shareVideo(context, project, view, words)
                                if (!shared) view.announceForAccessibility(words.noSharingApp)
                            },
                            onDelete = { pendingDelete = project }
                        )
                    }
                }
            }
            state.error?.let { PbErrorText(it) }
        }
    }

    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(words.deleteProjectQuestion(target.displayName)) },
            text = { Text(words.deleteProjectBody) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    viewModel.deleteProject(target)
                    view.announceForAccessibility(words.deletedAnnouncement(target.displayName))
                }) { Text(words.delete) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(words.back) }
            }
        )
    }
}

@Composable
private fun ProjectRow(
    project: Project,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val words = strings
    val spoken = spokenLine(project, words)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = PbDimens.Grid)
            .semantics { contentDescription = spoken },
        verticalArrangement = Arrangement.spacedBy(PbDimens.Grid)
    ) {
        Text(
            text = project.displayName,
            style = PbType.SectionTitle,
            color = PbColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() }
        )
        Text(text = spoken, style = PbType.Body, color = PbColors.TextSecondary)
        PbSecondaryButton(label = words.open, spokenName = "${words.open} $spoken", onClick = onOpen)
        PbSecondaryButton(label = words.share, spokenName = "${words.share} $spoken", onClick = onShare)
        PbDangerButton(label = "${words.delete} $spoken", onClick = onDelete)
    }
}

private fun spokenLine(project: Project, words: Strings): String {
    val date = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.forLanguageTag(words.language.code))
        .format(java.util.Date(project.createdAtMs))
    return words.spokenProject(
        project.displayName,
        words.duration(project.durationMs),
        words.megabytes(project.sizeBytes),
        date
    )
}

private fun openVideo(
    context: android.content.Context,
    project: Project,
    view: android.view.View,
    words: Strings
): Boolean = try {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", projectFile(context, project))
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "video/mp4")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(intent)
    view.announceForAccessibility(words.openingAnnouncement(project.displayName))
    true
} catch (error: Exception) {
    false
}

private fun shareVideo(
    context: android.content.Context,
    project: Project,
    view: android.view.View,
    words: Strings
): Boolean = try {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", projectFile(context, project))
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, words.shareChooser))
    view.announceForAccessibility(words.shareChooserAnnouncement)
    true
} catch (error: Exception) {
    false
}

private fun projectFile(context: android.content.Context, project: Project) =
    java.io.File(java.io.File(context.filesDir, "projects"), project.fileName)
