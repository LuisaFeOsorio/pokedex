package com.pokedex.data.repositorio

import com.pokedex.data.local.dao.DaoEspeciePokemon
import com.pokedex.data.local.dao.DaoPokemon
import com.pokedex.data.remoto.ServicioPokeApi
import com.pokedex.data.repositorio.Mapeadores.aEntidad
import com.pokedex.data.repositorio.Mapeadores.aModelo
import com.pokedex.domain.modelo.DetallePokemon
import com.pokedex.domain.modelo.Pokemon
import com.pokedex.domain.repositorio.RepositorioPokemon
import com.pokedex.core.utilidades.ResultadoPeticion
import com.pokedex.core.utilidades.UtilRed
import javax.inject.Inject

class RepositorioPokemonImpl @Inject constructor(
    private val servicioApi: ServicioPokeApi,       // Fuente remota (internet)
    private val daoPokemon: DaoPokemon,             // Fuente local (Room/SQLite)
    private val daoEspecie: DaoEspeciePokemon,      // Fuente local para especies
    private val utilRed: UtilRed                    // Verificador de conexión
) : RepositorioPokemon {

    override suspend fun obtenerListaPokemon(
        pagina: Int,
        tamanioPagina: Int
    ): ResultadoPeticion<List<Pokemon>> {
        val desplazamiento = pagina * tamanioPagina

        return if (utilRed.hayConexion()) {

            try {

                val respuestaLista = servicioApi.obtenerListaPokemon(
                    limite = tamanioPagina,
                    desplazamiento = desplazamiento
                )

                val listaPokemon = respuestaLista.results.map { itemLista ->
                    val detalle = servicioApi.obtenerDetallePokemon(itemLista.name)
                    val entidad = detalle.aEntidad()

                    daoPokemon.insertar(entidad)
                    entidad.aModelo()
                }

                ResultadoPeticion.Exito(listaPokemon)

            } catch (excepcion: Exception) {

                val datosLocales = daoPokemon
                    .obtenerPaginaPokemon(tamanioPagina, desplazamiento)
                    .map { it.aModelo() }

                if (datosLocales.isNotEmpty()) {
                    ResultadoPeticion.Exito(datosLocales)
                } else {
                    ResultadoPeticion.Error(
                        excepcion.message ?: "Error al conectar con la API"
                    )
                }
            }
        } else {

            val datosLocales = daoPokemon
                .obtenerPaginaPokemon(tamanioPagina, desplazamiento)
                .map { it.aModelo() }

            ResultadoPeticion.Exito(datosLocales)
        }
    }

    override suspend fun obtenerDetallePokemon(
        nombre: String
    ): ResultadoPeticion<DetallePokemon> {
        return if (utilRed.hayConexion()) {
            try {

                val respuestaDetalle = servicioApi.obtenerDetallePokemon(nombre)
                val entidadPokemon = respuestaDetalle.aEntidad()
                daoPokemon.insertar(entidadPokemon)

                val respuestaEspecie = servicioApi.obtenerEspeciePokemon(nombre)
                val entidadEspecie = respuestaEspecie.aEntidad()
                daoEspecie.insertar(entidadEspecie)

                ResultadoPeticion.Exito(
                    DetallePokemon(
                        pokemon = entidadPokemon.aModelo(),
                        especie = entidadEspecie.aModelo()
                    )
                )
            } catch (excepcion: Exception) {
                cargarDetalleLocal(nombre, excepcion.message)
            }
        } else {
            cargarDetalleLocal(nombre, mensajeError = null)
        }
    }

    private suspend fun cargarDetalleLocal(
        nombre: String,
        mensajeError: String?
    ): ResultadoPeticion<DetallePokemon> {
        val resultados = daoPokemon.buscarPorNombre(nombre)
        val entidad = resultados.firstOrNull()
            ?: return ResultadoPeticion.Error(
                mensajeError ?: "No hay datos guardados para '$nombre'"
            )

        val especie = daoEspecie.obtenerEspeciePorId(entidad.id)

        return ResultadoPeticion.Exito(
            DetallePokemon(
                pokemon = entidad.aModelo(),
                especie = especie?.aModelo()
            )
        )
    }

    override suspend fun buscarPorNombre(
        consulta: String
    ): ResultadoPeticion<List<Pokemon>> {
        return if (utilRed.hayConexion()) {
            try {
                val resultadosLocales = daoPokemon
                    .buscarPorNombre(consulta)
                    .map { it.aModelo() }

                if (resultadosLocales.isEmpty() && consulta.length >= 3) {
                    val detalle = servicioApi.obtenerDetallePokemon(consulta.lowercase())
                    val entidad = detalle.aEntidad()
                    daoPokemon.insertar(entidad)
                    ResultadoPeticion.Exito(listOf(entidad.aModelo()))
                } else {
                    ResultadoPeticion.Exito(resultadosLocales)
                }
            } catch (_: Exception) {
                ResultadoPeticion.Exito(
                    daoPokemon.buscarPorNombre(consulta).map { it.aModelo() }
                )
            }
        } else {
            ResultadoPeticion.Exito(
                daoPokemon.buscarPorNombre(consulta).map { it.aModelo() }
            )
        }
    }
    override suspend fun filtrarPorTipo(
        tipo: String
    ): ResultadoPeticion<List<Pokemon>> {
        return if (utilRed.hayConexion()) {
            try {

                val respuestaTipo = servicioApi.obtenerPokemonPorTipo(tipo)

                val listaPokemon = respuestaTipo.listaPokemon
                    .take(20)
                    .mapNotNull { ranura ->
                        try {
                            val detalle = servicioApi.obtenerDetallePokemon(ranura.pokemon.name)
                            val entidad = detalle.aEntidad()
                            daoPokemon.insertar(entidad)
                            entidad.aModelo()
                        } catch (_: Exception) {
                            null
                        }
                    }

                ResultadoPeticion.Exito(listaPokemon)

            } catch (_: Exception) {

                ResultadoPeticion.Exito(
                    daoPokemon.filtrarPorTipo(tipo).map { it.aModelo() }
                )
            }
        } else {
            ResultadoPeticion.Exito(
                daoPokemon.filtrarPorTipo(tipo).map { it.aModelo() }
            )
        }
    }
}
