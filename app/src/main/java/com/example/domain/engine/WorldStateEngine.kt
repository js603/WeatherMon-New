package com.example.domain.engine

import com.example.domain.model.WorldState
import java.util.Calendar

object WorldStateEngine {

    fun determineTimeOfDay(hour: Int): String {
        return when (hour) {
            in 0..5 -> "새벽"
            in 6..17 -> "낮"
            in 18..20 -> "저녁"
            else -> "밤"
        }
    }

    fun parseWeatherCode(code: Int): String {
        return when (code) {
            0 -> "맑음"
            in 1..3 -> "흐림"
            45, 48 -> "안개"
            in 51..57, in 61..67, in 80..82, in 95..99 -> "비"
            in 71..77, 85, 86 -> "눈"
            else -> "흐림"
        }
    }

    fun generateWorldName(weather: String, timeOfDay: String, location: String): String {
        val weatherAdj = when (weather) {
            "맑음" -> "찬란한"
            "비" -> "습한"
            "눈" -> "얼어붙은"
            "흐림" -> "서늘하고 음침한"
            "안개" -> "뿌연 안개 속"
            else -> "평온한"
        }
        val timeNoun = when (timeOfDay) {
            "새벽" -> "새벽 대지"
            "낮" -> "태양의 거리"
            "저녁" -> "황혼의 빌딩숲"
            "밤" -> "바다 안개 도시"
            else -> "월드"
        }
        return "$weatherAdj $timeNoun"
    }

    fun calculateBonusTypesAndRates(weather: String, timeOfDay: String, temp: Double, windSpeed: Double, humidity: Int): List<Pair<String, Int>> {
        val bonuses = mutableMapOf<String, Int>()

        // 맑음
        if (weather == "맑음") {
            bonuses["fire"] = (bonuses["fire"] ?: 0) + 25
            bonuses["grass"] = (bonuses["grass"] ?: 0) + 15
            bonuses["flying"] = (bonuses["flying"] ?: 0) + 15
        }
        // 비
        if (weather == "비") {
            bonuses["water"] = (bonuses["water"] ?: 0) + 30
            bonuses["electric"] = (bonuses["electric"] ?: 0) + 20
            bonuses["bug"] = (bonuses["bug"] ?: 0) + 15
            bonuses["fire"] = (bonuses["fire"] ?: 0) - 20
        }
        // 눈
        if (weather == "눈") {
            bonuses["ice"] = (bonuses["ice"] ?: 0) + 35
            bonuses["steel"] = (bonuses["steel"] ?: 0) + 15
            bonuses["fire"] = (bonuses["fire"] ?: 0) - 15
        }
        // 흐림
        if (weather == "흐림") {
            bonuses["ghost"] = (bonuses["ghost"] ?: 0) + 15
            bonuses["dark"] = (bonuses["dark"] ?: 0) + 15
            bonuses["poison"] = (bonuses["poison"] ?: 0) + 15
        }
        // 밤
        if (timeOfDay == "밤") {
            bonuses["ghost"] = (bonuses["ghost"] ?: 0) + 25
            bonuses["dark"] = (bonuses["dark"] ?: 0) + 20
            bonuses["psychic"] = (bonuses["psychic"] ?: 0) + 10
        }
        // 낮
        if (timeOfDay == "낮") {
            bonuses["grass"] = (bonuses["grass"] ?: 0) + 15
            bonuses["normal"] = (bonuses["normal"] ?: 0) + 15
            bonuses["flying"] = (bonuses["flying"] ?: 0) + 10
        }
        // 강풍 (windspeed inside Open-Meteo is km/h. Let's say if it is substantial wind speed, e.g., > 15 km/h)
        if (windSpeed > 15.0) {
            bonuses["flying"] = (bonuses["flying"] ?: 0) + 25
            bonuses["dragon"] = (bonuses["dragon"] ?: 0) + 15
        }
        // 습도 75% 이상
        if (humidity >= 75) {
            bonuses["water"] = (bonuses["water"] ?: 0) + 15
            bonuses["bug"] = (bonuses["bug"] ?: 0) + 10
            bonuses["grass"] = (bonuses["grass"] ?: 0) + 10
        }
        // 기온 30도 이상
        if (temp >= 30.0) {
            bonuses["fire"] = (bonuses["fire"] ?: 0) + 20
            bonuses["ground"] = (bonuses["ground"] ?: 0) + 15
            bonuses["ice"] = (bonuses["ice"] ?: 0) - 20
        }
        // 기온 5도 이하
        if (temp <= 5.0) {
            bonuses["ice"] = (bonuses["ice"] ?: 0) + 25
            bonuses["water"] = (bonuses["water"] ?: 0) - 10
            bonuses["fire"] = (bonuses["fire"] ?: 0) - 10
        }

        // Return sorted positive values first
        return bonuses.entries
            .filter { it.value != 0 }
            .map { Pair(it.key, it.value) }
            .sortedByDescending { it.second }
    }

    /**
     * Determines the rare types for "오늘의 희귀 출현"
     */
    fun determineRareTypes(weather: String, temp: Double): Pair<String, String> {
        return when {
            weather == "비" -> Pair("water", "ghost")
            temp >= 30.0 -> Pair("fire", "ground")
            weather == "눈" -> Pair("ice", "ghost")
            weather == "안개" -> Pair("ghost", "psychic")
            else -> Pair("dragon", "psychic")
        }
    }
}
