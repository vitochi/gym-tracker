package com.example.gymtracker.data.local.relation

import androidx.room.Embedded
import com.example.gymtracker.data.local.entity.WorkoutSetEntity

/** Una serie junto a la fecha de inicio de su sesión, para el histórico. */
data class SetWithSession(
    @Embedded val set: WorkoutSetEntity,
    val startedAt: Long,
)
