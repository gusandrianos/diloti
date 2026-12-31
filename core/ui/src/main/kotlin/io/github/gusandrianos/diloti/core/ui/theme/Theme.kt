package io.github.gusandrianos.diloti.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun DilotiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) colorScheme.withRaisedSurfaces() else colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}

/** The default dark background is almost black, and cards barely stand out from it. This makes both lighter. */
private fun ColorScheme.withRaisedSurfaces() = copy(
    background = surfaceContainer,
    surface = surfaceContainer,
    surfaceContainerLow = surfaceContainerHigh,
    surfaceContainer = surfaceBright,
    surfaceContainerHigh = surfaceBright,
    surfaceContainerHighest = surfaceBright
)
