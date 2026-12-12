package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SafeGuardianDarkScheme = darkColorScheme(
  primary = GoldPrimary,
  onPrimary = ObsidianBg,
  primaryContainer = Color(0xFF2B2312),
  onPrimaryContainer = GoldBright,
  secondary = CopperSecondary,
  onSecondary = ObsidianBg,
  secondaryContainer = Color(0xFF2D1E16),
  onSecondaryContainer = Color(0xFFF4C9B1),
  tertiary = StatusOk,
  onTertiary = ObsidianBg,
  background = ObsidianBg,
  onBackground = TextOnDark,
  surface = ObsidianSurface,
  onSurface = TextOnDark,
  surfaceVariant = ObsidianSurfaceVariant,
  onSurfaceVariant = TextMutedOnDark,
  outline = ObsidianOutline,
  error = StatusBad,
  onError = ObsidianBg,
)

private val SafeGuardianLightScheme = lightColorScheme(
  primary = DeepGoldPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFF6E9C8),
  onPrimaryContainer = Color(0xFF3E2A00),
  secondary = DeepCopperSecondary,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFF8DFD3),
  onSecondaryContainer = Color(0xFF471E0B),
  tertiary = StatusOkDark,
  onTertiary = Color.White,
  background = LightBg,
  onBackground = TextOnLight,
  surface = LightSurface,
  onSurface = TextOnLight,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = TextMutedOnLight,
  outline = LightOutline,
  error = StatusBadDark,
  onError = Color.White,
)

private val SafeGuardianShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
)

@Composable
fun SafeGuardianTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SafeGuardianDarkScheme else SafeGuardianLightScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = SafeGuardianTypography,
    shapes = SafeGuardianShapes,
    content = content,
  )
}
