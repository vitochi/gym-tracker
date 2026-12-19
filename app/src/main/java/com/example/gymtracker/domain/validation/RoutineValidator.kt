package com.example.gymtracker.domain.validation

import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import kotlin.math.abs

/** Problemas que impiden guardar una rutina. */
enum class RoutineIssue(val message: String) {
    BLANK_ROUTINE_NAME("La rutina necesita un nombre."),
    DAY_COUNT_MISMATCH("La rutina debe tener un día por cada día de la división."),
    DUPLICATE_DAY_INDEX("Hay dos días con la misma posición."),
    BLANK_DAY_NAME("Todos los días necesitan un nombre."),
    DAY_WITHOUT_EXERCISES("Cada día necesita al menos un ejercicio."),
    DUPLICATE_EXERCISE_POSITION("Hay dos ejercicios en la misma posición del día."),
    BLANK_EXERCISE_NAME("Todos los ejercicios necesitan un nombre."),
    INVALID_TARGET_SETS("Las series objetivo deben estar entre 1 y 8."),
    INVALID_TARGET_REPS("El objetivo de repeticiones no es válido."),
    NO_MUSCLE_GROUP("Cada ejercicio necesita al menos un grupo muscular."),
    INVALID_TARGET_RPE("El RPE objetivo debe estar entre 1 y 10, en pasos de 0,5."),
}

data class ExerciseDraft(
    val name: String,
    val position: Int,
    val targetSets: Int,
    val targetRepsMin: Int,
    val targetRepsMax: Int,
    val muscleGroups: List<MuscleGroup>,
    val equipmentType: EquipmentType,
    val weightLoadMode: WeightLoadMode,
    val weightUnit: WeightUnit,
    val repMode: RepTargetMode = RepTargetMode.RANGE,
    val targetRpe: Double? = null,
    val techniqueKey: String? = null,
)

data class DayDraft(
    val dayIndex: Int,
    val name: String,
    val exercises: List<ExerciseDraft>,
    val focus: String = "",
)

data class RoutineDraft(
    val name: String,
    val split: TrainingSplit,
    val days: List<DayDraft>,
)

data class ValidationResult(val issues: List<RoutineIssue>) {
    val isValid: Boolean get() = issues.isEmpty()
}

/**
 * Reglas de negocio de una rutina antes de guardarla.
 *
 * La UI puede validar mientras se edita, pero la comprobación definitiva vive
 * aquí para que no dependa de los widgets.
 */
object RoutineValidator {

    const val MIN_SETS = 1
    const val MAX_SETS = 8
    const val MIN_REPS = 1
    const val MAX_REPS = 50
    const val MIN_RPE = 1.0
    const val MAX_RPE = 10.0
    const val RPE_STEP = 0.5

    /** RPE válido: dentro de 1-10 y en pasos de 0,5. */
    fun isValidRpe(value: Double): Boolean {
        if (value < MIN_RPE || value > MAX_RPE) return false
        val steps = value / RPE_STEP
        return abs(steps - Math.round(steps)) < 1e-9
    }

    fun validate(draft: RoutineDraft): ValidationResult {
        val issues = linkedSetOf<RoutineIssue>()

        if (draft.name.isBlank()) issues += RoutineIssue.BLANK_ROUTINE_NAME
        if (draft.days.size != draft.split.days) issues += RoutineIssue.DAY_COUNT_MISMATCH
        if (draft.days.map { it.dayIndex }.toSet().size != draft.days.size) {
            issues += RoutineIssue.DUPLICATE_DAY_INDEX
        }

        draft.days.forEach { day ->
            if (day.name.isBlank()) issues += RoutineIssue.BLANK_DAY_NAME
            if (day.exercises.isEmpty()) issues += RoutineIssue.DAY_WITHOUT_EXERCISES
            if (day.exercises.map { it.position }.toSet().size != day.exercises.size) {
                issues += RoutineIssue.DUPLICATE_EXERCISE_POSITION
            }
            day.exercises.forEach { exercise ->
                if (exercise.name.isBlank()) issues += RoutineIssue.BLANK_EXERCISE_NAME
                if (exercise.muscleGroups.isEmpty()) issues += RoutineIssue.NO_MUSCLE_GROUP
                if (exercise.targetSets !in MIN_SETS..MAX_SETS) issues += RoutineIssue.INVALID_TARGET_SETS
                if (exercise.targetRepsMin < MIN_REPS ||
                    exercise.targetRepsMax > MAX_REPS ||
                    exercise.targetRepsMax < exercise.targetRepsMin ||
                    (exercise.repMode == RepTargetMode.FIXED &&
                        exercise.targetRepsMin != exercise.targetRepsMax)
                ) {
                    issues += RoutineIssue.INVALID_TARGET_REPS
                }
                exercise.targetRpe?.let { rpe ->
                    if (!isValidRpe(rpe)) issues += RoutineIssue.INVALID_TARGET_RPE
                }
            }
        }

        return ValidationResult(issues.toList())
    }
}
