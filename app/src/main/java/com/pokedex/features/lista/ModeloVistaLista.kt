package com.pokedex.features.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokedex.domain.modelo.Pokemon
import com.pokedex.domain.repositorio.RepositorioPokemon
import com.pokedex.core.utilidades.ResultadoPeticion
import com.pokedex.core.utilidades.UtilRed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Lista de tipos disponibles para el filtro */
val TIPOS_POKEMON = listOf(
    "todos", "fire", "water", "grass", "electric", "psychic",
    "ice", "dragon", "dark", "fighting", "poison", "ground",
    "flying", "bug", "rock", "ghost", "steel", "normal", "fairy"
)

/**
 * Estado de la UI de la pantalla de lista.
 * Un único objeto que contiene todo lo que necesita la pantalla para dibujarse.
 */
data class EstadoUiLista(
    val listaPokemon: List<Pokemon> = emptyList(),
    val estaCargando: Boolean = false,         // Carga inicial (pantalla en blanco)
    val estaCargandoMas: Boolean = false,      // Carga de página adicional (scroll)
    val error: String? = null,
    val hayConexion: Boolean = true,
    val textoBusqueda: String = "",
    val tipoSeleccionado: String = "",
    val paginaActual: Int = 0,
    val hayMasPaginas: Boolean = true          // false cuando la API no devuelve más datos
)

/**
 * ViewModel de la pantalla de lista.
 * Sobrevive a los cambios de configuración (rotación de pantalla).
 * Se comunica con el Repositorio y expone el estado a la UI mediante StateFlow.
 */
@HiltViewModel
class ModeloVistaLista @Inject constructor(
    private val repositorio: RepositorioPokemon,
    private val utilRed: UtilRed
) : ViewModel() {

    // Estado interno mutable (solo el ViewModel puede modificarlo)
    private val _estado = MutableStateFlow(EstadoUiLista())

    // Estado público inmutable que observa la UI
    val estado: StateFlow<EstadoUiLista> = _estado.asStateFlow()

    // Job para cancelar búsquedas anteriores si el usuario escribe rápido
    private var trabajoBusqueda: Job? = null

    private val TAMANIO_PAGINA = 20

    init {
        // Al crearse el ViewModel, cargamos la primera página
        verificarConexion()
        cargarPagina(0)
    }

    /** Actualiza el indicador de conexión en el estado */
    private fun verificarConexion() {
        _estado.value = _estado.value.copy(hayConexion = utilRed.hayConexion())
    }

    /**
     * Carga una página específica de la lista.
     * @param numeroPagina 0 = primera página, 1 = segunda, etc.
     */
    fun cargarPagina(numeroPagina: Int) {
        // Evitamos cargar si ya hay una carga en progreso
        if (_estado.value.estaCargando || _estado.value.estaCargandoMas) return

        viewModelScope.launch {
            verificarConexion()

            val esPrimeraPagina = numeroPagina == 0

            // Actualizamos el indicador de carga correspondiente
            _estado.value = _estado.value.copy(
                estaCargando = esPrimeraPagina,
                estaCargandoMas = !esPrimeraPagina
            )

            when (val resultado = repositorio.obtenerListaPokemon(numeroPagina, TAMANIO_PAGINA)) {
                is ResultadoPeticion.Exito -> {
                    // Si es la primera página reemplazamos la lista;
                    // si es una página adicional, la anexamos al final
                    val listaActualizada = if (esPrimeraPagina) {
                        resultado.datos
                    } else {
                        _estado.value.listaPokemon + resultado.datos
                    }

                    _estado.value = _estado.value.copy(
                        listaPokemon = listaActualizada,
                        estaCargando = false,
                        estaCargandoMas = false,
                        paginaActual = numeroPagina,
                        // Si recibimos menos del tamaño esperado, no hay más páginas
                        hayMasPaginas = resultado.datos.size == TAMANIO_PAGINA,
                        error = null
                    )
                }
                is ResultadoPeticion.Error -> {
                    _estado.value = _estado.value.copy(
                        estaCargando = false,
                        estaCargandoMas = false,
                        error = resultado.mensaje
                    )
                }
                else -> { /* Cargando: no hacemos nada extra */ }
            }
        }
    }

    /**
     * Carga la siguiente página (llamado cuando el usuario llega al final de la lista).
     * Solo funciona si no hay un filtro o búsqueda activos.
     */
    fun cargarSiguientePagina() {
        val estado = _estado.value
        val hayFiltroActivo = estado.textoBusqueda.isNotBlank() || estado.tipoSeleccionado.isNotBlank()

        if (!estado.hayMasPaginas || estado.estaCargandoMas || hayFiltroActivo) return

        cargarPagina(estado.paginaActual + 1)
    }

    /**
     * Maneja los cambios en el campo de búsqueda por nombre.
     * Cancela la búsqueda anterior si el usuario sigue escribiendo.
     */
    fun alCambiarTextoBusqueda(texto: String) {
        _estado.value = _estado.value.copy(
            textoBusqueda = texto,
            tipoSeleccionado = ""   // Limpiamos el filtro de tipo al buscar por nombre
        )

        // Si el campo queda vacío, volvemos a la lista normal
        if (texto.isBlank()) {
            cargarPagina(0)
            return
        }

        // Cancelamos la búsqueda anterior antes de iniciar una nueva
        trabajoBusqueda?.cancel()
        trabajoBusqueda = viewModelScope.launch {
            verificarConexion()
            _estado.value = _estado.value.copy(estaCargando = true)

            when (val resultado = repositorio.buscarPorNombre(texto)) {
                is ResultadoPeticion.Exito -> _estado.value = _estado.value.copy(
                    listaPokemon = resultado.datos,
                    estaCargando = false,
                    hayMasPaginas = false,   // La búsqueda no tiene paginación
                    error = null
                )
                is ResultadoPeticion.Error -> _estado.value = _estado.value.copy(
                    estaCargando = false,
                    error = resultado.mensaje
                )
                else -> {}
            }
        }
    }

    /**
     * Maneja la selección de un tipo en los chips de filtro.
     * Si se selecciona "todos", vuelve a la lista normal.
     */
    fun alSeleccionarTipo(tipo: String) {
        if (tipo == "todos" || tipo.isBlank()) {
            _estado.value = _estado.value.copy(tipoSeleccionado = "", textoBusqueda = "")
            cargarPagina(0)
            return
        }

        _estado.value = _estado.value.copy(tipoSeleccionado = tipo, textoBusqueda = "")

        viewModelScope.launch {
            verificarConexion()
            _estado.value = _estado.value.copy(estaCargando = true)

            when (val resultado = repositorio.filtrarPorTipo(tipo)) {
                is ResultadoPeticion.Exito -> _estado.value = _estado.value.copy(
                    listaPokemon = resultado.datos,
                    estaCargando = false,
                    hayMasPaginas = false,
                    error = null
                )
                is ResultadoPeticion.Error -> _estado.value = _estado.value.copy(
                    estaCargando = false,
                    error = resultado.mensaje
                )
                else -> {}
            }
        }
    }

    /** Limpia todos los filtros y recarga la lista desde el principio */
    fun refrescar() {
        _estado.value = _estado.value.copy(textoBusqueda = "", tipoSeleccionado = "")
        cargarPagina(0)
    }
}
