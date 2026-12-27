package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ExerciseCatalog
import com.example.data.model.ActiveExerciseDraft
import com.example.data.model.ExerciseDefinition
import com.example.data.model.SportType
import com.example.data.model.UserPreferences
import com.example.ui.ActiveSessionState
import com.example.ui.GpsStatus
import com.example.ui.RecordMode
import com.example.ui.components.RouteMapCanvas
import com.example.ui.components.TabularStatItem
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.theme.AlpineTeal
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SportStrengthColor
import com.example.ui.util.AthlonFormatters
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RecordScreen(
    session: ActiveSessionState,
    preferences: UserPreferences,
    showSaveDialog: Boolean,
    onSetMode: (RecordMode) -> Unit,
    onSelectSport: (SportType) -> Unit,
    onStart: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: (Boolean) -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onRecordLap: () -> Unit,
    onOpenSave: () -> Unit,
    onDismissSave: () -> Unit,
    onDiscard: () -> Unit,
    onSaveSession: (title: String, manualDistanceMeters: Double?, rpe: Int, notes: String, toast: String) -> Unit,
    onAddExercise: (ExerciseDefinition) -> Unit,
    onRemoveExercise: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onUpdateSet: (exerciseId: String, setId: Long, weightKg: Double, reps: Int) -> Unit,
    onToggleSetComplete: (exerciseId: String, setId: Long) -> Unit,
    onDeleteSet: (exerciseId: String, setId: Long) -> Unit,
    onSkipRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAthlonStrings.current
    val context = LocalContext.current
    var showExercisePicker by remember { mutableStateOf(false) }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onPermissionResult(granted)
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            onDismiss = { showExercisePicker = false },
            onSelect = { ex ->
                onAddExercise(ex)
                showExercisePicker = false
            }
        )
    }

    if (showSaveDialog) {
        SaveActivityDialog(
            session = session,
            preferences = preferences,
            onDismiss = onDismissSave,
            onDiscard = onDiscard,
            onConfirmSave = { title, distMeters, rpe, notes ->
                onSaveSession(title, distMeters, rpe, notes, strings.savedSuccess)
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recordTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (session.mode == RecordMode.OUTDOOR_GPS) {
                        GpsStatusPill(status = session.gpsStatus, pointsCount = session.trackPoints.size)
                    }
                }
            }

            // Mode switcher (disabled while actively running)
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = session.mode == RecordMode.OUTDOOR_GPS,
                        onClick = { onSetMode(RecordMode.OUTDOOR_GPS) },
                        enabled = !session.isRunning,
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("mode_outdoor_button")
                    ) {
                        Text(strings.modeOutdoor)
                    }
                    SegmentedButton(
                        selected = session.mode == RecordMode.STRENGTH,
                        onClick = { onSetMode(RecordMode.STRENGTH) },
                        enabled = !session.isRunning,
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("mode_strength_button")
                    ) {
                        Text(strings.modeStrength)
                    }
                }
            }

            // Chronometer Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = strings.liveDuration,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AthlonFormatters.formatDurationTimer(session.elapsedSeconds),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (session.isRunning && !session.isPaused) {
                                if (session.mode == RecordMode.STRENGTH) SportStrengthColor else BlazeOrange
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )

                        if (session.mode == RecordMode.OUTDOOR_GPS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TabularStatItem(
                                    label = strings.liveDistance,
                                    value = AthlonFormatters.formatDistanceShort(
                                        session.distanceMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    )
                                )
                                TabularStatItem(
                                    label = if (session.selectedSport == SportType.RIDE) strings.avgSpeedLabel else strings.livePace,
                                    value = if (session.selectedSport == SportType.RIDE) {
                                        AthlonFormatters.formatSpeed(
                                            session.elapsedSeconds,
                                            session.distanceMeters,
                                            preferences.unitSystem,
                                            strings.isArabic
                                        )
                                    } else {
                                        AthlonFormatters.formatPace(
                                            session.elapsedSeconds,
                                            session.distanceMeters,
                                            preferences.unitSystem,
                                            strings.isArabic
                                        )
                                    }
                                )
                                TabularStatItem(
                                    label = strings.liveElevation,
                                    value = AthlonFormatters.formatElevation(
                                        session.elevationGainMeters,
                                        preferences.unitSystem,
                                        strings.isArabic
                                    )
                                )
                            }
                        } else {
                            val totalSetsDone = session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
                            val totalVolKg = session.exercises.sumOf { ex ->
                                ex.sets.filter { it.isCompleted }.sumOf { it.weightKg * it.reps }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TabularStatItem(
                                    label = strings.volumeLabel,
                                    value = AthlonFormatters.formatVolume(totalVolKg, preferences.unitSystem, strings.isArabic)
                                )
                                TabularStatItem(
                                    label = strings.activeSetsLabel,
                                    value = totalSetsDone.toString()
                                )
                                TabularStatItem(
                                    label = strings.exercisesCount,
                                    value = session.exercises.size.toString()
                                )
                            }
                        }

                        // Primary Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!session.isRunning) {
                                Button(
                                    onClick = { onStart(hasLocationPermission()) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("record_start_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.startLabel, style = MaterialTheme.typography.titleMedium)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        if (session.isPaused) onResume(hasLocationPermission())
                                        else onPause()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("record_pause_resume_button")
                                ) {
                                    Icon(
                                        imageVector = if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (session.isPaused) strings.resumeLabel else strings.pauseLabel)
                                }
                                if (session.mode == RecordMode.OUTDOOR_GPS) {
                                    IconButton(
                                        onClick = onRecordLap,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .testTag("record_lap_button")
                                    ) {
                                        Icon(Icons.Rounded.Flag, contentDescription = strings.lapLabel)
                                    }
                                }
                                Button(
                                    onClick = onOpenSave,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AlpineTeal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("record_finish_button")
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.finishLabel)
                                }
                            }
                        }
                    }
                }
            }

            // Outdoor GPS Specific Content
            if (session.mode == RecordMode.OUTDOOR_GPS) {
                item {
                    val outdoorSports = remember { SportType.entries.filterNot { it.isStrength } }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        outdoorSports.forEach { sport ->
                            FilterChip(
                                selected = session.selectedSport == sport,
                                onClick = { if (!session.isRunning) onSelectSport(sport) },
                                leadingIcon = {
                                    Icon(sport.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(sport.label(strings.isArabic)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AthlonFormatters.sportColor(sport),
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }
                }

                if (session.gpsStatus == GpsStatus.PERMISSION_NEEDED || !hasLocationPermission()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.GpsOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = strings.gpsDeniedHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("enable_gps_button")
                                ) {
                                    Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.enableGps)
                                }
                            }
                        }
                    }
                }

                item {
                    RouteMapCanvas(
                        points = session.trackPoints,
                        accentColor = AthlonFormatters.sportColor(session.selectedSport),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }

                if (session.laps.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(strings.lapRecorded, style = MaterialTheme.typography.titleSmall)
                                session.laps.forEachIndexed { idx, lapSec ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${strings.lapLabel} ${idx + 1}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            AthlonFormatters.formatDurationTimer(lapSec),
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Rest Timer Banner
                item {
                    AnimatedVisibility(visible = session.restSecondsRemaining > 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SportStrengthColor.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = SportStrengthColor)
                                    Text(
                                        text = "${strings.restTimer}: ${AthlonFormatters.formatDurationTimer(session.restSecondsRemaining.toLong())}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = SportStrengthColor
                                    )
                                }
                                TextButton(onClick = onSkipRest) {
                                    Text(strings.dismiss)
                                }
                            }
                        }
                    }
                }

                // Strength Exercises
                if (session.exercises.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.noExercisesSelected,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(session.exercises, key = { it.exercise.id }) { draft ->
                    ActiveExerciseCard(
                        draft = draft,
                        preferences = preferences,
                        onRemoveExercise = { onRemoveExercise(draft.exercise.id) },
                        onAddSet = { onAddSet(draft.exercise.id) },
                        onUpdateSet = { setId, weightKg, reps ->
                            onUpdateSet(draft.exercise.id, setId, weightKg, reps)
                        },
                        onToggleSetComplete = { setId -> onToggleSetComplete(draft.exercise.id, setId) },
                        onDeleteSet = { setId -> onDeleteSet(draft.exercise.id, setId) }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showExercisePicker = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("add_exercise_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addExercise)
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsStatusPill(status: GpsStatus, pointsCount: Int) {
    val strings = LocalAthlonStrings.current
    val (color, label) = when (status) {
        GpsStatus.LOCKED -> AlpineTeal to "${strings.gpsReady} ($pointsCount)"
        GpsStatus.SEARCHING -> BlazeOrange to strings.gpsSearching
        GpsStatus.PERMISSION_NEEDED -> MaterialTheme.colorScheme.onSurfaceVariant to strings.gpsPointsLabel
        GpsStatus.UNAVAILABLE -> MaterialTheme.colorScheme.error to strings.gpsPointsLabel
        GpsStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant to "GPS"
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (status == GpsStatus.LOCKED) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    draft: ActiveExerciseDraft,
    preferences: UserPreferences,
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit,
    onUpdateSet: (setId: Long, weightKg: Double, reps: Int) -> Unit,
    onToggleSetComplete: (setId: Long) -> Unit,
    onDeleteSet: (setId: Long) -> Unit
) {
    val strings = LocalAthlonStrings.current
    val weightUnit = AthlonFormatters.weightUnit(preferences.unitSystem, strings.isArabic)
    val step = if (preferences.unitSystem.isMetric) 2.5 else 5.0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = draft.exercise.name(strings.isArabic),
                        style = MaterialTheme.typography.titleMedium,
                        color = SportStrengthColor
                    )
                    Text(
                        text = draft.exercise.muscleGroup.label(strings.isArabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRemoveExercise) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            draft.sets.forEachIndexed { idx, set ->
                val bgColor = if (set.isCompleted) AlpineTeal.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                        modifier = Modifier.width(22.dp),
                        textAlign = TextAlign.Center
                    )

                    // Weight Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        IconButton(
                            onClick = {
                                val nextDisplay = (AthlonFormatters.weightValue(set.weightKg, preferences.unitSystem) - step).coerceAtLeast(0.0)
                                onUpdateSet(set.id, AthlonFormatters.weightToKg(nextDisplay, preferences.unitSystem), set.reps)
                            }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "-", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${AthlonFormatters.formatWeight(set.weightKg, preferences.unitSystem)}$weightUnit",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = {
                                val nextDisplay = AthlonFormatters.weightValue(set.weightKg, preferences.unitSystem) + step
                                onUpdateSet(set.id, AthlonFormatters.weightToKg(nextDisplay, preferences.unitSystem), set.reps)
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "+", modifier = Modifier.size(16.dp))
                        }
                    }

                    // Reps Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = { onUpdateSet(set.id, set.weightKg, (set.reps - 1).coerceAtLeast(1)) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "-", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${set.reps}r",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            maxLines = 1,
                            modifier = Modifier.widthIn(min = 32.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = { onUpdateSet(set.id, set.weightKg, set.reps + 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "+", modifier = Modifier.size(16.dp))
                        }
                    }

                    IconButton(onClick = { onToggleSetComplete(set.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = strings.save,
                            tint = if (set.isCompleted) AlpineTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (draft.sets.size > 1) {
                        IconButton(onClick = { onDeleteSet(set.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            TextButton(onClick = onAddSet, modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.addSet)
            }
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    onDismiss: () -> Unit,
    onSelect: (ExerciseDefinition) -> Unit
) {
    val strings = LocalAthlonStrings.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        ExerciseCatalog.exercises.filter {
            query.isBlank() || it.nameEn.contains(query, true) || it.nameAr.contains(query, true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addExercise) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchExercises) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(ex) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name(strings.isArabic), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(ex.muscleGroup.label(strings.isArabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun SaveActivityDialog(
    session: ActiveSessionState,
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
    onConfirmSave: (title: String, manualDistanceMeters: Double?, rpe: Int, notes: String) -> Unit
) {
    val strings = LocalAthlonStrings.current
    var title by remember {
        mutableStateOf(
            session.sessionTitle.ifBlank { session.selectedSport.label(strings.isArabic) }
        )
    }
    val initialDistDisplay = if (session.distanceMeters > 0.0) {
        String.format(Locale.US, "%.2f", AthlonFormatters.distanceValue(session.distanceMeters, preferences.unitSystem))
    } else ""
    var distanceInput by remember { mutableStateOf(initialDistDisplay) }
    var rpe by remember { mutableFloatStateOf(7f) }
    var notes by remember { mutableStateOf("") }

    val rpeLabel = when (rpe.roundToInt()) {
        in 1..3 -> strings.rpeEasy
        in 4..6 -> strings.rpeModerate
        in 7..8 -> strings.rpeHard
        else -> strings.rpeMax
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.saveActivityTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.workoutTitleHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (session.selectedSport.isDistanceBased) {
                    val unit = AthlonFormatters.distanceUnit(preferences.unitSystem, strings.isArabic)
                    OutlinedTextField(
                        value = distanceInput,
                        onValueChange = { distanceInput = it },
                        label = { Text("${strings.manualDistanceHint} ($unit)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.rpeLabel, style = MaterialTheme.typography.labelLarge)
                        Text("${rpe.roundToInt()}/10 • $rpeLabel", style = MaterialTheme.typography.labelMedium, color = BlazeOrange)
                    }
                    Slider(
                        value = rpe,
                        onValueChange = { rpe = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.notesHint) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = distanceInput.trim().replace(",", ".").replace("\u066B", ".")
                        .toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
                    val distMeters = parsed?.let {
                        if (preferences.unitSystem.isMetric) it * 1000.0 else it * 1609.344
                    }
                    onConfirmSave(title, distMeters, rpe.roundToInt(), notes)
                },
                modifier = Modifier.testTag("confirm_save_workout_button")
            ) {
                Text(strings.saveWorkout)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDiscard) {
                    Text(strings.discardLabel, color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel)
                }
            }
        }
    )
}
