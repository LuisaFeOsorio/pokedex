package com.pokedex.di

import android.content.Context
import androidx.room.Room
import com.pokedex.data.local.BaseDeDatos
import com.pokedex.data.local.dao.DaoEspeciePokemon
import com.pokedex.data.local.dao.DaoPokemon
import com.pokedex.data.remoto.ServicioPokeApi
import com.pokedex.data.repositorio.RepositorioPokemonImpl
import com.pokedex.domain.repositorio.RepositorioPokemon
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModuloRed {

    @Provides
    @Singleton
    fun proveerClienteHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    @Provides
    @Singleton
    fun proveerRetrofit(clienteHttp: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .client(clienteHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun proveerServicioPokeApi(retrofit: Retrofit): ServicioPokeApi =
        retrofit.create(ServicioPokeApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object ModuloBaseDeDatos {

    @Provides
    @Singleton
    fun proveerBaseDeDatos(@ApplicationContext contexto: Context): BaseDeDatos =
        Room.databaseBuilder(
            contexto,
            BaseDeDatos::class.java,
            "pokedex.db"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun proveerDaoPokemon(bd: BaseDeDatos): DaoPokemon = bd.daoPokemon()

    @Provides
    fun proveerDaoEspecie(bd: BaseDeDatos): DaoEspeciePokemon = bd.daoEspeciePokemon()
}

/**
 * Módulo que enlaza la interfaz del repositorio con su implementación concreta.
 * Cuando alguien pida RepositorioPokemon, Hilt dará RepositorioPokemonImpl.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepositorio {

    @Binds
    @Singleton
    abstract fun enlazarRepositorioPokemon(
        implementacion: RepositorioPokemonImpl
    ): RepositorioPokemon
}
