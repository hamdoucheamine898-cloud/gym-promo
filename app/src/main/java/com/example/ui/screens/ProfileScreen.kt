package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActivityWithSets
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TabularStatItem
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.theme.BlazeOrange
import com.example.ui.util.AthlonFormatters

@Composable
fun ProfileScreen(
    activities: List<ActivityWithSets>,
    preferences: UserPreferences,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetUnitSystem: (UnitSystem) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onUpdateProfile: (name: String, bio: String, distGoalKm: Double, sessionsGoal: Int) -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAthlonStrings.current
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val totalDistance = remember(activities) { activities.sumOf { it.activity.distanceMeters } }
    val totalDuration = remember(activities) { activities.sumOf { it.activity.durationSeconds } }
    val totalVolume = remember(activities) { activities.sumOf { it.activity.totalVolumeKg } }

    if (showEditDialog) {
        EditProfileDialog(
            preferences = preferences,
            onDismiss = { showEditDialog = false },
            onSave = { name, bio, goalKm, sessions ->
                onUpdateProfile(name, bio, goalKm, sessions)
                showEditDialog = false
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.clearAllData) },
            text = { Text(strings.clearAllConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    },
                    modifier = Modifier.testTag("confirm_clear_data_button")
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(strings.cancel) }
            }
        )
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
                    text = strings.profileTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Athlete Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_athlete_avatar),
                            contentDescription = stringResource(R.string.cd_athlete_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, BlazeOrange, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preferences.athleteName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = preferences.athleteBio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.editProfile)
                        }
                    }
                }
            }

            // Lifetime Stats
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(strings.lifetimeStats, style = MaterialTheme.typography.titleMedium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TabularStatItem(
                                label = strings.sessionsLabel,
                                value = "${activities.size}",
                                modifier = Modifier.weight(1f)
                            )
                            TabularStatItem(
                                label = strings.distanceLabel,
                                value = AthlonFormatters.formatDistanceShort(
                                    totalDistance,
                                    preferences.unitSystem,
                                    strings.isArabic
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TabularStatItem(
                                label = strings.volumeLabel,
                                value = AthlonFormatters.formatVolume(
                                    totalVolume,
                                    preferences.unitSystem,
                                    strings.isArabic
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            TabularStatItem(
                                label = strings.timeLabel,
                                value = AthlonFormatters.formatDurationCompact(totalDuration, strings.isArabic),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Preferences
            item { SectionHeaderRow(title = strings.settingsHeader) }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Language Toggle (EN LTR / AR RTL)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = BlazeOrange)
                                Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = preferences.language == AppLanguage.EN,
                                    onClick = { onSetLanguage(AppLanguage.EN) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    modifier = Modifier.testTag("settings_lang_en")
                                ) {
                                    Text(strings.languageEnglish)
                                }
                                SegmentedButton(
                                    selected = preferences.language == AppLanguage.AR,
                                    onClick = { onSetLanguage(AppLanguage.AR) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    modifier = Modifier.testTag("settings_lang_ar")
                                ) {
                                    Text(strings.languageArabic)
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Units Toggle
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Straighten, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text(strings.unitsSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = preferences.unitSystem == UnitSystem.METRIC,
                                    onClick = { onSetUnitSystem(UnitSystem.METRIC) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                                ) {
                                    Text(strings.unitsMetric)
                                }
                                SegmentedButton(
                                    selected = preferences.unitSystem == UnitSystem.IMPERIAL,
                                    onClick = { onSetUnitSystem(UnitSystem.IMPERIAL) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                                ) {
                                    Text(strings.unitsImperial)
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Appearance Toggle
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text(strings.appearanceSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val options = listOf(
                                    ThemeMode.SYSTEM to strings.themeSystem,
                                    ThemeMode.LIGHT to strings.themeLight,
                                    ThemeMode.DARK to strings.themeDark
                                )
                                options.forEachIndexed { idx, (mode, label) ->
                                    SegmentedButton(
                                        selected = preferences.themeMode == mode,
                                        onClick = { onSetThemeMode(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, options.size)
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Local Data Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("${strings.appName} — ${preferences.athleteName}")
                                appendLine("${strings.sessionsLabel}: ${activities.size}")
                                appendLine("${strings.distanceLabel}: ${AthlonFormatters.formatDistance(totalDistance, preferences.unitSystem, strings.isArabic)}")
                                appendLine("${strings.volumeLabel}: ${AthlonFormatters.formatVolume(totalVolume, preferences.unitSystem, strings.isArabic)}")
                                appendLine("${strings.timeLabel}: ${AthlonFormatters.formatDurationCompact(totalDuration, strings.isArabic)}")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, strings.exportData))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportData)
                    }
                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clear_data_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.clearAllData, color = MaterialTheme.colorScheme.error, maxLines = 1)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.localStorageNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onSave: (name: String, bio: String, distGoalKm: Double, sessionsGoal: Int) -> Unit
) {
    val strings = LocalAthlonStrings.current
    var name by remember { mutableStateOf(preferences.athleteName) }
    var bio by remember { mutableStateOf(preferences.athleteBio) }
    var distGoal by remember { mutableStateOf(preferences.weeklyDistanceGoalKm.toInt().toString()) }
    var sessionsGoal by remember { mutableStateOf(preferences.weeklyWorkoutsGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfile) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.athleteNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(strings.athleteBioLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = distGoal,
                    onValueChange = { distGoal = it },
                    label = { Text("${strings.weeklyDistGoalLabel} (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sessionsGoal,
                    onValueChange = { sessionsGoal = it },
                    label = { Text(strings.weeklySessionsGoalLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val goal = distGoal.trim().replace(",", ".").replace("\u066B", ".")
                        .toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
                        ?: preferences.weeklyDistanceGoalKm
                    val sess = sessionsGoal.trim().toIntOrNull()?.takeIf { it > 0 }
                        ?: preferences.weeklyWorkoutsGoal
                    onSave(name, bio, goal, sess)
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
