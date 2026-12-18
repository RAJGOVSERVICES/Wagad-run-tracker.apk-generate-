package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Query("SELECT * FROM runs ORDER BY id DESC")
    fun getAllRuns(): Flow<List<RunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: RunEntity)

    @Delete
    suspend fun deleteRun(run: RunEntity)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines")
    fun getAllRoutines(): Flow<List<RoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)
}

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity)

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_logs ORDER BY date DESC")
    fun getAllHealthLogs(): Flow<List<HealthEntity>>

    @Query("SELECT * FROM health_logs WHERE date = :date")
    suspend fun getHealthLogByDate(date: String): HealthEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthLog(health: HealthEntity)
}

@Dao
interface SongDao {
    @Query("SELECT * FROM songs")
    fun getAllSongs(): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity)

    @Delete
    suspend fun deleteSong(song: SongEntity)
}

@Dao
interface RunnerBioDao {
    @Query("SELECT * FROM runner_bio WHERE id = 1")
    fun getRunnerBio(): Flow<RunnerBioEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRunnerBio(bio: RunnerBioEntity)
}
