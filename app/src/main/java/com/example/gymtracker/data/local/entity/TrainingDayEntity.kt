package com.example.gymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "training_days",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("routineId"),
        Index(value = ["routineId", "dayIndex"], unique = true),
    ],
)
data class TrainingDayEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val dayIndex: Int,
    val name: String,
    val focus: String,
)
