package com.example.mipt_6praktikosdarbas.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface MeteoApiService {
    @GET("v1/places")
    suspend fun getPlaces(): List<PlaceDto>

    @GET("v1/places/{code}/forecasts/long-term")
    suspend fun getLongTermForecast(@Path("code") code: String): LongTermForecastResponseDto
}
