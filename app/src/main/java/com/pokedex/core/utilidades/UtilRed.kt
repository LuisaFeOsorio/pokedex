package com.pokedex.core.utilidades

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UtilRed @Inject constructor(
    @ApplicationContext private val contexto: Context
) {

    fun hayConexion(): Boolean {
        val gestorConectividad =
            contexto.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val redActiva = gestorConectividad.activeNetwork ?: return false

        val capacidades = gestorConectividad.getNetworkCapabilities(redActiva) ?: return false

        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
