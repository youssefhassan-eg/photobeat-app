package com.photobeat.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.photobeat.app.data.LanguageStore
import com.photobeat.app.ui.i18n.Catalogues
import com.photobeat.app.ui.i18n.LocalStrings
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.photobeat.app.ui.screens.AboutScreen
import com.photobeat.app.ui.screens.DistributionScreen
import com.photobeat.app.ui.screens.GuideScreen
import com.photobeat.app.ui.screens.ExportScreen
import com.photobeat.app.ui.screens.HomeScreen
import com.photobeat.app.ui.screens.ProjectsScreen
import com.photobeat.app.ui.screens.ResultScreen
import com.photobeat.app.ui.screens.SettingsScreen
import com.photobeat.app.ui.theme.PhotoBeatTheme

@Composable
fun PhotoBeatRoot(viewModel: PhotoBeatViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // The chosen language, or the phone's when the app speaks it. Everything below reads this
    // one catalogue, so a language change reaches every screen without restarting the app.
    val words = Catalogues.words(state.settings.appLanguage)
    val context = LocalContext.current
    LaunchedEffect(words.language) {
        runCatching { LanguageStore(context).save(words.language) }
    }
    val direction = if (words.language.isRightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr
    PhotoBeatTheme(mode = state.settings.themeMode) {
        CompositionLocalProvider(
            LocalStrings provides words,
            LocalLayoutDirection provides direction
        ) {
        Surface(modifier = Modifier.fillMaxSize(), color = com.photobeat.app.ui.theme.PbColors.Background) {
            when (state.screen) {
                PhotoBeatViewModel.Screen.HOME -> HomeScreen(state, viewModel)
                PhotoBeatViewModel.Screen.DISTRIBUTION -> DistributionScreen(state, viewModel)
                PhotoBeatViewModel.Screen.SETTINGS -> SettingsScreen(state, viewModel)
                PhotoBeatViewModel.Screen.EXPORTING -> ExportScreen(state, viewModel)
                PhotoBeatViewModel.Screen.RESULT -> ResultScreen(state, viewModel)
                PhotoBeatViewModel.Screen.PROJECTS -> ProjectsScreen(state, viewModel)
                PhotoBeatViewModel.Screen.ABOUT -> AboutScreen(state, viewModel)
                PhotoBeatViewModel.Screen.GUIDE -> GuideScreen(state, viewModel)
            }
        }
        }
    }
}
