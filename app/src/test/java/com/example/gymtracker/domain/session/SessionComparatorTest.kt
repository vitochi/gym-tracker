package com.example.gymtracker.domain.session

import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionComparatorTest {

    private fun set(
        number: Int,
        reps: Int,
        weight: Double,
        unit: WeightUnit = WeightUnit.KG,
        mode: WeightLoadMode = WeightLoadMode.TOTAL,
    ) = SetEntry(
        setNumber = number,
        reps = reps,
        weight = weight,
        unit = unit,
        loadMode = mode,
    )

    @Test
    fun `sin sesion anterior todas las series quedan sin referencia`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 60.0)),
            previous = emptyList(),
        )

        assertEquals(ComparisonOutcome.NO_REFERENCE, result.outcome)
        assertEquals(ComparisonOutcome.NO_REFERENCE, result.sets.single().outcome)
        assertEquals(null, result.volumeKilogramsDelta)
    }

    @Test
    fun `mismo volumen es igual`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 60.0), set(2, 8, 60.0)),
            previous = listOf(set(1, 10, 60.0), set(2, 8, 60.0)),
        )

        assertEquals(ComparisonOutcome.EQUAL, result.outcome)
        assertEquals(0.0, result.volumeKilogramsDelta ?: -1.0, 1e-6)
    }

    @Test
    fun `mas volumen es una mejora`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 65.0)),
            previous = listOf(set(1, 10, 60.0)),
        )

        assertEquals(ComparisonOutcome.IMPROVED, result.outcome)
        assertEquals(ComparisonOutcome.IMPROVED, result.sets.single().outcome)
        assertEquals(5.0, result.sets.single().totalKilogramsDelta, 1e-6)
        assertEquals(50.0, result.volumeKilogramsDelta ?: -1.0, 1e-6)
    }

    @Test
    fun `menos volumen es peor`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 8, 60.0)),
            previous = listOf(set(1, 10, 60.0)),
        )

        assertEquals(ComparisonOutcome.WORSE, result.outcome)
        assertEquals(-2, result.sets.single().repsDelta)
    }

    @Test
    fun `empareja las series por numero aunque lleguen desordenadas`() {
        val result = SessionComparator.compare(
            current = listOf(set(2, 8, 70.0), set(1, 10, 60.0)),
            previous = listOf(set(1, 10, 55.0), set(2, 8, 70.0)),
        )

        assertEquals(listOf(1, 2), result.sets.map { it.setNumber })
        assertEquals(ComparisonOutcome.IMPROVED, result.sets[0].outcome)
        assertEquals(ComparisonOutcome.EQUAL, result.sets[1].outcome)
    }

    @Test
    fun `normaliza libras contra kilos`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 45.0, WeightUnit.KG)),
            previous = listOf(set(1, 10, 100.0, WeightUnit.LB)),
        )

        // 45 kg (450 kg de volumen) contra 100 lb (453.59 kg de volumen).
        assertEquals(ComparisonOutcome.WORSE, result.outcome)
        assertEquals(-3.59, result.volumeKilogramsDelta ?: 0.0, 0.01)
    }

    @Test
    fun `normaliza por mancuerna contra total`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 20.0, mode = WeightLoadMode.PER_DUMBBELL_OR_SIDE)),
            previous = listOf(set(1, 10, 40.0, mode = WeightLoadMode.TOTAL)),
        )

        assertEquals(ComparisonOutcome.EQUAL, result.outcome)
    }

    @Test
    fun `una serie nueva no tiene referencia pero suma al total`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 10, 60.0), set(2, 10, 60.0), set(3, 10, 60.0)),
            previous = listOf(set(1, 10, 60.0), set(2, 10, 60.0)),
        )

        assertEquals(ComparisonOutcome.NO_REFERENCE, result.sets[2].outcome)
        assertEquals(ComparisonOutcome.IMPROVED, result.outcome)
        assertEquals(600.0, result.volumeKilogramsDelta ?: 0.0, 1e-6)
    }

    @Test
    fun `la referencia guarda la serie anterior completa`() {
        val result = SessionComparator.compare(
            current = listOf(set(1, 9, 62.5)),
            previous = listOf(set(1, 10, 60.0)),
        )

        val reference = result.sets.single().previous
        assertEquals(10, reference?.reps)
        assertEquals(60.0, reference?.weight ?: 0.0, 0.0)
    }
}
