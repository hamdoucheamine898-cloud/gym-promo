package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExerciseCatalog
import com.example.data.local.ActivityEntity
import com.example.data.local.ActivityWithSets
import com.example.data.model.AppLanguage
import com.example.data.model.MuscleGroup
import com.example.data.model.SportType
import com.example.data.model.UserPreferences
import com.example.ui.AthlonViewModel
import com.example.ui.components.MuscleVolumeBreakdownBar
import com.example.ui.components.RouteMapCanvas
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SportBadgeIcon
import com.example.ui.components.TabularStatItem
import com.example.ui.components.WeeklyProgressRing
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.AthlonFormatters

@Composable
fun FeedScreen(
    activities: List<ActivityWithSets>,
    preferences: UserPreferences,
    selectedFilter: SportType?,
    onSelectFilter: (SportType?) -> Unit,
    onActivityClick: (Long) -> Unit,
    onToggleKudos: (ActivityEntity) -> Unit,
    onStartRecordClick: () -> Unit,
    onLoadSampleWeek: () -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAthlonStrings.current
    val weeklyStats = remember(activities) { AthlonViewModel.computeWeeklyStats(activities) }
    val filteredActivities = remember(activities, selectedFilter) {
        if (selectedFilter == null) activities
        else activities.filter { it.activity.sportTypeId == selectedFilter.id }
    }

    val goalDistMeters = preferences.weeklyDistanceGoalKm * 1000.0
    val goalProgress = if (goalDistMeters > 0.0) {
        (weeklyStats.weeklyDistanceMeters / goalDistMeters).toFloat().coerceIn(0f, 1f)
    } else 0f

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar with instant EN/AR toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFF0F141A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.athlon_icon_fg),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Column {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.welcomeBack,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Instant Bilingual Toggle Pill (min 48dp height touch target)
                    Surface(
                        onClick = {
                            val next = if (preferences.language == AppLanguage.EN) AppLanguage.AR else AppLanguage.EN
                            onToggleLanguage(next)
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("language_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = strings.languageSetting,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (preferences.language == AppLanguage.EN) "العربية" else "EN",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Atmospheric Hero Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            Color.Black.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (weeklyStats.streakDays > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = BlazeOrange.copy(alpha = 0.92f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = strings.streakLabel,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            val unit = if (weeklyStats.streakDays == 1) strings.dayUnit else strings.daysUnit
                                            Text(
                                                text = "${weeklyStats.streakDays} $unit ${strings.streakLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                Text(
                                    text = preferences.athleteName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preferences.athleteBio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onStartRecordClick,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_start_workout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.quickRecord, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Weekly Goal & Hybrid Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        WeeklyProgressRing(
                            progress = goalProgress,
                            label = strings.ofGoalLabel,
                            valueText = "${(goalProgress * 100).toInt()}%",
                            size = 86.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.weeklyGoalTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = AthlonFormatters.formatDistanceShort(
                                        goalDistMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TabularStatItem(
                                    label = strings.distanceLabel,
                                    value = AthlonFormatters.formatDistanceShort(
                                        weeklyStats.weeklyDistanceMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    )
                                )
                                TabularStatItem(
                                    label = strings.timeLabel,
                                    value = AthlonFormatters.formatDurationCompact(
                                        weeklyStats.weeklyDurationSeconds,
                                        strings.isArabic
                                    )
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TabularStatItem(
                                    label = strings.volumeLabel,
                                    value = AthlonFormatters.formatVolume(
                                        weeklyStats.weeklyVolumeKg,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    )
                                )
                                TabularStatItem(
                                    label = strings.sessionsLabel,
                                    value = "${weeklyStats.weeklySessionsCount}/${preferences.weeklyWorkoutsGoal}"
                                )
                            }
                        }
                    }
                }
            }

            // Sport Filter Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeaderRow(title = strings.recentActivities)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text(strings.allFilter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_chip_all")
                        )
                        SportType.entries.forEach { sport ->
                            FilterChip(
                                selected = selectedFilter == sport,
                                onClick = {
                                    onSelectFilter(if (selectedFilter == sport) null else sport)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = sport.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(sport.label(strings.isArabic)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier.testTag("filter_chip_${sport.id}")
                            )
                        }
                    }
                }
            }

            if (filteredActivities.isEmpty()) {
                item {
                    EmptyFeedCard(
                        hasAnyActivities = activities.isNotEmpty(),
                        onStartRecordClick = onStartRecordClick,
                        onLoadSampleWeek = onLoadSampleWeek,
                        onResetFilter = { onSelectFilter(null) }
                    )
                }
            } else {
                items(
                    items = filteredActivities,
                    key = { it.activity.id }
                ) { item ->
                    ActivityFeedCard(
                        item = item,
                        preferences = preferences,
                        onClick = { onActivityClick(item.activity.id) },
                        onToggleKudos = { onToggleKudos(item.activity) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFeedCard(
    hasAnyActivities: Boolean,
    onStartRecordClick: () -> Unit,
    onLoadSampleWeek: () -> Unit,
    onResetFilter: () -> Unit
) {
    val strings = LocalAthlonStrings.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_track),
                contentDescription = stringResource(R.string.cd_empty_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = strings.emptyFeedTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = strings.emptyFeedBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = if (hasAnyActivities) onResetFilter else onStartRecordClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("empty_primary_cta")
                ) {
                    Text(if (hasAnyActivities) strings.allFilter else strings.startWorkoutCta)
                }
                if (!hasAnyActivities) {
                    OutlinedButton(
                        onClick = onLoadSampleWeek,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("load_sample_week_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            strings.loadSampleWeekCta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityFeedCard(
    item: ActivityWithSets,
    preferences: UserPreferences,
    onClick: () -> Unit,
    onToggleKudos: () -> Unit
) {
    val strings = LocalAthlonStrings.current
    val activity = item.activity
    val sport = remember(activity.sportTypeId) { SportType.fromId(activity.sportTypeId) }
    val sportAccent = AthlonFormatters.sportColor(sport)
    val routePoints = remember(activity.routeSerialized) {
        ExerciseCatalog.deserializeRoute(activity.routeSerialized)
    }
    val muscleMap = remember(item.sets) {
        item.sets
            .groupBy { MuscleGroup.fromId(it.muscleGroupId) }
            .mapValues { (_, list) -> list.sumOf { (it.weightKg.coerceAtLeast(1.0)) * it.reps } }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onClick)
            .testTag("activity_card_${activity.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SportBadgeIcon(sportType = sport, size = 42.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (activity.hasPersonalRecord) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AmberGold.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = strings.prBadge,
                                        tint = AmberGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = strings.prBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (activity.isSample) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = strings.sampleBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${sport.label(strings.isArabic)} • ${AthlonFormatters.formatRelativeDate(activity.startTimeMs, strings)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (sport.isStrength) {
                    TabularStatItem(
                        label = strings.volumeLabel,
                        value = AthlonFormatters.formatVolume(
                            activity.totalVolumeKg,
                            preferences.unitSystem,
                            strings.isArabic
                        ),
                        valueColor = sportAccent
                    )
                    TabularStatItem(
                        label = strings.setsLabel,
                        value = activity.totalSets.toString()
                    )
                    TabularStatItem(
                        label = strings.timeLabel,
                        value = AthlonFormatters.formatDurationCompact(
                            activity.durationSeconds,
                            strings.isArabic
                        )
                    )
                } else if (sport.isDistanceBased) {
                    TabularStatItem(
                        label = strings.distanceLabel,
                        value = AthlonFormatters.formatDistance(
                            activity.distanceMeters,
                            preferences.unitSystem,
                            strings.isArabic
                        ),
                        valueColor = sportAccent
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
                        label = strings.timeLabel,
                        value = AthlonFormatters.formatDurationCompact(
                            activity.durationSeconds,
                            strings.isArabic
                        )
                    )
                } else {
                    TabularStatItem(
                        label = strings.timeLabel,
                        value = AthlonFormatters.formatDurationCompact(
                            activity.durationSeconds,
                            strings.isArabic
                        ),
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
            }

            // Route Trace or Muscle Split
            if (routePoints.size >= 2) {
                RouteMapCanvas(
                    points = routePoints,
                    accentColor = sportAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                )
            } else if (muscleMap.isNotEmpty()) {
                MuscleVolumeBreakdownBar(
                    volumeByMuscle = muscleMap,
                    isArabic = strings.isArabic
                )
            }

            if (activity.notes.isNotBlank()) {
                Text(
                    text = activity.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleKudos,
                        modifier = Modifier.testTag("kudos_button_${activity.id}")
                    ) {
                        Icon(
                            imageVector = if (activity.isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = strings.kudosLabel,
                            tint = if (activity.isLiked) BlazeOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "${activity.kudosCount} ${strings.kudosLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (activity.isLiked) BlazeOrange else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${activity.calories} ${strings.caloriesLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
