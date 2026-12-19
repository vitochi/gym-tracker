package com.example.gymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.relation.WorkoutSessionWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun findById(sessionId: String): WorkoutSessionEntity?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    fun observeWithSets(sessionId: String): Flow<WorkoutSessionWithSets?>

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeRecentWithSets(): Flow<List<WorkoutSessionWithSets>>

    /** Última sesión del día de entrenamiento, para comparar contra ella. */
    @Query(
        """
        SELECT * FROM workout_sessions
        WHERE trainingDayId = :trainingDayId
        ORDER BY startedAt DESC
        LIMIT 1
        """,
    )
    suspend fun findLatestForDay(trainingDayId: String): WorkoutSessionEntity?

    @Upsert
    suspend fun upsert(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: String)
}
