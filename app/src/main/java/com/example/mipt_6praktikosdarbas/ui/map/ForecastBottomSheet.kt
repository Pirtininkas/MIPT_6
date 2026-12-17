package com.example.mipt_6praktikosdarbas.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mipt_6praktikosdarbas.data.remote.ForecastTimestampDto
import com.example.mipt_6praktikosdarbas.data.remote.LongTermForecastResponseDto
import com.example.mipt_6praktikosdarbas.data.remote.PlaceDto
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastBottomSheet(
    place: PlaceDto,
    isLoading: Boolean,
    errorMessage: String?,
    forecast: LongTermForecastResponseDto?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = place.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            if (!place.administrativeDivision.isNullOrBlank()) {
                Text(
                    text = place.administrativeDivision,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRetry) {
                            Text("Bandyti dar kartą")
                        }
                    }
                }

                forecast != null && forecast.forecastTimestamps.isNotEmpty() -> {
                    val timestamps = forecast.forecastTimestamps
                    val currentIndex = findClosestTimestampIndex(timestamps)
                    val current = timestamps[currentIndex]
                    CurrentForecastCard(current)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Artimiausios valandos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(timestamps.drop(currentIndex + 1).take(24)) { item ->
                            ForecastRow(item)
                            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Šiai vietovei prognozės duomenų nerasta.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Duomenų šaltinis: Lietuvos hidrometeorologijos tarnyba (api.meteo.lt)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CurrentForecastCard(item: ForecastTimestampDto) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${item.airTemperature} °C",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = translateCondition(item.conditionCode),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatUtcTime(item.forecastTimeUtc),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (item.feelsLikeTemperature != null) {
                        Text(
                            text = "Juntama: ${item.feelsLikeTemperature} °C",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vėjas: ${item.windSpeed ?: "-"} m/s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Krituliai: ${item.totalPrecipitation ?: 0.0} mm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Drėgmė: ${item.relativeHumidity ?: "-"}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun ForecastRow(item: ForecastTimestampDto) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatUtcTime(item.forecastTimeUtc),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = translateCondition(item.conditionCode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${item.airTemperature} °C",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Vėjas ${item.windSpeed ?: "-"} m/s • ${item.totalPrecipitation ?: 0.0} mm",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun findClosestTimestampIndex(timestamps: List<ForecastTimestampDto>): Int {
    val nowMillis = System.currentTimeMillis()
    val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return timestamps.indices.minByOrNull { index ->
        val parsedMillis = runCatching {
            parser.parse(timestamps[index].forecastTimeUtc)?.time
        }.getOrNull()
        if (parsedMillis != null) abs(parsedMillis - nowMillis) else Long.MAX_VALUE
    } ?: 0
}

private fun formatUtcTime(utc: String): String {
    return if (utc.length >= 16) "${utc.substring(5, 16)} UTC" else utc
}

private fun translateCondition(code: String?): String = when (code) {
    "clear" -> "Giedra"
    "partly-cloudy" -> "Mažai debesuota"
    "cloudy-with-sunny-intervals" -> "Debesuota su pragiedruliais"
    "cloudy" -> "Debesuota"
    "thunder" -> "Perkūnija"
    "isolated-thunderstorms" -> "Trumpas lietus su perkūnija"
    "thunderstorms" -> "Lietus su perkūnija"
    "heavy-rain-with-thunderstorms" -> "Smarkus lietus su perkūnija"
    "light-rain" -> "Nedidelis lietus"
    "rain" -> "Lietus"
    "heavy-rain" -> "Smarkus lietus"
    "light-sleet" -> "Nedidelė šlapdriba"
    "sleet" -> "Šlapdriba"
    "freezing-rain" -> "Lijundra"
    "hail" -> "Kruša"
    "light-snow" -> "Nedidelis sniegas"
    "snow" -> "Sniegas"
    "heavy-snow" -> "Smarkus sniegas"
    "fog" -> "Rūkas"
    else -> code ?: "Nenurodyta"
}
