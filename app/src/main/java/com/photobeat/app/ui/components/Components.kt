package com.photobeat.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.photobeat.app.ui.theme.PbColors
import com.photobeat.app.ui.theme.PbDimens
import com.photobeat.app.ui.theme.PbType

/** Primary action: full width, 72dp minimum, yellow with dark text. */
@Composable
fun PbPrimaryButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledSpokenName: String = label,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PbDimens.ButtonCorner,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) PbColors.Primary else PbColors.DisabledSurface,
            contentColor = if (enabled) PbColors.OnPrimary else PbColors.DisabledText
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.PrimaryButtonHeight)
            .semantics {
                contentDescription = if (enabled) label else disabledSpokenName
            }
    ) {
        Text(text = label, style = PbType.Button, textAlign = TextAlign.Center)
    }
}

/** Secondary action: full width, 64dp minimum, outlined. */
@Composable
fun PbSecondaryButton(
    label: String,
    spokenName: String = label,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = PbDimens.ButtonCorner,
        border = BorderStroke(2.dp, PbColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PbColors.TextPrimary),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.SecondaryButtonHeight)
            .semantics { contentDescription = spokenName }
    ) {
        Text(text = label, style = PbType.Button, textAlign = TextAlign.Center)
    }
}

@Composable
fun PbDangerButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = PbDimens.ButtonCorner,
        border = BorderStroke(2.dp, PbColors.Danger),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PbColors.Danger),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.SecondaryButtonHeight)
            .semantics { contentDescription = label }
    ) {
        Text(text = label, style = PbType.Button, textAlign = TextAlign.Center)
    }
}

@Composable
fun PbTextButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PbDimens.TextButtonHeight)
            .semantics { contentDescription = label }
    ) {
        Text(text = label, style = PbType.Body, color = PbColors.TextPrimary)
    }
}

/** Screen heading, 32sp, takes accessibility focus when the screen opens. */
@Composable
fun PbScreenTitle(text: String, modifier: Modifier = Modifier, focusRequester: FocusRequester? = null) {
    Text(
        text = text,
        style = PbType.ScreenTitle,
        color = PbColors.TextPrimary,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = PbDimens.Grid)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .focusTarget()
            .semantics { heading() }
    )
}

/** Card with a small label and a status line. Not its own focus stop. */
@Composable
fun PbInfoCard(label: String, status: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PbColors.Surface, PbDimens.CardCorner)
            .padding(PbDimens.Grid * 2),
        verticalArrangement = Arrangement.spacedBy(PbDimens.Grid / 2)
    ) {
        Text(text = label, style = PbType.Smallest, color = PbColors.TextSecondary)
        Text(text = status, style = PbType.Body, color = PbColors.TextPrimary)
    }
}

@Composable
fun PbSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = PbType.SectionTitle,
        color = PbColors.TextPrimary,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun PbGroupTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = PbType.GroupTitle,
        color = PbColors.TextSecondary,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun PbDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 1.dp)
            .background(PbColors.Divider)
    )
}

val PbRoundedSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

@Composable
fun PbErrorText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = PbType.Body,
        color = PbColors.Danger,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = text
                liveRegion = LiveRegionMode.Polite
            }
    )
}

/** The one back control each screen after the first one carries. */
@Composable
fun PbBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val words = com.photobeat.app.ui.i18n.strings
    OutlinedButton(
        onClick = onClick,
        shape = PbDimens.ButtonCorner,
        border = BorderStroke(2.dp, PbColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PbColors.TextPrimary),
        modifier = modifier
            .heightIn(min = PbDimens.MinTouch)
            .semantics { contentDescription = words.back }
    ) {
        Text(text = words.back, style = PbType.Button)
    }
}

val PbTransparent: Color = Color.Transparent
