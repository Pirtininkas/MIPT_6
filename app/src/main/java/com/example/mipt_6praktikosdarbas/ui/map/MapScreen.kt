package com.example.mipt_6praktikosdarbas.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mipt_6praktikosdarbas.data.remote.PlaceDto
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

private const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    userEmail: String?,
    uiState: MapUiState,
    onSearchQueryChange: (String) -> Unit,
    onDivisionSelected: (String?) -> Unit,
    onPlaceCodeSelected: (String) -> Unit,
    onRetryPlaces: () -> Unit,
    onRetryForecast: () -> Unit,
    onDismissForecast: () -> Unit,
    onSignOut: () -> Unit
) {
    var showDivisionMenu by remember { mutableStateOf(false) }

    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(longitude = 23.8813, latitude = 55.1694),
            zoom = 6.3
        )
    )

    val geoJsonFeatures = remember(uiState.filteredPlaces) {
        FeatureCollection(
            features = uiState.filteredPlaces.mapNotNull { place ->
                val coords = place.coordinates ?: return@mapNotNull null
                Feature(
                    geometry = Point(Position(longitude = coords.longitude, latitude = coords.latitude)),
                    properties = buildJsonObject {
                        put("code", place.code)
                        put("name", place.name)
                    }
                )
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Meteo Žemėlapis")
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Atsijungti"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Ieškoti vietovės...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Išvalyti")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box {
                        FilterChip(
                            selected = uiState.selectedDivision != null,
                            onClick = { showDivisionMenu = true },
                            label = {
                                Text(
                                    text = uiState.selectedDivision ?: "Visos savivaldybės",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        )
                        DropdownMenu(
                            expanded = showDivisionMenu,
                            onDismissRequest = { showDivisionMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Visos savivaldybės") },
                                onClick = {
                                    onDivisionSelected(null)
                                    showDivisionMenu = false
                                }
                            )
                            uiState.divisions.forEach { division ->
                                DropdownMenuItem(
                                    text = { Text(division) },
                                    onClick = {
                                        onDivisionSelected(division)
                                        showDivisionMenu = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vietovių: ${uiState.filteredPlaces.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                MaplibreMap(
                    modifier = Modifier.fillMaxSize(),
                    baseStyle = BaseStyle.Uri(MAP_STYLE_URL),
                    cameraState = cameraState
                ) {
                    // spatialk GeoJson.jsonFormat meta NoSuchElementException serializuojant tuščią FeatureCollection
                    val sourceData = if (geoJsonFeatures.features.isEmpty()) {
                        GeoJsonData.JsonString("""{"type":"FeatureCollection","features":[]}""")
                    } else {
                        GeoJsonData.Features(geoJsonFeatures)
                    }
                    val source = rememberGeoJsonSource(data = sourceData)
                    CircleLayer(
                        id = "places-circles",
                        source = source,
                        color = const(Color(0xFF1565C0)),
                        radius = const(7.dp),
                        strokeColor = const(Color.White),
                        strokeWidth = const(1.5.dp),
                        onClick = { features ->
                            val code = (features.firstOrNull()?.properties?.get("code") as? JsonPrimitive)?.content
                            if (code != null) {
                                onPlaceCodeSelected(code)
                                ClickResult.Consume
                            } else {
                                ClickResult.Pass
                            }
                        }
                    )
                }

                if (uiState.isLoadingPlaces) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 12.dp))
                            Text("Kraunamos vietovės...")
                        }
                    }
                } else if (uiState.placesError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.placesError,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = onRetryPlaces) {
                                Text("Bandyti dar kartą")
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Duomenų šaltinis: Lietuvos hidrometeorologijos tarnyba (api.meteo.lt)",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    val selectedPlace: PlaceDto? = uiState.selectedPlace
    if (selectedPlace != null) {
        ForecastBottomSheet(
            place = selectedPlace,
            isLoading = uiState.isLoadingForecast,
            errorMessage = uiState.forecastError,
            forecast = uiState.forecast,
            onRetry = onRetryForecast,
            onDismiss = onDismissForecast
        )
    }
}
