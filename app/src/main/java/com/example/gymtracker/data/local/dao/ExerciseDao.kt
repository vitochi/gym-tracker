package com.example.gymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.gymtracker.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises WHERE trainingDayId = :dayId ORDER BY position")
    fun observeByDay(dayId: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE trainingDayId = :dayId ORDER BY position")
    suspend fun findByDay(dayId: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    suspend fun findById(exerciseId: String): ExerciseEntity?

    @Upsert
    suspend fun upsertAll(exercises: List<ExerciseEntity>)

    /** Borra los ejercicios de la rutina que ya no se usan; el histórico queda con `exerciseId` nulo. */
    @Query(
        """
        DELETE FROM exercises
        WHERE trainingDayId IN (SELECT id FROM training_days WHERE routineId = :routineId)
          AND id NOT IN (:keepIds)
        """,
    )
    suspend fun deleteExcept(routineId: String, keepIds: List<String>)

    @Query(
        """
        DELETE FROM exercises
        WHERE trainingDayId IN (SELECT id FROM training_days WHERE routineId = :routineId)
        """,
    )
    suspend fun deleteAllInRoutine(routineId: String)
}
