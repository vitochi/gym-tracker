package com.example.gymtracker.domain.model

/**
 * División semanal de la rutina.
 *
 * [days] es el número de días de entrenamiento; [label] se muestra en la interfaz.
 */
enum class TrainingSplit(val days: Int, val label: String) {
    THREE_DAYS(3, "3 días"),
    FOUR_DAYS(4, "4 días"),
    FIVE_DAYS(5, "5 días");

    companion object {
        fun fromDays(days: Int): TrainingSplit? = entries.firstOrNull { it.days == days }
    }
}
