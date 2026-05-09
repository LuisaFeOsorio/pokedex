package com.pokedex.core.navegacion

sealed class RutasApp(val ruta: String) {

    data object ListaPokemon : RutasApp("lista_pokemon")


    data object DetallePokemon : RutasApp("detalle_pokemon/{nombrePokemon}") {

        fun crearRuta(nombre: String) = "detalle_pokemon/$nombre"
    }
}
