package com.example.data.repository

import android.content.Context
import android.location.Geocoder
import com.example.data.api.WeatherApiService
import com.example.data.api.WeatherResponse
import com.example.data.db.CacheDao
import com.example.data.db.CacheEntity
import com.example.domain.engine.WorldStateEngine
import com.example.domain.model.WorldState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class WeatherRepository(
    private val apiService: WeatherApiService,
    private val cacheDao: CacheDao,
    private val context: Context
) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val weatherAdapter = moshi.adapter(WeatherResponse::class.java)

    // Default coordinates (Incheon, South Korea)
    private val defaultLat = 37.4563
    private val defaultLon = 126.7052

    private fun getAddressName(lat: Double, lon: Double): String {
        try {
            val geocoder = Geocoder(context, Locale.KOREAN)
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val thoroughfare = address.thoroughfare
                val subLocality = address.subLocality
                val locality = address.locality
                val subAdminArea = address.subAdminArea
                val adminArea = address.adminArea

                return when {
                    !thoroughfare.isNullOrEmpty() -> thoroughfare
                    !subLocality.isNullOrEmpty() -> subLocality
                    !locality.isNullOrEmpty() -> locality
                    !subAdminArea.isNullOrEmpty() -> subAdminArea
                    !adminArea.isNullOrEmpty() -> adminArea
                    else -> "현재 위치"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return "현재 위치"
    }

    suspend fun resolveWorldState(
        lat: Double?,
        lon: Double?,
        forceRefresh: Boolean = false
    ): WorldState = withContext(Dispatchers.IO) {
        val targetLat = lat ?: defaultLat
        val targetLon = lon ?: defaultLon
        
        val locationName = if (lat == null && lon == null) {
            "인천"
        } else {
            // Check if it matches any of the preset simulator locations perfectly
            when {
                Math.abs(targetLat - 37.4563) < 0.001 && Math.abs(targetLon - 126.7052) < 0.001 -> "인천 (기본)"
                Math.abs(targetLat - 37.5665) < 0.001 && Math.abs(targetLon - 126.9780) < 0.001 -> "서울 (도심)"
                Math.abs(targetLat - 33.4996) < 0.001 && Math.abs(targetLon - 126.5312) < 0.001 -> "제주 (바람/하천)"
                Math.abs(targetLat - 35.1796) < 0.001 && Math.abs(targetLon - 129.0756) < 0.001 -> "부산 (기온/해변)"
                Math.abs(targetLat - 38.1189) < 0.001 && Math.abs(targetLon - 128.4552) < 0.001 -> "설악산 (강추위)"
                else -> getAddressName(targetLat, targetLon)
            }
        }

        val cacheKey = "world_state_${targetLat}_${targetLon}"

        if (!forceRefresh) {
            val cached = cacheDao.getCache(cacheKey)
            if (cached != null) {
                // If cache is less than 30 minutes old, return it
                if (System.currentTimeMillis() - cached.createdAt < 30 * 60 * 1000) {
                    try {
                        val response = weatherAdapter.fromJson(cached.jsonContent)
                        if (response != null) {
                            return@withContext mapResponseToWorldState(locationName, response)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        // Fetch from API
        try {
            val apiResponse = apiService.getCurrentWeather(targetLat, targetLon)
            // Cache raw response
            val json = weatherAdapter.toJson(apiResponse)
            cacheDao.insertCache(CacheEntity(cacheKey, json))
            mapResponseToWorldState(locationName, apiResponse)
        } catch (apiError: Exception) {
            apiError.printStackTrace()
            // Fallback to cache if available
            val fallbackCache = cacheDao.getCache(cacheKey)
            if (fallbackCache != null) {
                try {
                    val response = weatherAdapter.fromJson(fallbackCache.jsonContent)
                    if (response != null) {
                        return@withContext mapResponseToWorldState(locationName, response)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            // Offline/Network error Default Fallback (The user requested a beautiful default)
            val fallbackResponse = createDefaultFallback(targetLat, targetLon)
            mapResponseToWorldState(locationName, fallbackResponse)
        }
    }

    private fun mapResponseToWorldState(location: String, response: WeatherResponse): WorldState {
        val current = response.current
        val temp = current.temperature
        val humidity = current.relativeHumidity
        val windSpeed = current.windSpeed
        val weatherCode = current.weatherCode

        val weather = WorldStateEngine.parseWeatherCode(weatherCode)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeOfDay = WorldStateEngine.determineTimeOfDay(hour)
        val worldName = WorldStateEngine.generateWorldName(weather, timeOfDay, location)
        val bonus = WorldStateEngine.calculateBonusTypesAndRates(weather, timeOfDay, temp, windSpeed, humidity)

        return WorldState(
            location = location,
            timeOfDay = timeOfDay,
            weather = weather,
            temperature = temp,
            humidity = humidity,
            windSpeed = windSpeed,
            worldName = worldName,
            bonusTypes = bonus
        )
    }

    private fun createDefaultFallback(lat: Double, lon: Double): WeatherResponse {
        // Generates realistic mid-range values for Incheon
        return WeatherResponse(
            latitude = lat,
            longitude = lon,
            current = com.example.data.api.CurrentWeather(
                time = "2026-06-09T08:00:00Z",
                temperature = 21.0,
                relativeHumidity = 85,
                weatherCode = 3, // Overcast -> 흐림
                windSpeed = 4.0
            )
        )
    }
}
