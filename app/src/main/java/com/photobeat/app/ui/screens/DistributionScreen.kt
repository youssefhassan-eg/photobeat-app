package com.photobeat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.photobeat.app.domain.model.DistributionPlan
import com.photobeat.app.domain.model.PlannedSlot
import com.photobeat.app.ui.i18n.strings
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.components.PhotoThumbnail
import com.photobeat.app.ui.components.PbDangerButton
import com.photobeat.app.ui.components.PbBackButton
import com.photobeat.app.ui.components.PbErrorText
import com.photobeat.app.ui.components.PbPrimaryButton
import com.photobeat.app.ui.components.PbScreenTitle
import com.photobeat.app.ui.components.PbSecondaryButton
import com.photobeat.app.ui.components.PbTextButton
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributionScreen(state: PhotoBeatViewModel.UiState, viewModel: PhotoBeatViewModel) {
    val words = strings
    androidx.activity.compose.BackHandler { viewModel.goBack() }
    val titleFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { titleFocus.requestFocus() } }
    val plan = state.plan
    var sheetIndex by remember { mutableStateOf<Int?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = PbDimens.ScreenMargin)
        ) {
            PbScreenTitle(text = words.distributionTitle, focusRequester = titleFocus)
            PbBackButton(
                onClick = { viewModel.goBack() },
                modifier = Modifier.padding(bottom = PbDimens.Grid)
            )
            if (plan == null) {
                Text(text = words.noPhotosYet, style = PbType.Body, color = PbColors.TextSecondary)
            } else {
                val summary = words.distributionSummary(
                    state.slots.size,
                    words.duration(plan.songDurationMs),
                    words.duration(plan.averageMs)
                )
                Text(
                    text = summary,
                    style = PbType.Body,
                    color = PbColors.TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = PbDimens.Grid)
                        .semantics { contentDescription = summary }
                )
                state.planNotice?.let { notice ->
                    Text(
                        text = notice,
                        style = PbType.Body,
                        color = PbColors.Primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = PbDimens.Grid)
                            .semantics {
                                contentDescription = notice
                                liveRegion = LiveRegionMode.Polite
                            }
                    )
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(state.slots) { index, slot ->
                        SlotRow(
                            slots = state.slots,
                            index = index,
                            onClick = { sheetIndex = index }
                        )
                    }
                }
                PbSecondaryButton(
                    label = words.distributeEvenly,
                    modifier = Modifier.padding(top = PbDimens.Grid),
                    onClick = { viewModel.distributeEvenly() }
                )
            }
            state.error?.let { PbErrorText(it) }
        }
        Column(modifier = Modifier.padding(PbDimens.ScreenMargin)) {
            PbPrimaryButton(label = words.next, enabled = plan != null) { viewModel.openSettings() }
        }
    }

    // The fallback to even timing must be heard, not only shown, and it is said here, before
    // the export starts.
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.LaunchedEffect(state.planNotice) {
        state.planNotice?.let { view.announceForAccessibility(it) }
    }

    val openIndex = sheetIndex
    if (openIndex != null && openIndex in state.slots.indices) {
        ModalBottomSheet(
            onDismissRequest = { sheetIndex = null },
            sheetState = sheetState,
            containerColor = PbColors.Elevated
        ) {
            SlotSheet(
                slots = state.slots,
                index = openIndex,
                onAdjust = { delta -> viewModel.adjustSlot(openIndex, delta) },
                onMoveUp = { viewModel.moveSlot(openIndex, -1) },
                onMoveDown = { viewModel.moveSlot(openIndex, +1) },
                onDelete = {
                    viewModel.deleteSlot(openIndex)
                    sheetIndex = null
                },
                onDone = { sheetIndex = null }
            )
        }
    }
}

@Composable
private fun SlotRow(slots: List<PlannedSlot>, index: Int, onClick: () -> Unit) {
    val slot = slots[index]
    val words = strings
    val spoken = words.slotSpoken(
        words.number(index + 1),
        words.number(slots.size),
        words.duration(slot.durationMs)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.ListRowMinHeight)
            .padding(vertical = PbDimens.Grid / 2)
            .background(PbColors.Surface, PbDimens.CardCorner)
            .clickable(onClick = onClick)
            .padding(horizontal = PbDimens.Grid * 2, vertical = PbDimens.Grid)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = spoken, style = PbType.Body, color = PbColors.TextPrimary, modifier = Modifier.weight(1f))
        PhotoThumbnail(
            uri = slot.photo.uri,
            contentDescription = words.photoNumber(words.number(index + 1))
        )
    }
}

@Composable
private fun SlotSheet(
    slots: List<PlannedSlot>,
    index: Int,
    onAdjust: (Long) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit
) {
    val words = strings
    val slot = slots[index]
    val view = androidx.compose.ui.platform.LocalView.current
    // Pressing a button that changes the duration must say the new duration; the number on
    // screen is no use to a user who cannot see it.
    var announcedDuration by androidx.compose.runtime.remember(index) {
        androidx.compose.runtime.mutableLongStateOf(slot.durationMs)
    }
    androidx.compose.runtime.LaunchedEffect(slot.durationMs) {
        if (slot.durationMs != announcedDuration) {
            announcedDuration = slot.durationMs
            view.announceForAccessibility(words.durationBecame(words.duration(slot.durationMs)))
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(PbDimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(PbDimens.Grid)
    ) {
        Text(
            text = words.photoOf(words.number(index + 1), words.number(slots.size)),
            style = PbType.SectionTitle,
            color = PbColors.TextPrimary,
            modifier = Modifier.semantics {
                heading()
                contentDescription = words.photoOf(words.number(index + 1), words.number(slots.size))
            }
        )
        Text(
            text = words.durationLabel(words.duration(slot.durationMs)),
            style = PbType.SectionTitle,
            color = PbColors.TextPrimary,
            modifier = Modifier.semantics {
                contentDescription = words.durationLabel(words.duration(slot.durationMs))
            }
        )
        PbSecondaryButton(label = words.addSecond) { onAdjust(1_000L) }
        PbSecondaryButton(label = words.removeSecond) { onAdjust(-1_000L) }
        if (index > 0) {
            PbSecondaryButton(label = words.moveUp, onClick = onMoveUp)
        }
        if (index < slots.size - 1) {
            PbSecondaryButton(label = words.moveDown, onClick = onMoveDown)
        }
        PbDangerButton(label = words.deletePhoto, onClick = onDelete)
        PbPrimaryButton(label = words.done, onClick = onDone)
        Box(modifier = Modifier.padding(bottom = PbDimens.Grid))
    }
}
