package com.example.data

import com.example.data.model.ExerciseDefinition
import com.example.data.model.MuscleGroup
import com.example.data.model.RoutineItemUi
import com.example.data.model.TrackPoint

object ExerciseCatalog {
    val exercises: List<ExerciseDefinition> = listOf(
        // Chest
        ExerciseDefinition("bench_press", "Barbell Bench Press", "ضغط صدر بالبار", MuscleGroup.CHEST, "Barbell", "بار حديدي"),
        ExerciseDefinition("incline_db_press", "Incline Dumbbell Press", "ضغط صدر علوي بالدمبل", MuscleGroup.CHEST, "Dumbbells", "دمبل"),
        ExerciseDefinition("cable_fly", "Cable Chest Fly", "تفتيح صدر بالكابل", MuscleGroup.CHEST, "Cable", "جهاز الكابل"),
        ExerciseDefinition("dips", "Weighted Dips", "غطس متوازي", MuscleGroup.CHEST, "Bodyweight", "وزن الجسم", true),
        // Back
        ExerciseDefinition("deadlift", "Barbell Deadlift", "رفعة ميتة بالبار", MuscleGroup.BACK, "Barbell", "بار حديدي"),
        ExerciseDefinition("pull_ups", "Pull-Ups", "عقلة", MuscleGroup.BACK, "Bodyweight", "وزن الجسم", true),
        ExerciseDefinition("barbell_row", "Bent-Over Barbell Row", "تجديف بالبار", MuscleGroup.BACK, "Barbell", "بار حديدي"),
        ExerciseDefinition("lat_pulldown", "Lat Pulldown", "سحب علوي عريض", MuscleGroup.BACK, "Cable", "جهاز الكابل"),
        ExerciseDefinition("seated_row", "Seated Cable Row", "سحب أرضي جالس", MuscleGroup.BACK, "Cable", "جهاز الكابل"),
        // Legs
        ExerciseDefinition("back_squat", "Barbell Back Squat", "سكوات خلفي بالبار", MuscleGroup.LEGS, "Barbell", "بار حديدي"),
        ExerciseDefinition("front_squat", "Front Squat", "سكوات أمامي", MuscleGroup.LEGS, "Barbell", "بار حديدي"),
        ExerciseDefinition("rdl", "Romanian Deadlift", "رفعة ميتة رومانية", MuscleGroup.LEGS, "Barbell", "بار حديدي"),
        ExerciseDefinition("lunges", "Walking Lunges", "طعن بالمشي", MuscleGroup.LEGS, "Dumbbells", "دمبل"),
        ExerciseDefinition("leg_press", "Leg Press", "ضغط أرجل", MuscleGroup.LEGS, "Machine", "جهاز"),
        ExerciseDefinition("calf_raise", "Standing Calf Raise", "رفع السمانة واقفاً", MuscleGroup.LEGS, "Machine", "جهاز"),
        // Shoulders
        ExerciseDefinition("ohp", "Overhead Barbell Press", "ضغط كتف بالبار", MuscleGroup.SHOULDERS, "Barbell", "بار حديدي"),
        ExerciseDefinition("lateral_raise", "Lateral Dumbbell Raise", "رفرفة جانبية بالدمبل", MuscleGroup.SHOULDERS, "Dumbbells", "دمبل"),
        ExerciseDefinition("face_pull", "Cable Face Pull", "سحب للوجه بالكابل", MuscleGroup.SHOULDERS, "Cable", "جهاز الكابل"),
        // Arms
        ExerciseDefinition("barbell_curl", "Barbell Bicep Curl", "بايسبس بالبار", MuscleGroup.ARMS, "Barbell", "بار حديدي"),
        ExerciseDefinition("tricep_pushdown", "Tricep Rope Pushdown", "ترايسبس بالحبل", MuscleGroup.ARMS, "Cable", "جهاز الكابل"),
        ExerciseDefinition("hammer_curl", "Hammer Curl", "كيرل مطرقة", MuscleGroup.ARMS, "Dumbbells", "دمبل"),
        // Core
        ExerciseDefinition("hanging_leg_raise", "Hanging Leg Raise", "رفع أرجل معلق", MuscleGroup.CORE, "Bodyweight", "وزن الجسم", true),
        ExerciseDefinition("plank", "Weighted Plank", "بلانك بوزن", MuscleGroup.CORE, "Bodyweight", "وزن الجسم", true),
        // Full Body / Hybrid
        ExerciseDefinition("kettlebell_swing", "Kettlebell Swing", "أرجحة الكيتل بل", MuscleGroup.FULL_BODY, "Kettlebell", "كيتل بل"),
        ExerciseDefinition("thruster", "Barbell Thruster", "ثراستر بالبار", MuscleGroup.FULL_BODY, "Barbell", "بار حديدي"),
        ExerciseDefinition("farmers_carry", "Farmer's Carry", "حمل المزارع", MuscleGroup.FULL_BODY, "Dumbbells", "دمبل")
    )

    fun findById(id: String): ExerciseDefinition? = exercises.find { it.id == id }

    val builtInRoutines: List<RoutineItemUi> = listOf(
        RoutineItemUi(
            id = -1L,
            nameEn = "Push Power",
            nameAr = "قوة الدفع",
            descriptionEn = "Chest, shoulders, and triceps compound strength builder.",
            descriptionAr = "تمارين مركبة لتقوية الصدر والأكتاف والترايسبس.",
            estimatedMinutes = 55,
            exercises = listOfNotNull(
                findById("bench_press"),
                findById("ohp"),
                findById("incline_db_press"),
                findById("lateral_raise"),
                findById("tricep_pushdown")
            ),
            isCustom = false
        ),
        RoutineItemUi(
            id = -2L,
            nameEn = "Pull Hypertrophy",
            nameAr = "ضخامة السحب",
            descriptionEn = "Heavy posterior chain, back width, and arm density.",
            descriptionAr = "تقوية الظهر والرفعة الميتة وعضلات البايسبس.",
            estimatedMinutes = 55,
            exercises = listOfNotNull(
                findById("deadlift"),
                findById("pull_ups"),
                findById("barbell_row"),
                findById("face_pull"),
                findById("barbell_curl")
            ),
            isCustom = false
        ),
        RoutineItemUi(
            id = -3L,
            nameEn = "Legs & Core Engine",
            nameAr = "الأرجل والجذع",
            descriptionEn = "Explosive lower-body power built to fuel faster runs.",
            descriptionAr = "قوة الجزء السفلي والجذع لدعم السرعة والتحمل.",
            estimatedMinutes = 60,
            exercises = listOfNotNull(
                findById("back_squat"),
                findById("rdl"),
                findById("lunges"),
                findById("calf_raise"),
                findById("hanging_leg_raise")
            ),
            isCustom = false
        ),
        RoutineItemUi(
            id = -4L,
            nameEn = "Hybrid Athlete Circuit",
            nameAr = "دائرة الرياضي الهجين",
            descriptionEn = "Conditioning meets barbell strength for endurance athletes.",
            descriptionAr = "مزيج مثالي بين القوة والتحمل الهوائي.",
            estimatedMinutes = 40,
            exercises = listOfNotNull(
                findById("kettlebell_swing"),
                findById("thruster"),
                findById("pull_ups"),
                findById("farmers_carry"),
                findById("plank")
            ),
            isCustom = false
        )
    )

    fun serializeRoute(points: List<TrackPoint>): String {
        if (points.isEmpty()) return ""
        return points.joinToString(";") { p ->
            "${p.lat},${p.lon},${p.altitudeMeters},${p.timestampMs}"
        }
    }

    fun deserializeRoute(raw: String): List<TrackPoint> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { token ->
            val parts = token.split(",")
            if (parts.size < 2) return@mapNotNull null
            val lat = parts[0].toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
            val lon = parts[1].toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
            val alt = parts.getOrNull(2)?.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
            val ts = parts.getOrNull(3)?.toLongOrNull() ?: 0L
            TrackPoint(lat, lon, alt, ts)
        }
    }
}
