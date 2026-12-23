package com.example.data

import com.example.data.local.ActivityEntity
import com.example.data.local.ActivityWithSets
import com.example.data.local.AthlonDao
import com.example.data.local.CustomRoutineEntity
import com.example.data.local.ExerciseSetEntity
import com.example.data.model.SportType
import com.example.data.model.TrackPoint
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class AthlonRepository(private val dao: AthlonDao) {
    val activities: Flow<List<ActivityWithSets>> = dao.observeActivitiesWithSets()
    val customRoutines: Flow<List<CustomRoutineEntity>> = dao.observeCustomRoutines()

    fun observeActivity(id: Long): Flow<ActivityWithSets?> = dao.observeActivityById(id)

    suspend fun saveActivity(
        activity: ActivityEntity,
        sets: List<ExerciseSetEntity> = emptyList()
    ): Long = dao.insertActivityWithSets(activity, sets)

    suspend fun toggleKudos(item: ActivityEntity) {
        val nextLiked = !item.isLiked
        val nextCount = (item.kudosCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        dao.updateKudos(item.id, nextLiked, nextCount)
    }

    suspend fun deleteActivity(id: Long) = dao.deleteActivity(id)

    suspend fun clearAllData() {
        dao.clearAllActivities()
        dao.clearAllRoutines()
    }

    suspend fun saveCustomRoutine(
        name: String,
        description: String,
        exerciseIds: List<String>,
        estimatedMinutes: Int
    ): Long {
        return dao.insertRoutine(
            CustomRoutineEntity(
                name = name.trim(),
                description = description.trim(),
                exerciseIdsCsv = exerciseIds.joinToString(","),
                estimatedMinutes = estimatedMinutes.coerceIn(10, 180)
            )
        )
    }

    suspend fun deleteRoutine(id: Long) = dao.deleteRoutine(id)

    /**
     * Explicit user-triggered sample week loader so a user can preview charts & maps
     * without polluting a clean first-run database automatically.
     */
    suspend fun seedSampleWeek() {
        val now = System.currentTimeMillis()
        val day = TimeUnit.DAYS.toMillis(1)

        // Sample 1: Morning Tempo Run
        val runRoute = buildScenicLoop(37.7694, -122.4862, 0.018, 28)
        dao.insertActivityWithSets(
            ActivityEntity(
                title = "Golden Hour Tempo Run",
                sportTypeId = SportType.RUN.id,
                startTimeMs = now - TimeUnit.HOURS.toMillis(4),
                durationSeconds = 2645,
                distanceMeters = 8420.0,
                elevationGainMeters = 128.0,
                calories = 612,
                rpe = 8,
                notes = "Locked into negative splits on the final 3 km. Feeling strong.",
                kudosCount = 12,
                hasPersonalRecord = true,
                isSample = true,
                routeSerialized = ExerciseCatalog.serializeRoute(runRoute)
            )
        )

        // Sample 2: Push Power Strength
        dao.insertActivityWithSets(
            ActivityEntity(
                title = "Push Power Session",
                sportTypeId = SportType.STRENGTH.id,
                startTimeMs = now - day - TimeUnit.HOURS.toMillis(2),
                durationSeconds = 3420,
                calories = 415,
                totalVolumeKg = 6840.0,
                totalSets = 12,
                rpe = 8,
                notes = "Clean bar speed on top bench set.",
                kudosCount = 7,
                hasPersonalRecord = true,
                isSample = true
            ),
            sets = listOf(
                ExerciseSetEntity(0, 0, "bench_press", "Barbell Bench Press", "ضغط صدر بالبار", "chest", 1, 80.0, 8),
                ExerciseSetEntity(0, 0, "bench_press", "Barbell Bench Press", "ضغط صدر بالبار", "chest", 2, 90.0, 6),
                ExerciseSetEntity(0, 0, "bench_press", "Barbell Bench Press", "ضغط صدر بالبار", "chest", 3, 95.0, 5),
                ExerciseSetEntity(0, 0, "ohp", "Overhead Barbell Press", "ضغط كتف بالبار", "shoulders", 4, 52.5, 8),
                ExerciseSetEntity(0, 0, "ohp", "Overhead Barbell Press", "ضغط كتف بالبار", "shoulders", 5, 57.5, 6),
                ExerciseSetEntity(0, 0, "incline_db_press", "Incline Dumbbell Press", "ضغط صدر علوي بالدمبل", "chest", 6, 32.0, 10),
                ExerciseSetEntity(0, 0, "incline_db_press", "Incline Dumbbell Press", "ضغط صدر علوي بالدمبل", "chest", 7, 32.0, 10),
                ExerciseSetEntity(0, 0, "lateral_raise", "Lateral Dumbbell Raise", "رفرفة جانبية بالدمبل", "shoulders", 8, 12.0, 15),
                ExerciseSetEntity(0, 0, "lateral_raise", "Lateral Dumbbell Raise", "رفرفة جانبية بالدمبل", "shoulders", 9, 12.0, 15),
                ExerciseSetEntity(0, 0, "tricep_pushdown", "Tricep Rope Pushdown", "ترايسبس بالحبل", "arms", 10, 27.5, 12),
                ExerciseSetEntity(0, 0, "tricep_pushdown", "Tricep Rope Pushdown", "ترايسبس بالحبل", "arms", 11, 30.0, 12),
                ExerciseSetEntity(0, 0, "tricep_pushdown", "Tricep Rope Pushdown", "ترايسبس بالحبل", "arms", 12, 30.0, 10)
            )
        )

        // Sample 3: Coastal Endurance Ride
        val rideRoute = buildScenicLoop(37.8260, -122.4995, 0.045, 36)
        dao.insertActivityWithSets(
            ActivityEntity(
                title = "Headlands Endurance Ride",
                sportTypeId = SportType.RIDE.id,
                startTimeMs = now - (2 * day) - TimeUnit.HOURS.toMillis(5),
                durationSeconds = 4920,
                distanceMeters = 32600.0,
                elevationGainMeters = 485.0,
                calories = 980,
                rpe = 7,
                notes = "Steady zone 2 cadence over the rolling climb.",
                kudosCount = 19,
                isSample = true,
                routeSerialized = ExerciseCatalog.serializeRoute(rideRoute)
            )
        )

        // Sample 4: Pull Hypertrophy
        dao.insertActivityWithSets(
            ActivityEntity(
                title = "Pull Hypertrophy",
                sportTypeId = SportType.STRENGTH.id,
                startTimeMs = now - (4 * day),
                durationSeconds = 3180,
                calories = 390,
                totalVolumeKg = 5420.0,
                totalSets = 9,
                rpe = 7,
                notes = "Deadlift felt crisp; paused rows burned nicely.",
                kudosCount = 5,
                isSample = true
            ),
            sets = listOf(
                ExerciseSetEntity(0, 0, "deadlift", "Barbell Deadlift", "رفعة ميتة بالبار", "back", 1, 120.0, 5),
                ExerciseSetEntity(0, 0, "deadlift", "Barbell Deadlift", "رفعة ميتة بالبار", "back", 2, 135.0, 5),
                ExerciseSetEntity(0, 0, "deadlift", "Barbell Deadlift", "رفعة ميتة بالبار", "back", 3, 145.0, 3),
                ExerciseSetEntity(0, 0, "barbell_row", "Bent-Over Barbell Row", "تجديف بالبار", "back", 4, 70.0, 10),
                ExerciseSetEntity(0, 0, "barbell_row", "Bent-Over Barbell Row", "تجديف بالبار", "back", 5, 75.0, 8),
                ExerciseSetEntity(0, 0, "pull_ups", "Pull-Ups", "عقلة", "back", 6, 75.0, 10),
                ExerciseSetEntity(0, 0, "pull_ups", "Pull-Ups", "عقلة", "back", 7, 75.0, 9),
                ExerciseSetEntity(0, 0, "barbell_curl", "Barbell Bicep Curl", "بايسبس بالبار", "arms", 8, 35.0, 12),
                ExerciseSetEntity(0, 0, "barbell_curl", "Barbell Bicep Curl", "بايسبس بالبار", "arms", 9, 35.0, 10)
            )
        )

        // Sample 5: Recovery Trail Walk
        val walkRoute = buildScenicLoop(37.7680, -122.4680, 0.009, 20)
        dao.insertActivityWithSets(
            ActivityEntity(
                title = "Recovery Forest Walk",
                sportTypeId = SportType.HIKE.id,
                startTimeMs = now - (5 * day),
                durationSeconds = 2950,
                distanceMeters = 4150.0,
                elevationGainMeters = 192.0,
                calories = 295,
                rpe = 4,
                notes = "Easy active recovery under the eucalyptus ridge.",
                kudosCount = 8,
                isSample = true,
                routeSerialized = ExerciseCatalog.serializeRoute(walkRoute)
            )
        )
    }

    private fun buildScenicLoop(centerLat: Double, centerLon: Double, radius: Double, count: Int): List<TrackPoint> {
        val baseTs = System.currentTimeMillis()
        return (0..count).map { i ->
            val angle = (i.toDouble() / count) * Math.PI * 2.0
            val wobble = 1.0 + 0.25 * sin(angle * 3.0) + 0.14 * cos(angle * 2.0)
            val lat = centerLat + sin(angle) * radius * wobble
            val lon = centerLon + cos(angle) * radius * wobble * 1.15
            val alt = 45.0 + 35.0 * sin(angle * 1.5)
            TrackPoint(lat, lon, alt, baseTs + i * 60_000L)
        }
    }

    companion object {
        fun estimateE1RM(weightKg: Double, reps: Int): Double {
            if (reps <= 1) return weightKg
            return weightKg * (1.0 + reps / 30.0)
        }

        fun estimateCalories(sport: SportType, durationSeconds: Long, distanceMeters: Double): Int {
            val hours = durationSeconds / 3600.0
            val metBased = (sport.metValue * 75.0 * hours).roundToInt()
            val distBonus = if (sport.isDistanceBased) ((distanceMeters / 1000.0) * 18.0).roundToInt() else 0
            return maxOf(metBased, distBonus, 1)
        }
    }
}
