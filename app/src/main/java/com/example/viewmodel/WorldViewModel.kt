package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.WeatherRepository
import com.example.domain.engine.WorldStateEngine
import com.example.domain.model.WorldState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorldViewModel(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    sealed interface WorldUiState {
        object Loading : WorldUiState
        data class Success(val worldState: WorldState, val rareTypes: Pair<String, String>) : WorldUiState
        data class Error(val message: String) : WorldUiState
    }

    private val _uiState = MutableStateFlow<WorldUiState>(WorldUiState.Loading)
    val uiState: StateFlow<WorldUiState> = _uiState.asStateFlow()

    init {
        loadWorldState(null, null)
    }

    fun loadWorldState(lat: Double?, lon: Double?, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = WorldUiState.Loading
            try {
                val state = weatherRepository.resolveWorldState(lat, lon, forceRefresh)
                // Determine today's rare types from weather
                val rareTypes = WorldStateEngine.determineRareTypes(state.weather, state.temperature)
                _uiState.value = WorldUiState.Success(state, rareTypes)
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = WorldUiState.Error("날씨 정보를 불러오지 못했습니다. 네트워크 상황을 확인해 주세요.")
            }
        }
    }

    companion object {
        fun provideFactory(repository: WeatherRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WorldViewModel(repository) as T
                }
            }
    }
}
