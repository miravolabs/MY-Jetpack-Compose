package com.miravolabs.mycompose.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PurePink,
    onPrimary = PureWhite,
    secondary = PureBlue,
    onSecondary = PureWhite,
    tertiary = PureOrange,
    onTertiary = PureWhite,
    error = PureRed,
    onError = PureWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceContainer = DarkSurfaceContainer,
    onSecondaryContainer = PureWhite,
    onSurfaceVariant = DarkOnSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = PurePink,
    onPrimary = PureWhite,
    secondary = PureBlue,
    onSecondary = PureWhite,
    tertiary = PureOrange,
    onTertiary = PureWhite,
    error = PureRed,
    onError = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    surfaceContainer = PureWhite,
    onSurface = PureBlack,
    onSecondaryContainer = PureBlack,
    onSurfaceVariant = LightOnSurfaceVariant
)

@Composable
fun MyJetpackComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
