package com.wenubey.oddech.core.network

import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.Station
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Read-only client for the public GIOŚ air-quality API (https://api.gios.gov.pl/pjp-api/v1). */
interface GiosApi {
    suspend fun stations(): List<Station>
    suspend fun sensors(stationId: Int): List<Sensor>
    /** Hourly readings, newest first. */
    suspend fun measurements(sensorId: Int, hours: Int = 48): List<Measurement>
    /** null when the station currently has no index. */
    suspend fun airQualityIndex(stationId: Int): AirQualityIndex?
}

internal class KtorGiosApi(private val client: HttpClient) : GiosApi {

    override suspend fun stations(): List<Station> =
        client.get("station/findAll") { parameter("size", 500) }
            .body<StationListResponse>().stations.map { it.toModel() }

    override suspend fun sensors(stationId: Int): List<Sensor> =
        client.get("station/sensors/$stationId")
            .body<SensorListResponse>().sensors.map { it.toModel() }

    override suspend fun measurements(sensorId: Int, hours: Int): List<Measurement> =
        client.get("data/getData/$sensorId") { parameter("size", hours) }
            .body<MeasurementListResponse>().values.toModels()

    override suspend fun airQualityIndex(stationId: Int): AirQualityIndex? =
        client.get("aqindex/getIndex/$stationId")
            .body<AqIndexResponse>().index?.toModel()
}

internal val GiosJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * Builds the HTTP client. [engine] is for tests (Ktor's MockEngine); in the app the platform engine
 * on the classpath is picked up automatically (OkHttp on Android/desktop, Darwin on iOS).
 */
fun createGiosHttpClient(engine: HttpClientEngine? = null): HttpClient {
    val config: io.ktor.client.HttpClientConfig<*>.() -> Unit = {
        expectSuccess = true
        install(ContentNegotiation) {
            json(GiosJson) // GIOŚ answers with application/ld+json; register it alongside plain JSON.
            json(GiosJson, contentType = ContentType("application", "ld+json"))
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
        }
        defaultRequest { url("https://api.gios.gov.pl/pjp-api/v1/rest/") }
    }
    return if (engine != null) HttpClient(engine, config) else HttpClient(config)
}

fun createGiosApi(client: HttpClient): GiosApi = KtorGiosApi(client)
