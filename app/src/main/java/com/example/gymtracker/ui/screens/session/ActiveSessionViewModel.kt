package com.example.gymtracker.ui.screens.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity
import com.example.gymtracker.data.repository.WorkoutRepository
import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.session.SessionComparator
import com.example.gymtracker.domain.validation.RoutineValidator
import com.example.gymtracker.domain.weight.WeightCalculator
import com.example.gymtracker.ui.text.formatDecimal
import com.example.gymtracker.ui.text.parseDecimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Sesión activa: registro de series y comparación en directo contra la última
 * sesión del mismo ejercicio.
 *
 * Las series se guardan una a una en Room; la comparación se recalcula con la
 * lógica pura de `domain/session` cada vez que cambia la sesión. El temporizador
 * de descanso vive solo en memoria y nunca bloquea el registro.
 */
class ActiveSessionViewModel(
    private val repository: WorkoutRepository,
    private val sessionId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveSessionUiState())
    val uiState: StateFlow<ActiveSessionUiState> = _uiState.asStateFlow()

    private val _closed = MutableStateFlow(false)
    val closed: StateFlow<Boolean> = _closed.asStateFlow()

    private var restJob: Job? = null

    init {
        loadSession()
    }

    private fun loadSession() {
        viewModelScope.launch {
            val session = runCatching { repository.session(sessionId) }.getOrNull()
            if (session == null) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
                return@launch
            }

            val exercises = runCatching {
                session.trainingDayId
                    ?.let { dayId -> repository.exercisesForDay(dayId) }
                    .orEmpty()
            }.getOrDefault(emptyList())
            val previousByExercise = exercises.associate { exercise ->
                exercise.id to runCatching {
                    repository.previousSets(
                        exerciseId = exercise.id,
                        excludeSessionId = sessionId,
                    )
                }.getOrDefault(emptyList())
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    session = session,
                    exercises = exercises.map { exercise ->
                        val previous = previousByExercise[exercise.id].orEmpty()
                        SessionExerciseState(
                            exercise = exercise,
                            previousSets = previous,
                            loggedSets = emptyList(),
                            comparison = null,
                            inputs = buildInputs(exercise, previous),
                        )
                    },
                )
            }

            repository.observeSessionWithSets(sessionId).collect { sessionWithSets ->
                applyLoggedSets(sessionWithSets?.sets.orEmpty())
            }
        }
    }

    private fun buildInputs(
        exercise: ExerciseEntity,
        previous: List<SetEntry>,
    ): List<SetInputState> {
        val previousBySetNumber = previous.associateBy { it.setNumber }
        return (1..exercise.targetSets).map { setNumber ->
            val reference = previousBySetNumber[setNumber]
            SetInputState(
                weightText = reference?.let {
                    formatDecimal(
                        WeightCalculator.displayWeight(
                            totalKilograms = it.totalKilograms,
                            unit = exercise.weightUnit,
                            mode = exercise.weightLoadMode,
                        ),
                    )
                }.orEmpty(),
                repsText = (reference?.reps ?: exercise.targetRepsMin).toString(),
                rpeText = (reference?.rpe ?: exercise.targetRpe)?.let { formatDecimal(it) }.orEmpty(),
            )
        }
    }

    private fun applyLoggedSets(loggedSets: List<WorkoutSetEntity>) {
        _uiState.update { state ->
            if (state.isLoading) return@update state
            state.copy(
                exercises = state.exercises.map { item ->
                    val currentSets = loggedSets
                        .filter { it.exerciseId == item.exercise.id }
                        .sortedBy { it.setNumber }
                    item.copy(
                        loggedSets = currentSets,
                        comparison = if (currentSets.isEmpty()) {
                            null
                        } else {
                            SessionComparator.compare(
                                current = currentSets.map { it.toSetEntry() },
                                previous = item.previousSets,
                            )
                        },
                    )
                },
                hasSets = loggedSets.isNotEmpty(),
            )
        }
    }

    fun onWeightChange(exerciseId: String, setNumber: Int, value: String) {
        if (value.length > 7) return
        val normalized = value.replace('.', ',')
        if (normalized.any { !it.isDigit() && it != ',' }) return
        if (normalized.count { it == ',' } > 1) return
        updateInput(exerciseId, setNumber) {
            it.copy(weightText = normalized, weightError = false, saveFailed = false)
        }
    }

    fun onRepsChange(exerciseId: String, setNumber: Int, value: String) {
        if (value.length > 3 || value.any { !it.isDigit() }) return
        updateInput(exerciseId, setNumber) {
            it.copy(repsText = value, repsError = false, saveFailed = false)
        }
    }

    fun onRpeChange(exerciseId: String, setNumber: Int, value: String) {
        val normalized = value.replace('.', ',')
        if (normalized.length > 4) return
        if (normalized.any { !it.isDigit() && it != ',' }) return
        if (normalized.count { it == ',' } > 1) return
        updateInput(exerciseId, setNumber) {
            it.copy(rpeText = normalized, rpeError = false, saveFailed = false)
        }
    }

    fun logSet(exerciseId: String, setNumber: Int) {
        val state = _uiState.value
        if (state.isLoading || state.loadFailed) return
        val item = state.exercises.firstOrNull { it.exercise.id == exerciseId } ?: return
        if (item.loggedBySetNumber.containsKey(setNumber)) return

        val input = item.inputs.getOrNull(setNumber - 1) ?: return
        val weight = if (input.weightText.isBlank()) 0.0 else parseDecimal(input.weightText)
        val reps = input.repsText.trim().toIntOrNull()
        val rpe = if (input.rpeText.isBlank()) null else parseDecimal(input.rpeText)

        val weightError = weight == null || weight < 0.0 || weight > 5000.0
        val repsError = reps == null || reps !in 1..200
        val rpeError = input.rpeText.isNotBlank() &&
            (rpe == null || !RoutineValidator.isValidRpe(rpe))
        if (weightError || repsError || rpeError) {
            updateInput(exerciseId, setNumber) {
                it.copy(
                    weightError = weightError,
                    repsError = repsError,
                    rpeError = rpeError,
                    saveFailed = false,
                )
            }
            return
        }

        val safeWeight = weight ?: 0.0
        val safeReps = reps ?: return
        viewModelScope.launch {
            runCatching {
                repository.logSet(
                    sessionId = sessionId,
                    exercise = item.exercise,
                    setNumber = setNumber,
                    reps = safeReps,
                    weight = safeWeight,
                    rpe = rpe,
                )
            }.onSuccess {
                prefillNextSet(
                    exerciseId = exerciseId,
                    nextSetNumber = setNumber + 1,
                    weightText = input.weightText,
                    repsText = safeReps.toString(),
                    rpeText = input.rpeText,
                )
                val current = _uiState.value
                if (current.restEnabled) startRest(current.restPresetSeconds)
            }.onFailure {
                updateInput(exerciseId, setNumber) { it.copy(saveFailed = true) }
            }
        }
    }

    fun deleteSet(setId: String) {
        viewModelScope.launch { runCatching { repository.deleteSet(setId) } }
    }

    fun onRestEnabledChange(enabled: Boolean) {
        _uiState.update { it.copy(restEnabled = enabled) }
        if (!enabled) skipRest()
    }

    fun onRestPresetChange(seconds: Int) {
        _uiState.update { it.copy(restPresetSeconds = seconds) }
    }

    fun startRest(seconds: Int) {
        restJob?.cancel()
        _uiState.update { it.copy(restRemainingSeconds = seconds) }
        restJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1
                _uiState.update { it.copy(restRemainingSeconds = remaining) }
            }
            _uiState.update { it.copy(restRemainingSeconds = null) }
        }
    }

    fun skipRest() {
        restJob?.cancel()
        restJob = null
        _uiState.update { it.copy(restRemainingSeconds = null) }
    }

    /** Termina la sesión, o la descarta si no llegó a registrar ninguna serie. */
    fun finish() {
        viewModelScope.launch {
            runCatching {
                if (_uiState.value.hasSets) {
                    repository.finishSession(sessionId)
                } else {
                    repository.deleteSession(sessionId)
                }
            }.onSuccess {
                _closed.value = true
            }.onFailure {
                _uiState.update { it.copy(closeFailed = true) }
            }
        }
    }

    fun discard() {
        viewModelScope.launch {
            runCatching { repository.deleteSession(sessionId) }
                .onSuccess { _closed.value = true }
                .onFailure { _uiState.update { it.copy(closeFailed = true) } }
        }
    }

    private fun prefillNextSet(
        exerciseId: String,
        nextSetNumber: Int,
        weightText: String,
        repsText: String,
        rpeText: String,
    ) {
        updateInput(exerciseId, nextSetNumber) { current ->
            current.copy(weightText = weightText, repsText = repsText, rpeText = rpeText)
        }
    }

    private fun updateInput(
        exerciseId: String,
        setNumber: Int,
        transform: (SetInputState) -> SetInputState,
    ) {
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.map { item ->
                    if (item.exercise.id != exerciseId) {
                        item
                    } else {
                        item.copy(
                            inputs = item.inputs.mapIndexed { index, input ->
                                if (index + 1 == setNumber) transform(input) else input
                            },
                        )
                    }
                },
            )
        }
    }

    override fun onCleared() {
        restJob?.cancel()
        super.onCleared()
    }
}
