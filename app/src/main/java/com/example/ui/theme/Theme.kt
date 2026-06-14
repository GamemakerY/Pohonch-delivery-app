package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF09090B),
    surface = Color(0xFF18181B),
    onBackground = Color(0xFFFAFAFA),
    onSurface = Color(0xFFFAFAFA)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TextDeepZinc,
    onPrimary = BackgroundCard,
    secondary = SecondaryTextZinc,
    onSecondary = BackgroundCard,
    tertiary = OperationalOrange,
    background = BackgroundLight,
    surface = BackgroundCard,
    onBackground = TextDeepZinc,
    onSurface = TextDeepZinc,
    outline = BorderZinc
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Always light theme for Stripe-inspired enterprise dashboard
  dynamicColor: Boolean = false, // Disable dynamic colors to enforce the custom precise aesthetic
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
