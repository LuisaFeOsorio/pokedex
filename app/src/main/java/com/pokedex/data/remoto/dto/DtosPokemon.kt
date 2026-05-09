package com.pokedex.data.remoto.dto

import com.google.gson.annotations.SerializedName

data class RespuestaListaPokemon(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<ItemListaPokemon>
)

data class ItemListaPokemon(
    val name: String,
    val url: String
) {
    // Extraemos el ID desde la URL: ".../pokemon/1/" → 1
    val id: Int get() = url.trimEnd('/').split('/').last().toIntOrNull() ?: 0
}

data class RespuestaDetallePokemon(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val base_experience: Int?,
    val sprites: Sprites,
    val types: List<RanuraTipo>,
    val stats: List<RanuraEstadistica>,
    val abilities: List<RanuraHabilidad>
)

data class Sprites(
    val front_default: String?,
    @SerializedName("other")
    val otro: OtrasImagenes?
)

data class OtrasImagenes(
    @SerializedName("official-artwork")
    val artworkOficial: ArtworkOficial?
)

data class ArtworkOficial(
    val front_default: String?
)

data class RanuraTipo(
    val slot: Int,
    val type: RecursoNombrado
)

data class RanuraEstadistica(
    val base_stat: Int,
    val stat: RecursoNombrado
)

data class RanuraHabilidad(
    val ability: RecursoNombrado,
    val is_hidden: Boolean
)

// Estructura genérica que aparece en muchos lugares de la API
data class RecursoNombrado(
    val name: String,
    val url: String
)

data class RespuestaTipo(
    val id: Int,
    val name: String,
    @SerializedName("pokemon")
    val listaPokemon: List<RanuraTipoPokemon>
)

data class RanuraTipoPokemon(
    val pokemon: RecursoNombrado,
    val slot: Int
)

data class RespuestaGeneracion(
    val id: Int,
    val name: String,
    @SerializedName("pokemon_species")
    val especiesPokemon: List<RecursoNombrado>
)

data class RespuestaEspeciePokemon(
    val id: Int,
    val name: String,
    @SerializedName("flavor_text_entries")
    val entradasTextoPokedex: List<EntradaTextoPokedex>,
    @SerializedName("genera")
    val generos: List<Genero>,
    @SerializedName("capture_rate")
    val tasaCaptura: Int,
    @SerializedName("base_happiness")
    val felicidadBase: Int?
)

data class EntradaTextoPokedex(
    @SerializedName("flavor_text")
    val textoPokedex: String,
    val language: RecursoNombrado
)

data class Genero(
    val genus: String,
    val language: RecursoNombrado
)
