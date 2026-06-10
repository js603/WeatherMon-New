package com.example.data.repository

import android.content.Context
import com.example.data.api.PokeApiService
import com.example.data.api.WeatherApiService
import com.example.data.db.AppDatabase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object RepositoryProvider {
    private var isInitialized = false
    
    lateinit var pokeApiService: PokeApiService
    lateinit var weatherApiService: WeatherApiService
    lateinit var db: AppDatabase
    
    lateinit var pokemonRepository: PokemonRepository
    lateinit var weatherRepository: WeatherRepository
    lateinit var collectionRepository: CollectionRepository
    lateinit var gameProgressRepository: GameProgressRepository

    fun initialize(context: Context) {
        if (isInitialized) return

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val pokeRetrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val weatherRetrofit = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        pokeApiService = pokeRetrofit.create(PokeApiService::class.java)
        weatherApiService = weatherRetrofit.create(WeatherApiService::class.java)

        db = AppDatabase.getDatabase(context.applicationContext)

        pokemonRepository = PokemonRepository(pokeApiService, db.cacheDao)
        weatherRepository = WeatherRepository(weatherApiService, db.cacheDao, context.applicationContext)
        collectionRepository = CollectionRepository(db.pokemonDao)
        gameProgressRepository = GameProgressRepository(context.applicationContext)

        isInitialized = true
    }
}
