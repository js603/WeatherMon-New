package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CollectionRepository
import com.example.data.repository.GameProgressRepository
import com.example.data.repository.PokemonRepository
import com.example.domain.engine.CaptureEngine
import com.example.domain.engine.EncounterEngine
import com.example.domain.engine.SpawnRateEngine
import com.example.domain.model.Pokemon
import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class ExploreViewModel(
    private val pokemonRepository: PokemonRepository,
    private val collectionRepository: CollectionRepository,
    private val gameProgressRepository: GameProgressRepository
) : ViewModel() {

    sealed interface ExploreUiState {
        object Idle : ExploreUiState
        object Loading : ExploreUiState
        data class Encounter(
            val pokemon: Pokemon,
            val catchChance: Int,
            val triggers: List<String>,
            val area: SpawnArea,
            val worldState: WorldState,
            val wildLevel: Int
        ) : ExploreUiState
        data class Battle(
            val wildPokemon: Pokemon,
            val partyPokemon: Pokemon,
            val wildMaxHp: Int,
            val wildCurrentHp: Int,
            val partyMaxHp: Int,
            val partyCurrentHp: Int,
            val logs: List<String>,
            val isFinished: Boolean,
            val win: Boolean,
            val gainedExp: Int,
            val gainedGold: Int,
            val gainedEquipment: String?,
            val triggers: List<String>,
            val area: SpawnArea,
            val worldState: WorldState
        ) : ExploreUiState
        data class CaptureSuccess(val pokemon: Pokemon) : ExploreUiState
        data class CaptureFailure(val pokemon: Pokemon) : ExploreUiState
        data class Error(val message: String) : ExploreUiState
    }

    private val _uiState = MutableStateFlow<ExploreUiState>(ExploreUiState.Idle)
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    fun selectAreaAndSearch(
        area: SpawnArea,
        worldState: WorldState,
        rareTypes: Pair<String, String>
    ) {
        viewModelScope.launch {
            _uiState.value = ExploreUiState.Loading
            try {
                // Tracking total explorations done for daily quests
                gameProgressRepository.incrementExploreCount()

                // Check for extreme weather to unlock "날씨 관찰자" title milestones
                if (worldState.weather == "태풍" || worldState.weather == "폭우" || worldState.weather == "폭설" || worldState.weather == "폭염") {
                    gameProgressRepository.incrementExtremeWeatherCount()
                }

                // 1. Calculate final type weights
                val weights = SpawnRateEngine.calculateWeights(worldState, area, rareTypes)

                // 2. Select spawning type
                val selectedType = SpawnRateEngine.selectType(weights)

                // 3. Resolve names under this type
                val names = pokemonRepository.getPokemonNamesByType(selectedType)
                if (names.isEmpty()) {
                    _uiState.value = ExploreUiState.Error("출현하는 몬스터를 찾을 수 없습니다. 다시 시도해 주세요.")
                    return@launch
                }

                // 4. Select random name
                val chosenName = names.random()

                // 5. Fetch full details (details are cached inside)
                val basePokemon = pokemonRepository.getPokemonDetails(chosenName)

                // 6. Check if user already captured this pokemon to apply capture bonuses
                val isAlreadyCaptured = collectionRepository.checkIfCapturedBefore(basePokemon.name)

                // 7. Calculate wild level based on areas & extreme weather events
                val wildLevel = when {
                    area == SpawnArea.SECRET_NEST -> Random.nextInt(5, 11) // Lv 5 ~ 10
                    worldState.weather == "태풍" || worldState.weather == "폭설" || worldState.weather == "폭염" -> Random.nextInt(10, 21) // Lv 10 ~ 20 (Event/Boss scale)
                    else -> Random.nextInt(1, 6) // Lv 1 ~ 5 (Common spawn)
                }

                // Apply level stats multiplier directly using copy constructor
                val pokemon = basePokemon.copy(level = wildLevel)

                // 8. Calculate catch chance
                val catchChance = CaptureEngine.calculateCatchChance(
                    pokemon = pokemon,
                    alreadyCaptured = isAlreadyCaptured,
                    worldState = worldState,
                    area = area,
                    rareTypes = rareTypes
                )

                // 9. Compose contextual spawner reasons
                val triggers = EncounterEngine.determineEncounterTriggers(pokemon, worldState, area, rareTypes)

                _uiState.value = ExploreUiState.Encounter(
                    pokemon = pokemon,
                    catchChance = catchChance,
                    triggers = triggers,
                    area = area,
                    worldState = worldState,
                    wildLevel = wildLevel
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = ExploreUiState.Error("탐색 도중 오류가 발생했습니다. (PokeAPI 연결 환경 확인 요망)")
            }
        }
    }

    fun startBattle() {
        val currentState = _uiState.value
        if (currentState !is ExploreUiState.Encounter) return

        viewModelScope.launch {
            val party = collectionRepository.getParty()
            if (party.isEmpty()) {
                _uiState.value = ExploreUiState.Error("파티에 편성된 몬스터가 없습니다! 도감 탭에서 '파티 등록'을 먼저 완료해 주세요.")
                return@launch
            }

            // Select the combat leader (first party member in sorted list)
            val leader = party.first()

            val wildPokemon = currentState.pokemon
            val wildMaxHp = wildPokemon.maxHp
            val partyMaxHp = leader.maxHp

            val logs = mutableListOf<String>()
            logs.add("⚔️ 야생 [${wildPokemon.koreanName ?: wildPokemon.name}] (Lv.${wildPokemon.level})과의 전투가 시작되었습니다!")
            logs.add("🛡️ 나의 파티원 [${leader.koreanName ?: leader.name}] (Lv.${leader.level}, 성격: ${leader.nature})이 출격합니다!")

            _uiState.value = ExploreUiState.Battle(
                wildPokemon = wildPokemon,
                partyPokemon = leader,
                wildMaxHp = wildMaxHp,
                wildCurrentHp = wildMaxHp,
                partyMaxHp = partyMaxHp,
                partyCurrentHp = partyMaxHp,
                logs = logs,
                isFinished = false,
                win = false,
                gainedExp = 0,
                gainedGold = 0,
                gainedEquipment = null,
                triggers = currentState.triggers,
                area = currentState.area,
                worldState = currentState.worldState
            )
        }
    }

    fun runBattleTurnByTurn() {
        val state = _uiState.value
        if (state !is ExploreUiState.Battle || state.isFinished) return

        viewModelScope.launch {
            val logs = state.logs.toMutableList()
            var partyCurrentHp = state.partyCurrentHp
            var wildCurrentHp = state.wildCurrentHp

            val wild = state.wildPokemon
            val myMon = state.partyPokemon

            logs.add("")
            logs.add("━━━━━━━━━━━━━ [턴 계산 진행] ━━━━━━━━━━━━━")

            // Determine turn priorities (Speed check)
            val mySpeed = myMon.currentSpeed
            val wildSpeed = wild.currentSpeed

            val myGoesFirst = if (mySpeed == wildSpeed) Random.nextBoolean() else mySpeed > wildSpeed

            if (myGoesFirst) {
                // Player attacks
                val pDamage = calculateDamage(myMon.currentAttack, wild.currentDefense)
                wildCurrentHp = (wildCurrentHp - pDamage).coerceAtLeast(0)
                logs.add("💥 [${myMon.koreanName ?: myMon.name}]의 공격! 체력을 -${pDamage} 만큼 단축!")
                
                if (wildCurrentHp > 0) {
                    val wDamage = calculateDamage(wild.currentAttack, myMon.currentDefense)
                    partyCurrentHp = (partyCurrentHp - wDamage).coerceAtLeast(0)
                    logs.add("🥊 야생 [${wild.koreanName ?: wild.name}]의 반격! 체력을 -${wDamage} 만큼 단축!")
                }
            } else {
                // Wild attacks first
                val wDamage = calculateDamage(wild.currentAttack, myMon.currentDefense)
                partyCurrentHp = (partyCurrentHp - wDamage).coerceAtLeast(0)
                logs.add("🥊 야생 [${wild.koreanName ?: wild.name}]의 선제 공격! 체력을 -${wDamage} 만큼 단축!")

                if (partyCurrentHp > 0) {
                    val pDamage = calculateDamage(myMon.currentAttack, wild.currentDefense)
                    wildCurrentHp = (wildCurrentHp - pDamage).coerceAtLeast(0)
                    logs.add("💥 [${myMon.koreanName ?: myMon.name}]의 반격! 체력을 -${pDamage} 만큼 단축!")
                }
            }

            logs.add("❤️ 아군 HP: $partyCurrentHp/${state.partyMaxHp}  |  💚 야생 HP: $wildCurrentHp/${state.wildMaxHp}")

            var finished = false
            var won = false
            var expGained = 0
            var goldGained = 0
            var eqAwarded: String? = null

            if (wildCurrentHp <= 0) {
                finished = true
                won = true
                logs.add("")
                logs.add("🏆 전투 승리! 멋지게 야생 몬스터를 제압해 내렸습니다!")

                // Quest increment
                gameProgressRepository.incrementBattleWins()

                // EXP Distribution to all party units
                expGained = wild.level * 15
                logs.add("✨ 파티 전체 몬스터가 $expGained EXP의 경험치를 획득했습니다!")
                val fullParty = collectionRepository.getParty()
                for (partyMember in fullParty) {
                    val oldLvl = partyMember.level
                    val oldExp = partyMember.experience
                    var newExp = oldExp + expGained
                    var newLvl = oldLvl

                    // Handle level up cycles
                    while (true) {
                        val required = newLvl * 50
                        if (newExp >= required) {
                            newExp -= required
                            newLvl++
                            logs.add("🎉 [${partyMember.koreanName ?: partyMember.name}] Lv.${newLvl} 로 레벨 업!")
                        } else {
                            break
                        }
                    }
                    collectionRepository.updateCaptured(partyMember.copy(level = newLvl, experience = newExp))
                }

                // Earn Gold
                goldGained = wild.level * 25 + Random.nextInt(10, 31)
                gameProgressRepository.earnGold(goldGained)
                logs.add("💰 전리품으로 $goldGained 골드를 손에 얻었습니다!")

                // Equipment drop rate check (25% chance)
                if (Random.nextFloat() < 0.25f) {
                    val pool = listOf("태양의 목걸이", "수호의 부적", "생명의 수정", "신속의 나침반", "날씨 정복자 배지")
                    // Weather master badge has a rare chance
                    val dropped = if (Random.nextFloat() < 0.05f) "날씨 정복자 배지" else pool.take(4).random()
                    gameProgressRepository.obtainEquipment(dropped)
                    eqAwarded = dropped
                    logs.add("🎁 깜짝 전리품 상자 발견!! [${dropped}] 장비를 가방에 수용!")
                }

            } else if (partyCurrentHp <= 0) {
                finished = true
                won = false
                logs.add("")
                logs.add("💀 아군 몬스터가 기절했습니다... 눈앞이 캄캄해져 도주합니다.")
            }

            _uiState.value = state.copy(
                wildCurrentHp = wildCurrentHp,
                partyCurrentHp = partyCurrentHp,
                logs = logs,
                isFinished = finished,
                win = won,
                gainedExp = expGained,
                gainedGold = goldGained,
                gainedEquipment = eqAwarded
            )
        }
    }

    private fun calculateDamage(atk: Int, def: Int): Int {
        val base = (atk * 1.5 - def * 0.5).toInt()
        val rngShift = Random.nextInt(-3, 4) // small variance
        return (base + rngShift).coerceAtLeast(1)
    }

    fun runCapture() {
        val currentState = _uiState.value
        var pokemon: Pokemon
        var world: WorldState
        var baseChance: Int
        var triggers: List<String>
        var wildLevel = 1

        val wasWeakened = currentState is ExploreUiState.Battle && currentState.isFinished && currentState.win

        if (currentState is ExploreUiState.Encounter) {
            pokemon = currentState.pokemon
            world = currentState.worldState
            baseChance = currentState.catchChance
            triggers = currentState.triggers
            wildLevel = currentState.wildLevel
        } else if (currentState is ExploreUiState.Battle) {
            pokemon = currentState.wildPokemon
            world = currentState.worldState
            baseChance = 60 // Default baseline after winning battle
            triggers = currentState.triggers
            wildLevel = pokemon.level
        } else {
            return
        }

        viewModelScope.launch {
            _uiState.value = ExploreUiState.Loading

            // Battle weakened bonus catch rate (+30%)
            val chance = if (wasWeakened) (baseChance + 30).coerceAtMost(100) else baseChance

            // Roll dice
            val didCatch = CaptureEngine.attemptCapture(chance)

            if (didCatch) {
                // Tracking Water elements capturing progress
                if (pokemon.types.any { it.contains("water") }) {
                    gameProgressRepository.incrementWaterCatch()
                }

                // Tracking Ghost/Dark elements capturing progress
                if (pokemon.types.any { it.contains("ghost") || it.contains("dark") || it.contains("poison") }) {
                    gameProgressRepository.markGhostFound()
                }

                val triggerDescription = triggers.joinToString(", ")
                val savedSuccessfully = collectionRepository.saveCapturedPokemon(
                    pokemon = pokemon,
                    weather = world.weather,
                    timeOfDay = world.timeOfDay,
                    location = world.location,
                    worldName = world.worldName,
                    spawnReason = triggerDescription,
                    level = wildLevel
                )

                if (savedSuccessfully) {
                    _uiState.value = ExploreUiState.CaptureSuccess(pokemon)
                } else {
                    _uiState.value = ExploreUiState.Error("도감 저장에 실패했습니다. (DB 입출력 확인 요망)")
                }
            } else {
                _uiState.value = ExploreUiState.CaptureFailure(pokemon)
            }
        }
    }

    fun flee() {
        _uiState.value = ExploreUiState.Idle
    }

    companion object {
        fun provideFactory(
            pokemonRepository: PokemonRepository,
            collectionRepository: CollectionRepository,
            gameProgressRepository: GameProgressRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ExploreViewModel(pokemonRepository, collectionRepository, gameProgressRepository) as T
            }
        }
    }
}
