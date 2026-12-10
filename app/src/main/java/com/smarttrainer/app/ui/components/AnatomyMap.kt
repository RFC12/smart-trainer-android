package com.smarttrainer.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.smarttrainer.app.R
import com.smarttrainer.app.domain.model.Muscle

/** Normalized (0..1) regions on a front or back silhouette. Original, schematic illustration. */
private data class Region(val muscle: Muscle, val r: Rect)

private fun rr(m: Muscle, l: Float, t: Float, w: Float, h: Float) = Region(m, Rect(l, t, l + w, t + h))
private fun mirror(m: Muscle, l: Float, t: Float, w: Float, h: Float) = listOf(rr(m, l, t, w, h), rr(m, 1f - l - w, t, w, h))

private val FRONT: List<Region> = buildList {
    addAll(mirror(Muscle.SHOULDERS, 0.20f, 0.19f, 0.13f, 0.07f))
    addAll(mirror(Muscle.CHEST, 0.33f, 0.20f, 0.16f, 0.09f))
    addAll(mirror(Muscle.BICEPS, 0.15f, 0.27f, 0.09f, 0.11f))
    addAll(mirror(Muscle.FOREARMS, 0.10f, 0.39f, 0.09f, 0.12f))
    add(rr(Muscle.ABS, 0.40f, 0.30f, 0.20f, 0.17f))
    addAll(mirror(Muscle.OBLIQUES, 0.32f, 0.31f, 0.07f, 0.14f))
    addAll(mirror(Muscle.QUADS, 0.31f, 0.52f, 0.16f, 0.19f))
    addAll(mirror(Muscle.CALVES, 0.33f, 0.75f, 0.11f, 0.15f))
    add(rr(Muscle.TRAPS, 0.40f, 0.15f, 0.20f, 0.04f))
}

private val BACK: List<Region> = buildList {
    add(rr(Muscle.TRAPS, 0.36f, 0.15f, 0.28f, 0.09f))
    addAll(mirror(Muscle.SHOULDERS, 0.20f, 0.19f, 0.13f, 0.07f))
    addAll(mirror(Muscle.BACK, 0.33f, 0.25f, 0.16f, 0.19f))
    addAll(mirror(Muscle.TRICEPS, 0.15f, 0.27f, 0.09f, 0.11f))
    addAll(mirror(Muscle.FOREARMS, 0.10f, 0.39f, 0.09f, 0.12f))
    addAll(mirror(Muscle.GLUTES, 0.32f, 0.45f, 0.17f, 0.09f))
    addAll(mirror(Muscle.HAMSTRINGS, 0.31f, 0.55f, 0.16f, 0.17f))
    addAll(mirror(Muscle.CALVES, 0.33f, 0.74f, 0.11f, 0.15f))
}

@Composable
fun AnatomyMap(
    colorFor: (Muscle) -> Color,
    onSelect: (Muscle) -> Unit,
    modifier: Modifier = Modifier,
    selected: Set<Muscle> = emptySet(),
) {
    val outline = MaterialTheme.colorScheme.surfaceContainerHighest
    val sel = MaterialTheme.colorScheme.primary
    val desc = stringResource(R.string.cd_anatomy)
    Row(modifier.fillMaxWidth().semantics { contentDescription = desc }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(R.string.front to FRONT, R.string.back to BACK).forEach { (label, regions) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(
                    Modifier.fillMaxWidth().aspectRatio(0.5f).pointerInput(regions) {
                        detectTapGestures { p ->
                            val x = p.x / size.width; val y = p.y / size.height
                            regions.firstOrNull { it.r.contains(Offset(x, y)) }?.let { onSelect(it.muscle) }
                        }
                    }
                ) {
                    val w = size.width; val h = size.height
                    fun box(l: Float, t: Float, ww: Float, hh: Float, c: Color, rad: Float = 40f) =
                        drawRoundRect(c, Offset(l * w, t * h), Size(ww * w, hh * h), CornerRadius(rad, rad))
                    // Schematic body outline
                    drawCircle(outline, 0.075f * w, Offset(0.5f * w, 0.08f * h))
                    box(0.45f, 0.13f, 0.10f, 0.04f, outline, 10f)
                    box(0.20f, 0.17f, 0.60f, 0.33f, outline, 60f)
                    box(0.09f, 0.20f, 0.14f, 0.32f, outline); box(0.77f, 0.20f, 0.14f, 0.32f, outline)
                    box(0.29f, 0.48f, 0.20f, 0.44f, outline); box(0.51f, 0.48f, 0.20f, 0.44f, outline)
                    regions.forEach { reg ->
                        val c = colorFor(reg.muscle)
                        drawRoundRect(c, Offset(reg.r.left * w, reg.r.top * h), Size(reg.r.width * w, reg.r.height * h), CornerRadius(24f, 24f))
                        if (reg.muscle in selected) drawRoundRect(sel, Offset(reg.r.left * w, reg.r.top * h), Size(reg.r.width * w, reg.r.height * h), CornerRadius(24f, 24f), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                    }
                }
                Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
