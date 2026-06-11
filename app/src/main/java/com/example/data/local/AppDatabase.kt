package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.models.OfflineChapter
import com.example.data.models.QuizResult
import com.example.data.models.StudyProgress
import com.example.data.models.UserProfile
import com.example.data.models.LocalPdfBook

@Database(
    entities = [
        StudyProgress::class,
        QuizResult::class,
        OfflineChapter::class,
        UserProfile::class,
        LocalPdfBook::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eduDao(): EduDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "edufree_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
