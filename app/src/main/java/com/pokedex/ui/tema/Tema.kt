package com.pokedex.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaColores = lightColorScheme(
    primary = Color(0xFFCC0000),          // Rojo Pokéball
    onPrimary = Color.White,
    secondary = Color(0xFF3B5CA8),        // Azul complementario
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),       // Fondo gris claro
    surface = Color.White,
)

@Composable
fun TemaPokedex(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaColores,
        content = contenido
    )
}
