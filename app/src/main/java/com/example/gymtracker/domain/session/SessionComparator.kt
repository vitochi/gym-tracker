package com.example.gymtracker.domain.session

import com.example.gymtracker.domain.model.SetEntry

/** Resultado de comparar una serie (o una sesión) con la referencia anterior. */
enum class ComparisonOutcome {
    /** Se movió más volumen que en la sesión anterior. */
    IMPROVED,

    /** Mismo volumen que la sesión anterior. */
    EQUAL,

    /** Se movió menos volumen que en la sesión anterior. */
    WORSE,

    /** No hay sesión anterior con la que comparar. */
    NO_REFERENCE,
}

/** Comparación de una serie concreta contra la misma serie de la sesión anterior. */
data class SetComparison(
    val setNumber: Int,
    val current: SetEntry,
    val previous: SetEntry?,
    val totalKilogramsDelta: Double,
    val repsDelta: Int,
    val volumeKilogramsDelta: Double,
    val outcome: ComparisonOutcome,
)

/** Comparación completa de un ejercicio contra su última sesión. */
data class SessionComparison(
    val sets: List<SetComparison>,
    val currentVolumeKilograms: Double,
    val previousVolumeKilograms: Double?,
    val outcome: ComparisonOutcome,
) {
    val volumeKilogramsDelta: Double?
        get() = previousVolumeKilograms?.let { currentVolumeKilograms - it }
}

/**
 * Compara las series de la sesión en curso con las de la sesión anterior del
 * mismo ejercicio.
 *
 * El emparejamiento es por [SetEntry.setNumber], y la comparación se hace
 * siempre en kilogramos de carga total, así que una serie en lb o por mancuerna
 * se compara correctamente contra una en kg total.
 */
object SessionComparator {

    private const val EPSILON = 1e-6

    fun compare(current: List<SetEntry>, previous: List<SetEntry>): SessionComparison {
        val previousBySetNumber = previous.associateBy { it.setNumber }

        val comparisons = current.sortedBy { it.setNumber }.map { set ->
            val previousSet = previousBySetNumber[set.setNumber]
            SetComparison(
                setNumber = set.setNumber,
                current = set,
                previous = previousSet,
                totalKilogramsDelta = previousSet?.let { set.totalKilograms - it.totalKilograms } ?: 0.0,
                repsDelta = previousSet?.let { set.reps - it.reps } ?: 0,
                volumeKilogramsDelta = previousSet?.let { set.volumeKilograms - it.volumeKilograms } ?: 0.0,
                outcome = if (previousSet == null) {
                    ComparisonOutcome.NO_REFERENCE
                } else {
                    classify(set.volumeKilograms, previousSet.volumeKilograms)
                },
            )
        }

        val currentVolume = current.sumOf { it.volumeKilograms }
        val previousVolume = if (previous.isEmpty()) null else previous.sumOf { it.volumeKilograms }

        return SessionComparison(
            sets = comparisons,
            currentVolumeKilograms = currentVolume,
            previousVolumeKilograms = previousVolume,
            outcome = if (previousVolume == null) {
                ComparisonOutcome.NO_REFERENCE
            } else {
                classify(currentVolume, previousVolume)
            },
        )
    }

    private fun classify(current: Double, previous: Double): ComparisonOutcome = when {
        current - previous > EPSILON -> ComparisonOutcome.IMPROVED
        previous - current > EPSILON -> ComparisonOutcome.WORSE
        else -> ComparisonOutcome.EQUAL
    }
}
