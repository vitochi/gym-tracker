package com.example.gymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.gymtracker.data.local.converter.GymConverters
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit

@TypeConverters(GymConverters::class)
@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("sessionId"),
        Index("exerciseId"),
        Index(value = ["sessionId", "exerciseId", "setNumber"], unique = true),
    ],
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String?,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weight: Double,
    val weightUnit: WeightUnit,
    val weightLoadMode: WeightLoadMode,
    /** RPE percibido opcional, de 1.0 a 10.0 en pasos de 0.5. */
    val rpe: Double? = null,
    val completedAt: Long? = null,
)
