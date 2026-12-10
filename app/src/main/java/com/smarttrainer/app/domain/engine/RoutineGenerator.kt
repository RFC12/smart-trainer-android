package com.smarttrainer.app.domain.engine

import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.domain.model.BlockType
import com.smarttrainer.app.domain.model.DayName
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Exercise
import com.smarttrainer.app.domain.model.Experience
import com.smarttrainer.app.domain.model.Goal
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Pattern
import com.smarttrainer.app.domain.model.PlannedDay
import com.smarttrainer.app.domain.model.PlannedExercise
import com.smarttrainer.app.domain.model.Reason
import com.smarttrainer.app.domain.model.SplitType
import com.smarttrainer.app.domain.model.TrainingPlan
import com.smarttrainer.app.domain.model.UserProfile

/**
 * Deterministic, rule-based routine generator. Same profile -> same plan.
 * Order inside a day: warm-up, mobility, main compound lifts, secondary compounds,
 * isolation, accessories, cool-down.
 */
class RoutineGenerator(private val catalog: List<Exercise> = ExerciseCatalog.all) {

    private data class Slot(val pattern: Pattern, val block: BlockType, val prefer: Mechanic = Mechanic.COMPOUND, val variant: Int = 0)

    private fun s(p: Pattern, b: BlockType, m: Mechanic = if (b == BlockType.MAIN || b == BlockType.SECONDARY) Mechanic.COMPOUND else Mechanic.ISOLATION, v: Int = 0) = Slot(p, b, m, v)

    private val templates: Map<DayName, List<Slot>> = mapOf(
        DayName.FULL_A to listOf(s(Pattern.SQUAT, BlockType.MAIN), s(Pattern.HPUSH, BlockType.MAIN), s(Pattern.HPULL, BlockType.SECONDARY), s(Pattern.HINGE, BlockType.SECONDARY), s(Pattern.LATERAL, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.CORE, BlockType.ACCESSORY)),
        DayName.FULL_B to listOf(s(Pattern.HINGE, BlockType.MAIN), s(Pattern.VPUSH, BlockType.MAIN), s(Pattern.VPULL, BlockType.SECONDARY), s(Pattern.LUNGE, BlockType.SECONDARY), s(Pattern.FLY, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION), s(Pattern.CALF, BlockType.ACCESSORY)),
        DayName.FULL_C to listOf(s(Pattern.SQUAT, BlockType.MAIN, v = 1), s(Pattern.HPUSH, BlockType.MAIN, v = 1), s(Pattern.HPULL, BlockType.SECONDARY, v = 1), s(Pattern.KNEE_FLEX, BlockType.ISOLATION), s(Pattern.REAR_DELT, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION, v = 1), s(Pattern.CORE, BlockType.ACCESSORY, v = 1)),
        DayName.UPPER to listOf(s(Pattern.HPUSH, BlockType.MAIN), s(Pattern.HPULL, BlockType.MAIN), s(Pattern.VPUSH, BlockType.SECONDARY), s(Pattern.VPULL, BlockType.SECONDARY), s(Pattern.LATERAL, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION)),
        DayName.LOWER to listOf(s(Pattern.SQUAT, BlockType.MAIN), s(Pattern.HINGE, BlockType.MAIN), s(Pattern.LUNGE, BlockType.SECONDARY), s(Pattern.KNEE_EXT, BlockType.ISOLATION), s(Pattern.KNEE_FLEX, BlockType.ISOLATION), s(Pattern.CALF, BlockType.ACCESSORY), s(Pattern.CORE, BlockType.ACCESSORY)),
        DayName.PUSH to listOf(s(Pattern.HPUSH, BlockType.MAIN), s(Pattern.VPUSH, BlockType.SECONDARY), s(Pattern.HPUSH, BlockType.SECONDARY, v = 1), s(Pattern.FLY, BlockType.ISOLATION), s(Pattern.LATERAL, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION, v = 1)),
        DayName.PULL to listOf(s(Pattern.VPULL, BlockType.MAIN), s(Pattern.HPULL, BlockType.SECONDARY), s(Pattern.HPULL, BlockType.SECONDARY, v = 1), s(Pattern.REAR_DELT, BlockType.ISOLATION), s(Pattern.SHRUG, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION, v = 1)),
        DayName.LEGS to listOf(s(Pattern.SQUAT, BlockType.MAIN), s(Pattern.HINGE, BlockType.SECONDARY), s(Pattern.KNEE_EXT, BlockType.ISOLATION), s(Pattern.KNEE_FLEX, BlockType.ISOLATION), s(Pattern.HIP_EXT, BlockType.ACCESSORY, Mechanic.COMPOUND), s(Pattern.CALF, BlockType.ACCESSORY), s(Pattern.CORE, BlockType.ACCESSORY)),
        DayName.ARMS to listOf(s(Pattern.ELBOW_EXT, BlockType.MAIN, Mechanic.COMPOUND), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION, v = 1), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION, v = 1), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION, v = 2), s(Pattern.WRIST, BlockType.ACCESSORY), s(Pattern.WRIST, BlockType.ACCESSORY, v = 1)),
        DayName.UPPER_ARMS to listOf(s(Pattern.HPUSH, BlockType.MAIN), s(Pattern.VPULL, BlockType.MAIN), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.ELBOW_EXT, BlockType.ISOLATION), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION, v = 1), s(Pattern.ELBOW_EXT, BlockType.ISOLATION, v = 1), s(Pattern.WRIST, BlockType.ACCESSORY)),
        DayName.HOME_FULL to listOf(s(Pattern.SQUAT, BlockType.MAIN), s(Pattern.HPUSH, BlockType.MAIN), s(Pattern.HPULL, BlockType.SECONDARY), s(Pattern.HINGE, BlockType.SECONDARY), s(Pattern.VPUSH, BlockType.SECONDARY), s(Pattern.ELBOW_FLEX, BlockType.ISOLATION), s(Pattern.CORE, BlockType.ACCESSORY)),
    )

    fun chooseSplit(p: UserProfile): Pair<SplitType, List<DayName>> {
        val arms = p.goal == Goal.ARMS || Muscle.BICEPS in p.priorityMuscles || Muscle.TRICEPS in p.priorityMuscles
        val days = p.daysPerWeek.coerceIn(2, 6)
        if (p.homeTraining) return SplitType.HOME to List(days) { DayName.HOME_FULL }
        return when (days) {
            2 -> SplitType.FULL_BODY to listOf(DayName.FULL_A, DayName.FULL_B)
            3 -> if (arms) SplitType.ARM_SPECIALIZATION to listOf(DayName.FULL_A, DayName.UPPER_ARMS, DayName.FULL_B)
            else SplitType.FULL_BODY to listOf(DayName.FULL_A, DayName.FULL_B, DayName.FULL_C)
            4 -> if (arms) SplitType.ARM_SPECIALIZATION to listOf(DayName.UPPER, DayName.LOWER, DayName.UPPER_ARMS, DayName.LOWER)
            else SplitType.UPPER_LOWER to listOf(DayName.UPPER, DayName.LOWER, DayName.UPPER, DayName.LOWER)
            5 -> if (arms) SplitType.ARM_SPECIALIZATION to listOf(DayName.PUSH, DayName.PULL, DayName.LEGS, DayName.ARMS, DayName.LOWER)
            else SplitType.PPL_UPPER_LOWER to listOf(DayName.PUSH, DayName.PULL, DayName.LEGS, DayName.UPPER, DayName.LOWER)
            else -> if (p.experience == Experience.BEGINNER)
                SplitType.UPPER_LOWER to listOf(DayName.UPPER, DayName.LOWER, DayName.UPPER, DayName.LOWER, DayName.FULL_A, DayName.FULL_B)
            else SplitType.PPL_X2 to listOf(DayName.PUSH, DayName.PULL, DayName.LEGS, DayName.PUSH, DayName.PULL, DayName.LEGS)
        }
    }

    fun generate(profile: UserProfile, now: Long = System.currentTimeMillis()): TrainingPlan {
        val (split, dayNames) = chooseSplit(profile)
        val owned = if (profile.homeTraining) profile.equipment + Equipment.BODYWEIGHT else profile.equipment + Equipment.BODYWEIGHT
        val occurrences = mutableMapOf<DayName, Int>()
        val days = dayNames.mapIndexed { i, dn ->
            val occ = occurrences.getOrDefault(dn, 0)
            occurrences[dn] = occ + 1
            buildDay(i, dn, occ, profile, owned)
        }
        return TrainingPlan(split, days, now)
    }

    private fun maxDifficulty(p: UserProfile) = when {
        p.isMinor -> 1
        p.experience == Experience.BEGINNER -> 1
        p.experience == Experience.INTERMEDIATE -> 2
        else -> 3
    }

    private fun candidates(slot: Slot, p: UserProfile, owned: Set<Equipment>, used: Set<String>): List<Exercise> {
        val maxD = maxDifficulty(p)
        val base = catalog.filter {
            it.pattern == slot.pattern && it.isAvailable(owned) && it.id !in used &&
                it.mechanic != Mechanic.CARDIO && it.mechanic != Mechanic.MOBILITY &&
                it.primary !in p.limitations
        }
        val withinLevel = base.filter { it.difficulty <= maxD }.ifEmpty { base.filter { it.difficulty <= maxD + 1 } }
        // Prefer requested mechanic, then machines/stable variants for beginners, then id for determinism.
        return withinLevel.sortedWith(
            compareBy<Exercise>({ if (it.mechanic == slot.prefer) 0 else 1 }, { if (p.experience == Experience.BEGINNER) it.difficulty else -it.difficulty }, { it.id })
        )
    }

    private fun buildDay(index: Int, dn: DayName, occurrence: Int, p: UserProfile, owned: Set<Equipment>): PlannedDay {
        val slots = templates.getValue(dn)
        val used = mutableSetOf<String>()
        val working = mutableListOf<PlannedExercise>()
        for (slot in slots) {
            val c = candidates(slot, p, owned, used)
            if (c.isEmpty()) continue
            val ex = c[(slot.variant + occurrence) % c.size]
            used += ex.id
            working += prescribe(ex, slot.block, p)
        }

        val focus = working.mapNotNull { ExerciseCatalog.get(it.exerciseId)?.primary }.distinct()
        val warmup = warmupFor(focus, owned, p)
        val cooldown = cooldownFor(focus, owned)
        val finisher = if (p.goal in setOf(Goal.FAT_LOSS, Goal.ENDURANCE, Goal.HEALTH) || Goal.FAT_LOSS in p.secondaryGoals)
            cardio(owned)?.let { PlannedExercise(it.id, BlockType.ACCESSORY, 1, 0, 0, 0, 0, 0, listOf(Reason.CARDIO_HEALTH), durationSeconds = 12 * 60) } else null

        val all = (warmup + working + listOfNotNull(finisher) + cooldown).toMutableList()
        // Respect time budget: drop accessories/isolation from the end, keep at least 3 working exercises.
        while (estimateMinutes(all) > p.minutesPerSession && all.count { it.block in WORK_BLOCKS } > 3) {
            val idx = all.indexOfLast { it.block == BlockType.ACCESSORY || it.block == BlockType.ISOLATION }
                .takeIf { it >= 0 } ?: all.indexOfLast { it.block == BlockType.SECONDARY }
            if (idx < 0) break
            all.removeAt(idx)
        }
        return PlannedDay(index, dn, focus, all, estimateMinutes(all))
    }

    fun prescribe(ex: Exercise, block: BlockType, p: UserProfile): PlannedExercise {
        val compound = ex.mechanic == Mechanic.COMPOUND
        var (sets, lo, hi, rir) = when (p.goal) {
            Goal.HYPERTROPHY, Goal.ARMS -> if (compound) Rx(3, 6, 10, 2) else Rx(3, 10, 15, 1)
            Goal.STRENGTH -> if (compound && block == BlockType.MAIN) Rx(4, 3, 6, 2) else if (compound) Rx(3, 6, 8, 2) else Rx(2, 10, 12, 2)
            Goal.FAT_LOSS -> if (compound) Rx(3, 10, 15, 2) else Rx(3, 12, 20, 2)
            Goal.ENDURANCE -> Rx(2, 15, 20, 2)
            Goal.HEALTH, Goal.MOBILITY -> Rx(2, 8, 12, 3)
        }
        val reasons = mutableListOf<Reason>()
        when (block) {
            BlockType.MAIN, BlockType.SECONDARY -> reasons += Reason.COMPOUND_FIRST
            BlockType.ISOLATION -> reasons += Reason.ISOLATION_DETAIL
            else -> reasons += Reason.BALANCE
        }
        val armMuscles = setOf(Muscle.BICEPS, Muscle.TRICEPS, Muscle.FOREARMS)
        if (ex.primary in p.priorityMuscles) { sets += 1; reasons += Reason.PRIORITY_MUSCLE }
        if (p.goal == Goal.ARMS) {
            if (ex.primary in armMuscles && ex.primary !in p.priorityMuscles) { sets += 1; reasons += Reason.ARM_SPECIALIZATION }
            else if (ex.secondary.any { it in armMuscles } && compound) reasons += Reason.INDIRECT_ARM_WORK
        }
        if (p.experience == Experience.BEGINNER) {
            sets = sets.coerceAtMost(3); rir += 1; reasons += Reason.BEGINNER_FRIENDLY
        }
        if (p.isMinor) { lo = maxOf(lo, 8); hi = maxOf(hi, 12); rir = maxOf(rir, 3); sets = sets.coerceAtMost(3) }
        if (p.needsProfessionalClearance) { rir = maxOf(rir, 3) }
        val rest = RestCalculator.adaptiveRest(ex.mechanic, p.goal, hi, p.experience, rir)
        val warmups = if (block == BlockType.MAIN && compound && ex.increment > 0) (if (p.experience == Experience.BEGINNER) 1 else 2) else 0
        return PlannedExercise(ex.id, block, sets, lo, hi, rir, rest, warmups, reasons.distinct())
    }

    private data class Rx(val sets: Int, val lo: Int, val hi: Int, val rir: Int)

    private fun cardio(owned: Set<Equipment>): Exercise? =
        CARDIO_PREFERENCE.mapNotNull { ExerciseCatalog.get(it) }.firstOrNull { it.isAvailable(owned) }

    private fun warmupFor(focus: List<Muscle>, owned: Set<Equipment>, p: UserProfile): List<PlannedExercise> {
        val out = mutableListOf<PlannedExercise>()
        cardio(owned)?.let { out += PlannedExercise(it.id, BlockType.WARMUP, 1, 0, 0, 0, 0, 0, listOf(Reason.BALANCE), durationSeconds = 5 * 60) }
        val upper = focus.any { it in setOf(Muscle.CHEST, Muscle.BACK, Muscle.SHOULDERS, Muscle.BICEPS, Muscle.TRICEPS) }
        val lower = focus.any { it in setOf(Muscle.QUADS, Muscle.GLUTES, Muscle.HAMSTRINGS, Muscle.CALVES) }
        val ids = buildList {
            if (upper) { add("arm_circles"); add(if (Equipment.BANDS in owned) "band_dislocates" else "thoracic_rotation") }
            if (lower) { add("hip_circles"); add("worlds_greatest_stretch") }
            if (!upper && !lower) add("cat_cow")
        }
        ids.distinct().forEach { out += PlannedExercise(it, BlockType.MOBILITY, 1, 0, 0, 0, 0, 0, listOf(Reason.BALANCE), durationSeconds = 45) }
        return out
    }

    private fun cooldownFor(focus: List<Muscle>, owned: Set<Equipment>): List<PlannedExercise> {
        val ids = buildList {
            if (focus.any { it in setOf(Muscle.CHEST, Muscle.SHOULDERS) }) add("chest_stretch")
            if (focus.any { it in setOf(Muscle.HAMSTRINGS, Muscle.GLUTES) }) add("hamstring_stretch")
            if (focus.contains(Muscle.QUADS)) add("quad_stretch")
            if (focus.contains(Muscle.BACK)) add("child_pose")
            add("deep_breathing")
        }
        return ids.distinct().map { PlannedExercise(it, BlockType.COOLDOWN, 1, 0, 0, 0, 0, 0, listOf(Reason.BALANCE), durationSeconds = if (it == "deep_breathing") 90 else 40) }
    }

    companion object {
        val WORK_BLOCKS = setOf(BlockType.MAIN, BlockType.SECONDARY, BlockType.ISOLATION, BlockType.ACCESSORY)
        private val CARDIO_PREFERENCE = listOf("bike", "treadmill_walk", "elliptical", "recumbent_bike", "rower", "stair_climber", "jumping_jacks")

        /** Rough duration: 40 s per working set + rest, warm-up sets ~1 min, timed blocks by duration. */
        fun estimateMinutes(list: List<PlannedExercise>): Int {
            val sec = list.sumOf { pe ->
                if (pe.durationSeconds > 0) pe.durationSeconds + 15
                else pe.sets * (40 + pe.restSeconds) + pe.warmupSets * 60 + 60
            }
            return (sec / 60.0).let { kotlin.math.ceil(it).toInt() }
        }

        /** Weekly hard sets per muscle: primary counts 1, secondary 0.5. */
        fun weeklyVolume(plan: TrainingPlan): Map<Muscle, Double> {
            val v = mutableMapOf<Muscle, Double>()
            plan.days.flatMap { it.exercises }.filter { it.block in WORK_BLOCKS && it.durationSeconds == 0 }.forEach { pe ->
                val e = ExerciseCatalog.get(pe.exerciseId) ?: return@forEach
                v[e.primary] = (v[e.primary] ?: 0.0) + pe.sets
                e.secondary.forEach { m -> v[m] = (v[m] ?: 0.0) + pe.sets * 0.5 }
            }
            return v
        }
    }
}
