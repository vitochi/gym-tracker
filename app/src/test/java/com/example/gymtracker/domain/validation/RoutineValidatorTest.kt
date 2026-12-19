package com.example.gymtracker.domain.validation

import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineValidatorTest {

    private fun exercise(
        position: Int = 0,
        name: String = "Press de banca",
        sets: Int = 4,
        repsMin: Int = 8,
        repsMax: Int = 12,
        repMode: RepTargetMode = RepTargetMode.RANGE,
        rpe: Double? = null,
        muscleGroups: List<MuscleGroup> = listOf(MuscleGroup.PECHO),
    ) = ExerciseDraft(
        name = name,
        position = position,
        targetSets = sets,
        targetRepsMin = repsMin,
        targetRepsMax = repsMax,
        muscleGroups = muscleGroups,
        equipmentType = EquipmentType.FREE_WEIGHT,
        weightLoadMode = WeightLoadMode.TOTAL,
        weightUnit = WeightUnit.KG,
        repMode = repMode,
        targetRpe = rpe,
    )

    private fun draft(
        name: String = "Mi rutina",
        split: TrainingSplit = TrainingSplit.THREE_DAYS,
        days: List<DayDraft> = listOf(
            DayDraft(0, "Día 1", listOf(exercise())),
            DayDraft(1, "Día 2", listOf(exercise())),
            DayDraft(2, "Día 3", listOf(exercise())),
        ),
    ) = RoutineDraft(name = name, split = split, days = days)

    @Test
    fun `una rutina correcta no tiene problemas`() {
        val result = RoutineValidator.validate(draft())

        assertTrue(result.isValid)
        assertTrue(result.issues.isEmpty())
    }

    @Test
    fun `detecta un numero de dias incorrecto`() {
        val result = RoutineValidator.validate(
            draft(
                split = TrainingSplit.FIVE_DAYS,
                days = listOf(DayDraft(0, "Día 1", listOf(exercise()))),
            ),
        )

        assertFalse(result.isValid)
        assertTrue(result.issues.contains(RoutineIssue.DAY_COUNT_MISMATCH))
    }

    @Test
    fun `detecta indices de dia repetidos`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise())),
                    DayDraft(0, "Día 2", listOf(exercise())),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.DUPLICATE_DAY_INDEX))
    }

    @Test
    fun `detecta un dia sin ejercicios`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise())),
                    DayDraft(1, "Día 2", emptyList()),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.DAY_WITHOUT_EXERCISES))
    }

    @Test
    fun `detecta posiciones de ejercicio repetidas`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(position = 0), exercise(position = 0))),
                    DayDraft(1, "Día 2", listOf(exercise())),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.DUPLICATE_EXERCISE_POSITION))
    }

    @Test
    fun `detecta nombres vacios`() {
        val result = RoutineValidator.validate(
            draft(
                name = "  ",
                days = listOf(
                    DayDraft(0, "", listOf(exercise(name = ""))),
                    DayDraft(1, "Día 2", listOf(exercise())),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.BLANK_ROUTINE_NAME))
        assertTrue(result.issues.contains(RoutineIssue.BLANK_DAY_NAME))
        assertTrue(result.issues.contains(RoutineIssue.BLANK_EXERCISE_NAME))
    }

    @Test
    fun `detecta series objetivo fuera de rango`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(sets = 0))),
                    DayDraft(1, "Día 2", listOf(exercise(sets = 9))),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertEquals(1, result.issues.count { it == RoutineIssue.INVALID_TARGET_SETS })
        assertEquals(1, result.issues.size)
    }

    @Test
    fun `detecta un rango de repeticiones invalido`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(repsMin = 12, repsMax = 8))),
                    DayDraft(1, "Día 2", listOf(exercise(repsMin = 0))),
                    DayDraft(2, "Día 3", listOf(exercise(repsMax = 60))),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.INVALID_TARGET_REPS))
    }

    @Test
    fun `acepta repeticiones fijas y rpe en pasos de medio punto`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(
                        0,
                        "Día 1",
                        listOf(
                            exercise(
                                repsMin = 10,
                                repsMax = 10,
                                repMode = RepTargetMode.FIXED,
                                rpe = 8.5,
                            ),
                        ),
                    ),
                    DayDraft(1, "Día 2", listOf(exercise(rpe = 6.0))),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun `detecta un rpe fuera de rango o sin pasos de medio punto`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(rpe = 8.3))),
                    DayDraft(1, "Día 2", listOf(exercise(rpe = 10.5))),
                    DayDraft(2, "Día 3", listOf(exercise(rpe = 0.5))),
                ),
            ),
        )

        assertEquals(1, result.issues.count { it == RoutineIssue.INVALID_TARGET_RPE })
    }

    @Test
    fun `detecta repeticiones fijas con minimo y maximo distintos`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(
                        0,
                        "Día 1",
                        listOf(exercise(repsMin = 10, repsMax = 12, repMode = RepTargetMode.FIXED)),
                    ),
                    DayDraft(1, "Día 2", listOf(exercise())),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.INVALID_TARGET_REPS))
    }

    @Test
    fun `detecta un ejercicio sin grupos musculares`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(muscleGroups = emptyList()))),
                    DayDraft(1, "Día 2", listOf(exercise())),
                    DayDraft(2, "Día 3", listOf(exercise())),
                ),
            ),
        )

        assertTrue(result.issues.contains(RoutineIssue.NO_MUSCLE_GROUP))
    }

    @Test
    fun `los problemas no se repiten`() {
        val result = RoutineValidator.validate(
            draft(
                days = listOf(
                    DayDraft(0, "Día 1", listOf(exercise(sets = 0), exercise(position = 1, sets = 0))),
                    DayDraft(1, "Día 2", listOf(exercise(sets = 0))),
                    DayDraft(2, "Día 3", listOf(exercise(sets = 0))),
                ),
            ),
        )

        assertEquals(result.issues.distinct(), result.issues)
    }
}
