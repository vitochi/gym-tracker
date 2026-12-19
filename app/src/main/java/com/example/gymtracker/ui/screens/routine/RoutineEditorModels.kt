package com.example.gymtracker.ui.screens.routine

import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import com.example.gymtracker.domain.validation.DayDraft
import com.example.gymtracker.domain.validation.ExerciseDraft
import com.example.gymtracker.domain.validation.RoutineDraft
import com.example.gymtracker.domain.validation.RoutineIssue
import java.util.UUID

/**
 * Ejercicio tal como se edita en pantalla.
 *
 * [localId] es solo una clave estable para listas y diálogos; el id real de la
 * base de datos lo conserva el repositorio según día y nombre.
 */
data class ExerciseEditorState(
    val localId: String = UUID.randomUUID().toString(),
    val name: String,
    val muscleGroups: List<MuscleGroup>,
    val equipmentType: EquipmentType,
    val weightUnit: WeightUnit,
    val weightLoadMode: WeightLoadMode,
    val targetSets: Int,
    val targetRepsMin: Int,
    val targetRepsMax: Int,
    val repMode: RepTargetMode = RepTargetMode.RANGE,
    val targetRpe: Double? = null,
    val techniqueKey: String? = null,
)

data class DayEditorState(
    val dayIndex: Int,
    val name: String,
    val focus: String,
    val exercises: List<ExerciseEditorState>,
)

data class RoutineEditorUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val routineName: String = "",
    val split: TrainingSplit = TrainingSplit.THREE_DAYS,
    val days: List<DayEditorState> = emptyList(),
    val selectedDayPosition: Int = 0,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val saveFailed: Boolean = false,
    val issues: List<RoutineIssue> = emptyList(),
    /** División pendiente de confirmar porque quitaría días con ejercicios. */
    val pendingSplit: TrainingSplit? = null,
) {
    val selectedDay: DayEditorState? get() = days.getOrNull(selectedDayPosition)
}

fun ExerciseEntity.toEditorState(): ExerciseEditorState = ExerciseEditorState(
    name = name,
    muscleGroups = muscleGroups,
    equipmentType = equipmentType,
    weightUnit = weightUnit,
    weightLoadMode = weightLoadMode,
    targetSets = targetSets,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    repMode = repMode,
    targetRpe = targetRpe,
    techniqueKey = techniqueKey,
)

fun ExerciseEditorState.toDraft(position: Int): ExerciseDraft = ExerciseDraft(
    name = name.trim(),
    position = position,
    targetSets = targetSets,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    muscleGroups = muscleGroups,
    equipmentType = equipmentType,
    weightLoadMode = weightLoadMode,
    weightUnit = weightUnit,
    repMode = repMode,
    targetRpe = targetRpe,
    techniqueKey = techniqueKey,
)

fun RoutineEditorUiState.toDraft(): RoutineDraft = RoutineDraft(
    name = routineName.trim(),
    split = split,
    days = days.map { day ->
        DayDraft(
            dayIndex = day.dayIndex,
            name = day.name,
            focus = day.focus,
            exercises = day.exercises.mapIndexed { index, exercise ->
                exercise.toDraft(position = index)
            },
        )
    },
)
