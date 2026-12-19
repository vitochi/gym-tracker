package com.example.gymtracker.ui.screens.session

import com.example.gymtracker.domain.model.TrainingSplit

/** Un día de rutina disponible para entrenar. */
data class SessionDaySummary(
    val id: String,
    val name: String,
    val focus: String,
    val exerciseCount: Int,
    val lastSessionAt: Long?,
)

/** Una rutina con sus días, tal como se elige en la pestaña Entrenar. */
data class SessionRoutineSummary(
    val id: String,
    val name: String,
    val split: TrainingSplit,
    val days: List<SessionDaySummary>,
)

/** Sesión empezada que todavía no se ha terminado. */
data class UnfinishedSessionSummary(
    val sessionId: String,
    val routineName: String,
    val dayName: String,
    val startedAt: Long,
)

data class SessionHomeUiState(
    val isLoading: Boolean = true,
    val routines: List<SessionRoutineSummary> = emptyList(),
    val unfinishedSession: UnfinishedSessionSummary? = null,
    val startingDayId: String? = null,
    val startFailed: Boolean = false,
) {
    val hasRoutines: Boolean get() = routines.isNotEmpty()
}
