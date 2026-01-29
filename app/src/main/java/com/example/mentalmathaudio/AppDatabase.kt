package com.example.mentalmathaudio

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val correctCount: Int,
    val totalAttempts: Int,
    val totalTimeMs: Long,
    val difficulty: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity)

    @Query("SELECT * FROM sessions ORDER BY timestamp DESC LIMIT 50")
    fun getRecentSessions(): LiveData<List<SessionEntity>>
    
    @Query("SELECT AVG(cast(correctCount as Float) / totalAttempts * 100) FROM sessions")
    suspend fun getAverageAccuracy(): Float?

    @Query("SELECT AVG(totalTimeMs / totalAttempts) FROM sessions WHERE totalAttempts > 0")
    suspend fun getAverageTimePerQuestion(): Float?
}

@Database(entities = [SessionEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mental_math_database"
                )
                .fallbackToDestructiveMigration() // Reset DB for schema change
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
