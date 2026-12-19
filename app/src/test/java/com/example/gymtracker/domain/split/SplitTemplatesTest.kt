package com.example.gymtracker.domain.split

import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.TrainingSplit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitTemplatesTest {

    @Test
    fun `cada division devuelve sus dias en orden`() {
        TrainingSplit.entries.forEach { split ->
            val days = SplitTemplates.forSplit(split)
            assertEquals(split.days, days.size)
            assertEquals((0 until split.days).toList(), days.map { it.dayIndex })
        }
    }

    @Test
    fun `todos los dias tienen nombre, foco y musculos`() {
        TrainingSplit.entries.forEach { split ->
            SplitTemplates.forSplit(split).forEach { day ->
                assertTrue("Día sin nombre en $split", day.name.isNotBlank())
                assertTrue("Día sin foco en $split", day.focus.isNotBlank())
                assertTrue("Día sin músculos en $split", day.muscles.isNotEmpty())
            }
        }
    }

    @Test
    fun `la division de cinco dias cubre empuje, tiron y pierna`() {
        val days = SplitTemplates.forSplit(TrainingSplit.FIVE_DAYS)
        val muscles = days.flatMap { it.muscles }.toSet()

        assertEquals("Empuje", days[0].name)
        assertEquals("Tirón", days[1].name)
        assertEquals("Pierna", days[2].name)
        assertTrue(muscles.contains(MuscleGroup.PECHO))
        assertTrue(muscles.contains(MuscleGroup.ESPALDA))
        assertTrue(muscles.contains(MuscleGroup.CUADRICEPS))
    }

    @Test
    fun `las plantillas cubren los grupos musculares principales`() {
        val expected = listOf(
            MuscleGroup.PECHO,
            MuscleGroup.ESPALDA,
            MuscleGroup.HOMBROS,
            MuscleGroup.CUADRICEPS,
            MuscleGroup.FEMORALES,
            MuscleGroup.GLUTEOS,
        )

        TrainingSplit.entries.forEach { split ->
            val covered = SplitTemplates.musclesFor(split)
            expected.forEach { muscle ->
                assertTrue("$split no cubre $muscle", covered.contains(muscle))
            }
        }
    }

    @Test
    fun `fromDays sigue devolviendo la division correcta`() {
        assertEquals(TrainingSplit.THREE_DAYS, TrainingSplit.fromDays(3))
        assertEquals(TrainingSplit.FOUR_DAYS, TrainingSplit.fromDays(4))
        assertEquals(TrainingSplit.FIVE_DAYS, TrainingSplit.fromDays(5))
        assertEquals(null, TrainingSplit.fromDays(6))
    }
}
