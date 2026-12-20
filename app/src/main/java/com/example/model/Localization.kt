package com.example.model

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN"),
    SK("sk", "SK");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RU
    }
}

data class LocalizedText(
    val ru: String,
    val en: String,
    val sk: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.RU -> ru
        AppLanguage.EN -> en
        AppLanguage.SK -> sk
    }
}

object AppStrings {
    fun t(lang: AppLanguage, ru: String, en: String, sk: String): String = when (lang) {
        AppLanguage.RU -> ru
        AppLanguage.EN -> en
        AppLanguage.SK -> sk
    }

    fun searchPlaceholder(lang: AppLanguage) = t(
        lang,
        "Поиск замков, гор, терм, маршрутов...",
        "Search castles, peaks, spas, trails...",
        "Hľadať hrady, štíty, termály, trasy..."
    )

    fun resetFilters(lang: AppLanguage) = t(lang, "Сбросить", "Reset", "Resetovať")
    fun satellite(lang: AppLanguage) = t(lang, "Спутник", "Satellite", "Satelit")
    fun standardMap(lang: AppLanguage) = t(lang, "Карта", "Map", "Mapa")
    fun terrain(lang: AppLanguage) = t(lang, "Рельеф", "Terrain", "Terén")

    fun navMap(lang: AppLanguage) = t(lang, "Карта", "Map", "Mapa")
    fun navPlanner(lang: AppLanguage) = t(lang, "План", "Trip", "Plán")
    fun navSaved(lang: AppLanguage) = t(lang, "Избранное", "Saved", "Obľúbené")
    fun navTools(lang: AppLanguage) = t(lang, "Инструменты", "Tools", "Nástroje")

    fun inVisibleArea(lang: AppLanguage, count: Int) = t(
        lang,
        "В области карты: $count",
        "In map view: $count",
        "V oblasti mapy: $count"
    )

    fun sortDistance(lang: AppLanguage) = t(lang, "Ближе", "Distance", "Vzdialenosť")
    fun sortRating(lang: AppLanguage) = t(lang, "Рейтинг", "Rating", "Hodnotenie")
    fun sortPrice(lang: AppLanguage) = t(lang, "Цена", "Price", "Cena")

    fun freeEntry(lang: AppLanguage) = t(lang, "Бесплатно", "Free entry", "Vstup zdarma")
    fun priceTbd(lang: AppLanguage) = t(lang, "Цена уточняется", "Price TBD", "Cena sa upresňuje")
    fun openNow(lang: AppLanguage) = t(lang, "Сейчас открыто", "Open now", "Teraz otvorené")
    fun closedNow(lang: AppLanguage) = t(lang, "Сейчас закрыто", "Closed now", "Teraz zatvorené")
    fun updatedOn(lang: AppLanguage, date: String) = t(
        lang,
        "Обновлено: $date",
        "Updated: $date",
        "Aktualizované: $date"
    )

    fun pricesTitle(lang: AppLanguage) = t(lang, "Цены и билеты", "Prices & Tickets", "Ceny a vstupenky")
    fun adultTicket(lang: AppLanguage) = t(lang, "Взрослый", "Adult", "Dospelý")
    fun childTicket(lang: AppLanguage) = t(lang, "Детский", "Child", "Dieťa")
    fun familyTicket(lang: AppLanguage) = t(lang, "Семейный", "Family", "Rodinný")
    fun studentTicket(lang: AppLanguage) = t(lang, "Студенческий", "Student", "Študent")
    fun parking(lang: AppLanguage) = t(lang, "Парковка", "Parking", "Parkovanie")
    fun cableCar(lang: AppLanguage) = t(lang, "Канатная дорога", "Cable car", "Lanovka")
    fun rentalOrTour(lang: AppLanguage) = t(lang, "Экскурсия / прокат", "Tour / Rental", "Prehliadka / požičovňa")
    fun priceRange(lang: AppLanguage) = t(lang, "Диапазон цен", "Price range", "Cenové rozpätie")

    fun hoursTitle(lang: AppLanguage) = t(lang, "Часы работы и сезонность", "Hours & Seasonality", "Otváracie hodiny a sezónnosť")
    fun aboutTitle(lang: AppLanguage) = t(lang, "О месте", "About", "O mieste")
    fun practicalTitle(lang: AppLanguage) = t(lang, "Практическая информация", "Practical Info", "Praktické informácie")
    fun trailTitle(lang: AppLanguage) = t(lang, "Параметры маршрута", "Trail & Mountain Stats", "Parametre trasy")
    fun contactsTitle(lang: AppLanguage) = t(lang, "Контакты и бронирование", "Contacts & Booking", "Kontakty a rezervácia")
    fun reviewsTitle(lang: AppLanguage) = t(lang, "Отзывы гостей", "Top Reviews", "Najlepšie recenzie")
    fun nearbyTitle(lang: AppLanguage) = t(lang, "Рядом интересное", "Nearby Highlights", "Zaujímavé v okolí")

    fun routeAction(lang: AppLanguage) = t(lang, "Маршрут", "Navigate", "Navigovať")
    fun favoriteAction(lang: AppLanguage) = t(lang, "Избранное", "Save", "Uložiť")
    fun inFavorites(lang: AppLanguage) = t(lang, "В избранном", "Saved", "Uložené")
    fun addToPlan(lang: AppLanguage) = t(lang, "В план", "Add to Trip", "Do plánu")
    fun inPlan(lang: AppLanguage) = t(lang, "В плане", "In Trip", "V pláne")
    fun shareAction(lang: AppLanguage) = t(lang, "Поделиться", "Share", "Zdieľať")
    fun openInGoogleMaps(lang: AppLanguage) = t(lang, "Google Maps", "Google Maps", "Google Maps")

    fun howToGet(lang: AppLanguage) = t(lang, "Как добраться", "Getting there", "Ako sa dostať")
    fun strollerLabel(lang: AppLanguage) = t(lang, "С коляской", "Stroller OK", "S kočíkom")
    fun dogLabel(lang: AppLanguage) = t(lang, "С собакой", "Dogs OK", "So psom")
    fun bestTimeLabel(lang: AppLanguage) = t(lang, "Лучшее время", "Best time", "Najlepší čas")
    fun visitDurationLabel(lang: AppLanguage) = t(lang, "Время визита", "Visit time", "Čas návštevy")
    fun yes(lang: AppLanguage) = t(lang, "Да", "Yes", "Áno")
    fun no(lang: AppLanguage) = t(lang, "Нет", "No", "Nie")

    fun trailLength(lang: AppLanguage) = t(lang, "Длина", "Distance", "Dĺžka")
    fun trailElevation(lang: AppLanguage) = t(lang, "Набор высоты", "Elevation", "Prevýšenie")
    fun trailDuration(lang: AppLanguage) = t(lang, "Время в пути", "Duration", "Trvanie")
    fun trailDifficulty(lang: AppLanguage) = t(lang, "Сложность", "Difficulty", "Náročnosť")
    fun exportGpx(lang: AppLanguage) = t(lang, "Экспорт GPX", "Export GPX", "Exportovať GPX")

    fun tripPlannerTitle(lang: AppLanguage) = t(lang, "Планировщик поездки", "Trip Planner", "Plánovač cesty")
    fun optimizeOrder(lang: AppLanguage) = t(lang, "Оптимизировать маршрут", "Optimize Route", "Optimalizovať trasu")
    fun openMultiStopMaps(lang: AppLanguage) = t(lang, "Открыть в Google Maps", "Open Route in Google Maps", "Otvoriť trasu v Google Maps")
    fun exportPdf(lang: AppLanguage) = t(lang, "Экспорт PDF", "Export PDF", "Exportovať PDF")
    fun exportKml(lang: AppLanguage) = t(lang, "Экспорт KML", "Export KML", "Exportovať KML")
    fun importKmlCsv(lang: AppLanguage) = t(lang, "Импорт KML / CSV", "Import KML / CSV", "Importovať KML / CSV")

    fun signInTitle(lang: AppLanguage) = t(
        lang,
        "Путеводитель по Словакии",
        "Slovakia Travel Atlas",
        "Sprievodca po Slovensku"
    )
    fun signInSubtitle(lang: AppLanguage) = t(
        lang,
        "Интерактивная карта замков, гор, пещер, термальных курортов и планировщик маршрутов с облачной синхронизацией Google.",
        "Interactive map of castles, High Tatras peaks, caves, thermal spas, and a cloud-synced multi-day trip planner.",
        "Interaktívna mapa hradov, Tatier, jaskýň, termálov a plánovač ciest s cloudovou synchronizáciou Google."
    )
    fun signInWithGoogle(lang: AppLanguage) = t(
        lang,
        "Войти через Google",
        "Sign in with Google",
        "Prihlásiť sa cez Google"
    )
}
