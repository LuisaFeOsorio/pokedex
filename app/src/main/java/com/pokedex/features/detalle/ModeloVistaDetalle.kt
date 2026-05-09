package com.pokedex.features.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokedex.domain.modelo.DetallePokemon
import com.pokedex.domain.repositorio.RepositorioPokemon
import com.pokedex.core.utilidades.ResultadoPeticion
import com.pokedex.core.utilidades.UtilRed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoUiDetalle(
    val detalle: DetallePokemon? = null,
    val estaCargando: Boolean = false,
    val error: String? = null,
    val hayConexion: Boolean = true
)

@HiltViewModel
class ModeloVistaDetalle @Inject constructor(
    private val repositorio: RepositorioPokemon,
    private val utilRed: UtilRed
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoUiDetalle())
    val estado: StateFlow<EstadoUiDetalle> = _estado.asStateFlow()

    fun cargarDetalle(nombrePokemon: String) {
        viewModelScope.launch {
            _estado.value = EstadoUiDetalle(
                estaCargando = true,
                hayConexion = utilRed.hayConexion()
            )

            when (val resultado = repositorio.obtenerDetallePokemon(nombrePokemon)) {
                is ResultadoPeticion.Exito -> {
                    _estado.value = EstadoUiDetalle(
                        detalle = resultado.datos,
                        hayConexion = utilRed.hayConexion()
                    )
                }
                is ResultadoPeticion.Error -> {
                    _estado.value = EstadoUiDetalle(
                        error = resultado.mensaje,
                        hayConexion = utilRed.hayConexion()
                    )
                }
                else -> {}
            }
        }
    }
}
