package com.example.gymtracker.domain.model

/**
 * Define cómo se interpreta el peso registrado.
 *
 * - [TOTAL]: el número representa la carga completa.
 * - [PER_DUMBBELL_OR_SIDE]: el número representa una mancuerna o un lado.
 */
enum class WeightLoadMode {
    TOTAL,
    PER_DUMBBELL_OR_SIDE,
}
