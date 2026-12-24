package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
  val headerStart: Color,
  val headerMid: Color,
  val headerEnd: Color,
  val cardSurface: Color,
  val subtleSurface: Color,
  val cardBorder: Color,
  val segmentedTrack: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val incomeBg: Color,
  val incomeBorder: Color,
  val incomeSolid: Color,
  val incomeText: Color,
  val incomeBadgeBg: Color,
  val incomeBadgeText: Color,
  val expenseBg: Color,
  val expenseBorder: Color,
  val expenseSolid: Color,
  val expenseText: Color,
  val expenseBadgeBg: Color,
  val expenseBadgeText: Color,
  val walletGold: Color,
  val zapAmber: Color,
  val toastBg: Color,
  val toastText: Color,
  val exportSecondaryBg: Color,
  val exportSecondaryText: Color,
  val restoreBorder: Color,
  val restoreText: Color,
  val infoBg: Color,
  val infoBorder: Color,
  val infoText: Color,
  val navInactive: Color
)

private val LightSemanticColors = SemanticColors(
  headerStart = Emerald700,
  headerMid = Emerald800,
  headerEnd = Teal900,
  cardSurface = PureWhite,
  subtleSurface = Slate50,
  cardBorder = Slate100,
  segmentedTrack = Slate200.copy(alpha = 0.85f),
  textPrimary = Slate900,
  textSecondary = Slate600,
  textMuted = Slate500,
  incomeBg = Emerald50,
  incomeBorder = Emerald100,
  incomeSolid = Emerald600,
  incomeText = Emerald800,
  incomeBadgeBg = Emerald100,
  incomeBadgeText = Emerald700,
  expenseBg = Rose50,
  expenseBorder = Rose100,
  expenseSolid = Rose600,
  expenseText = Rose800,
  expenseBadgeBg = Rose100,
  expenseBadgeText = Rose700,
  walletGold = Amber300,
  zapAmber = Amber500,
  toastBg = Slate900,
  toastText = PureWhite,
  exportSecondaryBg = Slate800,
  exportSecondaryText = PureWhite,
  restoreBorder = Emerald300,
  restoreText = Emerald800,
  infoBg = Emerald50.copy(alpha = 0.85f),
  infoBorder = Emerald100,
  infoText = Emerald900,
  navInactive = Slate400
)

private val DarkSemanticColors = SemanticColors(
  headerStart = Emerald900,
  headerMid = Emerald800,
  headerEnd = Teal900,
  cardSurface = DarkSurface,
  subtleSurface = DarkSurfaceElevated,
  cardBorder = DarkBorder,
  segmentedTrack = DarkSurfaceElevated,
  textPrimary = PureWhite,
  textSecondary = Color(0xFFCBD5E1),
  textMuted = Color(0xFF94A3B8),
  incomeBg = DarkIncomeSurface,
  incomeBorder = DarkIncomeBorder,
  incomeSolid = Emerald600,
  incomeText = Emerald300,
  incomeBadgeBg = DarkIncomeBorder.copy(alpha = 0.45f),
  incomeBadgeText = Emerald300,
  expenseBg = DarkExpenseSurface,
  expenseBorder = DarkExpenseBorder,
  expenseSolid = Rose600,
  expenseText = Rose400,
  expenseBadgeBg = DarkExpenseBorder.copy(alpha = 0.45f),
  expenseBadgeText = Rose400,
  walletGold = Amber300,
  zapAmber = Amber500,
  toastBg = Color(0xFF020617),
  toastText = PureWhite,
  exportSecondaryBg = Color(0xFF334155),
  exportSecondaryText = PureWhite,
  restoreBorder = Emerald500,
  restoreText = Emerald300,
  infoBg = DarkIncomeSurface,
  infoBorder = DarkIncomeBorder,
  infoText = Emerald200,
  navInactive = Slate500
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
  primary = Emerald700,
  onPrimary = PureWhite,
  primaryContainer = Emerald50,
  onPrimaryContainer = Emerald900,
  secondary = Emerald600,
  onSecondary = PureWhite,
  error = Rose600,
  onError = PureWhite,
  errorContainer = Rose50,
  onErrorContainer = Rose800,
  background = Slate50,
  onBackground = Slate900,
  surface = PureWhite,
  onSurface = Slate900,
  surfaceVariant = Slate100,
  onSurfaceVariant = Slate600,
  outline = Slate200
)

private val DarkColorScheme = darkColorScheme(
  primary = Emerald400,
  onPrimary = Emerald900,
  primaryContainer = DarkIncomeSurface,
  onPrimaryContainer = Emerald200,
  secondary = Emerald500,
  onSecondary = DarkCanvas,
  error = Rose400,
  onError = DarkExpenseSurface,
  errorContainer = DarkExpenseSurface,
  onErrorContainer = Rose200,
  background = DarkCanvas,
  onBackground = PureWhite,
  surface = DarkSurface,
  onSurface = PureWhite,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = Color(0xFFCBD5E1),
  outline = DarkBorder
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp)
)

object AppTheme {
  val semantic: SemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalSemanticColors.current
}

@Composable
fun DailyKotiTakaTheme(
  isBengali: Boolean = true,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
  val typography = appTypographyFor(isBengali)

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AppShapes,
      content = content
    )
  }
}
