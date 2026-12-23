package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AthlonTab
import com.example.ui.AthlonViewModel
import com.example.ui.i18n.LocalAthlonStrings
import com.example.ui.screens.ActivityDetailScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RecordScreen
import com.example.ui.screens.TrainScreen
import com.example.ui.theme.AthlonTheme
import com.example.ui.theme.BlazeOrange

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AthlonViewModel = viewModel()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            AthlonTheme(
                themeMode = preferences.themeMode,
                language = preferences.language
            ) {
                AthlonAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AthlonAppRoot(viewModel: AthlonViewModel) {
    val strings = LocalAthlonStrings.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedActivityId by viewModel.selectedActivityId.collectAsStateWithLifecycle()
    val selectedSportFilter by viewModel.selectedSportFilter.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val showSaveDialog by viewModel.showSaveDialog.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val selectedActivity = remember(activities, selectedActivityId) {
        selectedActivityId?.let { id -> activities.find { it.activity.id == id } }
    }

    // Back from secondary tabs returns to Feed cleanly
    BackHandler(enabled = selectedActivity == null && currentTab != AthlonTab.FEED) {
        viewModel.selectTab(AthlonTab.FEED)
    }

    val navItems = listOf(
        Triple(AthlonTab.FEED, strings.navFeed, Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(AthlonTab.TRAIN, strings.navTrain, Icons.Rounded.FitnessCenter to Icons.Outlined.FitnessCenter),
        Triple(AthlonTab.RECORD, strings.navRecord, Icons.Rounded.RadioButtonChecked to Icons.Outlined.RadioButtonChecked),
        Triple(AthlonTab.PROGRESS, strings.navProgress, Icons.Rounded.BarChart to Icons.Outlined.BarChart),
        Triple(AthlonTab.PROFILE, strings.navProfile, Icons.Rounded.Person to Icons.Outlined.Person)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && selectedActivity == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            val isRecord = tab == AthlonTab.RECORD
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label,
                                        tint = if (isRecord && !selected) BlazeOrange else MaterialTheme.colorScheme.run {
                                            if (selected) primary else onSurfaceVariant
                                        }
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && selectedActivity == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (selectedActivity != null) {
                        ActivityDetailScreen(
                            item = selectedActivity,
                            preferences = preferences,
                            onBack = viewModel::closeActivityDetail,
                            onDelete = viewModel::deleteActivity
                        )
                    } else {
                        when (currentTab) {
                            AthlonTab.FEED -> FeedScreen(
                                activities = activities,
                                preferences = preferences,
                                selectedFilter = selectedSportFilter,
                                onSelectFilter = viewModel::selectSportFilter,
                                onActivityClick = viewModel::openActivityDetail,
                                onToggleKudos = viewModel::toggleKudos,
                                onStartRecordClick = { viewModel.selectTab(AthlonTab.RECORD) },
                                onLoadSampleWeek = viewModel::loadSampleWeek,
                                onToggleLanguage = viewModel::setLanguage
                            )
                            AthlonTab.TRAIN -> TrainScreen(
                                routines = routines,
                                onStartEmptyStrength = viewModel::startEmptyStrengthSession,
                                onStartRoutine = { routine ->
                                    viewModel.startRoutineSession(routine, strings.isArabic)
                                },
                                onCreateRoutine = viewModel::createCustomRoutine,
                                onDeleteRoutine = viewModel::deleteCustomRoutine
                            )
                            AthlonTab.RECORD -> RecordScreen(
                                session = activeSession,
                                preferences = preferences,
                                showSaveDialog = showSaveDialog,
                                onSetMode = viewModel::setRecordMode,
                                onSelectSport = viewModel::selectRecordSport,
                                onStart = viewModel::startSession,
                                onPause = viewModel::pauseSession,
                                onResume = viewModel::resumeSession,
                                onPermissionResult = viewModel::onLocationPermissionResult,
                                onRecordLap = viewModel::recordLap,
                                onOpenSave = viewModel::openSaveDialog,
                                onDismissSave = viewModel::dismissSaveDialog,
                                onDiscard = viewModel::discardSession,
                                onSaveSession = viewModel::saveCurrentSession,
                                onAddExercise = viewModel::addExerciseToSession,
                                onRemoveExercise = viewModel::removeExerciseFromSession,
                                onAddSet = viewModel::addSetToExercise,
                                onUpdateSet = viewModel::updateSet,
                                onToggleSetComplete = viewModel::toggleSetComplete,
                                onDeleteSet = viewModel::deleteSet,
                                onSkipRest = viewModel::skipRestTimer
                            )
                            AthlonTab.PROGRESS -> ProgressScreen(
                                activities = activities,
                                preferences = preferences
                            )
                            AthlonTab.PROFILE -> ProfileScreen(
                                activities = activities,
                                preferences = preferences,
                                onSetLanguage = viewModel::setLanguage,
                                onSetUnitSystem = viewModel::setUnitSystem,
                                onSetThemeMode = viewModel::setThemeMode,
                                onUpdateProfile = viewModel::updateProfile,
                                onClearAllData = viewModel::clearAllData
                            )
                        }
                    }
                }
            }
        }
    }
}
