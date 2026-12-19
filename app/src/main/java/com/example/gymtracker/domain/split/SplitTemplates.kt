package com.example.gymtracker.domain.split

import com.example.gymtracker.domain.model.DayTemplate
import com.example.gymtracker.domain.model.MuscleGroup
import com.example.gymtracker.domain.model.MuscleGroup.ABDOMEN
import com.example.gymtracker.domain.model.MuscleGroup.ANTEBRAZO
import com.example.gymtracker.domain.model.MuscleGroup.BICEPS
import com.example.gymtracker.domain.model.MuscleGroup.CUADRICEPS
import com.example.gymtracker.domain.model.MuscleGroup.ESPALDA
import com.example.gymtracker.domain.model.MuscleGroup.FEMORALES
import com.example.gymtracker.domain.model.MuscleGroup.GEMELOS
import com.example.gymtracker.domain.model.MuscleGroup.GLUTEOS
import com.example.gymtracker.domain.model.MuscleGroup.HOMBROS
import com.example.gymtracker.domain.model.MuscleGroup.PECHO
import com.example.gymtracker.domain.model.MuscleGroup.TRAPECIO
import com.example.gymtracker.domain.model.MuscleGroup.TRICEPS
import com.example.gymtracker.domain.model.TrainingSplit

/**
 * Plantillas por defecto para cada división de 3, 4 o 5 días.
 *
 * Son solo un punto de partida: el usuario puede renombrar los días y cambiar
 * los ejercicios. Los índices de día siempre van de 0 a días-1.
 */
object SplitTemplates {

    fun forSplit(split: TrainingSplit): List<DayTemplate> = when (split) {
        TrainingSplit.THREE_DAYS -> THREE_DAYS
        TrainingSplit.FOUR_DAYS -> FOUR_DAYS
        TrainingSplit.FIVE_DAYS -> FIVE_DAYS
    }

    private val THREE_DAYS = listOf(
        DayTemplate(
            dayIndex = 0,
            name = "Cuerpo completo A",
            focus = "Sentadilla, empuje y core",
            muscles = listOf(CUADRICEPS, PECHO, ESPALDA, HOMBROS, ABDOMEN),
        ),
        DayTemplate(
            dayIndex = 1,
            name = "Cuerpo completo B",
            focus = "Tirón y cadena posterior",
            muscles = listOf(FEMORALES, GLUTEOS, ESPALDA, BICEPS, ABDOMEN),
        ),
        DayTemplate(
            dayIndex = 2,
            name = "Cuerpo completo C",
            focus = "Fuerza, hombro y tríceps",
            muscles = listOf(CUADRICEPS, PECHO, HOMBROS, TRAPECIO, GEMELOS),
        ),
    )

    private val FOUR_DAYS = listOf(
        DayTemplate(
            dayIndex = 0,
            name = "Torso A",
            focus = "Pecho y hombro",
            muscles = listOf(PECHO, HOMBROS, TRICEPS, ESPALDA),
        ),
        DayTemplate(
            dayIndex = 1,
            name = "Pierna A",
            focus = "Cuádriceps y glúteo",
            muscles = listOf(CUADRICEPS, GLUTEOS, GEMELOS, ABDOMEN),
        ),
        DayTemplate(
            dayIndex = 2,
            name = "Torso B",
            focus = "Espalda y brazos",
            muscles = listOf(ESPALDA, BICEPS, TRAPECIO, HOMBROS),
        ),
        DayTemplate(
            dayIndex = 3,
            name = "Pierna B",
            focus = "Femoral y glúteo",
            muscles = listOf(FEMORALES, GLUTEOS, CUADRICEPS, ABDOMEN),
        ),
    )

    private val FIVE_DAYS = listOf(
        DayTemplate(
            dayIndex = 0,
            name = "Empuje",
            focus = "Pecho, hombro y tríceps",
            muscles = listOf(PECHO, HOMBROS, TRICEPS),
        ),
        DayTemplate(
            dayIndex = 1,
            name = "Tirón",
            focus = "Espalda, bíceps y antebrazo",
            muscles = listOf(ESPALDA, BICEPS, ANTEBRAZO, TRAPECIO),
        ),
        DayTemplate(
            dayIndex = 2,
            name = "Pierna",
            focus = "Cuádriceps y glúteo",
            muscles = listOf(CUADRICEPS, GLUTEOS, GEMELOS, ABDOMEN),
        ),
        DayTemplate(
            dayIndex = 3,
            name = "Torso",
            focus = "Pecho, espalda y hombro",
            muscles = listOf(PECHO, ESPALDA, HOMBROS),
        ),
        DayTemplate(
            dayIndex = 4,
            name = "Pierna y core",
            focus = "Femoral, glúteo y abdomen",
            muscles = listOf(FEMORALES, GLUTEOS, ABDOMEN, GEMELOS),
        ),
    )

    /** Todos los grupos musculares cubiertos por una plantilla, sin repetir. */
    fun musclesFor(split: TrainingSplit): Set<MuscleGroup> =
        forSplit(split).flatMap { it.muscles }.toSet()
}
