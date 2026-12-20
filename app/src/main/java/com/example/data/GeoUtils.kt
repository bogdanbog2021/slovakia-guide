package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.PlaceCategory
import com.example.model.PlacePricing
import com.example.model.SlovakiaPlace
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import kotlin.math.*

data class ImportedPoint(
    val name: String,
    val lat: Double,
    val lng: Double,
    val category: PlaceCategory,
    val description: String
)

object GeoUtils {
    const val SLOVAKIA_CENTER_LAT = 48.72
    const val SLOVAKIA_CENTER_LNG = 19.65

    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatDistance(km: Double, lang: AppLanguage): String {
        val unitKm = AppStrings.t(lang, "км", "km", "km")
        val unitM = AppStrings.t(lang, "м", "m", "m")
        return if (km < 1.0) "${(km * 1000).toInt()} $unitM"
        else if (km < 10.0) String.format("%.1f %s", km, unitKm)
        else "${km.roundToInt()} $unitKm"
    }

    /** Nearest-neighbor TSP heuristic optimizing stop order from west-to-east or start location */
    fun optimizeOrder(places: List<SlovakiaPlace>): List<SlovakiaPlace> {
        if (places.size <= 2) return places
        val remaining = places.toMutableList()
        val ordered = mutableListOf<SlovakiaPlace>()
        // Start from the westernmost point (typical Bratislava/Vienna approach)
        val first = remaining.minBy { it.lng }
        ordered.add(first)
        remaining.remove(first)
        while (remaining.isNotEmpty()) {
            val last = ordered.last()
            val next = remaining.minBy { haversineKm(last.lat, last.lng, it.lat, it.lng) }
            ordered.add(next)
            remaining.remove(next)
        }
        return ordered
    }

    fun totalRouteKm(places: List<SlovakiaPlace>): Double {
        if (places.size < 2) return 0.0
        var total = 0.0
        for (i in 0 until places.lastIndex) {
            // Multiply straight-line haversine by 1.28 road curvature factor in Carpathian terrain
            total += haversineKm(places[i].lat, places[i].lng, places[i + 1].lat, places[i + 1].lng) * 1.28
        }
        return total
    }

    fun estimateDriveMinutes(km: Double): Int = ((km / 64.0) * 60.0).roundToInt()

    // --- GOOGLE MAPS DEEP LINKS ---

    fun openSingleNavigation(context: Context, place: SlovakiaPlace) {
        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lng}&travelmode=driving"
        )
        launchUri(context, uri)
    }

    fun openPlaceInGoogleMaps(context: Context, place: SlovakiaPlace, lang: AppLanguage) {
        val query = URLEncoder.encode("${place.name.get(lang)}, Slovakia", "UTF-8")
        val uri = if (place.googlePlaceId.isNotBlank()) {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$query&query_place_id=${place.googlePlaceId}")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.lat},${place.lng}")
        }
        launchUri(context, uri)
    }

    fun openMultiStopRouteInGoogleMaps(context: Context, stops: List<SlovakiaPlace>) {
        if (stops.isEmpty()) return
        if (stops.size == 1) {
            openSingleNavigation(context, stops.first())
            return
        }
        val origin = "${stops.first().lat},${stops.first().lng}"
        val dest = "${stops.last().lat},${stops.last().lng}"
        val waypoints = stops.drop(1).dropLast(1).take(8).joinToString("|") { "${it.lat},${it.lng}" }
        val url = buildString {
            append("https://www.google.com/maps/dir/?api=1")
            append("&origin=$origin")
            append("&destination=$dest")
            if (waypoints.isNotBlank()) {
                append("&waypoints=${URLEncoder.encode(waypoints, "UTF-8")}")
            }
            append("&travelmode=driving")
        }
        launchUri(context, Uri.parse(url))
    }

    fun openExternalUrl(context: Context, url: String) {
        val normalized = if (url.startsWith("http")) url else "https://$url"
        launchUri(context, Uri.parse(normalized))
    }

    fun dialPhone(context: Context, phone: String) {
        launchUri(context, Uri.parse("tel:$phone"))
    }

    fun sharePlaceLink(context: Context, place: SlovakiaPlace, lang: AppLanguage) {
        val text = buildString {
            append(place.name.get(lang))
            append(" (${place.region.get(lang)})\n")
            append(place.pricing.shortBadge(lang))
            append(" • ★ ${place.rating}\n")
            append("https://www.google.com/maps/search/?api=1&query=${place.lat},${place.lng}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, place.name.get(lang))
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, AppStrings.shareAction(lang)))
    }

    private fun launchUri(context: Context, uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Gracefully ignore if no browser/maps activity is installed
        }
    }

    // --- KML & GPX EXPORTS ---

    fun exportPlacesToKmlAndShare(
        context: Context,
        places: List<SlovakiaPlace>,
        title: String,
        lang: AppLanguage
    ): Boolean {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "slovakia_guide_export.kml")
            val kml = buildString {
                appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                appendLine("""<kml xmlns="http://www.opengis.net/kml/2.2">""")
                appendLine("  <Document>")
                appendLine("    <name>${escapeXml(title)}</name>")
                places.forEach { p ->
                    appendLine("    <Placemark>")
                    appendLine("      <name>${escapeXml(p.name.get(lang))}</name>")
                    appendLine("      <description>${escapeXml("${p.category.label.get(lang)} | ${p.pricing.shortBadge(lang)} | ${p.description.get(lang)}")}</description>")
                    appendLine("      <Point><coordinates>${p.lng},${p.lat},0</coordinates></Point>")
                    appendLine("    </Placemark>")
                }
                appendLine("  </Document>")
                appendLine("</kml>")
            }
            file.writeText(kml)
            shareExportedFile(context, file, "application/vnd.google-earth.kml+xml", title)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportTrailGpxAndShare(context: Context, place: SlovakiaPlace, lang: AppLanguage): Boolean {
        val trail = place.trail ?: return false
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "${place.id}_trail.gpx")
            val pts = if (trail.waypoints.isNotEmpty()) trail.waypoints else listOf(
                place.lat - 0.012 to place.lng - 0.015,
                place.lat - 0.005 to place.lng - 0.006,
                place.lat to place.lng
            )
            val gpx = buildString {
                appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                appendLine("""<gpx version="1.1" creator="SlovakiaGuide">""")
                appendLine("  <trk>")
                appendLine("    <name>${escapeXml(place.name.get(lang))}</name>")
                appendLine("    <trkseg>")
                pts.forEachIndexed { idx, (la, ln) ->
                    val ele = 650 + (idx * (trail.elevationGainM / max(1, pts.size)))
                    appendLine("""      <trkpt lat="$la" lon="$ln"><ele>$ele</ele></trkpt>""")
                }
                appendLine("    </trkseg>")
                appendLine("  </trk>")
                appendLine("</gpx>")
            }
            file.writeText(gpx)
            shareExportedFile(context, file, "application/gpx+xml", "${place.name.get(lang)}.gpx")
            true
        } catch (_: Exception) {
            false
        }
    }

    // --- PDF TRIP PLAN EXPORT ---

    fun exportTripPlanPdfAndShare(
        context: Context,
        groupedStops: Map<Int, List<SlovakiaPlace>>,
        totalKm: Double,
        totalBudgetEur: Double,
        lang: AppLanguage
    ): Boolean {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = AndroidColor.rgb(181, 86, 34)
                textSize = 22f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                color = AndroidColor.rgb(60, 50, 45)
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val dayPaint = Paint().apply {
                color = AndroidColor.rgb(30, 25, 22)
                textSize = 15f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = AndroidColor.rgb(45, 40, 38)
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }

            var y = 52f
            canvas.drawText(AppStrings.tripPlannerTitle(lang) + " — Slovakia Guide", 40f, y, titlePaint)
            y += 24f
            val driveMins = estimateDriveMinutes(totalKm)
            val summary = "${totalKm.roundToInt()} km  •  ~${driveMins / 60}h ${driveMins % 60}m  •  €${PlacePricing.formatEur(totalBudgetEur)}"
            canvas.drawText(summary, 40f, y, subPaint)
            y += 28f

            groupedStops.toSortedMap().forEach { (day, stops) ->
                if (y > 760f) return@forEach
                val dayLabel = AppStrings.t(lang, "День $day", "Day $day", "Deň $day")
                canvas.drawText(dayLabel, 40f, y, dayPaint)
                y += 18f
                stops.forEachIndexed { idx, place ->
                    if (y > 790f) return@forEachIndexed
                    val line = "${idx + 1}. ${place.name.get(lang)} (${place.region.get(lang)}) — ${place.pricing.shortBadge(lang)}"
                    canvas.drawText(line.take(86), 52f, y, bodyPaint)
                    y += 16f
                }
                y += 12f
            }

            document.finishPage(page)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "slovakia_trip_plan.pdf")
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()

            shareExportedFile(context, file, "application/pdf", "Slovakia Trip Plan PDF")
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun shareExportedFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    // --- KML / CSV IMPORTER ---

    fun parseImportedFile(content: String): List<ImportedPoint> {
        val trimmed = content.trim()
        if (trimmed.contains("<kml", ignoreCase = true) || trimmed.contains("<Placemark", ignoreCase = true)) {
            return parseKml(trimmed)
        }
        return parseCsv(trimmed)
    }

    private fun parseKml(xml: String): List<ImportedPoint> {
        val results = mutableListOf<ImportedPoint>()
        val placemarkRegex = Regex("<Placemark[^>]*>(.*?)</Placemark>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val nameRegex = Regex("<name>(.*?)</name>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val descRegex = Regex("<description>(.*?)</description>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val coordRegex = Regex("<coordinates>(.*?)</coordinates>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

        placemarkRegex.findAll(xml).forEach { match ->
            val block = match.groupValues[1]
            val name = nameRegex.find(block)?.groupValues?.get(1)?.replace(Regex("<!\\[CDATA\\[|\\]\\]>"), "")?.trim() ?: "Imported Point"
            val desc = descRegex.find(block)?.groupValues?.get(1)?.replace(Regex("<!\\[CDATA\\[|\\]\\]>"), "")?.trim() ?: ""
            val coordStr = coordRegex.find(block)?.groupValues?.get(1)?.trim() ?: return@forEach
            val parts = coordStr.split(Regex("\\s+")).firstOrNull()?.split(",") ?: return@forEach
            if (parts.size >= 2) {
                val lng = parts[0].trim().toDoubleOrNull()
                val lat = parts[1].trim().toDoubleOrNull()
                if (lat != null && lng != null && lat in 47.0..50.5 && lng in 16.0..23.0) {
                    results.add(ImportedPoint(name, lat, lng, PlaceCategory.MUST_SEE, desc))
                }
            }
        }
        return results
    }

    private fun parseCsv(csv: String): List<ImportedPoint> {
        val results = mutableListOf<ImportedPoint>()
        csv.lines().forEachIndexed { idx, line ->
            val cols = line.split(",", ";").map { it.trim().trim('"') }
            if (cols.size >= 3) {
                val lat = cols[1].toDoubleOrNull()
                val lng = cols[2].toDoubleOrNull()
                if (lat != null && lng != null && lat in 47.0..50.5 && lng in 16.0..23.0) {
                    val cat = PlaceCategory.fromKey(cols.getOrNull(3))
                    val desc = cols.getOrNull(4) ?: ""
                    results.add(ImportedPoint(cols[0].ifBlank { "Pin #${idx + 1}" }, lat, lng, cat, desc))
                }
            }
        }
        return results
    }

    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
