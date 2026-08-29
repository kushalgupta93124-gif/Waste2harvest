package com.waste2harvest.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreen400,
    onPrimary = ForestGreen900,
    primaryContainer = ForestGreen700,
    onPrimaryContainer = ForestGreen100,
    secondary = ForestGreen300,
    onSecondary = ForestGreen900,
    tertiary = GoldenHarvest,
    background = ForestGreen900,
    onBackground = Color.White,
    surface = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFCBDAD2UL)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen500,
    onPrimary = Color.White,
    primaryContainer = ForestGreen100,
    onPrimaryContainer = ForestGreen900,
    secondary = ForestGreen400,
    onSecondary = Color.White,
    tertiary = GoldenHarvest,
    background = Color.White,
    onBackground = ForestGreen900,
    surface = Color.White,
    onSurface = ForestGreen900
)

@Composable
fun Waste2HarvestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}