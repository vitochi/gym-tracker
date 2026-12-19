package com.example.gymtracker.ui.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.gymtracker.R
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit

/**
 * Nombres visibles de los enums del dominio.
 *
 * Las etiquetas viven en `strings.xml` para que toda la copia de la app quede en
 * un solo sitio; los enums se persisten por su nombre, nunca por estas etiquetas.
 */
@Composable
fun TrainingSplit.labelText(): String = stringResource(R.string.split_days, days)

@Composable
fun MuscleGroup.labelText(): String = stringResource(muscleGroupRes(this))

/** Varios grupos musculares en una sola línea, sin repetir. */
@Composable
fun muscleGroupsLabel(groups: List<MuscleGroup>): String =
    groups.distinct().map { stringResource(muscleGroupRes(it)) }.joinToString(" · ")

private fun muscleGroupRes(group: MuscleGroup): Int = when (group) {
    MuscleGroup.PECHO -> R.string.muscle_pecho
    MuscleGroup.ESPALDA -> R.string.muscle_espalda
    MuscleGroup.LUMBAR -> R.string.muscle_lumbar
    MuscleGroup.HOMBROS -> R.string.muscle_hombros
    MuscleGroup.BICEPS -> R.string.muscle_biceps
    MuscleGroup.TRICEPS -> R.string.muscle_triceps
    MuscleGroup.ANTEBRAZO -> R.string.muscle_antebrazo
    MuscleGroup.TRAPECIO -> R.string.muscle_trapecio
    MuscleGroup.CUADRICEPS -> R.string.muscle_cuadriceps
    MuscleGroup.FEMORALES -> R.string.muscle_femorales
    MuscleGroup.GLUTEOS -> R.string.muscle_gluteos
    MuscleGroup.GEMELOS -> R.string.muscle_gemelos
    MuscleGroup.ABDOMEN -> R.string.muscle_abdomen
}

@Composable
fun EquipmentType.labelText(): String = stringResource(
    when (this) {
        EquipmentType.FREE_WEIGHT -> R.string.equipment_free_weight
        EquipmentType.MACHINE -> R.string.equipment_machine
    },
)

@Composable
fun WeightUnit.labelText(): String = stringResource(
    when (this) {
        WeightUnit.KG -> R.string.unit_kg
        WeightUnit.LB -> R.string.unit_lb
    },
)

@Composable
fun WeightLoadMode.labelText(): String = stringResource(
    when (this) {
        WeightLoadMode.TOTAL -> R.string.load_total
        WeightLoadMode.PER_DUMBBELL_OR_SIDE -> R.string.load_per_side
    },
)

@Composable
fun RepTargetMode.labelText(): String = stringResource(
    when (this) {
        RepTargetMode.RANGE -> R.string.rep_mode_range
        RepTargetMode.FIXED -> R.string.rep_mode_fixed
    },
)

/** «8-12 reps» o «10 reps» según el modo del ejercicio. */
@Composable
fun repTargetSummary(mode: RepTargetMode, repsMin: Int, repsMax: Int): String =
    if (mode == RepTargetMode.FIXED) {
        stringResource(R.string.routine_exercise_reps_fixed, repsMin)
    } else {
        stringResource(R.string.routine_exercise_reps_range, repsMin, repsMax)
    }
