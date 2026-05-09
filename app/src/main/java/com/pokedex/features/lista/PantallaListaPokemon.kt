package com.pokedex.features.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokedex.domain.modelo.Pokemon
import com.pokedex.core.componente.BannerConexion

/**
 * Pantalla principal: muestra la lista de Pokémon con búsqueda, filtro y scroll infinito.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaPokemon(
    alHacerClickEnPokemon: (String) -> Unit,
    modeloVista: ModeloVistaLista = hiltViewModel()
) {
    val estado by modeloVista.estado.collectAsState()
    val estadoLista = rememberLazyListState()

    // Detecta cuando el usuario llega casi al final → carga más elementos
    val debeCargarMas by remember {
        derivedStateOf {
            val ultimoVisible = estadoLista.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalElementos = estadoLista.layoutInfo.totalItemsCount
            ultimoVisible >= totalElementos - 3 && totalElementos > 0
        }
    }

    LaunchedEffect(debeCargarMas) {
        if (debeCargarMas) modeloVista.cargarSiguientePagina()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pokédex", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { modeloVista.refrescar() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingInterior ->

        Column(modifier = Modifier.padding(paddingInterior).fillMaxSize()) {

            // Banner rojo cuando no hay conexión
            BannerConexion(hayConexion = estado.hayConexion)

            // Filtro 1: búsqueda por nombre
            OutlinedTextField(
                value = estado.textoBusqueda,
                onValueChange = { modeloVista.alCambiarTextoBusqueda(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text("Buscar por nombre…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (estado.textoBusqueda.isNotBlank()) {
                        IconButton(onClick = { modeloVista.alCambiarTextoBusqueda("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Filtro 2: chips de tipo (fire, water, grass...)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TIPOS_POKEMON) { tipo ->
                    val estaSeleccionado = estado.tipoSeleccionado == tipo ||
                            (tipo == "todos" && estado.tipoSeleccionado.isBlank())
                    FilterChip(
                        selected = estaSeleccionado,
                        onClick = { modeloVista.alSeleccionarTipo(tipo) },
                        label = { Text(tipo.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Mensaje de error si algo falló
            estado.error?.let { mensajeError ->
                Text(
                    text = "⚠ $mensajeError",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 12.sp
                )
            }

            // Lista de Pokémon
            if (estado.estaCargando && estado.listaPokemon.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    state = estadoLista,
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(estado.listaPokemon) { _, pokemon ->
                        TarjetaPokemon(
                            pokemon = pokemon,
                            alHacerClick = { alHacerClickEnPokemon(pokemon.nombre) }
                        )
                    }

                    // Spinner al final cuando carga más páginas
                    if (estado.estaCargandoMas) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta con información básica de un Pokémon */
@Composable
fun TarjetaPokemon(pokemon: Pokemon, alHacerClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = alHacerClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = pokemon.urlImagen,
                contentDescription = pokemon.nombre,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#${pokemon.id.toString().padStart(3, '0')} " +
                            pokemon.nombre.replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pokemon.tipos.forEach { tipo -> InsigniaTipo(tipo = tipo) }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Altura: ${pokemon.altura / 10.0}m  ·  Peso: ${pokemon.peso / 10.0}kg",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Etiqueta de color que representa el tipo de un Pokémon */
@Composable
fun InsigniaTipo(tipo: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colorPorTipo(tipo))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = tipo.replaceFirstChar { it.uppercase() },
            color = Color.White,
            fontSize = 11.sp
        )
    }
}

/** Retorna el color asociado a cada tipo de Pokémon */
fun colorPorTipo(tipo: String): Color = when (tipo.lowercase()) {
    "fire"     -> Color(0xFFFF6B35)
    "water"    -> Color(0xFF4A90D9)
    "grass"    -> Color(0xFF4CAF50)
    "electric" -> Color(0xFFF5C518)
    "psychic"  -> Color(0xFFE91E8C)
    "ice"      -> Color(0xFF76D7E8)
    "dragon"   -> Color(0xFF7038F8)
    "dark"     -> Color(0xFF705848)
    "fighting" -> Color(0xFFC03028)
    "poison"   -> Color(0xFFA040A0)
    "ground"   -> Color(0xFFE0C068)
    "flying"   -> Color(0xFF8899FF)
    "bug"      -> Color(0xFFA8B820)
    "rock"     -> Color(0xFFB8A038)
    "ghost"    -> Color(0xFF705898)
    "steel"    -> Color(0xFFB8B8D0)
    "fairy"    -> Color(0xFFEE99AC)
    else       -> Color(0xFFA8A878)
}
