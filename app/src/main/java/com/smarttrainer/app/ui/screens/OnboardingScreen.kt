package com.smarttrainer.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.Names
import com.smarttrainer.app.domain.model.ActivityLevel
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Experience
import com.smarttrainer.app.domain.model.Goal
import com.smarttrainer.app.domain.model.MedicalFlag
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Sex
import com.smarttrainer.app.ui.OnboardingViewModel
import com.smarttrainer.app.ui.components.AnatomyMap
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.LinearBar
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.SelectCard
import com.smarttrainer.app.ui.components.Stepper
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.theme.Brand
import com.smarttrainer.app.ui.theme.LocalReduceMotion

private const val STEPS = 10

@Composable
fun weekdayShort(d: Int): String = stringResource(
    when (d) { 1 -> R.string.wd_mon; 2 -> R.string.wd_tue; 3 -> R.string.wd_wed; 4 -> R.string.wd_thu; 5 -> R.string.wd_fri; 6 -> R.string.wd_sat; else -> R.string.wd_sun }
)

@Composable
fun OnboardingScreen(editing: Boolean, onDone: () -> Unit, vm: OnboardingViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.load() }
    val p by vm.draft.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableIntStateOf(0) }
    val reduce = LocalReduceMotion.current
    val needsSafety = p.isMinor || p.needsProfessionalClearance
    val canContinue = step != STEPS - 1 || !needsSafety || p.medicalAcknowledged

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        Text(stringResource(R.string.onb_step, step + 1, STEPS), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        LinearBar((step + 1f) / STEPS)
        Spacer(Modifier.height(16.dp))
        AnimatedContent(step, modifier = Modifier.weight(1f), transitionSpec = { if (reduce) fadeIn(androidx.compose.animation.core.snap()) togetherWith fadeOut(androidx.compose.animation.core.snap()) else fadeIn() togetherWith fadeOut() }, label = "onb") { s ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (s) {
                    0 -> {
                        Text(stringResource(if (editing) R.string.onb_edit_title else R.string.onb_welcome_title), style = MaterialTheme.typography.headlineLarge)
                        Text(stringResource(R.string.onb_welcome_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(p.name, { v -> vm.update { it.copy(name = v.take(30)) } }, label = { Text(stringResource(R.string.onb_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text(stringResource(R.string.disclaimer_short), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    1 -> {
                        Title(R.string.onb_sex_title, R.string.onb_sex_body)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectCard(p.sex == Sex.MALE, Sex.MALE.label(), Modifier.weight(1f), icon = { Icon(Icons.Default.Male, null, tint = Brand.Yellow) }) { vm.update { it.copy(sex = Sex.MALE) } }
                            SelectCard(p.sex == Sex.FEMALE, Sex.FEMALE.label(), Modifier.weight(1f), icon = { Icon(Icons.Default.Female, null, tint = Brand.Yellow) }) { vm.update { it.copy(sex = Sex.FEMALE) } }
                        }
                        SelectCard(p.sex == Sex.UNSPECIFIED, Sex.UNSPECIFIED.label(), Modifier.fillMaxWidth(), icon = { Icon(Icons.Default.Person, null, tint = Brand.Yellow) }) { vm.update { it.copy(sex = Sex.UNSPECIFIED) } }
                    }
                    2 -> {
                        Title(R.string.onb_body_title, R.string.onb_body_body)
                        SectionCard {
                            Stepper(stringResource(R.string.age), stringResource(R.string.unit_years, p.age), { vm.update { it.copy(age = (it.age - 1).coerceAtLeast(10)) } }, { vm.update { it.copy(age = (it.age + 1).coerceAtMost(100)) } })
                            Spacer(Modifier.height(10.dp))
                            Stepper(stringResource(R.string.height), stringResource(R.string.unit_cm, p.heightCm), { vm.update { it.copy(heightCm = (it.heightCm - 1).coerceAtLeast(120)) } }, { vm.update { it.copy(heightCm = (it.heightCm + 1).coerceAtMost(230)) } })
                            Spacer(Modifier.height(10.dp))
                            Stepper(stringResource(R.string.weight), stringResource(R.string.unit_kg, formatKg(p.weightKg)), { vm.update { it.copy(weightKg = (it.weightKg - 0.5).coerceAtLeast(30.0)) } }, { vm.update { it.copy(weightKg = (it.weightKg + 0.5).coerceAtMost(250.0)) } })
                        }
                        SectionCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(p.targetWeightKg != null, { on -> vm.update { it.copy(targetWeightKg = if (on) it.weightKg else null) } })
                                Text(stringResource(R.string.target_weight_optional))
                            }
                            p.targetWeightKg?.let { tw ->
                                Stepper(stringResource(R.string.target_weight), stringResource(R.string.unit_kg, formatKg(tw)), { vm.update { it.copy(targetWeightKg = (tw - 0.5).coerceAtLeast(30.0)) } }, { vm.update { it.copy(targetWeightKg = (tw + 0.5).coerceAtMost(250.0)) } })
                            }
                        }
                    }
                    3 -> {
                        Title(R.string.onb_exp_title, R.string.onb_exp_body)
                        Experience.entries.forEach { e ->
                            SelectCard(p.experience == e, e.label(), Modifier.fillMaxWidth(), subtitle = stringResource(when (e) { Experience.BEGINNER -> R.string.exp_beginner_d; Experience.INTERMEDIATE -> R.string.exp_intermediate_d; Experience.ADVANCED -> R.string.exp_advanced_d })) { vm.update { it.copy(experience = e) } }
                        }
                        Text(stringResource(R.string.activity_level), style = MaterialTheme.typography.titleMedium)
                        ChipGroup(ActivityLevel.entries, setOf(p.activity), { it.label() }) { a -> vm.update { it.copy(activity = a) } }
                    }
                    4 -> {
                        Title(R.string.onb_goal_title, R.string.onb_goal_body)
                        Goal.entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { g -> SelectCard(p.goal == g, g.label(), Modifier.weight(1f)) { vm.update { it.copy(goal = g, secondaryGoals = it.secondaryGoals - g) } } }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        Text(stringResource(R.string.secondary_goals), style = MaterialTheme.typography.titleMedium)
                        ChipGroup(Goal.entries.filter { it != p.goal }, p.secondaryGoals, { it.label() }) { g -> vm.update { it.copy(secondaryGoals = if (g in it.secondaryGoals) it.secondaryGoals - g else it.secondaryGoals + g) } }
                    }
                    5 -> {
                        Title(R.string.onb_days_title, R.string.onb_days_body)
                        ChipGroup((1..7).toList(), p.trainingDays, { weekdayShort(it) }) { d ->
                            vm.update {
                                val nd = if (d in it.trainingDays) it.trainingDays - d else it.trainingDays + d
                                if (nd.size < 2 || nd.size > 6) it else it.copy(trainingDays = nd, daysPerWeek = nd.size)
                            }
                        }
                        Text(stringResource(R.string.days_per_week_n, p.daysPerWeek), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.minutes_per_session_n, p.minutesPerSession), style = MaterialTheme.typography.titleMedium)
                        Slider(p.minutesPerSession.toFloat(), { v -> vm.update { it.copy(minutesPerSession = (v / 5).toInt() * 5) } }, valueRange = 30f..120f, steps = 17)
                    }
                    6 -> {
                        Title(R.string.onb_priority_title, R.string.onb_priority_body)
                        AnatomyMap(
                            colorFor = { m -> if (m in p.priorityMuscles) Brand.Yellow else Color(0xFF3A3A3A) },
                            onSelect = { m -> vm.update { it.copy(priorityMuscles = if (m in it.priorityMuscles) it.priorityMuscles - m else it.priorityMuscles + m) } },
                            selected = p.priorityMuscles,
                        )
                        ChipGroup(Muscle.entries, p.priorityMuscles, { it.label() }) { m -> vm.update { it.copy(priorityMuscles = if (m in it.priorityMuscles) it.priorityMuscles - m else it.priorityMuscles + m) } }
                    }
                    7 -> {
                        Title(R.string.onb_equipment_title, R.string.onb_equipment_body)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectCard(!p.homeTraining && p.equipment.size == Equipment.entries.size, stringResource(R.string.preset_full_gym), Modifier.weight(1f)) { vm.update { it.copy(homeTraining = false, equipment = Equipment.entries.toSet()) } }
                            SelectCard(p.homeTraining, stringResource(R.string.preset_home), Modifier.weight(1f)) { vm.update { it.copy(homeTraining = true, equipment = Names.homeEquipment) } }
                        }
                        Text(stringResource(R.string.equipment_custom), style = MaterialTheme.typography.titleMedium)
                        ChipGroup(Equipment.entries.filter { it != Equipment.BODYWEIGHT }, p.equipment, { it.label() }) { e -> vm.update { it.copy(equipment = if (e in it.equipment) it.equipment - e else it.equipment + e) } }
                    }
                    8 -> {
                        Title(R.string.onb_limits_title, R.string.onb_limits_body)
                        ChipGroup(Muscle.entries, p.limitations, { it.label() }) { m -> vm.update { it.copy(limitations = if (m in it.limitations) it.limitations - m else it.limitations + m) } }
                        OutlinedTextField(p.injuriesNote, { v -> vm.update { it.copy(injuriesNote = v.take(300)) } }, label = { Text(stringResource(R.string.injuries_optional)) }, modifier = Modifier.fillMaxWidth())
                        Text(stringResource(R.string.medical_question), style = MaterialTheme.typography.titleMedium)
                        ChipGroup(MedicalFlag.entries, p.medicalFlags, { it.label() }) { f -> vm.update { it.copy(medicalFlags = if (f in it.medicalFlags) it.medicalFlags - f else it.medicalFlags + f, medicalAcknowledged = false) } }
                    }
                    else -> {
                        if (needsSafety) {
                            Title(R.string.onb_safety_title, R.string.onb_safety_body)
                            if (p.isMinor) SectionCard { Text(stringResource(R.string.minor_notice)) }
                            if (p.needsProfessionalClearance) SectionCard { Text(stringResource(R.string.clearance_notice)) }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(p.medicalAcknowledged, { v -> vm.update { it.copy(medicalAcknowledged = v) } })
                                Text(stringResource(if (p.isMinor) R.string.ack_minor else R.string.ack_clearance))
                            }
                        } else {
                            Title(R.string.onb_ready_title, R.string.onb_ready_body)
                        }
                        SectionCard {
                            Text("${p.goal.label()} · ${p.experience.label()}", style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.days_per_week_n, p.daysPerWeek) + " · " + stringResource(R.string.minutes_per_session_n, p.minutesPerSession), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step > 0) OutlinedButton({ step-- }, Modifier.weight(1f).height(56.dp)) { Text(stringResource(R.string.back_action)) }
            Button(
                onClick = { if (step < STEPS - 1) step++ else vm.save(onDone) },
                enabled = canContinue,
                modifier = Modifier.weight(1f).height(56.dp),
            ) { Text(stringResource(if (step < STEPS - 1) R.string.next_action else if (editing) R.string.save_regenerate else R.string.create_plan)) }
        }
    }
}

@Composable
private fun Title(title: Int, body: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(body), color = MaterialTheme.colorScheme.onSurfaceVariant)
}
