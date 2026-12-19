package com.example.gymtracker.domain.progress

import com.example.gymtracker.domain.model.SetEntry

/** Tendencia de volumen entre las dos últimas sesiones de un ejercicio. */
enum class ProgressTrend {
    UP,
    FLAT,
    DOWN,

    /** Todavía no hay dos sesiones comparables. */
    UNKNOWN,
}

/** Los datos de un ejercicio dentro de una sesión concreta. */
data class ExerciseSessionLog(
    val sessionId: String,
    val startedAt: Long,
    val sets: List<SetEntry>,
)

/** Métricas calculadas de un ejercicio en una sesión. */
data class SessionMetrics(
    val sessionId: String,
    val startedAt: Long,
    val setCount: Int,
    val totalReps: Int,
    val volumeKilograms: Double,
    val maxWeightKilograms: Double,
    val workingWeightKilograms: Double,
    val bestEstimatedOneRepMaxKilograms: Double,
    val isWeightRecord: Boolean,
    val isVolumeRecord: Boolean,
    val isOneRepMaxRecord: Boolean,
)

/** Progreso histórico de un ejercicio, con las sesiones en orden cronológico. */
data class ExerciseProgress(
    val sessions: List<SessionMetrics>,
    val allTimeMaxWeightKilograms: Double,
    val allTimeBestOneRepMaxKilograms: Double,
    val allTimeBestVolumeKilograms: Double,
    val trend: ProgressTrend,
    /** Variación porcentual de volumen entre las dos últimas sesiones (0.05 = +5 %). */
    val trendPercent: Double?,
) {
    val latestSession: SessionMetrics? get() = sessions.lastOrNull()

    /** Sesión con la mejor marca estimada de una repetición máxima. */
    val personalRecordSession: SessionMetrics?
        get() = sessions.maxByOrNull { it.bestEstimatedOneRepMaxKilograms }
}

/**
 * Cálculo de progresión por ejercicio.
 *
 * El peso de referencia (peso muerto, sentadilla, press…) suele subir de forma
 * no lineal, así que además del peso máximo se calcula el volumen (kg movidos),
 * el peso de trabajo y una estimación de 1RM con la fórmula de Epley.
 */
object ProgressionCalculator {

    /** Umbral relativo para considerar un cambio de volumen como tendencia. */
    private const val TREND_THRESHOLD = 0.02

    private const val EPSILON = 1e-6

    /**
     * Estimación de una repetición máxima con la fórmula de Epley:
     * `peso * (1 + reps / 30)`.
     */
    fun estimateOneRepMax(weightKilograms: Double, reps: Int): Double = when {
        reps <= 0 || weightKilograms <= 0.0 -> 0.0
        reps == 1 -> weightKilograms
        else -> weightKilograms * (1 + reps / 30.0)
    }

    fun progress(logs: List<ExerciseSessionLog>): ExerciseProgress {
        var maxWeight = 0.0
        var maxOneRep = 0.0
        var maxVolume = 0.0

        val sessions = logs
            .sortedWith(compareBy({ it.startedAt }, { it.sessionId }))
            .mapNotNull { log ->
                val sets = log.sets.filter { it.reps > 0 }
                if (sets.isEmpty()) return@mapNotNull null

                val volume = sets.sumOf { it.volumeKilograms }
                val heaviest = sets.maxOf { it.totalKilograms }
                val bestOneRep = sets.maxOf { estimateOneRepMax(it.totalKilograms, it.reps) }

                val metrics = SessionMetrics(
                    sessionId = log.sessionId,
                    startedAt = log.startedAt,
                    setCount = sets.size,
                    totalReps = sets.sumOf { it.reps },
                    volumeKilograms = volume,
                    maxWeightKilograms = heaviest,
                    workingWeightKilograms = workingWeight(sets),
                    bestEstimatedOneRepMaxKilograms = bestOneRep,
                    isWeightRecord = heaviest > maxWeight + EPSILON,
                    isVolumeRecord = volume > maxVolume + EPSILON,
                    isOneRepMaxRecord = bestOneRep > maxOneRep + EPSILON,
                )

                maxWeight = maxOf(maxWeight, heaviest)
                maxOneRep = maxOf(maxOneRep, bestOneRep)
                maxVolume = maxOf(maxVolume, volume)

                metrics
            }

        val latest = sessions.lastOrNull()
        val previous = sessions.getOrNull(sessions.lastIndex - 1)

        val trendPercent = when {
            latest == null || previous == null -> null
            previous.volumeKilograms <= 0.0 -> null
            else -> (latest.volumeKilograms - previous.volumeKilograms) / previous.volumeKilograms
        }

        val trend = when {
            trendPercent == null -> ProgressTrend.UNKNOWN
            trendPercent > TREND_THRESHOLD -> ProgressTrend.UP
            trendPercent < -TREND_THRESHOLD -> ProgressTrend.DOWN
            else -> ProgressTrend.FLAT
        }

        return ExerciseProgress(
            sessions = sessions,
            allTimeMaxWeightKilograms = maxWeight,
            allTimeBestOneRepMaxKilograms = maxOneRep,
            allTimeBestVolumeKilograms = maxVolume,
            trend = trend,
            trendPercent = trendPercent,
        )
    }

    /**
     * Peso de trabajo: la carga que más volumen aporta en la sesión. En caso de
     * empate gana la más pesada.
     */
    private fun workingWeight(sets: List<SetEntry>): Double =
        sets.groupBy { it.totalKilograms }
            .entries
            .maxWithOrNull(
                compareBy(
                    { entry -> entry.value.sumOf { it.volumeKilograms } },
                    { entry -> entry.key },
                ),
            )
            ?.key
            ?: 0.0
}
