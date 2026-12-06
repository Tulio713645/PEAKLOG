package com.peaklog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.peaklog.app.data.local.entity.RunLog
import kotlinx.coroutines.flow.Flow

@Dao
interface RunLogDao {

    @Insert
    suspend fun insert(log: RunLog): Long

    /**
     * Busca todos os registros de corrida, ordenados por timestamp decrescente.
     */
    @Query("SELECT * FROM run_logs ORDER BY timestamp DESC")
    fun getAllRuns(): Flow<List<RunLog>>

    /**
     * Busca corridas de uma distância similar (± 10% de tolerância) para comparar pace.
     * Útil para detectar melhor pace em uma distância específica.
     */
    @Query("""
        SELECT * FROM run_logs
        WHERE distanceKm BETWEEN :minDistance AND :maxDistance
        ORDER BY timestamp DESC
    """)
    suspend fun getRunsByDistanceRange(minDistance: Double, maxDistance: Double): List<RunLog>

    /**
     * Busca a corrida mais longa (maior distância).
     */
    @Query("SELECT * FROM run_logs ORDER BY distanceKm DESC LIMIT 1")
    suspend fun getLongestRun(): RunLog?

    /**
     * Busca a corrida com melhor pace (menor pace = mais rápido).
     */
    @Query("SELECT * FROM run_logs ORDER BY (durationSeconds * 1.0 / distanceKm) ASC LIMIT 1")
    suspend fun getFastestRun(): RunLog?
}
