package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CollectionRepository
import com.example.data.repository.GameProgressRepository
import com.example.domain.engine.EvolutionEngine
import com.example.domain.model.Pokemon
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class CollectionViewModel(
    private val collectionRepository: CollectionRepository,
    private val gameProgressRepository: GameProgressRepository
) : ViewModel() {

    enum class SortOrder {
        RECENTS,
        NAME,
        HP,
        ATTACK,
        DEFENSE,
        SPEED,
        LEVEL
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedType = MutableStateFlow<String?>(null) // null means "전체" (All)
    val selectedType: StateFlow<String?> = _selectedType

    private val _selectedSort = MutableStateFlow(SortOrder.RECENTS)
    val selectedSort: StateFlow<SortOrder> = _selectedSort

    private val _partyError = MutableSharedFlow<String>()
    val partyError: SharedFlow<String> = _partyError.asSharedFlow()

    // Loaded wallet and gear from progress
    val gold: StateFlow<Int> = gameProgressRepository.gold
    val inventory: StateFlow<List<String>> = gameProgressRepository.inventory

    // Loaded Party members reactively
    val partyList: StateFlow<List<Pokemon>> = collectionRepository.partyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Derived filtered + sorted captured lists
    val capturedList: StateFlow<List<Pokemon>> = combine(
        collectionRepository.allCapturedFlow,
        _searchQuery,
        _selectedType,
        _selectedSort
    ) { rawList, query, typeFilter, sort ->
        var list = rawList

        // 1. Filter by Name Search Query
        if (query.isNotEmpty()) {
            list = list.filter {
                val nameMatch = it.name.lowercase(Locale.getDefault()).contains(query.lowercase(Locale.getDefault()))
                val korMatch = it.koreanName?.contains(query) ?: false
                nameMatch || korMatch
            }
        }

        // 2. Filter by Type
        if (typeFilter != null) {
            list = list.filter { it.types.any { type -> type.lowercase(Locale.getDefault()) == typeFilter.lowercase(Locale.getDefault()) } }
        }

        // 3. Sort List
        when (sort) {
            SortOrder.RECENTS -> list.sortedByDescending { it.capturedAt ?: 0L }
            SortOrder.NAME -> list.sortedBy { it.koreanName ?: it.name }
            SortOrder.HP -> list.sortedByDescending { it.maxHp }
            SortOrder.ATTACK -> list.sortedByDescending { it.currentAttack }
            SortOrder.DEFENSE -> list.sortedByDescending { it.currentDefense }
            SortOrder.SPEED -> list.sortedByDescending { it.currentSpeed }
            SortOrder.LEVEL -> list.sortedByDescending { it.level }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTypeFilter(type: String?) {
        _selectedType.value = type
    }

    fun updateSortOrder(sort: SortOrder) {
        _selectedSort.value = sort
    }

    // Party Management
    fun toggleParty(pokemon: Pokemon) {
        viewModelScope.launch {
            if (pokemon.partyPosition > 0) {
                // Remove from party
                val updated = pokemon.copy(partyPosition = 0)
                collectionRepository.updateCaptured(updated)
            } else {
                // Add to party
                val currentParty = collectionRepository.getParty()
                if (currentParty.size >= 6) {
                    _partyError.emit("파티원은 최대 6마리까지 편성할 수 있습니다!")
                    return@launch
                }
                // Find empty slot in indices 1..6
                val taken = currentParty.map { it.partyPosition }.toSet()
                val freeSlot = (1..6).firstOrNull { it !in taken } ?: 0
                val updated = pokemon.copy(partyPosition = freeSlot)
                collectionRepository.updateCaptured(updated)
            }
        }
    }

    fun autoConfigureParty() {
        viewModelScope.launch {
            val all = collectionRepository.getAllCaptured()
            if (all.isEmpty()) return@launch

            // Reset current party position of all monsters
            for (mon in all) {
                if (mon.partyPosition > 0) {
                    collectionRepository.updateCaptured(mon.copy(partyPosition = 0))
                }
            }

            // Rank captured monsters by composite RPG active combat power (HP + ATK + DEF + SPD) * level
            val ranked = all.sortedByDescending {
                (it.hp + it.attack + it.defense + it.speed) * it.level
            }.take(6)

            // Auto slot them
            for ((index, mon) in ranked.withIndex()) {
                collectionRepository.updateCaptured(mon.copy(partyPosition = index + 1))
            }
        }
    }

    // Spend gold to trigger special Training and level ups!
    fun trainPokemon(pokemon: Pokemon) {
        viewModelScope.launch {
            val goldNeeded = pokemon.level * 40
            val success = gameProgressRepository.spendGold(goldNeeded)
            if (!success) {
                _partyError.emit("골드가 부족합니다! (필요 골드: $goldNeeded Gold)")
                return@launch
            }

            // Gain 50 * level EXP !
            val expGained = pokemon.level * 50
            var newExp = pokemon.experience + expGained
            var newLvl = pokemon.level

            while (true) {
                val req = newLvl * 50
                if (newExp >= req) {
                    newExp -= req
                    newLvl++
                } else {
                    break
                }
            }

            collectionRepository.updateCaptured(pokemon.copy(level = newLvl, experience = newExp))
        }
    }

    // Equip an item from the general inventory wallet onto a monster
    fun equipItem(pokemon: Pokemon, gearName: String) {
        viewModelScope.launch {
            // Spend the item from inventory
            val success = gameProgressRepository.spendEquipment(gearName)
            if (!success) return@launch

            // If the pokemon already had something, return it to wallet
            if (pokemon.equipment.isNotEmpty()) {
                gameProgressRepository.obtainEquipment(pokemon.equipment)
            }

            collectionRepository.updateCaptured(pokemon.copy(equipment = gearName))
        }
    }

    // Unequip item and return to inventory wallet
    fun unequipItem(pokemon: Pokemon) {
        viewModelScope.launch {
            if (pokemon.equipment.isEmpty()) return@launch
            gameProgressRepository.obtainEquipment(pokemon.equipment)
            collectionRepository.updateCaptured(pokemon.copy(equipment = ""))
        }
    }

    // Trigger monster evolution if spec requirements met
    fun evolvePokemon(pokemon: Pokemon, weather: String) {
        viewModelScope.launch {
            val spec = EvolutionEngine.checkEvolution(pokemon, weather) ?: return@launch

            // Re-compute and map evolved specs
            val targetImgId = String.format("%03d", spec.targetId)
            val fullImageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$targetImgId.png"

            val evolved = pokemon.copy(
                id = spec.targetId,
                name = spec.targetName,
                koreanName = spec.targetKoreanName,
                imageUrl = fullImageUrl,
                hp = spec.hp,
                attack = spec.attack,
                defense = spec.defense,
                speed = spec.speed
            )

            collectionRepository.updateCaptured(evolved)
        }
    }

    fun releaseAll() {
        viewModelScope.launch {
            collectionRepository.clearCollection()
        }
    }

    companion object {
        fun provideFactory(
            repository: CollectionRepository,
            progressRepository: GameProgressRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CollectionViewModel(repository, progressRepository) as T
                }
            }
    }
}
