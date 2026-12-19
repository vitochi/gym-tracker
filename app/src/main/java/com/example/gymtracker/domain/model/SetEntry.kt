package com.example.gymtracker.domain.model

import com.example.gymtracker.domain.weight.WeightCalculator

/**
 * Una serie ya registrada, desacoplada de la base de datos.
 *
 * [weight] es el número tal como lo escribió el usuario: carga total en modo
 * [WeightLoadMode.TOTAL] o carga de una mancuerna / un lado en modo
 * [WeightLoadMode.PER_DUMBBELL_OR_SIDE]. [rpe] es opcional (1.0-10.0).
 */
data class SetEntry(
    val setNumber: Int,
    val reps: Int,
    val weight: Double,
    val unit: WeightUnit,
    val loadMode: WeightLoadMode,
    val rpe: Double? = null,
) {
    /** Carga total en kilogramos (duplica el peso si es por mancuerna/lado). */
    val totalKilograms: Double
        get() = WeightCalculator.totalKilograms(weight, unit, loadMode)

    /** Volumen de la serie en kilogramos. */
    val volumeKilograms: Double
        get() = totalKilograms * reps
}
