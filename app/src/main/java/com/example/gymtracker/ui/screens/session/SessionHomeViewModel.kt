package com.example.gymtracker.ui.screens.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.repository.RoutineRepository
import com.example.gymtracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pestaña Entrenar: muestra las rutinas con sus días y permite empezar una
 * sesión o continuar una que quedó sin terminar.
 */
class SessionHomeViewModel(
    private val routineRepository: RoutineRepository,
    private val workoutRepository: WorkoutRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionHomeUiState())
    val uiState: StateFlow<SessionHomeUiState> = _uiState.asStateFlow()

    private val _startedSessionId = MutableStateFlow<String?>(null)
    val startedSessionId: StateFlow<String?> = _startedSessionId.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                routineRepository.observeRoutinesWithDays(),
                workoutRepository.observeSessions(),
            ) { routines, sessions ->
                val lastSessionByDay = sessions
                    .mapNotNull { session ->
                        session.trainingDayId?.let { dayId -> dayId to session.startedAt }
                    }
                    .groupBy({ it.first }, { it.second })
                    .mapValues { (_, startedAt) -> startedAt.maxOrNull() ?: 0L }

                val summaries = routines.map { routineWithDays ->
                    SessionRoutineSummary(
                        id = routineWithDays.routine.id,
                        name = routineWithDays.routine.name,
                        split = routineWithDays.routine.split,
                        days = routineWithDays.daysSorted.map { dayWithExercises ->
                            SessionDaySummary(
                                id = dayWithExercises.day.id,
                                name = dayWithExercises.day.name,
                                focus = dayWithExercises.day.focus,
                                exerciseCount = dayWithExercises.exercisesSorted.size,
                                lastSessionAt = lastSessionByDay[dayWithExercises.day.id],
                            )
                        },
                    )
                }

                val unfinished = sessions.firstOrNull { it.finishedAt == null }

                SessionHomeUiState(
                    isLoading = false,
                    routines = summaries,
                    unfinishedSession = unfinished?.let { session ->
                        UnfinishedSessionSummary(
                            sessionId = session.id,
                            routineName = session.routineName,
                            dayName = session.dayName,
                            startedAt = session.startedAt,
                        )
                    },
                )
            }.collect { next ->
                _uiState.update { current ->
                    next.copy(
                        startingDayId = current.startingDayId,
                        startFailed = current.startFailed,
                    )
                }
            }
        }
    }

    /** Crea la sesión en la base de datos y avisa con su id para abrirla. */
    fun startSession(routine: SessionRoutineSummary, day: SessionDaySummary) {
        if (day.exerciseCount == 0 || _uiState.value.startingDayId != null) return

        _uiState.update { it.copy(startingDayId = day.id, startFailed = false) }
        viewModelScope.launch {
            runCatching {
                workoutRepository.startSession(
                    routineId = routine.id,
                    routineName = routine.name,
                    trainingDayId = day.id,
                    dayName = day.name,
                )
            }.onSuccess { sessionId ->
                _uiState.update { it.copy(startingDayId = null) }
                _startedSessionId.value = sessionId
            }.onFailure {
                _uiState.update { it.copy(startingDayId = null, startFailed = true) }
            }
        }
    }

    fun consumeStartedSession() {
        _startedSessionId.value = null
    }
}
