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
package luci.sixsixsix.powerampache2.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import luci.sixsixsix.powerampache2.R

private val DarkColorScheme: ColorScheme
    @Composable
    get() = darkColorScheme(
        primary = primaryDark,
        onPrimary = onPrimaryDark,
        primaryContainer = Color(0xFF1F4C4C),
        onPrimaryContainer = Color(0xFF9DE0E0),
        inversePrimary = Color(0xFF1B6B6B),
        secondary = Color(0xFFB8C0CC),
        onSecondary = Color(0xFF2D2F33),
        secondaryContainer = colorResource(R.color.secondaryContainerDark),
        onSecondaryContainer = colorResource(R.color.onSecondaryContainerDark),
        tertiary = colorResource(R.color.tertiaryDark),
        onTertiary = colorResource(R.color.onTertiaryDark),
        tertiaryContainer = Color(0xFF6E2A00),
        onTertiaryContainer = Color(0xFFF7C9A1),
        background = Color(0xFF282E2C),
        onBackground = onBackgroundDark,
        surface = surfaceDark,
        onSurface = colorResource(R.color.onSurfaceDark),
        surfaceVariant = colorResource(R.color.surfaceVariantDark),
        onSurfaceVariant = onSurfaceVariantDark,
        surfaceTint = Color(0xFFF2A591),
        inverseSurface = Color(0xFFDFE5E3),
        inverseOnSurface = Color(0xFF333B38),
        error = errorDark,
        onError = Color(0xFF520417),
        errorContainer = Color(0xFF800322),
        onErrorContainer = Color(0xFFFAB4C5),
        outline = colorResource(R.color.outlineDark),
        outlineVariant = Color(0xFF4E5359),
        scrim = Color(0xFF0B0D0C)
    ).apply {
        additionalColours = AdditionalDarkColours
    }

private val LightColorScheme
    @Composable
    get() = lightColorScheme(
        primary = Color(0xFF1B6B6B),
        onPrimary = Color(0xFFF2FFFF),
        primaryContainer = Color(0xFF9DE0E0),
        onPrimaryContainer = Color(0xFF0D2121),
        inversePrimary = Color(0xFF70CCCC),
        secondary = Color(0xFF4F5661),
        onSecondary = Color(0xFFFFF8F7),
        secondaryContainer = Color(0xFFCFD8E5),
        onSecondaryContainer = Color(0xFF161719),
        tertiary = colorResource(id = R.color.tertiaryLight),
        onTertiary = Color(0xFFFAF3ED),
        tertiaryContainer = Color(0xFFF7C9A1),
        onTertiaryContainer = Color(0xFF260D00),
        background = colorResource(R.color.backgroundLight),
        onBackground = colorResource(R.color.onBackgroundLight),
        surface = colorResource(R.color.surfaceLight),
        onSurface = colorResource(R.color.onSurfaceLight),
        surfaceVariant = Color(0xFFDFE5E3),
        onSurfaceVariant = colorResource(R.color.onSurfaceVariantLight),
        surfaceTint = Color(0xFF993412),
        inverseSurface = Color(0xFF333B38),
        inverseOnSurface = Color(0xFFEBF2F0),
        error = Color(0xFF990127),
        onError = Color(0xFFFFF5F9),
        errorContainer = Color(0xFFFAB4C5),
        onErrorContainer = Color(0xFF26020B),
        outline = Color(0xFF879099),
        outlineVariant = Color(0xFFCBCED1),
        scrim = Color(0xFF0B0D0C)
    ).apply {
        additionalColours = AdditionalLightColours
    }

@Composable
fun PowerAmpache2Theme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
