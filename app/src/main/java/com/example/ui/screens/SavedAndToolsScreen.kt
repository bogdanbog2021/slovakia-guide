package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GeoUtils
import com.example.data.ImportedPoint
import com.example.model.*
import com.example.ui.components.CategoryPinIcon
import com.example.ui.theme.CatFavoritesColor
import com.example.viewmodel.SlovakiaUiState

@Composable
fun SavedPlacesScreen(
    uiState: SlovakiaUiState,
    onSelectPlace: (SlovakiaPlace) -> Unit,
    onToggleFavorite: (SlovakiaPlace) -> Unit,
    onGoToMap: () -> Unit
) {
    val context = LocalContext.current
    val lang = uiState.language
    val placeById = remember(uiState.allPlaces) { uiState.allPlaces.associateBy { it.id } }
    val favoritePlaces = remember(uiState.favoriteIds, placeById) {
        uiState.favoriteIds.mapNotNull { placeById[it] }
    }
    val recentPlaces = remember(uiState.recentPlaceIds, placeById) {
        uiState.recentPlaceIds.mapNotNull { placeById[it] }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = AppStrings.navSaved(lang),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = AppStrings.t(
                            lang,
                            "Синхронизировано с вашим Google-аккаунтом",
                            "Synced with your Google account",
                            "Synchronizované s vaším Google účtom"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (favoritePlaces.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = {
                            GeoUtils.exportPlacesToKmlAndShare(
                                context = context,
                                places = favoritePlaces,
                                title = "Slovakia Favorites",
                                lang = lang
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("KML")
                    }
                }
            }
        }

        if (favoritePlaces.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CatFavoritesColor, modifier = Modifier.size(40.dp))
                        Text(
                            text = AppStrings.t(lang, "Нет сохранённых точек", "No saved favorites yet", "Zatiaľ žiadne obľúbené"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(onClick = onGoToMap, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(AppStrings.t(lang, "Открыть карту", "Explore Map", "Otvoriť mapu"))
                        }
                    }
                }
            }
        } else {
            items(favoritePlaces, key = { it.id }) { place ->
                SavedPlaceRow(
                    place = place,
                    language = lang,
                    onClick = { onSelectPlace(place) },
                    onRemoveFavorite = { onToggleFavorite(place) }
                )
            }
        }

        // Offline Cache: Recently Viewed Cards
        if (recentPlaces.isNotEmpty()) {
            item {
                Text(
                    text = AppStrings.t(
                        lang,
                        "Недавно открытые (офлайн-кэш)",
                        "Recently Viewed (Offline Cache)",
                        "Naposledy otvorené (offline)"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(recentPlaces.take(8), key = { "recent_${it.id}" }) { place ->
                Surface(
                    onClick = { onSelectPlace(place) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CategoryPinIcon(category = place.category, size = 32.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(place.name.get(lang), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${place.region.get(lang)} • ${place.pricing.shortBadge(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPlaceRow(
    place: SlovakiaPlace,
    language: AppLanguage,
    onClick: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            coil.compose.AsyncImage(
                model = place.photoUrl?.takeIf { it.isNotBlank() }
                    ?: (place.photoResIds.firstOrNull() ?: R.drawable.img_slovakia_castle_1797804873319),
                contentDescription = place.name.get(language),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name.get(language), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${place.category.label.get(language)} • ${place.pricing.shortBadge(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onRemoveFavorite) {
                Icon(Icons.Rounded.Favorite, contentDescription = "Remove favorite", tint = CatFavoritesColor)
            }
        }
    }
}

@Composable
fun ToolsAndAdminScreen(
    uiState: SlovakiaUiState,
    userDisplayName: String?,
    userEmail: String?,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onImportPoints: (List<ImportedPoint>) -> Unit,
    onSavePlace: (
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
    ) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val lang = uiState.language

    // Admin / Add Place Editor State
    var showAddPlaceDialog by remember { mutableStateOf(false) }

    // KML / CSV Document Importer (Zero Storage Permission SAF)
    val kmlCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    val parsed = GeoUtils.parseImportedFile(content)
                    if (parsed.isNotEmpty()) onImportPoints(parsed)
                }
            } catch (_: Exception) {
                // Ignore read errors safely
            }
        }
    }

    // Analytics summary by category
    val topCategories = remember(uiState.analytics) {
        uiState.analytics
            .groupBy { PlaceCategory.fromKey(it.category) }
            .mapValues { (_, list) -> list.sumOf { it.openCount } }
            .entries
            .sortedByDescending { it.value }
            .take(5)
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
            Text(
                text = AppStrings.navTools(lang),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // 1. Account & Sync Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName ?: "Google Traveler",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = userEmail ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (uiState.isAdminUser) {
                            Text(
                                text = "ADMIN CURATOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // 2. Language (RU / EN / SK) & Theme (Dark / Light)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = AppStrings.t(lang, "Язык и оформление", "Language & Appearance", "Jazyk a vzhľad"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { l ->
                            val active = l == lang
                            FilterChip(
                                selected = active,
                                onClick = { onSetLanguage(l) },
                                label = { Text(l.label, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.t(lang, "Тёмная тема (жжёная охра)", "Dark Editorial Theme", "Tmavá téma"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = uiState.darkTheme,
                            onCheckedChange = onSetDarkTheme,
                            modifier = Modifier.testTag("dark_theme_switch")
                        )
                    }
                }
            }
        }

        // 3. Google Maps Sync: KML/CSV Import & Export
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppStrings.t(lang, "Синхронизация с Google Maps", "Google Maps Sync & KML", "Synchronizácia Google Maps"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = AppStrings.t(
                            lang,
                            "Импортируйте собственный файл KML (Google My Maps) или CSV (name,lat,lng,category) либо экспортируйте избранное в KML.",
                            "Import your own Google My Maps KML or CSV (name,lat,lng,category) to display custom pins on the map.",
                            "Importujte vlastný súbor KML alebo CSV a zobrazte svoje body na mape."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { kmlCsvLauncher.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("import_kml_csv_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.importKmlCsv(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                val favs = uiState.allPlaces.filter { it.id in uiState.favoriteIds }
                                val list = favs.ifEmpty { uiState.allPlaces.take(30) }
                                GeoUtils.exportPlacesToKmlAndShare(context, list, "Slovakia Guide Export", lang)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("KML")
                        }
                    }
                }
            }
        }

        // 4. Admin / Place Editor Panel
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppStrings.t(lang, "Админ-панель и редактор точек", "Admin & Place Editor", "Admin a editor miest"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = AppStrings.t(
                            lang,
                            "Добавляйте новые достопримечательности, обновляйте цены билетов в EUR и прикрепляйте фотографии.",
                            "Add new landmarks, update EUR ticket pricing, and attach photos directly to Firestore.",
                            "Pridávajte nové miesta, upravujte ceny vstupeniek v EUR a fotografie."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showAddPlaceDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_admin_add_place_button")
                    ) {
                        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.t(lang, "Добавить / редактировать точку", "Add New Place", "Pridať nové miesto"))
                    }
                }
            }
        }

        // 5. Analytics Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.t(lang, "Аналитика интересов", "Exploration Analytics", "Analytika návštev"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (topCategories.isEmpty()) {
                        Text(
                            text = AppStrings.t(
                                lang,
                                "Открывайте карточки мест на карте, чтобы видеть статистику ваших любимых категорий.",
                                "Open place cards on the map to track your most explored categories.",
                                "Otvárajte karty miest na mape pre štatistiku kategórií."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        topCategories.forEach { (cat, views) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CategoryPinIcon(category = cat, size = 24.dp)
                                    Text(cat.label.get(lang), style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "$views",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPlaceDialog) {
        AddPlaceEditorDialog(
            language = lang,
            isAdminUser = uiState.isAdminUser,
            defaultLat = uiState.viewport.centerLat,
            defaultLng = uiState.viewport.centerLng,
            onDismiss = { showAddPlaceDialog = false },
            onSave = { nameRu, nameEn, cat, lat, lng, region, desc, price, free, photoUri, publishGlobal ->
                onSavePlace(null, nameRu, nameEn, nameEn, cat, lat, lng, region, desc, price, free, photoUri, publishGlobal)
                showAddPlaceDialog = false
            }
        )
    }
}

@Composable
private fun AddPlaceEditorDialog(
    language: AppLanguage,
    isAdminUser: Boolean,
    defaultLat: Double,
    defaultLng: Double,
    onDismiss: () -> Unit,
    onSave: (
        nameRu: String,
        nameEn: String,
        category: PlaceCategory,
        lat: Double,
        lng: Double,
        region: String,
        desc: String,
        priceEur: Double?,
        freeEntry: Boolean,
        photoUrl: String?,
        publishGlobally: Boolean
    ) -> Unit
) {
    var nameRu by remember { mutableStateOf("") }
    var nameEn by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Высокие Татры") }
    var desc by remember { mutableStateOf("") }
    var latText by remember { mutableStateOf(String.format("%.4f", defaultLat)) }
    var lngText by remember { mutableStateOf(String.format("%.4f", defaultLng)) }
    var priceText by remember { mutableStateOf("") }
    var freeEntry by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf(PlaceCategory.VIEWPOINTS) }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }
    var publishGlobal by remember { mutableStateOf(isAdminUser) }

    // Zero-permission Android Photo Picker (Play Policy Compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = AppStrings.t(language, "Новая точка на карте", "Add New Landmark", "Pridať nové miesto"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = nameRu,
                        onValueChange = { nameRu = it },
                        label = { Text(AppStrings.t(language, "Название (RU)", "Title (RU / Local)", "Názov")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text("Name (EN / SK)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PlaceCategory.entries) { cat ->
                            FilterChip(
                                selected = cat == selectedCategory,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label.get(language)) }
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text("Lat") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = { lngText = it },
                            label = { Text("Lng") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text(AppStrings.t(language, "Регион", "Region", "Región")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.freeEntry(language))
                        Switch(checked = freeEntry, onCheckedChange = { freeEntry = it })
                    }
                }
                if (!freeEntry) {
                    item {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text(AppStrings.t(language, "Цена взрослого билета (€)", "Adult ticket (€)", "Cena (€)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(AppStrings.aboutTitle(language)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (pickedPhotoUri != null) AppStrings.t(language, "Фото выбрано ✓", "Photo Selected ✓", "Foto vybrané ✓")
                            else AppStrings.t(language, "Выбрать фото (Photo Picker)", "Pick Photo", "Vybrať fotku")
                        )
                    }
                }
                if (isAdminUser) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.t(language, "Опубликовать для всех (Admin)", "Publish globally (Admin)", "Publikovať globálne"),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Switch(checked = publishGlobal, onCheckedChange = { publishGlobal = it })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lat = latText.replace(",", ".").toDoubleOrNull()?.coerceIn(47.2, 50.2) ?: defaultLat
                    val lng = lngText.replace(",", ".").toDoubleOrNull()?.coerceIn(16.5, 22.8) ?: defaultLng
                    val price = priceText.replace(",", ".").toDoubleOrNull()
                    onSave(
                        nameRu.ifBlank { nameEn.ifBlank { "Новая точка" } },
                        nameEn.ifBlank { nameRu.ifBlank { "New Landmark" } },
                        selectedCategory,
                        lat,
                        lng,
                        region,
                        desc,
                        price,
                        freeEntry,
                        pickedPhotoUri,
                        publishGlobal
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(AppStrings.t(language, "Сохранить", "Save", "Uložiť"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(AppStrings.t(language, "Отмена", "Cancel", "Zrušiť"))
            }
        }
    )
}
