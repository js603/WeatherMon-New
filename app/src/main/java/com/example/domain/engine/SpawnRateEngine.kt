package com.example.domain.engine

import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState

object SpawnRateEngine {

    val ALL_TYPES = listOf(
        "normal", "fire", "water", "grass", "electric", "ice",
        "fighting", "poison", "ground", "flying", "psychic", "bug",
        "rock", "ghost", "dragon", "dark", "steel", "fairy"
    )

    fun calculateWeights(
        worldState: WorldState,
        area: SpawnArea,
        rareTypes: Pair<String, String>
    ): Map<String, Int> {
        val weights = mutableMapOf<String, Int>()
        
        // Initialize base spawn weight of 10 for all types
        for (type in ALL_TYPES) {
            weights[type] = 10
        }

        // Apply World State (Environmental) corrections
        for ((type, bonus) in worldState.bonusTypes) {
            if (type in weights) {
                weights[type] = (weights[type] ?: 10) + bonus
            }
        }

        // Apply Location/Area-specific corrections
        when (area) {
            SpawnArea.DOWNTOWN -> {
                weights["electric"] = (weights["electric"] ?: 10) + 15
                weights["steel"] = (weights["steel"] ?: 10) + 10
                weights["normal"] = (weights["normal"] ?: 10) + 10
                weights["poison"] = (weights["poison"] ?: 10) + 5
            }
            SpawnArea.PARK -> {
                weights["grass"] = (weights["grass"] ?: 10) + 20
                weights["bug"] = (weights["bug"] ?: 10) + 20
                weights["flying"] = (weights["flying"] ?: 10) + 10
            }
            SpawnArea.RIVER -> {
                weights["water"] = (weights["water"] ?: 10) + 25
                weights["bug"] = (weights["bug"] ?: 10) + 10
                weights["electric"] = (weights["electric"] ?: 10) + 5
            }
            SpawnArea.NIGHT_ALLEY -> {
                weights["ghost"] = (weights["ghost"] ?: 10) + 20
                weights["dark"] = (weights["dark"] ?: 10) + 20
                weights["poison"] = (weights["poison"] ?: 10) + 10
            }
            SpawnArea.SECRET_NEST -> {
                weights["dragon"] = (weights["dragon"] ?: 10) + 10
                weights["psychic"] = (weights["psychic"] ?: 10) + 10
                // Secret nest boosts today's rare types! Let's bolster them by +20 (rareRate +10)
                weights[rareTypes.first] = (weights[rareTypes.first] ?: 10) + 15
                weights[rareTypes.second] = (weights[rareTypes.second] ?: 10) + 15
            }
        }

        // Finally, ensure all weights are at least 1
        for (type in ALL_TYPES) {
            val finalWeight = weights[type] ?: 10
            if (finalWeight < 1) {
                weights[type] = 1
            }
        }

        return weights
    }

    /**
     * Weighted random selection to choose a single spawning type
     */
    fun selectType(weights: Map<String, Int>): String {
        val totalWeight = weights.values.sum()
        if (totalWeight <= 0) return ALL_TYPES.random()

        var randomVal = (1..totalWeight).random()
        for ((type, weight) in weights) {
            randomVal -= weight
            if (randomVal <= 0) {
                return type
            }
        }
        return ALL_TYPES.random()
    }
}
