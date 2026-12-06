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
package luci.sixsixsix.powerampache2.presentation.screens.main.screens

import android.annotation.SuppressLint
import kotlin.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.navigation.dependency
import android.util.Log
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.isAutomotive
import luci.sixsixsix.powerampache2.presentation.LocalScaledDensity
import luci.sixsixsix.powerampache2.presentation.NavGraphs
import luci.sixsixsix.powerampache2.presentation.dialogs.IntroDialog
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.screens.main.AuthViewModel
import luci.sixsixsix.powerampache2.presentation.screens.main.screens.components.SheetDragHandle
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainEvent
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainViewModel
import luci.sixsixsix.powerampache2.presentation.screens.settings.SettingsViewModel
import luci.sixsixsix.powerampache2.presentation.screens_detail.song_detail.SongDetailScreen

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun LoggedInScreen(
    mainViewModel: MainViewModel,
    authViewModel: AuthViewModel,
    settingsViewModel: SettingsViewModel
) {
    val state = mainViewModel.state
    val songState by mainViewModel.currentSongStateFlow().collectAsState()
    val scaffoldState = rememberBottomSheetScaffoldState()

    if (state.errorMessage != "") {
        LaunchedEffect(scaffoldState.snackbarHostState, state.errorMessage) {
            scaffoldState.snackbarHostState.showSnackbar(
                message = state.errorMessage,
                withDismissAction = true,
                duration = SnackbarDuration.Long
            ).apply {
                when (this) {
                    SnackbarResult.Dismissed ->
                        mainViewModel.onEvent(MainEvent.OnDismissUserMessage)
                    SnackbarResult.ActionPerformed ->
                        mainViewModel.onEvent(MainEvent.OnDismissUserMessage)
                }
            }
        }
    }

    LaunchedEffect(scaffoldState.bottomSheetState, songState) {
        if (songState == null && scaffoldState.bottomSheetState.currentValue == SheetValue.Expanded) {
            try {
                scaffoldState.bottomSheetState.hide()
            } catch (e: Exception) {
                Log.e("LoggedInScreen", (e).toString())
            }
        }
    }

    var introDialogVisible by remember { mutableStateOf(settingsViewModel.shouldShowIntroDialog()) }

    AnimatedVisibility(introDialogVisible) {
        IntroDialog {
            introDialogVisible = false
            settingsViewModel.onDismissIntroDialog()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalDensity provides LocalScaledDensity.current) {
                DestinationsNavHost(
                    navGraph = NavGraphs.root,
                    dependenciesContainerBuilder = {
                        // those are declared in the activity
                        dependency(mainViewModel)
                        dependency(authViewModel)
                        dependency(settingsViewModel)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Fixed bottom player bar
        SheetDragHandle(
            scaffoldState = rememberBottomSheetScaffoldState(),
            mainViewModel = mainViewModel
        )
    }
}

@Composable
fun getPeakHeight(song: SongUI?): Dp {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLargeDisplay = context.isAutomotive || configuration.screenWidthDp >= 800
    return if (isLargeDisplay) 90.dp else dimensionResource(id = R.dimen.miniPlayer_height)
}
