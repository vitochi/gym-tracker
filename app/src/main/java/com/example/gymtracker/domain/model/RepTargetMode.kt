package com.example.gymtracker.domain.model

/** Cómo se define el objetivo de repeticiones de un ejercicio. */
enum class RepTargetMode {
    /** Un rango, por ejemplo 8-12 reps. */
    RANGE,

    /** Un número fijo de repeticiones, por ejemplo 10. */
    FIXED,
}
