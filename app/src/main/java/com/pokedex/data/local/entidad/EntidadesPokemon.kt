package com.pokedex.data.local.entidad

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon")
data class EntidadPokemon(
    @PrimaryKey val id: Int,
    val nombre: String,
    val urlImagen: String?,
    val tipos: String,
    val altura: Int,
    val peso: Int,
    val experienciaBase: Int,
    val habilidades: String,
    val estadisticas: String,
    val guardadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "especie_pokemon")
data class EntidadEspeciePokemon(
    @PrimaryKey val id: Int,
    val nombre: String,
    val descripcionPokedex: String,  // Texto descriptivo de la Pokédex (en español si existe)
    val categoria: String,           // Ej: "Pokémon Ratón", "Pokémon Llama"
    val tasaCaptura: Int,            // 0–255: mayor número = más fácil de capturar
    val felicidadBase: Int           // Felicidad inicial al capturarlo
)
