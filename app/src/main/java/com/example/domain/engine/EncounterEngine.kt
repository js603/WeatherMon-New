package com.example.domain.engine

import com.example.domain.model.Pokemon
import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState

object EncounterEngine {

    fun determineEncounterTriggers(
        pokemon: Pokemon,
        worldState: WorldState,
        area: SpawnArea,
        rareTypes: Pair<String, String>
    ): List<String> {
        val triggers = mutableListOf<String>()

        // 1. TimeOfDay triggers
        if (worldState.timeOfDay == "밤" && pokemon.types.any { it == "ghost" || it == "dark" || it == "psychic" }) {
            triggers.add("어두운 밤 시간 출현율 보너스")
        }
        if (worldState.timeOfDay == "낮" && pokemon.types.any { it == "grass" || it == "normal" || it == "flying" }) {
            triggers.add("따스한 낮 시간 출현율 보너스")
        }

        // 2. Weather triggers
        if (worldState.weather == "맑음" && pokemon.types.any { it == "fire" || it == "grass" || it == "flying" }) {
            triggers.add("맑은 날씨 보너스")
        }
        if (worldState.weather == "비" && pokemon.types.any { it == "water" || it == "electric" || it == "bug" }) {
            triggers.add("비 날씨 보너스")
        }
        if (worldState.weather == "눈" && pokemon.types.any { it == "ice" || it == "steel" }) {
            triggers.add("눈 날씨 보너스")
        }
        if (worldState.weather == "흐림" && pokemon.types.any { it == "ghost" || it == "dark" || it == "poison" }) {
            triggers.add("흐린 날씨 보너스")
        }
        if (worldState.weather == "안개" && pokemon.types.any { it == "ghost" || it == "psychic" }) {
            triggers.add("자욱한 안개 보너스")
        }

        // 3. Area triggers
        when (area) {
            SpawnArea.DOWNTOWN -> {
                if (pokemon.types.any { it == "electric" || it == "steel" || it == "normal" || it == "poison" }) {
                    triggers.add("도심가 환경 보너스")
                }
            }
            SpawnArea.PARK -> {
                if (pokemon.types.any { it == "grass" || it == "bug" || it == "flying" }) {
                    triggers.add("숲과 공원 보너스")
                }
            }
            SpawnArea.RIVER -> {
                if (pokemon.types.any { it == "water" || it == "bug" || it == "electric" }) {
                    triggers.add("생기 넘치는 하천 보너스")
                }
            }
            SpawnArea.NIGHT_ALLEY -> {
                if (pokemon.types.any { it == "ghost" || it == "dark" || it == "poison" }) {
                    triggers.add("조용한 야간 골목 보너스")
                }
            }
            SpawnArea.SECRET_NEST -> {
                if (pokemon.types.any { it == "dragon" || it == "psychic" || it == rareTypes.first || it == rareTypes.second }) {
                    triggers.add("신비로운 비밀 둥지 차원 보너스")
                }
            }
        }

        // 4. Default if nothing was added
        if (triggers.isEmpty()) {
            triggers.add("우연한 마주침 (자연 스폰)")
        }

        return triggers
    }
}
