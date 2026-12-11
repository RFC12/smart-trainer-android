package com.smarttrainer.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.smarttrainer.app.R
import com.smarttrainer.app.domain.model.Muscle

/** Muscle area as a normalized ellipse (center x/y, radius x/y) over the illustration. */
private data class Region(val muscle: Muscle, val cx: Float, val cy: Float, val rx: Float, val ry: Float) {
    fun contains(x: Float, y: Float): Boolean {
        val dx = (x - cx) / rx; val dy = (y - cy) / ry
        return dx * dx + dy * dy <= 1.15f
    }
}

private fun pair(m: Muscle, cx: Float, cy: Float, rx: Float, ry: Float) =
    listOf(Region(m, cx, cy, rx, ry), Region(m, 1f - cx, cy, rx, ry))

/** Calibrated to res/drawable-nodpi/anatomy_front.jpg (452×678). */
private val FRONT: List<Region> = buildList {
    addAll(pair(Muscle.TRAPS, 0.40f, 0.175f, 0.045f, 0.022f))
    addAll(pair(Muscle.SHOULDERS, 0.30f, 0.225f, 0.05f, 0.045f))
    addAll(pair(Muscle.CHEST, 0.40f, 0.25f, 0.085f, 0.045f))
    addAll(pair(Muscle.BICEPS, 0.28f, 0.32f, 0.035f, 0.055f))
    addAll(pair(Muscle.FOREARMS, 0.235f, 0.43f, 0.035f, 0.07f))
    add(Region(Muscle.ABS, 0.50f, 0.36f, 0.06f, 0.085f))
    addAll(pair(Muscle.OBLIQUES, 0.40f, 0.37f, 0.025f, 0.06f))
    addAll(pair(Muscle.QUADS, 0.395f, 0.55f, 0.055f, 0.10f))
    addAll(pair(Muscle.CALVES, 0.39f, 0.78f, 0.03f, 0.07f))
}

/** Calibrated to res/drawable-nodpi/anatomy_back.png (scripts/render_anatomy_back.py). */
private val BACK: List<Region> = buildList {
    add(Region(Muscle.TRAPS, 0.50f, 0.21f, 0.10f, 0.06f))
    addAll(pair(Muscle.SHOULDERS, 0.30f, 0.225f, 0.055f, 0.045f))
    addAll(pair(Muscle.BACK, 0.40f, 0.32f, 0.075f, 0.09f))
    addAll(pair(Muscle.TRICEPS, 0.28f, 0.31f, 0.035f, 0.06f))
    addAll(pair(Muscle.FOREARMS, 0.23f, 0.43f, 0.032f, 0.075f))
    addAll(pair(Muscle.GLUTES, 0.43f, 0.50f, 0.065f, 0.055f))
    addAll(pair(Muscle.HAMSTRINGS, 0.40f, 0.62f, 0.05f, 0.095f))
    addAll(pair(Muscle.CALVES, 0.40f, 0.79f, 0.042f, 0.07f))
}

/**
 * Front and back anatomy illustrations with tappable muscles.
 * [colorFor] returns the highlight for a muscle, or null to leave it unmarked.
 */
@Composable
fun AnatomyMap(
    colorFor: (Muscle) -> Color?,
    onSelect: (Muscle) -> Unit,
    modifier: Modifier = Modifier,
    selected: Set<Muscle> = emptySet(),
) {
    val sel = MaterialTheme.colorScheme.primary
    val desc = stringResource(R.string.cd_anatomy)
    Row(modifier.fillMaxWidth().semantics { contentDescription = desc }, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(Triple(R.string.front, R.drawable.anatomy_front, FRONT), Triple(R.string.back, R.drawable.anatomy_back, BACK)).forEach { (label, img, regions) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().aspectRatio(452f / 678f).clip(RoundedCornerShape(16.dp))) {
                    Image(painterResource(img), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                    Canvas(
                        Modifier.fillMaxSize().pointerInput(regions) {
                            detectTapGestures { p ->
                                val x = p.x / size.width; val y = p.y / size.height
                                regions.firstOrNull { it.contains(x, y) }?.let { onSelect(it.muscle) }
                            }
                        }
                    ) {
                        val w = size.width; val h = size.height
                        regions.forEach { r ->
                            val tl = Offset((r.cx - r.rx) * w, (r.cy - r.ry) * h)
                            val sz = Size(2 * r.rx * w, 2 * r.ry * h)
                            colorFor(r.muscle)?.let { c -> drawOval(c.copy(alpha = 0.62f), tl, sz) }
                            if (r.muscle in selected) drawOval(sel, tl, sz, style = Stroke(2.5.dp.toPx()))
                        }
                    }
                }
                Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
