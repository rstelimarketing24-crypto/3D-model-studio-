package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioDarkScheme = darkColorScheme(
  primary = ElectricLime,
  onPrimary = OnElectricLime,
  primaryContainer = LimeContainer,
  onPrimaryContainer = ElectricLime,
  secondary = HoloCyan,
  onSecondary = OnHoloCyan,
  secondaryContainer = CyanContainer,
  onSecondaryContainer = HoloCyan,
  tertiary = NishaRose,
  onTertiary = OnNishaRose,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = StudioSurface,
  onSurface = TextPrimary,
  surfaceVariant = StudioSurfaceHigh,
  onSurfaceVariant = TextSecondary,
  surfaceContainer = StudioSurface,
  surfaceContainerHigh = StudioSurfaceHigh,
  surfaceContainerHighest = StudioSurfaceHighest,
  outline = StudioOutline,
  error = ErrorRed,
)

private val StudioShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
)

@Composable
fun JajaliStudioTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = StudioDarkScheme,
    typography = StudioTypography,
    shapes = StudioShapes,
    content = content,
  )
}
