package com.smarttrainer.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.smarttrainer.app.R
import com.smarttrainer.app.domain.engine.RestTimerState
import com.smarttrainer.app.domain.engine.TimerPhase
import com.smarttrainer.app.ui.components.RingProgress
import com.smarttrainer.app.ui.formatClock
import com.smarttrainer.app.ui.theme.Brand
import com.smarttrainer.app.ui.theme.LocalReduceMotion
import com.smarttrainer.app.ui.theme.TimerDigits

private val tipIds = listOf(R.string.tip_breathe, R.string.tip_hydrate, R.string.tip_technique, R.string.tip_posture, R.string.tip_prepare, R.string.tip_control, R.string.tip_errors)

/**
 * Traffic-light rest timer. RED = rest, YELLOW = get ready (last seconds), GREEN = scheduled rest finished.
 * The heart is a decorative animation and does not measure heart rate.
 */
@Composable
fun TrafficLightTimer(
    t: RestTimerState,
    now: Long,
    work: Boolean,
    nextTitle: String?,
    nextDetail: String?,
    onPauseResume: () -> Unit,
    onAdd: (Int) -> Unit,
    onRestart: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduce = LocalReduceMotion.current
    val phase = if (work && t.phase(now) != TimerPhase.GREEN) TimerPhase.YELLOW else t.phase(now)
    val target = when (phase) { TimerPhase.RED -> Brand.Red; TimerPhase.YELLOW -> if (work) Brand.Orange else Brand.Yellow; TimerPhase.GREEN -> Brand.Green }
    val color by animateColorAsState(target, if (reduce) tween(0) else tween(900), label = "phase")
    val remaining = t.remainingMs(now)
    val inf = rememberInfiniteTransition(label = "heart")
    val beat by inf.animateFloat(1f, if (reduce) 1f else 1.14f, infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse), label = "beat")
    val wave by inf.animateFloat(0f, if (reduce) 0f else 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "wave")
    val title = stringResource(when { work -> R.string.timer_work; phase == TimerPhase.RED -> R.string.timer_red; phase == TimerPhase.YELLOW -> R.string.timer_yellow; else -> R.string.timer_green })
    val tip = stringResource(tipIds[((now / 8000) % tipIds.size).toInt()])
    val a11y = stringResource(R.string.cd_timer, title, formatClock(remaining))

    Column(modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title.uppercase(), style = MaterialTheme.typography.titleLarge, color = color, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.size(280.dp).semantics { contentDescription = a11y; liveRegion = LiveRegionMode.Polite }, contentAlignment = Alignment.Center) {
            if (phase == TimerPhase.RED && !work) {
                Canvas(Modifier.fillMaxSize()) {
                    val base = size.minDimension / 2 * 0.55f
                    for (k in 0..1) {
                        val f = (wave + k * 0.5f) % 1f
                        drawCircle(color.copy(alpha = (1f - f) * 0.25f), base + f * size.minDimension * 0.18f, center, style = Stroke(2.dp.toPx()))
                    }
                }
            }
            RingProgress(if (phase == TimerPhase.GREEN) 1f else t.progress(now), color, Modifier.fillMaxSize(), stroke = 16.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when (phase) {
                    TimerPhase.RED -> if (!work) Icon(Icons.Default.Favorite, null, tint = color, modifier = Modifier.size(34.dp).graphicsLayer { scaleX = beat; scaleY = beat })
                    TimerPhase.GREEN -> Icon(Icons.Default.CheckCircle, null, tint = color, modifier = Modifier.size(40.dp))
                    else -> {}
                }
                Text(formatClock(remaining), style = TimerDigits, color = MaterialTheme.colorScheme.onBackground)
                if (t.isPaused) Text(stringResource(R.string.paused), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        when {
            phase == TimerPhase.RED && !work -> Text(stringResource(R.string.timer_red_body), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            phase == TimerPhase.GREEN -> Text(stringResource(R.string.timer_green_body), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> {}
        }
        if (!work && phase != TimerPhase.GREEN) Text(tip, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp).widthIn(max = 360.dp))
        if (nextTitle != null && !work) {
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.coming_up_next).uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(nextTitle, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            nextDetail?.let { Text(it, color = if (phase == TimerPhase.YELLOW) Brand.Yellow else MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center) }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onPauseResume, Modifier.size(52.dp)) { Icon(if (t.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, stringResource(if (t.isPaused) R.string.resume else R.string.pause)) }
            FilledTonalButton({ onAdd(-15) }) { Text("−15") }
            FilledTonalButton({ onAdd(15) }) { Text("+15") }
            FilledTonalButton({ onAdd(30) }) { Text("+30") }
            IconButton(onRestart, Modifier.size(52.dp)) { Icon(Icons.Default.Replay, stringResource(R.string.restart)) }
        }
        Spacer(Modifier.height(10.dp))
        if (phase == TimerPhase.GREEN) {
            Button(onContinue, Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = Brand.Green, contentColor = Brand.Black)) {
                Text(stringResource(if (work) R.string.complete_block else R.string.start_next_set), style = MaterialTheme.typography.titleMedium)
            }
            if (!work) Text(stringResource(R.string.green_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
        } else {
            Button(onSkip, Modifier.fillMaxWidth().height(56.dp)) {
                Icon(Icons.Default.SkipNext, null); Text(stringResource(if (work) R.string.complete_block else R.string.skip_rest))
            }
        }
        if (!work) Text(stringResource(R.string.heart_disclaimer), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
    }
}
