package com.smarttrainer.app.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.db.MeasurementEntity
import com.smarttrainer.app.data.db.PhotoEntity
import com.smarttrainer.app.domain.engine.ProgressionEngine
import com.smarttrainer.app.domain.engine.isArm
import com.smarttrainer.app.domain.model.SetRecord
import com.smarttrainer.app.ui.ProgressViewModel
import com.smarttrainer.app.ui.Range
import com.smarttrainer.app.ui.components.BarChart
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.EmptyState
import com.smarttrainer.app.ui.components.LineChart
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.SectionHeader
import com.smarttrainer.app.ui.components.StatTile
import com.smarttrainer.app.ui.components.Stepper
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.t
import com.smarttrainer.app.ui.weekStart
import java.text.DateFormat
import java.util.Date

val MEASUREMENT_TYPES = listOf("WEIGHT", "ARM_R", "ARM_L", "ARM_R_FLEX", "ARM_L_FLEX", "CHEST", "WAIST", "THIGH")

@Composable
fun measurementLabel(type: String) = stringResource(when (type) {
    "WEIGHT" -> R.string.m_weight; "ARM_R" -> R.string.m_arm_r; "ARM_L" -> R.string.m_arm_l
    "ARM_R_FLEX" -> R.string.m_arm_r_flex; "ARM_L_FLEX" -> R.string.m_arm_l_flex; "CHEST" -> R.string.m_chest
    "WAIST" -> R.string.m_waist; else -> R.string.m_thigh
})

@Composable
fun rangeLabel(r: Range) = stringResource(when (r) {
    Range.D7 -> R.string.r_7; Range.D30 -> R.string.r_30; Range.D90 -> R.string.r_90; Range.D180 -> R.string.r_180; Range.Y1 -> R.string.r_year; Range.ALL -> R.string.r_all
})

@Composable
fun ProgressScreen(nav: NavController, vm: ProgressViewModel = hiltViewModel()) {
    val range by vm.range.collectAsStateWithLifecycle()
    val custom by vm.customStart.collectAsStateWithLifecycle()
    val meas by vm.measurements.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf<String?>(null) }
    var exerciseId by rememberSaveable { mutableStateOf<String?>(null) }
    var pickCustom by remember { mutableStateOf(false) }
    val since = vm.since().let { if (custom != null) custom!! else it }
    val inRange = sets.filter { it.completedAt >= since }
    val sesInRange = sessions.filter { it.startedAt >= since }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(stringResource(R.string.tab_progress), style = MaterialTheme.typography.headlineLarge) }
        item {
            ChipGroup(Range.entries.toList() + listOf<Range?>(null), setOf(if (custom != null) null else range), { r -> if (r == null) stringResource(R.string.r_custom) else rangeLabel(r) }) { r ->
                if (r == null) pickCustom = true else { vm.customStart.value = null; vm.range.value = r }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.sessions), sesInRange.size.toString(), Modifier.weight(1f))
                StatTile(stringResource(R.string.volume_kg), formatKg(ProgressionEngine.roundTo(inRange.sumOf { it.reps * it.weightKg } / 1000.0, 0.1)) + "k", Modifier.weight(1f))
                val avgMin = sesInRange.mapNotNull { s -> s.endedAt?.let { (it - s.startedAt) / 60000 } }.average().takeIf { !it.isNaN() }?.toInt()
                StatTile(stringResource(R.string.avg_duration), avgMin?.let { stringResource(R.string.minutes_n, it) } ?: "—", Modifier.weight(1f))
            }
        }
        item {
            OutlinedButton({ nav.navigate(com.smarttrainer.app.ui.Routes.ARMS) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.arm_program)) }
        }
        // Weekly frequency & volume
        item { SectionHeader(stringResource(R.string.weekly_frequency)) }
        item {
            val weeks = (7 downTo 0).map { k -> weekStart() - k * 7 * 86_400_000L }
            val freq = weeks.map { ws -> sessions.count { it.startedAt in ws until ws + 7 * 86_400_000L }.toFloat() }
            val vol = weeks.map { ws -> sets.filter { it.completedAt in ws until ws + 7 * 86_400_000L }.sumOf { it.reps * it.weightKg }.toFloat() }
            if (sessions.isEmpty()) EmptyState(stringResource(R.string.no_history_title), stringResource(R.string.no_history_body))
            else SectionCard {
                BarChart(freq, weeks.indices.map { if (it == weeks.lastIndex) stringResource(R.string.now) else "-${weeks.lastIndex - it}" }, description = stringResource(R.string.weekly_frequency))
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.weekly_volume), style = MaterialTheme.typography.titleSmall)
                BarChart(vol, weeks.indices.map { "" }, description = stringResource(R.string.weekly_volume))
            }
        }
        // Body measurements
        item { SectionHeader(stringResource(R.string.body_measurements)) }
        MEASUREMENT_TYPES.forEach { type ->
            item(key = type) {
                val list = meas.filter { it.type == type && it.takenAt >= since }
                SectionCard(onClick = { adding = type }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(measurementLabel(type), style = MaterialTheme.typography.titleMedium)
                            Text(list.lastOrNull()?.let { formatKg(it.value) + " " + stringResource(if (type == "WEIGHT") R.string.kg else R.string.cm) } ?: stringResource(R.string.no_data_yet), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("+", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (list.size >= 2) LineChart(list.map { it.value.toFloat() }, Modifier.fillMaxWidth().height(70.dp).padding(top = 6.dp), description = measurementLabel(type))
                }
            }
        }
        // Strength by exercise
        item { SectionHeader(stringResource(R.string.strength_by_exercise)) }
        val trained = sets.map { it.exerciseId }.distinct().mapNotNull { ExerciseCatalog.get(it) }.filter { it.increment > 0 }
        if (trained.isEmpty()) item { EmptyState(stringResource(R.string.no_history_title), stringResource(R.string.no_strength_body)) }
        else {
            item { ChipGroup(trained, setOfNotNull(trained.firstOrNull { it.id == exerciseId }), { it.name.t() }) { exerciseId = it.id } }
            val sel = trained.firstOrNull { it.id == exerciseId } ?: trained.first()
            item {
                val bySession = inRange.filter { it.exerciseId == sel.id }.groupBy { it.sessionId }.values.sortedBy { it.first().completedAt }
                val e1 = bySession.map { s -> ProgressionEngine.bestE1RM(s.map { SetRecord(it.reps, it.weightKg, it.rir) }).toFloat() }
                SectionCard {
                    Text(sel.name.t(), style = MaterialTheme.typography.titleMedium)
                    if (e1.size >= 2) LineChart(e1, Modifier.fillMaxWidth().height(100.dp).padding(vertical = 8.dp), description = stringResource(R.string.est_1rm, ""))
                    Text(stringResource(R.string.est_1rm, formatKg(ProgressionEngine.roundTo(e1.maxOrNull()?.toDouble() ?: 0.0, 0.5))))
                    val stall = ProgressionEngine.isStalled(bySession.reversed().map { s -> s.map { SetRecord(it.reps, it.weightKg, it.rir) } })
                    if (stall) Text(stringResource(R.string.stall_detected), color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        // Personal records
        item { SectionHeader(stringResource(R.string.personal_records)) }
        val prs = sets.groupBy { it.exerciseId }.mapNotNull { (id, l) -> ExerciseCatalog.get(id)?.takeIf { it.increment > 0 }?.let { ex -> ex to l.maxBy { it.weightKg * 1000 + it.reps } } }.sortedByDescending { it.second.completedAt }.take(10)
        if (prs.isEmpty()) item { Text(stringResource(R.string.no_data_yet), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        prs.forEach { (ex, s) ->
            item(key = "pr_" + ex.id) {
                Row(Modifier.fillMaxWidth()) {
                    Text(ex.name.t(), Modifier.weight(1f))
                    Text(stringResource(R.string.best_set, formatKg(s.weightKg), s.reps), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    adding?.let { type -> AddMeasurementDialog(type, meas.lastOrNull { it.type == type }?.value, onDismiss = { adding = null }, onSave = { vm.addMeasurement(type, it); adding = null }) }
    if (pickCustom) AlertDialog(
        onDismissRequest = { pickCustom = false },
        title = { Text(stringResource(R.string.r_custom)) },
        text = {
            Column { listOf(14, 60, 120, 270, 540, 730).forEach { d -> TextButton({ vm.customStart.value = System.currentTimeMillis() - d * 86_400_000L; pickCustom = false }) { Text(stringResource(R.string.last_n_days, d)) } } }
        },
        confirmButton = { TextButton({ pickCustom = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun AddMeasurementDialog(type: String, last: Double?, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var v by remember { mutableDoubleStateOf(last ?: if (type == "WEIGHT") 70.0 else 35.0) }
    val step = if (type == "WEIGHT") 0.1 else 0.5
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(measurementLabel(type)) },
        text = { Stepper(stringResource(if (type == "WEIGHT") R.string.kg else R.string.cm), formatKg(ProgressionEngine.roundTo(v, step)), { v = (v - step).coerceAtLeast(1.0) }, { v = (v + step).coerceAtMost(400.0) }) },
        confirmButton = { TextButton({ onSave(ProgressionEngine.roundTo(v, step)) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun ArmProgramScreen(nav: NavController, vm: ProgressViewModel = hiltViewModel()) {
    val meas by vm.measurements.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()
    val photos by vm.photos.collectAsStateWithLifecycle()
    val plan by vm.plan.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf<PhotoEntity?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { vm.addPhoto(it) } }
    val now = System.currentTimeMillis()

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_action)) }
                Text(stringResource(R.string.arm_program), style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.arm_program_body))
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.no_guarantees), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            val vol = plan?.let { com.smarttrainer.app.domain.engine.RoutineGenerator.weeklyVolume(it) } ?: emptyMap()
            SectionCard {
                Text(stringResource(R.string.planned_arm_volume), style = MaterialTheme.typography.titleMedium)
                vol.filterKeys { it.isArm() }.forEach { (m, v) -> Text("${com.smarttrainer.app.data.catalog.Names.muscles.getValue(m).t()}: ${"%.1f".format(v)} " + stringResource(R.string.sets_per_week)) }
                Text(stringResource(R.string.indirect_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { SectionHeader(stringResource(R.string.comparisons)) }
        listOf("ARM_R", "ARM_L", "ARM_R_FLEX", "ARM_L_FLEX", "WEIGHT").forEach { type ->
            item(key = "cmp$type") {
                val list = meas.filter { it.type == type }
                SectionCard(onClick = { adding = type }) {
                    Text(measurementLabel(type), style = MaterialTheme.typography.titleMedium)
                    val latest = list.lastOrNull()
                    if (latest == null) Text(stringResource(R.string.tap_to_add), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else {
                        Text(formatKg(latest.value) + " " + stringResource(if (type == "WEIGHT") R.string.kg else R.string.cm))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            listOf(30, 60, 90).forEach { d ->
                                val base = baseline(list, now - d * 86_400_000L)
                                val diff = base?.let { latest.value - it.value }
                                Text("$d d: " + (diff?.let { (if (it >= 0) "+" else "") + formatKg(ProgressionEngine.roundTo(it, 0.1)) } ?: "—"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader(stringResource(R.string.arm_strength)) }
        item {
            val armSets = sets.filter { ExerciseCatalog.get(it.exerciseId)?.primary?.isArm() == true }
            val weeks = (7 downTo 0).map { k -> weekStart() - k * 7 * 86_400_000L }
            if (armSets.isEmpty()) Text(stringResource(R.string.no_data_yet), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else SectionCard {
                Text(stringResource(R.string.weekly_arm_sets), style = MaterialTheme.typography.titleSmall)
                BarChart(weeks.map { ws -> armSets.count { it.completedAt in ws until ws + 7 * 86_400_000L }.toFloat() }, weeks.indices.map { if (it == weeks.lastIndex) stringResource(R.string.now) else "-${weeks.lastIndex - it}" })
            }
        }
        item {
            SectionHeader(stringResource(R.string.progress_photos))
            Text(stringResource(R.string.photos_private), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.add_photo)) }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(photos, key = { it.id }) { p ->
                    val bmp = remember(p.id) { runCatching { BitmapFactory.decodeFile(vm.photoFile(p).absolutePath, BitmapFactory.Options().apply { inSampleSize = 4 }) }.getOrNull() }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (bmp != null) Image(bmp.asImageBitmap(), stringResource(R.string.progress_photos), Modifier.size(120.dp, 160.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                        Text(DateFormat.getDateInstance(DateFormat.SHORT).format(Date(p.takenAt)), style = MaterialTheme.typography.labelSmall)
                        TextButton({ confirmDelete = p }) { Text(stringResource(R.string.delete)) }
                    }
                }
            }
        }
    }
    adding?.let { type -> AddMeasurementDialog(type, meas.lastOrNull { it.type == type }?.value, onDismiss = { adding = null }, onSave = { vm.addMeasurement(type, it); adding = null }) }
    confirmDelete?.let { p ->
        AlertDialog(onDismissRequest = { confirmDelete = null }, title = { Text(stringResource(R.string.delete)) }, text = { Text(stringResource(R.string.delete_photo_body)) },
            confirmButton = { TextButton({ vm.deletePhoto(p); confirmDelete = null }) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton({ confirmDelete = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

/** Measurement closest to (and not after) [at]; null when there is no record that old. */
fun baseline(list: List<MeasurementEntity>, at: Long): MeasurementEntity? = list.filter { it.takenAt <= at }.maxByOrNull { it.takenAt }
