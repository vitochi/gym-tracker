package com.example.gymtracker.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.gymtracker.data.local.entity.RoutineEntity
import com.example.gymtracker.data.local.entity.TrainingDayEntity

/**
 * Una rutina con sus días y los ejercicios de cada día.
 *
 * [days] llega sin orden garantizado por Room; usa [daysSorted].
 */
data class RoutineWithDays(
    @Embedded val routine: RoutineEntity,
    @Relation(
        entity = TrainingDayEntity::class,
        parentColumn = "id",
        entityColumn = "routineId",
    )
    val days: List<DayWithExercises>,
) {
    val daysSorted: List<DayWithExercises>
        get() = days.sortedBy { it.day.dayIndex }
}
