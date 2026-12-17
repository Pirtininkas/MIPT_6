package com.example.mipt_6praktikosdarbas.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CoordinatesDto(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class PlaceDto(
    val code: String,
    val name: String,
    val administrativeDivision: String? = null,
    val countryCode: String? = null,
    val coordinates: CoordinatesDto? = null
)

@Serializable
data class ForecastTimestampDto(
    val forecastTimeUtc: String,
    val airTemperature: Double,
    val feelsLikeTemperature: Double? = null,
    val windSpeed: Double? = null,
    val windGust: Double? = null,
    val windDirection: Int? = null,
    val cloudCover: Int? = null,
    val seaLevelPressure: Double? = null,
    val relativeHumidity: Int? = null,
    val totalPrecipitation: Double? = null,
    val conditionCode: String? = null
)

@Serializable
data class LongTermForecastResponseDto(
    val place: PlaceDto,
    val forecastCreationTimeUtc: String? = null,
    val forecastType: String? = null,
    val forecastTimestamps: List<ForecastTimestampDto> = emptyList()
)
