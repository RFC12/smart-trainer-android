package com.smarttrainer.app.domain.engine

import com.smarttrainer.app.domain.model.ActivityLevel
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Sex
import com.smarttrainer.app.domain.model.UserProfile
import kotlin.math.roundToInt

enum class RecoveryStatus { NO_DATA, RECENT, HIGH_FATIGUE, READY }

/**
 * Estimates (not physiological measurements) from training history:
 * sets performed for a muscle and hours since it was last trained.
 */
object RecoveryEstimator {
    data class MuscleLoad(val lastTrainedAt: Long, val setsLast72h: Double)

    fun status(load: MuscleLoad?, now: Long): RecoveryStatus {
        if (load == null) return RecoveryStatus.NO_DATA
        val hours = (now - load.lastTrainedAt) / 3_600_000.0
        return when {
            hours > 24 * 14 -> RecoveryStatus.NO_DATA
            hours < 24 && load.setsLast72h >= 6 -> RecoveryStatus.HIGH_FATIGUE
            hours < 48 && load.setsLast72h >= 10 -> RecoveryStatus.HIGH_FATIGUE
            hours < 48 -> RecoveryStatus.RECENT
            else -> RecoveryStatus.READY
        }
    }

    fun estimatedReadyAt(load: MuscleLoad?): Long? = load?.let {
        val h = if (it.setsLast72h >= 10) 72 else 48
        it.lastTrainedAt + h * 3_600_000L
    }
}

enum class Symptom { SHARP_PAIN, DIZZINESS, CHEST_PAIN, ABNORMAL_BREATHING, SUDDEN_WEAKNESS, EXCESSIVE_FATIGUE, MILD_DISCOMFORT }

enum class SymptomAction { STOP_SEEK_CARE, STOP_EXERCISE, REDUCE_LOAD, CONTINUE_CAREFULLY }

object SafetyRules {
    fun actionFor(symptoms: Set<Symptom>): SymptomAction = when {
        symptoms.any { it in setOf(Symptom.CHEST_PAIN, Symptom.DIZZINESS, Symptom.ABNORMAL_BREATHING, Symptom.SUDDEN_WEAKNESS) } -> SymptomAction.STOP_SEEK_CARE
        Symptom.SHARP_PAIN in symptoms -> SymptomAction.STOP_EXERCISE
        Symptom.EXCESSIVE_FATIGUE in symptoms -> SymptomAction.REDUCE_LOAD
        else -> SymptomAction.CONTINUE_CAREFULLY
    }
}

object Nutrition {
    /** Mifflin–St Jeor resting energy expenditure. Only for adults; returns null otherwise. */
    fun bmr(p: UserProfile): Int? {
        if (p.isMinor) return null
        val base = 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age
        val v = when (p.sex) {
            Sex.MALE -> base + 5
            Sex.FEMALE -> base - 161
            Sex.UNSPECIFIED -> base - 78 // midpoint of both constants
        }
        return v.roundToInt()
    }

    fun activityFactor(a: ActivityLevel) = when (a) {
        ActivityLevel.SEDENTARY -> 1.2
        ActivityLevel.LIGHT -> 1.375
        ActivityLevel.MODERATE -> 1.55
        ActivityLevel.HIGH -> 1.725
    }

    fun tdee(p: UserProfile): Int? = bmr(p)?.let { (it * activityFactor(p.activity)).roundToInt() }

    /** Protein range 1.6–2.2 g/kg for resistance-trained adults (ISSN position stand). */
    fun proteinRangeGrams(p: UserProfile): Pair<Int, Int>? =
        if (p.isMinor) null else (1.6 * p.weightKg).roundToInt() to (2.2 * p.weightKg).roundToInt()

    /** Rough daily water guide: ~35 ml/kg, plus training. */
    fun waterLiters(p: UserProfile): Double = ((p.weightKg * 35) / 100).roundToInt() / 10.0
}

fun Muscle.isArm() = this == Muscle.BICEPS || this == Muscle.TRICEPS || this == Muscle.FOREARMS
