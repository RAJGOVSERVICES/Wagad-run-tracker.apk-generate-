package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runs")
data class RunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val distanceKm: Double,
    val exactMeters: Int,
    val durationSeconds: Int,
    val avgPace: String,
    val calories: Int,
    val notes: String
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val timeStr: String,
    val category: String,
    val isCompleted: Boolean
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timeStr: String,
    val label: String,
    val isEnabled: Boolean
)

@Entity(tableName = "health_logs")
data class HealthEntity(
    @PrimaryKey val date: String,
    val weightKg: Float,
    val waterGlasses: Int,
    val heartRate: Int,
    val sleepHours: Float,
    val energyLevel: String
)

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val duration: String,
    val uriString: String
)

@Entity(tableName = "runner_bio")
data class RunnerBioEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val age: Int,
    val weightKg: Float,
    val heightCm: Float,
    val gender: String,
    val runnerLevel: String,
    val emergencyContact: String
)
