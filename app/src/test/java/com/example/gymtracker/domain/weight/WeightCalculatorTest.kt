package com.example.gymtracker.domain.weight

import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightCalculatorTest {

    @Test
    fun `convierte libras a kilos`() {
        assertEquals(
            45.359237,
            WeightCalculator.toKilograms(100.0, WeightUnit.LB),
            1e-6,
        )
    }

    @Test
    fun `convierte kilos a libras`() {
        assertEquals(
            220.46226218487757,
            WeightCalculator.fromKilograms(100.0, WeightUnit.LB),
            1e-6,
        )
    }

    @Test
    fun `ida y vuelta conserva el valor`() {
        val kilos = WeightCalculator.toKilograms(135.0, WeightUnit.LB)
        assertEquals(135.0, WeightCalculator.fromKilograms(kilos, WeightUnit.LB), 1e-9)
    }

    @Test
    fun `misma unidad devuelve el mismo numero`() {
        assertEquals(42.5, WeightCalculator.convert(42.5, WeightUnit.KG, WeightUnit.KG), 0.0)
    }

    @Test
    fun `modo total no duplica la carga`() {
        assertEquals(80.0, WeightCalculator.totalLoad(80.0, WeightLoadMode.TOTAL), 0.0)
    }

    @Test
    fun `modo por mancuerna duplica la carga`() {
        assertEquals(
            80.0,
            WeightCalculator.totalLoad(40.0, WeightLoadMode.PER_DUMBBELL_OR_SIDE),
            0.0,
        )
    }

    @Test
    fun `carga total combina unidad y modo`() {
        val total = WeightCalculator.totalKilograms(
            value = 50.0,
            unit = WeightUnit.LB,
            mode = WeightLoadMode.PER_DUMBBELL_OR_SIDE,
        )
        assertEquals(45.359237, total, 1e-6)
    }

    @Test
    fun `volumen en kilos usa la carga total`() {
        assertEquals(
            480.0,
            WeightCalculator.volumeKilograms(60.0, 8, WeightUnit.KG, WeightLoadMode.TOTAL),
            1e-6,
        )
        assertEquals(
            400.0,
            WeightCalculator.volumeKilograms(
                20.0,
                10,
                WeightUnit.KG,
                WeightLoadMode.PER_DUMBBELL_OR_SIDE,
            ),
            1e-6,
        )
    }

    @Test
    fun `redondea al incremento mas cercano`() {
        assertEquals(61.0, WeightCalculator.roundToIncrement(61.2, 0.5), 1e-9)
        assertEquals(61.5, WeightCalculator.roundToIncrement(61.3, 0.5), 1e-9)
        assertEquals(60.0, WeightCalculator.roundToIncrement(61.2, 2.5), 1e-9)
        assertEquals(62.5, WeightCalculator.roundToIncrement(62.6, 2.5), 1e-9)
    }

    @Test
    fun `sin incremento no redondea`() {
        assertEquals(61.234, WeightCalculator.roundToIncrement(61.234, 0.0), 0.0)
    }

    @Test
    fun `displayWeight es la inversa de la carga total`() {
        assertEquals(
            20.0,
            WeightCalculator.displayWeight(40.0, WeightUnit.KG, WeightLoadMode.PER_DUMBBELL_OR_SIDE),
            1e-9,
        )
        assertEquals(
            100.0,
            WeightCalculator.displayWeight(45.359237, WeightUnit.LB, WeightLoadMode.TOTAL),
            1e-6,
        )
    }
}
