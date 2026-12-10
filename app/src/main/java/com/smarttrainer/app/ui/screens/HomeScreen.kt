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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smarttrainer.app.R
import com.smarttrainer.app.domain.engine.RecoveryStatus
import com.smarttrainer.app.ui.HomeViewModel
import com.smarttrainer.app.ui.Routes
import com.smarttrainer.app.ui.components.EmptyState
import com.smarttrainer.app.ui.components.LineChart
import com.smarttrainer.app.ui.components.LinearBar
import com.smarttrainer.app.ui.components.SectionCard
import com.smarttrainer.app.ui.components.SectionHeader
import com.smarttrainer.app.ui.components.StatTile
import com.smarttrainer.app.ui.formatKg
import com.smarttrainer.app.ui.label
import com.smarttrainer.app.ui.weekStart
import com.smarttrainer.app.ui.theme.Brand
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun HomeScreen(nav: NavController, vm: HomeViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val plan = s.plan
    val day = plan?.days?.getOrNull(s.nextDay)
    val weekDone = s.sessions.count { it.startedAt >= weekStart() }
    val target = s.profile?.daysPerWeek ?: 3
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greet = stringResource(when { hour < 12 -> R.string.greet_morning; hour < 19 -> R.string.greet_afternoon; else -> R.string.greet_evening })

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("$greet${s.profile?.name?.takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(DateFormat.getDateInstance(DateFormat.FULL).format(Date()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(buildAnnotatedString {
                append(stringResource(R.string.slogan_1)); append("\n")
                withStyle(SpanStyle(color = Brand.Yellow)) { append(stringResource(R.string.slogan_2)) }
            }, style = MaterialTheme.typography.headlineLarge)
        }
        if (s.active != null) item {
            SectionCard(highlight = true, onClick = { nav.navigate(Routes.WORKOUT) }) {
                Text(stringResource(R.string.resume_workout), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.resume_workout_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Brand.GreyDark, Brand.Black2))).padding(20.dp)) {
                Column {
                    Text(stringResource(R.string.weekly_goal).uppercase(), style = MaterialTheme.typography.labelMedium, color = Brand.Yellow)
                    Text(stringResource(R.string.stay_consistent), style = MaterialTheme.typography.headlineSmall, color = Brand.White)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.workouts_of, weekDone, target), color = Brand.White)
                    Spacer(Modifier.height(6.dp))
                    LinearBar(weekDone.toFloat() / target)
                    s.profile?.let { Text(stringResource(R.string.main_goal_x, it.goal.label()), style = MaterialTheme.typography.labelMedium, color = Brand.Grey, modifier = Modifier.padding(top = 8.dp)) }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Quick(Icons.Default.ViewList, stringResource(R.string.tab_exercises), Modifier.weight(1f)) { nav.navigate(Routes.EXERCISES) }
                Quick(Icons.Default.Timer, stringResource(R.string.timer), Modifier.weight(1f)) { nav.navigate(Routes.TIMER) }
                Quick(Icons.Default.Restaurant, stringResource(R.string.nutrition), Modifier.weight(1f)) { nav.navigate(Routes.NUTRITION) }
            }
        }
        item { SectionHeader(stringResource(R.string.todays_plan), stringResource(R.string.view_all)) { nav.navigate(Routes.TRAIN) } }
        item {
            if (day == null) EmptyState(stringResource(R.string.no_plan_title), stringResource(R.string.no_plan_body))
            else SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(day.nameKey.label(), style = MaterialTheme.typography.titleLarge)
                        Text(day.focus.take(4).map { it.label() }.joinToString(" • "), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.exercises_minutes, day.exercises.count { it.durationSeconds == 0 }, day.estimatedMinutes), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { vm.start(s.nextDay) { nav.navigate(Routes.WORKOUT) } }, modifier = Modifier.height(52.dp)) {
                        Icon(Icons.Default.PlayArrow, null); Text(stringResource(R.string.start))
                    }
                }
            }
        }
        item {
            val fatigued = s.recovery.count { it.value == RecoveryStatus.HIGH_FATIGUE }
            val ready = s.recovery.count { it.value == RecoveryStatus.READY }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.workouts_total), s.sessions.size.toString(), Modifier.weight(1f), sub = stringResource(R.string.streak_weeks, streakWeeks(s.sessions.map { it.startedAt })))
                StatTile(stringResource(R.string.recovery), "$ready/${s.recovery.size}", Modifier.weight(1f), sub = if (fatigued > 0) stringResource(R.string.fatigued_n, fatigued) else stringResource(R.string.estimated))
                val last = s.weights.lastOrNull()
                StatTile(stringResource(R.string.weight), last?.let { formatKg(it.value) } ?: "—", Modifier.weight(1f), sub = stringResource(R.string.kg))
            }
        }
        if (s.weights.size >= 2) item {
            SectionCard {
                Text(stringResource(R.string.body_weight_trend), style = MaterialTheme.typography.titleMedium)
                LineChart(s.weights.takeLast(30).map { it.value.toFloat() }, Modifier.fillMaxWidth().height(90.dp).padding(top = 8.dp), description = stringResource(R.string.body_weight_trend))
            }
        }
        item { SectionHeader(stringResource(R.string.recent_history), stringResource(R.string.view_all)) { nav.navigate(Routes.PROGRESS) } }
        if (s.sessions.isEmpty()) item { EmptyState(stringResource(R.string.no_history_title), stringResource(R.string.no_history_body)) }
        else s.sessions.take(3).forEach { ses ->
            item(key = ses.id) {
                SectionCard {
                    Text(runCatching { com.smarttrainer.app.domain.model.DayName.valueOf(ses.dayName).label() }.getOrDefault(ses.dayName), style = MaterialTheme.typography.titleMedium)
                    Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(ses.startedAt)) +
                        (ses.endedAt?.let { " · " + stringResource(R.string.minutes_n, ((it - ses.startedAt) / 60000).toInt()) } ?: ""),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Quick(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    SectionCard(modifier, onClick = onClick) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

/** Consecutive weeks (ending this week or last week) with at least one completed session. */
fun streakWeeks(starts: List<Long>): Int {
    if (starts.isEmpty()) return 0
    val weekMs = 7 * 86_400_000L
    val thisWeek = weekStart()
    val weeks = starts.map { (thisWeek - weekStart(it)) / weekMs }.toSet()
    var k = if (0L in weeks) 0L else if (1L in weeks) 1L else return 0
    var n = 0
    while (k in weeks) { n++; k++ }
    return n
}
