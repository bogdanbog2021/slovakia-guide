package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GeoUtils
import com.example.model.*
import com.example.ui.components.CategoryPinIcon
import com.example.viewmodel.SlovakiaUiState
import kotlin.math.roundToInt

@Composable
fun TripPlannerScreen(
    uiState: SlovakiaUiState,
    onOptimizeOrder: () -> Unit,
    onChangeStopDay: (TripStopDoc, Int) -> Unit,
    onRemoveStop: (String) -> Unit,
    onSelectPlace: (SlovakiaPlace) -> Unit,
    onGoToMap: () -> Unit,
    onExportFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val lang = uiState.language

    val placeById = remember(uiState.allPlaces) { uiState.allPlaces.associateBy { it.id } }
    val resolvedStops = remember(uiState.tripStops, placeById) {
        uiState.tripStops.mapNotNull { stop ->
            placeById[stop.placeId]?.let { stop to it }
        }
    }
    val orderedPlaces = remember(resolvedStops) { resolvedStops.map { it.second } }
    val groupedByDay = remember(resolvedStops) {
        resolvedStops.groupBy { it.first.dayIndex }.toSortedMap()
    }
    val totalKm = remember(orderedPlaces) { GeoUtils.totalRouteKm(orderedPlaces) }
    val driveMinutes = remember(totalKm) { GeoUtils.estimateDriveMinutes(totalKm) }
    val totalBudget = remember(resolvedStops) {
        resolvedStops.sumOf { (stop, place) ->
            if (stop.estimatedCostEur > 0.0) stop.estimatedCostEur else place.pricing.primaryCostEur()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = AppStrings.tripPlannerTitle(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = AppStrings.t(
                        lang,
                        "Маршрут по дням, бюджет билетов в EUR и навигация в Google Maps",
                        "Day-by-day itinerary, EUR ticket budget & multi-stop Google Maps navigation",
                        "Trasa po dňoch, rozpočet vstupeniek v EUR a navigácia Google Maps"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    TripMetricItem(
                        value = "${totalKm.roundToInt()} km",
                        label = AppStrings.t(lang, "Километраж", "Distance", "Vzdialenosť")
                    )
                    TripMetricItem(
                        value = "${driveMinutes / 60}h ${driveMinutes % 60}m",
                        label = AppStrings.t(lang, "В пути", "Drive time", "Čas jazdy")
                    )
                    TripMetricItem(
                        value = "€${PlacePricing.formatEur(totalBudget)}",
                        label = AppStrings.t(lang, "Бюджет", "Budget", "Rozpočet")
                    )
                    TripMetricItem(
                        value = "${resolvedStops.size}",
                        label = AppStrings.t(lang, "Точек", "Stops", "Zastávky")
                    )
                }
            }
        }

        if (resolvedStops.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = AppStrings.t(
                                lang,
                                "Ваш план поездки пока пуст",
                                "Your trip itinerary is empty",
                                "Váš plán cesty je zatiaľ prázdny"
                            ),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = AppStrings.t(
                                lang,
                                "Откройте любую точку на карте и нажмите «В план», чтобы построить оптимальный маршрут по Словакии.",
                                "Tap any destination on the Slovakia map and press 'Add to Trip' to calculate driving time, budget, and Google Maps stops.",
                                "Otvorte ľubovoľné miesto na mape a kliknite na 'Do plánu'."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onGoToMap,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(AppStrings.t(lang, "Выбрать места на карте", "Explore Map", "Vybrať na mape"))
                        }
                    }
                }
            }
        } else {
            // Route Actions Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { GeoUtils.openMultiStopRouteInGoogleMaps(context, orderedPlaces) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("trip_open_google_maps_button")
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.openMultiStopMaps(lang), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOptimizeOrder,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("trip_optimize_button")
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = AppStrings.t(lang, "Оптимизировать", "Optimize", "Optimalizovať"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = GeoUtils.exportTripPlanPdfAndShare(
                                    context = context,
                                    groupedStops = groupedByDay.mapValues { e -> e.value.map { it.second } },
                                    totalKm = totalKm,
                                    totalBudgetEur = totalBudget,
                                    lang = lang
                                )
                                if (ok) onExportFeedback("PDF")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("trip_export_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF")
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = GeoUtils.exportPlacesToKmlAndShare(
                                    context = context,
                                    places = orderedPlaces,
                                    title = "Slovakia Trip Plan",
                                    lang = lang
                                )
                                if (ok) onExportFeedback("KML")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("trip_export_kml_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("KML")
                        }
                    }
                }
            }

            // Day-by-Day Itinerary List
            groupedByDay.forEach { (dayNum, stops) ->
                item(key = "day_header_$dayNum") {
                    val dayKm = GeoUtils.totalRouteKm(stops.map { it.second })
                    val dayBudget = stops.sumOf { it.second.pricing.primaryCostEur() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.t(lang, "День $dayNum", "Day $dayNum", "Deň $dayNum"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${dayKm.roundToInt()} km • €${PlacePricing.formatEur(dayBudget)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                itemsIndexed(stops, key = { _, pair -> pair.first.id }) { idx, (stop, place) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            .clickable { onSelectPlace(place) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            CategoryPinIcon(category = place.category, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = place.name.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${place.region.get(lang)} • ${place.pricing.shortBadge(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Day Stepper & Delete (all 48.dp touch targets!)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val nextDay = if (stop.dayIndex >= 5) 1 else stop.dayIndex + 1
                                        onChangeStopDay(stop, nextDay)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = "Change Day",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onRemoveStop(stop.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove stop",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripMetricItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
