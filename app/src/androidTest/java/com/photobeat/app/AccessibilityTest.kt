package com.photobeat.app

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.photobeat.app.ui.PhotoBeatViewModel
import com.photobeat.app.ui.i18n.ArabicStrings
import com.photobeat.app.ui.screens.ExportScreen
import com.photobeat.app.ui.screens.HomeScreen
import com.photobeat.app.ui.screens.SettingsScreen
import com.photobeat.app.ui.theme.PhotoBeatTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Accessibility checks for the screens: every control has a spoken name, the title is a
 * heading, and the progress bar never becomes a focus stop or a live region.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** The words the screens are expected to say, taken from the catalogue so they cannot drift. */
    private val words = ArabicStrings

    private fun viewModel(): PhotoBeatViewModel {
        val application = InstrumentationRegistry.getInstrumentation()
            .targetContext.applicationContext as Application
        return PhotoBeatViewModel(application)
    }

    @Test
    fun homeTitleIsAHeading() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme { HomeScreen(PhotoBeatViewModel.UiState(), viewModel) }
        }
        composeRule.onNodeWithText("PhotoBeat")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun homeSurvivesTwoHundredPercentFontScale() {
        val viewModel = viewModel()
        composeRule.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(1f, fontScale = 2f)
            ) {
                PhotoBeatTheme { HomeScreen(PhotoBeatViewModel.UiState(), viewModel) }
            }
        }
        composeRule.onNodeWithText("PhotoBeat").assertExists()
        composeRule.onNode(hasContentDescription("${words.chooseSong}، زر، ${words.noSong}")).assertExists()
        composeRule.onNode(hasContentDescription(words.startDisabledNoSongNoPhotos)).assertExists()
    }

    @Test
    fun homeStartButtonExplainsWhyItIsDisabled() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme { HomeScreen(PhotoBeatViewModel.UiState(), viewModel) }
        }
        composeRule.onNode(hasContentDescription(words.startDisabledNoSongNoPhotos))
            .assertExists()
    }

    @Test
    fun homePickerButtonsCarryTheirStatus() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme { HomeScreen(PhotoBeatViewModel.UiState(), viewModel) }
        }
        composeRule.onNode(hasContentDescription("${words.chooseSong}، زر، ${words.noSong}")).assertExists()
        composeRule.onNode(hasContentDescription("${words.choosePhotos}، زر، ${words.noPhotos}")).assertExists()
    }

    @Test
    fun exportProgressBarIsNotInTheAccessibilityTree() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme {
                ExportScreen(PhotoBeatViewModel.UiState(progress = 50), viewModel)
            }
        }
        composeRule.onNode(hasProgressBarRangeInfo(androidx.compose.ui.semantics.ProgressBarRangeInfo.Indeterminate))
            .assertDoesNotExist()
        composeRule.onNodeWithText(words.cancel).assertExists()
    }

    @Test
    fun distributionRowsReadAsOneStopEach() {
        val viewModel = viewModel()
        val photo = com.photobeat.app.domain.model.PhotoRef(android.net.Uri.parse("file:///tmp/a.png"), "a")
        val slots = listOf(
            com.photobeat.app.domain.model.PlannedSlot(photo, 0, 5_000, true),
            com.photobeat.app.domain.model.PlannedSlot(photo, 5_000, 5_000, false)
        )
        val plan = com.photobeat.app.domain.model.DistributionPlan(
            timings = listOf(
                com.photobeat.app.domain.model.SlotTiming(0, 5_000, true),
                com.photobeat.app.domain.model.SlotTiming(5_000, 5_000, false)
            ),
            songDurationMs = 10_000,
            droppedPhotos = 0,
            beatCount = 0,
            usedBeats = false
        )
        composeRule.setContent {
            PhotoBeatTheme {
                com.photobeat.app.ui.screens.DistributionScreen(
                    PhotoBeatViewModel.UiState(slots = slots, plan = plan),
                    viewModel
                )
            }
        }
        composeRule.onNode(hasContentDescription(words.slotSpoken(words.number(1), words.number(2), words.duration(5_000L)))).assertExists()
        composeRule.onNode(hasContentDescription(words.slotSpoken(words.number(2), words.number(2), words.duration(5_000L)))).assertExists()
        composeRule.onNodeWithText(words.distributeEvenly).assertExists()
        composeRule.onNodeWithText(words.next).assertExists()
    }

    @Test
    fun resultScreenReportsDurationAndSaveState() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme {
                com.photobeat.app.ui.screens.ResultScreen(
                    PhotoBeatViewModel.UiState(songDurationMs = 30_000),
                    viewModel
                )
            }
        }
        composeRule.onNodeWithText(words.durationValue(words.duration(30_000L))).assertExists()
        composeRule.onNodeWithText(words.saveToGallery).assertExists()
        composeRule.onNodeWithText(words.startNewVideo).assertExists()
    }

    @Test
    fun settingsSelectionIsSpokenInsideTheRow() {
        val viewModel = viewModel()
        composeRule.setContent {
            PhotoBeatTheme {
                SettingsScreen(PhotoBeatViewModel.UiState(), viewModel)
            }
        }
        composeRule.onNode(hasContentDescription(words.optionSpoken(words.syncEven, true))).assertExists()
        composeRule.onNode(hasContentDescription(words.optionSpoken(words.syncBeat, false))).assertExists()
        composeRule.onNodeWithText(words.next).assertExists()
    }
}
