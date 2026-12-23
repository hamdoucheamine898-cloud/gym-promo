package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Rowing
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.ui.graphics.vector.ImageVector

enum class SportType(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val isDistanceBased: Boolean,
    val isStrength: Boolean,
    val metValue: Double
) {
    STRENGTH("strength", "Strength", "قوة", false, true, 6.0),
    RUN("run", "Run", "جري", true, false, 10.0),
    TRAIL_RUN("trail_run", "Trail Run", "جري جبلي", true, false, 11.0),
    RIDE("ride", "Ride", "دراجة", true, false, 8.5),
    SWIM("swim", "Swim", "سباحة", true, false, 8.0),
    WALK("walk", "Walk", "مشي", true, false, 3.8),
    HIKE("hike", "Hike", "هايكنج", true, false, 6.5),
    HIIT("hiit", "HIIT", "لياقة عالية", false, false, 9.5),
    ROW("row", "Row", "تجديف", true, false, 7.5);

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn

    val icon: ImageVector
        get() = when (this) {
            STRENGTH -> Icons.Rounded.FitnessCenter
            RUN -> Icons.AutoMirrored.Rounded.DirectionsRun
            TRAIL_RUN -> Icons.Rounded.Terrain
            RIDE -> Icons.AutoMirrored.Rounded.DirectionsBike
            SWIM -> Icons.Rounded.Pool
            WALK -> Icons.AutoMirrored.Rounded.DirectionsWalk
            HIKE -> Icons.Rounded.Hiking
            HIIT -> Icons.Rounded.LocalFireDepartment
            ROW -> Icons.Rounded.Rowing
        }

    companion object {
        fun fromId(id: String): SportType = entries.find { it.id == id } ?: RUN
    }
}

enum class MuscleGroup(
    val id: String,
    val labelEn: String,
    val labelAr: String
) {
    CHEST("chest", "Chest", "الصدر"),
    BACK("back", "Back", "الظهر"),
    LEGS("legs", "Legs", "الأرجل"),
    SHOULDERS("shoulders", "Shoulders", "الأكتاف"),
    ARMS("arms", "Arms", "الذراعين"),
    CORE("core", "Core", "الجذع"),
    FULL_BODY("full_body", "Full Body", "الجسم كامل");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn

    companion object {
        fun fromId(id: String): MuscleGroup = entries.find { it.id == id } ?: FULL_BODY
    }
}

data class ExerciseDefinition(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val muscleGroup: MuscleGroup,
    val equipmentEn: String,
    val equipmentAr: String,
    val isBodyweight: Boolean = false
) {
    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    fun equipment(isArabic: Boolean): String = if (isArabic) equipmentAr else equipmentEn
}

data class TrackPoint(
    val lat: Double,
    val lon: Double,
    val altitudeMeters: Double = 0.0,
    val timestampMs: Long = 0L
)

data class SetInputDraft(
    val id: Long,
    val weightKg: Double,
    val reps: Int,
    val isWarmup: Boolean = false,
    val isCompleted: Boolean = false
)

data class ActiveExerciseDraft(
    val exercise: ExerciseDefinition,
    val sets: List<SetInputDraft>
)

data class RoutineItemUi(
    val id: Long,
    val nameEn: String,
    val nameAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val estimatedMinutes: Int,
    val exercises: List<ExerciseDefinition>,
    val isCustom: Boolean
) {
    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    fun description(isArabic: Boolean): String = if (isArabic) descriptionAr else descriptionEn
}

enum class AppLanguage(val code: String) {
    EN("en"),
    AR("ar");

    val isArabic: Boolean get() = this == AR

    companion object {
        fun fromCode(code: String): AppLanguage = if (code == "ar") AR else EN
    }
}

enum class UnitSystem(val code: String) {
    METRIC("metric"),
    IMPERIAL("imperial");

    val isMetric: Boolean get() = this == METRIC

    companion object {
        fun fromCode(code: String): UnitSystem = if (code == "imperial") IMPERIAL else METRIC
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String): ThemeMode = entries.find { it.code == code } ?: SYSTEM
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val athleteName: String = "Alex Mercer",
    val athleteBio: String = "Hybrid Athlete • Strength & Endurance",
    val weeklyDistanceGoalKm: Double = 25.0,
    val weeklyWorkoutsGoal: Int = 5
)
