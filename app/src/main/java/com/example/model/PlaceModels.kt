package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlaceCategory(
    val color: Color,
    val label: LocalizedText
) {
    CASTLES(
        CatCastlesColor,
        LocalizedText("Замки и крепости", "Castles & Fortresses", "Hrady a zámky")
    ),
    MOUNTAINS(
        CatMountainsColor,
        LocalizedText("Горы и вершины", "Mountains & Peaks", "Hory a štíty")
    ),
    HIKING(
        CatHikingColor,
        LocalizedText("Пешие маршруты", "Hiking & Trekking", "Turistika a trasy")
    ),
    VIEWPOINTS(
        CatViewpointsColor,
        LocalizedText("Смотровые площадки", "Viewpoints & Towers", "Vyhliadky a veže")
    ),
    MUSEUMS(
        CatMuseumsColor,
        LocalizedText("Музеи", "Museums", "Múzeá")
    ),
    NATURE(
        CatNatureColor,
        LocalizedText("Природа и пещеры", "Nature & Caves", "Príroda a jaskyne")
    ),
    LAKES_THERMAL(
        CatLakesThermalColor,
        LocalizedText("Озёра и термы", "Lakes & Thermal Spas", "Jazerá a termály")
    ),
    ACTIVE(
        CatActiveColor,
        LocalizedText("Активный отдых", "Active Adventures", "Aktívny oddych")
    ),
    SKI(
        CatSkiColor,
        LocalizedText("Лыжные курорты", "Ski Resorts & Lifts", "Lyžiarske strediská")
    ),
    ACCOMMODATION(
        CatAccommodationColor,
        LocalizedText("Жильё и хижины", "Stays & Mountain Huts", "Ubytovanie a chaty")
    ),
    FOOD_WINE(
        CatFoodWineColor,
        LocalizedText("Рестораны и колибы", "Dining, Kolibas & Wine", "Reštaurácie a koliby")
    ),
    MUST_SEE(
        CatMustSeeColor,
        LocalizedText("Топ-места", "Must See", "Top miesta")
    );

    companion object {
        fun fromKey(raw: String?): PlaceCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NATURE
    }
}

enum class MapLayerType {
    SATELLITE,
    STANDARD,
    TERRAIN
}

enum class PlaceSortMode {
    DISTANCE,
    RATING,
    PRICE
}

enum class TrailDifficulty(val label: LocalizedText) {
    EASY(LocalizedText("Лёгкий", "Easy", "Ľahká")),
    MEDIUM(LocalizedText("Средний", "Moderate", "Stredná")),
    HARD(LocalizedText("Сложный", "Challenging", "Náročná"))
}

data class PlacePricing(
    val freeEntry: Boolean = false,
    val priceTbd: Boolean = false,
    val adultEur: Double? = null,
    val childEur: Double? = null,
    val familyEur: Double? = null,
    val studentEur: Double? = null,
    val parkingEur: Double? = null,
    val cableCarEur: Double? = null,
    val rentalOrTourEur: Double? = null,
    val priceLevel: Int? = null, // 1..4 like Google Places price level
    val priceRangeLabel: String? = null,
    val seasonalNote: LocalizedText? = null,
    val updatedDate: String = "2026-11-15"
) {
    fun primaryCostEur(): Double = when {
        freeEntry -> 0.0
        adultEur != null -> adultEur
        cableCarEur != null -> cableCarEur
        else -> 0.0
    }

    fun shortBadge(lang: AppLanguage): String = when {
        freeEntry -> AppStrings.freeEntry(lang)
        priceTbd -> AppStrings.priceTbd(lang)
        adultEur != null -> "€${formatEur(adultEur)}"
        priceRangeLabel != null -> priceRangeLabel
        else -> AppStrings.priceTbd(lang)
    }

    companion object {
        fun formatEur(value: Double): String =
            if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.2f", value)
    }
}

data class TrailInfo(
    val lengthKm: Double,
    val elevationGainM: Int,
    val difficulty: TrailDifficulty,
    val durationMinutes: Int,
    val waypoints: List<Pair<Double, Double>> = emptyList()
)

data class PracticalInfo(
    val howToGetThere: LocalizedText,
    val parkingDetails: LocalizedText,
    val strollerAccessible: Boolean,
    val dogFriendly: Boolean,
    val bestTimeToVisit: LocalizedText,
    val visitDuration: LocalizedText
)

data class PlaceReview(
    val author: String,
    val rating: Double,
    val date: String,
    val comment: LocalizedText
)

data class SlovakiaPlace(
    val id: String,
    val name: LocalizedText,
    val category: PlaceCategory,
    val lat: Double,
    val lng: Double,
    val region: LocalizedText,
    val googlePlaceId: String = "",
    val rating: Double = 4.6,
    val reviewCount: Int = 120,
    val mustSee: Boolean = false,
    val openingHours: List<Pair<LocalizedText, String>> = emptyList(),
    val openNow: Boolean = true,
    val seasonality: LocalizedText = LocalizedText("Круглый год", "Year-round", "Celoročne"),
    val description: LocalizedText,
    val pricing: PlacePricing,
    val practical: PracticalInfo,
    val trail: TrailInfo? = null,
    val phone: String? = null,
    val website: String? = null,
    val bookingUrl: String? = null,
    @DrawableRes val photoResIds: List<Int> = emptyList(),
    val photoUrl: String? = null,
    val tags: List<String> = emptyList(),
    val reviews: List<PlaceReview> = emptyList(),
    val customSource: Boolean = false,
    val curatedSource: Boolean = false
)

// --- FIRESTORE DATA MODELS (Strict Parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class FavoriteDoc(
    @DocumentId val id: String = "",
    val placeId: String = "",
    val category: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TripStopDoc(
    @DocumentId val id: String = "",
    val placeId: String = "",
    val dayIndex: Int = 1,
    val orderIndex: Int = 0,
    val estimatedCostEur: Double = 0.0,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomPlaceDoc(
    @DocumentId val id: String = "",
    val nameRu: String = "",
    val nameEn: String = "",
    val nameSk: String = "",
    val category: String = "NATURE",
    val lat: Double = 48.7,
    val lng: Double = 19.7,
    val region: String? = null,
    val descriptionRu: String? = null,
    val descriptionEn: String? = null,
    val descriptionSk: String? = null,
    val adultPriceEur: Double? = null,
    val freeEntry: Boolean = true,
    val priceUpdatedDate: String? = null,
    val photoUrl: String? = null,
    val website: String? = null,
    val phone: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CuratedPlaceDoc(
    @DocumentId val id: String = "",
    val nameRu: String = "",
    val nameEn: String = "",
    val nameSk: String = "",
    val category: String = "NATURE",
    val lat: Double = 48.7,
    val lng: Double = 19.7,
    val region: String? = null,
    val descriptionRu: String? = null,
    val descriptionEn: String? = null,
    val descriptionSk: String? = null,
    val adultPriceEur: Double? = null,
    val freeEntry: Boolean = true,
    val priceUpdatedDate: String? = null,
    val photoUrl: String? = null,
    val website: String? = null,
    val phone: String? = null,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlaceAnalyticsDoc(
    @DocumentId val id: String = "",
    val placeId: String = "",
    val category: String = "",
    val openCount: Int = 1,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
