package com.smarttrainer.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.smarttrainer.app.R
import com.smarttrainer.app.data.catalog.Names
import com.smarttrainer.app.domain.engine.ProgressionAction
import com.smarttrainer.app.domain.engine.RecoveryStatus
import com.smarttrainer.app.domain.model.ActivityLevel
import com.smarttrainer.app.domain.model.BlockType
import com.smarttrainer.app.domain.model.DayName
import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Experience
import com.smarttrainer.app.domain.model.Goal
import com.smarttrainer.app.domain.model.LText
import com.smarttrainer.app.domain.model.Lang
import com.smarttrainer.app.domain.model.MedicalFlag
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Reason
import com.smarttrainer.app.domain.model.Sex
import com.smarttrainer.app.domain.model.SplitType

@Composable
@ReadOnlyComposable
fun currentLang(): Lang = Lang.fromTag(LocalConfiguration.current.locales[0]?.language)

@Composable
@ReadOnlyComposable
fun LText.t(): String = get(currentLang())

@Composable @ReadOnlyComposable fun Muscle.label() = Names.muscles.getValue(this).t()
@Composable @ReadOnlyComposable fun Equipment.label() = Names.equipment.getValue(this).t()

@Composable
fun Goal.label() = stringResource(when (this) {
    Goal.HYPERTROPHY -> R.string.goal_hypertrophy; Goal.ARMS -> R.string.goal_arms; Goal.STRENGTH -> R.string.goal_strength
    Goal.FAT_LOSS -> R.string.goal_fat_loss; Goal.ENDURANCE -> R.string.goal_endurance; Goal.MOBILITY -> R.string.goal_mobility
    Goal.HEALTH -> R.string.goal_health
})

@Composable
fun Experience.label() = stringResource(when (this) {
    Experience.BEGINNER -> R.string.exp_beginner; Experience.INTERMEDIATE -> R.string.exp_intermediate; Experience.ADVANCED -> R.string.exp_advanced
})

@Composable
fun Sex.label() = stringResource(when (this) { Sex.MALE -> R.string.sex_male; Sex.FEMALE -> R.string.sex_female; Sex.UNSPECIFIED -> R.string.sex_unspecified })

@Composable
fun ActivityLevel.label() = stringResource(when (this) {
    ActivityLevel.SEDENTARY -> R.string.act_sedentary; ActivityLevel.LIGHT -> R.string.act_light
    ActivityLevel.MODERATE -> R.string.act_moderate; ActivityLevel.HIGH -> R.string.act_high
})

@Composable
fun MedicalFlag.label() = stringResource(when (this) {
    MedicalFlag.HEART -> R.string.med_heart; MedicalFlag.HYPERTENSION -> R.string.med_hypertension
    MedicalFlag.PREGNANCY -> R.string.med_pregnancy; MedicalFlag.RECENT_SURGERY -> R.string.med_surgery
    MedicalFlag.DIABETES -> R.string.med_diabetes; MedicalFlag.JOINT_PAIN -> R.string.med_joint; MedicalFlag.OTHER -> R.string.med_other
})

@Composable
fun DayName.label() = stringResource(when (this) {
    DayName.FULL_A -> R.string.day_full_a; DayName.FULL_B -> R.string.day_full_b; DayName.FULL_C -> R.string.day_full_c
    DayName.UPPER -> R.string.day_upper; DayName.LOWER -> R.string.day_lower; DayName.PUSH -> R.string.day_push
    DayName.PULL -> R.string.day_pull; DayName.LEGS -> R.string.day_legs; DayName.ARMS -> R.string.day_arms
    DayName.UPPER_ARMS -> R.string.day_upper_arms; DayName.HOME_FULL -> R.string.day_home
})

@Composable
fun SplitType.label() = stringResource(when (this) {
    SplitType.FULL_BODY -> R.string.split_full; SplitType.UPPER_LOWER -> R.string.split_ul; SplitType.PPL -> R.string.split_ppl
    SplitType.PPL_UPPER_LOWER -> R.string.split_ppl_ul; SplitType.PPL_X2 -> R.string.split_ppl2
    SplitType.ARM_SPECIALIZATION -> R.string.split_arms; SplitType.HOME -> R.string.split_home
})

@Composable
fun BlockType.label() = stringResource(when (this) {
    BlockType.WARMUP -> R.string.block_warmup; BlockType.MOBILITY -> R.string.block_mobility; BlockType.MAIN -> R.string.block_main
    BlockType.SECONDARY -> R.string.block_secondary; BlockType.ISOLATION -> R.string.block_isolation
    BlockType.ACCESSORY -> R.string.block_accessory; BlockType.COOLDOWN -> R.string.block_cooldown
})

@Composable
fun Reason.label() = stringResource(when (this) {
    Reason.PRIORITY_MUSCLE -> R.string.reason_priority; Reason.COMPOUND_FIRST -> R.string.reason_compound
    Reason.ISOLATION_DETAIL -> R.string.reason_isolation; Reason.BALANCE -> R.string.reason_balance
    Reason.ARM_SPECIALIZATION -> R.string.reason_arms; Reason.INDIRECT_ARM_WORK -> R.string.reason_indirect_arms
    Reason.EQUIPMENT_SUBSTITUTE -> R.string.reason_substitute; Reason.BEGINNER_FRIENDLY -> R.string.reason_beginner
    Reason.LIMITATION_AVOIDED -> R.string.reason_limitation; Reason.CARDIO_HEALTH -> R.string.reason_cardio
})

@Composable
fun ProgressionAction.label() = stringResource(when (this) {
    ProgressionAction.INCREASE -> R.string.prog_increase; ProgressionAction.HOLD -> R.string.prog_hold
    ProgressionAction.ADD_REPS -> R.string.prog_add_reps; ProgressionAction.DECREASE -> R.string.prog_decrease
    ProgressionAction.HOLD_PAIN -> R.string.prog_pain; ProgressionAction.HOLD_TECHNIQUE -> R.string.prog_technique
    ProgressionAction.DELOAD -> R.string.prog_deload; ProgressionAction.NO_DATA -> R.string.prog_no_data
})

@Composable
fun RecoveryStatus.label() = stringResource(when (this) {
    RecoveryStatus.NO_DATA -> R.string.rec_no_data; RecoveryStatus.RECENT -> R.string.rec_recent
    RecoveryStatus.HIGH_FATIGUE -> R.string.rec_fatigue; RecoveryStatus.READY -> R.string.rec_ready
})

fun formatKg(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else String.format(java.util.Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')

fun formatClock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) String.format(java.util.Locale.US, "%d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
    else String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60)
}
