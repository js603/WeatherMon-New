package com.example.domain.model

data class WorldState(
    val location: String,
    val timeOfDay: String, // 낮, 밤, 새벽, 저녁
    val weather: String, // 맑음, 비, 눈, 흐림, 안개
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val worldName: String, // e.g., "습한 밤의 도시"
    val bonusTypes: List<Pair<String, Int>> // e.g., Pair("water", 30), Pair("electric", 20)
)
