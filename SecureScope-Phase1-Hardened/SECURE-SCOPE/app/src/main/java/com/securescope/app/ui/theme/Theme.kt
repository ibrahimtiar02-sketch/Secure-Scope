package com.securescope.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SecureScopeDarkColors = darkColorScheme(
    primary = Color(0xFF4CC9F0),
    onPrimary = Color(0xFF06202B),
    secondary = Color(0xFF72EFDD),
    onSecondary = Color(0xFF072A25),
    background = Color(0xFF0B1219),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF121C26),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1A2734),
    onSurfaceVariant = Color(0xFFA8B7C7),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0707)
)

@Composable
fun SecureScopeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SecureScopeDarkColors,
        content = content
    )
}
