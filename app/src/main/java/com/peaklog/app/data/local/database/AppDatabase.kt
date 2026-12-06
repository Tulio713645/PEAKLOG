package com.peaklog.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.peaklog.app.data.local.dao.ExerciseLogDao
import com.peaklog.app.data.local.dao.RunLogDao
import com.peaklog.app.data.local.entity.ExerciseLog
import com.peaklog.app.data.local.entity.RunLog

@Database(
    entities = [ExerciseLog::class, RunLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseLogDao(): ExerciseLogDao
    abstract fun runLogDao(): RunLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "peaklog_database"
                )
                    .fallbackToDestructiveMigration() // Para MVP; migrar corretamente em produção
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
