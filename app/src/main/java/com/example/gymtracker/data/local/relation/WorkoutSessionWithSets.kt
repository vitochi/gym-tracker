package com.example.gymtracker.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity

/** Una sesión con sus series, ordenadas por ejercicio y número de serie. */
data class WorkoutSessionWithSets(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val sets: List<WorkoutSetEntity>,
) {
    val setsSorted: List<WorkoutSetEntity>
        get() = sets.sortedWith(compareBy({ it.exerciseName }, { it.setNumber }))
}
