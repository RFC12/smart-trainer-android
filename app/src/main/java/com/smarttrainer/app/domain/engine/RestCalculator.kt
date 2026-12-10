package com.smarttrainer.app.domain.engine

import com.smarttrainer.app.domain.model.Experience
import com.smarttrainer.app.domain.model.Goal
import com.smarttrainer.app.domain.model.Mechanic

/**
 * Adaptive rest recommendation. Ranges are orientative (isolation 60–120 s, compound 120–180 s,
 * heavy strength 180–300 s) and adapted by effort (RIR), performance drop and experience.
 */
object RestCalculator {

    fun baseRest(mechanic: Mechanic, goal: Goal, repMax: Int): Int = when (mechanic) {
        Mechanic.ISOLATION -> if (goal == Goal.FAT_LOSS || goal == Goal.ENDURANCE) 60 else 90
        Mechanic.COMPOUND -> when {
            goal == Goal.STRENGTH && repMax <= 6 -> 210
            goal == Goal.FAT_LOSS || goal == Goal.ENDURANCE -> 90
            else -> 150
        }
        Mechanic.CARDIO, Mechanic.MOBILITY -> 30
    }

    /**
     * @param lastRir reps in reserve reported for the set just finished (null if unknown)
     * @param repDrop reps lost compared with the previous set of the same exercise
     */
    fun adaptiveRest(
        mechanic: Mechanic,
        goal: Goal,
        repMax: Int,
        experience: Experience,
        lastRir: Int?,
        repDrop: Int = 0,
        highFatigue: Boolean = false,
    ): Int {
        var r = baseRest(mechanic, goal, repMax)
        if (lastRir != null) {
            if (lastRir <= 0) r += 30
            else if (lastRir >= 3) r -= 15
        }
        if (repDrop >= 3) r += 30
        if (highFatigue) r += 30
        if (experience == Experience.BEGINNER && mechanic == Mechanic.COMPOUND) r += 0
        val (lo, hi) = range(mechanic, goal, repMax)
        return r.coerceIn(lo, hi)
    }

    fun range(mechanic: Mechanic, goal: Goal, repMax: Int): Pair<Int, Int> = when (mechanic) {
        Mechanic.ISOLATION -> 45 to 150
        Mechanic.COMPOUND -> if (goal == Goal.STRENGTH && repMax <= 6) 180 to 300 else 75 to 240
        else -> 15 to 90
    }
}
