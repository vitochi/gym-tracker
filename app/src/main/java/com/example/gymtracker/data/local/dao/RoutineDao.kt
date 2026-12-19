package com.example.gymtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.gymtracker.data.local.entity.RoutineEntity
import com.example.gymtracker.data.local.relation.RoutineWithDays
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Transaction
    @Query("SELECT * FROM routines ORDER BY updatedAt DESC")
    fun observeAllWithDays(): Flow<List<RoutineWithDays>>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    fun observeById(routineId: String): Flow<RoutineEntity?>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun findById(routineId: String): RoutineEntity?

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :routineId")
    fun observeWithDays(routineId: String): Flow<RoutineWithDays?>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun findWithDays(routineId: String): RoutineWithDays?

    @Upsert
    suspend fun upsert(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteById(routineId: String)
}
