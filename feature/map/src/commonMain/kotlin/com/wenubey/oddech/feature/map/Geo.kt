package com.wenubey.oddech.feature.map

import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.feature.map.generated.resources.Res
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.PI
import kotlin.math.cos

/** A voivodeship outline. [ring] holds longitude, latitude pairs (closed: last point equals the first). */
class Region(val name: String, val ring: DoubleArray) {

    /** Ray casting: whether [point] lies inside the outline. */
    fun contains(point: GeoPoint): Boolean {
        val x = point.longitude
        val y = point.latitude
        var inside = false
        var j = ring.size - 2
        for (i in ring.indices step 2) {
            val xi = ring[i]; val yi = ring[i + 1]
            val xj = ring[j]; val yj = ring[j + 1]
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
            j = i
        }
        return inside
    }
}

@Serializable
private class RegionJson(val name: String, val ring: List<Double>)

private val json = Json { ignoreUnknownKeys = true }

internal fun parseRegions(text: String): List<Region> =
    json.decodeFromString<List<RegionJson>>(text).map { Region(it.name, it.ring.toDoubleArray()) }

/** Poland's 16 voivodeships, simplified from Natural Earth (see design/geo/voivodeships.py). */
suspend fun loadVoivodeships(): List<Region> = parseRegions(Res.readBytes("files/voivodeships.json").decodeToString())

/**
 * The level a region is coloured with: the median of its stations' levels, rounding towards the worse
 * one. A median is not pulled to an extreme by one busy-road station, unlike the worst level.
 */
fun regionLevel(levels: List<AirQualityLevel>): AirQualityLevel {
    val known = levels.filter { it != AirQualityLevel.NO_DATA }.sortedBy { it.value }
    return if (known.isEmpty()) AirQualityLevel.NO_DATA else known[known.size / 2]
}

/**
 * Maps longitude/latitude to a flat plane where Poland keeps its shape: an equirectangular projection
 * with longitudes shortened by cos(latitude) at the country's middle. Units are arbitrary;
 * the screen fits them with [fit].
 */
internal object PolandProjection {
    private const val MIDDLE_LATITUDE = 52.0
    private val lonScale = cos(MIDDLE_LATITUDE * PI / 180)

    fun x(longitude: Double): Double = longitude * lonScale
    fun y(latitude: Double): Double = -latitude
    fun longitude(x: Double): Double = x / lonScale
    fun latitude(y: Double): Double = -y
}

/** Plane bounds of all regions, for fitting the map to the screen. */
internal data class PlaneBounds(val minX: Double, val minY: Double, val maxX: Double, val maxY: Double) {
    val width get() = maxX - minX
    val height get() = maxY - minY

    companion object {
        fun of(regions: List<Region>): PlaneBounds {
            var minX = Double.MAX_VALUE; var minY = Double.MAX_VALUE
            var maxX = -Double.MAX_VALUE; var maxY = -Double.MAX_VALUE
            regions.forEach { r ->
                for (i in r.ring.indices step 2) {
                    val x = PolandProjection.x(r.ring[i]); val y = PolandProjection.y(r.ring[i + 1])
                    if (x < minX) minX = x; if (x > maxX) maxX = x
                    if (y < minY) minY = y; if (y > maxY) maxY = y
                }
            }
            return PlaneBounds(minX, minY, maxX, maxY)
        }
    }
}
