package com.example.gymtracker.ui.screens.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.repository.RoutineRepository
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.split.SplitTemplates
import com.example.gymtracker.domain.validation.RoutineValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Edición de una rutina ya creada.
 *
 * El estado es un borrador en memoria; nada toca la base de datos hasta pulsar
 * «Guardar rutina», donde se valida con [RoutineValidator] y se persiste.
 */
class RoutineEditorViewModel(
    private val repository: RoutineRepository,
    private val routineId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineEditorUiState())
    val uiState: StateFlow<RoutineEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val routine = repository.routine(routineId)
            if (routine == null) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
                return@launch
            }
            val days = routine.daysSorted.map { dayWithExercises ->
                DayEditorState(
                    dayIndex = dayWithExercises.day.dayIndex,
                    name = dayWithExercises.day.name,
                    focus = dayWithExercises.day.focus,
                    exercises = dayWithExercises.exercisesSorted.map { it.toEditorState() },
                )
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    routineName = routine.routine.name,
                    split = routine.routine.split,
                    days = days,
                    selectedDayPosition = 0,
                )
            }
        }
    }

    fun onRoutineNameChange(value: String) {
        _uiState.update { it.copy(routineName = value, issues = emptyList(), saveFailed = false) }
    }

    /**
     * Cambia la división. Si se quitan días con ejercicios pide confirmación
     * antes de descartarlos.
     */
    fun onSplitChange(split: TrainingSplit) {
        val state = _uiState.value
        if (split == state.split) return

        val removedDays = state.days.drop(split.days)
        if (removedDays.any { it.exercises.isNotEmpty() }) {
            _uiState.update { it.copy(pendingSplit = split) }
        } else {
            applySplit(split)
        }
    }

    fun confirmSplitChange() {
        val pending = _uiState.value.pendingSplit ?: return
        applySplit(pending)
    }

    fun cancelSplitChange() {
        _uiState.update { it.copy(pendingSplit = null) }
    }

    private fun applySplit(split: TrainingSplit) {
        val state = _uiState.value
        val templates = SplitTemplates.forSplit(split).associateBy { it.dayIndex }
        val days = (0 until split.days).map { index ->
            state.days.getOrNull(index) ?: DayEditorState(
                dayIndex = index,
                name = templates.getValue(index).name,
                focus = templates.getValue(index).focus,
                exercises = emptyList(),
            )
        }
        _uiState.update {
            it.copy(
                split = split,
                days = days,
                selectedDayPosition = it.selectedDayPosition.coerceIn(0, days.lastIndex),
                pendingSplit = null,
                issues = emptyList(),
                saveFailed = false,
            )
        }
    }

    fun onSelectDay(position: Int) {
        _uiState.update { state ->
            if (position !in state.days.indices) state else state.copy(selectedDayPosition = position)
        }
    }

    fun onDayNameChange(position: Int, value: String) {
        updateDay(position) { it.copy(name = value) }
    }

    fun onDayFocusChange(position: Int, value: String) {
        updateDay(position) { it.copy(focus = value) }
    }

    fun addExercise(exercise: ExerciseEditorState) {
        val position = _uiState.value.selectedDayPosition
        updateDay(position) { day -> day.copy(exercises = day.exercises + exercise) }
    }

    fun updateExercise(localId: String, exercise: ExerciseEditorState) {
        val position = _uiState.value.selectedDayPosition
        updateDay(position) { day ->
            day.copy(
                exercises = day.exercises.map { current ->
                    if (current.localId == localId) exercise else current
                },
            )
        }
    }

    fun removeExercise(localId: String) {
        val position = _uiState.value.selectedDayPosition
        updateDay(position) { day ->
            day.copy(exercises = day.exercises.filterNot { it.localId == localId })
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading || state.loadFailed) return

        val draft = state.toDraft()
        val validation = RoutineValidator.validate(draft)
        if (!validation.isValid) {
            _uiState.update { it.copy(issues = validation.issues, saveFailed = false) }
            return
        }

        _uiState.update { it.copy(isSaving = true, issues = emptyList(), saveFailed = false) }
        viewModelScope.launch {
            runCatching { repository.saveRoutine(routineId, draft) }
                .onSuccess {
                    _uiState.update { current -> current.copy(isSaving = false, saved = true) }
                }
                .onFailure {
                    _uiState.update { current -> current.copy(isSaving = false, saveFailed = true) }
                }
        }
    }

    private fun updateDay(
        position: Int,
        transform: (DayEditorState) -> DayEditorState,
    ) {
        _uiState.update { state ->
            if (position !in state.days.indices) return@update state
            state.copy(
                days = state.days.mapIndexed { index, day ->
                    if (index == position) transform(day) else day
                },
                issues = emptyList(),
                saveFailed = false,
            )
        }
    }
}
