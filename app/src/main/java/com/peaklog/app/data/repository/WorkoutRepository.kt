package com.peaklog.app.data.repository

import com.peaklog.app.data.local.dao.ExerciseLogDao
import com.peaklog.app.data.local.dao.RunLogDao
import com.peaklog.app.data.local.entity.ExerciseLog
import com.peaklog.app.data.local.entity.RunLog
import kotlinx.coroutines.flow.Flow

/**
 * Repository centraliza o acesso aos dados (offline-first).
 * Fonte única de verdade para o ViewModel.
 */
class WorkoutRepository(
    private val exerciseLogDao: ExerciseLogDao,
    private val runLogDao: RunLogDao
) {

    // ========== Musculação ==========

    suspend fun saveExerciseLog(log: ExerciseLog): Long {
        return exerciseLogDao.insert(log)
    }

    suspend fun getExerciseHistory(exerciseName: String): List<ExerciseLog> {
        return exerciseLogDao.getLogsByExercise(exerciseName)
    }

    suspend fun getLastExerciseLog(exerciseName: String): ExerciseLog? {
        return exerciseLogDao.getLastLog(exerciseName)
    }

    fun observeAllExerciseLogs(): Flow<List<ExerciseLog>> {
        return exerciseLogDao.getAllLogs()
    }

    // ========== Corrida ==========

    suspend fun saveRunLog(log: RunLog): Long {
        return runLogDao.insert(log)
    }

    fun observeAllRuns(): Flow<List<RunLog>> {
        return runLogDao.getAllRuns()
    }

    suspend fun getRunsByDistanceRange(targetKm: Double, tolerance: Double = 0.1): List<RunLog> {
        val minDistance = targetKm * (1 - tolerance)
        val maxDistance = targetKm * (1 + tolerance)
        return runLogDao.getRunsByDistanceRange(minDistance, maxDistance)
    }

    suspend fun getLongestRun(): RunLog? {
        return runLogDao.getLongestRun()
    }

    suspend fun getFastestRun(): RunLog? {
        return runLogDao.getFastestRun()
    }
}
