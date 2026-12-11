package com.smarttrainer.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.catalog.Names
import com.smarttrainer.app.domain.engine.Nutrition
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.platform.VoiceStatus
import com.smarttrainer.app.ui.ProfileViewModel
import com.smarttrainer.app.ui.Routes
import com.smarttrainer.app.ui.StandaloneTimerViewModel
import com.smarttrainer.app.ui.components.ChipGroup
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.SectionHeader
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.t

@Composable
private fun Screen(title: String, nav: NavController?, content: LazyListScope.() -> Unit) {
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (nav != null) IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_action)) }
                Text(title, style = MaterialTheme.typography.headlineMedium)
            }
        }
        content()
    }
}

@Composable
private fun NavRow(title: String, sub: String? = null, onClick: () -> Unit) {
    SectionCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
        }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, null)
    }
}

@Composable
fun ProfileScreen(nav: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val p by vm.profile.collectAsStateWithLifecycle()
    Screen(stringResource(R.string.tab_profile), null) {
        item {
            SectionCard {
                Text(p?.name?.ifBlank { null } ?: stringResource(R.string.athlete), style = MaterialTheme.typography.headlineSmall)
                p?.let {
                    Text("${it.goal.label()} · ${it.experience.label()}", color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.profile_line, it.age, it.heightCm, formatKg(it.weightKg)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button({ nav.navigate(Routes.EDIT_PROFILE) }, Modifier.padding(top = 10.dp)) { Text(stringResource(R.string.edit_profile)) }
            }
        }
        item { NavRow(stringResource(R.string.my_gym), stringResource(R.string.my_gym_sub)) { nav.navigate(Routes.GYM) } }
        item { NavRow(stringResource(R.string.settings), stringResource(R.string.settings_sub)) { nav.navigate(Routes.SETTINGS) } }
        item { NavRow(stringResource(R.string.nutrition), stringResource(R.string.nutrition_sub)) { nav.navigate(Routes.NUTRITION) } }
        item { NavRow(stringResource(R.string.your_data), stringResource(R.string.your_data_sub)) { nav.navigate(Routes.DATA) } }
        item { NavRow(stringResource(R.string.privacy_policy), stringResource(R.string.about_sub)) { nav.navigate(Routes.PRIVACY) } }
        item { Text(stringResource(R.string.disclaimer_full), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

private val LANGS = listOf(null, "es", "en", "pt", "fr", "ja")

@Composable
fun SettingsScreen(nav: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val voiceStatus by vm.voice.status.collectAsStateWithLifecycle()
    val current = vm.currentLanguageTag()
    Screen(stringResource(R.string.settings), nav) {
        item {
            SectionCard {
                Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                ChipGroup(LANGS, setOf(current), { tag ->
                    when (tag) { null -> stringResource(R.string.lang_system); "es" -> "Español"; "en" -> "English"; "pt" -> "Português"; "fr" -> "Français"; else -> "日本語" }
                }) { vm.setLanguage(it) }
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium)
                ToggleRow(stringResource(R.string.dark_mode), s.darkTheme) { v -> vm.updateSettings { it.copy(darkTheme = v) } }
                ToggleRow(stringResource(R.string.reduce_motion), s.reduceMotion, stringResource(R.string.reduce_motion_sub)) { v -> vm.updateSettings { it.copy(reduceMotion = v) } }
                ToggleRow(stringResource(R.string.keep_screen_on), s.keepScreenOn) { v -> vm.updateSettings { it.copy(keepScreenOn = v) } }
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.voice_coach), style = MaterialTheme.typography.titleMedium)
                ToggleRow(stringResource(R.string.enabled), s.voiceEnabled) { v -> vm.updateSettings { it.copy(voiceEnabled = v) } }
                if (voiceStatus == VoiceStatus.LANGUAGE_MISSING) Text(stringResource(R.string.voice_lang_missing), color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
                if (voiceStatus == VoiceStatus.UNAVAILABLE) Text(stringResource(R.string.voice_unavailable), color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.voice_speed_x, "%.1f".format(s.voiceRate)))
                Slider(s.voiceRate, { v -> vm.updateSettings { it.copy(voiceRate = v) } }, valueRange = 0.6f..1.6f)
                Text(stringResource(R.string.voice_volume_x, (s.voiceVolume * 100).toInt()))
                Slider(s.voiceVolume, { v -> vm.updateSettings { it.copy(voiceVolume = v) } }, valueRange = 0.1f..1f)
                TextButton({ vm.voice.enabled = true; vm.voice.rate = s.voiceRate; vm.voice.volume = s.voiceVolume; vm.voice.speak("✓") }) { Text(stringResource(R.string.test_voice)) }
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.timer_settings), style = MaterialTheme.typography.titleMedium)
                ToggleRow(stringResource(R.string.sounds), s.sound) { v -> vm.updateSettings { it.copy(sound = v) } }
                ToggleRow(stringResource(R.string.vibration), s.vibration) { v -> vm.updateSettings { it.copy(vibration = v) } }
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.reminders), style = MaterialTheme.typography.titleMedium)
                ToggleRow(stringResource(R.string.daily_reminder), s.reminders) { v -> vm.updateSettings { it.copy(reminders = v) } }
                if (s.reminders) {
                    Text(stringResource(R.string.reminder_hour_x, s.reminderHour))
                    Slider(s.reminderHour.toFloat(), { v -> vm.updateSettings { it.copy(reminderHour = v.toInt()) } }, valueRange = 5f..22f, steps = 16)
                }
            }
        }
        item {
            SectionCard {
                Text(stringResource(R.string.security), style = MaterialTheme.typography.titleMedium)
                ToggleRow(stringResource(R.string.biometric_lock), s.biometricLock, stringResource(R.string.biometric_lock_sub)) { v -> vm.updateSettings { it.copy(biometricLock = v) } }
            }
        }
        item {
            SectionCard {
                ToggleRow(stringResource(R.string.check_updates), s.checkUpdates, stringResource(R.string.check_updates_sub)) { v -> vm.updateSettings { it.copy(checkUpdates = v) } }
                TextButton({ vm.checkForUpdates(manual = true) }) { Text(stringResource(R.string.check_now)) }
                Text("v" + com.smarttrainer.app.BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun GymScreen(nav: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val p by vm.profile.collectAsStateWithLifecycle()
    var owned by remember(p) { mutableStateOf(p?.equipment ?: Equipment.entries.toSet()) }
    Screen(stringResource(R.string.my_gym), nav) {
        item { Text(stringResource(R.string.my_gym_body), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton({ owned = Equipment.entries.toSet() }) { Text(stringResource(R.string.select_all)) }
                TextButton({ owned = Names.homeEquipment }) { Text(stringResource(R.string.preset_home)) }
            }
        }
        item { ChipGroup(Equipment.entries.filter { it != Equipment.BODYWEIGHT }, owned, { it.label() }) { e -> owned = if (e in owned) owned - e else owned + e } }
        item {
            val available = ExerciseCatalog.all.count { it.isAvailable(owned + Equipment.BODYWEIGHT) }
            Text(stringResource(R.string.n_available, available), color = MaterialTheme.colorScheme.primary)
        }
        item {
            Button({ p?.let { vm.saveProfile(it.copy(equipment = owned, homeTraining = owned == Names.homeEquipment), regenerate = true) }; nav.popBackStack() }, Modifier.fillMaxWidth().height(56.dp), enabled = p != null) {
                Text(stringResource(R.string.save_regenerate))
            }
        }
    }
}

@Composable
fun NutritionScreen(nav: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val p by vm.profile.collectAsStateWithLifecycle()
    Screen(stringResource(R.string.nutrition), nav) {
        val prof = p
        item {
            SectionCard {
                Text(stringResource(R.string.energy_estimate), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                val tdee = prof?.let { Nutrition.tdee(it) }
                if (prof == null || tdee == null) Text(stringResource(R.string.energy_not_available))
                else {
                    Text(stringResource(R.string.bmr_x, Nutrition.bmr(prof) ?: 0))
                    Text(stringResource(R.string.tdee_x, tdee), style = MaterialTheme.typography.titleLarge)
                    Nutrition.proteinRangeGrams(prof)?.let { (a, b) -> Text(stringResource(R.string.protein_x, a, b)) }
                    Text(stringResource(R.string.water_x, Nutrition.waterLiters(prof).toString()))
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.energy_limitations), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        listOf(
            R.string.n_protein_t to R.string.n_protein_b, R.string.n_carbs_t to R.string.n_carbs_b, R.string.n_fats_t to R.string.n_fats_b,
            R.string.n_hydration_t to R.string.n_hydration_b, R.string.n_sleep_t to R.string.n_sleep_b, R.string.n_recovery_t to R.string.n_recovery_b,
            R.string.n_pre_t to R.string.n_pre_b, R.string.n_post_t to R.string.n_post_b,
        ).forEach { (t, b) -> item { SectionCard { Text(stringResource(t), style = MaterialTheme.typography.titleMedium); Text(stringResource(b), color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
        item { Text(stringResource(R.string.nutrition_disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun DataScreen(nav: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val msg by vm.message.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmImport by remember { mutableStateOf(false) }
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { it?.let(vm::exportJson) }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { it?.let(vm::exportCsv) }
    val importJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(vm::importJson) }
    Screen(stringResource(R.string.your_data), nav) {
        item { Text(stringResource(R.string.data_local_body), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item { NavRow(stringResource(R.string.export_json), stringResource(R.string.export_json_sub)) { exportJson.launch("smart-trainer-backup.json") } }
        item { NavRow(stringResource(R.string.export_csv), stringResource(R.string.export_csv_sub)) { exportCsv.launch("smart-trainer-stats.csv") } }
        item { NavRow(stringResource(R.string.import_backup), stringResource(R.string.import_backup_sub)) { confirmImport = true } }
        item {
            SectionCard(onClick = { confirmDelete = true }) {
                Text(stringResource(R.string.delete_all), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Text(stringResource(R.string.delete_all_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        msg?.let { m ->
            item {
                Text(when {
                    m == "export_ok" -> stringResource(R.string.msg_export_ok)
                    m == "export_fail" -> stringResource(R.string.msg_export_fail)
                    m == "import_ok" -> stringResource(R.string.msg_import_ok)
                    else -> stringResource(R.string.msg_import_invalid, m.substringAfter(':'))
                }, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
    if (confirmImport) AlertDialog(
        onDismissRequest = { confirmImport = false }, title = { Text(stringResource(R.string.import_backup)) }, text = { Text(stringResource(R.string.import_warning)) },
        confirmButton = { TextButton({ confirmImport = false; importJson.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton({ confirmImport = false }) { Text(stringResource(R.string.cancel)) } },
    )
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false }, title = { Text(stringResource(R.string.delete_all)) }, text = { Text(stringResource(R.string.delete_all_warning)) },
        confirmButton = { TextButton({ confirmDelete = false; vm.deleteAll { } }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton({ confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun PrivacyScreen(nav: NavController) {
    Screen(stringResource(R.string.privacy_policy), nav) {
        item { Text(stringResource(R.string.privacy_body)) }
        item { SectionHeader(stringResource(R.string.references)) }
        item { Text(stringResource(R.string.references_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item { Text(stringResource(R.string.not_affiliated), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item { Text("Smart Trainer " + com.smarttrainer.app.BuildConfig.VERSION_NAME + " · MIT License", style = MaterialTheme.typography.labelSmall) }
    }
}

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    LaunchedEffect(Unit) { onUnlock() }
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Button(onUnlock, Modifier.padding(top = 16.dp)) { Text(stringResource(R.string.unlock)) }
    }
}

@Composable
fun StandaloneTimerScreen(nav: NavController, vm: StandaloneTimerViewModel = hiltViewModel()) {
    val t by vm.timer.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()
    Screen(stringResource(R.string.timer), nav) {
        item {
            Text(stringResource(R.string.configure_duration), style = MaterialTheme.typography.titleMedium)
            ChipGroup(listOf(30, 45, 60, 90, 120, 150, 180, 240, 300), emptySet(), { "${it}s" }) { vm.start(it) }
        }
        item {
            val cur = t
            if (cur != null) TrafficLightTimer(cur, now, false, null, null,
                onPauseResume = { vm.op { x, n -> if (x.isPaused) x.resume(n) else x.pause(n) } },
                onAdd = { s -> vm.op { x, n -> x.add(n, s * 1000L) } },
                onRestart = { vm.op { x, n -> x.restart(n) } },
                onSkip = { vm.op { x, n -> x.skip(n) } },
                onContinue = { vm.timer.value = null })
            else Text(stringResource(R.string.timer_pick), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
