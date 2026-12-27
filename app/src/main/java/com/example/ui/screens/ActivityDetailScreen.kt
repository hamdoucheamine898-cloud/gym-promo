package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AthlonRepository
import com.example.data.ExerciseCatalog
import com.example.data.local.ActivityWithSets
import com.example.data.model.MuscleGroup
import com.example.data.model.SportType
import com.example.data.model.UserPreferences
import com.example.ui.components.MuscleVolumeBreakdownBar
import com.example.ui.components.RouteMapCanvas
import com.example.ui.components.SportBadgeIcon
import com.example.ui.components.TabularStatItem
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.AthlonFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailScreen(
    item: ActivityWithSets,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAthlonStrings.current
    val context = LocalContext.current
    val activity = item.activity
    val sport = remember(activity.sportTypeId) { SportType.fromId(activity.sportTypeId) }
    val sportAccent = AthlonFormatters.sportColor(sport)
    val routePoints = remember(activity.routeSerialized) {
        ExerciseCatalog.deserializeRoute(activity.routeSerialized)
    }
    val groupedSets = remember(item.sets) {
        item.sets.groupBy { it.exerciseId }
    }
    val muscleMap = remember(item.sets) {
        item.sets
            .groupBy { MuscleGroup.fromId(it.muscleGroupId) }
            .mapValues { (_, list) -> list.sumOf { (it.weightKg.coerceAtLeast(1.0)) * it.reps } }
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text(strings.deleteConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(activity.id)
                    },
                    modifier = Modifier.testTag("confirm_delete_activity_button")
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.activityDetailTitle, style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backLabel
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        val summary = buildString {
                            appendLine("${activity.title} (${sport.label(strings.isArabic)})")
                            if (sport.isDistanceBased) {
                                appendLine("${strings.distanceLabel}: ${AthlonFormatters.formatDistance(activity.distanceMeters, preferences.unitSystem, strings.isArabic)}")
                                if (sport == SportType.RIDE) {
                                    appendLine("${strings.avgSpeedLabel}: ${AthlonFormatters.formatSpeed(activity.durationSeconds, activity.distanceMeters, preferences.unitSystem, strings.isArabic)}")
                                } else {
                                    appendLine("${strings.paceLabel}: ${AthlonFormatters.formatPace(activity.durationSeconds, activity.distanceMeters, preferences.unitSystem, strings.isArabic)}")
                                }
                            }
                            if (sport.isStrength) {
                                appendLine("${strings.volumeLabel}: ${AthlonFormatters.formatVolume(activity.totalVolumeKg, preferences.unitSystem, strings.isArabic)}")
                                appendLine("${strings.setsLabel}: ${activity.totalSets}")
                            }
                            appendLine("${strings.timeLabel}: ${AthlonFormatters.formatDurationTimer(activity.durationSeconds)}")
                            appendLine("${strings.caloriesLabel}: ${activity.calories}")
                            if (activity.notes.isNotBlank()) appendLine(activity.notes)
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, strings.shareSummary))
                        }
                    },
                    modifier = Modifier.testTag("detail_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = strings.shareSummary)
                }
                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = strings.deleteActivity,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SportBadgeIcon(sportType = sport, size = 48.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activity.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${sport.label(strings.isArabic)} • ${AthlonFormatters.formatRelativeDate(activity.startTimeMs, strings)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (activity.hasPersonalRecord) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AmberGold.copy(alpha = 0.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.EmojiEvents,
                                                contentDescription = strings.prBadge,
                                                tint = AmberGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                strings.prBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TabularStatItem(
                                    label = strings.timeLabel,
                                    value = AthlonFormatters.formatDurationTimer(activity.durationSeconds),
                                    valueColor = sportAccent
                                )
                                TabularStatItem(
                                    label = strings.caloriesLabel,
                                    value = "${activity.calories}"
                                )
                                TabularStatItem(
                                    label = strings.effortLabel,
                                    value = "${activity.rpe}/10"
                                )
                            }

                            if (sport.isDistanceBased) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TabularStatItem(
                                        label = strings.distanceLabel,
                                        value = AthlonFormatters.formatDistance(
                                            activity.distanceMeters,
                                            preferences.unitSystem,
                                            strings.isArabic
                                        )
                                    )
                                    TabularStatItem(
                                        label = if (sport == SportType.RIDE) strings.avgSpeedLabel else strings.paceLabel,
                                        value = if (sport == SportType.RIDE) {
                                            AthlonFormatters.formatSpeed(
                                                activity.durationSeconds,
                                                activity.distanceMeters,
                                                preferences.unitSystem,
                                                strings.isArabic
                                            )
                                        } else {
                                            AthlonFormatters.formatPace(
                                                activity.durationSeconds,
                                                activity.distanceMeters,
                                                preferences.unitSystem,
                                                strings.isArabic
                                            )
                                        }
                                    )
                                    TabularStatItem(
                                        label = strings.elevLabel,
                                        value = AthlonFormatters.formatElevation(
                                            activity.elevationGainMeters,
                                            preferences.unitSystem,
                                            strings.isArabic
                                        )
                                    )
                                }
                            } else if (sport.isStrength) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TabularStatItem(
                                        label = strings.volumeLabel,
                                        value = AthlonFormatters.formatVolume(
                                            activity.totalVolumeKg,
                                            preferences.unitSystem,
                                            strings.isArabic
                                        )
                                    )
                                    TabularStatItem(
                                        label = strings.setsLabel,
                                        value = "${activity.totalSets}"
                                    )
                                    TabularStatItem(
                                        label = strings.exercisesCount,
                                        value = "${groupedSets.size}"
                                    )
                                }
                            }
                        }
                    }
                }

                // Route map card for distance sports
                if (sport.isDistanceBased) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(strings.routeTrace, style = MaterialTheme.typography.titleMedium)
                                if (routePoints.size >= 2) {
                                    RouteMapCanvas(
                                        points = routePoints,
                                        accentColor = sportAccent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.noRouteData,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Muscle breakdown & sets log for strength
                if (muscleMap.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(strings.muscleBreakdown, style = MaterialTheme.typography.titleMedium)
                                MuscleVolumeBreakdownBar(
                                    volumeByMuscle = muscleMap,
                                    isArabic = strings.isArabic
                                )
                            }
                        }
                    }
                }

                groupedSets.forEach { (_, sets) ->
                    item {
                        val first = sets.first()
                        val bestSet = sets.maxByOrNull { AthlonRepository.estimateE1RM(it.weightKg, it.reps) }
                        val bestE1rm = bestSet?.let { AthlonRepository.estimateE1RM(it.weightKg, it.reps) } ?: 0.0
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (strings.isArabic) first.exerciseNameAr else first.exerciseNameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (bestE1rm > 0.0) {
                                        Text(
                                            text = "${strings.est1RmLabel}: ${AthlonFormatters.formatWeight(bestE1rm, preferences.unitSystem)} ${AthlonFormatters.weightUnit(preferences.unitSystem, strings.isArabic)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(strings.setHeader, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                                    Text(strings.weightHeader, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                    Text(strings.repsHeader, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.8f))
                                }
                                sets.forEachIndexed { idx, s ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            modifier = Modifier.weight(0.6f)
                                        )
                                        Text(
                                            text = "${AthlonFormatters.formatWeight(s.weightKg, preferences.unitSystem)} ${AthlonFormatters.weightUnit(preferences.unitSystem, strings.isArabic)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${s.reps}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            modifier = Modifier.weight(0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Effort / RPE & Notes card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.rpeLabel, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${activity.rpe} / 10",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = sportAccent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (activity.rpe / 10f).coerceIn(0f, 1f) },
                                color = sportAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            if (activity.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(strings.notesHeader, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(activity.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
