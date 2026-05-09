package com.pokedex.data.repositorio

import com.pokedex.data.local.entidad.EntidadEspeciePokemon
import com.pokedex.data.local.entidad.EntidadPokemon
import com.pokedex.data.remoto.dto.RespuestaDetallePokemon
import com.pokedex.data.remoto.dto.RespuestaEspeciePokemon
import com.pokedex.domain.modelo.EspeciePokemon
import com.pokedex.domain.modelo.Pokemon

object Mapeadores {
    fun RespuestaDetallePokemon.aEntidad(): EntidadPokemon {

        val urlImagen = sprites.otro?.artworkOficial?.front_default
            ?: sprites.front_default

        return EntidadPokemon(
            id = id,
            nombre = name,
            urlImagen = urlImagen,

            tipos = types.joinToString(",") { it.type.name },
            altura = height,
            peso = weight,
            experienciaBase = base_experience ?: 0,

            habilidades = abilities.joinToString(",") { it.ability.name },

            estadisticas = stats.joinToString(",") { "${it.stat.name}:${it.base_stat}" }
        )
    }

    fun RespuestaEspeciePokemon.aEntidad(): EntidadEspeciePokemon {

        val descripcion = entradasTextoPokedex
            .firstOrNull { it.language.name == "es" }?.textoPokedex
            ?: entradasTextoPokedex.firstOrNull { it.language.name == "en" }?.textoPokedex
            ?: "Sin descripción disponible"

        val categoria = generos
            .firstOrNull { it.language.name == "es" }?.genus
            ?: generos.firstOrNull { it.language.name == "en" }?.genus
            ?: ""

        return EntidadEspeciePokemon(
            id = id,
            nombre = name,

            descripcionPokedex = descripcion
                .replace("\n", " ")
                .replace("\u000c", " "),
            categoria = categoria,
            tasaCaptura = tasaCaptura,
            felicidadBase = felicidadBase ?: 0
        )
    }

    fun EntidadPokemon.aModelo(): Pokemon = Pokemon(
        id = id,
        nombre = nombre,
        urlImagen = urlImagen,

        tipos = tipos.split(",").filter { it.isNotBlank() },
        altura = altura,
        peso = peso,
        experienciaBase = experienciaBase,
        habilidades = habilidades.split(",").filter { it.isNotBlank() },

        estadisticas = estadisticas.split(",")
            .filter { it.isNotBlank() }
            .associate { entrada ->
                val (clave, valor) = entrada.split(":")
                clave to (valor.toIntOrNull() ?: 0)
            }
    )

    fun EntidadEspeciePokemon.aModelo(): EspeciePokemon = EspeciePokemon(
        id = id,
        nombre = nombre,
        descripcionPokedex = descripcionPokedex,
        categoria = categoria,
        tasaCaptura = tasaCaptura,
        felicidadBase = felicidadBase
    )
}
