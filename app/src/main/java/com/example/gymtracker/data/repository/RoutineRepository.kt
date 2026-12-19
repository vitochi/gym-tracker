package com.example.gymtracker.data.repository

import androidx.room.withTransaction
import com.example.gymtracker.data.local.GymDatabase
import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.RoutineEntity
import com.example.gymtracker.data.local.entity.TrainingDayEntity
import com.example.gymtracker.data.local.relation.RoutineWithDays
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.split.SplitTemplates
import com.example.gymtracker.domain.validation.RoutineDraft
import com.example.gymtracker.domain.validation.RoutineValidator
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * Acceso a rutinas, días y ejercicios.
 *
 * Al guardar se conservan los ids de los días (por `dayIndex`) y de los
 * ejercicios (por día + nombre) para que el histórico de series no pierda el
 * enlace con el ejercicio que se está editando.
 */
class RoutineRepository(private val database: GymDatabase) {

    private val routineDao = database.routineDao()
    private val dayDao = database.trainingDayDao()
    private val exerciseDao = database.exerciseDao()

    fun observeRoutines(): Flow<List<RoutineEntity>> = routineDao.observeAll()

    fun observeRoutinesWithDays(): Flow<List<RoutineWithDays>> = routineDao.observeAllWithDays()

    fun observeRoutine(routineId: String): Flow<RoutineWithDays?> =
        routineDao.observeWithDays(routineId)

    suspend fun routine(routineId: String): RoutineWithDays? = routineDao.findWithDays(routineId)

    /**
     * Crea una rutina vacía con la plantilla de días de la división elegida.
     * Devuelve el id de la rutina creada.
     */
    suspend fun createRoutine(
        name: String,
        split: TrainingSplit,
        now: Long = System.currentTimeMillis(),
    ): String {
        require(name.isNotBlank()) { "La rutina necesita un nombre." }

        val routineId = UUID.randomUUID().toString()
        val routine = RoutineEntity(
            id = routineId,
            name = name.trim(),
            split = split,
            createdAt = now,
            updatedAt = now,
        )
        val days = SplitTemplates.forSplit(split).map { template ->
            TrainingDayEntity(
                id = UUID.randomUUID().toString(),
                routineId = routineId,
                dayIndex = template.dayIndex,
                name = template.name,
                focus = template.focus,
            )
        }

        database.withTransaction {
            routineDao.upsert(routine)
            dayDao.upsertAll(days)
        }
        return routineId
    }

    /**
     * Guarda la rutina completa. Lanza [IllegalArgumentException] si el borrador
     * no pasa [RoutineValidator].
     */
    suspend fun saveRoutine(
        routineId: String,
        draft: RoutineDraft,
        now: Long = System.currentTimeMillis(),
    ): String {
        val validation = RoutineValidator.validate(draft)
        require(validation.isValid) {
            validation.issues.joinToString(separator = " ") { it.message }
        }

        val existing = routineDao.findWithDays(routineId)
        val existingDayByIndex = existing?.days.orEmpty().associateBy { it.day.dayIndex }

        val days = draft.days.map { day ->
            TrainingDayEntity(
                id = existingDayByIndex[day.dayIndex]?.day?.id ?: UUID.randomUUID().toString(),
                routineId = routineId,
                dayIndex = day.dayIndex,
                name = day.name.trim(),
                focus = day.focus.trim(),
            )
        }
        val dayIdByIndex = days.associate { it.dayIndex to it.id }

        val existingExerciseIds = existing?.days.orEmpty()
            .flatMap { dayWithExercises ->
                dayWithExercises.exercises.map {
                    (dayWithExercises.day.dayIndex to it.name) to it.id
                }
            }
            .toMap()

        val exercises = draft.days.flatMap { day ->
            day.exercises.map { exercise ->
                ExerciseEntity(
                    id = existingExerciseIds[day.dayIndex to exercise.name.trim()]
                        ?: UUID.randomUUID().toString(),
                    trainingDayId = dayIdByIndex.getValue(day.dayIndex),
                    name = exercise.name.trim(),
                    muscleGroups = exercise.muscleGroups,
                    equipmentType = exercise.equipmentType,
                    weightLoadMode = exercise.weightLoadMode,
                    weightUnit = exercise.weightUnit,
                    position = exercise.position,
                    targetSets = exercise.targetSets,
                    targetRepsMin = exercise.targetRepsMin,
                    targetRepsMax = exercise.targetRepsMax,
                    repMode = exercise.repMode,
                    targetRpe = exercise.targetRpe,
                    techniqueKey = exercise.techniqueKey,
                )
            }
        }

        val routine = RoutineEntity(
            id = routineId,
            name = draft.name.trim(),
            split = draft.split,
            createdAt = existing?.routine?.createdAt ?: now,
            updatedAt = now,
        )

        database.withTransaction {
            routineDao.upsert(routine)
            dayDao.upsertAll(days)
            dayDao.deleteExcept(routineId, days.map { it.id })

            if (exercises.isEmpty()) {
                exerciseDao.deleteAllInRoutine(routineId)
            } else {
                exerciseDao.upsertAll(exercises)
                exerciseDao.deleteExcept(routineId, exercises.map { it.id })
            }
        }
        return routineId
    }

    suspend fun deleteRoutine(routineId: String) {
        routineDao.deleteById(routineId)
    }
}
