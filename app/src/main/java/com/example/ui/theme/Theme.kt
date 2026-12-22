package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorWarmLow = androidx.compose.ui.graphics.Color(0xFFFAF9F7)

private val NavaratnaLightColorScheme = lightColorScheme(
  primary = Saffron600,
  onPrimary = PureWhite,
  primaryContainer = Saffron100,
  onPrimaryContainer = Saffron700,
  secondary = Emerald500,
  onSecondary = PureWhite,
  secondaryContainer = Emerald100,
  onSecondaryContainer = Emerald600,
  tertiary = Amber500,
  onTertiary = Slate900,
  tertiaryContainer = Amber100,
  onTertiaryContainer = Amber600,
  error = Crimson600,
  onError = PureWhite,
  errorContainer = Crimson100,
  onErrorContainer = Crimson700,
  background = WarmCanvas,
  onBackground = Slate900,
  surface = PureWhite,
  onSurface = Slate900,
  surfaceVariant = Slate100,
  onSurfaceVariant = Slate600,
  outline = Slate200,
  outlineVariant = Slate300,
  surfaceContainerLowest = PureWhite,
  surfaceContainerLow = ColorWarmLow,
  surfaceContainer = Slate100,
  surfaceContainerHigh = Slate200,
  surfaceContainerHighest = Slate300,
)

val NavaratnaShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NavaratnaTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = NavaratnaLightColorScheme,
    typography = NavaratnaTypography,
    shapes = NavaratnaShapes,
    content = content,
  )
}
