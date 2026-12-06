/**
 * Copyright (C) 2024  Antonio Tari
 *
 * This file is a part of Power Ampache 2
 * Ampache Android client application
 * @author Antonio Tari
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */
package luci.sixsixsix.powerampache2.presentation

import android.app.SearchManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import luci.sixsixsix.mrlog.L
import luci.sixsixsix.powerampache2.common.RandomThemeBackgroundColour
import luci.sixsixsix.powerampache2.domain.models.settings.PowerAmpTheme
import luci.sixsixsix.powerampache2.domain.utils.ShareManager.Companion.parseDeepLinkIntent
import luci.sixsixsix.powerampache2.presentation.screens.main.AuthViewModel
import luci.sixsixsix.powerampache2.presentation.screens.main.MainScreen
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainEvent
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainViewModel
import luci.sixsixsix.powerampache2.presentation.screens.settings.SettingsViewModel
import luci.sixsixsix.powerampache2.presentation.widget.SpinItWidgetProvider
import luci.sixsixsix.powerampache2.ui.theme.PowerAmpache2Theme

val LocalUnscaledDensity = staticCompositionLocalOf { Density(1f) }
val LocalScaledDensity = staticCompositionLocalOf { Density(1f) }

@AndroidEntryPoint
@OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {
    private lateinit var authViewModel: AuthViewModel
    private lateinit var mainViewModel: MainViewModel
    private lateinit var settingsViewModel: SettingsViewModel
    //private lateinit var homeScreenViewModel: HomeScreenViewModel
    //private val authViewModel: AuthViewModel by viewModels()
    //private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            authViewModel = hiltViewModel<AuthViewModel>(this)
            mainViewModel = hiltViewModel<MainViewModel>(this)
            settingsViewModel = hiltViewModel<SettingsViewModel>(this)
            // homeScreenViewModel = hiltViewModel<HomeScreenViewModel>(this)

            val localSettingsState by settingsViewModel.localSettingsStateFlow.collectAsState()
            val isDarkTheme = when (localSettingsState.theme) {
                PowerAmpTheme.SYSTEM -> isSystemInDarkTheme()
                PowerAmpTheme.DARK -> true
                PowerAmpTheme.LIGHT -> false
            }
            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }
            RandomThemeBackgroundColour.reset()
            RandomThemeBackgroundColour.isDarkTheme = isDarkTheme

            val systemDensity = LocalDensity.current
            val uiScale = localSettingsState.uiScale
            val allowedScaleValues = remember { listOf(100, 125, 150, 175, 200) }
            val snappedScale = allowedScaleValues.minByOrNull { kotlin.math.abs(it - uiScale) } ?: 100

            val scaledDensity = remember(systemDensity, snappedScale) {
                Density(
                    density = systemDensity.density * (snappedScale / 100f),
                    fontScale = systemDensity.fontScale
                )
            }

            CompositionLocalProvider(
                LocalUnscaledDensity provides systemDensity,
                LocalScaledDensity provides scaledDensity,
                LocalDensity provides scaledDensity
            ) {
                PowerAmpache2Theme(
                    darkTheme = isDarkTheme
                ) {
                    // A surface container using the 'background' color from the theme
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .systemBarsPadding()
                                .displayCutoutPadding()
                        ) {
                            MainScreen(
                                modifier = Modifier.fillMaxSize(),
                                authViewModel = authViewModel,
                                mainViewModel = mainViewModel,
                                settingsViewModel = settingsViewModel
                              //  homeScreenViewModel = homeScreenViewModel
                            )
                        }
                    }
                }
            }

            // parse intent for deeplink after initializing mainViewModel
            parseIntent(intent)
        }
    }

    override fun onRestart() {
        super.onRestart()
        // refresh token or autologin every time the app resumes
        if (this::authViewModel.isInitialized) {
            authViewModel.pingServer()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        parseIntent(intent)
    }

    private var spinItJob: Job? = null

    private fun parseIntent(intent: Intent) {
        when (intent.action) {
            SpinItWidgetProvider.WIDGET_ACTION_SPIN_IT,
            ACTION_QUICK_PLAY -> {
                spinItJob?.cancel()
                spinItJob = lifecycleScope.launch {
                    authViewModel.isLoginCompletedStateFlow.first { it }
                    mainViewModel.onEvent(MainEvent.OnFabPress)
                }
                setIntent(Intent())
            }
            MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH -> {
                val query = intent.getStringExtra(SearchManager.QUERY)
                val extras = intent.extras
                spinItJob?.cancel()
                spinItJob = lifecycleScope.launch {
                    authViewModel.isLoginCompletedStateFlow.first { it }
                    mainViewModel.onEvent(MainEvent.PlayFromVoiceSearch(query, extras))
                }
                setIntent(Intent())
            }
            ACTION_SEARCH -> {
                val query = intent.getStringExtra(SearchManager.QUERY).orEmpty()
                spinItJob?.cancel()
                spinItJob = lifecycleScope.launch {
                    authViewModel.isLoginCompletedStateFlow.first { it }
                    mainViewModel.onEvent(MainEvent.SetSearchOpen(true))
                    if (query.isNotBlank()) {
                        mainViewModel.onEvent(MainEvent.OnSearchQueryChange(query))
                    }
                }
                setIntent(Intent())
            }
            ACTION_OPEN_FEATURE -> {
                val feature = intent.getStringExtra(EXTRA_FEATURE)?.lowercase()?.trim().orEmpty()
                spinItJob?.cancel()
                spinItJob = lifecycleScope.launch {
                    authViewModel.isLoginCompletedStateFlow.first { it }
                    when {
                        feature.contains("playlist") || feature.contains("queue") || feature.contains("wiedergabe") ->
                            mainViewModel.onEvent(MainEvent.OpenQueue)
                        feature.contains("search") || feature.contains("suche") ->
                            mainViewModel.onEvent(MainEvent.SetSearchOpen(true))
                        feature.contains("player") || feature.contains("now") ->
                            mainViewModel.onEvent(MainEvent.OpenSongDetail)
                        feature.contains("quick") || feature.contains("music") || feature.contains("musik") ->
                            mainViewModel.onEvent(MainEvent.OnFabPress)
                    }
                }
                setIntent(Intent())
            }
            ACTION_PLAY_PAUSE -> {
                mainViewModel.onEvent(MainEvent.PlayPauseCurrent)
                setIntent(Intent())
            }
            ACTION_NEXT -> {
                mainViewModel.onEvent(MainEvent.SkipNext)
                setIntent(Intent())
            }
            ACTION_PREVIOUS -> {
                mainViewModel.onEvent(MainEvent.SkipPrevious)
                setIntent(Intent())
            }
            else -> {
                // TODO find out the action and wait for login complete as above
                //  this code still contains a hack in the view model, using a delay instead of waiting for autologin
                // parse deep link
                parseDeepLinkIntent(intent) { type, id, title, artist, webLink ->
                    try {
                        mainViewModel.onDeepLink(type, id, title, artist, webLink)
                    } catch (e: Exception) {
                        L.e(e)
                    }
                }
                setIntent(Intent())
            }
        }
    }

    companion object {
        const val ACTION_SEARCH = "de.kernrot.powerampache.ACTION_SEARCH"
        const val ACTION_OPEN_FEATURE = "de.kernrot.powerampache.ACTION_OPEN_FEATURE"
        const val ACTION_QUICK_PLAY = "de.kernrot.powerampache.ACTION_QUICK_PLAY"
        const val ACTION_PLAY_PAUSE = "de.kernrot.powerampache.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "de.kernrot.powerampache.ACTION_NEXT"
        const val ACTION_PREVIOUS = "de.kernrot.powerampache.ACTION_PREVIOUS"
        const val EXTRA_FEATURE = "feature"
    }
}

@Preview(
    name = "Automotive Preview",
    device = "spec:width=1280px,height=1606px,dpi=240",
    showBackground = true
)
@Composable
fun MainActivityPreview() {
    PowerAmpache2Theme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
        }
    }
}
