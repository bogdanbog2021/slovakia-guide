package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.*
import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MapViewport(
    val centerLat: Double = GeoUtils.SLOVAKIA_CENTER_LAT,
    val centerLng: Double = GeoUtils.SLOVAKIA_CENTER_LNG,
    val zoom: Float = 7.35f,
    val minLat: Double = 47.6,
    val maxLat: Double = 49.7,
    val minLng: Double = 16.7,
    val maxLng: Double = 22.6
)

data class SlovakiaUiState(
    val language: AppLanguage = AppLanguage.RU,
    val darkTheme: Boolean = true,
    val mapLayer: MapLayerType = MapLayerType.SATELLITE,
    val searchQuery: String = "",
    val selectedCategories: Set<PlaceCategory> = emptySet(),
    val filterFavoritesOnly: Boolean = false,
    val sortMode: PlaceSortMode = PlaceSortMode.RATING,
    val viewport: MapViewport = MapViewport(),
    val userLat: Double? = null,
    val userLng: Double? = null,
    val allPlaces: List<SlovakiaPlace> = emptyList(),
    val filteredPlaces: List<SlovakiaPlace> = emptyList(),
    val visiblePlaces: List<SlovakiaPlace> = emptyList(),
    val categoryCounts: Map<PlaceCategory, Int> = emptyMap(),
    val favoriteIds: Set<String> = emptySet(),
    val tripStops: List<TripStopDoc> = emptyList(),
    val recentPlaceIds: List<String> = emptyList(),
    val analytics: List<PlaceAnalyticsDoc> = emptyList(),
    val selectedPlaceId: String? = null,
    val isAdminUser: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val selectedPlace: SlovakiaPlace?
        get() = selectedPlaceId?.let { id -> allPlaces.firstOrNull { it.id == id } }

    val tripStopPlaceIds: Set<String>
        get() = tripStops.map { it.placeId }.toSet()
}

class SlovakiaViewModel(
    private val repository: SlovakiaFirestoreRepository,
    private val prefsStore: PreferencesStore,
    private val currentUserId: String,
    private val currentUserEmail: String?
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategories = MutableStateFlow<Set<PlaceCategory>>(emptySet())
    private val _filterFavoritesOnly = MutableStateFlow(false)
    private val _sortMode = MutableStateFlow(PlaceSortMode.RATING)
    private val _viewport = MutableStateFlow(MapViewport())
    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    private val _selectedPlaceId = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val isAdminUser = currentUserEmail.equals("bogdanbog2021@gmail.com", ignoreCase = true)

    private val favoritesFlow: StateFlow<List<FavoriteDoc>> = repository.observeFavorites(currentUserId)
        .unwrapFirestoreErrors("favorites")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val tripStopsFlow: StateFlow<List<TripStopDoc>> = repository.observeTripStops(currentUserId)
        .unwrapFirestoreErrors("tripStops")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val customPlacesFlow: StateFlow<List<CustomPlaceDoc>> = repository.observeCustomPlaces(currentUserId)
        .unwrapFirestoreErrors("customPlaces")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val curatedPlacesFlow: StateFlow<List<CuratedPlaceDoc>> = repository.observeCuratedPlaces(currentUserId)
        .unwrapFirestoreErrors("curatedPlaces")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val analyticsFlow: StateFlow<List<PlaceAnalyticsDoc>> = repository.observeAnalytics(currentUserId)
        .unwrapFirestoreErrors("analytics")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val prefsFlow: StateFlow<UserPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    // Build 1,000+ Slovakia places off the main thread so first-frame layout stays instant
    private val builtInPlacesFlow: Flow<List<SlovakiaPlace>> = flow {
        emit(SlovakiaSeedData.flagshipPlaces)
        emit(SlovakiaSeedData.allBuiltInPlaces)
    }.flowOn(Dispatchers.Default)

    private val mergedPlacesFlow: Flow<List<SlovakiaPlace>> = combine(
        builtInPlacesFlow,
        customPlacesFlow,
        curatedPlacesFlow
    ) { builtInList, customDocs, curatedDocs ->
        val builtIn = builtInList.associateBy { it.id }.toMutableMap()

        curatedDocs.forEach { doc ->
            builtIn[doc.id] = doc.toDomainPlace()
        }
        customDocs.forEach { doc ->
            builtIn[doc.id] = doc.toDomainPlace()
        }
        val customAndCurated = builtIn.values.filter { it.customSource || it.curatedSource }
        val flagshipIds = SlovakiaSeedData.flagshipPlaces.map { it.id }.toSet()
        val flagships = builtIn.values.filter { it.id in flagshipIds && !it.customSource && !it.curatedSource }
        val rest = builtIn.values.filter { it.id !in flagshipIds && !it.customSource && !it.curatedSource }
        customAndCurated + flagships + rest
    }.flowOn(Dispatchers.Default)

    private data class FilterInputs(
        val query: String,
        val cats: Set<PlaceCategory>,
        val favOnly: Boolean,
        val sort: PlaceSortMode,
        val viewport: MapViewport
    )

    private val filterInputsFlow = combine(
        _searchQuery,
        _selectedCategories,
        _filterFavoritesOnly,
        _sortMode,
        _viewport
    ) { q, c, f, s, v -> FilterInputs(q, c, f, s, v) }

    val uiState: StateFlow<SlovakiaUiState> = combine(
        prefsFlow,
        mergedPlacesFlow,
        favoritesFlow,
        tripStopsFlow,
        analyticsFlow
    ) { prefs, places, favs, stops, analytics ->
        Quintet(prefs, places, favs, stops, analytics)
    }.combine(filterInputsFlow) { data, filters ->
        Pair(data, filters)
    }.combine(
        combine(_userLocation, _selectedPlaceId, _statusMessage, _errorMessage) { loc, sel, status, err ->
            Quad(loc, sel, status, err)
        }
    ) { (data, filters), ui ->
        val (prefs, allPlaces, favDocs, tripStops, analytics) = data
        val (loc, selectedId, status, err) = ui
        val favIds = favDocs.map { it.placeId }.toSet()
        val counts = allPlaces.groupingBy { it.category }.eachCount()

        val queryNorm = filters.query.trim().lowercase()
        val filtered = allPlaces.filter { p ->
            val matchesCat = if (filters.cats.isEmpty()) true
            else if (PlaceCategory.MUST_SEE in filters.cats && p.mustSee) true
            else p.category in filters.cats

            val matchesFav = !filters.favOnly || (p.id in favIds)
            val matchesQuery = queryNorm.isBlank() ||
                p.name.ru.lowercase().contains(queryNorm) ||
                p.name.en.lowercase().contains(queryNorm) ||
                p.name.sk.lowercase().contains(queryNorm) ||
                p.region.ru.lowercase().contains(queryNorm) ||
                p.region.en.lowercase().contains(queryNorm) ||
                p.tags.any { it.lowercase().contains(queryNorm) }

            matchesCat && matchesFav && matchesQuery
        }

        val refLat = loc?.first ?: filters.viewport.centerLat
        val refLng = loc?.second ?: filters.viewport.centerLng

        val inBbox = filtered.filter { p ->
            p.lat in filters.viewport.minLat..filters.viewport.maxLat &&
                p.lng in filters.viewport.minLng..filters.viewport.maxLng
        }

        val sortedVisible = when (filters.sort) {
            PlaceSortMode.DISTANCE -> inBbox.sortedBy { GeoUtils.haversineKm(refLat, refLng, it.lat, it.lng) }
            PlaceSortMode.RATING -> inBbox.sortedWith(compareByDescending<SlovakiaPlace> { it.mustSee }.thenByDescending { it.rating }.thenByDescending { it.reviewCount })
            PlaceSortMode.PRICE -> inBbox.sortedBy { if (it.pricing.priceTbd) Double.MAX_VALUE else it.pricing.primaryCostEur() }
        }

        SlovakiaUiState(
            language = prefs.language,
            darkTheme = prefs.darkTheme,
            mapLayer = prefs.mapLayer,
            searchQuery = filters.query,
            selectedCategories = filters.cats,
            filterFavoritesOnly = filters.favOnly,
            sortMode = filters.sort,
            viewport = filters.viewport,
            userLat = loc?.first,
            userLng = loc?.second,
            allPlaces = allPlaces,
            filteredPlaces = filtered,
            visiblePlaces = sortedVisible,
            categoryCounts = counts,
            favoriteIds = favIds,
            tripStops = tripStops,
            recentPlaceIds = prefs.recentPlaceIds,
            analytics = analytics,
            selectedPlaceId = selectedId,
            isAdminUser = isAdminUser,
            statusMessage = status,
            errorMessage = err
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SlovakiaUiState(
            allPlaces = SlovakiaSeedData.flagshipPlaces,
            filteredPlaces = SlovakiaSeedData.flagshipPlaces,
            visiblePlaces = SlovakiaSeedData.flagshipPlaces,
            categoryCounts = SlovakiaSeedData.flagshipPlaces.groupingBy { it.category }.eachCount(),
            isAdminUser = isAdminUser
        )
    )

    private fun <T> Flow<T>.unwrapFirestoreErrors(label: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        _errorMessage.value = rootError.localizedMessage ?: "Sync error ($label)"
    }

    // --- UI ACTIONS ---

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsStore.setLanguage(lang) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsStore.setDarkTheme(dark) }
    }

    fun setMapLayer(layer: MapLayerType) {
        viewModelScope.launch { prefsStore.setMapLayer(layer) }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleCategory(cat: PlaceCategory) {
        val current = _selectedCategories.value
        _selectedCategories.value = if (cat in current) current - cat else current + cat
    }

    fun toggleFavoritesFilter() {
        _filterFavoritesOnly.value = !_filterFavoritesOnly.value
    }

    fun resetFilters() {
        _selectedCategories.value = emptySet()
        _filterFavoritesOnly.value = false
        _searchQuery.value = ""
    }

    fun setSortMode(mode: PlaceSortMode) {
        _sortMode.value = mode
    }

    fun updateViewport(viewport: MapViewport) {
        _viewport.value = viewport
    }

    fun focusOnPlace(place: SlovakiaPlace, openCard: Boolean = true) {
        val current = _viewport.value
        _viewport.value = current.copy(
            centerLat = place.lat,
            centerLng = place.lng,
            zoom = maxOf(current.zoom, 11.5f)
        )
        if (openCard) {
            selectPlace(place)
        }
    }

    fun selectPlace(place: SlovakiaPlace?) {
        _selectedPlaceId.value = place?.id
        if (place != null) {
            viewModelScope.launch {
                prefsStore.recordRecentPlace(place.id)
                repository.recordPlaceOpen(place.id, place.category)
            }
        }
    }

    fun updateUserLocation(lat: Double, lng: Double, recenter: Boolean = true) {
        _userLocation.value = lat to lng
        if (recenter) {
            // If user is in Slovakia, center on them; otherwise center on Slovakia with notice
            if (lat in 47.2..50.2 && lng in 16.2..23.0) {
                _viewport.value = _viewport.value.copy(centerLat = lat, centerLng = lng, zoom = 10.5f)
            } else {
                _viewport.value = _viewport.value.copy(
                    centerLat = GeoUtils.SLOVAKIA_CENTER_LAT,
                    centerLng = GeoUtils.SLOVAKIA_CENTER_LNG,
                    zoom = 7.4f
                )
                val lang = uiState.value.language
                _statusMessage.value = AppStrings.t(
                    lang,
                    "Вы за пределами Словакии — показана вся страна",
                    "Outside Slovakia — centered on country view",
                    "Ste mimo Slovenska — zobrazená celá krajina"
                )
            }
        }
    }

    fun toggleFavorite(place: SlovakiaPlace) {
        val currentlyFav = place.id in uiState.value.favoriteIds
        viewModelScope.launch {
            val res = repository.toggleFavorite(place.id, place.category, currentlyFav)
            res.onFailure { _errorMessage.value = it.localizedMessage }
        }
    }

    fun toggleTripStop(place: SlovakiaPlace) {
        val existing = uiState.value.tripStops.firstOrNull { it.placeId == place.id }
        viewModelScope.launch {
            val res = if (existing != null) {
                repository.removeTripStop(existing.id)
            } else {
                val nextOrder = uiState.value.tripStops.size
                val day = (nextOrder / 3) + 1
                repository.addTripStop(
                    placeId = place.id,
                    dayIndex = day,
                    orderIndex = nextOrder,
                    estimatedCostEur = place.pricing.primaryCostEur()
                )
            }
            res.onSuccess {
                val lang = uiState.value.language
                _statusMessage.value = if (existing != null) {
                    AppStrings.t(lang, "Удалено из плана поездки", "Removed from trip plan", "Odstránené z plánu")
                } else {
                    AppStrings.t(lang, "Добавлено в план поездки", "Added to trip plan", "Pridané do plánu cesty")
                }
            }.onFailure { _errorMessage.value = it.localizedMessage }
        }
    }

    fun updateTripStopDay(stop: TripStopDoc, newDay: Int) {
        viewModelScope.launch {
            repository.updateTripStop(stop.id, newDay.coerceIn(1, 30), stop.orderIndex)
                .onFailure { _errorMessage.value = it.localizedMessage }
        }
    }

    fun removeTripStop(stopId: String) {
        viewModelScope.launch {
            repository.removeTripStop(stopId)
                .onFailure { _errorMessage.value = it.localizedMessage }
        }
    }

    fun optimizeTripOrder() {
        val state = uiState.value
        val placeById = state.allPlaces.associateBy { it.id }
        val stopByPlaceId = state.tripStops.associateBy { it.placeId }
        val places = state.tripStops.mapNotNull { placeById[it.placeId] }
        if (places.size < 2) return

        val optimized = GeoUtils.optimizeOrder(places)
        viewModelScope.launch {
            optimized.forEachIndexed { idx, place ->
                val stop = stopByPlaceId[place.id] ?: return@forEachIndexed
                val newDay = (idx / 3) + 1
                repository.updateTripStop(stop.id, newDay, idx)
            }
            _statusMessage.value = AppStrings.t(
                state.language,
                "Маршрут оптимизирован по расстоянию и разбит по дням",
                "Route optimized by distance and grouped into days",
                "Trasa optimalizovaná podľa vzdialenosti"
            )
        }
    }

    fun saveCustomOrAdminPlace(
        existingId: String?,
        nameRu: String,
        nameEn: String,
        nameSk: String,
        category: PlaceCategory,
        lat: Double,
        lng: Double,
        region: String,
        descriptionRu: String,
        adultPriceEur: Double?,
        freeEntry: Boolean,
        photoUrl: String?,
        publishGlobally: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.saveCustomPlace(
                existingId = existingId,
                nameRu = nameRu,
                nameEn = nameEn.ifBlank { nameRu },
                nameSk = nameSk.ifBlank { nameEn.ifBlank { nameRu } },
                category = category,
                lat = lat,
                lng = lng,
                region = region,
                descriptionRu = descriptionRu,
                descriptionEn = descriptionRu,
                descriptionSk = descriptionRu,
                adultPriceEur = if (freeEntry) null else adultPriceEur,
                freeEntry = freeEntry,
                priceUpdatedDate = "2026-12-20",
                photoUrl = photoUrl,
                website = null,
                phone = null,
                publishGloballyAsAdmin = publishGlobally && isAdminUser
            )
            res.onSuccess {
                val lang = uiState.value.language
                _statusMessage.value = AppStrings.t(
                    lang,
                    "Точка сохранена в облаке",
                    "Place saved to cloud",
                    "Miesto uložené v cloude"
                )
            }.onFailure { _errorMessage.value = it.localizedMessage }
        }
    }

    fun importPoints(points: List<ImportedPoint>) {
        if (points.isEmpty()) return
        viewModelScope.launch {
            var count = 0
            points.take(30).forEach { pt ->
                val r = repository.saveCustomPlace(
                    existingId = null,
                    nameRu = pt.name,
                    nameEn = pt.name,
                    nameSk = pt.name,
                    category = pt.category,
                    lat = pt.lat,
                    lng = pt.lng,
                    region = "Imported",
                    descriptionRu = pt.description.ifBlank { "Импортировано пользователем из KML/CSV" },
                    descriptionEn = pt.description.ifBlank { "Imported from user KML/CSV file" },
                    descriptionSk = pt.description.ifBlank { "Importované z KML/CSV" },
                    adultPriceEur = null,
                    freeEntry = true,
                    priceUpdatedDate = "2026-12-20",
                    photoUrl = null,
                    website = null,
                    phone = null,
                    publishGloballyAsAdmin = false
                )
                if (r.isSuccess) count++
            }
            val lang = uiState.value.language
            _statusMessage.value = AppStrings.t(
                lang,
                "Импортировано точек: $count",
                "Imported $count places to your map",
                "Importovaných bodov: $count"
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    private fun CustomPlaceDoc.toDomainPlace(): SlovakiaPlace = SlovakiaPlace(
        id = id,
        name = LocalizedText(nameRu, nameEn, nameSk),
        category = PlaceCategory.fromKey(category),
        lat = lat,
        lng = lng,
        region = LocalizedText(region ?: "Словакия", region ?: "Slovakia", region ?: "Slovensko"),
        rating = 4.8,
        reviewCount = 1,
        mustSee = false,
        description = LocalizedText(
            descriptionRu ?: "Пользовательская точка на карте Словакии.",
            descriptionEn ?: descriptionRu ?: "Custom map point in Slovakia.",
            descriptionSk ?: descriptionEn ?: "Vlastný bod na mape Slovenska."
        ),
        pricing = PlacePricing(
            freeEntry = freeEntry,
            priceTbd = !freeEntry && adultPriceEur == null,
            adultEur = adultPriceEur,
            updatedDate = priceUpdatedDate ?: "2026-12-20"
        ),
        practical = PracticalInfo(
            howToGetThere = LocalizedText("По координатам GPS", "Follow GPS navigation", "Podľa GPS súradníc"),
            parkingDetails = LocalizedText("Уточняйте на месте", "Check local parking", "Overte na mieste"),
            strollerAccessible = true,
            dogFriendly = true,
            bestTimeToVisit = LocalizedText("Круглый год", "Year-round", "Celoročne"),
            visitDuration = LocalizedText("1–2 часа", "1–2 hours", "1–2 hodiny")
        ),
        phone = phone,
        website = website,
        photoResIds = listOf(R.drawable.img_slovakia_tatras_1797804874037),
        photoUrl = photoUrl,
        customSource = true
    )

    private fun CuratedPlaceDoc.toDomainPlace(): SlovakiaPlace = SlovakiaPlace(
        id = id,
        name = LocalizedText(nameRu, nameEn, nameSk),
        category = PlaceCategory.fromKey(category),
        lat = lat,
        lng = lng,
        region = LocalizedText(region ?: "Словакия", region ?: "Slovakia", region ?: "Slovensko"),
        rating = 4.9,
        reviewCount = 12,
        mustSee = true,
        description = LocalizedText(
            descriptionRu ?: "",
            descriptionEn ?: descriptionRu ?: "",
            descriptionSk ?: descriptionEn ?: ""
        ),
        pricing = PlacePricing(
            freeEntry = freeEntry,
            priceTbd = !freeEntry && adultPriceEur == null,
            adultEur = adultPriceEur,
            updatedDate = priceUpdatedDate ?: "2026-12-20"
        ),
        practical = PracticalInfo(
            howToGetThere = LocalizedText("По маршруту Google Maps", "Via Google Maps navigation", "Podľa Google Maps"),
            parkingDetails = LocalizedText("Парковка рядом", "Nearby parking", "Parkovanie v okolí"),
            strollerAccessible = true,
            dogFriendly = true,
            bestTimeToVisit = LocalizedText("Круглый год", "Year-round", "Celoročne"),
            visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
        ),
        phone = phone,
        website = website,
        photoResIds = listOf(R.drawable.img_slovakia_castle_1797804873319),
        photoUrl = photoUrl,
        curatedSource = true
    )

    private data class Quintet<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private companion object {
        const val TAG = "SlovakiaVM"
    }
}
