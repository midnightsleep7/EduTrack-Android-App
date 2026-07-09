package com.ibm4203e.edutrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Subject::class, StudySession::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "edutrack.db"
                )
                    // Dev-only: destroys and recreates tables on version bumps instead of
                    // migrating. Fine pre-release; replace with a real Migration before ship.
                    .fallbackToDestructiveMigration(true)
                    .build().also { instance = it }
            }
    }
}
