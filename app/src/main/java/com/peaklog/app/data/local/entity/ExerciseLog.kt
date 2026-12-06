package com.peaklog.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Representa um registro de série de musculação.
 * Cada linha = uma série executada (ex: Supino, 80kg, 10 reps).
 */
@Entity(tableName = "exercise_logs")
data class ExerciseLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val exerciseName: String,          // Ex: "Supino Reto", "Agachamento"
    val weightKg: Double,               // Carga utilizada
    val reps: Int,                      // Repetições executadas
    val timestamp: Long = Instant.now().toEpochMilli(),
    val notes: String? = null           // Notas opcionais
) {
    /**
     * Volume da série = peso × repetições
     * Métrica chave para detectar evolução de volume total.
     */
    val volume: Double
        get() = weightKg * reps
}
