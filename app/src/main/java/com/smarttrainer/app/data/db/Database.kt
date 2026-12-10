package com.smarttrainer.app.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayIndex: Int,
    val dayName: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    /** ACTIVE, DONE, ABANDONED */
    val status: String = "ACTIVE",
    val fatigue: Int? = null,
    val notes: String = "",
)

@Serializable
@Entity(
    tableName = "set_logs",
    indices = [Index("sessionId"), Index("exerciseId")],
)
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val setIndex: Int,
    val reps: Int,
    val weightKg: Double,
    val rir: Int?,
    val pain: Boolean = false,
    val badTechnique: Boolean = false,
    val warmup: Boolean = false,
    val completedAt: Long,
)

/** type: WEIGHT, ARM_R, ARM_L, ARM_R_FLEX, ARM_L_FLEX, CHEST, WAIST, THIGH */
@Serializable
@Entity(tableName = "measurements", indices = [Index("type")])
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val value: Double,
    val takenAt: Long,
)

@Serializable
@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** File name inside the app's private files dir. */
    val fileName: String,
    val takenAt: Long,
)

@Dao
interface TrainingDao {
    @Insert suspend fun insertSession(s: SessionEntity): Long
    @Update suspend fun updateSession(s: SessionEntity)
    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startedAt DESC LIMIT 1")
    suspend fun activeSession(): SessionEntity?
    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<SessionEntity?>
    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun session(id: Long): SessionEntity?
    @Query("SELECT * FROM sessions WHERE status = 'DONE' ORDER BY startedAt DESC")
    fun observeDoneSessions(): Flow<List<SessionEntity>>
    @Query("SELECT * FROM sessions ORDER BY startedAt")
    suspend fun allSessions(): List<SessionEntity>

    @Insert suspend fun insertSet(s: SetLogEntity): Long
    @Query("DELETE FROM set_logs WHERE id = :id") suspend fun deleteSet(id: Long)
    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId ORDER BY completedAt")
    fun observeSetsForSession(sessionId: Long): Flow<List<SetLogEntity>>
    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId ORDER BY completedAt")
    suspend fun setsForSession(sessionId: Long): List<SetLogEntity>
    @Query("SELECT s.* FROM set_logs s JOIN sessions x ON x.id = s.sessionId WHERE s.exerciseId = :exerciseId AND s.warmup = 0 AND x.status = 'DONE' ORDER BY s.completedAt DESC LIMIT 60")
    suspend fun recentSetsForExercise(exerciseId: String): List<SetLogEntity>
    @Query("SELECT s.* FROM set_logs s JOIN sessions x ON x.id = s.sessionId WHERE x.status = 'DONE' AND s.warmup = 0 ORDER BY s.completedAt")
    fun observeAllWorkingSets(): Flow<List<SetLogEntity>>
    @Query("SELECT * FROM set_logs ORDER BY completedAt")
    suspend fun allSets(): List<SetLogEntity>

    @Insert suspend fun insertMeasurement(m: MeasurementEntity): Long
    @Query("DELETE FROM measurements WHERE id = :id") suspend fun deleteMeasurement(id: Long)
    @Query("SELECT * FROM measurements ORDER BY takenAt")
    fun observeMeasurements(): Flow<List<MeasurementEntity>>
    @Query("SELECT * FROM measurements ORDER BY takenAt")
    suspend fun allMeasurements(): List<MeasurementEntity>

    @Insert suspend fun insertPhoto(p: PhotoEntity): Long
    @Query("SELECT * FROM photos ORDER BY takenAt DESC") fun observePhotos(): Flow<List<PhotoEntity>>
    @Query("DELETE FROM photos WHERE id = :id") suspend fun deletePhoto(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSessions(list: List<SessionEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSets(list: List<SetLogEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMeasurements(list: List<MeasurementEntity>)
}

@Database(
    entities = [SessionEntity::class, SetLogEntity::class, MeasurementEntity::class, PhotoEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): TrainingDao
}
