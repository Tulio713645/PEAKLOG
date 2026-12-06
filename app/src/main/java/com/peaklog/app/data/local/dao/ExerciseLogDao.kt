package com.peaklog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.peaklog.app.data.local.entity.ExerciseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseLogDao {

    @Insert
    suspend fun insert(log: ExerciseLog): Long

    /**
     * Busca todos os registros de um exercício específico, ordenados por timestamp decrescente.
     * Usado para detectar evolução e PRs.
     */
    @Query("SELECT * FROM exercise_logs WHERE exerciseName = :exerciseName ORDER BY timestamp DESC")
    suspend fun getLogsByExercise(exerciseName: String): List<ExerciseLog>

    /**
     * Busca o último registro de um exercício (para exibir na tela de entrada).
     */
    @Query("SELECT * FROM exercise_logs WHERE exerciseName = :exerciseName ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastLog(exerciseName: String): ExerciseLog?

    /**
     * Busca todos os exercícios registrados (histórico completo).
     */
    @Query("SELECT * FROM exercise_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ExerciseLog>>

    /**
     * Busca registros de um exercício em Flow (para observar mudanças em tempo real).
     */
    @Query("SELECT * FROM exercise_logs WHERE exerciseName = :exerciseName ORDER BY timestamp DESC")
    fun observeLogsByExercise(exerciseName: String): Flow<List<ExerciseLog>>
}
