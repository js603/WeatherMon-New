package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "captured_pokemons")
data class CapturedPokemonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pokemonId: Int,
    val name: String,
    val koreanName: String = "",
    val imageUrl: String,
    val types: String, // Comma separated, e.g. "ghost,poison"
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val capturedAt: Long,
    val capturedWeather: String,
    val capturedTimeOfDay: String,
    val capturedLocation: String,
    val capturedWorldName: String,
    val spawnReason: String, // List of bonuses applied, e.g., "밤 시간 보너스, 흐린 날씨 보너스, 야간 골목 보너스"
    
    // v2.0 Extensions
    val level: Int = 1,
    val experience: Int = 0,
    val nature: String = "대담함",
    val equipment: String = "",
    val partyPosition: Int = 0
)
