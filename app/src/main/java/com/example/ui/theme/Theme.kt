package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = ForestPrimary,
  onPrimary = ForestOnPrimary,
  primaryContainer = SageContainer,
  onPrimaryContainer = ForestOnContainer,
  secondary = TerracottaSecondary,
  onSecondary = TerracottaOnSecondary,
  secondaryContainer = TerracottaContainer,
  onSecondaryContainer = TerracottaOnContainer,
  tertiary = BrassTertiary,
  onTertiary = BrassOnTertiary,
  tertiaryContainer = BrassContainer,
  onTertiaryContainer = BrassOnContainer,
  background = AlabasterBackground,
  onBackground = EspressoOnBackground,
  surface = PureCreamSurface,
  onSurface = EspressoOnBackground,
  surfaceVariant = WarmSandSurfaceVariant,
  onSurfaceVariant = SlateOnSurfaceVariant,
  surfaceContainerLowest = PureCreamSurface,
  surfaceContainerLow = ColorTokens.SurfaceLowLight,
  surfaceContainer = WarmSandSurfaceVariant,
  surfaceContainerHigh = ColorTokens.SurfaceHighLight,
  outline = StoneOutline,
  outlineVariant = StoneOutlineVariant,
  error = ErrorRed,
  errorContainer = ErrorContainer
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkForestPrimary,
  onPrimary = DarkForestOnPrimary,
  primaryContainer = DarkSageContainer,
  onPrimaryContainer = DarkForestOnContainer,
  secondary = DarkTerracottaSecondary,
  onSecondary = DarkTerracottaOnSecondary,
  secondaryContainer = DarkTerracottaContainer,
  onSecondaryContainer = DarkTerracottaOnContainer,
  tertiary = DarkBrassTertiary,
  tertiaryContainer = DarkBrassContainer,
  background = CharcoalBackground,
  onBackground = BoneOnBackground,
  surface = CharcoalSurface,
  onSurface = BoneOnBackground,
  surfaceVariant = CharcoalSurfaceVariant,
  onSurfaceVariant = WarmGrayOnSurfaceVariant,
  surfaceContainerLowest = CharcoalBackground,
  surfaceContainerLow = CharcoalSurface,
  surfaceContainer = CharcoalSurfaceVariant,
  outline = CharcoalOutline
)

private object ColorTokens {
  val SurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFF6F3EE)
  val SurfaceHighLight = androidx.compose.ui.graphics.Color(0xFFEBE5DC)
}

val MercatoShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MercatoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = MercatoTypography,
    shapes = MercatoShapes,
    content = content
  )
}
