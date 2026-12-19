package com.example.gymtracker.ui.screens.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.repository.RoutineRepository
import com.example.gymtracker.domain.model.TrainingSplit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Resumen de una rutina tal como se pinta en la lista. */
data class RoutineSummary(
    val id: String,
    val name: String,
    val split: TrainingSplit,
    val updatedAt: Long,
)

data class RoutineListUiState(
    val isLoading: Boolean = true,
    val routines: List<RoutineSummary> = emptyList(),
)

class RoutineListViewModel(
    private val repository: RoutineRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineListUiState())
    val uiState: StateFlow<RoutineListUiState> = _uiState.asStateFlow()

    private val _createdRoutineId = MutableStateFlow<String?>(null)
    val createdRoutineId: StateFlow<String?> = _createdRoutineId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeRoutines().collect { routines ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        routines = routines.map { routine ->
                            RoutineSummary(
                                id = routine.id,
                                name = routine.name,
                                split = routine.split,
                                updatedAt = routine.updatedAt,
                            )
                        },
                    )
                }
            }
        }
    }

    /** Crea la rutina con la plantilla de días de la división y avisa para abrirla. */
    fun createRoutine(name: String, split: TrainingSplit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            runCatching { repository.createRoutine(name, split) }
                .onSuccess { routineId -> _createdRoutineId.value = routineId }
        }
    }

    fun consumeCreatedRoutine() {
        _createdRoutineId.value = null
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch { repository.deleteRoutine(routineId) }
    }
}
