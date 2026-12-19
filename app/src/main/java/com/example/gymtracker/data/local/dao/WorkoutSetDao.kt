package com.example.gymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.gymtracker.data.local.entity.WorkoutSetEntity
import com.example.gymtracker.data.local.relation.SetWithSession
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSetDao {

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY exerciseName, setNumber")
    fun observeBySession(sessionId: String): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY exerciseName, setNumber")
    suspend fun findBySession(sessionId: String): List<WorkoutSetEntity>

    @Query(
        """
        SELECT * FROM workout_sets
        WHERE exerciseId = :exerciseId AND sessionId = :sessionId
        ORDER BY setNumber
        """,
    )
    suspend fun findByExerciseInSession(exerciseId: String, sessionId: String): List<WorkoutSetEntity>

    /**
     * Series de la última sesión en la que se hizo el ejercicio, sin contar
     * [excludeSessionId] (normalmente la sesión en curso).
     */
    @Query(
        """
        SELECT ws.* FROM workout_sets AS ws
        INNER JOIN workout_sessions AS s ON s.id = ws.sessionId
        WHERE ws.exerciseId = :exerciseId
          AND ws.sessionId != :excludeSessionId
          AND s.startedAt = (
              SELECT MAX(s2.startedAt)
              FROM workout_sets AS ws2
              INNER JOIN workout_sessions AS s2 ON s2.id = ws2.sessionId
              WHERE ws2.exerciseId = :exerciseId
                AND ws2.sessionId != :excludeSessionId
          )
        ORDER BY ws.setNumber
        """,
    )
    suspend fun previousSessionSets(
        exerciseId: String,
        excludeSessionId: String,
    ): List<WorkoutSetEntity>

    /** Histórico completo del ejercicio, en orden cronológico y con la fecha de su sesión. */
    @Query(
        """
        SELECT ws.*, s.startedAt AS startedAt
        FROM workout_sets AS ws
        INNER JOIN workout_sessions AS s ON s.id = ws.sessionId
        WHERE ws.exerciseId = :exerciseId
        ORDER BY s.startedAt ASC, ws.setNumber ASC
        """,
    )
    suspend fun historyForExercise(exerciseId: String): List<SetWithSession>

    @Upsert
    suspend fun upsert(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteById(setId: String)
}
