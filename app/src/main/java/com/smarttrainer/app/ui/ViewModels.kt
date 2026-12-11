package com.smarttrainer.app.ui

import android.content.Context
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.db.MeasurementEntity
import com.smarttrainer.app.data.db.PhotoEntity
import com.smarttrainer.app.data.db.SessionEntity
import com.smarttrainer.app.data.db.SetLogEntity
import com.smarttrainer.app.data.repo.ActiveWorkout
import com.smarttrainer.app.data.repo.AppRepository
import com.smarttrainer.app.data.repo.BackupManager
import com.smarttrainer.app.data.repo.ImportResult
import com.smarttrainer.app.data.repo.Settings
import com.smarttrainer.app.domain.engine.ProgressionAdvice
import com.smarttrainer.app.domain.engine.RecoveryEstimator
import com.smarttrainer.app.domain.engine.RecoveryStatus
import com.smarttrainer.app.domain.engine.RestCalculator
import com.smarttrainer.app.domain.engine.RestTimerState
import com.smarttrainer.app.domain.engine.RoutineGenerator
import com.smarttrainer.app.domain.engine.SafetyRules
import com.smarttrainer.app.domain.engine.Symptom
import com.smarttrainer.app.domain.engine.SymptomAction
import com.smarttrainer.app.domain.engine.TimerPhase
import com.smarttrainer.app.domain.model.Exercise
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.PlannedExercise
import com.smarttrainer.app.domain.model.Reason
import com.smarttrainer.app.domain.model.TrainingPlan
import com.smarttrainer.app.domain.model.UserProfile
import com.smarttrainer.app.platform.Feedback
import com.smarttrainer.app.platform.Notifications
import com.smarttrainer.app.platform.VoiceCoach
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import javax.inject.Inject

private fun <T> kotlinx.coroutines.flow.Flow<T>.state(vm: ViewModel, initial: T): StateFlow<T> =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

// ------------------------------------------------------------------ Onboarding / profile edit
@HiltViewModel
class OnboardingViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val draft = MutableStateFlow(UserProfile())
    private var loaded = false

    fun load() {
        if (loaded) return
        loaded = true
        viewModelScope.launch { repo.profile.first()?.let { draft.value = it } }
    }

    fun update(f: (UserProfile) -> UserProfile) { draft.value = f(draft.value) }

    fun save(onDone: () -> Unit) = viewModelScope.launch {
        repo.saveProfile(draft.value, regenerate = true)
        repo.updateSettings { it.copy(onboardingDone = true) }
        onDone()
    }
}

// ------------------------------------------------------------------ Home
data class HomeState(
    val profile: UserProfile? = null,
    val plan: TrainingPlan? = null,
    val nextDay: Int = 0,
    val sessions: List<SessionEntity> = emptyList(),
    val weights: List<MeasurementEntity> = emptyList(),
    val recovery: Map<Muscle, RecoveryStatus> = emptyMap(),
    val active: ActiveWorkout? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val state: StateFlow<HomeState> = combine(
        combine(repo.profile, repo.plan, repo.nextDayIndex) { a, b, c -> Triple(a, b, c) },
        repo.dao.observeDoneSessions(),
        repo.dao.observeMeasurements(),
        repo.dao.observeAllWorkingSets(),
        repo.activeWorkout,
    ) { (profile, plan, next), sessions, meas, sets, active ->
        HomeState(profile, plan, next, sessions, meas.filter { it.type == "WEIGHT" }, recoveryMap(sets, System.currentTimeMillis()), active)
    }.state(this, HomeState())

    fun start(dayIndex: Int, then: () -> Unit) = viewModelScope.launch { repo.startWorkout(dayIndex); then() }
}

fun recoveryLoads(sets: List<SetLogEntity>, now: Long): Map<Muscle, RecoveryEstimator.MuscleLoad> {
    val out = mutableMapOf<Muscle, RecoveryEstimator.MuscleLoad>()
    val window = now - 72 * 3_600_000L
    sets.forEach { s ->
        val e = ExerciseCatalog.get(s.exerciseId) ?: return@forEach
        if (e.mechanic == Mechanic.CARDIO || e.mechanic == Mechanic.MOBILITY) return@forEach
        (listOf(e.primary to 1.0) + e.secondary.map { it to 0.5 }).forEach { (m, w) ->
            val prev = out[m]
            val add = if (s.completedAt >= window) w else 0.0
            out[m] = RecoveryEstimator.MuscleLoad(maxOf(prev?.lastTrainedAt ?: 0L, s.completedAt), (prev?.setsLast72h ?: 0.0) + add)
        }
    }
    return out
}

fun recoveryMap(sets: List<SetLogEntity>, now: Long): Map<Muscle, RecoveryStatus> {
    val loads = recoveryLoads(sets, now)
    return Muscle.entries.associateWith { RecoveryEstimator.status(loads[it], now) }
}

// ------------------------------------------------------------------ Train / plan / calendar
@HiltViewModel
class TrainViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val plan = repo.plan.state(this, null)
    val profile = repo.profile.state(this, null)
    val nextDay = repo.nextDayIndex.state(this, 0)
    val schedule = repo.schedule.state(this, emptyMap())
    val sessions = repo.dao.observeDoneSessions().state(this, emptyList())
    val active = repo.activeWorkout.state(this, null)

    fun regenerate() = viewModelScope.launch { repo.regeneratePlan() }
    fun setNext(i: Int) = viewModelScope.launch { repo.setNextDay(i) }
    fun start(i: Int, then: () -> Unit) = viewModelScope.launch { repo.startWorkout(i); then() }

    /** Effective weekday -> day index mapping: explicit overrides, else profile training days in order. */
    fun effectiveSchedule(p: UserProfile?, plan: TrainingPlan?, overrides: Map<Int, Int>): Map<Int, Int> {
        if (plan == null) return emptyMap()
        if (overrides.isNotEmpty()) return overrides
        val days = (p?.trainingDays ?: emptySet()).sorted()
        return days.mapIndexedNotNull { i, d -> if (i < plan.days.size) d to i else null }.toMap()
    }

    fun moveDay(fromWeekday: Int, toWeekday: Int) = viewModelScope.launch {
        val cur = effectiveSchedule(profile.value, plan.value, schedule.value).toMutableMap()
        val idx = cur.remove(fromWeekday) ?: return@launch
        val displaced = cur[toWeekday]
        cur[toWeekday] = idx
        if (displaced != null) cur[fromWeekday] = displaced
        repo.saveSchedule(cur)
    }
}

// ------------------------------------------------------------------ Exercises & detail
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExercisesViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val query = MutableStateFlow("")
    val muscle = MutableStateFlow<Muscle?>(null)
    val onlyMine = MutableStateFlow(false)
    val profile = repo.profile.state(this, null)
    val recovery = repo.dao.observeAllWorkingSets().state(this, emptyList())

    val results: StateFlow<List<Exercise>> = combine(query, muscle, onlyMine, repo.profile) { q, m, mine, p ->
        ExerciseCatalog.search(q).filter { e ->
            (m == null || e.primary == m || m in e.secondary) && (!mine || p == null || e.isAvailable(p.equipment + com.smarttrainer.app.domain.model.Equipment.BODYWEIGHT))
        }
    }.state(this, ExerciseCatalog.all)

    private val detailId = MutableStateFlow("")
    fun select(id: String) { detailId.value = id }
    val history: StateFlow<List<SetLogEntity>> = detailId.flatMapLatest { id ->
        if (id.isBlank()) flowOf(emptyList()) else kotlinx.coroutines.flow.flow { emit(repo.dao.recentSetsForExercise(id)) }
    }.state(this, emptyList())
}

// ------------------------------------------------------------------ Live workout
enum class VoiceEvent { START_SET, REST, TEN_SECONDS, PREPARE, READY, DONE, PAUSED }

data class SafetyOutcome(val action: SymptomAction)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repo: AppRepository,
    val voice: VoiceCoach,
    @ApplicationContext private val app: Context,
) : ViewModel() {
    val active = repo.activeWorkout.state(this, null)
    val settings = repo.settings.state(this, Settings())
    val profile = repo.profile.state(this, null)
    val now = MutableStateFlow(System.currentTimeMillis())
    val advice = MutableStateFlow<Map<Int, ProgressionAdvice>>(emptyMap())
    val lastSets = MutableStateFlow<Map<String, List<SetLogEntity>>>(emptyMap())
    val sessionSets: StateFlow<List<SetLogEntity>> = repo.activeWorkout.flatMapLatest { w ->
        if (w == null) flowOf(emptyList()) else repo.dao.observeSetsForSession(w.sessionId)
    }.state(this, emptyList())

    private val _voice = Channel<Pair<VoiceEvent, Int>>(Channel.BUFFERED)
    val voiceEvents = _voice.receiveAsFlow()
    val safety = MutableStateFlow<SafetyOutcome?>(null)
    private var lastPhase: TimerPhase? = null
    private var tenSpoken = false

    init {
        viewModelScope.launch {
            while (isActive) {
                val t = System.currentTimeMillis()
                now.value = t
                active.value?.timer?.let { onTick(it, t) }
                delay(200)
            }
        }
        viewModelScope.launch {
            repo.activeWorkout.first()?.let { loadAdvice(it) }
        }
    }

    private suspend fun loadAdvice(w: ActiveWorkout) {
        val map = mutableMapOf<Int, ProgressionAdvice>()
        val last = mutableMapOf<String, List<SetLogEntity>>()
        w.exercises.forEachIndexed { i, pe ->
            if (pe.durationSeconds == 0) {
                map[i] = repo.progressionFor(pe)
                val recent = repo.dao.recentSetsForExercise(pe.exerciseId)
                val sid = recent.firstOrNull()?.sessionId
                last[pe.exerciseId] = recent.filter { it.sessionId == sid }.sortedBy { it.setIndex }
            }
        }
        advice.value = map; lastSets.value = last
    }

    private fun onTick(t: RestTimerState, nowMs: Long) {
        val phase = t.phase(nowMs)
        val s = settings.value
        if (phase != lastPhase) {
            when (phase) {
                TimerPhase.YELLOW -> if (lastPhase == TimerPhase.RED) {
                    if (s.vibration) Feedback.vibrate(app, false)
                    _voice.trySend(VoiceEvent.PREPARE to 0)
                }
                TimerPhase.GREEN -> if (lastPhase != null) {
                    if (s.vibration) Feedback.vibrate(app, true)
                    if (s.sound) Feedback.beep()
                    _voice.trySend(VoiceEvent.READY to 0)
                }
                TimerPhase.RED -> tenSpoken = false
            }
            lastPhase = phase
        }
        if (!tenSpoken && phase != TimerPhase.GREEN && !t.isPaused && t.remainingMs(nowMs) in 9_000..10_200 && t.totalMs > 20_000) {
            tenSpoken = true; _voice.trySend(VoiceEvent.TEN_SECONDS to 0)
        }
    }

    private fun update(f: (ActiveWorkout) -> ActiveWorkout) = viewModelScope.launch {
        val w = repo.activeWorkout.first() ?: return@launch
        repo.saveActive(f(w))
    }

    private fun setTimer(w: ActiveWorkout, t: RestTimerState?, work: Boolean, title: String, text: String): ActiveWorkout {
        if (t == null || t.isPaused) Notifications.cancelRestDone(app)
        else Notifications.scheduleRestDone(app, t.remainingMs(System.currentTimeMillis()), title, text)
        lastPhase = t?.phase(System.currentTimeMillis())
        return w.copy(timer = t, timerWork = work)
    }

    var restTitle = ""; var restText = ""

    fun completeSet(reps: Int, weight: Double, rir: Int?, badTechnique: Boolean) = viewModelScope.launch {
        val w = repo.activeWorkout.first() ?: return@launch
        val i = w.currentIndex
        val pe = w.exercises[i]
        val ex = ExerciseCatalog.get(pe.exerciseId) ?: return@launch
        val done = (w.doneSets[i] ?: 0)
        repo.logSet(w.sessionId, pe.exerciseId, done + 1, reps, weight, rir, pain = false, bad = badTechnique)
        val prevReps = sessionSets.value.filter { it.exerciseId == pe.exerciseId }.maxByOrNull { it.completedAt }?.reps
        val p = profile.value
        val rest = if (p != null) RestCalculator.adaptiveRest(ex.mechanic, p.goal, pe.repMax, p.experience, rir, repDrop = (prevReps ?: reps) - reps)
        else pe.restSeconds
        var nw = w.copy(doneSets = w.doneSets + (i to done + 1), weights = w.weights + (i to weight))
        if (nw.isExerciseDone(i)) nw = nw.copy(currentIndex = nextIndex(nw, i))
        val finished = nw.exercises.indices.all { nw.isExerciseDone(it) }
        nw = if (finished) setTimer(nw, null, false, "", "")
        else setTimer(nw, RestTimerState.start(System.currentTimeMillis(), rest), false, restTitle, restText)
        repo.saveActive(nw)
        _voice.trySend((if (finished) VoiceEvent.DONE else VoiceEvent.REST) to rest)
    }

    private fun nextIndex(w: ActiveWorkout, from: Int): Int {
        val n = w.exercises.size
        for (k in 1..n) { val j = (from + k) % n; if (!w.isExerciseDone(j)) return j }
        return from
    }

    /** Timed items (warm-up cardio, mobility, cool-down). */
    fun startTimed() = update { w ->
        val pe = w.exercises[w.currentIndex]
        _voice.trySend(VoiceEvent.START_SET to 0)
        setTimer(w, RestTimerState.start(System.currentTimeMillis(), pe.durationSeconds), true, restTitle, restText)
    }

    fun completeTimed() = update { w ->
        val i = w.currentIndex
        var nw = w.copy(doneSets = w.doneSets + (i to w.targetSets(i)))
        nw = nw.copy(currentIndex = nextIndex(nw, i))
        setTimer(nw, null, false, "", "")
    }

    fun select(i: Int) = update { it.copy(currentIndex = i) }
    fun skipExercise() = update { w -> val nw = w.copy(skipped = w.skipped + w.currentIndex); setTimer(nw.copy(currentIndex = nextIndex(nw, w.currentIndex)), null, false, "", "") }
    fun addSet() = update { w -> w.copy(setDelta = w.setDelta + (w.currentIndex to ((w.setDelta[w.currentIndex] ?: 0) + 1))) }
    fun removeSet() = update { w ->
        val i = w.currentIndex
        if (w.targetSets(i) <= 1) w else w.copy(setDelta = w.setDelta + (i to ((w.setDelta[i] ?: 0) - 1)))
    }
    fun setWeight(kg: Double) = update { w -> w.copy(weights = w.weights + (w.currentIndex to kg.coerceAtLeast(0.0))) }

    fun replaceExercise(newId: String) = update { w ->
        val i = w.currentIndex
        val old = w.exercises[i]
        val list = w.exercises.toMutableList()
        list[i] = old.copy(exerciseId = newId, reasons = (old.reasons + Reason.EQUIPMENT_SUBSTITUTE).distinct())
        viewModelScope.launch {
            val lastW = repo.lastWeight(newId)
            repo.activeWorkout.first()?.let { cur -> repo.saveActive(cur.copy(weights = if (lastW != null) cur.weights + (i to lastW) else cur.weights - i)) }
            loadAdvice(repo.activeWorkout.first() ?: return@launch)
        }
        w.copy(exercises = list)
    }

    fun togglePause() = update { w ->
        val t = System.currentTimeMillis()
        if (w.pausedAt == null) { _voice.trySend(VoiceEvent.PAUSED to 0); setTimer(w.copy(pausedAt = t), w.timer?.pause(t), w.timerWork, restTitle, restText) }
        else setTimer(w.copy(pausedAt = null, pausedTotalMs = w.pausedTotalMs + (t - w.pausedAt)), w.timer?.resume(t), w.timerWork, restTitle, restText)
    }

    fun timer(op: (RestTimerState, Long) -> RestTimerState?) = update { w ->
        val t = w.timer ?: return@update w
        setTimer(w, op(t, System.currentTimeMillis()), w.timerWork, restTitle, restText)
    }

    fun dismissTimer() = update { w ->
        if (w.timerWork) {
            val i = w.currentIndex
            var nw = w.copy(doneSets = w.doneSets + (i to w.targetSets(i)))
            nw = nw.copy(currentIndex = nextIndex(nw, i))
            setTimer(nw, null, false, "", "")
        } else setTimer(w, null, false, "", "")
    }

    fun reportSymptoms(symptoms: Set<Symptom>) = viewModelScope.launch {
        val w = repo.activeWorkout.first() ?: return@launch
        val action = SafetyRules.actionFor(symptoms)
        val i = w.currentIndex
        val pe = w.exercises[i]
        if (action != SymptomAction.CONTINUE_CAREFULLY && pe.durationSeconds == 0) {
            // A pain-flagged entry blocks automatic load progression for this exercise.
            repo.logSet(w.sessionId, pe.exerciseId, (w.doneSets[i] ?: 0) + 1, 0, w.weights[i] ?: 0.0, null, pain = true, bad = false)
        }
        when (action) {
            SymptomAction.STOP_EXERCISE -> repo.saveActive(setTimer(w.copy(skipped = w.skipped + i, currentIndex = nextIndex(w.copy(skipped = w.skipped + i), i)), null, false, "", ""))
            SymptomAction.REDUCE_LOAD -> {
                val cur = w.weights[i] ?: 0.0
                repo.saveActive(w.copy(weights = w.weights + (i to (cur * 0.9)), setDelta = w.setDelta + (i to ((w.setDelta[i] ?: 0) - 1))))
            }
            else -> Unit
        }
        safety.value = SafetyOutcome(action)
    }

    fun finish(fatigue: Int?, notes: String, then: () -> Unit) = viewModelScope.launch {
        val w = repo.activeWorkout.first() ?: return@launch then()
        Notifications.cancelRestDone(app)
        repo.finishWorkout(w, fatigue, notes)
        _voice.trySend(VoiceEvent.DONE to 0)
        then()
    }

    fun abandon(then: () -> Unit) = viewModelScope.launch {
        repo.activeWorkout.first()?.let { repo.abandonWorkout(it) }
        Notifications.cancelRestDone(app)
        then()
    }

    fun acceptSuggestion(exerciseId: String, kg: Double) = viewModelScope.launch {
        repo.acceptWeight(exerciseId, kg)
        update { w -> w.copy(weights = w.weights + (w.currentIndex to kg)) }
    }
}

// ------------------------------------------------------------------ Standalone timer
@HiltViewModel
class StandaloneTimerViewModel @Inject constructor(private val repo: AppRepository, @ApplicationContext private val app: Context) : ViewModel() {
    val timer = MutableStateFlow<RestTimerState?>(null)
    val now = MutableStateFlow(System.currentTimeMillis())
    val settings = repo.settings.state(this, Settings())
    private var lastPhase: TimerPhase? = null
    init {
        viewModelScope.launch {
            while (isActive) {
                now.value = System.currentTimeMillis()
                timer.value?.let { t ->
                    val ph = t.phase(now.value)
                    if (ph != lastPhase && lastPhase != null) {
                        if (ph == TimerPhase.YELLOW && settings.value.vibration) Feedback.vibrate(app, false)
                        if (ph == TimerPhase.GREEN) { if (settings.value.vibration) Feedback.vibrate(app, true); if (settings.value.sound) Feedback.beep() }
                    }
                    lastPhase = ph
                }
                delay(200)
            }
        }
    }
    fun start(seconds: Int) { lastPhase = null; timer.value = RestTimerState.start(System.currentTimeMillis(), seconds) }
    fun op(f: (RestTimerState, Long) -> RestTimerState?) { timer.value = timer.value?.let { f(it, System.currentTimeMillis()) } }
}

// ------------------------------------------------------------------ Progress
enum class Range(val days: Int) { D7(7), D30(30), D90(90), D180(180), Y1(365), ALL(100_000) }

@HiltViewModel
class ProgressViewModel @Inject constructor(private val repo: AppRepository, @ApplicationContext private val app: Context) : ViewModel() {
    val range = MutableStateFlow(Range.D30)
    val customStart = MutableStateFlow<Long?>(null)
    val measurements = repo.dao.observeMeasurements().state(this, emptyList())
    val sets = repo.dao.observeAllWorkingSets().state(this, emptyList())
    val sessions = repo.dao.observeDoneSessions().state(this, emptyList())
    val photos = repo.dao.observePhotos().state(this, emptyList())
    val profile = repo.profile.state(this, null)
    val plan = repo.plan.state(this, null)

    fun since(): Long = customStart.value ?: (System.currentTimeMillis() - range.value.days * 86_400_000L)

    fun addMeasurement(type: String, value: Double) = viewModelScope.launch { repo.addMeasurement(type, value) }
    fun deleteMeasurement(id: Long) = viewModelScope.launch { repo.dao.deleteMeasurement(id) }

    /** Copies a picked image into app-private storage; nothing leaves the device. */
    fun addPhoto(uri: Uri) = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        val dir = File(app.filesDir, "photos").apply { mkdirs() }
        val name = "p_${System.currentTimeMillis()}.jpg"
        app.contentResolver.openInputStream(uri)?.use { input -> File(dir, name).outputStream().use { input.copyTo(it) } } ?: return@launch
        repo.dao.insertPhoto(PhotoEntity(fileName = name, takenAt = System.currentTimeMillis()))
    }

    fun deletePhoto(p: PhotoEntity) = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        File(File(app.filesDir, "photos"), p.fileName).delete(); repo.dao.deletePhoto(p.id)
    }

    fun photoFile(p: PhotoEntity) = File(File(app.filesDir, "photos"), p.fileName)
}

// ------------------------------------------------------------------ Profile, settings, gym, data
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: AppRepository,
    private val backup: BackupManager,
    val voice: VoiceCoach,
    @ApplicationContext private val app: Context,
) : ViewModel() {
    val settings = repo.settings.state(this, Settings())
    val profile = repo.profile.state(this, null)
    val message = MutableStateFlow<String?>(null)
    val update = MutableStateFlow<com.smarttrainer.app.platform.UpdateResult?>(null)
    private var autoChecked = false

    /** Runs once per process on launch when enabled; manual checks always report a result. */
    fun checkForUpdates(manual: Boolean) = viewModelScope.launch {
        val s = repo.settings.first()
        if (!manual && (!s.checkUpdates || autoChecked)) return@launch
        autoChecked = true
        val r = com.smarttrainer.app.platform.UpdateChecker.check(com.smarttrainer.app.BuildConfig.VERSION_NAME)
        if (!manual && (r !is com.smarttrainer.app.platform.UpdateResult.Available || r.info.version == s.skippedVersion)) return@launch
        update.value = r
    }

    fun skipVersion(v: String) = viewModelScope.launch { repo.updateSettings { it.copy(skippedVersion = v) }; update.value = null }

    fun updateSettings(f: (Settings) -> Settings) = viewModelScope.launch {
        val before = settings.value
        repo.updateSettings(f)
        val after = repo.settings.first()
        if (after.reminders != before.reminders || after.reminderHour != before.reminderHour) {
            if (after.reminders) Notifications.scheduleReminder(app, after.reminderHour) else Notifications.cancelReminder(app)
        }
    }

    fun setLanguage(tag: String?) {
        AppCompatDelegate.setApplicationLocales(if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag))
        voice.applyLocale()
    }

    fun currentLanguageTag(): String? = AppCompatDelegate.getApplicationLocales().get(0)?.language

    fun saveProfile(p: UserProfile, regenerate: Boolean) = viewModelScope.launch { repo.saveProfile(p, regenerate) }

    fun exportJson(uri: Uri) = viewModelScope.launch { message.value = runCatching { backup.exportJson(uri) }.fold({ "export_ok" }, { "export_fail" }) }
    fun exportCsv(uri: Uri) = viewModelScope.launch { message.value = runCatching { backup.exportCsv(uri) }.fold({ "export_ok" }, { "export_fail" }) }
    fun importJson(uri: Uri) = viewModelScope.launch {
        message.value = when (val r = runCatching { backup.importJson(uri) }.getOrElse { ImportResult.Invalid("io") }) {
            is ImportResult.Ok -> "import_ok"
            is ImportResult.Invalid -> "import_invalid:${r.reason}"
        }
    }
    fun deleteAll(then: () -> Unit) = viewModelScope.launch { backup.deleteEverything(); setLanguage(null); then() }
}

fun weekStart(now: Long = System.currentTimeMillis()): Long = Calendar.getInstance().apply {
    timeInMillis = now; firstDayOfWeek = Calendar.MONDAY
    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    if (timeInMillis > now) add(Calendar.WEEK_OF_YEAR, -1)
}.timeInMillis

fun isoWeekday(epoch: Long = System.currentTimeMillis()): Int {
    val d = Calendar.getInstance().apply { timeInMillis = epoch }.get(Calendar.DAY_OF_WEEK)
    return if (d == Calendar.SUNDAY) 7 else d - 1
}

fun weeklyVolume(plan: TrainingPlan?) = plan?.let { RoutineGenerator.weeklyVolume(it) } ?: emptyMap()
fun plannedOf(plan: TrainingPlan?, i: Int): List<PlannedExercise> = plan?.days?.getOrNull(i)?.exercises ?: emptyList()
