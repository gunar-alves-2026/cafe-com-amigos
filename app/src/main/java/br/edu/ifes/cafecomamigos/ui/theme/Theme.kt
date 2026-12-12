package br.edu.ifes.cafecomamigos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta "cafeteria": tons de café e creme. Usada no app inteiro via MaterialTheme.colorScheme.
private val CoresClaras = lightColorScheme(
    primary = Color(0xFF6F4E37),          // café
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E3D3), // creme
    onPrimaryContainer = Color(0xFF2B1A10),
    secondary = Color(0xFF8D6E63),
    secondaryContainer = Color(0xFFEFDFD6),
    tertiary = Color(0xFF4E7D5B),         // verde (status "pronto")
    background = Color(0xFFFFFBF8),
    surface = Color(0xFFFFFBF8),
)

private val CoresEscuras = darkColorScheme(
    primary = Color(0xFFE0BFA5),
    onPrimary = Color(0xFF3E2618),
    primaryContainer = Color(0xFF56392A),
    onPrimaryContainer = Color(0xFFF3E3D3),
    secondary = Color(0xFFD7C2B8),
    secondaryContainer = Color(0xFF4A3A33),
    tertiary = Color(0xFF9CCFA8),
)

@Composable
fun CafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) CoresEscuras else CoresClaras,
        content = content,
    )
}
