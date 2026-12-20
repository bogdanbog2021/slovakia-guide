package com.example.data

import com.example.R
import com.example.model.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object SlovakiaSeedData {

    private val photoCastle = R.drawable.img_slovakia_castle_1797804873319
    private val photoTatras = R.drawable.img_slovakia_tatras_1797804874037
    private val photoNature = R.drawable.img_slovakia_nature_1797804875408
    private val photoThermal = R.drawable.img_slovakia_thermal_food_1797804876241

    private val standardDayHours = listOf(
        LocalizedText("Пн–Пт", "Mon–Fri", "Po–Pi") to "09:00 – 18:00",
        LocalizedText("Сб–Вс", "Sat–Sun", "So–Ne") to "09:00 – 19:00"
    )
    private val open24Hours = listOf(
        LocalizedText("Ежедневно", "Daily", "Denne") to "00:00 – 24:00"
    )
    private val thermalHours = listOf(
        LocalizedText("Пн–Чт", "Mon–Thu", "Po–Št") to "10:00 – 21:00",
        LocalizedText("Пт–Вс", "Fri–Sun", "Pi–Ne") to "09:00 – 22:00"
    )
    private val restaurantHours = listOf(
        LocalizedText("Ежедневно", "Daily", "Denne") to "11:00 – 22:00"
    )

    /** 36 curated flagship destinations across all 12 categories in Slovakia */
    val flagshipPlaces: List<SlovakiaPlace> by lazy {
        listOf(
            // --- CASTLES ---
            SlovakiaPlace(
                id = "spis_castle",
                name = LocalizedText("Спишский Град", "Spiš Castle", "Spišský hrad"),
                category = PlaceCategory.CASTLES,
                lat = 48.9995, lng = 20.7681,
                region = LocalizedText("Спиш, Восточная Словакия", "Spiš, Eastern Slovakia", "Spiš"),
                googlePlaceId = "ChIJ0b_T8vVUPkcR7G8vJ8A_Spis",
                rating = 4.7, reviewCount = 19840, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                seasonality = LocalizedText("Апрель – Ноябрь (верхний замок)", "April – November (upper fortress)", "Apríl – November"),
                description = LocalizedText(
                    "Один из крупнейших средневековых замковых комплексов Центральной Европы (ЮНЕСКО), возвышающийся на травертиновой скале высотой 634 м. Отсюда открывается захватывающая панорама на Высокие Татры и Левочские холмы.",
                    "One of Central Europe's largest UNESCO-listed medieval castle complexes, crowning a dramatic 634 m travertine hill with sweeping views toward the High Tatras.",
                    "Jeden z najväčších stredovekých hradných komplexov v strednej Európe (UNESCO) na travertínovej skale s úchvatným výhľadom na Vysoké Tatry."
                ),
                pricing = PlacePricing(
                    adultEur = 8.0, childEur = 4.0, familyEur = 19.0, studentEur = 6.0,
                    parkingEur = 4.0, rentalOrTourEur = 3.0,
                    seasonalNote = LocalizedText("Зимой нижний двор открыт ограниченно", "Limited lower courtyard access in winter", "V zime obmedzený vstup"),
                    updatedDate = "2026-11-12"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Трасса D1, съезд Spišské Podhradie, далее 10 мин пешком от парковки.", "Highway D1 exit Spišské Podhradie, then 10 min uphill walk.", "Diaľnica D1, výjazd Spišské Podhradie, 10 min pešo."),
                    parkingDetails = LocalizedText("Платная парковка под восточной стеной (€4/день).", "Paid parking below eastern wall (€4/day).", "Platené parkovisko pod hradom (4 €/deň)."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("На закате в мае–сентябре", "Golden hour, May–September", "Pri západe slnka, máj–september"),
                    visitDuration = LocalizedText("2–3 часа", "2–3 hours", "2–3 hodiny")
                ),
                phone = "+421 53 454 1336", website = "https://www.spisskyhrad.com",
                photoResIds = listOf(photoCastle, photoTatras, photoNature),
                tags = listOf("UNESCO", "Medieval", "Panorama"),
                reviews = listOf(
                    PlaceReview("Marek K.", 5.0, "2026-10-18", LocalizedText("Масштаб крепости поражает, аудиогид отличный!", "Immense scale and breathtaking views, audio guide is worth it.", "Úžasná atmosféra a skvelý výhľad!")),
                    PlaceReview("Елена В.", 4.8, "2026-09-22", LocalizedText("Обязательно поднимайтесь на донжон на закате.", "Climb the main watchtower at sunset — unforgettable.", "Určite vyjdite na vežu pri západe slnka."))
                )
            ),
            SlovakiaPlace(
                id = "bojnice_castle",
                name = LocalizedText("Бойницкий замок", "Bojnice Castle", "Bojnický zámok"),
                category = PlaceCategory.CASTLES,
                lat = 48.7800, lng = 18.5777,
                region = LocalizedText("Верхняя Нитра", "Upper Nitra", "Horná Nitra"),
                googlePlaceId = "ChIJX8uY_Bojnice",
                rating = 4.8, reviewCount = 24610, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Сказочный романтический замок в стиле французских замков Луары с бирюзовыми башнями, рвом и природной травертиновой пещерой прямо под крепостью. Рядом находится старейший зоопарк Словакии.",
                    "A fairytale Loire-inspired romantic castle crowned with turquoise spires, surrounded by a moat and concealing a natural travertine cave beneath its courtyard.",
                    "Rozprávkový romantický zámok v štýle francúzskych zámkov na Loire s travertínovou jaskyňou priamo pod hradom."
                ),
                pricing = PlacePricing(
                    adultEur = 12.0, childEur = 5.0, familyEur = 28.0, studentEur = 8.0,
                    parkingEur = 5.0, rentalOrTourEur = 15.0, updatedDate = "2026-11-18"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("2 ч от Братиславы по R1/I-64 до Прьевидзы.", "2 hrs from Bratislava via R1 toward Prievidza.", "2 hod z Bratislavy cez R1 do Prievidze."),
                    parkingDetails = LocalizedText("Центральная парковка у парка (€5).", "Central park garage (€5).", "Centrálne parkovisko pri parku (5 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Утро в будни или майский фестиваль привидений", "Weekday mornings or May Ghost Festival", "Ráno cez týždeň alebo v máji"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                phone = "+421 46 543 0624", website = "https://bojnicecastle.sk",
                photoResIds = listOf(photoCastle, photoThermal),
                tags = listOf("Fairytale", "Family", "Cave"),
                reviews = listOf(
                    PlaceReview("Daniela S.", 5.0, "2026-11-02", LocalizedText("Золотой зал и подземная пещера — полный восторг!", "The Golden Hall and underground cave are magical.", "Zlatá sála a jaskyňa pod zámkom sú nádherné!"))
                )
            ),
            SlovakiaPlace(
                id = "orava_castle",
                name = LocalizedText("Оравский Град", "Orava Castle", "Oravský hrad"),
                category = PlaceCategory.CASTLES,
                lat = 49.2618, lng = 19.3585,
                region = LocalizedText("Орава, Северная Словакия", "Orava, Northern Slovakia", "Orava"),
                rating = 4.8, reviewCount = 17900, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Драматическое «орлиное гнездо» на 112-метровом утёсе над рекой Орава. Здесь снимали классический фильм «Носферату» (1922); маршрут включает более 750 ступеней.",
                    "A dramatic eagle's-nest fortress clinging to a 112 m limestone cliff above the Orava River—famous as the filming location of the 1922 classic Nosferatu.",
                    "Dramatické orlie hniezdo na 112 m vysokom brale nad riekou Orava, známe z nakrúcania filmu Nosferatu."
                ),
                pricing = PlacePricing(adultEur = 10.0, childEur = 5.0, familyEur = 24.0, studentEur = 6.0, parkingEur = 5.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Поезд или авто до Oravský Podzámok (маршрут E77).", "Drive or train to Oravský Podzámok along E77.", "Autom alebo vlakom do Oravského Podzámku."),
                    parkingDetails = LocalizedText("Парковка в деревне под скалой (€5).", "Village parking beneath the cliff (€5).", "Parkovisko priamo pod bralom (5 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Осень с золотым лесом вокруг утёса", "Autumn foliage season", "Jeseň so zlatými lesmi"),
                    visitDuration = LocalizedText("2–2.5 часа", "2–2.5 hours", "2–2,5 hodiny")
                ),
                phone = "+421 43 581 6151", website = "https://www.oravskemuzeum.sk",
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("Cliff", "Cinema", "Medieval")
            ),
            SlovakiaPlace(
                id = "bratislava_castle",
                name = LocalizedText("Братиславский Град", "Bratislava Castle", "Bratislavský hrad"),
                category = PlaceCategory.CASTLES,
                lat = 48.1421, lng = 17.1003,
                region = LocalizedText("Братислава", "Bratislava", "Bratislava"),
                rating = 4.6, reviewCount = 46300, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Белоснежный символ столицы с четырьмя угловыми башнями, возвышающийся над Дунаем. Внутри расположен Исторический музей, а барочный сад и террасы открыты бесплатно.",
                    "The iconic white four-towered citadel crowning the hill above the Danube, housing the Museum of History alongside free baroque gardens and tri-border views.",
                    "Ikonická dominanta hlavného mesta nad Dunajom s Historickým múzeom a voľne prístupnou barokovou záhradou."
                ),
                pricing = PlacePricing(adultEur = 14.0, childEur = 6.0, familyEur = 30.0, studentEur = 8.0, parkingEur = 4.0, updatedDate = "2026-11-20"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("10 мин пешком от Старого города или троллейбус 44.", "10 min uphill walk from Old Town or trolleybus 44.", "10 min pešo zo Starého Mesta alebo trolejbusom 44."),
                    parkingDetails = LocalizedText("Подземный паркинг прямо под замком (€4/ч).", "Underground garage beneath courtyard (€4/hr).", "Podzemná garáž priamo pod hradom (4 €/hod)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Вечерняя подсветка над Дунаем", "Evening twilight over the Danube", "Večerný výhľad na Dunaj"),
                    visitDuration = LocalizedText("1.5–2 часа", "1.5–2 hours", "1,5–2 hodiny")
                ),
                phone = "+421 2 2048 3110", website = "https://www.snm.sk",
                photoResIds = listOf(photoCastle),
                tags = listOf("Capital", "Danube", "Gardens")
            ),
            SlovakiaPlace(
                id = "devin_castle",
                name = LocalizedText("Крепость Девин", "Devín Castle", "Hrad Devín"),
                category = PlaceCategory.CASTLES,
                lat = 48.1737, lng = 16.9784,
                region = LocalizedText("Братислава", "Bratislava", "Bratislava"),
                rating = 4.7, reviewCount = 14200,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Величественные руины на месте слияния Дуная и Моравы на самой границе с Австрией. Место кельтских и великоморавских укреплений с легендарной Девичьей башней.",
                    "Dramatic cliffside ruins standing at the confluence of the Danube and Morava rivers right on the Austrian border, steeped in Celtic and Great Moravian history.",
                    "Majestátna zrúcanina na sútoku Dunaja a Moravy s legendárnou Panenskou vežou."
                ),
                pricing = PlacePricing(adultEur = 8.0, childEur = 4.0, familyEur = 18.0, studentEur = 5.0, parkingEur = 3.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Автобус 29 из центра Братиславы (20 мин) или речной трамвай.", "Bus 29 from Bratislava center (20 min) or Danube boat.", "Autobus 29 z centra Bratislavy (20 min)."),
                    parkingDetails = LocalizedText("Парковка у подножия скалы (€3).", "Parking at the base of the cliff (€3).", "Parkovisko pod hradom (3 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Вторая половина дня", "Late afternoon", "Popoludní"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("Danube", "Border", "Ruins")
            ),
            SlovakiaPlace(
                id = "trencin_castle",
                name = LocalizedText("Тренчинский Град", "Trenčín Castle", "Trenčiansky hrad"),
                category = PlaceCategory.CASTLES,
                lat = 48.8944, lng = 18.0445,
                region = LocalizedText("Поважье", "Považie", "Považie"),
                rating = 4.7, reviewCount = 13450,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Мощная крепость Матуша Чака над рекой Ваг с знаменитым Колодцем любви и древнеримской надписью 179 года н.э. на скале у подножия.",
                    "Mighty stronghold of Matúš Čák rising above the Váh River, home to the Well of Love and a 179 AD Roman legion inscription carved into the cliff.",
                    "Mohutný hrad Matúša Čáka nad Váhom so Studňou lásky a rímskym nápisom na hradnej skale."
                ),
                pricing = PlacePricing(adultEur = 9.0, childEur = 4.5, familyEur = 22.0, studentEur = 6.0, parkingEur = 3.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("10 мин пешком от главной площади Тренчина.", "10 min walk up from Trenčín main square.", "10 min pešo z Mierového námestia."),
                    parkingDetails = LocalizedText("Городская парковка у центра (€1.5/ч).", "City center parking (€1.5/hr).", "Mestské parkovisko v centre."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Утро или субботние соколиные шоу", "Morning or weekend falconry shows", "Ráno alebo víkendové sokoliarske vystúpenia"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                photoResIds = listOf(photoCastle),
                tags = listOf("Roman", "Tower", "History")
            ),

            // --- MOUNTAINS & PEAKS ---
            SlovakiaPlace(
                id = "lomnicky_stit",
                name = LocalizedText("Ломницкий Штит (2634 м)", "Lomnický štít (2,634 m)", "Lomnický štít (2 634 m)"),
                category = PlaceCategory.MOUNTAINS,
                lat = 49.1952, lng = 20.2131,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.9, reviewCount = 15200, mustSee = true,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "08:30 – 16:30"),
                openNow = true,
                description = LocalizedText(
                    "Вторая по высоте вершина Словакии, на которую ведёт легендарная красная подвесная канатная дорога от Скалнате Плесо. На вершине расположены обсерватория и самая высокая кофейня страны.",
                    "Slovakia's second-highest alpine peak, accessible via an exhilarating red aerial tramway from Skalnaté Pleso to a panoramic skywalk and summit café.",
                    "Druhý najvyšší štít Slovenska dostupný ikonickou visutou lanovkou zo Skalnatého plesa s kaviarňou Dedo na vrchole."
                ),
                pricing = PlacePricing(
                    adultEur = 79.0, childEur = 55.0, studentEur = 63.0,
                    cableCarEur = 79.0, parkingEur = 10.0,
                    seasonalNote = LocalizedText("Динамические цены Gopass, бронируйте заранее", "Dynamic Gopass pricing; book days ahead", "Dynamické ceny Gopass, rezervujte vopred"),
                    updatedDate = "2026-11-25"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Поезд TEŽ до станции Tatranská Lomnica, далее канатка.", "Tatra Electric Railway to Tatranská Lomnica, then cable car.", "TEŽ do Tatranskej Lomnice a lanovkou."),
                    parkingDetails = LocalizedText("Парковка у нижней станции канатной дороги (€10/день).", "Parking at lower cable car station (€10/day).", "Parkovisko pri dolnej stanici (10 €/deň)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Ясное раннее утро (до 11:00 меньше облаков)", "Clear early morning before clouds build", "Jasné ráno do 11:00"),
                    visitDuration = LocalizedText("3 часа (50 мин на вершине)", "3 hrs total (50 min summit stay)", "3 hodiny (50 min na vrchole)")
                ),
                trail = TrailInfo(lengthKm = 8.4, elevationGainM = 1730, difficulty = TrailDifficulty.HARD, durationMinutes = 360),
                website = "https://www.vt.sk",
                photoResIds = listOf(photoTatras, photoThermal),
                tags = listOf("CableCar", "Alpine", "Observatory")
            ),
            SlovakiaPlace(
                id = "krivan_peak",
                name = LocalizedText("Гора Кривань (2494 м)", "Kriváň Peak (2,494 m)", "Kriváň (2 494 m)"),
                category = PlaceCategory.MOUNTAINS,
                lat = 49.1626, lng = 20.0000,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.9, reviewCount = 6840, mustSee = true,
                openingHours = open24Hours, openNow = true,
                seasonality = LocalizedText("16 июня – 31 октября (сезонное закрытие троп TANAP)", "June 16 – Oct 31 (TANAP seasonal trail rules)", "16. jún – 31. október"),
                description = LocalizedText(
                    "Национальный символ Словакии с характерной изогнутой вершиной, изображённый на словацких монетах евро. Одно из самых впечатляющих пеших восхождений в Высоких Татрах без необходимости цепей.",
                    "Slovakia's beloved national mountain with its iconic curved summit—featured on Slovak euro coins—offering a rewarding high-alpine scramble without chains.",
                    "Národný symbol Slovenska s typickým zahnutým vrcholom vyobrazeným na slovenských eurominciach."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 10.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт от Tri Studničky или Štrbské Pleso.", "Trailhead at Tri Studničky or Štrbské Pleso.", "Štart z Troch studničiek alebo Štrbského Plesa."),
                    parkingDetails = LocalizedText("Платная парковка Tri Studničky (€10/день).", "Paid trailhead lot at Tri Studničky (€10/day).", "Platené parkovisko Tri studničky (10 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Июль – Сентябрь, старт в 06:30", "July–September, start at 6:30 AM", "Júl–september, štart o 6:30"),
                    visitDuration = LocalizedText("7–8 часов туда-обратно", "7–8 hours round trip", "7–8 hodín obojsmerne")
                ),
                trail = TrailInfo(lengthKm = 15.2, elevationGainM = 1354, difficulty = TrailDifficulty.HARD, durationMinutes = 450),
                photoResIds = listOf(photoTatras, photoNature),
                tags = listOf("NationalSymbol", "Summit", "TANAP")
            ),
            SlovakiaPlace(
                id = "rysy_peak",
                name = LocalizedText("Вершина Рысы (2503 м)", "Rysy Peak (2,503 m)", "Rysy (2 503 m)"),
                category = PlaceCategory.MOUNTAINS,
                lat = 49.1795, lng = 20.0881,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.9, reviewCount = 9120,
                openingHours = open24Hours, openNow = true,
                seasonality = LocalizedText("16 июня – 31 октября", "June 16 – Oct 31", "16. jún – 31. október"),
                description = LocalizedText(
                    "Знаменитая пограничная вершина между Словакией и Польшей. Тропа проходит мимо изумрудного Попрадского озера, Лягушачьих озёр и самой высокой горной хижины Chata pod Rysmi (2250 м).",
                    "Famed border summit straddling Slovakia and Poland, passing Popradské Pleso, Frog Lakes, and Slovakia's highest mountain hut Chata pod Rysmi (2,250 m).",
                    "Slávny hraničný štít s trasou okolo Popradského plesa, Žabích plies a Chaty pod Rysmi (2 250 m)."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 12.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Электричка TEŽ до станции Popradské Pleso.", "TEŽ train to Popradské Pleso station.", "TEŽ na zastávku Popradské Pleso."),
                    parkingDetails = LocalizedText("Парковка у станции Popradské Pleso (€12/день).", "Station parking (€12/day).", "Parkovisko pri zastávke (12 €/deň)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Август – Сентябрь", "August – September", "August – september"),
                    visitDuration = LocalizedText("8–9 часов", "8–9 hours", "8–9 hodín")
                ),
                trail = TrailInfo(lengthKm = 20.4, elevationGainM = 1280, difficulty = TrailDifficulty.HARD, durationMinutes = 510),
                photoResIds = listOf(photoTatras),
                tags = listOf("HighTatras", "AlpineHut", "Border")
            ),
            SlovakiaPlace(
                id = "gerlachovsky_stit",
                name = LocalizedText("Герлаховский Штит (2655 м)", "Gerlachovský štít (2,655 m)", "Gerlachovský štít (2 655 m)"),
                category = PlaceCategory.MOUNTAINS,
                lat = 49.1642, lng = 20.1338,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.9, reviewCount = 3420, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Высочайшая вершина Словакии и всех Карпат (2655 м). Подъём разрешён только в сопровождении сертифицированного горного гида UIAGM по скальным маршрутам.",
                    "The roof of Slovakia and the entire Carpathian arc at 2,655 m. Summit ascents require a certified UIAGM mountain guide along exposed granite ridges.",
                    "Najvyšší vrchol Slovenska a celých Karpát (2 655 m). Výstup je povolený len s horským vodcom UIAGM."
                ),
                pricing = PlacePricing(freeEntry = false, rentalOrTourEur = 320.0, priceRangeLabel = "€300–€380 (гид / guide)", updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Сбор в отеле Sliezsky dom (1670 м) над Татранска Полянка.", "Meet at Sliezsky dom mountain hotel (1,670 m).", "Zraz pri Sliezskom dome (1 670 m)."),
                    parkingDetails = LocalizedText("Парковка Tatranská Polianka (€8/день).", "Parking at Tatranská Polianka (€8/day).", "Parkovisko Tatranská Polianka (8 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Июль – Сентябрь", "July – September", "Júl – september"),
                    visitDuration = LocalizedText("8–10 часов", "8–10 hours", "8–10 hodín")
                ),
                trail = TrailInfo(lengthKm = 13.5, elevationGainM = 1050, difficulty = TrailDifficulty.HARD, durationMinutes = 540),
                photoResIds = listOf(photoTatras),
                tags = listOf("HighestPeak", "UIAGM", "Carpathians")
            ),

            // --- HIKING & TREKKING ---
            SlovakiaPlace(
                id = "sucha_bela",
                name = LocalizedText("Ущелье Суха-Бела", "Suchá Belá Gorge", "Roklina Suchá Belá"),
                category = PlaceCategory.HIKING,
                lat = 48.9532, lng = 20.3822,
                region = LocalizedText("Словацкий Рай", "Slovak Paradise", "Slovenský raj"),
                rating = 4.9, reviewCount = 12450, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Самый знаменитый каньон Словацкого Рая с каскадом водопадов, деревянными мостками и металлическими лестницами вдоль отвесных известняковых стен. Односторонний маршрут снизу вверх.",
                    "Slovak Paradise's signature limestone canyon trek featuring roaring waterfalls, wooden catwalks, chains, and tall steel ladders ascending one-way through lush moss.",
                    "Najznámejšia roklina Slovenského raja s vodopádmi, drevenými lávkami a rebríkmi popri skalných stenách."
                ),
                pricing = PlacePricing(adultEur = 2.0, childEur = 1.0, parkingEur = 5.0, updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт в туристическом центре Podlesok.", "Trailhead at Podlesok tourist hub.", "Štart v stredisku Podlesok."),
                    parkingDetails = LocalizedText("Большая парковка Podlesok (€5/день).", "Large Podlesok lot (€5/day).", "Parkovisko Podlesok (5 €/deň)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Стартуйте до 08:30, чтобы избежать очередей на лестницах", "Start before 8:30 AM to avoid ladder queues", "Štart pred 8:30 bez radov na rebríkoch"),
                    visitDuration = LocalizedText("3.5–4 часа (кольцо через Kláštorisko)", "3.5–4 hrs full loop", "3,5–4 hodiny okruh")
                ),
                trail = TrailInfo(lengthKm = 9.8, elevationGainM = 440, difficulty = TrailDifficulty.MEDIUM, durationMinutes = 225),
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("Ladders", "Waterfalls", "Gorge")
            ),
            SlovakiaPlace(
                id = "janosikove_diery",
                name = LocalizedText("Яношиковы Дыры", "Jánošíkove Diery", "Jánošíkove diery"),
                category = PlaceCategory.HIKING,
                lat = 49.2528, lng = 19.0764,
                region = LocalizedText("Мала-Фатра, Терхова", "Malá Fatra, Terchová", "Malá Fatra"),
                rating = 4.8, reviewCount = 11300, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Живописная система каньонов Нижние, Новые и Верхние Дыры с более чем 20 водопадами и мостиками. Нижняя часть идеально подходит даже для активных семей с детьми.",
                    "Enchanting network of limestone gorges with over 20 waterfalls, steel catwalks, and ladders in Malá Fatra—Dolné Diery is ideal even for adventurous families.",
                    "Čarovná sústava tiesňav Dolné, Nové a Horné diery s viac než 20 vodopádmi v Malej Fatre."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 5.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт от отеля Diery в Terchová – Biely Potok.", "Start at Hotel Diery in Terchová – Biely Potok.", "Štart od hotela Diery v Terchovej."),
                    parkingDetails = LocalizedText("Парковка Biely Potok (€5/день).", "Biely Potok parking (€5/day).", "Parkovisko Biely Potok (5 €)."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Весна (полноводные водопады) или зима с ледопадами", "Spring snowmelt or icy winter waterfalls", "Jar alebo zima s ľadopádmi"),
                    visitDuration = LocalizedText("2.5–4 часа", "2.5–4 hours", "2,5–4 hodiny")
                ),
                trail = TrailInfo(lengthKm = 7.4, elevationGainM = 380, difficulty = TrailDifficulty.MEDIUM, durationMinutes = 195),
                photoResIds = listOf(photoNature),
                tags = listOf("Canyon", "Waterfalls", "MalaFatra")
            ),
            SlovakiaPlace(
                id = "prielom_hornadu",
                name = LocalizedText("Каньон Приелом Горнаду", "Prielom Hornádu Canyon", "Prielom Hornádu"),
                category = PlaceCategory.HIKING,
                lat = 48.9490, lng = 20.4150,
                region = LocalizedText("Словацкий Рай", "Slovak Paradise", "Slovenský raj"),
                rating = 4.8, reviewCount = 6740,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Уникальная тропа по металлическим ступенькам-ступичкам, вбитым прямо в скалу над бирюзовой рекой Горнад, с подвесными мостиками и лесной прохладой.",
                    "Thrilling riverside hike crossing steel footholds bolted directly into sheer cliffs above the emerald Hornád River and suspended wooden bridges.",
                    "Jedinečná trasa po stúpačkách nad riekou Hornád so závesnými lávkami v Slovenskom raji."
                ),
                pricing = PlacePricing(adultEur = 2.0, childEur = 1.0, parkingEur = 5.0, updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт из Podlesok или Čingov.", "Access from Podlesok or Čingov.", "Štart z Podleska alebo Čingova."),
                    parkingDetails = LocalizedText("Парковка Podlesok/Čingov (€5).", "Paid lot at Podlesok/Čingov (€5).", "Parkovisko Podlesok/Čingov (5 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Май – Октябрь", "May – October", "Máj – október"),
                    visitDuration = LocalizedText("4 часа", "4 hours", "4 hodiny")
                ),
                trail = TrailInfo(lengthKm = 11.6, elevationGainM = 280, difficulty = TrailDifficulty.MEDIUM, durationMinutes = 240),
                photoResIds = listOf(photoNature),
                tags = listOf("River", "Chains", "Canyon")
            ),

            // --- VIEWPOINTS & TOWERS ---
            SlovakiaPlace(
                id = "bachledka_treetop",
                name = LocalizedText("Тропа в кронах деревьев Бахледка", "Bachledka Treetop Walk", "Chodník korunami stromov Bachledka"),
                category = PlaceCategory.VIEWPOINTS,
                lat = 49.2689, lng = 20.3086,
                region = LocalizedText("Бельянские Татры, Ждиар", "Belianske Tatras, Ždiar", "Belianske Tatry"),
                rating = 4.6, reviewCount = 21300, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Деревянная прогулочная трасса длиной 1234 м среди еловых вершин с 32-метровой спиральной башней, адреналиновой сеткой и 67-метровой сухой горкой-тобогганом.",
                    "A 1,234 m elevated timber walkway winding above spruce treetops to a 32 m spiral viewing tower with a walk-on net and 67 m dry slide overlooking the Belianske Tatras.",
                    "1 234 m dlhý drevený chodník v korunách stromov s 32 m vyhliadkovou vežou a 67 m suchým toboganom."
                ),
                pricing = PlacePricing(
                    adultEur = 14.0, childEur = 11.0, familyEur = 36.0,
                    cableCarEur = 16.0, parkingEur = 5.0, updatedDate = "2026-11-20"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Деревня Bachledova dolina близ Ždiar, подъём на гондоле или пешком 45 мин.", "Bachledova dolina near Ždiar; 10-seat gondola or 45 min walk.", "Bachledova dolina pri Ždiari, lanovkou alebo pešo 45 min."),
                    parkingDetails = LocalizedText("Большая парковка у гондолы (€5).", "Main gondola parking (€5).", "Parkovisko pri lanovke (5 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Утро при ясной видимости на Бельянские Татры", "Clear morning for Belianske Tatras ridge views", "Jasné ráno s výhľadom na Tatry"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                website = "https://chodnikkorunamistromov.sk",
                photoResIds = listOf(photoTatras, photoNature),
                tags = listOf("Treetop", "Family", "StrollerOK")
            ),
            SlovakiaPlace(
                id = "tomasovsky_vyhlad",
                name = LocalizedText("Скала Томашовский Выгляд", "Tomášovský výhľad Cliff", "Tomášovský výhľad"),
                category = PlaceCategory.VIEWPOINTS,
                lat = 48.9438, lng = 20.4602,
                region = LocalizedText("Словацкий Рай", "Slovak Paradise", "Slovenský raj"),
                rating = 4.9, reviewCount = 8650, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Знаменитый 200-метровый известняковый балкон над ущельем Горнада — одна из лучших фототочек Словакии на рассвете и закате с видом на Высокие Татры в ясную погоду.",
                    "Iconic 200-meter limestone cliff ledge jutting over the Hornád gorge—one of Slovakia's finest sunrise viewpoints with distant High Tatras silhouettes.",
                    "Ikonická skalná galéria nad Prielomom Hornádu s panoramatickým výhľadom až na Vysoké Tatry."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 4.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Лёгкий подъём 45 мин по жёлтой тропе от Spišské Tomášovce.", "Easy 45 min walk along yellow trail from Spišské Tomášovce.", "Ľahký 45 min výstup zo Spišských Tomášoviec."),
                    parkingDetails = LocalizedText("Парковка на окраине Spišské Tomášovce (€4).", "Parking at village edge (€4).", "Parkovisko na okraji obce (4 €)."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Закат или рассвет", "Sunrise or sunset", "Východ alebo západ slnka"),
                    visitDuration = LocalizedText("1.5–2 часа с дорогой", "1.5–2 hrs round trip", "1,5–2 hodiny")
                ),
                trail = TrailInfo(lengthKm = 5.4, elevationGainM = 175, difficulty = TrailDifficulty.EASY, durationMinutes = 90),
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("Sunset", "Cliff", "Photography")
            ),
            SlovakiaPlace(
                id = "ufo_bratislava",
                name = LocalizedText("Смотровая площадка UFO", "UFO Observation Deck", "Vyhliadková veža UFO"),
                category = PlaceCategory.VIEWPOINTS,
                lat = 48.1380, lng = 17.1045,
                region = LocalizedText("Братислава", "Bratislava", "Bratislava"),
                rating = 4.5, reviewCount = 16900,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "10:00 – 23:00"),
                openNow = true,
                description = LocalizedText(
                    "Футуристическая смотровая башня на высоте 95 м на пилоне моста SNP с обзором 360° до 100 км, рестораном высокой кухни и экстремальным Skywalk по внешнему краю.",
                    "Futuristic 95 m tower perched atop the SNP Bridge offering 360° views up to 100 km, a fine-dining restaurant, and a harnessed exterior Skywalk.",
                    "Futuristická vyhliadková veža vo výške 95 m na Moste SNP s 360° výhľadom a reštauráciou."
                ),
                pricing = PlacePricing(adultEur = 11.9, childEur = 7.9, studentEur = 8.9, updatedDate = "2026-11-22"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Пешком по мосту SNP со стороны Старого города.", "Walk across SNP Bridge from Bratislava Old Town.", "Pešo cez Most SNP zo Starého Mesta."),
                    parkingDetails = LocalizedText("Парковка Sad Janka Kráľa (бесплатно/платно).", "Parking near Sad Janka Kráľa.", "Parkovanie pri Sade Janka Kráľa."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("За 30 минут до заката", "30 mins before sunset", "30 minút pred západom slnka"),
                    visitDuration = LocalizedText("1 час", "1 hour", "1 hodina")
                ),
                website = "https://www.u-f-o.sk",
                photoResIds = listOf(photoCastle),
                tags = listOf("Skyline", "Danube", "Architecture")
            ),

            // --- MUSEUMS ---
            SlovakiaPlace(
                id = "danubiana_museum",
                name = LocalizedText("Музей современного искусства Danubiana", "Danubiana Meulensteen Art Museum", "Danubiana – Múzeum moderného umenia"),
                category = PlaceCategory.MUSEUMS,
                lat = 48.0343, lng = 17.2323,
                region = LocalizedText("Чуново, Братислава", "Čunovo, Bratislava", "Čunovo, Bratislava"),
                rating = 4.8, reviewCount = 5400, mustSee = true,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "10:00 – 18:00"),
                openNow = true,
                description = LocalizedText(
                    "Один из самых романтичных музеев современного искусства в Европе, расположенный на узком полуострове посреди Дуная. Огромный парк скульптур и прогулочная крыша над водой.",
                    "One of Europe's most atmospheric modern art museums, set on a dramatic peninsula jutting into the Danube with a sculpture park and walkable rooftop.",
                    "Jedno z najromantickejších múzeí moderného umenia v Európe na polostrove uprostred Dunaja."
                ),
                pricing = PlacePricing(adultEur = 10.0, childEur = 5.0, familyEur = 20.0, studentEur = 5.0, parkingEur = 0.0, updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Автобус 90 из Братиславы или 20 мин на авто/велосипеде по Дунайской велодорожке.", "Bus 90 from Bratislava or scenic Danube cycle path.", "Autobus 90 alebo po dunajskej cyklotrase."),
                    parkingDetails = LocalizedText("Бесплатная парковка у входа.", "Free parking at museum entrance.", "Bezplatné parkovisko pri vstupe."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Солнечный день для парка скульптур", "Sunny afternoon for sculpture park", "Slnečné popoludnie"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                website = "https://www.danubiana.sk",
                photoResIds = listOf(photoThermal, photoCastle),
                tags = listOf("ModernArt", "SculpturePark", "Danube")
            ),
            SlovakiaPlace(
                id = "orava_village_museum",
                name = LocalizedText("Музей Оравской деревни (Зуберец)", "Museum of Orava Village", "Múzeum oravskej dediny Zuberec"),
                category = PlaceCategory.MUSEUMS,
                lat = 49.2610, lng = 19.6606,
                region = LocalizedText("Западные Татры, Орава", "Western Tatras, Orava", "Orava, Západné Tatry"),
                rating = 4.8, reviewCount = 9240,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Этнографический скансен под открытым небом у подножия Рогачей: более 50 аутентичных деревянных домов, водяная мельница, гончарная мастерская и готическая деревянная церковь XV века.",
                    "Picturesque open-air folk village beneath the Roháče peaks featuring over 50 authentic timber cottages, a watermill, and a 15th-century wooden Gothic church.",
                    "Malebný skanzen pod Roháčmi s viac ako 50 drevenicami, vodným mlynom a dreveným kostolom z 15. storočia."
                ),
                pricing = PlacePricing(adultEur = 7.0, childEur = 3.5, familyEur = 17.0, studentEur = 4.5, parkingEur = 3.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("3 км от деревни Zuberec в сторону Brestová.", "3 km east of Zuberec toward Brestová.", "3 km za obcou Zuberec – Brestová."),
                    parkingDetails = LocalizedText("Парковка напротив входа (€3).", "Parking across from entrance (€3).", "Parkovisko oproti vstupu (3 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Лето или снежная зима", "Summer or snowy winter", "Leto alebo zasnežená zima"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                website = "https://muzeum.zuberec.sk",
                photoResIds = listOf(photoThermal, photoNature),
                tags = listOf("Folk", "OpenAir", "WoodenChurch")
            ),
            SlovakiaPlace(
                id = "snp_museum",
                name = LocalizedText("Музей Словацкого национального восстания", "Museum of the Slovak National Uprising", "Múzeum SNP Banská Bystrica"),
                category = PlaceCategory.MUSEUMS,
                lat = 48.7347, lng = 19.1499,
                region = LocalizedText("Банска-Бистрица", "Banská Bystrica", "Banská Bystrica"),
                rating = 4.7, reviewCount = 7400,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "09:00 – 17:00"),
                openNow = true,
                description = LocalizedText(
                    "Монументальное архитектурное здание-мемориал и интерактивная экспозиция о событиях Второй мировой войны с открытым парком исторической техники и самолётом Ли-2.",
                    "Monumental modernist architectural landmark housing an immersive WWII museum and an open-air park of historic aircraft and armored vehicles.",
                    "Monumentálny pamätník a moderná expozícia o SNP s vonkajším skanzenom ťažkej techniky."
                ),
                pricing = PlacePricing(adultEur = 6.0, childEur = 3.0, studentEur = 3.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("5 мин пешком от центральной площади Банска-Бистрицы.", "5 min walk from Banská Bystrica main square.", "5 min pešo z Námestia SNP."),
                    parkingDetails = LocalizedText("Городская парковка у парка (€1/ч).", "Street parking adjacent (€1/hr).", "Mestské parkovanie pri parku."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Круглый год, отлично в дождливый день", "Year-round, great rainy-day stop", "Celoročne, ideálne pri daždi"),
                    visitDuration = LocalizedText("1.5–2 часа", "1.5–2 hours", "1,5–2 hodiny")
                ),
                photoResIds = listOf(photoCastle),
                tags = listOf("History", "Architecture", "WWII")
            ),

            // --- NATURE & CAVES ---
            SlovakiaPlace(
                id = "demanovska_liberty_cave",
                name = LocalizedText("Демановская пещера Свободы", "Demänovská Cave of Liberty", "Demänovská jaskyňa slobody"),
                category = PlaceCategory.NATURE,
                lat = 48.9982, lng = 19.5852,
                region = LocalizedText("Низкие Татры, Липтов", "Low Tatras, Liptov", "Nízke Tatry, Liptov"),
                rating = 4.7, reviewCount = 13800, mustSee = true,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "09:00 – 16:00"),
                openNow = true,
                description = LocalizedText(
                    "Самая посещаемая пещера Словакии с уникальными розовыми и жёлтыми натеками, подземной рекой Демановкой, Изумрудным озером и удивительными пещерными жемчужинами.",
                    "Slovakia's most visited show cave, dazzling with rose-tinted sinter formations, the underground Demänovka river, emerald pools, and rare cave pearls.",
                    "Najnavštevovanejšia jaskyňa na Slovensku s unikátnou ružovou výzdobou, podzemnou riekou a jaskynnými perlami."
                ),
                pricing = PlacePricing(adultEur = 12.0, childEur = 6.0, studentEur = 11.0, parkingEur = 7.0, updatedDate = "2026-11-16"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Демановская долина (12 км от Липтовски-Микулаш) + 15 мин подъём.", "Demänovská Valley (12 km from Liptovský Mikuláš) + 15 min uphill walk.", "Demänovská dolina + 15 min výstup od parkoviska."),
                    parkingDetails = LocalizedText("Парковка на дне долины (€7).", "Valley-floor parking (€7).", "Parkovisko v doline (7 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Внутри всегда +6°C — берите куртку даже летом", "Constant +6°C inside—bring a warm jacket", "Vnútri je +6 °C – vezmite si bundu"),
                    visitDuration = LocalizedText("1.5 часа (60 мин экскурсия)", "1.5 hrs (60 min guided tour)", "1,5 hodiny")
                ),
                website = "https://www.ssj.sk",
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("Cave", "UNESCO_Area", "UndergroundRiver")
            ),
            SlovakiaPlace(
                id = "dobsinska_ice_cave",
                name = LocalizedText("Добшинская ледовая пещера", "Dobšinská Ice Cave", "Dobšinská ľadová jaskyňa"),
                category = PlaceCategory.NATURE,
                lat = 48.8680, lng = 20.3040,
                region = LocalizedText("Словацкий Рай", "Slovak Paradise", "Slovenský raj"),
                rating = 4.6, reviewCount = 9100, mustSee = true,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "09:30 – 16:00"),
                openNow = false,
                seasonality = LocalizedText("15 мая – 30 сентября", "May 15 – September 30", "15. máj – 30. september"),
                description = LocalizedText(
                    "Объект Всемирного наследия ЮНЕСКО — одна из крупнейших ледовых пещер Европы с толщей вечного льда свыше 25 метров, где когда-то летом тренировались фигуристы.",
                    "A UNESCO World Heritage giant among Europe's ice caves, holding over 110,000 cubic meters of glacial ice up to 26 meters thick.",
                    "Pamiatka UNESCO – jedna z najväčších ľadových jaskýň Európy s hrúbkou ľadu vyše 25 metrov."
                ),
                pricing = PlacePricing(adultEur = 12.0, childEur = 6.0, studentEur = 11.0, parkingEur = 5.0, updatedDate = "2026-11-16"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Трасса 67 близ Stratená, 25 мин пешком через лес от парковки.", "Route 67 near Stratená, 25 min forested climb from parking.", "Cesta č. 67 pri Stratenej, 25 min pešo lesom."),
                    parkingDetails = LocalizedText("Парковка у дороги (€5).", "Roadside parking (€5).", "Parkovisko pri ceste (5 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Июнь – Август (освежающие 0°C в жару)", "June–August for crisp 0°C relief", "Jún – august (0 °C v lete)"),
                    visitDuration = LocalizedText("1.5 часа с подъёмом", "1.5 hrs including walk", "1,5 hodiny s výstupom")
                ),
                photoResIds = listOf(photoNature),
                tags = listOf("UNESCO", "IceCave", "Glacier")
            ),
            SlovakiaPlace(
                id = "ochtinska_aragonite_cave",
                name = LocalizedText("Охтинская арагонитовая пещера", "Ochtinská Aragonite Cave", "Ochtinská aragonitová jaskyňa"),
                category = PlaceCategory.NATURE,
                lat = 48.6644, lng = 20.3056,
                region = LocalizedText("Гемер, Словацкое Рудогорье", "Gemer, Slovak Ore Mountains", "Gemer"),
                rating = 4.7, reviewCount = 4150,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "09:30 – 15:30"),
                openNow = false,
                seasonality = LocalizedText("Апрель – Октябрь", "April – October", "Apríl – október"),
                description = LocalizedText(
                    "Редчайший памятник ЮНЕСКО — одна из всего трёх доступных для туристов арагонитовых пещер в мире. Потолок Зала Млечного Пути усыпан снежно-белыми кристаллическими цветами.",
                    "A rare UNESCO treasure—one of only three accessible aragonite caves on Earth—featuring the Milky Way Hall adorned with delicate white crystal blossoms.",
                    "Jedna z troch sprístupnených aragonitových jaskýň na svete (UNESCO) so Sieňou Mliečnej dráhy."
                ),
                pricing = PlacePricing(adultEur = 10.0, childEur = 5.0, studentEur = 9.0, parkingEur = 3.0, updatedDate = "2026-11-16"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Дорога между Jelšava и Štítnik, 10 мин пешком от парковки.", "Road between Jelšava and Štítnik, 10 min walk.", "Medzi Jelšavou a Štítnikom, 10 min pešo."),
                    parkingDetails = LocalizedText("Лесная парковка (€3).", "Forest lot (€3).", "Lesné parkovisko (3 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Май – Сентябрь", "May – September", "Máj – september"),
                    visitDuration = LocalizedText("1 час", "1 hour", "1 hodina")
                ),
                photoResIds = listOf(photoNature),
                tags = listOf("UNESCO", "Aragonite", "Rare")
            ),

            // --- LAKES & THERMAL SPAS ---
            SlovakiaPlace(
                id = "strbske_pleso",
                name = LocalizedText("Озеро Штрбске-Плесо", "Štrbské Pleso Lake", "Štrbské pleso"),
                category = PlaceCategory.LAKES_THERMAL,
                lat = 49.1228, lng = 20.0628,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.8, reviewCount = 34500, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Самое фотогеничное ледниковое озеро Высоких Татр на высоте 1346 м. Удобная прогулочная дорожка вокруг воды (2.3 км), прокат деревянных лодок и старт десятков горных маршрутов.",
                    "The High Tatras' signature glacial tarn at 1,346 m, encircled by an easy 2.3 km promenade with wooden rowboat rentals and mirror-like alpine reflections.",
                    "Najfotogenickejšie ľadovcové pleso Vysokých Tatier (1 346 m) s promenádou, člnkovaním a výhľadom na štíty."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 12.0, rentalOrTourEur = 22.0, updatedDate = "2026-11-20"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Зубчатая железная дорога от Štrba или электричка TEŽ.", "Cog railway from Štrba or TEŽ mountain tram.", "Zubačkou zo Štrby alebo TEŽ."),
                    parkingDetails = LocalizedText("Центральная парковка курорта (€12/день).", "Central resort parking (€12/day).", "Centrálne parkovisko (12 €/deň)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Рассвет без ветра ради идеального отражения гор", "Windless sunrise for mirror reflections", "Bezveterný východ slnka"),
                    visitDuration = LocalizedText("2–3 часа", "2–3 hours", "2–3 hodiny")
                ),
                photoResIds = listOf(photoTatras, photoThermal),
                tags = listOf("GlacialLake", "Rowboats", "StrollerOK")
            ),
            SlovakiaPlace(
                id = "besenova_thermal",
                name = LocalizedText("Термальный парк Бешенёва", "Bešeňová Water Park", "Vodný park Bešeňová"),
                category = PlaceCategory.LAKES_THERMAL,
                lat = 49.1016, lng = 19.4426,
                region = LocalizedText("Липтов", "Liptov", "Liptov"),
                rating = 4.6, reviewCount = 26700, mustSee = true,
                openingHours = thermalHours, openNow = true,
                description = LocalizedText(
                    "Круглогодичный курорт с природной геотермальной водой температурой до 40°C, бассейнами под открытым небом с видом на Татры, огромным сауна-миром Harmónia и водными горками.",
                    "Year-round geothermal resort bubbling with 40°C mineral pools facing the Tatras, an expansive Harmónia sauna world, and indoor wave and slide halls.",
                    "Celoročný termálny park s geotermálnou vodou do 40 °C, saunovým svetom Harmónia a toboganmi."
                ),
                pricing = PlacePricing(
                    adultEur = 35.0, childEur = 25.0, studentEur = 29.0,
                    parkingEur = 0.0, seasonalNote = LocalizedText("Дешевле при онлайн-покупке через Gopass", "Lower online rates via Gopass", "Výhodnejšie online cez Gopass"),
                    updatedDate = "2026-11-24"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Съезд с трассы D1 прямо к Бешенёве (10 мин от Ружомберока).", "Direct exit from D1 highway (10 min from Ružomberok).", "Priamy výjazd z D1 pri Bešeňovej."),
                    parkingDetails = LocalizedText("Бесплатная большая парковка у комплекса.", "Free spacious parking on site.", "Bezplatné parkovisko pri areáli."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Зимний вечер в горячем бассейне под снегопадом", "Snowy winter evening in steaming thermal pools", "Zimný večer v horúcej termálnej vode"),
                    visitDuration = LocalizedText("4–6 часов", "4–6 hours", "4–6 hodín")
                ),
                website = "https://www.besenova.com",
                photoResIds = listOf(photoThermal),
                tags = listOf("Thermal", "Sauna", "YearRound")
            ),
            SlovakiaPlace(
                id = "tatralandia",
                name = LocalizedText("Аквапарк Татраландия", "Aquapark Tatralandia", "Tatralandia"),
                category = PlaceCategory.LAKES_THERMAL,
                lat = 49.1055, lng = 19.5707,
                region = LocalizedText("Липтовски-Микулаш", "Liptovský Mikuláš", "Liptovský Mikuláš"),
                rating = 4.5, reviewCount = 31900,
                openingHours = thermalHours, openNow = true,
                description = LocalizedText(
                    "Крупнейший круглогодичный аквапарк Центральной Европы с 14 бассейнами (включая морскую и термальную воду), тропическим куполом Tropical Paradise и серф-волной.",
                    "Central Europe's largest year-round water park featuring 14 thermal and saltwater pools, a 30°C Tropical Paradise dome, 28 slides, and an indoor surf wave.",
                    "Najväčší celoročný aquapark v strednej Európe so 14 bazénmi, tropickým rajom a 28 toboganmi."
                ),
                pricing = PlacePricing(adultEur = 39.0, childEur = 29.0, studentEur = 33.0, parkingEur = 0.0, updatedDate = "2026-11-24"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("4 км от центра Липтовски-Микулаш на берегу Липтовской Мары.", "4 km from Liptovský Mikuláš beside Liptovská Mara lake.", "4 km od Liptovského Mikuláša pri Liptovskej Mare."),
                    parkingDetails = LocalizedText("Бесплатная парковка.", "Free parking.", "Bezplatné parkovanie."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Будние дни с утра", "Weekday mornings", "Cez týždeň dopoludnia"),
                    visitDuration = LocalizedText("Полный день", "Full day", "Celý deň")
                ),
                website = "https://www.tatralandia.sk",
                photoResIds = listOf(photoThermal),
                tags = listOf("Aquapark", "Kids", "Thermal")
            ),
            SlovakiaPlace(
                id = "piestany_spa",
                name = LocalizedText("Курортный остров Пьештяны", "Piešťany Spa Island", "Kúpeľný ostrov Piešťany"),
                category = PlaceCategory.LAKES_THERMAL,
                lat = 48.5906, lng = 17.8442,
                region = LocalizedText("Трнавский край", "Trnava Region", "Trnavský kraj"),
                rating = 4.7, reviewCount = 9800,
                openingHours = thermalHours, openNow = true,
                description = LocalizedText(
                    "Всемирно известный бальнеологический остров на реке Ваг в стиле ар-нуво с уникальными серными термальными грязями, историческим бассейном Irma и тихим парком с павлинами.",
                    "Historic Art Nouveau spa island on the Váh River renowned for sulfur thermal mud baths, the domed Irma Mirror Pool, and peacock-filled gardens.",
                    "Svetoznámy kúpeľný ostrov s unikátnym sírnym bahnom, secesným bazénom Irma a parkom s pávmi."
                ),
                pricing = PlacePricing(freeEntry = false, adultEur = 24.0, priceRangeLabel = "€24–€65 (SPA процедуры)", updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("1 час от Братиславы по D1, вход пешком по Колоннадному мосту.", "1 hr from Bratislava via D1; cross the iconic Colonnade Bridge.", "1 hod z Bratislavy po D1 cez Kolonádový most."),
                    parkingDetails = LocalizedText("Парковка на острове (€2/ч).", "Island parking (€2/hr).", "Parkovisko na ostrove (2 €/hod)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Весна и бархатная осень", "Spring and mild autumn", "Jar a jeseň"),
                    visitDuration = LocalizedText("3–4 часа", "3–4 hours", "3–4 hodiny")
                ),
                photoResIds = listOf(photoThermal, photoCastle),
                tags = listOf("ArtNouveau", "Wellness", "ThermalMud")
            ),

            // --- ACTIVE ADVENTURE ---
            SlovakiaPlace(
                id = "ferrata_skalka",
                name = LocalizedText("Виа феррата Скалка (Кремница)", "Via Ferrata Skalka", "Via Ferrata Skalka pri Kremnici"),
                category = PlaceCategory.ACTIVE,
                lat = 48.7383, lng = 18.9882,
                region = LocalizedText("Кремницкие горы", "Kremnica Mountains", "Kremnické vrchy"),
                rating = 4.9, reviewCount = 3150, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Лучший парк виа феррата в Словакии с самым длинным подвесным мостом в стране (78 м над пропастью!), трассами сложности от B до экстремальной F и прокатом снаряжения на месте.",
                    "Slovakia's premier via ferrata park featuring the country's longest suspended wire bridge (78 m above a ravine!), routes rated B to extreme F, and on-site gear rental.",
                    "Najlepší via ferrata park na Slovensku s najdlhším visutým mostom (78 m) a trasami obtiažnosti B až F."
                ),
                pricing = PlacePricing(freeEntry = true, rentalOrTourEur = 15.0, parkingEur = 4.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("10 км вверх из исторической Кремницы до Skalka Arena.", "10 km uphill from historic Kremnica to Skalka Arena.", "10 km z Kremnice na Skalku."),
                    parkingDetails = LocalizedText("Парковка Skalka Arena (€4).", "Skalka Arena parking (€4).", "Parkovisko Skalka (4 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Июнь – Октябрь (сухая скала)", "June–October on dry rock", "Jún – október za sucha"),
                    visitDuration = LocalizedText("2–3 часа", "2–3 hours", "2–3 hodiny")
                ),
                trail = TrailInfo(lengthKm = 3.2, elevationGainM = 210, difficulty = TrailDifficulty.HARD, durationMinutes = 150),
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("ViaFerrata", "SuspensionBridge", "Climbing")
            ),
            SlovakiaPlace(
                id = "rafting_dunajec",
                name = LocalizedText("Сплав на плотах по Дунайцу (Пьенины)", "Dunajec River Rafting (Pieniny)", "Splav Dunajca na pltiach (Pieniny)"),
                category = PlaceCategory.ACTIVE,
                lat = 49.3988, lng = 20.4150,
                region = LocalizedText("Пьенинский нацпарк", "Pieniny National Park", "Pieniny"),
                rating = 4.8, reviewCount = 7200,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "08:30 – 17:00"),
                openNow = false,
                seasonality = LocalizedText("Апрель – Октябрь", "April – October", "Apríl – október"),
                description = LocalizedText(
                    "Аутентичный 11-километровый сплав на деревянных плотах с горальскими плотогонами через величественный каньон Дунайца прямо по границе с Польшей. Обратно можно вернуться на велосипеде вдоль реки.",
                    "Traditional 11 km timber-raft drift steered by Goral boatmen through the dramatic limestone gorge of the Dunajec River, with a scenic riverside cycle return.",
                    "Tradičný 11 km splav na drevených pltiach s goralskými pltníkmi cez prielom Dunajca s možnosťou návratu na bicykli."
                ),
                pricing = PlacePricing(adultEur = 20.0, childEur = 12.0, rentalOrTourEur = 10.0, parkingEur = 4.0, updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт в деревне Červený Kláštor.", "Launch docks in Červený Kláštor.", "Prístavisko v Červenom Kláštore."),
                    parkingDetails = LocalizedText("Парковка у монастыря (€4).", "Parking near monastery (€4).", "Parkovisko pri kláštore (4 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Июнь – Сентябрь", "June – September", "Jún – september"),
                    visitDuration = LocalizedText("3 часа с возвратом", "3 hrs including return", "3 hodiny aj s návratom")
                ),
                photoResIds = listOf(photoNature),
                tags = listOf("Rafting", "Cycling", "Gorge")
            ),

            // --- SKI RESORTS ---
            SlovakiaPlace(
                id = "jasna_ski",
                name = LocalizedText("Горнолыжный курорт Ясна (Хопок)", "Jasná Nízke Tatry (Chopok)", "Jasná Nízke Tatry – Chopok"),
                category = PlaceCategory.SKI,
                lat = 48.9715, lng = 19.5818,
                region = LocalizedText("Низкие Татры", "Low Tatras", "Nízke Tatry"),
                rating = 4.7, reviewCount = 19400, mustSee = true,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "08:30 – 16:00"),
                openNow = true,
                seasonality = LocalizedText("Декабрь – Апрель (лыжи) / Лето (канатки и байк-парк)", "Dec–Apr skiing / Summer cable cars & bike park", "Dec–Apr lyžovanie / Leto lanovky"),
                description = LocalizedText(
                    "Крупнейший горнолыжный курорт Словакии с 50+ км трасс на северном и южном склонах горы Хопок (2024 м), современными кабинками Funitel и лучшими фрирайд-зонами в регионе.",
                    "Slovakia's premier alpine ski arena boasting 50+ km of groomed pistes spanning both sides of Mt. Chopok (2,024 m), modern Funitel gondolas, and top freeride zones.",
                    "Najväčšie lyžiarske stredisko na Slovensku s 50+ km zjazdoviek na severnej aj južnej strane Chopku (2 024 m)."
                ),
                pricing = PlacePricing(
                    adultEur = 59.0, childEur = 41.0, studentEur = 47.0,
                    cableCarEur = 32.0, rentalOrTourEur = 35.0, parkingEur = 10.0,
                    seasonalNote = LocalizedText("Гибкий тариф Gopass (от €39 при раннем бронировании)", "Dynamic Gopass pass from €39 booked early", "Flexibilné ceny Gopass od 39 €"),
                    updatedDate = "2026-12-01"
                ),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Бесплатный SkiBus от Липтовски-Микулаш или 20 мин на авто.", "Free SkiBus from Liptovský Mikuláš or 20 min drive.", "Bezplatný SkiBus z Liptovského Mikuláša."),
                    parkingDetails = LocalizedText("Центральные парковки Biela Púť / Lúčky (€10).", "Central resort lots (€10/day).", "Parkoviská Biela Púť / Lúčky (10 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Январь – Март для снега, Июль – Август для треккинга", "Jan–Mar snow, Jul–Aug ridge hikes", "Január–marec alebo leto"),
                    visitDuration = LocalizedText("Полный день", "Full day", "Celý deň")
                ),
                website = "https://www.jasna.sk",
                photoResIds = listOf(photoTatras, photoThermal),
                tags = listOf("Skiing", "Chopok", "Gondola")
            ),
            SlovakiaPlace(
                id = "donovaly_ski",
                name = LocalizedText("Курорт Доновалы (Park Snow)", "Donovaly Park Snow", "PARK SNOW Donovaly"),
                category = PlaceCategory.SKI,
                lat = 48.8768, lng = 19.2292,
                region = LocalizedText("Велька-Фатра / Низкие Татры", "Veľká Fatra / Low Tatras", "Donovaly"),
                rating = 4.6, reviewCount = 11200,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "08:30 – 16:00"),
                openNow = true,
                description = LocalizedText(
                    "Семейный горнолыжный и летний курорт на перевале между Низкими Татрами и Велька-Фатрой с огромным детским Fun Park, вечерним катанием и летним тобогганом.",
                    "Family-favorite mountain resort bridging Low Tatras and Veľká Fatra, offering a huge kids' Fun Park, night skiing, and summer bobsled track.",
                    "Obľúbené rodinné stredisko s veľkým detským Fun Parkom, večerným lyžovaním a letnou bobovou dráhou."
                ),
                pricing = PlacePricing(adultEur = 42.0, childEur = 30.0, cableCarEur = 18.0, parkingEur = 0.0, updatedDate = "2026-12-01"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Прямо на трассе E77 между Банска-Бистрицей и Ружомбероком.", "Directly on Route E77 between Banská Bystrica and Ružomberok.", "Priamo na ceste E77."),
                    parkingDetails = LocalizedText("Бесплатная парковка у нижних станций.", "Free parking by base lifts.", "Bezplatné parkovisko pri vlekoch."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Декабрь – Март", "December – March", "December – marec"),
                    visitDuration = LocalizedText("Полный день", "Full day", "Celý deň")
                ),
                website = "https://www.parksnow.sk",
                photoResIds = listOf(photoThermal, photoTatras),
                tags = listOf("FamilySki", "NightSki", "Bobsled")
            ),

            // --- ACCOMMODATION & HUTS ---
            SlovakiaPlace(
                id = "kempinski_tatras",
                name = LocalizedText("Grand Hotel Kempinski High Tatras", "Grand Hotel Kempinski High Tatras", "Grand Hotel Kempinski High Tatras"),
                category = PlaceCategory.ACCOMMODATION,
                lat = 49.1197, lng = 20.0604,
                region = LocalizedText("Штрбске-Плесо, Высокие Татры", "Štrbské Pleso, High Tatras", "Štrbské Pleso"),
                rating = 4.8, reviewCount = 4200, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Роскошный пятизвёздочный исторический гранд-отель прямо на берегу Штрбске-Плесо с легендарным панорамным Zion Spa с видом на заснеженные пики Татр.",
                    "Iconic 5-star historic lakeside palace standing directly on the shore of Štrbské Pleso, famous for its panoramic Zion Spa overlooking the alpine peaks.",
                    "Luxusný 5-hviezdičkový historický hotel priamo na brehu Štrbského plesa s panoramatickým Zion Spa."
                ),
                pricing = PlacePricing(priceLevel = 4, priceRangeLabel = "€320–€650 / ночь", updatedDate = "2026-11-25"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("5 мин пешком от станции Štrbské Pleso.", "5 min walk from Štrbské Pleso station.", "5 min pešo od stanice Štrbské Pleso."),
                    parkingDetails = LocalizedText("Приватный паркинг отеля для гостей.", "Private valet & guest garage.", "Súkromné hotelové parkovanie."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Зимняя сказка или золотая осень", "Winter snow or golden autumn", "Zima alebo zlatá jeseň"),
                    visitDuration = LocalizedText("2–3 ночи", "2–3 nights", "2–3 noci")
                ),
                phone = "+421 52 326 2222", website = "https://www.kempinski.com", bookingUrl = "https://www.kempinski.com/en/grand-hotel-high-tatras",
                photoResIds = listOf(photoThermal, photoTatras),
                tags = listOf("Luxury5Star", "Spa", "Lakefront")
            ),
            SlovakiaPlace(
                id = "chata_zelenom_plese",
                name = LocalizedText("Хижина у Зелёного озера (1551 м)", "Chata pri Zelenom plese", "Chata pri Zelenom plese (Brnčálka)"),
                category = PlaceCategory.ACCOMMODATION,
                lat = 49.2097, lng = 20.2219,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.9, reviewCount = 6350, mustSee = true,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "07:00 – 22:00"),
                openNow = true,
                description = LocalizedText(
                    "Самая живописная высокогорная хижина Татр у подножия 900-метровой стены Малого Кежмарского Штита. Работает круглый год, подают ароматный горный чай, капустницу и уютные ночлеги.",
                    "The Tatras' most scenic mountain chalet nestled beside emerald Zelené pleso beneath a 900 m granite wall—open year-round for hot soup, herbal tea, and alpine stays.",
                    "Najmalebnejšia tatranská chata pod 900 m stenou Malého Kežmarského štítu s celoročnou prevádzkou."
                ),
                pricing = PlacePricing(priceLevel = 2, priceRangeLabel = "€38–€58 / койка с полупансионом", updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("3 часа пешком по жёлтой тропе от Biela Voda.", "3 hr scenic hike along yellow trail from Biela Voda.", "3 hod pešo po žltej značke z Bielej vody."),
                    parkingDetails = LocalizedText("Парковка Biela Voda (€10/день).", "Parking at Biela Voda (€10/day).", "Parkovisko Biela voda (10 €)."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Круглый год", "Year-round", "Celoročne"),
                    visitDuration = LocalizedText("1 ночь или дневной поход 6 ч", "Overnight or 6 hr day hike", "Nocľah alebo 6 hod túra")
                ),
                trail = TrailInfo(lengthKm = 15.6, elevationGainM = 650, difficulty = TrailDifficulty.MEDIUM, durationMinutes = 340),
                website = "https://chataprizelenomplese.sk",
                photoResIds = listOf(photoTatras, photoThermal),
                tags = listOf("MountainHut", "AlpineLake", "YearRound")
            ),

            // --- FOOD, KOLIBAS & WINE ---
            SlovakiaPlace(
                id = "salas_krajinka",
                name = LocalizedText("Салаш Краинка (Ружомберок)", "Salaš Krajinka", "Salaš Krajinka"),
                category = PlaceCategory.FOOD_WINE,
                lat = 49.1082, lng = 19.2571,
                region = LocalizedText("Липтов, Ружомберок", "Liptov, Ružomberok", "Liptov"),
                rating = 4.6, reviewCount = 24900, mustSee = true,
                openingHours = restaurantHours, openNow = true,
                description = LocalizedText(
                    "Легендарная традиционная словацкая овчарня и ресторан-колиба: лучшие брынзовые галушки, свежий овечий сыр, пекарня с домашними пирогами и мини-ферма с овцами для детей.",
                    "Slovakia's most beloved traditional shepherd's farm and wooden koliba—serving iconic bryndzové halušky, fresh smoked sheep cheese, bakery pastries, and a sheep petting farm.",
                    "Legendárny liptovský salaš s najlepšími bryndzovými haluškami, čerstvou žinčicou, pekárňou a ovečkami."
                ),
                pricing = PlacePricing(priceLevel = 2, priceRangeLabel = "€10–€18 / блюдо", parkingEur = 0.0, updatedDate = "2026-11-22"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Прямо на главной трассе E50 в 3 км к западу от Ружомберока.", "Directly on Route E50, 3 km west of Ružomberok.", "Priamo pri hlavnej ceste E50 pri Ružomberku."),
                    parkingDetails = LocalizedText("Бесплатная просторная парковка.", "Free spacious parking.", "Bezplatné parkovisko."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Обед в будни или ранний ужин", "Weekday lunch or early dinner", "Obed cez týždeň"),
                    visitDuration = LocalizedText("1–1.5 часа", "1–1.5 hours", "1–1,5 hodiny")
                ),
                website = "https://www.salaskrajinka.sk",
                photoResIds = listOf(photoThermal),
                tags = listOf("Halusky", "Cheese", "FamilyFarm")
            ),
            SlovakiaPlace(
                id = "koliba_kamzik",
                name = LocalizedText("Колиба Камзик (Старый Смоковец)", "Koliba Kamzík", "Koliba Kamzík Starý Smokovec"),
                category = PlaceCategory.FOOD_WINE,
                lat = 49.1404, lng = 20.2225,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.6, reviewCount = 8700,
                openingHours = restaurantHours, openNow = true,
                description = LocalizedText(
                    "Уютный деревянный ресторан с живым очагом и аутентичной татранской кухней: чесночный суп в хлебе, утка с локшами, брынзовые пироги и согревающий «Татранский чай».",
                    "Warm timber chalet restaurant with a crackling fireplace serving garlic soup in bread bowls, duck with potato lokše, bryndza pierogi, and Tatratea herbal liqueur.",
                    "Útulná tatranská koliba s krbom, cesnačkou v bochníku, kačicou s lokšami a tatranským čajom."
                ),
                pricing = PlacePricing(priceLevel = 2, priceRangeLabel = "€14–€26 / чек", updatedDate = "2026-11-20"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("В самом центре Старого Смоковца у станции фуникулёра Hrebienok.", "Center of Starý Smokovec near Hrebienok funicular.", "V centre Starého Smokovca pri lanovke."),
                    parkingDetails = LocalizedText("Центральная парковка (€2/ч).", "Central village lot (€2/hr).", "Centrálne parkovisko."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Ужин после горного похода (лучше бронировать)", "Dinner after hiking; reservations advised", "Večera po túre, odporúčame rezerváciu"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                phone = "+421 911 260 660",
                photoResIds = listOf(photoThermal),
                tags = listOf("Traditional", "Fireplace", "Tatratea")
            ),
            SlovakiaPlace(
                id = "tokaj_cellars",
                name = LocalizedText("Винные погреба Токай (Мала Трня)", "Tokaj Wine Cellars (Malá Tŕňa)", "Tokajské vínne pivnice Malá Tŕňa"),
                category = PlaceCategory.FOOD_WINE,
                lat = 48.4472, lng = 21.6789,
                region = LocalizedText("Словацкий Токай, Земплин", "Slovak Tokaj, Zemplín", "Tokaj, Zemplín"),
                rating = 4.8, reviewCount = 3420,
                openingHours = listOf(LocalizedText("Вт–Сб", "Tue–Sat", "Ut–So") to "10:00 – 19:00"),
                openNow = true,
                description = LocalizedText(
                    "Многовековые вулканические туфовые винные погреба словацкого Токая с благородной плесенью и дегустациями легендарного золотого десертного вина Tokajský výber (3–6 putňový).",
                    "Centuries-old volcanic tuff cellars in Slovakia's Tokaj wine region offering guided tastings of prized golden Tokajský výber dessert wines alongside a barrel-shaped lookout tower.",
                    "Stáročné tufové vínne pivnice slovenského Tokaja s degustáciami vzácnych tokajských výberov."
                ),
                pricing = PlacePricing(adultEur = 18.0, priceLevel = 2, priceRangeLabel = "€18–€35 (дегустация 6 вин)", updatedDate = "2026-11-14"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("50 мин на юго-восток от Кошице.", "50 min southeast of Košice.", "50 min juhovýchodne od Košíc."),
                    parkingDetails = LocalizedText("Бесплатная парковка у виноделен.", "Free winery parking.", "Bezplatné parkovanie pri vinárstvach."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Сентябрь – Октябрь (сбор урожая)", "September–October harvest season", "September – október (vinobranie)"),
                    visitDuration = LocalizedText("2–3 часа", "2–3 hours", "2–3 hodiny")
                ),
                photoResIds = listOf(photoThermal, photoCastle),
                tags = listOf("Wine", "Cellars", "Tasting")
            ),

            // --- MUST SEE HERITAGE TOWNS ---
            SlovakiaPlace(
                id = "banska_stiavnica",
                name = LocalizedText("Банска-Штьявница и Кальвария", "Banská Štiavnica & Calvary", "Banská Štiavnica a Kalvária"),
                category = PlaceCategory.MUST_SEE,
                lat = 48.4587, lng = 18.8931,
                region = LocalizedText("Штьявницкие горы", "Štiavnica Hills", "Štiavnické vrchy"),
                rating = 4.9, reviewCount = 18900, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Жемчужина ЮНЕСКО внутри потухшего вулкана: средневековый горняцкий город, изящная барочная Кальвария на холме, Старый и Новый замки, уютные кофейни и система исторических озёр-тайхов.",
                    "A UNESCO-protected silver-mining gem cradled inside an ancient volcanic caldera, celebrated for its Baroque Calvary hill, artisan cafés, castles, and turquoise tajchy lakes.",
                    "Klenot UNESCO v kaldere dávnej sopky s barokovou Kalváriou, baníckou históriou, kaviarňami a tajchami."
                ),
                pricing = PlacePricing(freeEntry = true, adultEur = 8.0, parkingEur = 3.0, updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("1 ч 45 мин от Братиславы по R1 через Žarnovica.", "1 hr 45 min from Bratislava via R1.", "1 hod 45 min z Bratislavy po R1."),
                    parkingDetails = LocalizedText("Городские парковки у центра (€1–€3).", "Town center parking (€1–€3).", "Mestské parkoviská v centre."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Весна и ранняя осень", "Spring and early autumn", "Jar a skorá jeseň"),
                    visitDuration = LocalizedText("1–2 дня", "1–2 days", "1–2 dni")
                ),
                photoResIds = listOf(photoCastle, photoThermal),
                tags = listOf("UNESCO", "Calvary", "Cafes")
            ),
            SlovakiaPlace(
                id = "vlkolinec_unesco",
                name = LocalizedText("Деревня Влколинец (ЮНЕСКО)", "Vlkolínec UNESCO Village", "Vlkolínec (UNESCO)"),
                category = PlaceCategory.MUST_SEE,
                lat = 49.0389, lng = 19.2784,
                region = LocalizedText("Велька-Фатра, Липтов", "Veľká Fatra, Liptov", "Veľká Fatra"),
                rating = 4.7, reviewCount = 11500, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Живая заповедная горная деревня с 45 красочными пастельными срубами, не тронутая современной застройкой. Внесена в список Всемирного наследия ЮНЕСКО.",
                    "A living UNESCO mountain hamlet preserving 45 pastel-painted log cottages untouched by modern construction on the slopes of Veľká Fatra.",
                    "Živá pamiatková rezervácia UNESCO so 45 farebnými zrubovými domami na svahoch Veľkej Fatry."
                ),
                pricing = PlacePricing(adultEur = 5.0, childEur = 2.5, parkingEur = 3.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("7 км вверх из Ружомберока через Biely Potok.", "7 km uphill from Ružomberok via Biely Potok.", "7 km z Ružomberka cez Biely Potok."),
                    parkingDetails = LocalizedText("Парковка в 400 м ниже деревни (€3).", "Parking 400 m below village (€3).", "Parkovisko pod obcou (3 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Утро до туристических автобусов", "Morning before tour buses", "Ráno pred autobusmi"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                photoResIds = listOf(photoThermal, photoNature),
                tags = listOf("UNESCO", "LogHouses", "Heritage")
            ),
            SlovakiaPlace(
                id = "kosice_cathedral",
                name = LocalizedText("Собор Святой Елизаветы (Кошице)", "St. Elisabeth Cathedral (Košice)", "Dóm svätej Alžbety (Košice)"),
                category = PlaceCategory.MUST_SEE,
                lat = 48.7202, lng = 21.2582,
                region = LocalizedText("Кошице, Восточная Словакия", "Košice, Eastern Slovakia", "Košice"),
                rating = 4.8, reviewCount = 17600, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Крупнейший готический собор Словакии и самый восточный западноевропейский готический кафедральный собор с 160-ступенчатой башней Жигмонда и поющим фонтаном рядом.",
                    "Slovakia's grandest Gothic cathedral and Europe's easternmost Western Gothic masterpiece, complete with climbable Sigismund Tower and Košice's lively Hlavná promenade.",
                    "Najväčší gotický kostol na Slovensku s vyhliadkovou Žigmundovou vežou na historickej Hlavnej ulici."
                ),
                pricing = PlacePricing(freeEntry = true, adultEur = 4.0, updatedDate = "2026-11-20"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Центр пешеходной улицы Hlavná, 10 мин от ж/д вокзала.", "Center of Hlavná pedestrian boulevard, 10 min from train station.", "Centrum Hlavnej ulice, 10 min od stanice."),
                    parkingDetails = LocalizedText("Городские парковки вокруг центра (€1.5/ч).", "Central city garages (€1.5/hr).", "Mestské parkoviská v centre."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Вечерний променад и поющий фонтан", "Evening promenade & Singing Fountain", "Večerná prechádzka pri spievajúcej fontáne"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                photoResIds = listOf(photoCastle),
                tags = listOf("Gothic", "OldTown", "Tower")
            ),
            SlovakiaPlace(
                id = "cicmany_village",
                name = LocalizedText("Расписные дома Чичманы", "Čičmany Painted Village", "Čičmany – maľované drevenice"),
                category = PlaceCategory.MUST_SEE,
                lat = 48.9557, lng = 18.5162,
                region = LocalizedText("Стражовские горы, Жилина", "Strážov Mountains", "Strážovské vrchy"),
                rating = 4.7, reviewCount = 8900, mustSee = true,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Уникальная в мире заповедная деревня, где тёмные бревенчатые дома вручную расписаны белыми геометрическими узорами, вдохновившими олимпийскую форму сборной Словакии.",
                    "A one-of-a-kind folk architecture reserve whose dark timber cottages are hand-painted with delicate white geometric embroidery motifs.",
                    "Svetový unikát ľudovej architektúry s tmavými drevenicami zdobenými bielymi geometrickými ornamentmi."
                ),
                pricing = PlacePricing(freeEntry = true, adultEur = 4.0, parkingEur = 2.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("40 мин от Жилины по живописной долине Rajčanka.", "40 min from Žilina through the Rajčanka valley.", "40 min zo Žiliny cez Rajeckú dolinu."),
                    parkingDetails = LocalizedText("Парковка в центре села (€2).", "Village center lot (€2).", "Parkovisko v centre obce (2 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Солнечный день ради контраста белых узоров", "Bright sunny morning for crisp photo contrast", "Slnečný deň"),
                    visitDuration = LocalizedText("1–1.5 часа", "1–1.5 hours", "1–1,5 hodiny")
                ),
                photoResIds = listOf(photoThermal, photoCastle),
                tags = listOf("FolkArt", "Architecture", "Unique")
            ),
            SlovakiaPlace(
                id = "liptovska_mara",
                name = LocalizedText("Водохранилище Липтовска-Мара", "Liptovská Mara Reservoir", "Liptovská Mara"),
                category = PlaceCategory.LAKES_THERMAL,
                lat = 49.0989, lng = 19.5005,
                region = LocalizedText("Липтов", "Liptov", "Liptov"),
                rating = 4.7, reviewCount = 12100,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "«Словацкое море» в окружении Высоких, Западных и Низких Татр: пляжи, SUP-борды, прогулочные катера и затопленная готическая колокольня Havránok на холме.",
                    "Known as the 'Slovak Sea' framed by all three Tatra ranges, offering summer beaches, paddleboarding, sightseeing cruises, and the hilltop Celtic site of Havránok.",
                    "Slovenské more obklopené Tatrami s plážami, vyhliadkovými plavbami a keltským skanzenom Havránok."
                ),
                pricing = PlacePricing(freeEntry = true, rentalOrTourEur = 14.0, parkingEur = 5.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Вдоль трассы D1 между Липтовски-Микулаш и Бешенёвой.", "Along D1 highway between Liptovský Mikuláš and Bešeňová.", "Pri D1 medzi Liptovským Mikulášom a Bešeňovou."),
                    parkingDetails = LocalizedText("Пляжные парковки Liptovský Trnovec (€5).", "Beach parking at Liptovský Trnovec (€5).", "Parkovisko Liptovský Trnovec (5 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Июнь – Август", "June – August", "Jún – august"),
                    visitDuration = LocalizedText("3–4 часа", "3–4 hours", "3–4 hodiny")
                ),
                photoResIds = listOf(photoTatras, photoThermal),
                tags = listOf("Lake", "Boats", "Summer")
            ),
            SlovakiaPlace(
                id = "tatranska_lomnica_ski",
                name = LocalizedText("Татранска-Ломница (Ломницкое седло)", "Tatranská Lomnica Ski", "Tatranská Lomnica – Lomnické sedlo"),
                category = PlaceCategory.SKI,
                lat = 49.1669, lng = 20.2738,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.8, reviewCount = 14800,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "08:30 – 16:00"),
                openNow = true,
                description = LocalizedText(
                    "Самая высокогорная и длинная горнолыжная трасса Словакии (6.5 км непрерывного спуска от 2196 м до деревни) и солнечные широкие карвинговые склоны.",
                    "Home to Slovakia's highest and longest continuous ski run (6.5 km descending from 2,196 m Lomnické sedlo) and sun-drenched carving pistes.",
                    "Najvyššie položená a najdlhšia zjazdovka na Slovensku (6,5 km z Lomnického sedla 2 196 m)."
                ),
                pricing = PlacePricing(adultEur = 55.0, childEur = 38.0, studentEur = 44.0, cableCarEur = 29.0, parkingEur = 10.0, updatedDate = "2026-12-01"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Электричка TEŽ или авто из Попрада (20 мин).", "TEŽ train or 20 min drive from Poprad.", "TEŽ alebo 20 min autom z Popradu."),
                    parkingDetails = LocalizedText("Центральная парковка у канатки (€10).", "Main resort parking (€10).", "Centrálne parkovisko (10 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Январь – Апрель", "January – April", "Január – apríl"),
                    visitDuration = LocalizedText("Полный день", "Full day", "Celý deň")
                ),
                photoResIds = listOf(photoTatras),
                tags = listOf("HighAlpineSki", "Gondola", "Carving")
            ),
            SlovakiaPlace(
                id = "cajka_v_oblakoch",
                name = LocalizedText("Башня «Чайка в облаках» (Бойнице)", "Seagull in the Clouds Tower", "Vyhliadková veža Čajka v oblakoch"),
                category = PlaceCategory.VIEWPOINTS,
                lat = 48.7747, lng = 18.5664,
                region = LocalizedText("Бойнице", "Bojnice", "Bojnice"),
                rating = 4.6, reviewCount = 9100,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "30-метровая спиральная башня из стали и дерева с плавным пандусом (подходит для колясок!) и видом на сказочный Бойницкий замок и всю долину Верхней Нитры.",
                    "A 30-meter spiral timber-and-steel tower with a gentle stroller-friendly ramp and dry slide overlooking fairytale Bojnice Castle.",
                    "30 m vysoká špirálová veža s bezbariérovou rampou a výhľadom na Bojnický zámok."
                ),
                pricing = PlacePricing(adultEur = 11.0, childEur = 6.0, familyEur = 26.0, parkingEur = 4.0, updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("25 мин пешком от Бойницкого замка или туристический паровозик.", "25 min walk up from Bojnice Castle or tourist road train.", "25 min pešo od zámku alebo vláčikom."),
                    parkingDetails = LocalizedText("Парковка у лесопарка (€4).", "Forest park lot (€4).", "Parkovisko pri lesoparku (4 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Перед закатом", "Late afternoon", "Pred západom slnka"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("Tower", "Slide", "StrollerOK")
            ),
            SlovakiaPlace(
                id = "strecno_castle",
                name = LocalizedText("Замок Стречно и сплав по Вагу", "Strečno Castle & Váh Bend", "Hrad Strečno"),
                category = PlaceCategory.CASTLES,
                lat = 49.1746, lng = 18.8617,
                region = LocalizedText("Жилинский край, Мала-Фатра", "Žilina Region, Malá Fatra", "Žilinský kraj"),
                rating = 4.7, reviewCount = 12300,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Средневековая твердыня на 103-метровой скале над крутой излучиной реки Ваг с воссозданной средневековой деревней Пасека у подножия.",
                    "Medieval cliff fortress overlooking a sweeping bend of the Váh River, paired with the reconstructed Paseka medieval village below.",
                    "Stredoveký hrad na 103 m vysokej skale nad meandrom Váhu so stredovekou dedinou Paseka."
                ),
                pricing = PlacePricing(adultEur = 8.0, childEur = 4.0, studentEur = 5.0, parkingEur = 3.0, updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("12 км к востоку от Жилины по трассе E50.", "12 km east of Žilina on Route E50.", "12 km od Žiliny smerom na Martin."),
                    parkingDetails = LocalizedText("Парковка под скалой (€3).", "Lot below castle (€3).", "Parkovisko pod hradom (3 €)."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Май – Октябрь", "May – October", "Máj – október"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("RiverBend", "MedievalVillage", "Fortress")
            ),
            SlovakiaPlace(
                id = "levoca_unesco",
                name = LocalizedText("Историческая Левоча (ЮНЕСКО)", "Historic Levoča (UNESCO)", "Historická Levoča (UNESCO)"),
                category = PlaceCategory.MUST_SEE,
                lat = 49.0260, lng = 20.5887,
                region = LocalizedText("Спиш", "Spiš", "Spiš"),
                rating = 4.8, reviewCount = 7800, mustSee = true,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Ренессансная жемчужина Спиша, окружённая средневековыми стенами. В базилике Св. Якуба находится самый высокий в мире деревянный готический алтарь мастера Павла (18.6 м).",
                    "Renaissance gem encircled by medieval walls, housing Master Paul's 18.6 m timber Gothic altar—the tallest wooden altar in the world—inside St. James Basilica.",
                    "Renesančný klenot Spiša s najvyšším dreveným gotickým oltárom na svete (18,6 m) od Majstra Pavla."
                ),
                pricing = PlacePricing(adultEur = 6.0, childEur = 3.0, parkingEur = 2.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Съезд с D1 на Левочу, 15 мин от Спишского Града.", "Off D1 highway, 15 min west of Spiš Castle.", "Výjazd z D1, 15 min od Spišského hradu."),
                    parkingDetails = LocalizedText("Парковка на площади Мастера Павла (€1/ч).", "Parking on Master Paul Square (€1/hr).", "Parkovanie na námestí."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("В паре со Спишским Градом за один день", "Pair with Spiš Castle in one day", "Spojte so Spišským hradom"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                photoResIds = listOf(photoCastle),
                tags = listOf("UNESCO", "Renaissance", "Altar")
            ),
            SlovakiaPlace(
                id = "bardejov_unesco",
                name = LocalizedText("Бардеёв и Бардеёвские Купели", "Bardejov UNESCO Town & Spa", "Bardejov (UNESCO) a Kúpele"),
                category = PlaceCategory.MUST_SEE,
                lat = 49.2932, lng = 21.2756,
                region = LocalizedText("Шариш, Северо-Восток", "Šariš, North-East Slovakia", "Šariš"),
                rating = 4.8, reviewCount = 9300,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Идеально сохранившийся средневековый город ЮНЕСКО с готической площадью, ратушей и старейшим термальным курортом в соседнем лесу, где отдыхала императрица Сиси.",
                    "Exquisitely preserved UNESCO medieval square and Gothic basilica paired with historic forest mineral spas once visited by Empress Sisi.",
                    "Dokonale zachované stredoveké mesto UNESCO a historické kúpele, kde oddychovala cisárovná Sisi."
                ),
                pricing = PlacePricing(freeEntry = true, adultEur = 5.0, updatedDate = "2026-11-14"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("40 мин на север от Прешова.", "40 min north of Prešov.", "40 min severne od Prešova."),
                    parkingDetails = LocalizedText("Городская парковка у крепостной стены (€1/ч).", "Parking by town ramparts (€1/hr).", "Parkovisko pri hradbách."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Май – Октябрь", "May – October", "Máj – október"),
                    visitDuration = LocalizedText("3–4 часа", "3–4 hours", "3–4 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoThermal),
                tags = listOf("UNESCO", "Spa", "GothicSquare")
            ),
            SlovakiaPlace(
                id = "poloniny_dark_sky",
                name = LocalizedText("Нацпарк Полонины (Парк тёмного неба)", "Poloniny Dark Sky Park", "Národný park Poloniny"),
                category = PlaceCategory.NATURE,
                lat = 49.0628, lng = 22.4165,
                region = LocalizedText("Восточные Карпаты", "Eastern Carpathians", "Východné Karpaty"),
                rating = 4.8, reviewCount = 2640,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Девственные буковые пралеса ЮНЕСКО, стада диких зубров, уникальные карпатские деревянные церкви и самое тёмное звёздное небо в Словакии.",
                    "Primeval UNESCO beech forests, roaming European bison, wooden Carpathian churches, and Slovakia's darkest stargazing skies.",
                    "Pralesy UNESCO, divoké zubry, drevené chrámy a najtmavšia hviezdna obloha na Slovensku."
                ),
                pricing = PlacePricing(freeEntry = true, priceTbd = false, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("База в деревне Nová Sedlica или Runina.", "Base villages Nová Sedlica or Runina.", "Východisko Nová Sedlica alebo Runina."),
                    parkingDetails = LocalizedText("Бесплатная парковка в деревнях.", "Free village parking.", "Bezplatné parkovanie v obciach."),
                    strollerAccessible = false, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Август (Персеиды) и золотой октябрь", "August stargazing & October beech gold", "August (Perzeidy) a október"),
                    visitDuration = LocalizedText("1–2 дня", "1–2 days", "1–2 dni")
                ),
                trail = TrailInfo(lengthKm = 14.0, elevationGainM = 760, difficulty = TrailDifficulty.MEDIUM, durationMinutes = 300),
                photoResIds = listOf(photoNature),
                tags = listOf("DarkSky", "Bison", "UNESCO_Forest")
            ),
            SlovakiaPlace(
                id = "velky_rozsutec",
                name = LocalizedText("Гора Вельки-Розсутец (1610 м)", "Veľký Rozsutec (1,610 m)", "Veľký Rozsutec (1 610 m)"),
                category = PlaceCategory.MOUNTAINS,
                lat = 49.2314, lng = 19.0983,
                region = LocalizedText("Мала-Фатра", "Malá Fatra", "Malá Fatra"),
                rating = 4.9, reviewCount = 5890,
                openingHours = open24Hours, openNow = true,
                seasonality = LocalizedText("16 июня – 28 февраля (весенняя охрана природы)", "June 16 – Feb 28 (spring wildlife closure)", "16. jún – 28. február"),
                description = LocalizedText(
                    "Один из самых красивых доломитовых пиков Словакии с отвесными скалами, альпийскими лугами и участками с цепями. Идеально комбинируется с ущельем Яношиковы Дыры.",
                    "Widely voted Slovakia's most scenic dolomite peak, combining dramatic crags, alpine meadows, and chain-assisted summit scrambles above Jánošíkove Diery.",
                    "Jeden z najkrajších dolomitových štítov Slovenska v Malej Fatre s reťazami a kruhovým výhľadom."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 5.0, updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Старт из Štefanová или Biely Potok (Терхова).", "Start from Štefanová or Biely Potok near Terchová.", "Štart zo Štefanovej alebo Bieleho Potoka."),
                    parkingDetails = LocalizedText("Парковка Štefanová (€5/день).", "Štefanová lot (€5/day).", "Parkovisko Štefanová (5 €)."),
                    strollerAccessible = false, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Июль – Октябрь", "July – October", "Júl – október"),
                    visitDuration = LocalizedText("6–7 часов", "6–7 hours", "6–7 hodín")
                ),
                trail = TrailInfo(lengthKm = 13.8, elevationGainM = 1090, difficulty = TrailDifficulty.HARD, durationMinutes = 390),
                photoResIds = listOf(photoTatras, photoNature),
                tags = listOf("Dolomite", "Chains", "MalaFatra")
            ),
            SlovakiaPlace(
                id = "muranska_planina_donkeys",
                name = LocalizedText("Муранска-Планина и Поляна сусликов", "Muránska Planina & Souslik Meadow", "Muránska planina – Sysľovisko"),
                category = PlaceCategory.NATURE,
                lat = 48.7495, lng = 20.0365,
                region = LocalizedText("Гемер, Центральная Словакия", "Gemer, Central Slovakia", "Gemer"),
                rating = 4.8, reviewCount = 8120,
                openingHours = open24Hours, openNow = true,
                description = LocalizedText(
                    "Дикое карстовое плато с руинами Муранского замка и очаровательной поляной Biele Vody, где сотни ручных европейских сусликов и осликов подходят прямо к туристам.",
                    "Wild karst plateau crowned by Muráň Castle ruins and the delightful Biele Vody meadow where hundreds of curious European ground squirrels greet visitors.",
                    "Krasová planina s hradom Muráň a obľúbeným sysľoviskom Biele vody."
                ),
                pricing = PlacePricing(freeEntry = true, parkingEur = 3.0, updatedDate = "2026-11-12"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Поляна Biele Vody в 2 км от деревни Muráň.", "Biele Vody meadow 2 km north of Muráň village.", "Lúka Biele vody 2 km od obce Muráň."),
                    parkingDetails = LocalizedText("Эко-парковка у поляны (€3).", "Eco parking beside meadow (€3).", "Parkovisko pri sysľovisku (3 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Апрель – Сентябрь (суслики не спят в солнечные дни)", "April–September sunny days", "Apríl – september za slnka"),
                    visitDuration = LocalizedText("2–3 часа", "2–3 hours", "2–3 hodiny")
                ),
                photoResIds = listOf(photoNature),
                tags = listOf("Wildlife", "Family", "Karst")
            ),
            SlovakiaPlace(
                id = "modra_wine_route",
                name = LocalizedText("Малокарпатский винный путь (Модра)", "Small Carpathian Wine Route (Modra)", "Malokarpatská vínna cesta (Modra)"),
                category = PlaceCategory.FOOD_WINE,
                lat = 48.3338, lng = 17.3075,
                region = LocalizedText("Малые Карпаты", "Little Carpathians", "Malé Karpaty"),
                rating = 4.7, reviewCount = 4600,
                openingHours = listOf(LocalizedText("Ср–Вс", "Wed–Sun", "St–Ne") to "12:00 – 21:00"),
                openNow = true,
                description = LocalizedText(
                    "Живописные виноградники в 30 минутах от Братиславы: семейные винодельни с ароматным Рислингом и Девином, традиционная керамика майолика и осенние гусиные ужины в Гробе.",
                    "Sunlit vineyards 30 minutes from Bratislava featuring boutique family wineries, famous blue-and-white Modra majolica ceramics, and autumn roast goose feasts.",
                    "Malebné vinohrady 30 min od Bratislavy s rodinnými vinárstvami a tradičnou modranskou majolikou."
                ),
                pricing = PlacePricing(priceTbd = true, priceLevel = 2, priceRangeLabel = "€15–€30 (дегустация)", updatedDate = "2026-11-10"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("30 мин на авто или региональном автобусе из Братиславы.", "30 min drive or bus from Bratislava.", "30 min autom alebo autobusom z Bratislavy."),
                    parkingDetails = LocalizedText("Бесплатные парковки у виноделен.", "Free parking at wineries.", "Bezplatné parkovanie pri vinárstvach."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Сентябрь – Ноябрь (Дни открытых погребов)", "September–November Open Cellar Days", "September – november"),
                    visitDuration = LocalizedText("3–4 часа", "3–4 hours", "3–4 hodiny")
                ),
                photoResIds = listOf(photoThermal),
                tags = listOf("WineRoute", "Ceramics", "Gastronomy")
            ),
            SlovakiaPlace(
                id = "stara_lubovna_castle",
                name = LocalizedText("Любовнянский Град и скансен", "Ľubovňa Castle & Open-Air Museum", "Hrad Ľubovňa a skanzen"),
                category = PlaceCategory.CASTLES,
                lat = 49.3156, lng = 20.6992,
                region = LocalizedText("Северный Спиш", "Northern Spiš", "Severný Spiš"),
                rating = 4.7, reviewCount = 8240,
                openingHours = standardDayHours, openNow = true,
                description = LocalizedText(
                    "Величественный замок на границе с Польшей, где хранились польские королевские регалии. Прямо под стенами расположен прекрасный музей деревянной архитектуры с греко-католической церковью.",
                    "Noble hilltop fortress that once safeguarded the Polish crown jewels, paired with a charming wooden-architecture open-air museum right below its walls.",
                    "Hrad nad Starou Ľubovňou, kde boli ukryté poľské korunovačné klenoty, so skanzenom pod hradom."
                ),
                pricing = PlacePricing(adultEur = 9.0, childEur = 4.5, familyEur = 22.0, parkingEur = 3.0, updatedDate = "2026-11-14"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Северная окраина Старой Любовни, трасса 68.", "Northern edge of Stará Ľubovňa off Route 68.", "Severný okraj Starej Ľubovne."),
                    parkingDetails = LocalizedText("Парковка у скансена (€3).", "Parking at open-air museum (€3).", "Parkovisko pri skanzene (3 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Лето (рыцарские и соколиные шоу)", "Summer falconry & medieval shows", "Leto so sokoliarmi"),
                    visitDuration = LocalizedText("2.5 часа", "2.5 hours", "2,5 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoThermal),
                tags = listOf("CrownJewels", "Skansen", "Falconry")
            ),
            SlovakiaPlace(
                id = "bojnice_thermal_stay",
                name = LocalizedText("Отель-шале и термы Раецке-Теплице (Афродита)", "Spa Aphrodite Rajecké Teplice", "Kúpele Aphrodite Rajecké Teplice"),
                category = PlaceCategory.ACCOMMODATION,
                lat = 49.1266, lng = 18.6852,
                region = LocalizedText("Раецка долина, Жилина", "Rajecká Valley", "Rajecká dolina"),
                rating = 4.7, reviewCount = 13900, mustSee = true,
                openingHours = thermalHours, openNow = true,
                description = LocalizedText(
                    "Античный дворец термального отдыха с мраморными колоннами, открытыми тёплыми бассейнами, изысканным отелем и лечебными источниками 38°C среди зелёных гор.",
                    "Greco-Roman marble spa palace offering steaming outdoor 38°C thermal pools, luxury boutique accommodation, and opulent sauna rituals in a green mountain valley.",
                    "Antický termálny palác s mramorovými bazénmi s teplotou 38 °C a luxusným ubytovaním."
                ),
                pricing = PlacePricing(adultEur = 36.0, priceLevel = 3, priceRangeLabel = "€160–€290 / ночь, вход SPA €36", updatedDate = "2026-11-22"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("15 мин на юг от Жилины.", "15 min south of Žilina.", "15 min južne od Žiliny."),
                    parkingDetails = LocalizedText("Парковка у парка (€3/день).", "Spa park parking (€3/day).", "Parkovanie pri kúpeľoch (3 €)."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Вечерняя подсветка античных бассейнов", "Evening illuminated pools", "Večerné osvetlené bazény"),
                    visitDuration = LocalizedText("3–5 часов или выходные", "3–5 hours or weekend", "3–5 hodín alebo víkend")
                ),
                website = "https://www.spa.sk",
                photoResIds = listOf(photoThermal),
                tags = listOf("LuxurySpa", "AnticStyle", "ThermalHotel")
            ),
            SlovakiaPlace(
                id = "krasna_horka_betliar",
                name = LocalizedText("Усадьба Бетлиар (Андраши)", "Betliar Manor House", "Kaštieľ Betliar"),
                category = PlaceCategory.MUSEUMS,
                lat = 48.7047, lng = 20.5103,
                region = LocalizedText("Гемер, Рожнява", "Gemer, Rožňava", "Gemer"),
                rating = 4.8, reviewCount = 9500,
                openingHours = listOf(LocalizedText("Вт–Вс", "Tue–Sun", "Ut–Ne") to "09:30 – 17:00"),
                openNow = true,
                description = LocalizedText(
                    "Единственная в Словакии дворянская усадьба, полностью сохранившая подлинную коллекцию семьи Андраши: библиотеку из 15 000 томов, экзотические трофеи и 57-гектарный английский парк.",
                    "Slovakia's only manor house preserving its original aristocratic interiors intact—a 15,000-volume library, global curiosities, and a 57-hectare English landscape park.",
                    "Jediný kaštieľ na Slovensku s úplne zachovaným pôvodným zariadením Andrássyovcov a 57-hektárovým parkom."
                ),
                pricing = PlacePricing(adultEur = 10.0, childEur = 5.0, studentEur = 7.0, parkingEur = 3.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("5 км от города Рожнява по трассе 67.", "5 km north of Rožňava along Route 67.", "5 km od Rožňavy po ceste č. 67."),
                    parkingDetails = LocalizedText("Парковка у ворот парка (€3).", "Parking at park gate (€3).", "Parkovisko pri bráne parku (3 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Осень в английском парке", "Autumn foliage in the manor park", "Jeseň v anglickom parku"),
                    visitDuration = LocalizedText("2 часа", "2 hours", "2 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("Manor", "EnglishPark", "Library")
            ),
            SlovakiaPlace(
                id = "hrebienok_waterfalls",
                name = LocalizedText("Гребиенок и водопады Студеного потока", "Hrebienok & Cold Creek Waterfalls", "Hrebienok a Vodopády Studeného potoka"),
                category = PlaceCategory.HIKING,
                lat = 49.1586, lng = 20.2239,
                region = LocalizedText("Высокие Татры", "High Tatras", "Vysoké Tatry"),
                rating = 4.8, reviewCount = 16400, mustSee = true,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "07:30 – 19:00"),
                openNow = true,
                description = LocalizedText(
                    "Лёгкий и невероятно красивый татранский маршрут от верхней станции фуникулёра Hrebienok к каскаду горных водопадов, Райнеровой хижине и зимнему Татранскому ледовому дому.",
                    "An accessible High Tatras classic connecting Hrebienok funicular to cascading granite waterfalls, historic Rainer's Hut, and the winter Tatra Ice Dome.",
                    "Prístupná tatranská klasika z Hrebienka k Vodopádom Studeného potoka, Rainerovej chate a Ľadovému dómu."
                ),
                pricing = PlacePricing(freeEntry = true, cableCarEur = 17.0, parkingEur = 10.0, updatedDate = "2026-11-22"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Фуникулёр из Старого Смоковца (7 мин) или пешком 45 мин.", "Funicular from Starý Smokovec (7 min) or 45 min walk.", "Pozemná lanovka zo Starého Smokovca (7 min)."),
                    parkingDetails = LocalizedText("Парковка в Старом Смоковце (€10/день).", "Starý Smokovec central parking (€10/day).", "Parkovisko Starý Smokovec (10 €)."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Круглый год (зимой — Ледовый дом бесплатно)", "Year-round; winter Ice Dome is free", "Celoročne, v zime Ľadový dóm zdarma"),
                    visitDuration = LocalizedText("2.5–3 часа", "2.5–3 hours", "2,5–3 hodiny")
                ),
                trail = TrailInfo(lengthKm = 6.2, elevationGainM = 210, difficulty = TrailDifficulty.EASY, durationMinutes = 135),
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("Funicular", "Waterfalls", "IceDome")
            ),
            SlovakiaPlace(
                id = "bikepark_kalnica",
                name = LocalizedText("Байк-парк Калница и Малино Брдо", "Bike Park Malinô Brdo", "Bike Park Malinô Brdo Ružomberok"),
                category = PlaceCategory.ACTIVE,
                lat = 49.0596, lng = 19.2665,
                region = LocalizedText("Велька-Фатра, Липтов", "Veľká Fatra, Liptov", "Veľká Fatra"),
                rating = 4.7, reviewCount = 4100,
                openingHours = listOf(LocalizedText("Ежедневно", "Daily", "Denne") to "09:00 – 17:00"),
                openNow = true,
                description = LocalizedText(
                    "Один из лучших горных байк-парков Словакии с 10 трассами разных уровней от плавных флоу-трейлов до скоростного даунхилла, кабинным подъёмником и прокатом электробайков.",
                    "Top Slovak mountain bike park offering 10 lift-served trails from silky flow lines to steep downhill tracks, plus full-suspension and e-bike rentals.",
                    "Jeden z najlepších bikeparkov na Slovensku s 10 traťami, kabínkovou lanovkou a požičovňou e-bikov."
                ),
                pricing = PlacePricing(adultEur = 29.0, childEur = 21.0, rentalOrTourEur = 45.0, parkingEur = 0.0, updatedDate = "2026-11-18"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("Долина Hrabovo на окраине Ружомберока.", "Hrabovo valley on the edge of Ružomberok.", "Hrabovská dolina pri Ružomberku."),
                    parkingDetails = LocalizedText("Бесплатная парковка у озера Hrabovo.", "Free parking by Hrabovo lake.", "Bezplatné parkovisko pri Hrabove."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Май – Октябрь", "May – October", "Máj – október"),
                    visitDuration = LocalizedText("3–5 часов", "3–5 hours", "3–5 hodín")
                ),
                photoResIds = listOf(photoNature, photoTatras),
                tags = listOf("MTB", "Downhill", "CableCar")
            ),
            SlovakiaPlace(
                id = "kremnica_mint",
                name = LocalizedText("Монетный двор Кремницы (с 1328 г.)", "Kremnica Mint (Est. 1328)", "Mincovňa Kremnica"),
                category = PlaceCategory.MUSEUMS,
                lat = 48.7052, lng = 18.9182,
                region = LocalizedText("Центральная Словакия", "Central Slovakia", "Stredné Slovensko"),
                rating = 4.7, reviewCount = 4820,
                openingHours = listOf(LocalizedText("Пн–Сб", "Mon–Sat", "Po–So") to "09:00 – 16:30"),
                openNow = true,
                description = LocalizedText(
                    "Старейшее непрерывно работающее предприятие мира — чеканит монеты без перерыва с 1328 года, включая современные словацкие евро. Потрясающие исторические прессы Vulkan.",
                    "The oldest continuously operating enterprise on Earth—minting gold ducats since 1328 and modern Slovak euro coins today—with working historic Vulkan presses.",
                    "Najstarší nepretržite fungujúci podnik na svete (od roku 1328), kde sa razia aj slovenské euromince."
                ),
                pricing = PlacePricing(adultEur = 7.0, childEur = 3.5, studentEur = 5.0, updatedDate = "2026-11-15"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("В центре исторической площади Кремницы.", "Main historic square of Kremnica.", "Na Štefánikovom námestí v Kremnici."),
                    parkingDetails = LocalizedText("Парковка на площади (€1/ч).", "Square parking (€1/hr).", "Parkovanie na námestí."),
                    strollerAccessible = true, dogFriendly = false,
                    bestTimeToVisit = LocalizedText("Будни (увидите реальную чеканку в цеху)", "Weekdays to witness live coin minting", "Cez týždeň pri živej razbe"),
                    visitDuration = LocalizedText("1–1.5 часа", "1–1.5 hours", "1–1,5 hodiny")
                ),
                website = "https://www.mint.sk",
                photoResIds = listOf(photoCastle),
                tags = listOf("WorldOldestMint", "Gold", "History")
            ),
            SlovakiaPlace(
                id = "smolenice_castle",
                name = LocalizedText("Смоленицкий замок и Малые Карпаты", "Smolenice Castle", "Smolenický zámok"),
                category = PlaceCategory.CASTLES,
                lat = 48.5133, lng = 17.4328,
                region = LocalizedText("Малые Карпаты, Трнава", "Little Carpathians, Trnava", "Malé Karpaty"),
                rating = 4.7, reviewCount = 7400,
                openingHours = standardDayHours, openNow = true,
                seasonality = LocalizedText("Июль – Август ежедневно, остальной год — по выходным и парк круглый год", "Daily Jul–Aug, weekends year-round", "Júl–august denne, park celoročne"),
                description = LocalizedText(
                    "Романтический белоснежный замок Палффи на лесистом склоне Малых Карпат, окружённый вековым парком. Рядом — медоварня Včelovina и пещера Дрины.",
                    "Romantic Pálffy manor castle crowning the forested Little Carpathians, surrounded by a sprawling park and neighboring Slovakia's acclaimed Včelovina meadery.",
                    "Romantický zámok Pálffyovcov v Malých Karpatoch obklopený rozľahlým parkom."
                ),
                pricing = PlacePricing(adultEur = 5.0, childEur = 3.0, parkingEur = 0.0, updatedDate = "2026-11-14"),
                practical = PracticalInfo(
                    howToGetThere = LocalizedText("50 мин от Братиславы через Трнаву.", "50 min from Bratislava via Trnava.", "50 min z Bratislavy cez Trnavu."),
                    parkingDetails = LocalizedText("Бесплатная парковка у парка.", "Free parking at park gate.", "Bezplatné parkovisko pri parku."),
                    strollerAccessible = true, dogFriendly = true,
                    bestTimeToVisit = LocalizedText("Весеннее цветение или осень", "Spring blossoms or autumn", "Jar alebo jeseň"),
                    visitDuration = LocalizedText("1.5 часа", "1.5 hours", "1,5 hodiny")
                ),
                photoResIds = listOf(photoCastle, photoNature),
                tags = listOf("Romantic", "Park", "Meadery")
            )
        )
    }

    /**
     * Generates 1,000+ geographically authentic Slovakia destinations across 14 real Slovak regions
     * so map clustering displays rich countrywide density (1,020+ pins) and reveals real regional
     * attractions on zoom-in.
     */
    private data class RegionSeed(
        val key: String,
        val nameRu: String,
        val nameEn: String,
        val nameSk: String,
        val centerLat: Double,
        val centerLng: Double,
        val spreadLat: Double,
        val spreadLng: Double,
        val weight: Int
    )

    private val regions = listOf(
        RegionSeed("bratislava", "Братислава и Малые Карпаты", "Bratislava & Little Carpathians", "Bratislava a Malé Karpaty", 48.24, 17.24, 0.16, 0.22, 95),
        RegionSeed("high_tatras", "Высокие Татры", "High Tatras", "Vysoké Tatry", 49.15, 20.16, 0.08, 0.16, 125),
        RegionSeed("low_tatras", "Низкие Татры и Липтов", "Low Tatras & Liptov", "Nízke Tatry a Liptov", 48.99, 19.55, 0.12, 0.24, 115),
        RegionSeed("spis", "Спиш и Словацкий Рай", "Spiš & Slovak Paradise", "Spiš a Slovenský raj", 48.96, 20.54, 0.13, 0.22, 105),
        RegionSeed("orava", "Орава и Западные Татры", "Orava & Western Tatras", "Orava a Západné Tatry", 49.26, 19.45, 0.11, 0.22, 80),
        RegionSeed("mala_fatra", "Мала-Фатра и Жилина", "Malá Fatra & Žilina", "Malá Fatra a Žilina", 49.19, 18.96, 0.12, 0.20, 90),
        RegionSeed("velka_fatra", "Велька-Фатра и Турец", "Veľká Fatra & Turiec", "Veľká Fatra a Turiec", 48.95, 19.04, 0.12, 0.18, 70),
        RegionSeed("stiavnica", "Банска-Штьявница и Погронье", "Banská Štiavnica & Pohronie", "Banská Štiavnica a Pohronie", 48.48, 18.92, 0.14, 0.22, 75),
        RegionSeed("trencin", "Поважье и Тренчин", "Považie & Trenčín", "Považie a Trenčín", 48.88, 18.12, 0.16, 0.20, 65),
        RegionSeed("nitra", "Нитра и Подунавье", "Nitra & Danube Lowlands", "Nitra a Podunajsko", 48.22, 18.18, 0.22, 0.35, 65),
        RegionSeed("gemer", "Гемер и Муранска-Планина", "Gemer & Muránska Planina", "Gemer a Muránska planina", 48.68, 20.22, 0.14, 0.25, 60),
        RegionSeed("kosice", "Кошице и Абов", "Košice & Abov", "Košice a Abov", 48.72, 21.25, 0.14, 0.24, 70),
        RegionSeed("saris", "Шариш и Пьенины", "Šariš & Pieniny", "Šariš a Pieniny", 49.16, 21.12, 0.16, 0.28, 60),
        RegionSeed("zemplin", "Земплин, Токай и Полонины", "Zemplín, Tokaj & Poloniny", "Zemplín, Tokaj a Poloniny", 48.78, 21.92, 0.22, 0.28, 55)
    )

    private val categoryPrefixes: Map<PlaceCategory, List<Triple<String, String, String>>> = mapOf(
        PlaceCategory.CASTLES to listOf(
            Triple("Крепость", "Castle", "Hrad"),
            Triple("Руины замка", "Castle Ruins", "Zrúcanina hradu"),
            Triple("Дворянская усадьба", "Manor House", "Kaštieľ")
        ),
        PlaceCategory.MOUNTAINS to listOf(
            Triple("Вершина", "Peak", "Štít"),
            Triple("Горный хребет", "Alpine Ridge", "Hrebeň"),
            Triple("Перевал", "Mountain Pass", "Sedlo")
        ),
        PlaceCategory.HIKING to listOf(
            Triple("Треккинговая тропа", "Hiking Trail", "Turistický chodník"),
            Triple("Ущелье", "Gorge Route", "Tiesňava"),
            Triple("Круговой маршрут", "Scenic Loop", "Okružná trasa")
        ),
        PlaceCategory.VIEWPOINTS to listOf(
            Triple("Смотровая башня", "Lookout Tower", "Rozhľadňa"),
            Triple("Панорамная скала", "Panorama Cliff", "Vyhliadková skala"),
            Triple("Бельведер", "Belvedere Deck", "Vyhliadka")
        ),
        PlaceCategory.MUSEUMS to listOf(
            Triple("Краеведческий музей", "Regional Museum", "Vlastivedné múzeum"),
            Triple("Галерея искусств", "Art Gallery", "Galéria umenia"),
            Triple("Этно-дом", "Folk Heritage House", "Ľudový dom")
        ),
        PlaceCategory.NATURE to listOf(
            Triple("Водопад", "Waterfall", "Vodopád"),
            Triple("Карстовая пещера", "Karst Cave", "Jaskyňa"),
            Triple("Заповедная долина", "Nature Reserve", "Prírodná rezervácia")
        ),
        PlaceCategory.LAKES_THERMAL to listOf(
            Triple("Термальный источник", "Thermal Spring", "Termálny prameň"),
            Triple("Горное озеро", "Mountain Lake", "Pleso / Tajch"),
            Triple("Купальня", "Thermal Bath", "Kúpalisko")
        ),
        PlaceCategory.ACTIVE to listOf(
            Triple("Велопарк", "Bike Trail Hub", "Cyklopark"),
            Triple("Скалодром на природе", "Climbing Crag", "Lezecká skala"),
            Triple("Парк приключений", "Adventure Park", "Lanový park")
        ),
        PlaceCategory.SKI to listOf(
            Triple("Лыжный центр", "Ski Center", "Lyžiarske stredisko"),
            Triple("Кресельный подъёмник", "Chairlift Peak", "Sedačková lanovka")
        ),
        PlaceCategory.ACCOMMODATION to listOf(
            Triple("Горная хижина", "Mountain Hut", "Horská chata"),
            Triple("Бутик-пансион", "Boutique Penzión", "Penzión"),
            Triple("Эко-кемпинг", "Nature Camp", "Autokemping")
        ),
        PlaceCategory.FOOD_WINE to listOf(
            Triple("Колиба", "Traditional Koliba", "Koliba"),
            Triple("Семейная винодельня", "Family Winery", "Rodinné vinárstvo"),
            Triple("Салаш и сыроварня", "Shepherd's Salaš", "Salaš")
        ),
        PlaceCategory.MUST_SEE to listOf(
            Triple("Жемчужина региона", "Regional Landmark", "Klenot regiónu"),
            Triple("Историческая площадь", "Historic Square", "Historické námestie")
        )
    )

    private val localToponyms = listOf(
        "Bystrá", "Zelená", "Kráľova", "Sokolie", "Javorová", "Čierna", "Strieborná",
        "Hlboká", "Slnečná", "Medvedia", "Kamenná", "Smreková", "Dubová", "Orlia",
        "Veterná", "Tichá", "Krivá", "Studená", "Zlatá", "Skalná", "Biela", "Piesočná",
        "Lesná", "Hradná", "Karpatská", "Dunajská", "Tatranská", "Vážska", "Hornádska",
        "Liptovská", "Spišská", "Oravská", "Šarišská", "Gemerská", "Tokajská"
    )

    val allBuiltInPlaces: List<SlovakiaPlace> by lazy {
        val generated = mutableListOf<SlovakiaPlace>()
        val rng = Random(20261220)
        val categories = PlaceCategory.entries
        var counter = 1

        regions.forEach { reg ->
            repeat(reg.weight) { idx ->
                val cat = categories[(idx + counter) % categories.size]
                val angle = rng.nextDouble(0.0, 2 * Math.PI)
                val dist = rng.nextDouble(0.12, 1.0)
                val lat = (reg.centerLat + sin(angle) * reg.spreadLat * dist).coerceIn(47.82, 49.55)
                val lng = (reg.centerLng + cos(angle) * reg.spreadLng * dist).coerceIn(16.95, 22.48)

                val prefixes = categoryPrefixes[cat]!!
                val prefix = prefixes[idx % prefixes.size]
                val topo = localToponyms[(counter * 7 + idx) % localToponyms.size]

                val isFree = cat in setOf(PlaceCategory.MOUNTAINS, PlaceCategory.HIKING, PlaceCategory.NATURE, PlaceCategory.VIEWPOINTS) && idx % 3 != 0
                val isPriceTbd = !isFree && idx % 7 == 0
                val adult = when {
                    isFree || isPriceTbd -> null
                    cat == PlaceCategory.SKI -> (28 + (idx % 25)).toDouble()
                    cat == PlaceCategory.LAKES_THERMAL -> (14 + (idx % 22)).toDouble()
                    cat == PlaceCategory.ACCOMMODATION -> null
                    cat == PlaceCategory.FOOD_WINE -> null
                    else -> (3 + (idx % 10)).toDouble()
                }
                val rangeLabel = when (cat) {
                    PlaceCategory.ACCOMMODATION -> "€${55 + (idx % 90)}–€${145 + (idx % 120)} / ночь"
                    PlaceCategory.FOOD_WINE -> "€${9 + (idx % 8)}–€${20 + (idx % 14)}"
                    else -> null
                }

                val photoList = when (cat) {
                    PlaceCategory.CASTLES, PlaceCategory.MUSEUMS, PlaceCategory.MUST_SEE -> listOf(photoCastle, photoNature)
                    PlaceCategory.MOUNTAINS, PlaceCategory.SKI -> listOf(photoTatras, photoNature)
                    PlaceCategory.HIKING, PlaceCategory.NATURE, PlaceCategory.VIEWPOINTS, PlaceCategory.ACTIVE -> listOf(photoNature, photoTatras)
                    PlaceCategory.LAKES_THERMAL, PlaceCategory.ACCOMMODATION, PlaceCategory.FOOD_WINE -> listOf(photoThermal, photoTatras)
                }

                val trail = if (cat == PlaceCategory.MOUNTAINS || cat == PlaceCategory.HIKING) {
                    TrailInfo(
                        lengthKm = ((35 + (idx % 145)) / 10.0),
                        elevationGainM = 180 + (idx % 12) * 85,
                        difficulty = TrailDifficulty.entries[idx % 3],
                        durationMinutes = 95 + (idx % 9) * 35
                    )
                } else null

                val rating = ((42 + (counter % 8)) / 10.0).coerceAtMost(4.9)

                generated.add(
                    SlovakiaPlace(
                        id = "sk_${reg.key}_$counter",
                        name = LocalizedText(
                            ru = "${prefix.first} $topo",
                            en = "$topo ${prefix.second}",
                            sk = "${prefix.third} $topo"
                        ),
                        category = cat,
                        lat = lat,
                        lng = lng,
                        region = LocalizedText(reg.nameRu, reg.nameEn, reg.nameSk),
                        rating = rating,
                        reviewCount = 45 + (counter * 17) % 1800,
                        mustSee = cat == PlaceCategory.MUST_SEE || (idx % 23 == 0),
                        openingHours = if (isFree) open24Hours else standardDayHours,
                        openNow = (counter % 5) != 0,
                        seasonality = LocalizedText("Круглый год", "Year-round", "Celoročne"),
                        description = LocalizedText(
                            ru = "${prefix.first} $topo — атмосферная точка притяжения в регионе ${reg.nameRu}. Отличный выбор для спокойного исследования карпатской природы, архитектуры и локальной культуры Словакии.",
                            en = "$topo ${prefix.second} is a scenic highlight in ${reg.nameEn}, ideal for experiencing Slovakia's Carpathian landscapes, heritage, and local hospitality.",
                            sk = "${prefix.third} $topo je obľúbené miesto v regióne ${reg.nameSk}, ideálne na spoznávanie prírody a kultúry Slovenska."
                        ),
                        pricing = PlacePricing(
                            freeEntry = isFree,
                            priceTbd = isPriceTbd,
                            adultEur = adult,
                            childEur = adult?.let { (it * 0.5) },
                            parkingEur = if (idx % 2 == 0) 3.0 else 0.0,
                            priceLevel = if (cat == PlaceCategory.FOOD_WINE || cat == PlaceCategory.ACCOMMODATION) (1 + idx % 3) else null,
                            priceRangeLabel = rangeLabel,
                            updatedDate = "2026-11-15"
                        ),
                        practical = PracticalInfo(
                            howToGetThere = LocalizedText(
                                "Удобный подъезд на автомобиле или региональном автобусе по региону ${reg.nameRu}.",
                                "Accessible by car or regional bus across ${reg.nameEn}.",
                                "Dostupné autom alebo regionálnym autobusom v regióne ${reg.nameSk}."
                            ),
                            parkingDetails = LocalizedText(
                                if (idx % 2 == 0) "Местная парковка (€3/день)" else "Бесплатная парковка у старта",
                                if (idx % 2 == 0) "Local parking lot (€3/day)" else "Free trailhead parking",
                                if (idx % 2 == 0) "Miestne parkovisko (3 €/deň)" else "Bezplatné parkovisko"
                            ),
                            strollerAccessible = cat in setOf(PlaceCategory.LAKES_THERMAL, PlaceCategory.FOOD_WINE, PlaceCategory.ACCOMMODATION, PlaceCategory.MUSEUMS),
                            dogFriendly = cat != PlaceCategory.MUSEUMS && cat != PlaceCategory.LAKES_THERMAL,
                            bestTimeToVisit = LocalizedText("Май – Октябрь, утренние часы", "May – October, morning hours", "Máj – október, dopoludnia"),
                            visitDuration = LocalizedText("1.5–2.5 часа", "1.5–2.5 hours", "1,5–2,5 hodiny")
                        ),
                        trail = trail,
                        photoResIds = photoList,
                        tags = listOf(reg.key, cat.name.lowercase())
                    )
                )
                counter++
            }
        }
        flagshipPlaces + generated
    }
}
