package com.example.gymtracker.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.TrainingDayEntity

/**
 * Un día con sus ejercicios.
 *
 * Room no garantiza el orden de una [Relation], así que usa [exercisesSorted]
 * cuando necesites el orden real de la rutina.
 */
data class DayWithExercises(
    @Embedded val day: TrainingDayEntity,
    @Relation(parentColumn = "id", entityColumn = "trainingDayId")
    val exercises: List<ExerciseEntity>,
) {
    val exercisesSorted: List<ExerciseEntity>
        get() = exercises.sortedBy { it.position }
}
