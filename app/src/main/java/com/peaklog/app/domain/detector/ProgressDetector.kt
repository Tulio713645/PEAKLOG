package com.peaklog.app.domain.detector

import com.peaklog.app.data.local.entity.ExerciseLog
import com.peaklog.app.data.local.entity.RunLog
import com.peaklog.app.domain.model.ProgressResult
import kotlin.math.abs

/**
 * Motor de detecção de progresso e PRs (Personal Records).
 * Compara o registro atual com o histórico e retorna feedback contextual.
 */
object ProgressDetector {

    // ========== Musculação ==========

    /**
     * Analisa se houve progresso em relação ao histórico de um exercício.
     *
     * Critérios:
     * - NEW_PR: maior carga já utilizada OU maior volume (peso × reps) já alcançado
     * - PROGRESS: aumento incremental de carga ou reps em relação ao último treino
     * - NONE: desempenho igual ou inferior
     */
    fun analyzeExerciseProgress(
        currentLog: ExerciseLog,
        history: List<ExerciseLog>
    ): ProgressResult {
        if (history.isEmpty()) {
            return ProgressResult.NewPR("🎉 Primeiro registro de ${currentLog.exerciseName}!")
        }

        val lastLog = history.first() // Mais recente
        val maxWeight = history.maxOf { it.weightKg }
        val maxVolume = history.maxOf { it.volume }

        // Detecta PR de carga
        if (currentLog.weightKg > maxWeight) {
            val increase = currentLog.weightKg - maxWeight
            return ProgressResult.NewPR(
                "🏆 NOVO PR de Carga! +${formatWeight(increase)}kg em ${currentLog.exerciseName}"
            )
        }

        // Detecta PR de volume
        if (currentLog.volume > maxVolume) {
            val increase = currentLog.volume - maxVolume
            return ProgressResult.NewPR(
                "🏆 NOVO PR de Volume! +${formatWeight(increase)}kg total em ${currentLog.exerciseName}"
            )
        }

        // Detecta progresso incremental em relação ao último treino
        val weightIncrease = currentLog.weightKg - lastLog.weightKg
        val repsIncrease = currentLog.reps - lastLog.reps

        if (weightIncrease > 0 && repsIncrease >= 0) {
            return ProgressResult.Progress(
                "💪 +${formatWeight(weightIncrease)}kg em ${currentLog.exerciseName}"
            )
        }

        if (repsIncrease > 0 && weightIncrease >= 0) {
            return ProgressResult.Progress(
                "💪 +${repsIncrease} rep${if (repsIncrease > 1) "s" else ""} em ${currentLog.exerciseName}"
            )
        }

        return ProgressResult.None
    }

    // ========== Corrida ==========

    /**
     * Analisa se houve progresso em uma corrida.
     *
     * Critérios:
     * - NEW_PR: maior distância já percorrida OU melhor pace em distância similar
     * - PROGRESS: melhora incremental de distância ou pace
     * - NONE: desempenho igual ou inferior
     */
    fun analyzeRunProgress(
        currentRun: RunLog,
        allRuns: List<RunLog>,
        similarDistanceRuns: List<RunLog>
    ): ProgressResult {
        if (allRuns.isEmpty()) {
            return ProgressResult.NewPR(
                "🎉 Primeira corrida registrada! ${formatDistance(currentRun.distanceKm)}km em ${currentRun.paceFormatted()}/km"
            )
        }

        val longestDistance = allRuns.maxOf { it.distanceKm }
        val bestPace = similarDistanceRuns.minOfOrNull { it.paceMinPerKm }

        // Detecta PR de distância
        if (currentRun.distanceKm > longestDistance) {
            val increase = currentRun.distanceKm - longestDistance
            return ProgressResult.NewPR(
                "🏆 NOVO PR de Distância! +${formatDistance(increase)}km (total: ${formatDistance(currentRun.distanceKm)}km)"
            )
        }

        // Detecta PR de pace para distância similar
        if (bestPace != null && currentRun.paceMinPerKm < bestPace) {
            val improvement = bestPace - currentRun.paceMinPerKm
            return ProgressResult.NewPR(
                "🏆 NOVO PR de Pace! ${currentRun.paceFormatted()}/km (${formatPaceImprovement(improvement)} mais rápido)"
            )
        }

        // Detecta progresso incremental
        val lastRun = allRuns.first()
        if (currentRun.distanceKm > lastRun.distanceKm && currentRun.paceMinPerKm <= lastRun.paceMinPerKm * 1.05) {
            return ProgressResult.Progress(
                "💪 +${formatDistance(currentRun.distanceKm - lastRun.distanceKm)}km na corrida"
            )
        }

        if (abs(currentRun.distanceKm - lastRun.distanceKm) < 0.5 && currentRun.paceMinPerKm < lastRun.paceMinPerKm) {
            return ProgressResult.Progress(
                "💪 Pace melhorou: ${currentRun.paceFormatted()}/km"
            )
        }

        return ProgressResult.None
    }

    // ========== Helpers de Formatação ==========

    private fun formatWeight(kg: Double): String {
        return if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format("%.1f", kg)
    }

    private fun formatDistance(km: Double): String {
        return String.format("%.2f", km)
    }

    private fun formatPaceImprovement(minutes: Double): String {
        val seconds = (minutes * 60).toInt()
        return "${seconds}s"
    }
}
