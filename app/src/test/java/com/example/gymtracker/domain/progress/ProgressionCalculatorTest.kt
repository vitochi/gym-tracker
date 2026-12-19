package com.example.gymtracker.domain.progress

import com.example.gymtracker.domain.model.SetEntry
import com.example.gymtracker.domain.model.WeightLoadMode
import com.example.gymtracker.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    private fun set(
        number: Int,
        reps: Int,
        weight: Double,
        unit: WeightUnit = WeightUnit.KG,
        mode: WeightLoadMode = WeightLoadMode.TOTAL,
    ) = SetEntry(number, reps, weight, unit, mode)

    private fun log(id: String, day: Long, vararg sets: SetEntry) =
        ExerciseSessionLog(sessionId = id, startedAt = day, sets = sets.toList())

    @Test
    fun `calcula volumen, peso maximo y peso de trabajo`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log(
                    "s1",
                    1_000L,
                    set(1, 10, 60.0),
                    set(2, 9, 60.0),
                    set(3, 6, 62.5),
                ),
            ),
        )

        val session = progress.sessions.single()
        assertEquals(1515.0, session.volumeKilograms, 1e-6)
        assertEquals(25, session.totalReps)
        assertEquals(3, session.setCount)
        assertEquals(62.5, session.maxWeightKilograms, 1e-6)
        assertEquals(60.0, session.workingWeightKilograms, 1e-6)
    }

    @Test
    fun `estima una repeticion maxima con Epley`() {
        assertEquals(80.0, ProgressionCalculator.estimateOneRepMax(60.0, 10), 1e-6)
        assertEquals(62.5, ProgressionCalculator.estimateOneRepMax(62.5, 1), 1e-6)
        assertEquals(0.0, ProgressionCalculator.estimateOneRepMax(60.0, 0), 0.0)
    }

    @Test
    fun `marca los records de forma acumulada`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("s1", 1_000L, set(1, 10, 60.0)),
                log("s2", 2_000L, set(1, 8, 65.0)),
            ),
        )

        val first = progress.sessions[0]
        assertTrue(first.isWeightRecord)
        assertTrue(first.isVolumeRecord)
        assertTrue(first.isOneRepMaxRecord)

        val second = progress.sessions[1]
        assertTrue(second.isWeightRecord)
        assertFalse(second.isVolumeRecord)
        assertTrue(second.isOneRepMaxRecord)
    }

    @Test
    fun `la tendencia sube cuando crece el volumen`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("s1", 1_000L, set(1, 10, 60.0)),
                log("s2", 2_000L, set(1, 10, 72.0)),
            ),
        )

        assertEquals(ProgressTrend.UP, progress.trend)
        assertEquals(0.2, progress.trendPercent ?: 0.0, 1e-6)
    }

    @Test
    fun `la tendencia se mantiene plana con cambios pequenos`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("s1", 1_000L, set(1, 10, 60.0)),
                log("s2", 2_000L, set(1, 10, 61.0)),
            ),
        )

        assertEquals(ProgressTrend.FLAT, progress.trend)
    }

    @Test
    fun `la tendencia baja cuando cae el volumen`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("s1", 1_000L, set(1, 10, 60.0)),
                log("s2", 2_000L, set(1, 8, 60.0)),
            ),
        )

        assertEquals(ProgressTrend.DOWN, progress.trend)
    }

    @Test
    fun `sin dos sesiones la tendencia es desconocida`() {
        assertEquals(
            ProgressTrend.UNKNOWN,
            ProgressionCalculator.progress(listOf(log("s1", 1_000L, set(1, 10, 60.0)))).trend,
        )
        assertEquals(
            ProgressTrend.UNKNOWN,
            ProgressionCalculator.progress(emptyList()).trend,
        )
    }

    @Test
    fun `ordena las sesiones por fecha`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("tarde", 3_000L, set(1, 10, 70.0)),
                log("pronto", 1_000L, set(1, 10, 50.0)),
            ),
        )

        assertEquals(listOf("pronto", "tarde"), progress.sessions.map { it.sessionId })
    }

    @Test
    fun `ignora las series sin repeticiones`() {
        val progress = ProgressionCalculator.progress(
            listOf(log("s1", 1_000L, set(1, 0, 100.0), set(2, 10, 60.0))),
        )

        assertEquals(1, progress.sessions.single().setCount)
        assertEquals(600.0, progress.sessions.single().volumeKilograms, 1e-6)
    }

    @Test
    fun `normaliza la carga por mancuerna para el volumen`() {
        val progress = ProgressionCalculator.progress(
            listOf(log("s1", 1_000L, set(1, 10, 20.0, mode = WeightLoadMode.PER_DUMBBELL_OR_SIDE))),
        )

        assertEquals(400.0, progress.sessions.single().volumeKilograms, 1e-6)
        assertEquals(40.0, progress.allTimeMaxWeightKilograms, 1e-6)
    }

    @Test
    fun `el record personal es la mejor estimacion de 1RM`() {
        val progress = ProgressionCalculator.progress(
            listOf(
                log("s1", 1_000L, set(1, 10, 60.0)),
                log("s2", 2_000L, set(1, 8, 65.0)),
            ),
        )

        assertEquals("s2", progress.personalRecordSession?.sessionId)
        assertEquals(82.33, progress.allTimeBestOneRepMaxKilograms, 0.01)
    }
}
