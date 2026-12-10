package com.smarttrainer.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.domain.model.PlannedDay
import com.smarttrainer.app.domain.model.PlannedExercise
import com.smarttrainer.app.ui.Routes
import com.smarttrainer.app.ui.TrainViewModel
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.EmptyState
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.SectionHeader
import com.smarttrainer.app.ui.isoWeekday
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.t
import com.smarttrainer.app.ui.weekStart
import com.smarttrainer.app.ui.weeklyVolume
import com.smarttrainer.app.ui.theme.Brand
import java.util.Calendar

@Composable
fun TrainScreen(nav: NavController, vm: TrainViewModel = hiltViewModel()) {
    val plan by vm.plan.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val next by vm.nextDay.collectAsStateWithLifecycle()
    val overrides by vm.schedule.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val active by vm.active.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(next) }
    var moving by remember { mutableStateOf<Int?>(null) }
    var confirmRegen by remember { mutableStateOf(false) }
    val sched = vm.effectiveSchedule(profile, plan, overrides)

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(stringResource(R.string.tab_train), style = MaterialTheme.typography.headlineLarge) }
        val p = plan
        if (p == null) { item { EmptyState(stringResource(R.string.no_plan_title), stringResource(R.string.no_plan_body)) }; return@LazyColumn }
        item {
            SectionCard {
                Text(p.split.label(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.plan_explanation), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.weekly_sets_per_muscle), style = MaterialTheme.typography.titleSmall)
                Text(weeklyVolume(p).entries.sortedByDescending { it.value }.map { "${it.key.label()} ${"%.0f".format(it.value)}" }.joinToString("  ·  "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ confirmRegen = true }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.regenerate)) }
                    OutlinedButton({ nav.navigate(Routes.ARMS) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.arm_program)) }
                }
            }
        }
        item { SectionHeader(stringResource(R.string.this_week)) }
        item {
            val ws = weekStart()
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..7).forEach { wd ->
                    val dayIdx = sched[wd]
                    val dayStart = ws + (wd - 1) * 86_400_000L
                    val done = sessions.any { it.startedAt in dayStart until dayStart + 86_400_000L }
                    val today = wd == isoWeekday()
                    val shape = RoundedCornerShape(14.dp)
                    val desc = weekdayShort(wd) + ": " + (dayIdx?.let { p.days[it].nameKey.label() } ?: stringResource(R.string.rest_day))
                    Column(
                        Modifier.weight(1f).clip(shape)
                            .background(if (done) Brand.Green.copy(alpha = .25f) else if (dayIdx != null) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background)
                            .border(if (today) 2.dp else 1.dp, if (today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape)
                            .clickable(enabled = dayIdx != null) { moving = wd }
                            .semantics { contentDescription = desc }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(weekdayShort(wd), style = MaterialTheme.typography.labelMedium)
                        Text(if (done) "✓" else if (dayIdx != null) "${dayIdx + 1}" else "–", style = MaterialTheme.typography.titleMedium, color = if (dayIdx != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(stringResource(R.string.calendar_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        }
        item { MonthCalendar(sessions.map { it.startedAt }, sched.keys) }
        item { SectionHeader(stringResource(R.string.plan_days)) }
        p.days.forEachIndexed { i, day ->
            item(key = "day$i") {
                DayCard(day, i == next, expanded == i, onToggle = { expanded = if (expanded == i) -1 else i },
                    onStart = { vm.start(i) { nav.navigate(Routes.WORKOUT) } }, onSetNext = { vm.setNext(i) }, activeExists = active != null,
                    onExercise = { nav.navigate(Routes.exercise(it)) })
            }
        }
    }

    moving?.let { from ->
        AlertDialog(
            onDismissRequest = { moving = null },
            title = { Text(stringResource(R.string.move_session)) },
            text = {
                Column {
                    Text(stringResource(R.string.move_session_body))
                    Spacer(Modifier.height(10.dp))
                    ChipGroup((1..7).filter { it != from }, emptySet(), { weekdayShort(it) }) { to -> vm.moveDay(from, to); moving = null }
                }
            },
            confirmButton = { TextButton({ moving = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (confirmRegen) AlertDialog(
        onDismissRequest = { confirmRegen = false },
        title = { Text(stringResource(R.string.regenerate)) },
        text = { Text(stringResource(R.string.regenerate_body)) },
        confirmButton = { TextButton({ vm.regenerate(); confirmRegen = false }) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton({ confirmRegen = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun DayCard(day: PlannedDay, isNext: Boolean, expanded: Boolean, onToggle: () -> Unit, onStart: () -> Unit, onSetNext: () -> Unit, activeExists: Boolean, onExercise: (String) -> Unit) {
    SectionCard(highlight = isNext, onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${day.index + 1}. ${day.nameKey.label()}", style = MaterialTheme.typography.titleLarge)
                Text(day.focus.take(5).map { it.label() }.joinToString(" • "), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Text(stringResource(R.string.minutes_n, day.estimatedMinutes), color = MaterialTheme.colorScheme.primary)
        }
        if (isNext) Text(stringResource(R.string.next_session), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            var lastBlock: com.smarttrainer.app.domain.model.BlockType? = null
            day.exercises.forEach { pe ->
                if (pe.block != lastBlock) {
                    lastBlock = pe.block
                    Text(pe.block.label().uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                PlannedRow(pe, onExercise)
            }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.summary_sets, day.exercises.filter { it.durationSeconds == 0 }.sumOf { it.sets }), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onStart, enabled = !activeExists) { Text(stringResource(R.string.start_workout)) }
                if (!isNext) OutlinedButton(onSetNext) { Text(stringResource(R.string.set_as_next)) }
            }
        }
    }
}

@Composable
fun PlannedRow(pe: PlannedExercise, onExercise: (String) -> Unit) {
    val ex = ExerciseCatalog.get(pe.exerciseId) ?: return
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onExercise(ex.id) }.padding(vertical = 8.dp)) {
        Text(ex.name.t(), style = MaterialTheme.typography.titleMedium)
        val line = if (pe.durationSeconds > 0) stringResource(R.string.duration_s, pe.durationSeconds)
        else stringResource(R.string.prescription, pe.sets, pe.repMin, pe.repMax, pe.rir, pe.restSeconds) +
            (if (pe.warmupSets > 0) " · " + stringResource(R.string.warmup_sets_n, pe.warmupSets) else "")
        Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.why) + " " + pe.reasons.map { it.label() }.joinToString("; "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MonthCalendar(done: List<Long>, trainingWeekdays: Set<Int>) {
    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH); val year = cal.get(Calendar.YEAR); val today = cal.get(Calendar.DAY_OF_MONTH)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val firstIso = isoWeekday(cal.timeInMillis)
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val doneDays = done.mapNotNull { t -> Calendar.getInstance().apply { timeInMillis = t }.takeIf { it.get(Calendar.MONTH) == month && it.get(Calendar.YEAR) == year }?.get(Calendar.DAY_OF_MONTH) }.toSet()
    SectionCard {
        Text(java.text.SimpleDateFormat("LLLL yyyy", java.util.Locale.getDefault()).format(cal.time).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
        Row { (1..7).forEach { Text(weekdayShort(it), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        val cells = (1 until firstIso).map { 0 } + (1..daysInMonth).toList()
        cells.chunked(7).forEach { week ->
            Row {
                week.forEachIndexed { i, d ->
                    val wd = i + 1
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(RoundedCornerShape(8.dp)).background(
                        when { d == 0 -> MaterialTheme.colorScheme.surface; d in doneDays -> Brand.Green.copy(alpha = .35f); wd in trainingWeekdays && d >= today -> MaterialTheme.colorScheme.primary.copy(alpha = .15f); else -> MaterialTheme.colorScheme.surface }
                    ), contentAlignment = Alignment.Center) {
                        if (d > 0) Text("$d", style = MaterialTheme.typography.labelMedium, color = if (d == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Text(stringResource(R.string.calendar_legend), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
