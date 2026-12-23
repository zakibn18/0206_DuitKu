package com.example.duitku.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DuitKuNavy,
    secondary = DuitKuOrange,
    tertiary = DuitKuGreen
)

private val LightColorScheme = lightColorScheme(
    primary = DuitKuNavy,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = DuitKuOrange,
    onSecondary = DuitKuOrangeInk,
    tertiary = DuitKuGreen,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = DuitKuCream,
    onBackground = DuitKuNavy,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = DuitKuNavy,
    onSurfaceVariant = DuitKuBody,
    outline = DuitKuLine,
    outlineVariant = DuitKuMint,
    error = DuitKuError,
    tertiaryContainer = DuitKuMint,
    onTertiaryContainer = DuitKuGreenInk,
    secondaryContainer = DuitKuOrangeContainer
)

@Composable
fun DuitKuTheme(
    darkTheme: Boolean = false,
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
