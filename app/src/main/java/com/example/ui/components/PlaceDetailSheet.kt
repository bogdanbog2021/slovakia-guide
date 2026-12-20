package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.GeoUtils
import com.example.model.*
import com.example.ui.theme.CatFavoritesColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailSheet(
    place: SlovakiaPlace,
    language: AppLanguage,
    isFavorite: Boolean,
    isInTrip: Boolean,
    userLocation: Pair<Double, Double>?,
    nearbyPlaces: List<SlovakiaPlace>,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleTrip: () -> Unit,
    onSelectNearby: (SlovakiaPlace) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var fullscreenPhotoIndex by remember { mutableStateOf<Int?>(null) }

    val galleryItems = remember(place.id, place.photoUrl, place.photoResIds) {
        val list = mutableListOf<Any>()
        if (!place.photoUrl.isNullOrBlank()) list.add(place.photoUrl)
        list.addAll(place.photoResIds)
        if (list.isEmpty()) list.add(com.example.R.drawable.img_slovakia_tatras_1797804874037)
        list
    }

    val distanceLabel = remember(place, userLocation, language) {
        val refLat = userLocation?.first ?: GeoUtils.SLOVAKIA_CENTER_LAT
        val refLng = userLocation?.second ?: GeoUtils.SLOVAKIA_CENTER_LNG
        val km = GeoUtils.haversineKm(refLat, refLng, place.lat, place.lng)
        GeoUtils.formatDistance(km, language)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outline) },
        modifier = Modifier.testTag("place_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Swipeable Photo Gallery
            val pagerState = rememberPagerState(pageCount = { galleryItems.size })
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(230.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    val item = galleryItems[page]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { fullscreenPhotoIndex = page }
                    ) {
                        AsyncImage(
                            model = item,
                            contentDescription = place.name.get(language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Bottom gradient scrim with badges
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC12100E))))
                )

                // Top-left Category & Must-See pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = place.category.color.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = place.category.iconVector(),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = place.category.label.get(language),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (place.mustSee) {
                        Surface(
                            color = Color(0xFF1E88E5),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "★ MUST SEE",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Page indicators + Fullscreen hint
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(galleryItems.size) { i ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == i) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == i) Color.White
                                    else Color.White.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }

            // 2. Header: Title, Rating, Distance, Open Status
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = place.name.get(language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${place.rating}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " (${place.reviewCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = distanceLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = place.region.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Open Now & Price Quick Pill Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusColor = if (place.openNow) Color(0xFF4CAF50) else Color(0xFFE57373)
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (place.openNow) AppStrings.openNow(language) else AppStrings.closedNow(language),
                            color = statusColor,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = place.pricing.shortBadge(language),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 3. Action Buttons Row (Route, Favorite, Trip Plan, Share, Open Maps)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = { GeoUtils.openSingleNavigation(context, place) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("place_route_button")
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.routeAction(language))
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isFavorite) CatFavoritesColor.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isFavorite) CatFavoritesColor
                            else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("place_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFavorite) AppStrings.inFavorites(language) else AppStrings.favoriteAction(language))
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = onToggleTrip,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("place_trip_button")
                    ) {
                        Icon(
                            imageVector = if (isInTrip) Icons.Rounded.CheckCircle else Icons.Rounded.AddLocationAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isInTrip) AppStrings.inPlan(language) else AppStrings.addToPlan(language))
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { GeoUtils.openPlaceInGoogleMaps(context, place, language) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.openInGoogleMaps(language))
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { GeoUtils.sharePlaceLink(context, place, language) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.shareAction(language))
                    }
                }
            }

            // 4. Structured Pricing Card
            DetailSectionCard(
                title = AppStrings.pricesTitle(language),
                icon = Icons.Rounded.Euro
            ) {
                val p = place.pricing
                if (p.freeEntry) {
                    Text(
                        text = AppStrings.freeEntry(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF66BB6A),
                        fontWeight = FontWeight.Bold
                    )
                } else if (p.priceTbd && p.adultEur == null && p.priceRangeLabel == null) {
                    Text(
                        text = AppStrings.priceTbd(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                p.adultEur?.let { PriceRow(AppStrings.adultTicket(language), "€${PlacePricing.formatEur(it)}") }
                p.childEur?.let { PriceRow(AppStrings.childTicket(language), "€${PlacePricing.formatEur(it)}") }
                p.familyEur?.let { PriceRow(AppStrings.familyTicket(language), "€${PlacePricing.formatEur(it)}") }
                p.studentEur?.let { PriceRow(AppStrings.studentTicket(language), "€${PlacePricing.formatEur(it)}") }
                p.cableCarEur?.let { PriceRow(AppStrings.cableCar(language), "€${PlacePricing.formatEur(it)}") }
                p.rentalOrTourEur?.let { PriceRow(AppStrings.rentalOrTour(language), "€${PlacePricing.formatEur(it)}") }
                p.parkingEur?.let {
                    PriceRow(
                        AppStrings.parking(language),
                        if (it == 0.0) AppStrings.freeEntry(language) else "€${PlacePricing.formatEur(it)}"
                    )
                }
                p.priceRangeLabel?.let {
                    val levelSymbols = p.priceLevel?.let { lvl -> " (${"€".repeat(lvl.coerceIn(1, 4))})" } ?: ""
                    PriceRow(AppStrings.priceRange(language), "$it$levelSymbols")
                }
                p.seasonalNote?.let {
                    Text(
                        text = it.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = AppStrings.updatedOn(language, p.updatedDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 5. About / Description
            DetailSectionCard(
                title = AppStrings.aboutTitle(language),
                icon = Icons.Rounded.AutoStories
            ) {
                Text(
                    text = place.description.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${AppStrings.visitDurationLabel(language)}: ${place.practical.visitDuration.get(language)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 6. Trail & Mountain Parameters (Conditional)
            place.trail?.let { trail ->
                DetailSectionCard(
                    title = AppStrings.trailTitle(language),
                    icon = Icons.Rounded.Terrain
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TrailStatPill(AppStrings.trailLength(language), "${trail.lengthKm} km")
                        TrailStatPill(AppStrings.trailElevation(language), "+${trail.elevationGainM} m")
                        TrailStatPill(
                            AppStrings.trailDuration(language),
                            "${trail.durationMinutes / 60}h ${trail.durationMinutes % 60}m"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val diffColor = when (trail.difficulty) {
                            TrailDifficulty.EASY -> Color(0xFF66BB6A)
                            TrailDifficulty.MEDIUM -> Color(0xFFFFB74D)
                            TrailDifficulty.HARD -> Color(0xFFE57373)
                        }
                        Surface(
                            color = diffColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${AppStrings.trailDifficulty(language)}: ${trail.difficulty.label.get(language)}",
                                color = diffColor,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = { GeoUtils.exportTrailGpxAndShare(context, place, language) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.exportGpx(language))
                        }
                    }
                }
            }

            // 7. Opening Hours & Seasonality
            DetailSectionCard(
                title = AppStrings.hoursTitle(language),
                icon = Icons.Rounded.AccessTime
            ) {
                place.openingHours.forEach { (days, hours) ->
                    PriceRow(days.get(language), hours)
                }
                Text(
                    text = place.seasonality.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // 8. Practical Information
            DetailSectionCard(
                title = AppStrings.practicalTitle(language),
                icon = Icons.Rounded.Info
            ) {
                PracticalLine(AppStrings.howToGet(language), place.practical.howToGetThere.get(language))
                PracticalLine(AppStrings.parking(language), place.practical.parkingDetails.get(language))
                PracticalLine(AppStrings.bestTimeLabel(language), place.practical.bestTimeToVisit.get(language))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    AmenityChip(
                        icon = Icons.Rounded.ChildFriendly,
                        label = "${AppStrings.strollerLabel(language)}: ${if (place.practical.strollerAccessible) AppStrings.yes(language) else AppStrings.no(language)}",
                        ok = place.practical.strollerAccessible
                    )
                    AmenityChip(
                        icon = Icons.Rounded.Pets,
                        label = "${AppStrings.dogLabel(language)}: ${if (place.practical.dogFriendly) AppStrings.yes(language) else AppStrings.no(language)}",
                        ok = place.practical.dogFriendly
                    )
                }
            }

            // 9. Contacts & Booking
            if (!place.phone.isNullOrBlank() || !place.website.isNullOrBlank() || !place.bookingUrl.isNullOrBlank()) {
                DetailSectionCard(
                    title = AppStrings.contactsTitle(language),
                    icon = Icons.Rounded.Call
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        place.phone?.let { phone ->
                            OutlinedButton(
                                onClick = { GeoUtils.dialPhone(context, phone) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(phone)
                            }
                        }
                        (place.bookingUrl ?: place.website)?.let { url ->
                            FilledTonalButton(
                                onClick = { GeoUtils.openExternalUrl(context, url) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.t(language, "Сайт / Бронь", "Website / Book", "Web / Rezervácia"))
                            }
                        }
                    }
                }
            }

            // 10. Top Reviews
            if (place.reviews.isNotEmpty()) {
                DetailSectionCard(
                    title = AppStrings.reviewsTitle(language),
                    icon = Icons.Rounded.RateReview
                ) {
                    place.reviews.forEach { rev ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(rev.author, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("★ ${rev.rating}  •  ${rev.date}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFB74D))
                            }
                            Text(rev.comment.get(language), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // 11. Nearby Highlights (5 closest places)
            if (nearbyPlaces.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = AppStrings.nearbyTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(nearbyPlaces, key = { it.id }) { near ->
                            val dist = GeoUtils.haversineKm(place.lat, place.lng, near.lat, near.lng)
                            Surface(
                                onClick = { onSelectNearby(near) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.width(196.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CategoryPinIcon(category = near.category, size = 34.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = near.name.get(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${GeoUtils.formatDistance(dist, language)} • ★ ${near.rating}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    // Fullscreen Lightbox Dialog
    fullscreenPhotoIndex?.let { idx ->
        Dialog(
            onDismissRequest = { fullscreenPhotoIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                val item = galleryItems[idx.coerceIn(0, galleryItems.lastIndex)]
                AsyncImage(
                    model = item,
                    contentDescription = place.name.get(language),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { fullscreenPhotoIndex = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            content()
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PracticalLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TrailStatPill(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AmenityChip(icon: ImageVector, label: String, ok: Boolean) {
    val tint = if (ok) Color(0xFF66BB6A) else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
        }
    }
}
