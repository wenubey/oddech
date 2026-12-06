package com.wenubey.oddech.feature.map

import androidx.compose.ui.geometry.Offset
import com.wenubey.oddech.core.model.GeoPoint
import kotlin.math.min

/**
 * Screen ↔ geographic coordinates for the map: Poland fitted into [width]×[height] with [padding],
 * then scaled by [zoom] and moved by [pan] (screen = fitted × zoom + pan).
 */
internal class MapViewport(
    private val bounds: PlaneBounds,
    private val width: Float,
    private val height: Float,
    private val padding: Float,
    val zoom: Float = 1f,
    val pan: Offset = Offset.Zero,
) {
    private val fit = min((width - 2 * padding) / bounds.width, (height - 2 * padding) / bounds.height)
    private val originX = (width - bounds.width * fit) / 2 - bounds.minX * fit
    private val originY = (height - bounds.height * fit) / 2 - bounds.minY * fit

    fun toScreen(longitude: Double, latitude: Double): Offset = Offset(
        ((PolandProjection.x(longitude) * fit + originX) * zoom + pan.x).toFloat(),
        ((PolandProjection.y(latitude) * fit + originY) * zoom + pan.y).toFloat(),
    )

    fun toScreen(point: GeoPoint): Offset = toScreen(point.longitude, point.latitude)

    fun toGeo(screen: Offset): GeoPoint = GeoPoint(
        latitude = PolandProjection.latitude(((screen.y - pan.y) / zoom - originY) / fit),
        longitude = PolandProjection.longitude(((screen.x - pan.x) / zoom - originX) / fit),
    )

    /** Zooms by [factor] keeping [focus] in place; zoom stays within 1–[MAX_ZOOM] and the map on screen. */
    fun zoomedBy(factor: Float, focus: Offset): MapViewport {
        val newZoom = (zoom * factor).coerceIn(1f, MAX_ZOOM)
        val newPan = focus - (focus - pan) * (newZoom / zoom)
        return copy(zoom = newZoom, pan = newPan)
    }

    fun pannedBy(delta: Offset): MapViewport = copy(pan = pan + delta)

    private fun copy(zoom: Float, pan: Offset = this.pan): MapViewport {
        // At zoom z the fitted map spans z × the view; keep the view inside it.
        val clamped = Offset(pan.x.coerceIn(width * (1 - zoom), 0f), pan.y.coerceIn(height * (1 - zoom), 0f))
        return MapViewport(bounds, width, height, padding, zoom, clamped)
    }

    private fun copy(pan: Offset): MapViewport = copy(zoom, pan)

    companion object {
        const val MAX_ZOOM = 8f
    }
}
