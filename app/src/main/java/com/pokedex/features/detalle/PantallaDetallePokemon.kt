package com.pokedex.features.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.pokedex.features.lista.InsigniaTipo
import com.pokedex.features.lista.colorPorTipo
import com.pokedex.core.componente.BannerConexion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePokemon(
    nombrePokemon: String,
    alPresionarAtras: () -> Unit,
    modeloVista: ModeloVistaDetalle = hiltViewModel()
) {
    val estado by modeloVista.estado.collectAsState()

    LaunchedEffect(nombrePokemon) {
        modeloVista.cargarDetalle(nombrePokemon)
    }

    val colorPrincipal = estado.detalle?.pokemon?.tipos?.firstOrNull()
        ?.let { colorPorTipo(it) }
        ?: MaterialTheme.colorScheme.primaryContainer

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = estado.detalle?.pokemon?.nombre
                            ?.replaceFirstChar { it.uppercase() } ?: nombrePokemon,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = alPresionarAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorPrincipal,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingInterior ->

        Column(modifier = Modifier.padding(paddingInterior).fillMaxSize()) {

            BannerConexion(hayConexion = estado.hayConexion)

            when {
                estado.estaCargando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                estado.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error: ${estado.error}",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                estado.detalle != null -> {
                    val detalle = estado.detalle!!
                    val pokemon = detalle.pokemon
                    val especie = detalle.especie

                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                        // Encabezado con imagen y tipos
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colorPrincipal.copy(alpha = 0.15f))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(
                                    model = pokemon.urlImagen,
                                    contentDescription = pokemon.nombre,
                                    modifier = Modifier.size(200.dp)
                                )
                                Text(
                                    text = "#${pokemon.id.toString().padStart(3, '0')}",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                especie?.let {
                                    Text(text = it.categoria, color = Color.Gray, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pokemon.tipos.forEach { tipo -> InsigniaTipo(tipo = tipo) }
                                }
                            }
                        }

                        // Descripción de la Pokédex
                        especie?.let { esp ->
                            TarjetaInformacion(titulo = "Descripción de la Pokédex") {
                                Text(text = esp.descripcionPokedex, fontSize = 14.sp, lineHeight = 20.sp)
                            }
                        }

                        // Estadísticas base con barras de progreso
                        TarjetaInformacion(titulo = "Estadísticas Base") {
                            pokemon.estadisticas.forEach { (nombreEstad, valor) ->
                                BarraEstadistica(
                                    nombre = nombreEstad,
                                    valor = valor,
                                    color = colorPrincipal
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        // Información física
                        TarjetaInformacion(titulo = "Información Física") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ElementoInformacion("Altura", "${pokemon.altura / 10.0} m")
                                ElementoInformacion("Peso", "${pokemon.peso / 10.0} kg")
                                ElementoInformacion("Exp. Base", "${pokemon.experienciaBase}")
                            }
                        }

                        // Habilidades
                        TarjetaInformacion(titulo = "Habilidades") {
                            pokemon.habilidades.forEach { habilidad ->
                                Text(
                                    text = "• ${habilidad.replace("-", " ").replaceFirstChar { it.uppercase() }}",
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Datos de la especie
                        especie?.let { esp ->
                            TarjetaInformacion(titulo = "Datos de la Especie") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ElementoInformacion("Tasa de Captura", "${esp.tasaCaptura}")
                                    ElementoInformacion("Felicidad Base", "${esp.felicidadBase}")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

/** Tarjeta contenedora para cada sección del detalle */
@Composable
fun TarjetaInformacion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            contenido()
        }
    }
}

/** Barra de progreso para una estadística (valor máximo = 255) */
@Composable
fun BarraEstadistica(nombre: String, valor: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = nombre.replace("-", " ").replaceFirstChar { it.uppercase() },
            modifier = Modifier.width(110.dp),
            fontSize = 12.sp
        )
        Text(
            text = valor.toString().padStart(3),
            modifier = Modifier.width(32.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        LinearProgressIndicator(
            progress = { (valor / 255f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun ElementoInformacion(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = valor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(text = etiqueta, color = Color.Gray, fontSize = 12.sp)
    }
}
