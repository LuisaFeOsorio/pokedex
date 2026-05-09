package com.pokedex.core.utilidades

sealed class ResultadoPeticion<out T> {
    data object Cargando : ResultadoPeticion<Nothing>()
    data class Exito<T>(val datos: T) : ResultadoPeticion<T>()
    data class Error(val mensaje: String) : ResultadoPeticion<Nothing>()
}
