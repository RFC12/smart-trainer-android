package com.smarttrainer.app.data.repo

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.db.MeasurementEntity
import com.smarttrainer.app.data.db.SessionEntity
import com.smarttrainer.app.data.db.SetLogEntity
import com.smarttrainer.app.data.db.TrainingDao
import com.smarttrainer.app.domain.engine.ProgressionAdvice
import com.smarttrainer.app.domain.engine.ProgressionEngine
import com.smarttrainer.app.domain.engine.RestTimerState
import com.smarttrainer.app.domain.engine.RoutineGenerator
import com.smarttrainer.app.domain.model.PlannedExercise
import com.smarttrainer.app.domain.model.SetRecord
import com.smarttrainer.app.domain.model.TrainingPlan
import com.smarttrainer.app.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_trainer")

val AppJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

data class Settings(
    val onboardingDone: Boolean = false,
    val darkTheme: Boolean = true,
    val reduceMotion: Boolean = false,
    val voiceEnabled: Boolean = true,
    val voiceRate: Float = 1.0f,
    val voiceVolume: Float = 1.0f,
    val voiceCues: Boolean = true,
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val keepScreenOn: Boolean = true,
    val biometricLock: Boolean = false,
    val reminders: Boolean = false,
    val reminderHour: Int = 18,
    val checkUpdates: Boolean = true,
    val skippedVersion: String = "",
)

@Serializable
data class ActiveWorkout(
    val sessionId: Long,
    val dayIndex: Int,
    val exercises: List<PlannedExercise>,
    val currentIndex: Int = 0,
    /** exercise index -> completed working sets */
    val doneSets: Map<Int, Int> = emptyMap(),
    /** exercise index -> extra sets added (+) or removed (-) */
    val setDelta: Map<Int, Int> = emptyMap(),
    /** exercise index -> current working weight */
    val weights: Map<Int, Double> = emptyMap(),
    val skipped: Set<Int> = emptySet(),
    val timer: RestTimerState? = null,
    /** True when the running timer is a timed work block (warm-up, cardio, mobility), not a rest. */
    val timerWork: Boolean = false,
    val startedAt: Long,
    val pausedAt: Long? = null,
    val pausedTotalMs: Long = 0,
) {
    fun targetSets(i: Int): Int = (exercises[i].sets + (setDelta[i] ?: 0)).coerceAtLeast(1)
    fun isExerciseDone(i: Int): Boolean = i in skipped || (doneSets[i] ?: 0) >= targetSets(i)
    val progress: Float get() = if (exercises.isEmpty()) 0f else exercises.indices.count { isExerciseDone(it) }.toFloat() / exercises.size
    fun elapsedMs(now: Long): Long = ((pausedAt ?: now) - startedAt - pausedTotalMs).coerceAtLeast(0)
}

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    val dao: TrainingDao,
) {
    private val store = context.dataStore
    private val generator = RoutineGenerator()

    private object K {
        val onboarding = booleanPreferencesKey("onboarding_done")
        val dark = booleanPreferencesKey("dark")
        val reduceMotion = booleanPreferencesKey("reduce_motion")
        val voice = booleanPreferencesKey("voice")
        val voiceRate = floatPreferencesKey("voice_rate")
        val voiceVolume = floatPreferencesKey("voice_volume")
        val voiceCues = booleanPreferencesKey("voice_cues")
        val sound = booleanPreferencesKey("sound")
        val vibration = booleanPreferencesKey("vibration")
        val keepOn = booleanPreferencesKey("keep_on")
        val biometric = booleanPreferencesKey("biometric")
        val reminders = booleanPreferencesKey("reminders")
        val reminderHour = intPreferencesKey("reminder_hour")
        val checkUpdates = booleanPreferencesKey("check_updates")
        val skipped = stringPreferencesKey("skipped_version")
        val profile = stringPreferencesKey("profile_json")
        val plan = stringPreferencesKey("plan_json")
        val nextDay = intPreferencesKey("next_day")
        val active = stringPreferencesKey("active_workout_json")
        val acceptedWeights = stringPreferencesKey("accepted_weights_json")
        val schedule = stringPreferencesKey("schedule_json")
    }

    val settings: Flow<Settings> = store.data.map { p ->
        Settings(
            onboardingDone = p[K.onboarding] ?: false,
            darkTheme = p[K.dark] ?: true,
            reduceMotion = p[K.reduceMotion] ?: false,
            voiceEnabled = p[K.voice] ?: true,
            voiceRate = p[K.voiceRate] ?: 1f,
            voiceVolume = p[K.voiceVolume] ?: 1f,
            voiceCues = p[K.voiceCues] ?: true,
            sound = p[K.sound] ?: true,
            vibration = p[K.vibration] ?: true,
            keepScreenOn = p[K.keepOn] ?: true,
            biometricLock = p[K.biometric] ?: false,
            reminders = p[K.reminders] ?: false,
            reminderHour = p[K.reminderHour] ?: 18,
            checkUpdates = p[K.checkUpdates] ?: true,
            skippedVersion = p[K.skipped] ?: "",
        )
    }

    suspend fun updateSettings(transform: (Settings) -> Settings) {
        val s = transform(settings.first())
        store.edit { p ->
            p[K.onboarding] = s.onboardingDone; p[K.dark] = s.darkTheme; p[K.reduceMotion] = s.reduceMotion
            p[K.voice] = s.voiceEnabled; p[K.voiceRate] = s.voiceRate; p[K.voiceVolume] = s.voiceVolume
            p[K.voiceCues] = s.voiceCues; p[K.sound] = s.sound; p[K.vibration] = s.vibration
            p[K.keepOn] = s.keepScreenOn; p[K.biometric] = s.biometricLock; p[K.reminders] = s.reminders
            p[K.reminderHour] = s.reminderHour
            p[K.checkUpdates] = s.checkUpdates; p[K.skipped] = s.skippedVersion
        }
    }

    val profile: Flow<UserProfile?> = store.data.map { p -> p[K.profile]?.let { runCatching { AppJson.decodeFromString<UserProfile>(it) }.getOrNull() } }
    val plan: Flow<TrainingPlan?> = store.data.map { p -> p[K.plan]?.let { runCatching { AppJson.decodeFromString<TrainingPlan>(it) }.getOrNull() } }
    val nextDayIndex: Flow<Int> = store.data.map { it[K.nextDay] ?: 0 }
    val activeWorkout: Flow<ActiveWorkout?> = store.data.map { p -> p[K.active]?.let { runCatching { AppJson.decodeFromString<ActiveWorkout>(it) }.getOrNull() } }

    /** weekday (1..7) -> plan day index; overrides the default mapping. */
    val schedule: Flow<Map<Int, Int>> = store.data.map { p ->
        p[K.schedule]?.let { runCatching { AppJson.decodeFromString<Map<Int, Int>>(it) }.getOrNull() } ?: emptyMap()
    }

    suspend fun saveSchedule(map: Map<Int, Int>) = store.edit { it[K.schedule] = AppJson.encodeToString(map) }

    suspend fun saveProfile(profile: UserProfile, regenerate: Boolean = true) {
        store.edit { p ->
            p[K.profile] = AppJson.encodeToString(profile)
            if (regenerate) {
                p[K.plan] = AppJson.encodeToString(generator.generate(profile))
                p[K.nextDay] = 0
                p.remove(K.schedule)
            }
        }
        dao.insertMeasurement(MeasurementEntity(type = "WEIGHT", value = profile.weightKg, takenAt = System.currentTimeMillis()))
    }

    suspend fun regeneratePlan() {
        val p = profile.first() ?: return
        store.edit { it[K.plan] = AppJson.encodeToString(generator.generate(p)); it[K.nextDay] = 0 }
    }

    suspend fun savePlan(plan: TrainingPlan) = store.edit { it[K.plan] = AppJson.encodeToString(plan) }

    suspend fun setNextDay(i: Int) = store.edit { it[K.nextDay] = i }

    suspend fun saveActive(w: ActiveWorkout?) = store.edit { p ->
        if (w == null) p.remove(K.active) else p[K.active] = AppJson.encodeToString(w)
    }

    suspend fun startWorkout(dayIndex: Int): ActiveWorkout? {
        activeWorkout.first()?.let { return it }
        val plan = plan.first() ?: return null
        val day = plan.days.getOrNull(dayIndex) ?: return null
        val now = System.currentTimeMillis()
        val id = dao.insertSession(SessionEntity(dayIndex = dayIndex, dayName = day.nameKey.name, startedAt = now))
        val weights = mutableMapOf<Int, Double>()
        day.exercises.forEachIndexed { i, pe ->
            lastWeight(pe.exerciseId)?.let { weights[i] = it }
            acceptedWeight(pe.exerciseId)?.let { weights[i] = it }
        }
        val w = ActiveWorkout(sessionId = id, dayIndex = dayIndex, exercises = day.exercises, weights = weights, startedAt = now)
        saveActive(w)
        return w
    }

    suspend fun finishWorkout(w: ActiveWorkout, fatigue: Int?, notes: String) {
        dao.session(w.sessionId)?.let {
            dao.updateSession(it.copy(endedAt = System.currentTimeMillis(), status = "DONE", fatigue = fatigue, notes = notes))
        }
        val plan = plan.first()
        if (plan != null) setNextDay((w.dayIndex + 1) % plan.days.size)
        saveActive(null)
    }

    suspend fun abandonWorkout(w: ActiveWorkout) {
        dao.session(w.sessionId)?.let { dao.updateSession(it.copy(endedAt = System.currentTimeMillis(), status = "ABANDONED")) }
        saveActive(null)
    }

    suspend fun lastWeight(exerciseId: String): Double? = dao.recentSetsForExercise(exerciseId).firstOrNull()?.weightKg

    private suspend fun acceptedWeights(): Map<String, Double> = store.data.first()[K.acceptedWeights]
        ?.let { runCatching { AppJson.decodeFromString<Map<String, Double>>(it) }.getOrNull() } ?: emptyMap()

    suspend fun acceptedWeight(exerciseId: String): Double? = acceptedWeights()[exerciseId]

    /** Applied only after the user confirms a progression suggestion. */
    suspend fun acceptWeight(exerciseId: String, kg: Double) {
        val m = acceptedWeights().toMutableMap(); m[exerciseId] = kg
        store.edit { it[K.acceptedWeights] = AppJson.encodeToString(m.toMap()) }
    }

    suspend fun progressionFor(pe: PlannedExercise): ProgressionAdvice {
        val ex = ExerciseCatalog.get(pe.exerciseId)
        val sets = dao.recentSetsForExercise(pe.exerciseId)
        val sessions = sets.groupBy { it.sessionId }.values.map { list ->
            list.map { SetRecord(it.reps, it.weightKg, it.rir, it.pain, it.badTechnique) }
        }
        return ProgressionEngine.advise(sessions, pe.repMin, pe.repMax, ex?.increment ?: 2.5)
    }

    suspend fun logSet(sessionId: Long, exerciseId: String, setIndex: Int, reps: Int, weight: Double, rir: Int?, pain: Boolean, bad: Boolean): Long =
        dao.insertSet(SetLogEntity(sessionId = sessionId, exerciseId = exerciseId, setIndex = setIndex, reps = reps, weightKg = weight, rir = rir, pain = pain, badTechnique = bad, completedAt = System.currentTimeMillis()))

    suspend fun addMeasurement(type: String, value: Double, at: Long = System.currentTimeMillis()) =
        dao.insertMeasurement(MeasurementEntity(type = type, value = value, takenAt = at))

    suspend fun clearAll() {
        store.edit { it.clear() }
    }
}
