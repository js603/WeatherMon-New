package com.example.domain.engine

import com.example.domain.model.Pokemon
import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState

object CaptureEngine {

    fun calculateCatchChance(
        pokemon: Pokemon,
        alreadyCaptured: Boolean,
        worldState: WorldState,
        area: SpawnArea,
        rareTypes: Pair<String, String>
    ): Int {
        var rate = 50 // Base capture rate is 50%

        val totalStats = pokemon.hp + pokemon.attack + pokemon.defense + pokemon.speed

        // 1. High stats/Evolved vs Common modifiers
        if (totalStats >= 220) {
            rate -= 15 // High stat penalty
        } else {
            rate += 10 // Normal/Common bonus
        }

        // 2. Rare spawn penalty
        val isRareType = pokemon.types.any { it == rareTypes.first || it == rareTypes.second || it == "dragon" }
        if (isRareType || area == SpawnArea.SECRET_NEST) {
            rate -= 20
        }

        // 3. Weather & Type alignment bonus (+10%)
        val weatherTypeMatch = when (worldState.weather) {
            "맑음" -> pokemon.types.any { it == "fire" || it == "grass" || it == "flying" }
            "비" -> pokemon.types.any { it == "water" || it == "electric" || it == "bug" }
            "눈" -> pokemon.types.any { it == "ice" || it == "steel" }
            "흐림" -> pokemon.types.any { it == "ghost" || it == "dark" || it == "poison" }
            else -> false
        }
        if (weatherTypeMatch) {
            rate += 10
        }

        // 4. Already caught bonus (+15%)
        if (alreadyCaptured) {
            rate += 15
        }

        // Bound to 5% ~ 95%
        return rate.coerceIn(5, 95)
    }

    /**
     * Executes the capture attempt, returning true if caught.
     */
    fun attemptCapture(chance: Int): Boolean {
        val diceRoll = (1..100).random()
        return diceRoll <= chance
    }
}
