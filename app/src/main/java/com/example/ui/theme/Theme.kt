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

private val DarkColorScheme =
  darkColorScheme(
    primary = SkoolynBlueAccent,
    secondary = SkoolynBlueSecondary,
    tertiary = SkoolynWhiteSoft,
    background = SkoolynNavyDark,
    surface = SkoolynNavyDark,
    onPrimary = SkoolynNavyDark,
    onSecondary = SkoolynWhitePure,
    onBackground = SkoolynWhitePure,
    onSurface = SkoolynWhitePure
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SkoolynBluePrimary,
    secondary = SkoolynBlueSecondary,
    tertiary = SkoolynBlueAccent,
    background = SkoolynWhiteSoft,
    surface = SkoolynWhitePure,
    onPrimary = SkoolynWhitePure,
    onSecondary = SkoolynWhitePure,
    onBackground = SkoolynTextDark,
    onSurface = SkoolynTextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to enforce brand colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
