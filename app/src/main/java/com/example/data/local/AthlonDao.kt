package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AthlonDao {
    @Transaction
    @Query("SELECT * FROM activities ORDER BY startTimeMs DESC")
    fun observeActivitiesWithSets(): Flow<List<ActivityWithSets>>

    @Transaction
    @Query("SELECT * FROM activities WHERE id = :activityId LIMIT 1")
    fun observeActivityById(activityId: Long): Flow<ActivityWithSets?>

    @Query("SELECT * FROM custom_routines ORDER BY createdAtMs DESC")
    fun observeCustomRoutines(): Flow<List<CustomRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<ExerciseSetEntity>)

    @Transaction
    suspend fun insertActivityWithSets(
        activity: ActivityEntity,
        sets: List<ExerciseSetEntity> = emptyList()
    ): Long {
        val id = insertActivity(activity)
        if (sets.isNotEmpty()) {
            insertSets(sets.map { it.copy(activityId = id) })
        }
        return id
    }

    @Query("UPDATE activities SET isLiked = :isLiked, kudosCount = :kudosCount WHERE id = :activityId")
    suspend fun updateKudos(activityId: Long, isLiked: Boolean, kudosCount: Int)

    @Query("DELETE FROM activities WHERE id = :activityId")
    suspend fun deleteActivity(activityId: Long)

    @Query("DELETE FROM activities")
    suspend fun clearAllActivities()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: CustomRoutineEntity): Long

    @Query("DELETE FROM custom_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Query("DELETE FROM custom_routines")
    suspend fun clearAllRoutines()
}
