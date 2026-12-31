package com.example.boilerplate.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF765B08),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDF92),
        onPrimaryContainer = Color(0xFF251A00),
        secondary = Color(0xFF6A5D3F),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFF2BB10),
        onPrimary = Color(0xFF3E2E00),
        primaryContainer = Color(0xFF594400),
        onPrimaryContainer = Color(0xFFFFDF92),
        secondary = Color(0xFFD7C4A0),
    )

/** The one theme for the whole app. */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
