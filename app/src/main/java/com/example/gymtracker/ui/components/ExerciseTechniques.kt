package com.example.gymtracker.ui.components

import androidx.annotation.StringRes
import com.example.gymtracker.R
import com.example.gymtracker.data.local.entity.ExerciseEntity

/** Animación y pista de técnica disponibles para un ejercicio. */
data class ExerciseTechnique(
    @param:StringRes val cueRes: Int,
    @param:StringRes val contentDescriptionRes: Int,
    val assetPath: String,
)

/**
 * Catálogo de demostraciones SVG.
 *
 * De momento solo está el press de banca; el resto de ejercicios se irán
 * añadiendo como assets en `assets/exercises/`. La clave persistida se busca
 * primero y, si no existe, se reconoce el ejercicio por su nombre.
 */
object ExerciseTechniques {

    private const val PRESS_BANCA = "press_banca"

    private val PRESS_BANCA_TECHNIQUE = ExerciseTechnique(
        cueRes = R.string.exercise_bench_press_cue,
        contentDescriptionRes = R.string.exercise_bench_press_animation,
        assetPath = "exercises/press_banca.svg",
    )

    fun forExercise(exercise: ExerciseEntity): ExerciseTechnique? {
        if (exercise.techniqueKey == PRESS_BANCA) return PRESS_BANCA_TECHNIQUE
        val name = exercise.name.lowercase()
        return when {
            "press" in name && "banca" in name -> PRESS_BANCA_TECHNIQUE
            else -> null
        }
    }
}
