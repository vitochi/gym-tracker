package com.example.gymtracker.domain.weight

import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import kotlin.math.roundToInt

/**
 * Conversiones y normalización de cargas.
 *
 * La unidad canónica interna es el **kilogramo de carga total**: así se pueden
 * comparar series registradas en kg o en lb, y en modo total o por mancuerna/lado.
 */
object WeightCalculator {

    /** Factor exacto de conversión (1 lb = 0.45359237 kg). */
    const val KILOGRAMS_PER_POUND = 0.45359237

    const val POUNDS_PER_KILOGRAM = 2.2046226218487757

    /** Convierte [value] de [from] a [to]. */
    fun convert(value: Double, from: WeightUnit, to: WeightUnit): Double =
        if (from == to) {
            value
        } else {
            when (to) {
                WeightUnit.KG -> value * KILOGRAMS_PER_POUND
                WeightUnit.LB -> value * POUNDS_PER_KILOGRAM
            }
        }

    fun toKilograms(value: Double, unit: WeightUnit): Double =
        convert(value, unit, WeightUnit.KG)

    fun fromKilograms(kilograms: Double, unit: WeightUnit): Double =
        convert(kilograms, WeightUnit.KG, unit)

    /**
     * Carga total movida: en modo por mancuerna o por lado el peso se mueve dos
     * veces (una por cada mancuerna o cada lado de la barra).
     */
    fun totalLoad(value: Double, mode: WeightLoadMode): Double =
        if (mode == WeightLoadMode.PER_DUMBBELL_OR_SIDE) value * 2 else value

    /** Carga total expresada en kilogramos. */
    fun totalKilograms(value: Double, unit: WeightUnit, mode: WeightLoadMode): Double =
        totalLoad(toKilograms(value, unit), mode)

    /** Volumen de una serie expresado en kilogramos. */
    fun volumeKilograms(
        weight: Double,
        reps: Int,
        unit: WeightUnit,
        mode: WeightLoadMode,
    ): Double = totalKilograms(weight, unit, mode) * reps

    /** Redondea al múltiplo de [increment] más cercano. Con 0 o menos no redondea. */
    fun roundToIncrement(value: Double, increment: Double): Double {
        if (increment <= 0.0) return value
        return (value / increment).roundToInt() * increment
    }

    /**
     * Inversa de [totalKilograms]: devuelve el número que hay que anotar en la app
     * para mover [totalKilograms] de carga total, en la unidad y modo indicados.
     */
    fun displayWeight(
        totalKilograms: Double,
        unit: WeightUnit,
        mode: WeightLoadMode,
    ): Double {
        val perDumbbellOrSide = if (mode == WeightLoadMode.PER_DUMBBELL_OR_SIDE) {
            totalKilograms / 2
        } else {
            totalKilograms
        }
        return fromKilograms(perDumbbellOrSide, unit)
    }
}
