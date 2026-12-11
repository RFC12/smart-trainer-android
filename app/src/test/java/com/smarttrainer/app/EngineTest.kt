package com.smarttrainer.app

import com.smarttrainer.app.data.catalog.ExerciseCatalog
import com.smarttrainer.app.data.catalog.Names
import com.smarttrainer.app.data.catalog.TechniqueGuide
import com.smarttrainer.app.domain.engine.Nutrition
import com.smarttrainer.app.domain.engine.ProgressionAction
import com.smarttrainer.app.domain.engine.ProgressionEngine
import com.smarttrainer.app.domain.engine.RecoveryEstimator
import com.smarttrainer.app.domain.engine.RecoveryStatus
import com.smarttrainer.app.domain.engine.RestCalculator
import com.smarttrainer.app.domain.engine.RestTimerState
import com.smarttrainer.app.domain.engine.RoutineGenerator
import com.smarttrainer.app.domain.engine.SafetyRules
import com.smarttrainer.app.domain.engine.Symptom
import com.smarttrainer.app.domain.engine.SymptomAction
import com.smarttrainer.app.domain.engine.TimerPhase
import com.smarttrainer.app.domain.model.BlockType
import com.smarttrainer.app.domain.model.DayName
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Experience
import com.smarttrainer.app.domain.model.Goal
import com.smarttrainer.app.domain.model.Lang
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.MedicalFlag
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Pattern
import com.smarttrainer.app.domain.model.SetRecord
import com.smarttrainer.app.domain.model.Sex
import com.smarttrainer.app.domain.model.SplitType
import com.smarttrainer.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test fun atLeast150UniqueExercises() {
        assertTrue(ExerciseCatalog.all.size >= 150)
        assertEquals(ExerciseCatalog.all.size, ExerciseCatalog.all.map { it.id }.toSet().size)
    }

    @Test fun everyExerciseHasAllLanguagesAndTechnique() {
        ExerciseCatalog.all.forEach { e ->
            Lang.entries.forEach { l -> assertTrue("${e.id} $l", e.name.get(l).isNotBlank()) }
            assertNotNull(TechniqueGuide.forPattern(e.pattern))
        }
        Pattern.entries.forEach { p -> assertTrue(TechniqueGuide.forPattern(p).steps.size >= 3) }
        Muscle.entries.forEach { assertNotNull(Names.muscles[it]) }
        Equipment.entries.forEach { assertNotNull(Names.equipment[it]) }
    }

    @Test fun requiredMachinesAndArmExercisesExist() {
        val ids = ExerciseCatalog.all.map { it.id }.toSet()
        listOf("db_curl", "alternating_db_curl", "hammer_curl", "incline_db_curl", "concentration_curl", "preacher_curl_ez",
            "cable_curl", "ez_bar_curl", "reverse_curl", "machine_curl", "triceps_pushdown", "rope_pushdown", "overhead_cable_ext",
            "single_arm_pushdown", "assisted_dip", "close_grip_bench", "db_overhead_ext", "wrist_curl", "reverse_wrist_curl")
            .forEach { assertTrue(it, it in ids) }
        Equipment.entries.forEach { eq -> assertTrue("no exercise for $eq", ExerciseCatalog.all.any { eq in it.equipment }) }
    }

    @Test fun searchWorksAcrossLanguagesAndAccents() {
        assertTrue(ExerciseCatalog.search("jalon").any { it.id == "lat_pulldown" })
        assertTrue(ExerciseCatalog.search("lat pulldown").any { it.id == "lat_pulldown" })
        assertTrue(ExerciseCatalog.search("ラットプルダウン").any { it.id == "lat_pulldown" })
        assertTrue(ExerciseCatalog.search("développé").isNotEmpty())
    }

    @Test fun busyMachineAlternativesKeepMuscleAndRespectEquipment() {
        val ex = ExerciseCatalog.get("leg_press")!!
        val owned = Equipment.entries.toSet() - Equipment.LEG_PRESS
        val alts = ExerciseCatalog.alternatives(ex, owned)
        assertTrue(alts.isNotEmpty())
        assertTrue(alts.all { it.isAvailable(owned) })
        assertEquals(Muscle.QUADS, alts.first().primary)
        assertEquals(Pattern.SQUAT, alts.first().pattern)
    }
}

class RoutineGeneratorTest {
    private val gen = RoutineGenerator()
    private fun profile(days: Int, goal: Goal = Goal.HYPERTROPHY, exp: Experience = Experience.INTERMEDIATE) =
        UserProfile(daysPerWeek = days, goal = goal, experience = exp, trainingDays = (1..days).toSet())

    @Test fun generatesForTwoToSixDays() {
        (2..6).forEach { d ->
            val plan = gen.generate(profile(d))
            assertEquals(d, plan.days.size)
            plan.days.forEach { day ->
                assertTrue(day.exercises.count { it.block in RoutineGenerator.WORK_BLOCKS && it.durationSeconds == 0 } >= 3)
                assertEquals(BlockType.WARMUP, day.exercises.first().block)
                assertEquals(BlockType.COOLDOWN, day.exercises.last().block)
            }
        }
    }

    @Test fun isDeterministic() {
        val p = profile(4)
        assertEquals(gen.generate(p, 0).days, gen.generate(p, 0).days)
    }

    @Test fun compoundsBeforeIsolation() {
        gen.generate(profile(4)).days.forEach { day ->
            val firstIso = day.exercises.indexOfFirst { it.block == BlockType.ISOLATION }
            val lastMain = day.exercises.indexOfLast { it.block == BlockType.MAIN }
            if (firstIso >= 0 && lastMain >= 0) assertTrue(lastMain < firstIso)
        }
    }

    @Test fun respectsEquipment() {
        val p = profile(3).copy(equipment = setOf(Equipment.DUMBBELL, Equipment.BANDS), homeTraining = true)
        val plan = gen.generate(p)
        assertEquals(SplitType.HOME, plan.split)
        plan.days.flatMap { it.exercises }.forEach { pe ->
            val e = ExerciseCatalog.get(pe.exerciseId)!!
            assertTrue(pe.exerciseId, e.isAvailable(setOf(Equipment.DUMBBELL, Equipment.BANDS, Equipment.BODYWEIGHT)))
        }
    }

    @Test fun avoidsLimitedMuscles() {
        val plan = gen.generate(profile(4).copy(limitations = setOf(Muscle.SHOULDERS)))
        plan.days.flatMap { it.exercises }.filter { it.block in RoutineGenerator.WORK_BLOCKS && it.durationSeconds == 0 }
            .forEach { assertFalse(ExerciseCatalog.get(it.exerciseId)!!.primary == Muscle.SHOULDERS) }
    }

    @Test fun armSpecializationDistributesArmVolumeWithoutDailyHammering() {
        val plan = gen.generate(profile(4, Goal.ARMS))
        assertEquals(SplitType.ARM_SPECIALIZATION, plan.split)
        val vol = RoutineGenerator.weeklyVolume(plan)
        val normal = RoutineGenerator.weeklyVolume(gen.generate(profile(4)))
        assertTrue(vol.getValue(Muscle.BICEPS) > normal.getValue(Muscle.BICEPS))
        val armDays = plan.days.count { d -> d.exercises.any { ExerciseCatalog.get(it.exerciseId)!!.primary == Muscle.BICEPS && it.durationSeconds == 0 } }
        assertTrue(armDays < plan.days.size)
        assertTrue(plan.days.any { it.nameKey == DayName.UPPER_ARMS })
    }

    @Test fun beginnersGetSimpleExercisesAndMinorsConservativeLoads() {
        val b = gen.generate(profile(3, exp = Experience.BEGINNER))
        b.days.flatMap { it.exercises }.forEach { assertTrue(ExerciseCatalog.get(it.exerciseId)!!.difficulty <= 2) }
        val minor = gen.generate(profile(3, Goal.STRENGTH).copy(age = 15))
        minor.days.flatMap { it.exercises }.filter { it.durationSeconds == 0 }.forEach {
            assertTrue(it.repMin >= 8); assertTrue(it.rir >= 3); assertTrue(it.sets <= 3)
        }
    }

    @Test fun respectsTimeBudget() {
        val plan = gen.generate(profile(3).copy(minutesPerSession = 40))
        plan.days.forEach { assertTrue("${it.estimatedMinutes}", it.estimatedMinutes <= 40 || it.exercises.count { e -> e.block in RoutineGenerator.WORK_BLOCKS } <= 3) }
    }

    @Test fun everyExerciseExplainsWhy() {
        gen.generate(profile(5)).days.flatMap { it.exercises }.forEach { assertTrue(it.reasons.isNotEmpty()) }
    }
}

class ProgressionTest {
    private fun s(vararg reps: Int, w: Double = 50.0, rir: Int = 2) = reps.map { SetRecord(it, w, rir) }

    @Test fun increasesOnlyWhenAllSetsHitTop() {
        val a = ProgressionEngine.advise(listOf(s(12, 12, 12)), 8, 12, 2.5)
        assertEquals(ProgressionAction.INCREASE, a.action); assertEquals(52.5, a.suggestedWeightKg!!, 0.001)
        assertEquals(ProgressionAction.ADD_REPS, ProgressionEngine.advise(listOf(s(12, 11, 10)), 8, 12, 2.5).action)
    }

    @Test fun neverIncreasesWithPainOrBadTechniqueOrFailure() {
        assertEquals(ProgressionAction.HOLD_PAIN, ProgressionEngine.advise(listOf(s(12, 12) + SetRecord(0, 50.0, null, pain = true)), 8, 12, 2.5).action)
        assertEquals(ProgressionAction.HOLD_TECHNIQUE, ProgressionEngine.advise(listOf(listOf(SetRecord(12, 50.0, 2, badTechnique = true))), 8, 12, 2.5).action)
        assertEquals(ProgressionAction.HOLD, ProgressionEngine.advise(listOf(s(12, 12, 12, rir = 0)), 8, 12, 2.5).action)
    }

    @Test fun decreasesAfterTwoSessionsBelowMinimum() {
        val a = ProgressionEngine.advise(listOf(s(6, 5, 5), s(6, 6, 5)), 8, 12, 2.5)
        assertEquals(ProgressionAction.DECREASE, a.action); assertTrue(a.suggestedWeightKg!! < 50.0)
        assertEquals(ProgressionAction.ADD_REPS, ProgressionEngine.advise(listOf(s(6, 5, 5), s(10, 9, 9)), 8, 12, 2.5).action)
    }

    @Test fun detectsStallAndSuggestsDeload() {
        val stalled = listOf(s(8, 8, w = 60.0), s(8, 8, w = 60.0), s(8, 8, w = 60.0), s(9, 9, w = 60.0))
        assertTrue(ProgressionEngine.isStalled(stalled))
        assertEquals(ProgressionAction.DELOAD, ProgressionEngine.advise(stalled, 8, 12, 2.5).action)
        assertFalse(ProgressionEngine.isStalled(listOf(s(10, w = 60.0), s(9, w = 60.0), s(8, w = 60.0), s(8, w = 60.0))))
    }

    @Test fun noDataWithoutHistory() = assertEquals(ProgressionAction.NO_DATA, ProgressionEngine.advise(emptyList(), 8, 12, 2.5).action)

    @Test fun epley() = assertEquals(133.33, ProgressionEngine.estimated1RM(100.0, 10), 0.01)
}

class RestTest {
    @Test fun rangesByExerciseType() {
        assertTrue(RestCalculator.baseRest(Mechanic.ISOLATION, Goal.HYPERTROPHY, 12) in 60..120)
        assertTrue(RestCalculator.baseRest(Mechanic.COMPOUND, Goal.HYPERTROPHY, 10) in 120..180)
        assertTrue(RestCalculator.baseRest(Mechanic.COMPOUND, Goal.STRENGTH, 5) in 180..300)
    }

    @Test fun adaptsToEffortAndFatigue() {
        val base = RestCalculator.adaptiveRest(Mechanic.COMPOUND, Goal.HYPERTROPHY, 10, Experience.INTERMEDIATE, 2)
        assertTrue(RestCalculator.adaptiveRest(Mechanic.COMPOUND, Goal.HYPERTROPHY, 10, Experience.INTERMEDIATE, 0) > base)
        assertTrue(RestCalculator.adaptiveRest(Mechanic.COMPOUND, Goal.HYPERTROPHY, 10, Experience.INTERMEDIATE, 4) < base)
        assertTrue(RestCalculator.adaptiveRest(Mechanic.COMPOUND, Goal.HYPERTROPHY, 10, Experience.INTERMEDIATE, 2, repDrop = 4) > base)
    }
}

class RestTimerTest {
    @Test fun redYellowGreenTransitions() {
        val t = RestTimerState.start(0, 90)
        assertEquals(TimerPhase.RED, t.phase(0))
        assertEquals(TimerPhase.RED, t.phase(79_000))
        assertEquals(TimerPhase.YELLOW, t.phase(81_000))
        assertEquals(TimerPhase.GREEN, t.phase(90_000))
        assertEquals(TimerPhase.GREEN, t.phase(500_000))
    }

    @Test fun shortRestYellowThreshold() {
        assertEquals(3_000L, RestTimerState.yellowThresholdMs(10_000))
        assertEquals(10_000L, RestTimerState.yellowThresholdMs(120_000))
    }

    @Test fun pauseResumeSurvivesTimePassing() {
        var t = RestTimerState.start(0, 60)
        t = t.pause(10_000)
        assertEquals(50_000, t.remainingMs(999_999))
        t = t.resume(1_000_000)
        assertEquals(50_000, t.remainingMs(1_000_000))
        assertEquals(20_000, t.remainingMs(1_030_000))
    }

    @Test fun addReduceRestartSkip() {
        var t = RestTimerState.start(0, 60)
        t = t.add(10_000, 30_000); assertEquals(80_000, t.remainingMs(10_000))
        t = t.add(10_000, -15_000); assertEquals(65_000, t.remainingMs(10_000))
        assertEquals(t.totalMs, t.restart(20_000).remainingMs(20_000))
        assertEquals(TimerPhase.GREEN, t.skip(30_000).phase(30_000))
    }

    @Test fun derivedFromWallClockAfterProcessDeath() {
        val json = kotlinx.serialization.json.Json.encodeToString(RestTimerState.serializer(), RestTimerState.start(1_000, 120))
        val restored = kotlinx.serialization.json.Json.decodeFromString(RestTimerState.serializer(), json)
        assertEquals(60_000, restored.remainingMs(61_000))
    }
}

class SafetyAndNutritionTest {
    @Test fun seriousSymptomsStop() {
        assertEquals(SymptomAction.STOP_SEEK_CARE, SafetyRules.actionFor(setOf(Symptom.CHEST_PAIN)))
        assertEquals(SymptomAction.STOP_SEEK_CARE, SafetyRules.actionFor(setOf(Symptom.DIZZINESS, Symptom.MILD_DISCOMFORT)))
        assertEquals(SymptomAction.STOP_EXERCISE, SafetyRules.actionFor(setOf(Symptom.SHARP_PAIN)))
        assertEquals(SymptomAction.REDUCE_LOAD, SafetyRules.actionFor(setOf(Symptom.EXCESSIVE_FATIGUE)))
        assertEquals(SymptomAction.CONTINUE_CAREFULLY, SafetyRules.actionFor(setOf(Symptom.MILD_DISCOMFORT)))
    }

    @Test fun mifflinStJeor() {
        val p = UserProfile(sex = Sex.MALE, age = 30, heightCm = 180, weightKg = 80.0)
        assertEquals(1780, Nutrition.bmr(p)) // 800 + 1125 - 150 + 5
        assertEquals(1614, Nutrition.bmr(p.copy(sex = Sex.FEMALE)))
    }

    @Test fun noEnergyEstimateForMinors() {
        assertNull(Nutrition.bmr(UserProfile(age = 16)))
        assertNull(Nutrition.proteinRangeGrams(UserProfile(age = 16)))
    }

    @Test fun medicalFlagsRequireClearance() {
        assertTrue(UserProfile(medicalFlags = setOf(MedicalFlag.HEART)).needsProfessionalClearance)
        val plan = RoutineGenerator().generate(UserProfile(medicalFlags = setOf(MedicalFlag.HEART)))
        plan.days.flatMap { it.exercises }.filter { it.durationSeconds == 0 }.forEach { assertTrue(it.rir >= 3) }
    }

    @Test fun recoveryStatusEstimate() {
        val h = 3_600_000L
        assertEquals(RecoveryStatus.NO_DATA, RecoveryEstimator.status(null, 0))
        assertEquals(RecoveryStatus.HIGH_FATIGUE, RecoveryEstimator.status(RecoveryEstimator.MuscleLoad(0, 8.0), 10 * h))
        assertEquals(RecoveryStatus.RECENT, RecoveryEstimator.status(RecoveryEstimator.MuscleLoad(0, 3.0), 30 * h))
        assertEquals(RecoveryStatus.READY, RecoveryEstimator.status(RecoveryEstimator.MuscleLoad(0, 8.0), 60 * h))
        assertEquals(RecoveryStatus.NO_DATA, RecoveryEstimator.status(RecoveryEstimator.MuscleLoad(0, 8.0), 400 * h))
    }
}

class UpdateCheckerTest {
    @Test fun versionComparison() {
        assertTrue(com.smarttrainer.app.platform.UpdateChecker.isNewer("v0.2.0", "0.1.0"))
        assertTrue(com.smarttrainer.app.platform.UpdateChecker.isNewer("v1.0.10", "1.0.9"))
        assertFalse(com.smarttrainer.app.platform.UpdateChecker.isNewer("v0.1.0", "0.1.0"))
        assertFalse(com.smarttrainer.app.platform.UpdateChecker.isNewer("v0.1.0", "0.2.0"))
    }

    @Test fun parsesReleaseAndPicksApk() {
        val body = """{"tag_name":"v0.3.0","body":"notes","html_url":"https://x/rel","assets":[{"name":"SmartTrainer-v0.3.0.apk","browser_download_url":"https://x/a.apk"}]}"""
        val r = com.smarttrainer.app.platform.UpdateChecker.parse(body, "0.2.0")
        assertTrue(r is com.smarttrainer.app.platform.UpdateResult.Available)
        assertEquals("https://x/a.apk", (r as com.smarttrainer.app.platform.UpdateResult.Available).info.downloadUrl)
        assertEquals(com.smarttrainer.app.platform.UpdateResult.UpToDate, com.smarttrainer.app.platform.UpdateChecker.parse(body, "0.3.0"))
        assertEquals(com.smarttrainer.app.platform.UpdateResult.Failed, com.smarttrainer.app.platform.UpdateChecker.parse("nope", "0.1.0"))
    }
}
