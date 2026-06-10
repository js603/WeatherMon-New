package com.example.domain.engine

import com.example.domain.model.Pokemon

object EvolutionEngine {

    data class EvoSpec(
        val targetId: Int,
        val targetName: String,
        val targetKoreanName: String,
        val hp: Int,
        val attack: Int,
        val defense: Int,
        val speed: Int,
        val reqLevel: Int,
        val reqWeather: String? = null // Optional conditional weather check
    )

    private val evoMap = mapOf(
        // Bulbasaur Line
        "bulbasaur" to EvoSpec(2, "ivysaur", "이상해풀", 60, 62, 63, 60, 15),
        "ivysaur" to EvoSpec(3, "venusaur", "이상해꽃", 80, 82, 83, 80, 20),

        // Charmander Line
        "charmander" to EvoSpec(5, "charmeleon", "리자드", 58, 64, 58, 80, 15),
        "charmeleon" to EvoSpec(6, "charizard", "리자몽", 78, 84, 78, 100, 20),

        // Squirtle Line
        "squirtle" to EvoSpec(8, "wartortle", "어니부기", 59, 63, 80, 58, 15),
        "wartortle" to EvoSpec(9, "blastoise", "거북왕", 79, 83, 100, 78, 20),

        // Pikachu Line (evolves under sunny or rainy weather)
        "pikachu" to EvoSpec(26, "raichu", "라이츄", 60, 90, 55, 110, 15, "맑음"),

        // Gastly Line
        "gastly" to EvoSpec(93, "haunter", "고우스트", 45, 50, 45, 95, 15),
        "haunter" to EvoSpec(94, "gengar", "팬텀", 60, 65, 60, 110, 20)
    )

    fun checkEvolution(pokemon: Pokemon, weather: String): EvoSpec? {
        val spec = evoMap[pokemon.name.lowercase()] ?: return null
        if (pokemon.level >= spec.reqLevel) {
            if (spec.reqWeather == null || spec.reqWeather == weather) {
                return spec
            }
        }
        return null
    }

    fun getRequirementsText(pokemon: Pokemon): String? {
        val spec = evoMap[pokemon.name.lowercase()] ?: return null
        var req = "레벨 ${spec.reqLevel} 필요"
        if (spec.reqWeather != null) {
            req += " + 날씨 [${spec.reqWeather}]"
        }
        return req
    }
}
