package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityWithSets
import com.example.data.model.SportType
import com.example.data.model.UserPreferences
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.theme.AlpineTeal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SportStrengthColor
import com.example.ui.util.AthlonFormatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private enum class ProgressRange { WEEK, MONTH, ALL }
private enum class OutputMetric { TIME, DISTANCE }

@Composable
fun ProgressScreen(
    activities: List<ActivityWithSets>,
    preferences: UserPreferences,
    modifier: Modifier = Modifier
) {
    val strings = LocalAthlonStrings.current
    var selectedRange by remember { mutableStateOf(ProgressRange.WEEK) }
    var selectedMetric by remember { mutableStateOf(OutputMetric.TIME) }

    val filtered = remember(activities, selectedRange) {
        val now = System.currentTimeMillis()
        when (selectedRange) {
            ProgressRange.WEEK -> activities.filter { it.activity.startTimeMs >= now - TimeUnit.DAYS.toMillis(7) }
            ProgressRange.MONTH -> activities.filter { it.activity.startTimeMs >= now - TimeUnit.DAYS.toMillis(30) }
            ProgressRange.ALL -> activities
        }
    }

    // Build 7 daily buckets for weekly chart
    val dailyBuckets = remember(activities, selectedMetric, strings.isArabic) {
        val locale = if (strings.isArabic) Locale("ar") else Locale.ENGLISH
        val labelFmt = SimpleDateFormat("EEE", locale)
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        (6 downTo 0).map { offset ->
            val dayStartCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val start = dayStartCal.timeInMillis
            val end = (dayStartCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
            val label = labelFmt.format(Date(start))
            val matching = activities.filter { it.activity.startTimeMs in start until end }
            val value = if (selectedMetric == OutputMetric.TIME) {
                matching.sumOf { it.activity.durationSeconds } / 60f
            } else {
                matching.sumOf { AthlonFormatters.distanceValue(it.activity.distanceMeters, preferences.unitSystem) }.toFloat()
            }
            label to value
        }
    }

    // Strength trend points
    val strengthTrend = remember(filtered) {
        filtered
            .filter { it.activity.totalVolumeKg > 0.0 }
            .sortedBy { it.activity.startTimeMs }
            .map { AthlonFormatters.weightValue(it.activity.totalVolumeKg, preferences.unitSystem).toFloat() }
    }

    // Sport Mix breakdown
    val sportMix = remember(filtered) {
        filtered
            .groupBy { SportType.fromId(it.activity.sportTypeId) }
            .mapValues { (_, list) -> list.size }
            .entries
            .sortedByDescending { it.value }
    }

    // Personal Records across ALL activities
    val bestRunPaceSecPerKm = remember(activities) {
        activities
            .filter { it.activity.sportTypeId == SportType.RUN.id && it.activity.distanceMeters >= 500.0 && it.activity.durationSeconds > 0 }
            .minByOrNull { it.activity.durationSeconds / (it.activity.distanceMeters / 1000.0) }
    }
    val longestActivity = remember(activities) {
        activities.filter { it.activity.distanceMeters > 0.0 }.maxByOrNull { it.activity.distanceMeters }
    }
    val topVolumeActivity = remember(activities) {
        activities.filter { it.activity.totalVolumeKg > 0.0 }.maxByOrNull { it.activity.totalVolumeKg }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = strings.progressTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val items = listOf(
                        ProgressRange.WEEK to strings.rangeWeek,
                        ProgressRange.MONTH to strings.rangeMonth,
                        ProgressRange.ALL to strings.rangeAll
                    )
                    items.forEachIndexed { idx, (range, label) ->
                        SegmentedButton(
                            selected = selectedRange == range,
                            onClick = { selectedRange = range },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = items.size)
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            // Weekly Output Bar Chart
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.weeklyOutput, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedMetric == OutputMetric.TIME,
                                    onClick = { selectedMetric = OutputMetric.TIME },
                                    label = { Text(strings.metricDuration) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlazeOrange,
                                        selectedLabelColor = Color.White
                                    )
                                )
                                FilterChip(
                                    selected = selectedMetric == OutputMetric.DISTANCE,
                                    onClick = { selectedMetric = OutputMetric.DISTANCE },
                                    label = { Text(strings.metricDistance) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlazeOrange,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        val maxVal = dailyBuckets.maxOfOrNull { it.second }?.coerceAtLeast(1f) ?: 1f
                        val barTrack = MaterialTheme.colorScheme.surfaceVariant
                        val primaryColor = BlazeOrange

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            val count = dailyBuckets.size
                            val slotW = size.width / count
                            val barW = slotW * 0.52f
                            dailyBuckets.forEachIndexed { idx, (_, v) ->
                                val x = slotW * idx + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = barTrack,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                                if (v > 0f) {
                                    val barH = ((v / maxVal) * size.height).coerceAtLeast(8.dp.toPx())
                                    drawRoundRect(
                                        color = primaryColor,
                                        topLeft = Offset(x, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            dailyBuckets.forEach { (label, _) ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Strength Volume Trend Chart
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(strings.strengthVolumeChart, style = MaterialTheme.typography.titleMedium)
                        if (strengthTrend.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.noChartData,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            ) {
                                val minV = strengthTrend.minOrNull() ?: 0f
                                val maxV = (strengthTrend.maxOrNull() ?: 1f).coerceAtLeast(minV + 10f)
                                val span = (maxV - minV).coerceAtLeast(1f)
                                val pad = 12.dp.toPx()
                                val usableW = size.width - pad * 2
                                val usableH = size.height - pad * 2

                                val pts = if (strengthTrend.size == 1) {
                                    listOf(
                                        Offset(pad, size.height / 2f),
                                        Offset(size.width - pad, size.height / 2f)
                                    )
                                } else {
                                    strengthTrend.mapIndexed { idx, v ->
                                        val x = pad + (idx.toFloat() / (strengthTrend.size - 1)) * usableW
                                        val y = pad + (1f - (v - minV) / span) * usableH
                                        Offset(x, y)
                                    }
                                }

                                val linePath = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                                }
                                val fillPath = Path().apply {
                                    addPath(linePath)
                                    lineTo(pts.last().x, size.height)
                                    lineTo(pts.first().x, size.height)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        listOf(SportStrengthColor.copy(alpha = 0.28f), Color.Transparent)
                                    )
                                )
                                drawPath(
                                    path = linePath,
                                    color = SportStrengthColor,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                pts.forEach { pt ->
                                    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = pt)
                                    drawCircle(color = SportStrengthColor, radius = 3.dp.toPx(), center = pt)
                                }
                            }
                        }
                    }
                }
            }

            // Sport Mix Donut Chart
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(strings.sportMixTitle, style = MaterialTheme.typography.titleMedium)
                        if (sportMix.isEmpty()) {
                            Text(
                                text = strings.noChartData,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                val total = sportMix.sumOf { it.value }.coerceAtLeast(1)
                                Canvas(modifier = Modifier.size(110.dp)) {
                                    val strokeW = 16.dp.toPx()
                                    val inset = strokeW / 2f
                                    var startAngle = -90f
                                    sportMix.forEach { (sport, count) ->
                                        val sweep = (count.toFloat() / total) * 360f
                                        drawArc(
                                            color = AthlonFormatters.sportColor(sport),
                                            startAngle = startAngle,
                                            sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = Size(size.width - strokeW, size.height - strokeW),
                                            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                        )
                                        startAngle += sweep
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    sportMix.forEach { (sport, count) ->
                                        val pct = ((count.toFloat() / total) * 100).toInt()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(AthlonFormatters.sportColor(sport))
                                                )
                                                Text(sport.label(strings.isArabic), style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text(
                                                "$count ($pct%)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Personal Records Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold)
                            Text(strings.personalRecords, style = MaterialTheme.typography.titleMedium)
                        }
                        if (bestRunPaceSecPerKm == null && longestActivity == null && topVolumeActivity == null) {
                            Text(
                                text = strings.noPrYet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            bestRunPaceSecPerKm?.let {
                                PrRow(
                                    label = strings.fastestPacePr,
                                    value = AthlonFormatters.formatPace(
                                        it.activity.durationSeconds,
                                        it.activity.distanceMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    ),
                                    accent = BlazeOrange
                                )
                            }
                            longestActivity?.let {
                                PrRow(
                                    label = strings.longestDistancePr,
                                    value = AthlonFormatters.formatDistance(
                                        it.activity.distanceMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    ),
                                    accent = AlpineTeal
                                )
                            }
                            topVolumeActivity?.let {
                                PrRow(
                                    label = strings.highestVolumePr,
                                    value = AthlonFormatters.formatVolume(
                                        it.activity.totalVolumeKg,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    ),
                                    accent = SportStrengthColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrRow(label: String, value: String, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.1f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}
