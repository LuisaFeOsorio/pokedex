package com.pokedex.domain.repositorio

import com.pokedex.core.utilidades.ResultadoPeticion
import com.pokedex.domain.modelo.DetallePokemon
import com.pokedex.domain.modelo.Pokemon

/**
 * Interfaz que define qué puede hacer el repositorio de Pokémon.
 * La UI y los ViewModels solo conocen esta interfaz, no la implementación.
 * Esto permite cambiar fácilmente la fuente de datos sin tocar la UI.
 */
interface RepositorioPokemon {

    /** Obtiene una página de la lista de Pokémon (para el scroll infinito) */
    suspend fun obtenerListaPokemon(pagina: Int, tamanioPagina: Int): ResultadoPeticion<List<Pokemon>>

    /** Obtiene el detalle completo de un Pokémon por nombre */
    suspend fun obtenerDetallePokemon(nombre: String): ResultadoPeticion<DetallePokemon>

    /** Busca Pokémon por nombre (puede ser parcial) */
    suspend fun buscarPorNombre(consulta: String): ResultadoPeticion<List<Pokemon>>

    /** Filtra Pokémon por tipo (ej: "fire", "water") */
    suspend fun filtrarPorTipo(tipo: String): ResultadoPeticion<List<Pokemon>>
}
