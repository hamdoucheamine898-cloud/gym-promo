package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ActivityEntity::class,
        ExerciseSetEntity::class,
        CustomRoutineEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AthlonDatabase : RoomDatabase() {
    abstract fun athlonDao(): AthlonDao

    companion object {
        @Volatile
        private var INSTANCE: AthlonDatabase? = null

        fun getInstance(context: Context): AthlonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AthlonDatabase::class.java,
                    "athlon_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
