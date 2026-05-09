package com.pokedex.core.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pokedex.features.detalle.PantallaDetallePokemon
import com.pokedex.features.lista.PantallaListaPokemon

@Composable
fun NavegacionApp() {

    val controladorNav = rememberNavController()

    NavHost(
        navController = controladorNav,
        startDestination = RutasApp.ListaPokemon.ruta
    ) {

        composable(RutasApp.ListaPokemon.ruta) {
            PantallaListaPokemon(
                alHacerClickEnPokemon = { nombre ->

                    controladorNav.navigate(RutasApp.DetallePokemon.crearRuta(nombre))
                }
            )
        }

        composable(
            route = RutasApp.DetallePokemon.ruta,
            arguments = listOf(
                navArgument("nombrePokemon") { type = NavType.StringType }
            )
        ) { entradaPila ->
            val nombrePokemon = entradaPila.arguments?.getString("nombrePokemon") ?: ""
            PantallaDetallePokemon(
                nombrePokemon = nombrePokemon,
                alPresionarAtras = { controladorNav.popBackStack() }
            )
        }
    }
}
