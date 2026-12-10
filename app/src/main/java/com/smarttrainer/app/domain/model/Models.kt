package com.smarttrainer.app.domain.model

import kotlinx.serialization.Serializable

/** Supported content languages. Order matches translation arrays: es, en, pt, fr, ja. */
enum class Lang(val tag: String) {
    ES("es"), EN("en"), PT("pt"), FR("fr"), JA("ja");

    companion object {
        fun fromTag(tag: String?): Lang =
            entries.firstOrNull { tag != null && tag.startsWith(it.tag) } ?: EN
    }
}

/** Text in the five supported languages. */
@Serializable
data class LText(val es: String, val en: String, val pt: String, val fr: String, val ja: String) {
    fun get(lang: Lang): String = when (lang) {
        Lang.ES -> es; Lang.EN -> en; Lang.PT -> pt; Lang.FR -> fr; Lang.JA -> ja
    }

    companion object {
        /** Parses "es|en|pt|fr|ja". */
        fun of(s: String): LText {
            val p = s.split("|")
            require(p.size == 5) { "Expected 5 translations: $s" }
            return LText(p[0], p[1], p[2], p[3], p[4])
        }
    }
}

enum class Sex { MALE, FEMALE, UNSPECIFIED }
enum class Experience { BEGINNER, INTERMEDIATE, ADVANCED }
enum class ActivityLevel { SEDENTARY, LIGHT, MODERATE, HIGH }

enum class Goal { HYPERTROPHY, ARMS, STRENGTH, FAT_LOSS, ENDURANCE, MOBILITY, HEALTH }

enum class Muscle {
    CHEST, BACK, SHOULDERS, BICEPS, TRICEPS, FOREARMS, ABS, OBLIQUES,
    GLUTES, QUADS, HAMSTRINGS, CALVES, TRAPS
}

enum class Mechanic { COMPOUND, ISOLATION, CARDIO, MOBILITY }

enum class Pattern {
    HPUSH, VPUSH, FLY, HPULL, VPULL, REAR_DELT, LATERAL, SHRUG,
    SQUAT, HINGE, LUNGE, KNEE_EXT, KNEE_FLEX, HIP_EXT, HIP_ABD, HIP_ADD, CALF,
    ELBOW_FLEX, ELBOW_EXT, WRIST, CORE, CARDIO, MOBILITY
}

enum class Equipment {
    BODYWEIGHT, BARBELL, DUMBBELL, EZ_BAR, PLATES, BENCH, SMITH, CABLE, BANDS, PULLUP_BAR,
    CHEST_PRESS, SHOULDER_PRESS, PEC_DECK, LAT_PULLDOWN, SEATED_ROW, LOW_ROW,
    LEG_PRESS, HACK_SQUAT, LEG_EXTENSION, SEATED_LEG_CURL, LYING_LEG_CURL, ASSISTED_PULLUP_DIP,
    BICEPS_MACHINE, TRICEPS_MACHINE, AB_MACHINE, ABDUCTOR, ADDUCTOR, GLUTE_MACHINE,
    HIP_THRUST_MACHINE, CALF_MACHINE, TREADMILL, BIKE, RECUMBENT_BIKE, ELLIPTICAL,
    STAIR_CLIMBER, ROWER
}

data class Exercise(
    val id: String,
    val name: LText,
    val pattern: Pattern,
    val primary: Muscle,
    val secondary: List<Muscle>,
    /** All listed items are required. */
    val equipment: Set<Equipment>,
    val mechanic: Mechanic,
    /** 1 = beginner, 2 = intermediate, 3 = advanced. */
    val difficulty: Int,
    val unilateral: Boolean,
    /** Smallest sensible load increment in kg. */
    val increment: Double,
) {
    fun isAvailable(owned: Set<Equipment>): Boolean = owned.containsAll(equipment)
    val usesLoad: Boolean get() = mechanic == Mechanic.COMPOUND || mechanic == Mechanic.ISOLATION
}

@Serializable
data class UserProfile(
    val name: String = "",
    val sex: Sex = Sex.UNSPECIFIED,
    val age: Int = 25,
    val heightCm: Int = 170,
    val weightKg: Double = 70.0,
    val targetWeightKg: Double? = null,
    val experience: Experience = Experience.BEGINNER,
    val daysPerWeek: Int = 3,
    val minutesPerSession: Int = 60,
    val activity: ActivityLevel = ActivityLevel.MODERATE,
    val goal: Goal = Goal.HYPERTROPHY,
    val secondaryGoals: Set<Goal> = emptySet(),
    val priorityMuscles: Set<Muscle> = emptySet(),
    val equipment: Set<Equipment> = Equipment.entries.toSet(),
    val limitations: Set<Muscle> = emptySet(),
    val injuriesNote: String = "",
    /** ISO day numbers 1 (Mon) .. 7 (Sun). */
    val trainingDays: Set<Int> = setOf(1, 3, 5),
    val medicalFlags: Set<MedicalFlag> = emptySet(),
    val medicalAcknowledged: Boolean = false,
    val homeTraining: Boolean = false,
) {
    val isMinor: Boolean get() = age < 18
    val needsProfessionalClearance: Boolean get() = medicalFlags.isNotEmpty()
}

enum class MedicalFlag { HEART, HYPERTENSION, PREGNANCY, RECENT_SURGERY, DIABETES, JOINT_PAIN, OTHER }

enum class BlockType { WARMUP, MOBILITY, MAIN, SECONDARY, ISOLATION, ACCESSORY, COOLDOWN }

/** Why the engine chose something; rendered with localized strings. */
enum class Reason {
    PRIORITY_MUSCLE, COMPOUND_FIRST, ISOLATION_DETAIL, BALANCE, ARM_SPECIALIZATION,
    INDIRECT_ARM_WORK, EQUIPMENT_SUBSTITUTE, BEGINNER_FRIENDLY, LIMITATION_AVOIDED, CARDIO_HEALTH
}

@Serializable
data class PlannedExercise(
    val exerciseId: String,
    val block: BlockType,
    val sets: Int,
    val repMin: Int,
    val repMax: Int,
    val rir: Int,
    val restSeconds: Int,
    val warmupSets: Int,
    val reasons: List<Reason>,
    /** For cardio / mobility blocks: duration instead of reps. */
    val durationSeconds: Int = 0,
)

@Serializable
data class PlannedDay(
    val index: Int,
    val nameKey: DayName,
    val focus: List<Muscle>,
    val exercises: List<PlannedExercise>,
    val estimatedMinutes: Int,
)

enum class DayName { FULL_A, FULL_B, FULL_C, UPPER, LOWER, PUSH, PULL, LEGS, ARMS, UPPER_ARMS, HOME_FULL }

enum class SplitType { FULL_BODY, UPPER_LOWER, PPL, PPL_UPPER_LOWER, PPL_X2, ARM_SPECIALIZATION, HOME }

@Serializable
data class TrainingPlan(
    val split: SplitType,
    val days: List<PlannedDay>,
    val createdAt: Long,
    val weekInMesocycle: Int = 1,
)

data class SetRecord(
    val reps: Int,
    val weightKg: Double,
    val rir: Int?,
    val pain: Boolean = false,
    val badTechnique: Boolean = false,
)
