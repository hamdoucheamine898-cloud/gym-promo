package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AthlonRepository
import com.example.data.ExerciseCatalog
import com.example.data.local.ActivityEntity
import com.example.data.local.ActivityWithSets
import com.example.data.local.AthlonDatabase
import com.example.data.local.ExerciseSetEntity
import com.example.data.local.PreferencesRepository
import com.example.data.model.ActiveExerciseDraft
import com.example.data.model.AppLanguage
import com.example.data.model.ExerciseDefinition
import com.example.data.model.RoutineItemUi
import com.example.data.model.SetInputDraft
import com.example.data.model.SportType
import com.example.data.model.ThemeMode
import com.example.data.model.TrackPoint
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

enum class AthlonTab {
    FEED, TRAIN, RECORD, PROGRESS, PROFILE
}

enum class RecordMode {
    OUTDOOR_GPS, STRENGTH
}

data class ActiveSessionState(
    val mode: RecordMode = RecordMode.OUTDOOR_GPS,
    val selectedSport: SportType = SportType.RUN,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val trackPoints: List<TrackPoint> = emptyList(),
    val laps: List<Long> = emptyList(),
    val gpsStatus: GpsStatus = GpsStatus.IDLE,
    val exercises: List<ActiveExerciseDraft> = emptyList(),
    val restSecondsRemaining: Int = 0,
    val sessionTitle: String = "",
    val startedAtMs: Long = 0L
)

enum class GpsStatus {
    IDLE, SEARCHING, LOCKED, PERMISSION_NEEDED, UNAVAILABLE
}

data class FeedSummaryStats(
    val weeklyDistanceMeters: Double = 0.0,
    val weeklyDurationSeconds: Long = 0L,
    val weeklyVolumeKg: Double = 0.0,
    val weeklySessionsCount: Int = 0,
    val streakDays: Int = 0
)

class AthlonViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AthlonDatabase.getInstance(application)
    private val repository = AthlonRepository(database.athlonDao())
    private val prefsRepository = PreferencesRepository(application)

    private val locationManager: LocationManager? =
        application.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val nextDraftId = AtomicLong(1000L)
    private var timerJob: Job? = null
    private var restJob: Job? = null
    private var locationListener: LocationListener? = null
    private var lastLocation: Location? = null
    private var isSaving = false

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val activities: StateFlow<List<ActivityWithSets>> = repository.activities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineItemUi>> = repository.customRoutines
        .map { customList ->
            val mappedCustom = customList.map { entity ->
                val exList = entity.exerciseIdsCsv
                    .split(",")
                    .filter { it.isNotBlank() }
                    .mapNotNull { ExerciseCatalog.findById(it) }
                RoutineItemUi(
                    id = entity.id,
                    nameEn = entity.name,
                    nameAr = entity.name,
                    descriptionEn = entity.description.ifBlank { "Custom strength template" },
                    descriptionAr = entity.description.ifBlank { "جدول قوة مخصص" },
                    estimatedMinutes = entity.estimatedMinutes,
                    exercises = exList,
                    isCustom = true
                )
            }
            mappedCustom + ExerciseCatalog.builtInRoutines
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseCatalog.builtInRoutines)

    private val _currentTab = MutableStateFlow(AthlonTab.FEED)
    val currentTab: StateFlow<AthlonTab> = _currentTab.asStateFlow()

    private val _selectedActivityId = MutableStateFlow<Long?>(null)
    val selectedActivityId: StateFlow<Long?> = _selectedActivityId.asStateFlow()

    private val _selectedSportFilter = MutableStateFlow<SportType?>(null)
    val selectedSportFilter: StateFlow<SportType?> = _selectedSportFilter.asStateFlow()

    private val _activeSession = MutableStateFlow(ActiveSessionState())
    val activeSession: StateFlow<ActiveSessionState> = _activeSession.asStateFlow()

    private val _showSaveDialog = MutableStateFlow(false)
    val showSaveDialog: StateFlow<Boolean> = _showSaveDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun selectTab(tab: AthlonTab) {
        _currentTab.value = tab
        if (tab != AthlonTab.FEED) {
            _selectedActivityId.value = null
        }
    }

    fun openActivityDetail(id: Long) {
        _selectedActivityId.value = id
    }

    fun closeActivityDetail() {
        _selectedActivityId.value = null
    }

    fun selectSportFilter(sportType: SportType?) {
        _selectedSportFilter.value = sportType
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // Preferences
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(language) }
    }

    fun setUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { prefsRepository.setUnitSystem(unitSystem) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun updateProfile(name: String, bio: String, distanceGoalKm: Double, workoutsGoal: Int) {
        viewModelScope.launch {
            prefsRepository.updateProfile(name, bio, distanceGoalKm, workoutsGoal)
        }
    }

    // Feed actions
    fun toggleKudos(item: ActivityEntity) {
        viewModelScope.launch { repository.toggleKudos(item) }
    }

    fun deleteActivity(id: Long) {
        viewModelScope.launch {
            repository.deleteActivity(id)
            if (_selectedActivityId.value == id) {
                _selectedActivityId.value = null
            }
        }
    }

    fun loadSampleWeek() {
        viewModelScope.launch { repository.seedSampleWeek() }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _selectedActivityId.value = null
        }
    }

    // Routine actions
    fun createCustomRoutine(name: String, desc: String, exerciseIds: List<String>, minutes: Int) {
        if (name.isBlank() || exerciseIds.isEmpty()) return
        viewModelScope.launch {
            repository.saveCustomRoutine(name, desc, exerciseIds, minutes)
        }
    }

    fun deleteCustomRoutine(id: Long) {
        viewModelScope.launch { repository.deleteRoutine(id) }
    }

    fun startRoutineSession(routine: RoutineItemUi, isArabic: Boolean) {
        val drafts = routine.exercises.map { ex ->
            ActiveExerciseDraft(
                exercise = ex,
                sets = listOf(
                    SetInputDraft(nextDraftId.incrementAndGet(), if (ex.isBodyweight) 0.0 else 40.0, 10),
                    SetInputDraft(nextDraftId.incrementAndGet(), if (ex.isBodyweight) 0.0 else 40.0, 10),
                    SetInputDraft(nextDraftId.incrementAndGet(), if (ex.isBodyweight) 0.0 else 40.0, 8)
                )
            )
        }
        stopLocationUpdates()
        _activeSession.value = ActiveSessionState(
            mode = RecordMode.STRENGTH,
            selectedSport = SportType.STRENGTH,
            isRunning = true,
            isPaused = false,
            startedAtMs = System.currentTimeMillis(),
            exercises = drafts,
            sessionTitle = routine.name(isArabic)
        )
        startStopwatch()
        _currentTab.value = AthlonTab.RECORD
    }

    fun startEmptyStrengthSession() {
        stopLocationUpdates()
        _activeSession.value = ActiveSessionState(
            mode = RecordMode.STRENGTH,
            selectedSport = SportType.STRENGTH,
            isRunning = true,
            isPaused = false,
            startedAtMs = System.currentTimeMillis(),
            exercises = emptyList()
        )
        startStopwatch()
        _currentTab.value = AthlonTab.RECORD
    }

    // Record controls
    fun setRecordMode(mode: RecordMode) {
        if (_activeSession.value.isRunning) return
        _activeSession.update {
            it.copy(
                mode = mode,
                selectedSport = if (mode == RecordMode.STRENGTH) SportType.STRENGTH else {
                    if (it.selectedSport == SportType.STRENGTH) SportType.RUN else it.selectedSport
                }
            )
        }
    }

    fun selectRecordSport(sport: SportType) {
        if (_activeSession.value.isRunning) return
        _activeSession.update {
            it.copy(
                selectedSport = sport,
                mode = if (sport.isStrength) RecordMode.STRENGTH else RecordMode.OUTDOOR_GPS
            )
        }
    }

    fun startSession(hasLocationPermission: Boolean) {
        val current = _activeSession.value
        val startedAt = if (current.startedAtMs == 0L) System.currentTimeMillis() else current.startedAtMs
        _activeSession.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                startedAtMs = startedAt,
                gpsStatus = when {
                    it.mode == RecordMode.STRENGTH -> GpsStatus.IDLE
                    hasLocationPermission -> GpsStatus.SEARCHING
                    else -> GpsStatus.PERMISSION_NEEDED
                }
            )
        }
        startStopwatch()
        if (current.mode == RecordMode.OUTDOOR_GPS && hasLocationPermission) {
            startLocationUpdates()
        }
    }

    fun pauseSession() {
        _activeSession.update { it.copy(isPaused = true) }
        timerJob?.cancel()
        stopLocationUpdates()
        lastLocation = null
    }

    fun resumeSession(hasLocationPermission: Boolean) {
        _activeSession.update { it.copy(isPaused = false) }
        startStopwatch()
        if (_activeSession.value.mode == RecordMode.OUTDOOR_GPS && hasLocationPermission) {
            startLocationUpdates()
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            _activeSession.update { it.copy(gpsStatus = GpsStatus.SEARCHING) }
            if (_activeSession.value.isRunning && !_activeSession.value.isPaused &&
                _activeSession.value.mode == RecordMode.OUTDOOR_GPS
            ) {
                startLocationUpdates()
            }
        } else {
            _activeSession.update { it.copy(gpsStatus = GpsStatus.PERMISSION_NEEDED) }
        }
    }

    fun recordLap() {
        val elapsed = _activeSession.value.elapsedSeconds
        if (elapsed <= 0L) return
        _activeSession.update { it.copy(laps = it.laps + elapsed) }
    }

    fun openSaveDialog() {
        pauseSession()
        _showSaveDialog.value = true
    }

    fun dismissSaveDialog() {
        _showSaveDialog.value = false
    }

    fun discardSession() {
        timerJob?.cancel()
        restJob?.cancel()
        stopLocationUpdates()
        lastLocation = null
        _showSaveDialog.value = false
        _activeSession.value = ActiveSessionState(
            mode = _activeSession.value.mode,
            selectedSport = _activeSession.value.selectedSport
        )
    }

    // Strength editing
    fun addExerciseToSession(exercise: ExerciseDefinition) {
        _activeSession.update { state ->
            if (state.exercises.any { it.exercise.id == exercise.id }) return@update state
            val initialWeight = if (exercise.isBodyweight) 0.0 else 20.0
            state.copy(
                exercises = state.exercises + ActiveExerciseDraft(
                    exercise = exercise,
                    sets = listOf(
                        SetInputDraft(nextDraftId.incrementAndGet(), initialWeight, 10)
                    )
                )
            )
        }
    }

    fun removeExerciseFromSession(exerciseId: String) {
        _activeSession.update { state ->
            state.copy(exercises = state.exercises.filterNot { it.exercise.id == exerciseId })
        }
    }

    fun addSetToExercise(exerciseId: String) {
        _activeSession.update { state ->
            state.copy(
                exercises = state.exercises.map { draft ->
                    if (draft.exercise.id == exerciseId) {
                        val last = draft.sets.lastOrNull()
                        val newSet = SetInputDraft(
                            id = nextDraftId.incrementAndGet(),
                            weightKg = last?.weightKg ?: if (draft.exercise.isBodyweight) 0.0 else 20.0,
                            reps = last?.reps ?: 10
                        )
                        draft.copy(sets = draft.sets + newSet)
                    } else draft
                }
            )
        }
    }

    fun updateSet(exerciseId: String, setId: Long, weightKg: Double, reps: Int) {
        _activeSession.update { state ->
            state.copy(
                exercises = state.exercises.map { draft ->
                    if (draft.exercise.id == exerciseId) {
                        draft.copy(
                            sets = draft.sets.map { set ->
                                if (set.id == setId) {
                                    set.copy(
                                        weightKg = if (weightKg.isFinite()) weightKg.coerceIn(0.0, 600.0) else 0.0,
                                        reps = reps.coerceIn(1, 200)
                                    )
                                } else set
                            }
                        )
                    } else draft
                }
            )
        }
    }

    fun toggleSetComplete(exerciseId: String, setId: Long) {
        var startedRest = false
        _activeSession.update { state ->
            state.copy(
                exercises = state.exercises.map { draft ->
                    if (draft.exercise.id == exerciseId) {
                        draft.copy(
                            sets = draft.sets.map { set ->
                                if (set.id == setId) {
                                    val next = !set.isCompleted
                                    if (next) startedRest = true
                                    set.copy(isCompleted = next)
                                } else set
                            }
                        )
                    } else draft
                }
            )
        }
        if (startedRest) {
            startRestTimer(90)
        }
    }

    fun deleteSet(exerciseId: String, setId: Long) {
        _activeSession.update { state ->
            state.copy(
                exercises = state.exercises.map { draft ->
                    if (draft.exercise.id == exerciseId) {
                        draft.copy(sets = draft.sets.filterNot { it.id == setId })
                    } else draft
                }
            )
        }
    }

    fun skipRestTimer() {
        restJob?.cancel()
        _activeSession.update { it.copy(restSecondsRemaining = 0) }
    }

    private fun startRestTimer(seconds: Int) {
        restJob?.cancel()
        _activeSession.update { it.copy(restSecondsRemaining = seconds) }
        restJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _activeSession.update { it.copy(restSecondsRemaining = remaining) }
            }
        }
    }

    fun saveCurrentSession(
        title: String,
        manualDistanceMeters: Double?,
        rpe: Int,
        notes: String,
        savedToast: String
    ) {
        if (isSaving) return
        isSaving = true
        _showSaveDialog.value = false
        val state = _activeSession.value
        val existingActivities = activities.value
        viewModelScope.launch {
            try {
                val durationSec = maxOf(state.elapsedSeconds, 1L)
                val sport = state.selectedSport
                val rawDist = manualDistanceMeters ?: state.distanceMeters
                val finalDist = if (rawDist.isFinite()) rawDist.coerceAtLeast(0.0) else 0.0

                val completedSets = if (state.mode == RecordMode.STRENGTH) {
                    val checked = state.exercises.flatMap { draft ->
                        draft.sets.filter { it.isCompleted }.mapIndexed { idx, s ->
                            ExerciseSetEntity(
                                activityId = 0L,
                                exerciseId = draft.exercise.id,
                                exerciseNameEn = draft.exercise.nameEn,
                                exerciseNameAr = draft.exercise.nameAr,
                                muscleGroupId = draft.exercise.muscleGroup.id,
                                setOrder = idx + 1,
                                weightKg = s.weightKg,
                                reps = s.reps,
                                isWarmup = s.isWarmup
                            )
                        }
                    }
                    // If user logged numbers without tapping checkmarks, save all non-empty sets
                    checked.ifEmpty {
                        state.exercises.flatMap { draft ->
                            draft.sets.mapIndexed { idx, s ->
                                ExerciseSetEntity(
                                    activityId = 0L,
                                    exerciseId = draft.exercise.id,
                                    exerciseNameEn = draft.exercise.nameEn,
                                    exerciseNameAr = draft.exercise.nameAr,
                                    muscleGroupId = draft.exercise.muscleGroup.id,
                                    setOrder = idx + 1,
                                    weightKg = s.weightKg,
                                    reps = s.reps,
                                    isWarmup = s.isWarmup
                                )
                            }
                        }
                    }
                } else emptyList()

                val totalVolume = completedSets.sumOf { s ->
                    val effWeight = if (s.weightKg > 0.0) s.weightKg else 0.0
                    effWeight * s.reps
                }

                // Detect PR vs previous local records
                val prevLongest = existingActivities
                    .filter { it.activity.sportTypeId == sport.id }
                    .maxOfOrNull { it.activity.distanceMeters } ?: 0.0
                val prevTopVol = existingActivities
                    .maxOfOrNull { it.activity.totalVolumeKg } ?: 0.0
                val isPr = (sport.isDistanceBased && finalDist > 500.0 && prevLongest > 0.0 && finalDist > prevLongest) ||
                    (sport.isStrength && totalVolume > 0.0 && prevTopVol > 0.0 && totalVolume > prevTopVol)

                val calories = AthlonRepository.estimateCalories(sport, durationSec, finalDist)
                val entity = ActivityEntity(
                    title = title.trim().ifEmpty { sport.label(preferences.value.language.isArabic) },
                    sportTypeId = sport.id,
                    startTimeMs = if (state.startedAtMs > 0L) state.startedAtMs else System.currentTimeMillis(),
                    durationSeconds = durationSec,
                    distanceMeters = if (sport.isDistanceBased) finalDist else 0.0,
                    elevationGainMeters = state.elevationGainMeters,
                    calories = calories,
                    totalVolumeKg = totalVolume,
                    totalSets = completedSets.size,
                    rpe = rpe.coerceIn(1, 10),
                    notes = notes.trim(),
                    hasPersonalRecord = isPr,
                    routeSerialized = ExerciseCatalog.serializeRoute(state.trackPoints)
                )
                val savedId = repository.saveActivity(entity, completedSets)
                discardSession()
                _snackbarMessage.value = savedToast
                _currentTab.value = AthlonTab.FEED
                _selectedActivityId.value = savedId
            } finally {
                isSaving = false
            }
        }
    }

    private fun startStopwatch() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeSession.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        val manager = locationManager ?: run {
            _activeSession.update { it.copy(gpsStatus = GpsStatus.UNAVAILABLE) }
            return
        }
        stopLocationUpdates()
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val prev = lastLocation
                var deltaDist = 0.0
                var deltaElev = 0.0
                if (prev != null) {
                    val d = prev.distanceTo(location).toDouble()
                    if (d in 1.0..250.0) {
                        deltaDist = d
                    }
                    val altDiff = location.altitude - prev.altitude
                    if (altDiff in 0.5..50.0) {
                        deltaElev = altDiff
                    }
                }
                lastLocation = location
                val newPoint = TrackPoint(
                    lat = location.latitude,
                    lon = location.longitude,
                    altitudeMeters = location.altitude,
                    timestampMs = location.time
                )
                _activeSession.update { state ->
                    state.copy(
                        gpsStatus = GpsStatus.LOCKED,
                        distanceMeters = state.distanceMeters + deltaDist,
                        elevationGainMeters = state.elevationGainMeters + deltaElev,
                        trackPoints = state.trackPoints + newPoint
                    )
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        locationListener = listener
        try {
            val hasGps = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val hasNetwork = manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            if (!hasGps && !hasNetwork) {
                _activeSession.update { it.copy(gpsStatus = GpsStatus.UNAVAILABLE) }
                return
            }
            if (hasGps) {
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2500L, 3f, listener)
            }
            if (hasNetwork) {
                manager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 4000L, 5f, listener)
            }
        } catch (_: SecurityException) {
            _activeSession.update { it.copy(gpsStatus = GpsStatus.PERMISSION_NEEDED) }
        } catch (_: Exception) {
            _activeSession.update { it.copy(gpsStatus = GpsStatus.UNAVAILABLE) }
        }
    }

    private fun stopLocationUpdates() {
        locationListener?.let { listener ->
            try {
                locationManager?.removeUpdates(listener)
            } catch (_: Exception) {
            }
        }
        locationListener = null
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        restJob?.cancel()
        stopLocationUpdates()
    }

    companion object {
        fun computeWeeklyStats(list: List<ActivityWithSets>): FeedSummaryStats {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
            val recent = list.filter { it.activity.startTimeMs >= cutoff }
            val dist = recent.sumOf { it.activity.distanceMeters }
            val dur = recent.sumOf { it.activity.durationSeconds }
            val vol = recent.sumOf { it.activity.totalVolumeKg }

            // Compute active day streak ending today or yesterday
            val activeDays = list.map { item ->
                val cal = Calendar.getInstance().apply { timeInMillis = item.activity.startTimeMs }
                cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            }.toSet()

            val cursor = Calendar.getInstance()
            var streak = 0
            for (offset in 0..365) {
                val key = cursor.get(Calendar.YEAR) * 1000 + cursor.get(Calendar.DAY_OF_YEAR)
                if (activeDays.contains(key)) {
                    streak++
                } else if (offset > 0) {
                    break
                }
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            }

            return FeedSummaryStats(
                weeklyDistanceMeters = dist,
                weeklyDurationSeconds = dur,
                weeklyVolumeKg = vol,
                weeklySessionsCount = recent.size,
                streakDays = streak
            )
        }
    }
}
