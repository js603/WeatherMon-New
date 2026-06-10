package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameProgressRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("weathermonster_progress_v2", Context.MODE_PRIVATE)

    // State flows for reactive binding in ViewModels and UI
    private val _gold = MutableStateFlow(0)
    val gold: StateFlow<Int> = _gold.asStateFlow()

    private val _inventory = MutableStateFlow<List<String>>(emptyList())
    val inventory: StateFlow<List<String>> = _inventory.asStateFlow()

    private val _activeTitle = MutableStateFlow("초보 트레이너")
    val activeTitle: StateFlow<String> = _activeTitle.asStateFlow()

    private val _unlockedTitles = MutableStateFlow<List<String>>(listOf("초보 트레이너"))
    val unlockedTitles: StateFlow<List<String>> = _unlockedTitles.asStateFlow()

    // Quest progress
    private val _questWaterCatchCount = MutableStateFlow(0)
    val questWaterCatchCount: StateFlow<Int> = _questWaterCatchCount.asStateFlow()

    private val _questExploreCount = MutableStateFlow(0)
    val questExploreCount: StateFlow<Int> = _questExploreCount.asStateFlow()

    private val _questBattleWinCount = MutableStateFlow(0)
    val questBattleWinCount: StateFlow<Int> = _questBattleWinCount.asStateFlow()

    private val _questGhostFound = MutableStateFlow(false)
    val questGhostFound: StateFlow<Boolean> = _questGhostFound.asStateFlow()

    private val _claimedQuests = MutableStateFlow<Set<String>>(emptySet())
    val claimedQuests: StateFlow<Set<String>> = _claimedQuests.asStateFlow()

    // Achievement stats
    private val _achievementTotalWins = MutableStateFlow(0)
    val achievementTotalWins: StateFlow<Int> = _achievementTotalWins.asStateFlow()

    private val _achievementExtremeWeatherCount = MutableStateFlow(0)
    val achievementExtremeWeatherCount: StateFlow<Int> = _achievementExtremeWeatherCount.asStateFlow()

    init {
        // Load initial states from SharedPreferences
        _gold.value = prefs.getInt("key_gold", 500) // Default gives rookie players 500 Gold!
        _activeTitle.value = prefs.getString("key_active_title", "초보 트레이너") ?: "초보 트레이너"
        
        val inventoryStr = prefs.getString("key_inventory", "") ?: ""
        _inventory.value = if (inventoryStr.isEmpty()) emptyList() else inventoryStr.split(",")

        val titlesStr = prefs.getString("key_unlocked_titles", "초보 트레이너") ?: "초보 트레이너"
        _unlockedTitles.value = titlesStr.split(",")

        _questWaterCatchCount.value = prefs.getInt("key_quest_water", 0)
        _questExploreCount.value = prefs.getInt("key_quest_explore", 0)
        _questBattleWinCount.value = prefs.getInt("key_quest_battle", 0)
        _questGhostFound.value = prefs.getBoolean("key_quest_ghost", false)

        val claimedStr = prefs.getString("key_claimed_quests", "") ?: ""
        _claimedQuests.value = if (claimedStr.isEmpty()) emptySet() else claimedStr.split(",").toSet()

        _achievementTotalWins.value = prefs.getInt("key_ach_total_wins", 0)
        _achievementExtremeWeatherCount.value = prefs.getInt("key_ach_extreme", 0)
    }

    fun earnGold(amount: Int) {
        val newVal = _gold.value + amount
        _gold.value = newVal
        prefs.edit().putInt("key_gold", newVal).apply()
    }

    fun spendGold(amount: Int): Boolean {
        if (_gold.value < amount) return false
        val newVal = _gold.value - amount
        _gold.value = newVal
        prefs.edit().putInt("key_gold", newVal).apply()
        return true
    }

    fun obtainEquipment(equipmentName: String) {
        val current = _inventory.value.toMutableList()
        current.add(equipmentName)
        _inventory.value = current
        prefs.edit().putString("key_inventory", current.joinToString(",")).apply()
    }

    fun spendEquipment(equipmentName: String): Boolean {
        val current = _inventory.value.toMutableList()
        if (current.remove(equipmentName)) {
            _inventory.value = current
            prefs.edit().putString("key_inventory", current.joinToString(",")).apply()
            return true
        }
        return false
    }

    fun selectTitle(title: String) {
        if (_unlockedTitles.value.contains(title)) {
            _activeTitle.value = title
            prefs.edit().putString("key_active_title", title).apply()
        }
    }

    fun unlockTitle(title: String) {
        if (!_unlockedTitles.value.contains(title)) {
            val current = _unlockedTitles.value.toMutableList()
            current.add(title)
            _unlockedTitles.value = current
            prefs.edit().putString("key_unlocked_titles", current.joinToString(",")).apply()
        }
    }

    // Quest Increments
    fun incrementWaterCatch() {
        val newVal = _questWaterCatchCount.value + 1
        _questWaterCatchCount.value = newVal
        prefs.edit().putInt("key_quest_water", newVal).apply()
    }

    fun incrementExploreCount() {
        val newVal = _questExploreCount.value + 1
        _questExploreCount.value = newVal
        prefs.edit().putInt("key_quest_explore", newVal).apply()
    }

    fun incrementBattleWins() {
        val newVal = _questBattleWinCount.value + 1
        _questBattleWinCount.value = newVal
        prefs.edit().putInt("key_quest_battle", newVal).apply()

        // Total wins for achievements
        val totalWins = _achievementTotalWins.value + 1
        _achievementTotalWins.value = totalWins
        prefs.edit().putInt("key_ach_total_wins", totalWins).apply()

        if (totalWins >= 5) {
            unlockTitle("폭풍 정복자")
        }
        if (totalWins >= 10) {
            unlockTitle("백전노장 대장")
        }
    }

    fun markGhostFound() {
        _questGhostFound.value = true
        prefs.edit().putBoolean("key_quest_ghost", true).apply()
    }

    fun claimQuest(questId: String, goldReward: Int, itemReward: String?) {
        val current = _claimedQuests.value.toMutableSet()
        if (current.add(questId)) {
            _claimedQuests.value = current
            prefs.edit().putString("key_claimed_quests", current.joinToString(",")).apply()
            earnGold(goldReward)
            if (itemReward != null) {
                obtainEquipment(itemReward)
            }
        }
    }

    fun resetDaily() {
        _questWaterCatchCount.value = 0
        _questExploreCount.value = 0
        _questBattleWinCount.value = 0
        _questGhostFound.value = false
        _claimedQuests.value = emptySet()

        prefs.edit()
            .putInt("key_quest_water", 0)
            .putInt("key_quest_explore", 0)
            .putInt("key_quest_battle", 0)
            .putBoolean("key_quest_ghost", false)
            .putString("key_claimed_quests", "")
            .apply()
    }

    fun incrementExtremeWeatherCount() {
         val newVal = _achievementExtremeWeatherCount.value + 1
         _achievementExtremeWeatherCount.value = newVal
         prefs.edit().putInt("key_ach_extreme", newVal).apply()

         if (newVal >= 3) {
             unlockTitle("날씨 관찰자")
         }
    }
}
