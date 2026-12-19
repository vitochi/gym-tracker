package com.example.gymtracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.gymtracker.data.local.converter.GymConverters
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit

@TypeConverters(GymConverters::class)
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = TrainingDayEntity::class,
            parentColumns = ["id"],
            childColumns = ["trainingDayId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("trainingDayId"),
        Index(value = ["trainingDayId", "position"], unique = true),
    ],
)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val trainingDayId: String,
    val name: String,
    /**
     * Uno o varios grupos musculares. Se conserva el nombre de columna singular
     * `muscleGroup` para no reconstruir la tabla; el converter guarda la lista
     * como nombres separados por comas.
     */
    @ColumnInfo(name = "muscleGroup")
    val muscleGroups: List<MuscleGroup>,
    val equipmentType: EquipmentType,
    val weightLoadMode: WeightLoadMode,
    val weightUnit: WeightUnit,
    val position: Int,
    val targetSets: Int,
    val targetRepsMin: Int,
    val targetRepsMax: Int,
    @ColumnInfo(defaultValue = "RANGE")
    val repMode: RepTargetMode = RepTargetMode.RANGE,
    /** RPE objetivo opcional, de 1.0 a 10.0 en pasos de 0.5. */
    val targetRpe: Double? = null,
    val techniqueKey: String? = null,
)
