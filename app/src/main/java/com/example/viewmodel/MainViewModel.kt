package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.PdfReportGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val runDao = database.runDao()
    private val routineDao = database.routineDao()
    private val alarmDao = database.alarmDao()
    private val healthDao = database.healthDao()
    private val songDao = database.songDao()
    private val runnerBioDao = database.runnerBioDao()

    val runs: StateFlow<List<RunEntity>> = runDao.getAllRuns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = routineDao.getAllRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alarms: StateFlow<List<AlarmEntity>> = alarmDao.getAllAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val healthLogs: StateFlow<List<HealthEntity>> = healthDao.getAllHealthLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val songs: StateFlow<List<SongEntity>> = songDao.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val runnerBio: StateFlow<RunnerBioEntity?> = runnerBioDao.getRunnerBio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Live running tracking state
    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds

    private val _distanceMeters = MutableStateFlow(0)
    val distanceMeters: StateFlow<Int> = _distanceMeters

    private val _currentPace = MutableStateFlow("0'00\"")
    val currentPace: StateFlow<String> = _currentPace

    private val _currentCalories = MutableStateFlow(0)
    val currentCalories: StateFlow<Int> = _currentCalories

    private val _isSimulatedMode = MutableStateFlow(true)
    val isSimulatedMode: StateFlow<Boolean> = _isSimulatedMode

    // Target Running Goal and Alert
    private val _targetDistanceKm = MutableStateFlow(3.0)
    val targetDistanceKm: StateFlow<Double> = _targetDistanceKm

    private val _targetReachedAlert = MutableStateFlow(false)
    val targetReachedAlert: StateFlow<Boolean> = _targetReachedAlert

    private val _playingSong = MutableStateFlow<SongEntity?>(null)
    val playingSong: StateFlow<SongEntity?> = _playingSong

    private var trackingJob: Job? = null

    init {
        viewModelScope.launch {
            // Seed initial runner bio if empty
            val bio = runnerBioDao.getRunnerBio().first()
            if (bio == null) {
                runnerBioDao.saveRunnerBio(
                    RunnerBioEntity(
                        name = "Shambhu Singh",
                        age = 24,
                        weightKg = 68.0f,
                        heightCm = 175.0f,
                        gender = "Male",
                        runnerLevel = "Intermediate",
                        emergencyContact = "+91 9876543210"
                    )
                )
            }

            val currentSongs = songDao.getAllSongs().first()
            if (currentSongs.isEmpty()) {
                songDao.insertSong(SongEntity(title = "Wagad Runner Anthem", artist = "Energy Beats", duration = "3:45", uriString = ""))
                songDao.insertSong(SongEntity(title = "Morning Motivation", artist = "Fitness Mix", duration = "4:20", uriString = ""))
                songDao.insertSong(SongEntity(title = "Speed Upbeat", artist = "Running Club", duration = "3:10", uriString = ""))
            }
            val currentRoutines = routineDao.getAllRoutines().first()
            if (currentRoutines.isEmpty()) {
                routineDao.insertRoutine(RoutineEntity(title = "Drink 500ml Water", timeStr = "06:00 AM", category = "Nutrition", isCompleted = true))
                routineDao.insertRoutine(RoutineEntity(title = "Morning Stretching & Warmup", timeStr = "06:15 AM", category = "Recovery", isCompleted = false))
                routineDao.insertRoutine(RoutineEntity(title = "Wagad Morning Run", timeStr = "06:30 AM", category = "Workout", isCompleted = false))
                routineDao.insertRoutine(RoutineEntity(title = "Post-Run Healthy Breakfast", timeStr = "07:30 AM", category = "Nutrition", isCompleted = false))
            }
            val currentAlarms = alarmDao.getAllAlarms().first()
            if (currentAlarms.isEmpty()) {
                alarmDao.insertAlarm(AlarmEntity(timeStr = "06:00 AM", label = "Morning Run Reminder", isEnabled = true))
                alarmDao.insertAlarm(AlarmEntity(timeStr = "06:30 PM", label = "Evening Jogging Alarm", isEnabled = false))
            }
        }
    }

    fun setSimulatedMode(simulated: Boolean) {
        _isSimulatedMode.value = simulated
    }

    fun setTargetDistance(km: Double) {
        _targetDistanceKm.value = km
        _targetReachedAlert.value = false
    }

    fun dismissTargetAlert() {
        _targetReachedAlert.value = false
    }

    fun saveRunnerBio(name: String, age: Int, weight: Float, height: Float, gender: String, level: String, contact: String) {
        viewModelScope.launch {
            runnerBioDao.saveRunnerBio(
                RunnerBioEntity(
                    id = 1,
                    name = name,
                    age = age,
                    weightKg = weight,
                    heightCm = height,
                    gender = gender,
                    runnerLevel = level,
                    emergencyContact = contact
                )
            )
        }
    }

    fun startTracking() {
        if (_isTracking.value) return
        _isTracking.value = true
        _isPaused.value = false
        _targetReachedAlert.value = false
        if (_elapsedSeconds.value == 0) {
            _distanceMeters.value = 0
            _currentCalories.value = 0
        }

        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (_isTracking.value) {
                delay(1000)
                if (!_isPaused.value) {
                    _elapsedSeconds.value += 1
                    if (_isSimulatedMode.value) {
                        _distanceMeters.value += 5 // ~5 meters per second
                    }
                    val totalMeters = _distanceMeters.value
                    val totalSec = _elapsedSeconds.value
                    val km = totalMeters / 1000.0
                    _currentCalories.value = (km * 65).toInt()

                    if (km >= _targetDistanceKm.value && !_targetReachedAlert.value) {
                        _targetReachedAlert.value = true
                    }

                    if (km > 0.05) {
                        val secPerKm = totalSec / km
                        val mins = (secPerKm / 60).toInt()
                        val secs = (secPerKm % 60).toInt()
                        _currentPace.value = String.format(Locale.getDefault(), "%d'%02d\"", mins, secs)
                    } else {
                        _currentPace.value = "0'00\""
                    }
                }
            }
        }
    }

    fun pauseTracking() {
        _isPaused.value = !_isPaused.value
    }

    fun stopAndSaveTracking(notes: String = "Routine Run") {
        _isTracking.value = false
        trackingJob?.cancel()

        val meters = _distanceMeters.value
        val km = meters / 1000.0
        val sec = _elapsedSeconds.value
        val cal = _currentCalories.value
        val pace = _currentPace.value
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            if (km > 0.01 || sec > 10) {
                runDao.insertRun(
                    RunEntity(
                        date = dateStr,
                        distanceKm = km,
                        exactMeters = meters,
                        durationSeconds = sec,
                        avgPace = pace,
                        calories = cal,
                        notes = notes
                    )
                )
            }
            _elapsedSeconds.value = 0
            _distanceMeters.value = 0
            _currentCalories.value = 0
            _currentPace.value = "0'00\""
            _targetReachedAlert.value = false
        }
    }

    fun deleteRun(run: RunEntity) {
        viewModelScope.launch { runDao.deleteRun(run) }
    }

    fun addRoutine(title: String, timeStr: String, category: String) {
        viewModelScope.launch {
            routineDao.insertRoutine(RoutineEntity(title = title, timeStr = timeStr, category = category, isCompleted = false))
        }
    }

    fun toggleRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            routineDao.updateRoutine(routine.copy(isCompleted = !routine.isCompleted))
        }
    }

    fun deleteRoutine(routine: RoutineEntity) {
        viewModelScope.launch { routineDao.deleteRoutine(routine) }
    }

    fun addAlarm(timeStr: String, label: String) {
        viewModelScope.launch {
            alarmDao.insertAlarm(AlarmEntity(timeStr = timeStr, label = label, isEnabled = true))
        }
    }

    fun toggleAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmDao.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch { alarmDao.deleteAlarm(alarm) }
    }

    fun saveHealthLog(date: String, weight: Float, water: Int, hr: Int, sleep: Float, energy: String) {
        viewModelScope.launch {
            healthDao.insertHealthLog(
                HealthEntity(
                    date = date,
                    weightKg = weight,
                    waterGlasses = water,
                    heartRate = hr,
                    sleepHours = sleep,
                    energyLevel = energy
                )
            )
        }
    }

    fun addSong(title: String, artist: String, duration: String, uriString: String) {
        viewModelScope.launch {
            songDao.insertSong(SongEntity(title = title, artist = artist, duration = duration, uriString = uriString))
        }
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch { songDao.deleteSong(song) }
    }

    fun playSong(song: SongEntity) {
        _playingSong.value = song
    }

    fun stopSong() {
        _playingSong.value = null
    }

    fun generateMonthlyPdfReport(context: Context, callback: (File?) -> Unit) {
        viewModelScope.launch {
            val currentRuns = runs.value
            val currentBio = runnerBio.value
            val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
            val file = PdfReportGenerator.generateMonthlyReport(context, currentRuns, currentBio, monthName)
            callback(file)
        }
    }

    fun sharePdfReport(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Monthly Running Report PDF").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
