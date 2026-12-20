package com.example.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.MapLayerType
import com.example.model.SlovakiaPlace
import com.example.ui.components.CategoryPinIcon
import com.example.ui.theme.BurntOchrePrimary
import com.example.viewmodel.MapViewport
import kotlin.math.*

private const val TILE_SIZE = 256.0
private const val MIN_ZOOM = 6.2f
private const val MAX_ZOOM = 15.5f

// Web Mercator helpers
private fun lngToWorldX(lng: Double, zoom: Float): Double =
    ((lng + 180.0) / 360.0) * TILE_SIZE * 2.0.pow(zoom.toDouble())

private fun latToWorldY(lat: Double, zoom: Float): Double {
    val rad = Math.toRadians(lat.coerceIn(-85.0511, 85.0511))
    val sinLat = sin(rad)
    val y = 0.5 - ln((1 + sinLat) / (1 - sinLat)) / (4 * PI)
    return y * TILE_SIZE * 2.0.pow(zoom.toDouble())
}

private fun worldXToLng(worldX: Double, zoom: Float): Double =
    (worldX / (TILE_SIZE * 2.0.pow(zoom.toDouble()))) * 360.0 - 180.0

private fun worldYToLat(worldY: Double, zoom: Float): Double {
    val n = PI - 2.0 * PI * (worldY / (TILE_SIZE * 2.0.pow(zoom.toDouble())))
    return Math.toDegrees(atan(sinh(n)))
}

private sealed interface MapClusterNode {
    val screenX: Float
    val screenY: Float

    data class Single(
        val place: SlovakiaPlace,
        override val screenX: Float,
        override val screenY: Float
    ) : MapClusterNode

    data class Cluster(
        val places: List<SlovakiaPlace>,
        val avgLat: Double,
        val avgLng: Double,
        override val screenX: Float,
        override val screenY: Float
    ) : MapClusterNode
}

// Simplified Slovakia border outline (lat, lng) for crisp vector underlay & orientation
private val slovakiaBorderCoords = listOf(
    48.14 to 16.97, 48.35 to 16.85, 48.68 to 16.95, 48.88 to 17.40,
    49.08 to 18.02, 49.45 to 18.42, 49.55 to 18.95, 49.40 to 19.48,
    49.25 to 20.15, 49.40 to 20.65, 49.36 to 21.35, 49.12 to 22.15,
    49.08 to 22.56, 48.42 to 22.14, 48.34 to 21.72, 48.55 to 21.18,
    48.46 to 20.42, 48.18 to 19.80, 48.07 to 18.80, 47.76 to 18.12,
    47.85 to 17.45, 48.02 to 17.12, 48.14 to 16.97
)

@Composable
fun SlovakiaInteractiveMap(
    places: List<SlovakiaPlace>,
    favoriteIds: Set<String>,
    selectedPlaceId: String?,
    mapLayer: MapLayerType,
    viewport: MapViewport,
    userLocation: Pair<Double, Double>?,
    onViewportChanged: (MapViewport) -> Unit,
    onPlaceSelected: (SlovakiaPlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // Keep latest viewport in a state reference for fluid gesture dragging
    val currentViewport by rememberUpdatedState(viewport)

    fun buildViewport(lat: Double, lng: Double, zoom: Float, size: IntSize): MapViewport {
        val clampedZoom = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        val clampedLat = lat.coerceIn(47.2, 50.2)
        val clampedLng = lng.coerceIn(16.2, 23.2)
        if (size.width == 0 || size.height == 0) {
            return MapViewport(clampedLat, clampedLng, clampedZoom)
        }
        val cx = lngToWorldX(clampedLng, clampedZoom)
        val cy = latToWorldY(clampedLat, clampedZoom)
        val minLng = worldXToLng(cx - size.width / 2.0, clampedZoom)
        val maxLng = worldXToLng(cx + size.width / 2.0, clampedZoom)
        val maxLat = worldYToLat(cy - size.height / 2.0, clampedZoom)
        val minLat = worldYToLat(cy + size.height / 2.0, clampedZoom)
        return MapViewport(clampedLat, clampedLng, clampedZoom, minLat, maxLat, minLng, maxLng)
    }

    // Recompute bbox whenever canvas size changes
    LaunchedEffect(canvasSize) {
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            val next = buildViewport(currentViewport.centerLat, currentViewport.centerLng, currentViewport.zoom, canvasSize)
            if (next != currentViewport) {
                onViewportChanged(next)
            }
        }
    }

    val bgBrush = remember(mapLayer) {
        when (mapLayer) {
            MapLayerType.SATELLITE -> Brush.verticalGradient(listOf(Color(0xFF0E1A16), Color(0xFF13221C), Color(0xFF0C1513)))
            MapLayerType.STANDARD -> Brush.verticalGradient(listOf(Color(0xFFDDD8CE), Color(0xFFE5E0D6)))
            MapLayerType.TERRAIN -> Brush.verticalGradient(listOf(Color(0xFF222E24), Color(0xFF2D392B)))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .onSizeChanged { canvasSize = it }
            .testTag("slovakia_interactive_map")
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoomChange, _ ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTransformGestures
                    val vp = currentViewport
                    val newZoom = (vp.zoom + ln(zoomChange.coerceIn(0.5f, 2f)) / ln(2f)).coerceIn(MIN_ZOOM, MAX_ZOOM)

                    val oldCenterX = lngToWorldX(vp.centerLng, vp.zoom)
                    val oldCenterY = latToWorldY(vp.centerLat, vp.zoom)

                    // Apply pan offset in current zoom world coordinates
                    val pannedWorldX = oldCenterX - pan.x
                    val pannedWorldY = oldCenterY - pan.y

                    // Anchor zoom gently around pinch centroid
                    val dxFromCenter = centroid.x - canvasSize.width / 2f
                    val dyFromCenter = centroid.y - canvasSize.height / 2f
                    val scaleRatio = 2.0.pow((newZoom - vp.zoom).toDouble())
                    val newCenterX = pannedWorldX * scaleRatio + dxFromCenter * (scaleRatio - 1.0)
                    val newCenterY = pannedWorldY * scaleRatio + dyFromCenter * (scaleRatio - 1.0)

                    val newLat = worldYToLat(newCenterY, newZoom)
                    val newLng = worldXToLng(newCenterX, newZoom)
                    onViewportChanged(buildViewport(newLat, newLng, newZoom, canvasSize))
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        if (canvasSize.width == 0) return@detectTapGestures
                        val vp = currentViewport
                        val newZoom = (vp.zoom + 1.4f).coerceIn(MIN_ZOOM, MAX_ZOOM)
                        val cx = lngToWorldX(vp.centerLng, vp.zoom) + (tapOffset.x - canvasSize.width / 2.0) * 0.45
                        val cy = latToWorldY(vp.centerLat, vp.zoom) + (tapOffset.y - canvasSize.height / 2.0) * 0.45
                        onViewportChanged(buildViewport(worldYToLat(cy, vp.zoom), worldXToLng(cx, vp.zoom), newZoom, canvasSize))
                    }
                )
            }
    ) {
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            val tileZoom = viewport.zoom.roundToInt().coerceIn(6, 15)
            val scaleFactor = 2.0.pow((viewport.zoom - tileZoom).toDouble())
            val renderedTilePx = (TILE_SIZE * scaleFactor)

            val centerWorldXAtTileZ = lngToWorldX(viewport.centerLng, tileZoom.toFloat())
            val centerWorldYAtTileZ = latToWorldY(viewport.centerLat, tileZoom.toFloat())

            val halfWAtTileZ = (canvasSize.width / 2.0) / scaleFactor
            val halfHAtTileZ = (canvasSize.height / 2.0) / scaleFactor

            val maxTileIndex = (1 shl tileZoom) - 1
            val minTileX = floor((centerWorldXAtTileZ - halfWAtTileZ) / TILE_SIZE).toInt().coerceIn(0, maxTileIndex)
            val maxTileX = floor((centerWorldXAtTileZ + halfWAtTileZ) / TILE_SIZE).toInt().coerceIn(0, maxTileIndex)
            val minTileY = floor((centerWorldYAtTileZ - halfHAtTileZ) / TILE_SIZE).toInt().coerceIn(0, maxTileIndex)
            val maxTileY = floor((centerWorldYAtTileZ + halfHAtTileZ) / TILE_SIZE).toInt().coerceIn(0, maxTileIndex)

            val tileSizeDp = with(density) { ceil(renderedTilePx).toInt().toDp() + 1.dp }

            // 1. Live Slippy Map Tiles (Satellite / Standard / Terrain)
            for (tx in minTileX..maxTileX) {
                for (ty in minTileY..maxTileY) {
                    val leftPx = ((tx * TILE_SIZE - centerWorldXAtTileZ) * scaleFactor + canvasSize.width / 2.0).roundToInt()
                    val topPx = ((ty * TILE_SIZE - centerWorldYAtTileZ) * scaleFactor + canvasSize.height / 2.0).roundToInt()
                    val tileUrl = remember(mapLayer, tileZoom, tx, ty) {
                        when (mapLayer) {
                            MapLayerType.SATELLITE ->
                                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$tileZoom/$ty/$tx"
                            MapLayerType.STANDARD ->
                                "https://a.basemaps.cartocdn.com/rastertiles/voyager/$tileZoom/$tx/$ty.png"
                            MapLayerType.TERRAIN ->
                                "https://a.tile.opentopomap.org/$tileZoom/$tx/$ty.png"
                        }
                    }

                    val tileRequest = remember(tileUrl) {
                        ImageRequest.Builder(context)
                            .data(tileUrl)
                            .addHeader("User-Agent", "SlovakiaGuideAndroid/1.0")
                            .crossfade(false)
                            .build()
                    }

                    AsyncImage(
                        model = tileRequest,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset { IntOffset(leftPx, topPx) }
                            .size(tileSizeDp)
                    )
                }
            }

            // 2. Crisp Slovakia Border Contour & User Location Pulse Overlay
            val centerX = lngToWorldX(viewport.centerLng, viewport.zoom)
            val centerY = latToWorldY(viewport.centerLat, viewport.zoom)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path()
                slovakiaBorderCoords.forEachIndexed { idx, (la, ln) ->
                    val sx = (lngToWorldX(ln, viewport.zoom) - centerX + size.width / 2.0).toFloat()
                    val sy = (latToWorldY(la, viewport.zoom) - centerY + size.height / 2.0).toFloat()
                    if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                }
                val borderTint = if (mapLayer == MapLayerType.STANDARD) {
                    Color(0xFFB55622).copy(alpha = 0.72f)
                } else {
                    Color(0xFFFFB77C).copy(alpha = 0.65f)
                }
                drawPath(path = path, color = borderTint, style = Stroke(width = 3.5f))

                // User GPS pulse indicator
                if (userLocation != null) {
                    val ux = (lngToWorldX(userLocation.second, viewport.zoom) - centerX + size.width / 2.0).toFloat()
                    val uy = (latToWorldY(userLocation.first, viewport.zoom) - centerY + size.height / 2.0).toFloat()
                    if (ux in -40f..(size.width + 40f) && uy in -40f..(size.height + 40f)) {
                        drawCircle(Color(0xFF42A5F5).copy(alpha = 0.25f), radius = 34f, center = Offset(ux, uy))
                        drawCircle(Color.White, radius = 14f, center = Offset(ux, uy))
                        drawCircle(Color(0xFF1E88E5), radius = 9.5f, center = Offset(ux, uy))
                    }
                }
            }

            // 3. Spatial Grid Clustering of 1,000+ Places (Fast O(N) screen-space clustering)
            val clusterCellPx = with(density) { 54.dp.toPx() }
            val nodes = remember(places, viewport, canvasSize, selectedPlaceId) {
                val buckets = HashMap<Long, MutableList<Pair<SlovakiaPlace, Offset>>>()
                val pad = 48f
                val w = canvasSize.width.toFloat()
                val h = canvasSize.height.toFloat()

                for (p in places) {
                    val sx = (lngToWorldX(p.lng, viewport.zoom) - centerX + w / 2.0).toFloat()
                    val sy = (latToWorldY(p.lat, viewport.zoom) - centerY + h / 2.0).toFloat()
                    if (sx < -pad || sx > w + pad || sy < -pad || sy > h + pad) continue

                    // Never cluster the currently selected pin
                    if (p.id == selectedPlaceId || viewport.zoom >= 13.5f) {
                        val uniqueKey = -1_000_000L - p.id.hashCode().toLong()
                        buckets.getOrPut(uniqueKey) { mutableListOf() }.add(p to Offset(sx, sy))
                    } else {
                        val gx = floor(sx / clusterCellPx).toLong()
                        val gy = floor(sy / clusterCellPx).toLong()
                        val key = (gx shl 32) xor (gy and 0xFFFFFFFFL)
                        buckets.getOrPut(key) { mutableListOf() }.add(p to Offset(sx, sy))
                    }
                }

                buckets.values.map { list ->
                    if (list.size == 1) {
                        val (place, pt) = list.first()
                        MapClusterNode.Single(place, pt.x, pt.y)
                    } else {
                        val avgX = list.map { it.second.x }.average().toFloat()
                        val avgY = list.map { it.second.y }.average().toFloat()
                        val avgLat = list.map { it.first.lat }.average()
                        val avgLng = list.map { it.first.lng }.average()
                        MapClusterNode.Cluster(list.map { it.first }, avgLat, avgLng, avgX, avgY)
                    }
                }
            }

            // 4. Render Cluster Bubbles & Colored Category Pins (enforcing 48.dp touch targets!)
            val touchHalfPx = with(density) { 24.dp.roundToPx() }
            nodes.forEach { node ->
                when (node) {
                    is MapClusterNode.Cluster -> {
                        val count = node.places.size
                        val visualSize = when {
                            count >= 100 -> 46.dp
                            count >= 25 -> 42.dp
                            else -> 38.dp
                        }
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        node.screenX.roundToInt() - touchHalfPx,
                                        node.screenY.roundToInt() - touchHalfPx
                                    )
                                }
                                .size(48.dp)
                                .clickable {
                                    val targetZoom = (viewport.zoom + 2.1f).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                    onViewportChanged(buildViewport(node.avgLat, node.avgLng, targetZoom, canvasSize))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(visualSize)
                                    .shadow(6.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(BurntOchrePrimary, Color(0xFF9E4416))
                                        )
                                    )
                                    .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (count > 999) "999+" else count.toString(),
                                    color = Color.White,
                                    fontSize = if (count >= 100) 12.sp else 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    is MapClusterNode.Single -> {
                        val isSel = node.place.id == selectedPlaceId
                        val isFav = node.place.id in favoriteIds
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        node.screenX.roundToInt() - touchHalfPx,
                                        node.screenY.roundToInt() - touchHalfPx
                                    )
                                }
                                .size(48.dp)
                                .testTag("map_pin_${node.place.id}")
                                .clickable { onPlaceSelected(node.place) },
                            contentAlignment = Alignment.Center
                        ) {
                            CategoryPinIcon(
                                category = node.place.category,
                                size = if (isSel) 40.dp else 32.dp,
                                isFavorite = isFav,
                                isSelected = isSel
                            )
                        }
                    }
                }
            }
        }
    }
}
