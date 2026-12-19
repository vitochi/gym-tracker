package com.example.gymtracker.domain.model

/**
 * Plantilla de un día de entrenamiento según la división elegida.
 *
 * Solo es una propuesta inicial: el usuario puede renombrar el día y cambiar
 * los ejercicios. [dayIndex] empieza en 0 y nunca se repite dentro de la rutina.
 */
data class DayTemplate(
    val dayIndex: Int,
    val name: String,
    val focus: String,
    val muscles: List<MuscleGroup>,
)
