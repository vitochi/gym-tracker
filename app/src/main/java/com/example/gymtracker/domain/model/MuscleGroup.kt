package com.example.gymtracker.domain.model

/**
 * Grupos musculares que maneja la app.
 *
 * [displayName] está en español porque se muestra tal cual en la interfaz; el
 * nombre del enum es el que se persiste en la base de datos.
 */
enum class MuscleGroup(val displayName: String) {
    PECHO("Pecho"),
    ESPALDA("Espalda"),
    LUMBAR("Lumbar"),
    HOMBROS("Hombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    ANTEBRAZO("Antebrazo"),
    TRAPECIO("Trapecio"),
    CUADRICEPS("Cuádriceps"),
    FEMORALES("Femorales"),
    GLUTEOS("Glúteos"),
    GEMELOS("Gemelos"),
    ABDOMEN("Abdomen"),
}
