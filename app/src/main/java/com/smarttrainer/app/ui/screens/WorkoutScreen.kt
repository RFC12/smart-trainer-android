package com.smarttrainer.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.catalog.TechniqueGuide
import com.smarttrainer.app.domain.engine.ProgressionAction
import com.smarttrainer.app.domain.engine.Symptom
import com.smarttrainer.app.domain.engine.SymptomAction
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.ui.Routes
import com.smarttrainer.app.ui.VoiceEvent
import com.smarttrainer.app.ui.WorkoutViewModel
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.EmptyState
import com.smarttrainer.app.ui.components.LinearBar
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.Stepper
import com.smarttrainer.app.ui.formatClock
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.t
import com.smarttrainer.app.ui.theme.Brand

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutScreen(nav: NavController, vm: WorkoutViewModel = hiltViewModel()) {
    val w by vm.active.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()
    val advice by vm.advice.collectAsStateWithLifecycle()
    val lastSets by vm.lastSets.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val safety by vm.safety.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) { if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) }

    vm.restTitle = stringResource(R.string.timer_green)
    vm.restText = stringResource(R.string.notif_rest_done)

    LaunchedEffect(Unit) {
        vm.voiceEvents.collect { (e, n) ->
            val text = when (e) {
                VoiceEvent.START_SET -> context.getString(R.string.voice_start)
                VoiceEvent.REST -> context.getString(R.string.voice_rest, n)
                VoiceEvent.TEN_SECONDS -> context.getString(R.string.voice_ten)
                VoiceEvent.PREPARE -> context.getString(R.string.voice_prepare)
                VoiceEvent.READY -> context.getString(R.string.voice_ready)
                VoiceEvent.DONE -> context.getString(R.string.voice_done)
                VoiceEvent.PAUSED -> context.getString(R.string.paused)
            }
            vm.voice.speak(text)
        }
    }

    val cur = w
    if (cur == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp), verticalArrangement = Arrangement.Center) {
            EmptyState(stringResource(R.string.no_active_title), stringResource(R.string.no_active_body))
            Button({ nav.navigate(Routes.TRAIN) { popUpTo(Routes.HOME) } }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.tab_train)) }
        }
        return
    }

    var showAlternatives by remember { mutableStateOf<Boolean?>(null) } // true = busy machine, false = change
    var showSymptoms by remember { mutableStateOf(false) }
    var showFinish by remember { mutableStateOf(false) }
    var showTechnique by remember { mutableStateOf(false) }
    var confirmAbandon by remember { mutableStateOf(false) }

    val i = cur.currentIndex.coerceIn(0, cur.exercises.lastIndex)
    val pe = cur.exercises[i]
    val ex = ExerciseCatalog.get(pe.exerciseId)
    val allDone = cur.exercises.indices.all { cur.isExerciseDone(it) }
    val done = cur.doneSets[i] ?: 0
    val target = cur.targetSets(i)
    val weight = cur.weights[i] ?: 0.0
    val prev = lastSets[pe.exerciseId].orEmpty()

    var reps by rememberSaveable(i, done) { mutableIntStateOf(prev.getOrNull(done)?.reps?.coerceIn(pe.repMin, pe.repMax) ?: pe.repMax) }
    var rir by rememberSaveable(i, done) { mutableIntStateOf(pe.rir) }
    var bad by rememberSaveable(i, done) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        // Top bar
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_action)) }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.total_time_x, formatClock(cur.elapsedMs(now))), style = MaterialTheme.typography.labelLarge)
                LinearBar(cur.progress)
            }
            IconButton({ vm.togglePause() }) { Icon(if (cur.pausedAt != null) Icons.Default.PlayArrow else Icons.Default.Pause, stringResource(if (cur.pausedAt != null) R.string.resume else R.string.pause)) }
            TextButton({ showFinish = true }) { Text(stringResource(R.string.finish)) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val timer = cur.timer
            if (cur.pausedAt != null) SectionCard(highlight = true) { Text(stringResource(R.string.workout_paused), color = MaterialTheme.colorScheme.primary) }
            if (timer != null) {
                val nextEx = ExerciseCatalog.get(cur.exercises[i].exerciseId)
                val detail = if (cur.exercises[i].durationSeconds > 0) null else stringResource(R.string.next_detail, done + 1, target, pe.repMin, pe.repMax, formatKg(weight))
                TrafficLightTimer(
                    t = timer, now = now, work = cur.timerWork,
                    nextTitle = nextEx?.name?.t(), nextDetail = detail,
                    onPauseResume = { vm.timer { t, n -> if (t.isPaused) t.resume(n) else t.pause(n) } },
                    onAdd = { s -> vm.timer { t, n -> t.add(n, s * 1000L) } },
                    onRestart = { vm.timer { t, n -> t.restart(n) } },
                    onSkip = { if (cur.timerWork) vm.dismissTimer() else vm.timer { t, n -> t.skip(n) } },
                    onContinue = { vm.dismissTimer() },
                )
            } else if (allDone) {
                SectionCard(highlight = true) {
                    Text(stringResource(R.string.all_done_title), style = MaterialTheme.typography.headlineSmall, color = Brand.Green)
                    Text(stringResource(R.string.all_done_body))
                    Button({ showFinish = true }, Modifier.fillMaxWidth().padding(top = 10.dp).height(56.dp)) { Text(stringResource(R.string.finish_workout)) }
                }
            } else if (ex != null) {
                // Current exercise
                SectionCard(highlight = true) {
                    Text(pe.block.label().uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(ex.name.t(), style = MaterialTheme.typography.headlineSmall)
                    Text(ex.equipment.map { it.label() }.joinToString(" + ") + " · " + ex.primary.label(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (pe.durationSeconds == 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.set_x_of_y, done + 1, target), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.target_reps_rir, pe.repMin, pe.repMax, pe.rir) + " · " + stringResource(R.string.rest_s, pe.restSeconds), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        prev.getOrNull(done)?.let { Text(stringResource(R.string.previous_x, formatKg(it.weightKg), it.reps), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
                if (pe.durationSeconds > 0) {
                    SectionCard {
                        Text(stringResource(R.string.duration_s, pe.durationSeconds), style = MaterialTheme.typography.titleLarge)
                        Text(TechniqueGuide.forPattern(ex.pattern).steps.first().t(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button({ vm.startTimed() }, Modifier.weight(1f).height(56.dp)) { Text(stringResource(R.string.start)) }
                            OutlinedButton({ vm.completeTimed() }, Modifier.weight(1f).height(56.dp)) { Text(stringResource(R.string.mark_done)) }
                        }
                    }
                } else {
                    if (pe.warmupSets > 0 && done == 0 && weight > 0) SectionCard {
                        Text(stringResource(R.string.warmup_sets_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.warmup_sets_body, formatKg(weight * 0.5), formatKg(weight * 0.75)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    advice[i]?.takeIf { it.action != ProgressionAction.NO_DATA }?.let { a ->
                        SectionCard {
                            Text(stringResource(R.string.recommendation), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(a.action.label())
                            val s = a.suggestedWeightKg
                            if (s != null && s != weight && a.action in setOf(ProgressionAction.INCREASE, ProgressionAction.DECREASE, ProgressionAction.DELOAD)) {
                                Button({ vm.acceptSuggestion(pe.exerciseId, s) }, Modifier.padding(top = 6.dp)) { Text(stringResource(R.string.apply_x_kg, formatKg(s))) }
                                Text(stringResource(R.string.requires_confirmation), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    SectionCard {
                        if (ex.increment > 0) {
                            Stepper(stringResource(R.string.weight_kg), formatKg(weight), { vm.setWeight(weight - ex.increment) }, { vm.setWeight(weight + ex.increment) })
                            Spacer(Modifier.height(10.dp))
                        }
                        Stepper(stringResource(R.string.reps_done), reps.toString(), { reps = (reps - 1).coerceAtLeast(0) }, { reps = (reps + 1).coerceAtMost(100) })
                        Spacer(Modifier.height(10.dp))
                        Text(stringResource(R.string.rir_question), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ChipGroup((0..4).toList(), setOf(rir), { if (it == 4) "4+" else it.toString() }) { rir = it }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(bad, { bad = it }); Text(stringResource(R.string.technique_was_poor))
                        }
                    }
                    Button(
                        onClick = { vm.completeSet(reps, weight, rir, bad) },
                        enabled = cur.pausedAt == null,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.Yellow, contentColor = Brand.Black),
                    ) { Text(stringResource(R.string.complete_set), style = MaterialTheme.typography.titleMedium) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pe.durationSeconds == 0) {
                        AssistChip({ vm.addSet() }, { Text(stringResource(R.string.add_set)) })
                        AssistChip({ vm.removeSet() }, { Text(stringResource(R.string.remove_set)) })
                    }
                    AssistChip({ showAlternatives = false }, { Text(stringResource(R.string.change_exercise)) })
                    AssistChip({ showAlternatives = true }, { Text(stringResource(R.string.machine_busy)) })
                    AssistChip({ vm.skipExercise() }, { Text(stringResource(R.string.skip_exercise)) })
                    AssistChip({ showTechnique = true }, { Text(stringResource(R.string.view_technique)) })
                    AssistChip({ showSymptoms = true }, { Text(stringResource(R.string.report_discomfort), color = Brand.Red) })
                }
            }
            // Routine overview
            Text(stringResource(R.string.routine_progress), style = MaterialTheme.typography.titleMedium)
            cur.exercises.forEachIndexed { k, p ->
                val e = ExerciseCatalog.get(p.exerciseId) ?: return@forEachIndexed
                val status = when { k in cur.skipped -> "⤼"; cur.isExerciseDone(k) -> "✓"; k == i -> "▶"; else -> "${cur.doneSets[k] ?: 0}/${cur.targetSets(k)}" }
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(status, Modifier.padding(end = 10.dp), color = if (cur.isExerciseDone(k)) Brand.Green else MaterialTheme.colorScheme.primary)
                    Text(e.name.t(), Modifier.weight(1f), color = if (k == i) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                    if (k != i && !cur.isExerciseDone(k)) TextButton({ vm.select(k) }) { Text(stringResource(R.string.go)) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    // ---------- Dialogs
    showAlternatives?.let { busy ->
        val owned = (profile?.equipment ?: Equipment.entries.toSet()) + Equipment.BODYWEIGHT
        val busyEquipment = if (busy && ex != null) ex.equipment - setOf(Equipment.BODYWEIGHT, Equipment.BENCH, Equipment.DUMBBELL) else emptySet()
        val alts = ex?.let { ExerciseCatalog.alternatives(it, owned - busyEquipment, cur.exercises.map { p -> p.exerciseId }.toSet()) }.orEmpty().take(6)
        AlertDialog(
            onDismissRequest = { showAlternatives = null },
            title = { Text(stringResource(if (busy) R.string.machine_busy else R.string.change_exercise)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.alternatives_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (alts.isEmpty()) Text(stringResource(R.string.no_alternatives))
                    alts.forEach { a ->
                        TextButton({ vm.replaceExercise(a.id); showAlternatives = null }, Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(a.name.t(), style = MaterialTheme.typography.titleSmall)
                                Text(a.equipment.map { it.label() }.joinToString(" + "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showAlternatives = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (showTechnique && ex != null) {
        val tech = TechniqueGuide.forPattern(ex.pattern)
        AlertDialog(
            onDismissRequest = { showTechnique = false },
            title = { Text(ex.name.t()) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(tech.setup.t()); Spacer(Modifier.height(6.dp))
                    tech.steps.forEachIndexed { k, s -> Text("${k + 1}. ${s.t()}") }
                    Spacer(Modifier.height(6.dp)); Text(TechniqueGuide.breathing(ex.mechanic).t(), color = MaterialTheme.colorScheme.primary)
                    tech.errors.forEach { Text("• ${it.t()}", color = Brand.Red) }
                    ExerciseIllustration(ex)
                    YouTubeButton(ex)
                }
            },
            confirmButton = { TextButton({ showTechnique = false }) { Text(stringResource(R.string.close)) } },
        )
    }

    if (showSymptoms) {
        var sel by remember { mutableStateOf(setOf<Symptom>()) }
        AlertDialog(
            onDismissRequest = { showSymptoms = false },
            title = { Text(stringResource(R.string.report_discomfort)) },
            text = {
                Column {
                    Text(stringResource(R.string.what_do_you_feel))
                    Spacer(Modifier.height(8.dp))
                    ChipGroup(Symptom.entries, sel, { symptomLabel(it) }) { s -> sel = if (s in sel) sel - s else sel + s }
                }
            },
            confirmButton = { TextButton({ vm.reportSymptoms(sel); showSymptoms = false }, enabled = sel.isNotEmpty()) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton({ showSymptoms = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    safety?.let { out ->
        val emergency = out.action == SymptomAction.STOP_SEEK_CARE
        AlertDialog(
            onDismissRequest = { vm.safety.value = null },
            title = { Text(stringResource(if (emergency) R.string.safety_stop_title else R.string.safety_title), color = if (emergency) Brand.Red else MaterialTheme.colorScheme.onSurface) },
            text = { Text(stringResource(when (out.action) {
                SymptomAction.STOP_SEEK_CARE -> R.string.safety_stop_body
                SymptomAction.STOP_EXERCISE -> R.string.safety_exercise_body
                SymptomAction.REDUCE_LOAD -> R.string.safety_reduce_body
                SymptomAction.CONTINUE_CAREFULLY -> R.string.safety_continue_body
            })) },
            confirmButton = {
                if (emergency) TextButton({ vm.safety.value = null; vm.finish(null, context.getString(R.string.ended_for_safety)) { nav.popBackStack() } }) { Text(stringResource(R.string.end_workout_now)) }
                else TextButton({ vm.safety.value = null }) { Text(stringResource(R.string.understood)) }
            },
            dismissButton = { if (emergency) TextButton({ vm.safety.value = null }) { Text(stringResource(R.string.close)) } },
        )
    }

    if (showFinish) {
        var fatigue by remember { mutableIntStateOf(3) }
        var notes by remember { mutableStateOf("") }
        val doneSets = cur.doneSets.values.sum()
        AlertDialog(
            onDismissRequest = { showFinish = false },
            title = { Text(stringResource(R.string.finish_workout)) },
            text = {
                Column {
                    Text(stringResource(R.string.summary_line, doneSets, formatClock(cur.elapsedMs(now))))
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.fatigue_question))
                    ChipGroup((1..5).toList(), setOf(fatigue), { it.toString() }) { fatigue = it }
                    Text(stringResource(R.string.fatigue_scale), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(notes, { notes = it.take(300) }, label = { Text(stringResource(R.string.how_did_you_feel)) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    TextButton({ showFinish = false; confirmAbandon = true }) { Text(stringResource(R.string.discard_workout), color = Brand.Red) }
                }
            },
            confirmButton = { TextButton({ showFinish = false; vm.finish(fatigue, notes) { nav.popBackStack() } }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton({ showFinish = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (confirmAbandon) AlertDialog(
        onDismissRequest = { confirmAbandon = false },
        title = { Text(stringResource(R.string.discard_workout)) },
        text = { Text(stringResource(R.string.discard_body)) },
        confirmButton = { TextButton({ confirmAbandon = false; vm.abandon { nav.popBackStack() } }) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton({ confirmAbandon = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun symptomLabel(s: Symptom) = stringResource(when (s) {
    Symptom.SHARP_PAIN -> R.string.sym_sharp_pain; Symptom.DIZZINESS -> R.string.sym_dizziness; Symptom.CHEST_PAIN -> R.string.sym_chest_pain
    Symptom.ABNORMAL_BREATHING -> R.string.sym_breathing; Symptom.SUDDEN_WEAKNESS -> R.string.sym_weakness
    Symptom.EXCESSIVE_FATIGUE -> R.string.sym_fatigue; Symptom.MILD_DISCOMFORT -> R.string.sym_mild
})
