package com.peaklog.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Representa um registro de corrida.
 * Armazena distância e tempo para calcular pace automaticamente.
 */
@Entity(tableName = "run_logs")
data class RunLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val distanceKm: Double,             // Distância percorrida em km
    val durationSeconds: Int,           // Tempo total em segundos
    val timestamp: Long = Instant.now().toEpochMilli(),
    val notes: String? = null
) {
    /**
     * Pace em minutos por quilômetro.
     * Ex: 6:00 min/km = 6.0
     */
    val paceMinPerKm: Double
        get() = if (distanceKm > 0) (durationSeconds / 60.0) / distanceKm else 0.0

    /**
     * Retorna o pace formatado como string (ex: "5:30").
     */
    fun paceFormatted(): String {
        val minutes = paceMinPerKm.toInt()
        val seconds = ((paceMinPerKm - minutes) * 60).toInt()
        return String.format("%d:%02d", minutes, seconds)
    }
}
