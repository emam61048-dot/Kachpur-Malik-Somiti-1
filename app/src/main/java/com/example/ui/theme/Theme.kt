package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = Emerald600,
  onPrimary = Color.White,
  primaryContainer = Emerald100,
  onPrimaryContainer = Emerald900,
  secondary = Emerald800,
  onSecondary = Color.White,
  secondaryContainer = Emerald50,
  onSecondaryContainer = Emerald900,
  tertiary = Blue600,
  onTertiary = Color.White,
  tertiaryContainer = Blue100,
  onTertiaryContainer = Slate900,
  background = Slate50,
  onBackground = Slate900,
  surface = Color.White,
  onSurface = Slate900,
  surfaceVariant = Slate100,
  onSurfaceVariant = Slate600,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = Slate50,
  surfaceContainer = Slate100,
  surfaceContainerHigh = Slate200,
  surfaceContainerHighest = Slate300,
  outline = Slate300,
  outlineVariant = Slate200,
  error = Rose600,
  onError = Color.White,
  errorContainer = Rose100,
  onErrorContainer = Rose700,
)

private val DarkColorScheme = darkColorScheme(
  primary = Emerald400,
  onPrimary = Emerald950,
  primaryContainer = Emerald900,
  onPrimaryContainer = Emerald100,
  secondary = Emerald500,
  onSecondary = Emerald950,
  secondaryContainer = Emerald800,
  onSecondaryContainer = Emerald50,
  tertiary = Blue400,
  onTertiary = Slate950,
  background = Slate950,
  onBackground = Slate100,
  surface = Slate900,
  onSurface = Slate100,
  surfaceVariant = Slate800,
  onSurfaceVariant = Slate300,
  surfaceContainerLowest = Slate950,
  surfaceContainerLow = Slate900,
  surfaceContainer = Slate800,
  surfaceContainerHigh = Slate700,
  surfaceContainerHighest = Slate600,
  outline = Slate600,
  outlineVariant = Slate700,
  error = Rose400,
  onError = Slate950,
  errorContainer = Color(0xFF4C0519),
  onErrorContainer = Rose100,
)

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SamitiTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
