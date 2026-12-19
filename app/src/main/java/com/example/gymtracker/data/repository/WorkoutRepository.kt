package com.example.gymtracker.data.repository

import com.example.gymtracker.data.local.GymDatabase
import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity
import com.example.gymtracker.data.local.relation.WorkoutSessionWithSets
import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.progress.ExerciseProgress
import com.example.gymtracker.domain.progress.ExerciseSessionLog
import com.example.gymtracker.domain.progress.ProgressionCalculator
import com.example.gymtracker.domain.session.SessionComparison
import com.example.gymtracker.domain.session.SessionComparator
import com.example.gymtracker.domain.validation.RoutineValidator
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * Sesiones de entrenamiento y series registradas.
 *
 * La comparación con la sesión anterior y la progresión histórica se calculan
 * aquí, reutilizando la lógica pura de `domain/`.
 */
class WorkoutRepository(private val database: GymDatabase) {

    private val sessionDao = database.workoutSessionDao()
    private val setDao = database.workoutSetDao()
    private val exerciseDao = database.exerciseDao()

    fun observeSessions(): Flow<List<WorkoutSessionEntity>> = sessionDao.observeAll()

    suspend fun session(sessionId: String): WorkoutSessionEntity? = sessionDao.findById(sessionId)

    /** Ejercicios del día que se está entrenando, en el orden de la rutina. */
    suspend fun exercisesForDay(trainingDayId: String): List<ExerciseEntity> =
        exerciseDao.findByDay(trainingDayId)

    fun observeSessionWithSets(sessionId: String): Flow<WorkoutSessionWithSets?> =
        sessionDao.observeWithSets(sessionId)

    suspend fun latestSessionForDay(trainingDayId: String): WorkoutSessionEntity? =
        sessionDao.findLatestForDay(trainingDayId)

    suspend fun startSession(
        routineId: String?,
        routineName: String,
        trainingDayId: String?,
        dayName: String,
        now: Long = System.currentTimeMillis(),
    ): String {
        val session = WorkoutSessionEntity(
            id = UUID.randomUUID().toString(),
            routineId = routineId,
            trainingDayId = trainingDayId,
            routineName = routineName,
            dayName = dayName,
            startedAt = now,
        )
        sessionDao.upsert(session)
        return session.id
    }

    suspend fun finishSession(
        sessionId: String,
        now: Long = System.currentTimeMillis(),
    ) {
        val session = sessionDao.findById(sessionId) ?: return
        sessionDao.upsert(session.copy(finishedAt = now))
    }

    suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteById(sessionId)
    }

    /**
     * Registra una serie. La unidad y el modo de carga salen del ejercicio para
     * que el histórico quede autocontenido aunque luego se edite la rutina.
     */
    suspend fun logSet(
        sessionId: String,
        exercise: ExerciseEntity,
        setNumber: Int,
        reps: Int,
        weight: Double,
        rpe: Double? = null,
        now: Long = System.currentTimeMillis(),
    ): String {
        require(setNumber > 0) { "El número de serie debe ser mayor que cero." }
        require(reps > 0) { "Las repeticiones deben ser mayores que cero." }
        require(weight >= 0.0) { "El peso no puede ser negativo." }
        require(rpe == null || RoutineValidator.isValidRpe(rpe)) {
            "El RPE debe estar entre 1 y 10, en pasos de 0,5."
        }

        val set = WorkoutSetEntity(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = setNumber,
            reps = reps,
            weight = weight,
            weightUnit = exercise.weightUnit,
            weightLoadMode = exercise.weightLoadMode,
            rpe = rpe,
            completedAt = now,
        )
        setDao.upsert(set)
        return set.id
    }

    suspend fun deleteSet(setId: String) {
        setDao.deleteById(setId)
    }

    /** Series de la última sesión anterior del ejercicio, para mostrar en directo. */
    suspend fun previousSets(
        exerciseId: String,
        excludeSessionId: String = "",
    ): List<SetEntry> =
        setDao.previousSessionSets(exerciseId, excludeSessionId).map { it.toSetEntry() }

    /** Compara las series actuales contra la última sesión del mismo ejercicio. */
    suspend fun compareWithPrevious(
        exerciseId: String,
        sessionId: String,
        current: List<SetEntry>,
    ): SessionComparison =
        SessionComparator.compare(
            current = current,
            previous = previousSets(exerciseId, excludeSessionId = sessionId),
        )

    /** Progresión histórica del ejercicio (peso máximo, volumen, 1RM y tendencia). */
    suspend fun exerciseProgress(exerciseId: String): ExerciseProgress {
        val logs = setDao.historyForExercise(exerciseId)
            .groupBy { it.set.sessionId }
            .map { (sessionId, rows) ->
                ExerciseSessionLog(
                    sessionId = sessionId,
                    startedAt = rows.first().startedAt,
                    sets = rows.map { it.set.toSetEntry() },
                )
            }
        return ProgressionCalculator.progress(logs)
    }
}

private fun WorkoutSetEntity.toSetEntry(): SetEntry = SetEntry(
    setNumber = setNumber,
    reps = reps,
    weight = weight,
    unit = weightUnit,
    loadMode = weightLoadMode,
)
