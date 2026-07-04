package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val SafeRouteColorScheme = darkColorScheme(
  primary = SafeGreen,
  secondary = NeonBlue,
  tertiary = WarningYellow,
  background = ObsidianBg,
  surface = SlateSurface,
  onPrimary = TextDark,
  onSecondary = TextPrimary,
  onTertiary = TextDark,
  onBackground = TextPrimary,
  onSurface = TextPrimary,
  error = DangerRed
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for that hacker premium feel
  dynamicColor: Boolean = false, // Use our brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme = SafeRouteColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
