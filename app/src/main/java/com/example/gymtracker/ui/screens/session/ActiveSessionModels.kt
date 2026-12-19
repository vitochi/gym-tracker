package com.example.gymtracker.ui.screens.session

import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity
import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.session.SessionComparison

/** Texto que el usuario está escribiendo para una serie concreta. */
data class SetInputState(
    val weightText: String = "",
    val repsText: String = "",
    val rpeText: String = "",
    val weightError: Boolean = false,
    val repsError: Boolean = false,
    val rpeError: Boolean = false,
    val saveFailed: Boolean = false,
)

/** Un ejercicio del día con sus referencias, series registradas y campos de entrada. */
data class SessionExerciseState(
    val exercise: ExerciseEntity,
    val previousSets: List<SetEntry>,
    val loggedSets: List<WorkoutSetEntity>,
    val comparison: SessionComparison?,
    /** Un campo por serie objetivo, en orden (índice 0 = serie 1). */
    val inputs: List<SetInputState>,
) {
    val previousBySetNumber: Map<Int, SetEntry>
        get() = previousSets.associateBy { it.setNumber }

    val loggedBySetNumber: Map<Int, WorkoutSetEntity>
        get() = loggedSets.associateBy { it.setNumber }
}

data class ActiveSessionUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val session: WorkoutSessionEntity? = null,
    val exercises: List<SessionExerciseState> = emptyList(),
    val hasSets: Boolean = false,
    val restEnabled: Boolean = true,
    val restPresetSeconds: Int = 90,
    val restRemainingSeconds: Int? = null,
    val closeFailed: Boolean = false,
)

fun WorkoutSetEntity.toSetEntry(): SetEntry = SetEntry(
    setNumber = setNumber,
    reps = reps,
    weight = weight,
    unit = weightUnit,
    loadMode = weightLoadMode,
    rpe = rpe,
)
