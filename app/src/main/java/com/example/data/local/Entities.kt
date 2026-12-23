package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sportTypeId: String,
    val startTimeMs: Long,
    val durationSeconds: Long,
    val distanceMeters: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val calories: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Int = 0,
    val rpe: Int = 7,
    val notes: String = "",
    val kudosCount: Int = 0,
    val isLiked: Boolean = false,
    val hasPersonalRecord: Boolean = false,
    val isSample: Boolean = false,
    // Compact serialized track points: "lat,lon,alt,ts;lat,lon,alt,ts"
    val routeSerialized: String = ""
)

@Entity(
    tableName = "exercise_sets",
    foreignKeys = [
        ForeignKey(
            entity = ActivityEntity::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("activityId")]
)
data class ExerciseSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityId: Long,
    val exerciseId: String,
    val exerciseNameEn: String,
    val exerciseNameAr: String,
    val muscleGroupId: String,
    val setOrder: Int,
    val weightKg: Double,
    val reps: Int,
    val isWarmup: Boolean = false
)

@Entity(tableName = "custom_routines")
data class CustomRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val exerciseIdsCsv: String,
    val estimatedMinutes: Int = 45,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ActivityWithSets(
    @Embedded val activity: ActivityEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "activityId"
    )
    val sets: List<ExerciseSetEntity>
)
