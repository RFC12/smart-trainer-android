package com.smarttrainer.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.catalog.TechniqueGuide
import com.smarttrainer.app.domain.engine.ProgressionEngine
import com.smarttrainer.app.domain.engine.RecoveryEstimator
import com.smarttrainer.app.domain.engine.RecoveryStatus
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Exercise
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.SetRecord
import com.smarttrainer.app.ui.ExercisesViewModel
import com.smarttrainer.app.ui.Routes
import com.smarttrainer.app.ui.components.AnatomyMap
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.EmptyState
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.recoveryLoads
import com.smarttrainer.app.ui.recoveryMap
import com.smarttrainer.app.ui.t
import com.smarttrainer.app.ui.theme.Brand
import java.text.DateFormat
import java.util.Date

fun recoveryColor(s: RecoveryStatus): Color = when (s) {
    RecoveryStatus.NO_DATA -> Color(0xFF4A4A4A)
    RecoveryStatus.RECENT -> Brand.Yellow
    RecoveryStatus.HIGH_FATIGUE -> Brand.Red
    RecoveryStatus.READY -> Brand.Green
}

@Composable
fun ExercisesScreen(nav: NavController, vm: ExercisesViewModel = hiltViewModel()) {
    val q by vm.query.collectAsStateWithLifecycle()
    val muscle by vm.muscle.collectAsStateWithLifecycle()
    val mine by vm.onlyMine.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val sets by vm.recovery.collectAsStateWithLifecycle()
    var showMap by rememberSaveable { mutableStateOf(false) }
    val now = System.currentTimeMillis()
    val rec = recoveryMap(sets, now)
    val loads = recoveryLoads(sets, now)

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(stringResource(R.string.tab_exercises), style = MaterialTheme.typography.headlineLarge) }
        item {
            OutlinedTextField(q, { vm.query.value = it }, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text(stringResource(R.string.search_hint)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(mine, { vm.onlyMine.value = !mine }, label = { Text(stringResource(R.string.only_my_gym)) })
                FilterChip(showMap, { showMap = !showMap }, label = { Text(stringResource(R.string.anatomy_map)) })
            }
        }
        if (showMap) item {
            SectionCard {
                AnatomyMap(colorFor = { recoveryColor(rec[it] ?: RecoveryStatus.NO_DATA) }, onSelect = { vm.muscle.value = if (muscle == it) null else it }, selected = setOfNotNull(muscle))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RecoveryStatus.entries.forEach { s ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(recoveryColor(s))); Spacer(Modifier.width(4.dp))
                            Text(s.label(), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(stringResource(R.string.recovery_disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                muscle?.let { m ->
                    val load = loads[m]
                    Spacer(Modifier.height(8.dp))
                    Text(m.label(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.muscle_status, (rec[m] ?: RecoveryStatus.NO_DATA).label(), "%.1f".format(load?.setsLast72h ?: 0.0)))
                    load?.let { Text(stringResource(R.string.last_trained, DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it.lastTrainedAt)))) }
                    RecoveryEstimator.estimatedReadyAt(load)?.let { if (it > now) Text(stringResource(R.string.estimated_ready, DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it)))) }
                    Text(stringResource(R.string.weekly_working_sets, sets.filter { s -> s.completedAt > now - 7 * 86_400_000L && ExerciseCatalog.get(s.exerciseId)?.primary == m }.size))
                }
            }
        }
        item { ChipGroup(Muscle.entries, setOfNotNull(muscle), { it.label() }) { vm.muscle.value = if (muscle == it) null else it } }
        item { Text(stringResource(R.string.n_exercises, results.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (results.isEmpty()) item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body)) }
        items(results, key = { it.id }) { ex -> ExerciseRow(ex) { nav.navigate(Routes.exercise(ex.id)) } }
    }
}

@Composable
fun ExerciseRow(ex: Exercise, onClick: () -> Unit) {
    SectionCard(onClick = onClick) {
        Text(ex.name.t(), style = MaterialTheme.typography.titleMedium)
        Text(listOf(ex.primary.label(), ex.equipment.map { it.label() }.joinToString(" + "), mechanicLabel(ex.mechanic)).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun mechanicLabel(m: Mechanic) = stringResource(when (m) {
    Mechanic.COMPOUND -> R.string.mech_compound; Mechanic.ISOLATION -> R.string.mech_isolation
    Mechanic.CARDIO -> R.string.mech_cardio; Mechanic.MOBILITY -> R.string.mech_mobility
})

@Composable
fun difficultyLabel(d: Int) = stringResource(when (d) { 1 -> R.string.exp_beginner; 2 -> R.string.exp_intermediate; else -> R.string.exp_advanced })

@Composable
fun ExerciseDetailScreen(id: String, nav: NavController, vm: ExercisesViewModel = hiltViewModel()) {
    val ex = ExerciseCatalog.get(id)
    LaunchedEffect(id) { vm.select(id) }
    val history by vm.history.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    if (ex == null) { EmptyState(stringResource(R.string.no_results), ""); return }
    val tech = TechniqueGuide.forPattern(ex.pattern)
    val owned = (profile?.equipment ?: Equipment.entries.toSet()) + Equipment.BODYWEIGHT
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_action)) }
                Column {
                    Text(ex.name.t(), style = MaterialTheme.typography.headlineSmall)
                    Text("EN: ${ex.name.en}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { ExerciseIllustration(ex) }
        item {
            SectionCard {
                Info(stringResource(R.string.primary_muscle), ex.primary.label())
                if (ex.secondary.isNotEmpty()) Info(stringResource(R.string.secondary_muscles), ex.secondary.map { it.label() }.joinToString())
                Info(stringResource(R.string.equipment), ex.equipment.map { it.label() }.joinToString(" + "))
                Info(stringResource(R.string.type), mechanicLabel(ex.mechanic) + " · " + stringResource(if (ex.unilateral) R.string.unilateral else R.string.bilateral))
                Info(stringResource(R.string.difficulty), difficultyLabel(ex.difficulty))
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.setup_and_start), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(tech.setup.t())
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.execution), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                tech.steps.forEachIndexed { i, s -> Text("${i + 1}. ${s.t()}") }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.breathing), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(TechniqueGuide.breathing(ex.mechanic).t())
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.common_errors), style = MaterialTheme.typography.titleMedium, color = Brand.Red)
                tech.errors.forEach { Text("• ${it.t()}") }
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.safety), style = MaterialTheme.typography.titleMedium, color = Brand.Orange)
                Text(TechniqueGuide.safety.t())
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.video), style = MaterialTheme.typography.titleMedium)
                Text(TechniqueGuide.noVideo.t(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.content_license), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (history.isNotEmpty()) item {
            val records = history.map { SetRecord(it.reps, it.weightKg, it.rir) }
            val best = history.maxByOrNull { ProgressionEngine.estimated1RM(it.weightKg, it.reps) }
            SectionCard {
                Text(stringResource(R.string.your_history), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.est_1rm, formatKg(ProgressionEngine.roundTo(ProgressionEngine.bestE1RM(records), 0.5))))
                best?.let { Text(stringResource(R.string.best_set, formatKg(it.weightKg), it.reps)) }
                Text(stringResource(R.string.sets_logged, history.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Text(stringResource(R.string.alternatives), style = MaterialTheme.typography.titleLarge) }
        val alts = ExerciseCatalog.alternatives(ex, owned).take(6)
        if (alts.isEmpty()) item { Text(stringResource(R.string.no_alternatives), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(alts, key = { "alt_" + it.id }) { a -> ExerciseRow(a) { nav.navigate(Routes.exercise(a.id)) } }
    }
}

@Composable
private fun Info(k: String, v: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(k, Modifier.weight(0.42f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(v, Modifier.weight(0.58f), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Original schematic illustration: highlights the worked muscles on the body map. */
@Composable
fun ExerciseIllustration(ex: Exercise) {
    SectionCard {
        AnatomyMap(colorFor = { m -> when (m) { ex.primary -> Brand.Yellow; in ex.secondary -> Brand.Orange.copy(alpha = .55f); else -> Color(0xFF353535) } }, onSelect = {})
        Text(stringResource(R.string.illustration_caption), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
