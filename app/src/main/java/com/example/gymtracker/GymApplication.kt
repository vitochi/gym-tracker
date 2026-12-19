package com.example.gymtracker

import android.app.Application
import com.example.gymtracker.data.local.GymDatabase
import com.example.gymtracker.data.repository.RoutineRepository
import com.example.gymtracker.data.repository.WorkoutRepository

/**
 * Punto de entrada de la app.
 *
 * La base de datos y los repositorios se crean de forma perezosa y se comparten
 * entre pantallas; así las ViewModels no dependen del contexto de Android.
 */
class GymApplication : Application() {

    val database: GymDatabase by lazy { GymDatabase.getInstance(this) }

    val routineRepository: RoutineRepository by lazy { RoutineRepository(database) }

    val workoutRepository: WorkoutRepository by lazy { WorkoutRepository(database) }
}
