package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cosmic Dark Scheme
private val CosmicColorScheme = darkColorScheme(
    primary = CosmicPrimary,
    secondary = CosmicSecondary,
    background = CosmicBackground,
    surface = CosmicSurface,
    onPrimary = Color(0xFF001A33),
    onSecondary = Color(0xFF1B003A),
    onBackground = CosmicOnBackground,
    onSurface = CosmicOnSurface
)

// Warm Organic Sand Scheme
private val SandColorScheme = lightColorScheme(
    primary = SandPrimary,
    secondary = SandSecondary,
    background = SandBackground,
    surface = SandSurface,
    onPrimary = Color.White,
    onSecondary = Color(0xFF1B120F),
    onBackground = SandOnBackground,
    onSurface = SandOnSurface
)

// Forest Cool Scheme
private val ForestColorScheme = darkColorScheme(
    primary = ForestPrimary,
    secondary = ForestSecondary,
    background = ForestBackground,
    surface = ForestSurface,
    onPrimary = Color(0xFF153F36),
    onSecondary = Color(0xFF004D40),
    onBackground = ForestOnBackground,
    onSurface = ForestOnSurface
)

// Retro Amber Scheme
private val AmberColorScheme = darkColorScheme(
    primary = AmberPrimary,
    secondary = AmberSecondary,
    background = AmberBackground,
    surface = AmberSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = AmberOnBackground,
    onSurface = AmberOnSurface
)

// Classic Blue Light Scheme
private val ClassicLightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    background = Color(0xFFFAFAFA),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF121212),
    onSurface = Color(0xFF121212)
)

@Composable
fun MyApplicationTheme(
    themeName: String = "Cosmic Dark",
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeName) {
        "Cosmic Dark" -> CosmicColorScheme
        "Warm Sand" -> SandColorScheme
        "Forest Cool" -> ForestColorScheme
        "Retro Amber" -> AmberColorScheme
        "Classic Light" -> ClassicLightColorScheme
        else -> CosmicColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
