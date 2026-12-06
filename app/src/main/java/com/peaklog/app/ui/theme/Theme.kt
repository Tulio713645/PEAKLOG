package com.peaklog.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ========== Cores do PeakLog ==========

private val primaryLight = Color(0xFF1976D2)      // Azul vibrante (motivação)
private val secondaryLight = Color(0xFF4CAF50)   // Verde (progresso/sucesso)
private val tertiaryLight = Color(0xFFFF6F00)    // Laranja (PRs e conquistas)

private val primaryDark = Color(0xFF64B5F6)
private val secondaryDark = Color(0xFF81C784)
private val tertiaryDark = Color(0xFFFFB74D)

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    secondary = secondaryLight,
    tertiary = tertiaryLight,
    primaryContainer = Color(0xFFE3F2FD),
    secondaryContainer = Color(0xFFE8F5E9),
    tertiaryContainer = Color(0xFFFFE0B2),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE)
)

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    secondary = secondaryDark,
    tertiary = tertiaryDark,
    primaryContainer = Color(0xFF1565C0),
    secondaryContainer = Color(0xFF388E3C),
    tertiaryContainer = Color(0xFFE65100),
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F)
)

@Composable
fun PeakLogTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
