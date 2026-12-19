package com.example.gymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.gymtracker.data.local.entity.TrainingDayEntity
import com.example.gymtracker.data.local.relation.DayWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingDayDao {

    @Query("SELECT * FROM training_days WHERE routineId = :routineId ORDER BY dayIndex")
    fun observeByRoutine(routineId: String): Flow<List<TrainingDayEntity>>

    @Query("SELECT * FROM training_days WHERE routineId = :routineId ORDER BY dayIndex")
    suspend fun findByRoutine(routineId: String): List<TrainingDayEntity>

    @Query("SELECT * FROM training_days WHERE id = :dayId")
    suspend fun findById(dayId: String): TrainingDayEntity?

    @Transaction
    @Query("SELECT * FROM training_days WHERE routineId = :routineId ORDER BY dayIndex")
    fun observeWithExercises(routineId: String): Flow<List<DayWithExercises>>

    @Upsert
    suspend fun upsertAll(days: List<TrainingDayEntity>)

    /** Borra los días que ya no forman parte de la rutina (sus ejercicios caen en cascada). */
    @Query("DELETE FROM training_days WHERE routineId = :routineId AND id NOT IN (:keepIds)")
    suspend fun deleteExcept(routineId: String, keepIds: List<String>)
}
