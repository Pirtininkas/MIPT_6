package com.example.mipt_6praktikosdarbas.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mipt_6praktikosdarbas.data.remote.LongTermForecastResponseDto
import com.example.mipt_6praktikosdarbas.data.remote.PlaceDto
import com.example.mipt_6praktikosdarbas.data.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapUiState(
    val isLoadingPlaces: Boolean = false,
    val placesError: String? = null,
    val allPlaces: List<PlaceDto> = emptyList(),
    val filteredPlaces: List<PlaceDto> = emptyList(),
    val divisions: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedDivision: String? = null,
    val selectedPlace: PlaceDto? = null,
    val isLoadingForecast: Boolean = false,
    val forecastError: String? = null,
    val forecast: LongTermForecastResponseDto? = null
)

class MapViewModel(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var placesJob: Job? = null
    private var forecastJob: Job? = null

    fun loadPlacesIfNeeded() {
        val current = _uiState.value
        if (current.allPlaces.isNotEmpty() || current.isLoadingPlaces) return
        loadPlaces()
    }

    fun loadPlaces() {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPlaces = true, placesError = null) }
            try {
                val places = weatherRepository.getLithuanianPlaces()
                val divisions = places
                    .mapNotNull { it.administrativeDivision?.takeIf(String::isNotBlank) }
                    .distinct()
                    .sorted()
                _uiState.update { state ->
                    val updated = state.copy(
                        isLoadingPlaces = false,
                        allPlaces = places,
                        divisions = divisions
                    )
                    updated.copy(filteredPlaces = applyFilters(updated))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingPlaces = false,
                        placesError = e.localizedMessage ?: "Nepavyko užkrauti vietovių."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val updated = state.copy(searchQuery = query)
            updated.copy(filteredPlaces = applyFilters(updated))
        }
    }

    fun onDivisionSelected(division: String?) {
        _uiState.update { state ->
            val updated = state.copy(selectedDivision = division)
            updated.copy(filteredPlaces = applyFilters(updated))
        }
    }

    fun onPlaceCodeSelected(code: String) {
        val place = _uiState.value.allPlaces.firstOrNull { it.code == code } ?: return
        onPlaceSelected(place)
    }

    fun onPlaceSelected(place: PlaceDto) {
        _uiState.update {
            it.copy(
                selectedPlace = place,
                isLoadingForecast = true,
                forecastError = null,
                forecast = null
            )
        }
        fetchForecast(place.code)
    }

    fun retryForecast() {
        val place = _uiState.value.selectedPlace ?: return
        _uiState.update { it.copy(isLoadingForecast = true, forecastError = null) }
        fetchForecast(place.code)
    }

    private fun fetchForecast(placeCode: String) {
        forecastJob?.cancel()
        forecastJob = viewModelScope.launch {
            try {
                val response = weatherRepository.getLongTermForecast(placeCode)
                _uiState.update {
                    it.copy(
                        isLoadingForecast = false,
                        forecast = response,
                        forecastError = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingForecast = false,
                        forecastError = e.localizedMessage ?: "Nepavyko gauti orų prognozės."
                    )
                }
            }
        }
    }

    fun dismissForecast() {
        forecastJob?.cancel()
        forecastJob = null
        _uiState.update {
            it.copy(
                selectedPlace = null,
                isLoadingForecast = false,
                forecastError = null,
                forecast = null
            )
        }
    }

    fun clearData() {
        placesJob?.cancel()
        placesJob = null
        forecastJob?.cancel()
        forecastJob = null
        _uiState.value = MapUiState()
    }

    private fun applyFilters(state: MapUiState): List<PlaceDto> {
        val query = state.searchQuery.trim()
        val division = state.selectedDivision
        return state.allPlaces.filter { place ->
            val matchesDivision = division == null || place.administrativeDivision == division
            val matchesQuery = query.isEmpty() ||
                place.name.contains(query, ignoreCase = true) ||
                (place.administrativeDivision?.contains(query, ignoreCase = true) == true)
            matchesDivision && matchesQuery
        }
    }

    class Factory(
        private val weatherRepository: WeatherRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MapViewModel(weatherRepository) as T
        }
    }
}
