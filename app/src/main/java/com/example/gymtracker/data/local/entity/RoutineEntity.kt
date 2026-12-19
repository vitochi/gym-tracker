package com.example.gymtracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.gymtracker.data.local.converter.GymConverters
import com.example.gymtracker.domain.model.TrainingSplit

@TypeConverters(GymConverters::class)
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val split: TrainingSplit,
    val createdAt: Long,
    val updatedAt: Long,
)
