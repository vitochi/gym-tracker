package com.example.gymtracker.data.local.converter

import androidx.room.TypeConverter
import com.example.gymtracker.domain.model.EquipmentType
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.RepTargetMode
import com.example.gymtracker.domain.model.TrainingSplit
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit

class GymConverters {
    @TypeConverter
    fun fromTrainingSplit(value: TrainingSplit): String = value.name

    @TypeConverter
    fun toTrainingSplit(value: String): TrainingSplit = TrainingSplit.valueOf(value)

    @TypeConverter
    fun fromEquipmentType(value: EquipmentType): String = value.name

    @TypeConverter
    fun toEquipmentType(value: String): EquipmentType = EquipmentType.valueOf(value)

    @TypeConverter
    fun fromWeightLoadMode(value: WeightLoadMode): String = value.name

    @TypeConverter
    fun toWeightLoadMode(value: String): WeightLoadMode = WeightLoadMode.valueOf(value)

    @TypeConverter
    fun fromWeightUnit(value: WeightUnit): String = value.name

    @TypeConverter
    fun toWeightUnit(value: String): WeightUnit = WeightUnit.valueOf(value)

    @TypeConverter
    fun fromRepTargetMode(value: RepTargetMode): String = value.name

    @TypeConverter
    fun toRepTargetMode(value: String): RepTargetMode = RepTargetMode.valueOf(value)

    /** Los grupos se guardan como nombres separados por comas dentro de una columna TEXT. */
    @TypeConverter
    fun fromMuscleGroups(value: List<MuscleGroup>): String =
        value.distinct().joinToString(separator = ",") { it.name }

    @TypeConverter
    fun toMuscleGroups(value: String): List<MuscleGroup> =
        value.split(",")
            .mapNotNull { stored -> MuscleGroup.entries.firstOrNull { it.name == stored.trim() } }
}
