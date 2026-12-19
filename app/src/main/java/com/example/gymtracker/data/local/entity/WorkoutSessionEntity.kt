package com.example.gymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sessions",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = TrainingDayEntity::class,
            parentColumns = ["id"],
            childColumns = ["trainingDayId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("routineId"),
        Index("trainingDayId"),
        Index("startedAt"),
    ],
)
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val routineId: String?,
    val trainingDayId: String?,
    val routineName: String,
    val dayName: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val notes: String? = null,
)
