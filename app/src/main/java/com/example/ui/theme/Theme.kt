package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WordOsColorScheme =
  lightColorScheme(
    primary = PolishPrimary,
    onPrimary = PolishOnPrimary,
    primaryContainer = PolishPrimaryContainer,
    onPrimaryContainer = PolishOnPrimaryContainer,
    secondary = PolishSecondary,
    onSecondary = Color.White,
    secondaryContainer = PolishSecondaryContainer,
    onSecondaryContainer = PolishOnSecondaryContainer,
    tertiary = PolishPurpleAccent,
    onTertiary = Color.White,
    background = PolishBackground,
    onBackground = TextPrimary,
    surface = PolishSurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = PolishSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderMedium,
    error = PolishRedAccent,
    onError = Color.White
  )

@Composable
fun WordOsTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = WordOsColorScheme,
    typography = Typography,
    content = content
  )
}


