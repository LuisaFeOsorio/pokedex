package com.pokedex.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pokedex.data.local.dao.DaoEspeciePokemon
import com.pokedex.data.local.dao.DaoPokemon
import com.pokedex.data.local.entidad.EntidadEspeciePokemon
import com.pokedex.data.local.entidad.EntidadPokemon

@Database(
    entities = [
        EntidadPokemon::class,        // Tabla: pokemon
        EntidadEspeciePokemon::class  // Tabla: especie_pokemon
    ],
    version = 1,
    exportSchema = false
)
abstract class BaseDeDatos : RoomDatabase() {

    abstract fun daoPokemon(): DaoPokemon
    abstract fun daoEspeciePokemon(): DaoEspeciePokemon
}
