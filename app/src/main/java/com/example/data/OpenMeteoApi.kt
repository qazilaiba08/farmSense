package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    @Json(name = "results") val results: List<GeocodingResultDto>? = null
)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "admin1") val admin1: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "timezone") val timezone: String? = null,
)

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "timezone") val timezone: String? = null,
    @Json(name = "daily") val daily: DailyForecastDto? = null,
)

@JsonClass(generateAdapter = true)
data class DailyForecastDto(
    @Json(name = "time") val time: List<String> = emptyList(),
    @Json(name = "temperature_2m_max") val tempMax: List<Double?> = emptyList(),
    @Json(name = "temperature_2m_min") val tempMin: List<Double?> = emptyList(),
    @Json(name = "precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
    @Json(name = "wind_speed_10m_max") val windSpeedMax: List<Double?> = emptyList(),
    @Json(name = "relative_humidity_2m_mean") val humidityMean: List<Int?> = emptyList(),
    @Json(name = "et0_fao_evapotranspiration") val et0: List<Double?> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
)

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchPlaces(
        @Query("name") name: String,
        @Query("count") count: Int = 6,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
    ): GeocodingResponse
}

interface OpenMeteoForecastService {
    @GET("v1/forecast")
    suspend fun getSevenDayForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily")
        daily: String = "temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,relative_humidity_2m_mean,et0_fao_evapotranspiration,weather_code",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
    ): ForecastResponse
}

class OpenMeteoRepository {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val geocodingService: OpenMeteoGeocodingService = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingService::class.java)

    private val forecastService: OpenMeteoForecastService = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastService::class.java)

    suspend fun searchPlaces(query: String): List<GeocodingPlace> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val response = geocodingService.searchPlaces(name = trimmed)
        return response.results.orEmpty().map { dto ->
            GeocodingPlace(
                id = dto.id,
                name = dto.name,
                admin1 = dto.admin1,
                country = dto.country,
                latitude = dto.latitude,
                longitude = dto.longitude,
                timezone = dto.timezone,
            )
        }
    }

    suspend fun fetchSevenDayForecast(place: GeocodingPlace): List<DailyWeather> {
        val response = forecastService.getSevenDayForecast(
            latitude = place.latitude,
            longitude = place.longitude,
        )
        val daily = response.daily ?: return emptyList()
        return daily.time.indices.map { i ->
            DailyWeather(
                dateIso = daily.time[i],
                tempMaxC = daily.tempMax.getOrNull(i) ?: 0.0,
                tempMinC = daily.tempMin.getOrNull(i) ?: 0.0,
                precipitationMm = daily.precipitationSum.getOrNull(i) ?: 0.0,
                precipitationProbabilityPct = daily.precipitationProbabilityMax.getOrNull(i) ?: 0,
                windSpeedMaxKmh = daily.windSpeedMax.getOrNull(i) ?: 0.0,
                humidityMeanPct = daily.humidityMean.getOrNull(i) ?: 50,
                evapotranspirationMm = daily.et0.getOrNull(i) ?: 0.0,
                weatherCode = daily.weatherCode.getOrNull(i) ?: 0,
            )
        }
    }
}
