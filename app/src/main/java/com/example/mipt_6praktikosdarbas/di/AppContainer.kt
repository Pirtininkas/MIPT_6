package com.example.mipt_6praktikosdarbas.di

import com.example.mipt_6praktikosdarbas.data.remote.AuthInterceptor
import com.example.mipt_6praktikosdarbas.data.remote.MeteoApiService
import com.example.mipt_6praktikosdarbas.data.repository.AuthRepository
import com.example.mipt_6praktikosdarbas.data.repository.WeatherRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object AppContainer {
    private const val METEO_BASE_URL = "https://api.meteo.lt/"

    private val firebaseAuth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    private val json: Json by lazy {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }

    // AuthInterceptor taikomas TIK api.meteo.lt klientui (neblokuoja žemėlapio plytelių)
    private val meteoOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(firebaseAuth))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val meteoApiService: MeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(METEO_BASE_URL)
            .client(meteoOkHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MeteoApiService::class.java)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(firebaseAuth)
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(meteoApiService, firebaseAuth)
    }
}
