package com.example.gymtracker.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gymtracker.GymApplication
import com.example.gymtracker.ui.screens.routine.RoutineEditorViewModel
import com.example.gymtracker.ui.screens.routine.RoutineListViewModel
import com.example.gymtracker.ui.screens.session.ActiveSessionViewModel
import com.example.gymtracker.ui.screens.session.SessionHomeViewModel

/**
 * Factories de ViewModel sin framework de inyección: la app ya expone los
 * repositorios y aquí solo se conectan con cada pantalla.
 */
fun routineListViewModelFactory(application: GymApplication): ViewModelProvider.Factory =
    viewModelFactory {
        initializer { RoutineListViewModel(application.routineRepository) }
    }

fun routineEditorViewModelFactory(
    application: GymApplication,
    routineId: String,
): ViewModelProvider.Factory = viewModelFactory {
    initializer { RoutineEditorViewModel(application.routineRepository, routineId) }
}

fun sessionHomeViewModelFactory(application: GymApplication): ViewModelProvider.Factory =
    viewModelFactory {
        initializer {
            SessionHomeViewModel(
                routineRepository = application.routineRepository,
                workoutRepository = application.workoutRepository,
            )
        }
    }

fun activeSessionViewModelFactory(
    application: GymApplication,
    sessionId: String,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        ActiveSessionViewModel(
            repository = application.workoutRepository,
            sessionId = sessionId,
        )
    }
}
