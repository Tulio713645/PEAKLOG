package com.peaklog.app.domain.model

/**
 * Representa o resultado da análise de progresso após salvar um registro.
 */
sealed class ProgressResult {
    /**
     * Nenhum progresso detectado (carga/reps/desempenho igual ou inferior).
     */
    object None : ProgressResult()

    /**
     * Progresso incremental (ex: +1 rep, +2.5kg, pace melhorou um pouco).
     */
    data class Progress(val message: String) : ProgressResult()

    /**
     * Novo recorde pessoal! (maior carga, melhor volume, maior distância, melhor pace).
     */
    data class NewPR(val message: String) : ProgressResult()
}

/**
 * Tipo de PR detectado (usado para analytics e feedback visual diferenciado).
 */
enum class PRType {
    WEIGHT,      // Maior carga no exercício
    VOLUME,      // Maior volume (peso × reps)
    DISTANCE,    // Maior distância percorrida
    PACE         // Melhor pace (mais rápido)
}
