package com.smarttrainer.app.domain.engine

import com.smarttrainer.app.domain.model.SetRecord
import kotlin.math.floor
import kotlin.math.roundToInt

enum class ProgressionAction { INCREASE, HOLD, ADD_REPS, DECREASE, HOLD_PAIN, HOLD_TECHNIQUE, DELOAD, NO_DATA }

data class ProgressionAdvice(
    val action: ProgressionAction,
    val suggestedWeightKg: Double?,
    val currentWeightKg: Double?,
)

/**
 * Double progression: first add reps inside the range; when every working set reaches the top of
 * the range with acceptable technique and at least 1 rep in reserve, suggest the smallest load
 * increment. Never increases on pain or poor technique. Suggestions always require confirmation.
 */
object ProgressionEngine {

    fun advise(
        sessions: List<List<SetRecord>>, // most recent first, working sets only
        repMin: Int,
        repMax: Int,
        increment: Double,
    ): ProgressionAdvice {
        val raw = sessions.firstOrNull().orEmpty()
        val last = raw.filter { it.reps > 0 }
        if (raw.isEmpty()) return ProgressionAdvice(ProgressionAction.NO_DATA, null, null)
        val weight = raw.maxOf { it.weightKg }
        if (raw.any { it.pain }) return ProgressionAdvice(ProgressionAction.HOLD_PAIN, weight, weight)
        if (last.isEmpty()) return ProgressionAdvice(ProgressionAction.NO_DATA, null, null)
        if (last.any { it.badTechnique }) return ProgressionAdvice(ProgressionAction.HOLD_TECHNIQUE, weight, weight)

        if (isStalled(sessions)) {
            return ProgressionAdvice(ProgressionAction.DELOAD, roundTo(weight * 0.9, increment), weight)
        }

        val allTop = last.all { it.reps >= repMax }
        val effortOk = last.all { (it.rir ?: 1) >= 1 }
        if (allTop && effortOk && weight > 0) {
            return ProgressionAdvice(ProgressionAction.INCREASE, weight + increment, weight)
        }
        if (allTop && weight == 0.0) return ProgressionAdvice(ProgressionAction.ADD_REPS, 0.0, 0.0)

        val belowMin = last.count { it.reps < repMin }
        val prevBelow = sessions.getOrNull(1)?.let { prev -> prev.isNotEmpty() && prev.count { it.reps < repMin } * 2 >= prev.size } ?: false
        if (belowMin * 2 >= last.size && prevBelow && weight > 0) {
            return ProgressionAdvice(ProgressionAction.DECREASE, roundTo(weight * 0.92, increment).coerceAtMost(weight - increment).coerceAtLeast(0.0), weight)
        }
        return ProgressionAdvice(if (allTop) ProgressionAction.HOLD else ProgressionAction.ADD_REPS, weight, weight)
    }

    /** Epley estimated 1RM. */
    fun estimated1RM(weightKg: Double, reps: Int): Double =
        if (reps <= 0) 0.0 else if (reps == 1) weightKg else weightKg * (1 + reps / 30.0)

    fun bestE1RM(sets: List<SetRecord>): Double = sets.maxOfOrNull { estimated1RM(it.weightKg, it.reps) } ?: 0.0

    /** Stalled when the best e1RM has not improved across the last 3 sessions after a peak (4 sessions needed). */
    fun isStalled(sessions: List<List<SetRecord>>): Boolean {
        if (sessions.size < 4) return false
        val e = sessions.take(4).map { bestE1RM(it) }
        val older = e[3]
        return e[0] <= older && e[1] <= older && e[2] <= older && older > 0
    }

    fun volume(sets: List<SetRecord>): Double = sets.sumOf { it.reps * it.weightKg }

    fun roundTo(value: Double, step: Double): Double =
        if (step <= 0) value else (floor(value / step + 0.5) * step).let { (it * 100).roundToInt() / 100.0 }
}
