package com.example.mipt_6praktikosdarbas.data.repository

import com.example.mipt_6praktikosdarbas.data.remote.LongTermForecastResponseDto
import com.example.mipt_6praktikosdarbas.data.remote.MeteoApiService
import com.example.mipt_6praktikosdarbas.data.remote.PlaceDto
import com.google.firebase.auth.FirebaseAuth

class WeatherRepository(
    private val api: MeteoApiService,
    private val firebaseAuth: FirebaseAuth
) {
    private fun requireAuthenticatedUser() {
        if (firebaseAuth.currentUser == null) {
            throw SecurityException("Prieiga uždrausta: tik prisijungę vartotojai gali siųsti užklausas į api.meteo.lt.")
        }
    }

    suspend fun getLithuanianPlaces(): List<PlaceDto> {
        requireAuthenticatedUser()
        return api.getPlaces()
            .filter { it.countryCode == "LT" && it.coordinates != null }
            .sortedBy { it.name }
    }

    suspend fun getLongTermForecast(placeCode: String): LongTermForecastResponseDto {
        requireAuthenticatedUser()
        return api.getLongTermForecast(placeCode)
    }
}
