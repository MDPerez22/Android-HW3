package com.example.navdatalayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn

sealed interface PlanetsUiState {
    data object Loading : PlanetsUiState
    data object Empty : PlanetsUiState
    data class Error(val message: String) : PlanetsUiState
    data class Success(val planets: List<Item>) : PlanetsUiState
}

class PlanetsViewModel(
    private val repo: PlanetRepository = InMemoryPlanetRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<PlanetsUiState>(PlanetsUiState.Loading)
    val uiState: StateFlow<PlanetsUiState> = _uiState.asStateFlow()

    init {
        observePlanets()
    }

    private fun observePlanets() {
        repo.planets()
            .onEach { planets ->
                _uiState.value =
                    if (planets.isEmpty()) PlanetsUiState.Empty
                    else PlanetsUiState.Success(planets)
            }
            .catch { throwable ->
                _uiState.value =
                    PlanetsUiState.Error(throwable.message ?: "Failed to load planets")
            }
            .launchIn(viewModelScope)
    }

    fun retry() {
        _uiState.value = PlanetsUiState.Loading
        observePlanets()
    }
}