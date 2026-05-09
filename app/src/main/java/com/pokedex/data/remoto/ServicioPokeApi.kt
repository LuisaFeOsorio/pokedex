package com.pokedex.data.remoto

import com.pokedex.data.remoto.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ServicioPokeApi {

    @GET("pokemon")
    suspend fun obtenerListaPokemon(
        @Query("limit") limite: Int = 20,
        @Query("offset") desplazamiento: Int = 0
    ): RespuestaListaPokemon

    @GET("pokemon/{nombre}")
    suspend fun obtenerDetallePokemon(
        @Path("nombre") nombre: String
    ): RespuestaDetallePokemon

    @GET("type/{tipo}")
    suspend fun obtenerPokemonPorTipo(
        @Path("tipo") tipo: String
    ): RespuestaTipo

    @GET("generation/{id}")
    suspend fun obtenerGeneracion(
        @Path("id") id: Int
    ): RespuestaGeneracion

    @GET("pokemon-species/{nombre}")
    suspend fun obtenerEspeciePokemon(
        @Path("nombre") nombre: String
    ): RespuestaEspeciePokemon
}
