package com.example.domain.model

data class Pokemon(
    val id: Int,
    val name: String,
    val koreanName: String? = null,
    val imageUrl: String,
    val types: List<String>,
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    
    // Optional collection context fields
    val dbId: Int? = null,
    val capturedAt: Long? = null,
    val capturedWeather: String? = null,
    val capturedTimeOfDay: String? = null,
    val capturedLocation: String? = null,
    val capturedWorldName: String? = null,
    val spawnReason: String? = null,

    // v2.0 Extensions
    val level: Int = 1,
    val experience: Int = 0,
    val nature: String = "대담함",
    val equipment: String = "",
    val partyPosition: Int = 0 // 0 means not in party, 1-6 represents party spot
) {
    // Calculated RPG Stats with level progression, nature shifts, and active gear boosts
    val maxHp: Int get() {
        val levelFactor = 1.0 + 0.05 * (level - 1)
        var stat = (hp * levelFactor).toInt()
        
        // Natures: 대담함(Bold), 신중함(Careful), 난폭함(Wild), 영리함(Clever), 게으름(Lazy)
        if (nature == "영리함") {
            stat = (stat * 0.95).toInt()
        } else if (nature == "게으름") {
            stat = (stat * 1.05).toInt()
        }
        
        // Equipment boosts
        val gear = equipment.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (gear.contains("생명의 수정")) stat += 30
        if (gear.contains("날씨 정복자 배지")) stat += 10
        
        return stat.coerceAtLeast(1)
    }

    val currentAttack: Int get() {
        val levelFactor = 1.0 + 0.05 * (level - 1)
        var stat = (attack * levelFactor).toInt()
        
        if (nature == "대담함" || nature == "난폭함") {
            stat = (stat * 1.10).toInt()
        } else if (nature == "신중함" || nature == "게으름") {
            stat = (stat * 0.95).toInt()
        }
        
        val gear = equipment.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (gear.contains("태양의 목걸이")) stat += 15
        if (gear.contains("날씨 정복자 배지")) stat += 10
        
        return stat.coerceAtLeast(1)
    }

    val currentDefense: Int get() {
        val levelFactor = 1.0 + 0.05 * (level - 1)
        var stat = (defense * levelFactor).toInt()
        
        if (nature == "신중함") {
            stat = (stat * 1.10).toInt()
        } else if (nature == "난폭함") {
            stat = (stat * 0.95).toInt()
        } else if (nature == "게으름") {
            stat = (stat * 1.05).toInt()
        }
        
        val gear = equipment.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (gear.contains("수호의 부적")) stat += 15
        if (gear.contains("날씨 정복자 배지")) stat += 10
        
        return stat.coerceAtLeast(1)
    }

    val currentSpeed: Int get() {
        val levelFactor = 1.0 + 0.05 * (level - 1)
        var stat = (speed * levelFactor).toInt()
        
        if (nature == "대담함" || nature == "게으름") {
            stat = (stat * 0.95).toInt()
        } else if (nature == "영리함") {
            stat = (stat * 1.10).toInt()
        }
        
        val gear = equipment.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (gear.contains("신속의 나침반")) stat += 15
        if (gear.contains("날씨 정복자 배지")) stat += 10
        
        return stat.coerceAtLeast(1)
    }

    // Required exp to target next level: level * 50 EXP is elegant and classic.
    val expToNextLevel: Int get() = level * 50
}
