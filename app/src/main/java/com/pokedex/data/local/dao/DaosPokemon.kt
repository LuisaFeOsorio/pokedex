package com.pokedex.data.local.dao

import androidx.room.*
import com.pokedex.data.local.entidad.EntidadEspeciePokemon
import com.pokedex.data.local.entidad.EntidadPokemon

@Dao
interface DaoPokemon {

    @Query("SELECT * FROM pokemon ORDER BY id ASC LIMIT :limite OFFSET :desplazamiento")
    suspend fun obtenerPaginaPokemon(limite: Int, desplazamiento: Int): List<EntidadPokemon>

    @Query("SELECT * FROM pokemon WHERE nombre LIKE '%' || :busqueda || '%' ORDER BY id ASC")
    suspend fun buscarPorNombre(busqueda: String): List<EntidadPokemon>

    @Query("SELECT * FROM pokemon WHERE tipos LIKE '%' || :tipo || '%' ORDER BY id ASC")
    suspend fun filtrarPorTipo(tipo: String): List<EntidadPokemon>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(listaPokemon: List<EntidadPokemon>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(pokemon: EntidadPokemon)

    @Query("SELECT COUNT(*) FROM pokemon")
    suspend fun contarPokemon(): Int
}

@Dao
interface DaoEspeciePokemon {


    @Query("SELECT * FROM especie_pokemon WHERE id = :id")
    suspend fun obtenerEspeciePorId(id: Int): EntidadEspeciePokemon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(especie: EntidadEspeciePokemon)
}
