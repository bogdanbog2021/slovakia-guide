package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GeoUtils
import com.example.model.*
import com.example.ui.components.CategoryPinIcon
import com.example.ui.components.iconVector
import com.example.ui.map.SlovakiaInteractiveMap
import com.example.ui.theme.CatFavoritesColor
import com.example.viewmodel.MapViewport
import com.example.viewmodel.SlovakiaUiState
import com.google.android.gms.location.LocationServices

@Composable
fun MapExploreScreen(
    uiState: SlovakiaUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (PlaceCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onResetFilters: () -> Unit,
    onSetMapLayer: (MapLayerType) -> Unit,
    onSetSortMode: (PlaceSortMode) -> Unit,
    onViewportChanged: (MapViewport) -> Unit,
    onSelectPlace: (SlovakiaPlace) -> Unit,
    onFocusPlace: (SlovakiaPlace) -> Unit,
    onUserLocationFound: (Double, Double) -> Unit,
    onLanguageCycle: () -> Unit
) {
    val context = LocalContext.current
    val lang = uiState.language
    var listExpanded by remember { mutableStateOf(false) }
    var showLayerMenu by remember { mutableStateOf(false) }

    val fusedClient = remember(context) { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        try {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    onUserLocationFound(loc.latitude, loc.longitude)
                } else {
                    // Fallback center on Slovakia if emulator has no cached GPS fix
                    onUserLocationFound(GeoUtils.SLOVAKIA_CENTER_LAT, GeoUtils.SLOVAKIA_CENTER_LNG)
                }
            }.addOnFailureListener {
                onUserLocationFound(GeoUtils.SLOVAKIA_CENTER_LAT, GeoUtils.SLOVAKIA_CENTER_LNG)
            }
        } catch (_: SecurityException) {
            onUserLocationFound(GeoUtils.SLOVAKIA_CENTER_LAT, GeoUtils.SLOVAKIA_CENTER_LNG)
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fetchCurrentLocation()
        else onUserLocationFound(GeoUtils.SLOVAKIA_CENTER_LAT, GeoUtils.SLOVAKIA_CENTER_LNG)
    }

    val searchSuggestions = remember(uiState.searchQuery, uiState.filteredPlaces) {
        if (uiState.searchQuery.trim().length >= 2) {
            uiState.filteredPlaces.take(6)
        } else emptyList()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Fullscreen Interactive Map (Satellite default!)
        SlovakiaInteractiveMap(
            places = uiState.filteredPlaces,
            favoriteIds = uiState.favoriteIds,
            selectedPlaceId = uiState.selectedPlaceId,
            mapLayer = uiState.mapLayer,
            viewport = uiState.viewport,
            userLocation = if (uiState.userLat != null && uiState.userLng != null) {
                uiState.userLat to uiState.userLng
            } else null,
            onViewportChanged = onViewportChanged,
            onPlaceSelected = onSelectPlace,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top Search + Autocomplete + Category Filter Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Bar Row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    TextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = AppStrings.searchPlaceholder(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_search_input")
                    )
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                    // Quick Language Switcher Pill
                    Surface(
                        onClick = onLanguageCycle,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("language_cycle_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Autocomplete Suggestions Dropdown
            AnimatedVisibility(visible = searchSuggestions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        searchSuggestions.forEach { suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSearchQueryChange("")
                                        onFocusPlace(suggestion)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CategoryPinIcon(category = suggestion.category, size = 30.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = suggestion.name.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${suggestion.region.get(lang)} • ${suggestion.pricing.shortBadge(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.NorthWest,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Category Multi-Select Filter Chips with Live Counts + Reset
            val hasActiveFilters = uiState.selectedCategories.isNotEmpty() || uiState.filterFavoritesOnly
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasActiveFilters) {
                    item(key = "reset_chip") {
                        Surface(
                            onClick = onResetFilters,
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_filters_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = AppStrings.resetFilters(lang),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Favorites Filter Chip
                item(key = "fav_chip") {
                    val active = uiState.filterFavoritesOnly
                    Surface(
                        onClick = onToggleFavoritesFilter,
                        shape = RoundedCornerShape(22.dp),
                        color = if (active) CatFavoritesColor else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (active) Color.White else CatFavoritesColor.copy(alpha = 0.55f),
                                RoundedCornerShape(22.dp)
                            )
                            .testTag("filter_favorites_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (active) Color.White else CatFavoritesColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${AppStrings.navSaved(lang)} (${uiState.favoriteIds.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // All 12 Category Chips with exact circle color + icon + count
                items(PlaceCategory.entries, key = { it.name }) { category ->
                    val selected = category in uiState.selectedCategories
                    val count = uiState.categoryCounts[category] ?: 0
                    Surface(
                        onClick = { onToggleCategory(category) },
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) category.color else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (selected) Color.White else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(22.dp)
                            )
                            .testTag("filter_cat_${category.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White.copy(alpha = 0.2f) else category.color),
                                contentAlignment = Alignment.Center
                            ) {
                                if (category == PlaceCategory.MUSEUMS) {
                                    Text("M", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                                } else {
                                    Icon(
                                        imageVector = category.iconVector(),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${category.label.get(lang)} ($count)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 3. Floating Right-Side Map Controls (Layer Switcher, Zoom +/-, My Location)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Layer Selector Menu Popup
            AnimatedVisibility(visible = showLayerMenu) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LayerOptionRow(
                            label = AppStrings.satellite(lang),
                            selected = uiState.mapLayer == MapLayerType.SATELLITE,
                            onClick = {
                                onSetMapLayer(MapLayerType.SATELLITE)
                                showLayerMenu = false
                            }
                        )
                        LayerOptionRow(
                            label = AppStrings.standardMap(lang),
                            selected = uiState.mapLayer == MapLayerType.STANDARD,
                            onClick = {
                                onSetMapLayer(MapLayerType.STANDARD)
                                showLayerMenu = false
                            }
                        )
                        LayerOptionRow(
                            label = AppStrings.terrain(lang),
                            selected = uiState.mapLayer == MapLayerType.TERRAIN,
                            onClick = {
                                onSetMapLayer(MapLayerType.TERRAIN)
                                showLayerMenu = false
                            }
                        )
                    }
                }
            }

            MapControlFab(
                icon = Icons.Rounded.Layers,
                contentDescription = "Map Layers",
                testTag = "map_layers_button",
                highlighted = showLayerMenu,
                onClick = { showLayerMenu = !showLayerMenu }
            )

            MapControlFab(
                icon = Icons.Rounded.Add,
                contentDescription = "Zoom In",
                testTag = "map_zoom_in_button",
                onClick = {
                    onViewportChanged(uiState.viewport.copy(zoom = (uiState.viewport.zoom + 1.2f).coerceAtMost(15.5f)))
                }
            )

            MapControlFab(
                icon = Icons.Rounded.Remove,
                contentDescription = "Zoom Out",
                testTag = "map_zoom_out_button",
                onClick = {
                    onViewportChanged(uiState.viewport.copy(zoom = (uiState.viewport.zoom - 1.2f).coerceAtLeast(6.2f)))
                }
            )

            MapControlFab(
                icon = Icons.Rounded.MyLocation,
                contentDescription = "My Location",
                testTag = "map_my_location_button",
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) fetchCurrentLocation()
                    else locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            )
        }

        // 4. Bottom Sheet Drawer: Visible Area Places + Distance/Rating/Price Sort
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .animateContentSize()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Sheet Handle + Visible Count + Expand Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { listExpanded = !listExpanded }
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .testTag("visible_sheet_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = AppStrings.inVisibleArea(lang, uiState.visiblePlaces.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (uiState.mapLayer) {
                                MapLayerType.SATELLITE -> AppStrings.satellite(lang)
                                MapLayerType.STANDARD -> AppStrings.standardMap(lang)
                                MapLayerType.TERRAIN -> AppStrings.terrain(lang)
                            } + " • ${uiState.filteredPlaces.size} " + AppStrings.t(lang, "всего", "total", "spolu"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (listExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Toggle visible places list",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Sort Pills (Distance / Rating / Price)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SortPill(
                        label = AppStrings.sortRating(lang),
                        selected = uiState.sortMode == PlaceSortMode.RATING,
                        onClick = { onSetSortMode(PlaceSortMode.RATING) }
                    )
                    SortPill(
                        label = AppStrings.sortDistance(lang),
                        selected = uiState.sortMode == PlaceSortMode.DISTANCE,
                        onClick = { onSetSortMode(PlaceSortMode.DISTANCE) }
                    )
                    SortPill(
                        label = AppStrings.sortPrice(lang),
                        selected = uiState.sortMode == PlaceSortMode.PRICE,
                        onClick = { onSetSortMode(PlaceSortMode.PRICE) }
                    )
                }

                Spacer(Modifier.height(6.dp))

                if (listExpanded) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.visiblePlaces.take(60), key = { it.id }) { place ->
                            VisiblePlaceRowCard(
                                place = place,
                                language = lang,
                                refLat = uiState.userLat ?: uiState.viewport.centerLat,
                                refLng = uiState.userLng ?: uiState.viewport.centerLng,
                                isFavorite = place.id in uiState.favoriteIds,
                                onClick = { onSelectPlace(place) }
                            )
                        }
                    }
                } else {
                    // Compact horizontal carousel of top visible places in viewport
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.visiblePlaces.take(15), key = { it.id }) { place ->
                            CompactPlaceCarouselCard(
                                place = place,
                                language = lang,
                                refLat = uiState.userLat ?: uiState.viewport.centerLat,
                                refLng = uiState.userLng ?: uiState.viewport.centerLng,
                                onClick = { onSelectPlace(place) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapControlFab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(48.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) Color(0xFF1A0D05) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun LayerOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SortPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color(0xFF1A0D05) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CompactPlaceCarouselCard(
    place: SlovakiaPlace,
    language: AppLanguage,
    refLat: Double,
    refLng: Double,
    onClick: () -> Unit
) {
    val km = GeoUtils.haversineKm(refLat, refLng, place.lat, place.lng)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .width(224.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                val thumbModel: Any = if (!place.photoUrl.isNullOrBlank()) {
                    place.photoUrl
                } else {
                    place.photoResIds.firstOrNull() ?: R.drawable.img_slovakia_tatras_1797804874037
                }
                AsyncImage(
                    model = thumbModel,
                    contentDescription = place.name.get(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                CategoryPinIcon(
                    category = place.category,
                    size = 20.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = place.name.get(language),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "★ ${place.rating} • ${GeoUtils.formatDistance(km, language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = place.pricing.shortBadge(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VisiblePlaceRowCard(
    place: SlovakiaPlace,
    language: AppLanguage,
    refLat: Double,
    refLng: Double,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val km = GeoUtils.haversineKm(refLat, refLng, place.lat, place.lng)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                val rowModel: Any = if (!place.photoUrl.isNullOrBlank()) {
                    place.photoUrl
                } else {
                    place.photoResIds.firstOrNull() ?: R.drawable.img_slovakia_castle_1797804873319
                }
                AsyncImage(
                    model = rowModel,
                    contentDescription = place.name.get(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = place.name.get(language),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${place.region.get(language)} • ${GeoUtils.formatDistance(km, language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "★ ${place.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFB74D),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = place.pricing.shortBadge(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            CategoryPinIcon(category = place.category, size = 30.dp, isFavorite = isFavorite)
        }
    }
}
