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
package luci.sixsixsix.powerampache2.presentation.screens.main

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.delay
import luci.sixsixsix.powerampache2.presentation.screens.main.screens.LoggedInScreen
import luci.sixsixsix.powerampache2.presentation.screens.main.screens.LoginScreen
import luci.sixsixsix.powerampache2.presentation.screens.main.screens.components.LoadingShimmerScreen
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainViewModel
import luci.sixsixsix.powerampache2.presentation.screens.settings.SettingsViewModel

@OptIn(UnstableApi::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel,
    settingsViewModel: SettingsViewModel
) {
    val session by authViewModel.sessionStateFlow.collectAsState()
    val shouldShowLoginScreen = session == null
    var loginScreenVisible by remember { mutableStateOf(shouldShowLoginScreen) }

    LaunchedEffect(shouldShowLoginScreen) {
        delay(500)
        // show login screen with a delay to allow time to the token to refresh
        loginScreenVisible = shouldShowLoginScreen
    }

    if (authViewModel.state.isLoading) {
        LoadingShimmerScreen()
    } else {
        if (session != null) {
            LoggedInScreen(mainViewModel, authViewModel, settingsViewModel)
            loginScreenVisible = false
        } else {
            if (loginScreenVisible && shouldShowLoginScreen) {
                LoginScreen(viewModel = authViewModel, settingsViewModel = settingsViewModel)
            }
        }
    }
}
