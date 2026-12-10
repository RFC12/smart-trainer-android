package com.smarttrainer.app.data.repo

import android.content.Context
import android.net.Uri
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.db.AppDatabase
import com.smarttrainer.app.data.db.MeasurementEntity
import com.smarttrainer.app.data.db.SessionEntity
import com.smarttrainer.app.data.db.SetLogEntity
import com.smarttrainer.app.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupFile(
    val format: String = FORMAT,
    val version: Int = VERSION,
    val exportedAt: Long,
    val profile: UserProfile?,
    val sessions: List<SessionEntity>,
    val sets: List<SetLogEntity>,
    val measurements: List<MeasurementEntity>,
) {
    companion object {
        const val FORMAT = "smart-trainer-backup"
        const val VERSION = 1
    }
}

sealed interface ImportResult {
    data class Ok(val sessions: Int, val sets: Int, val measurements: Int) : ImportResult
    data class Invalid(val reason: String) : ImportResult
}

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: AppRepository,
    private val db: AppDatabase,
) {
    suspend fun buildBackup(): BackupFile = BackupFile(
        exportedAt = System.currentTimeMillis(),
        profile = repo.profile.first(),
        sessions = repo.dao.allSessions(),
        sets = repo.dao.allSets(),
        measurements = repo.dao.allMeasurements(),
    )

    suspend fun exportJson(uri: Uri) = withContext(Dispatchers.IO) {
        val text = AppJson.encodeToString(buildBackup())
        context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) } ?: error("Cannot open output")
    }

    suspend fun exportCsv(uri: Uri) = withContext(Dispatchers.IO) {
        val sessions = repo.dao.allSessions().associateBy { it.id }
        val sb = StringBuilder("date_epoch_ms,session_id,day,exercise_id,exercise_en,set,reps,weight_kg,rir,warmup,pain\n")
        repo.dao.allSets().forEach { s ->
            val name = ExerciseCatalog.get(s.exerciseId)?.name?.en ?: s.exerciseId
            sb.append(listOf(s.completedAt, s.sessionId, sessions[s.sessionId]?.dayName ?: "", s.exerciseId, csv(name), s.setIndex, s.reps, s.weightKg, s.rir ?: "", s.warmup, s.pain).joinToString(",")).append('\n')
        }
        sb.append("\nmeasurement_type,value,date_epoch_ms\n")
        repo.dao.allMeasurements().forEach { m -> sb.append("${m.type},${m.value},${m.takenAt}\n") }
        context.contentResolver.openOutputStream(uri)?.use { it.write(sb.toString().toByteArray()) } ?: error("Cannot open output")
    }

    private fun csv(s: String) = "\"" + s.replace("\"", "\"\"") + "\""

    /** Validates structure, version and value ranges before touching the database. */
    fun validate(text: String): Pair<BackupFile?, String?> {
        if (text.length > 20_000_000) return null to "too_large"
        val b = runCatching { AppJson.decodeFromString<BackupFile>(text) }.getOrElse { return null to "parse" }
        if (b.format != BackupFile.FORMAT) return null to "format"
        if (b.version > BackupFile.VERSION) return null to "version"
        val sessionIds = b.sessions.map { it.id }.toSet()
        if (b.sets.any { it.sessionId !in sessionIds }) return null to "orphan_sets"
        if (b.sets.any { it.reps !in 0..500 || it.weightKg !in 0.0..2000.0 }) return null to "range"
        if (b.measurements.any { it.value !in 0.0..1000.0 }) return null to "range"
        return b to null
    }

    suspend fun importJson(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
            ?: return@withContext ImportResult.Invalid("io")
        val (b, err) = validate(text)
        if (b == null) return@withContext ImportResult.Invalid(err ?: "unknown")
        db.clearAllTables()
        repo.dao.insertSessions(b.sessions.map { if (it.status == "ACTIVE") it.copy(status = "ABANDONED") else it })
        repo.dao.insertSets(b.sets)
        repo.dao.insertMeasurements(b.measurements)
        repo.saveActive(null)
        b.profile?.let { repo.saveProfile(it, regenerate = true) }
        repo.updateSettings { it.copy(onboardingDone = b.profile != null) }
        ImportResult.Ok(b.sessions.size, b.sets.size, b.measurements.size)
    }

    suspend fun deleteEverything() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        repo.clearAll()
        File(context.filesDir, "photos").deleteRecursively()
    }
}
