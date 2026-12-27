package com.example.ui.util

import androidx.compose.ui.graphics.Color
import com.example.data.model.SportType
import com.example.data.model.UnitSystem
import com.example.ui.i18n.AthlonStrings
import com.example.ui.theme.SportHiitColor
import com.example.ui.theme.SportRideColor
import com.example.ui.theme.SportRunColor
import com.example.ui.theme.SportStrengthColor
import com.example.ui.theme.SportSwimColor
import com.example.ui.theme.SportWalkColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object AthlonFormatters {
    private const val KM_TO_MI = 0.621371
    private const val KG_TO_LB = 2.20462
    private const val M_TO_FT = 3.28084

    fun distanceValue(meters: Double, unitSystem: UnitSystem): Double {
        val km = meters / 1000.0
        return if (unitSystem.isMetric) km else km * KM_TO_MI
    }

    fun distanceUnit(unitSystem: UnitSystem, isArabic: Boolean): String = when {
        unitSystem.isMetric && isArabic -> "كم"
        unitSystem.isMetric -> "km"
        isArabic -> "ميل"
        else -> "mi"
    }

    fun formatDistance(meters: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        val value = distanceValue(meters, unitSystem)
        return String.format(Locale.US, "%.2f %s", value, distanceUnit(unitSystem, isArabic))
    }

    fun formatDistanceShort(meters: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        val value = distanceValue(meters, unitSystem)
        return String.format(Locale.US, "%.1f %s", value, distanceUnit(unitSystem, isArabic))
    }

    fun weightValue(kg: Double, unitSystem: UnitSystem): Double =
        if (unitSystem.isMetric) kg else kg * KG_TO_LB

    fun weightToKg(displayWeight: Double, unitSystem: UnitSystem): Double =
        if (unitSystem.isMetric) displayWeight else displayWeight / KG_TO_LB

    fun weightUnit(unitSystem: UnitSystem, isArabic: Boolean): String = when {
        unitSystem.isMetric && isArabic -> "كجم"
        unitSystem.isMetric -> "kg"
        isArabic -> "رطل"
        else -> "lb"
    }

    fun formatVolume(volumeKg: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        val v = weightValue(volumeKg, unitSystem)
        val formatted = if (v >= 1000.0) {
            String.format(Locale.US, "%,.0f", v)
        } else {
            String.format(Locale.US, "%.0f", v)
        }
        return "$formatted ${weightUnit(unitSystem, isArabic)}"
    }

    fun formatWeight(weightKg: Double, unitSystem: UnitSystem): String {
        val v = weightValue(weightKg, unitSystem)
        return if (v % 1.0 == 0.0) {
            v.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", v)
        }
    }

    fun formatElevation(meters: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        val value = if (unitSystem.isMetric) meters else meters * M_TO_FT
        val unit = when {
            unitSystem.isMetric && isArabic -> "م"
            unitSystem.isMetric -> "m"
            isArabic -> "قدم"
            else -> "ft"
        }
        return "${value.roundToInt()} $unit"
    }

    fun formatDurationTimer(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) {
            String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%02d:%02d", m, s)
        }
    }

    fun formatDurationCompact(seconds: Long, isArabic: Boolean): String {
        val safe = seconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        return if (h > 0) {
            if (isArabic) "${h}س ${m}د" else "${h}h ${m}m"
        } else {
            val shown = maxOf(m, if (safe > 0) 1L else 0L)
            if (isArabic) "${shown}د" else "${shown}m"
        }
    }

    fun formatPace(durationSeconds: Long, distanceMeters: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        val dist = distanceValue(distanceMeters, unitSystem)
        if (dist < 0.05 || durationSeconds <= 0L) return "--:--"
        val secPerUnit = (durationSeconds / dist).roundToInt()
        val m = secPerUnit / 60
        val s = secPerUnit % 60
        val unit = if (unitSystem.isMetric) {
            if (isArabic) "/كم" else "/km"
        } else {
            if (isArabic) "/ميل" else "/mi"
        }
        return String.format(Locale.US, "%d:%02d%s", m, s, unit)
    }

    fun formatSpeed(durationSeconds: Long, distanceMeters: Double, unitSystem: UnitSystem, isArabic: Boolean): String {
        if (durationSeconds <= 0L || distanceMeters < 50.0) return "--"
        val dist = distanceValue(distanceMeters, unitSystem)
        val hours = durationSeconds / 3600.0
        val speed = dist / hours
        val unit = when {
            unitSystem.isMetric && isArabic -> "كم/س"
            unitSystem.isMetric -> "km/h"
            isArabic -> "ميل/س"
            else -> "mph"
        }
        return String.format(Locale.US, "%.1f %s", speed, unit)
    }

    fun formatRelativeDate(timeMs: Long, strings: AthlonStrings): String {
        val now = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val target = Calendar.getInstance().apply { timeInMillis = timeMs }
        val isToday = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        val isYesterday = yesterday.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        val locale = if (strings.isArabic) Locale("ar") else Locale.ENGLISH
        val timeFmt = SimpleDateFormat("h:mm a", locale).format(Date(timeMs))
        return when {
            isToday -> "${strings.todayLabel} • $timeFmt"
            isYesterday -> "${strings.yesterdayLabel} • $timeFmt"
            else -> SimpleDateFormat("MMM d • h:mm a", locale).format(Date(timeMs))
        }
    }

    fun sportColor(sportType: SportType): Color = when (sportType) {
        SportType.STRENGTH -> SportStrengthColor
        SportType.RUN, SportType.TRAIL_RUN -> SportRunColor
        SportType.RIDE -> SportRideColor
        SportType.SWIM, SportType.ROW -> SportSwimColor
        SportType.WALK, SportType.HIKE -> SportWalkColor
        SportType.HIIT -> SportHiitColor
    }
}
