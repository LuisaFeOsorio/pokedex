package com.pokedex.domain.modelo

data class Pokemon(
    val id: Int,
    val nombre: String,
    val urlImagen: String?,
    val tipos: List<String>,
    val altura: Int,
    val peso: Int,
    val experienciaBase: Int,
    val habilidades: List<String>,
    val estadisticas: Map<String, Int>
)

data class EspeciePokemon(
    val id: Int,
    val nombre: String,
    val descripcionPokedex: String,
    val categoria: String,
    val tasaCaptura: Int,
    val felicidadBase: Int
)


data class DetallePokemon(
    val pokemon: Pokemon,
    val especie: EspeciePokemon?
)
