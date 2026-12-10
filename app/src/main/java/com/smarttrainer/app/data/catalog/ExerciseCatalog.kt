package com.smarttrainer.app.data.catalog

import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.Exercise
import com.smarttrainer.app.domain.model.LText
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Pattern

/**
 * Built-in exercise library (offline). Names are given in es|en|pt|fr|ja.
 * Technique content lives in [TechniqueGuide], shared per movement pattern.
 */
object ExerciseCatalog {

    private fun x(
        id: String, pattern: Pattern, primary: Muscle, secondary: String, equipment: String,
        mechanic: Mechanic, difficulty: Int, unilateral: Boolean, names: String, increment: Double = 2.5,
    ) = Exercise(
        id = id,
        name = LText.of(names),
        pattern = pattern,
        primary = primary,
        secondary = if (secondary.isBlank()) emptyList() else secondary.split(",").map { Muscle.valueOf(it.trim()) },
        equipment = equipment.split("+").map { Equipment.valueOf(it.trim()) }.toSet(),
        mechanic = mechanic,
        difficulty = difficulty,
        unilateral = unilateral,
        increment = if (mechanic == Mechanic.COMPOUND || mechanic == Mechanic.ISOLATION) increment else 0.0,
    )

    private val C = Mechanic.COMPOUND
    private val I = Mechanic.ISOLATION
    private val K = Mechanic.CARDIO
    private val M = Mechanic.MOBILITY

    val all: List<Exercise> = listOf(
        // ---------- Chest ----------
        x("bench_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "BARBELL+BENCH", C, 2, false, "Press de banca|Bench press|Supino reto com barra|Développé couché|ベンチプレス"),
        x("incline_bench_press", Pattern.HPUSH, Muscle.CHEST, "SHOULDERS,TRICEPS", "BARBELL+BENCH", C, 2, false, "Press inclinado con barra|Incline barbell bench press|Supino inclinado com barra|Développé incliné à la barre|インクラインベンチプレス"),
        x("db_bench_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "DUMBBELL+BENCH", C, 1, false, "Press de banca con mancuernas|Dumbbell bench press|Supino com halteres|Développé couché aux haltères|ダンベルベンチプレス", 2.0),
        x("incline_db_press", Pattern.HPUSH, Muscle.CHEST, "SHOULDERS,TRICEPS", "DUMBBELL+BENCH", C, 1, false, "Press inclinado con mancuernas|Incline dumbbell press|Supino inclinado com halteres|Développé incliné aux haltères|インクラインダンベルプレス", 2.0),
        x("decline_db_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS", "DUMBBELL+BENCH", C, 2, false, "Press declinado con mancuernas|Decline dumbbell press|Supino declinado com halteres|Développé décliné aux haltères|デクラインダンベルプレス", 2.0),
        x("machine_chest_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "CHEST_PRESS", C, 1, false, "Chest press en máquina|Machine chest press|Supino na máquina|Presse pectorale à la machine|チェストプレス", 5.0),
        x("incline_machine_press", Pattern.HPUSH, Muscle.CHEST, "SHOULDERS,TRICEPS", "CHEST_PRESS", C, 1, false, "Chest press inclinado|Incline machine chest press|Supino inclinado na máquina|Presse pectorale inclinée|インクラインチェストプレス", 5.0),
        x("smith_bench_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "SMITH+BENCH", C, 1, false, "Press de banca en Smith|Smith machine bench press|Supino no Smith|Développé couché à la Smith|スミスマシンベンチプレス"),
        x("smith_incline_press", Pattern.HPUSH, Muscle.CHEST, "SHOULDERS,TRICEPS", "SMITH+BENCH", C, 1, false, "Press inclinado en Smith|Smith machine incline press|Supino inclinado no Smith|Développé incliné à la Smith|スミスマシンインクラインプレス"),
        x("push_up", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS,ABS", "BODYWEIGHT", C, 1, false, "Flexiones de pecho|Push-up|Flexão de braço|Pompes|腕立て伏せ", 0.0),
        x("incline_push_up", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "BODYWEIGHT", C, 1, false, "Flexiones inclinadas|Incline push-up|Flexão inclinada|Pompes inclinées|インクラインプッシュアップ", 0.0),
        x("band_chest_press", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "BANDS", C, 1, false, "Press de pecho con banda|Band chest press|Supino com elástico|Développé avec élastique|バンドチェストプレス", 0.0),
        x("pec_deck", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "PEC_DECK", I, 1, false, "Pec deck|Pec deck fly|Voador peitoral|Pec deck (butterfly)|ペックデック", 5.0),
        x("cable_crossover", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "CABLE", I, 2, false, "Cruce de poleas|Cable crossover|Crucifixo no cross-over|Écarté à la poulie vis-à-vis|ケーブルクロスオーバー"),
        x("low_cable_fly", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "CABLE", I, 2, false, "Aperturas desde polea baja|Low-to-high cable fly|Crucifixo na polia baixa|Écarté poulie basse|ローケーブルフライ"),
        x("db_fly", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "DUMBBELL+BENCH", I, 2, false, "Aperturas con mancuernas|Dumbbell fly|Crucifixo com halteres|Écarté couché aux haltères|ダンベルフライ", 2.0),
        x("incline_db_fly", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "DUMBBELL+BENCH", I, 2, false, "Aperturas inclinadas|Incline dumbbell fly|Crucifixo inclinado|Écarté incliné aux haltères|インクラインダンベルフライ", 2.0),
        x("band_fly", Pattern.FLY, Muscle.CHEST, "SHOULDERS", "BANDS", I, 1, false, "Aperturas con banda|Band chest fly|Crucifixo com elástico|Écarté avec élastique|バンドフライ", 0.0),
        x("assisted_dip", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "ASSISTED_PULLUP_DIP", C, 1, false, "Fondos asistidos|Assisted dip|Mergulho assistido|Dips assistés|アシステッドディップス", 5.0),
        x("dip", Pattern.HPUSH, Muscle.CHEST, "TRICEPS,SHOULDERS", "ASSISTED_PULLUP_DIP", C, 3, false, "Fondos en paralelas|Parallel bar dip|Mergulho nas paralelas|Dips aux barres parallèles|ディップス", 0.0),
        // ---------- Back: vertical pull ----------
        x("lat_pulldown", Pattern.VPULL, Muscle.BACK, "BICEPS,FOREARMS", "LAT_PULLDOWN", C, 1, false, "Jalón al pecho|Lat pulldown|Puxada frontal|Tirage vertical|ラットプルダウン", 5.0),
        x("close_grip_pulldown", Pattern.VPULL, Muscle.BACK, "BICEPS,FOREARMS", "LAT_PULLDOWN", C, 1, false, "Jalón con agarre cerrado|Close-grip lat pulldown|Puxada com pegada fechada|Tirage vertical prise serrée|クローズグリップラットプルダウン", 5.0),
        x("underhand_pulldown", Pattern.VPULL, Muscle.BACK, "BICEPS", "LAT_PULLDOWN", C, 1, false, "Jalón con agarre supino|Underhand lat pulldown|Puxada supinada|Tirage vertical en supination|リバースグリップラットプルダウン", 5.0),
        x("single_arm_cable_pulldown", Pattern.VPULL, Muscle.BACK, "BICEPS", "CABLE", C, 2, true, "Jalón unilateral en polea|Single-arm cable pulldown|Puxada unilateral na polia|Tirage unilatéral à la poulie|ワンアームケーブルプルダウン"),
        x("assisted_pull_up", Pattern.VPULL, Muscle.BACK, "BICEPS,FOREARMS", "ASSISTED_PULLUP_DIP", C, 1, false, "Dominadas asistidas|Assisted pull-up|Barra fixa assistida|Tractions assistées|アシステッドチンニング", 5.0),
        x("pull_up", Pattern.VPULL, Muscle.BACK, "BICEPS,FOREARMS", "PULLUP_BAR", C, 3, false, "Dominadas|Pull-up|Barra fixa|Tractions|懸垂", 0.0),
        x("chin_up", Pattern.VPULL, Muscle.BACK, "BICEPS", "PULLUP_BAR", C, 3, false, "Dominadas supinas|Chin-up|Barra fixa supinada|Tractions en supination|チンアップ", 0.0),
        x("straight_arm_pulldown", Pattern.VPULL, Muscle.BACK, "TRICEPS", "CABLE", I, 2, false, "Pullover en polea|Straight-arm cable pulldown|Pulldown com braços estendidos|Pull-over à la poulie|ストレートアームプルダウン"),
        x("db_pullover", Pattern.VPULL, Muscle.BACK, "CHEST,TRICEPS", "DUMBBELL+BENCH", I, 2, false, "Pullover con mancuerna|Dumbbell pullover|Pullover com halter|Pull-over avec haltère|ダンベルプルオーバー", 2.0),
        x("band_pulldown", Pattern.VPULL, Muscle.BACK, "BICEPS", "BANDS", C, 1, false, "Jalón con banda|Band lat pulldown|Puxada com elástico|Tirage avec élastique|バンドラットプルダウン", 0.0),
        // ---------- Back: horizontal pull ----------
        x("seated_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS,SHOULDERS", "SEATED_ROW", C, 1, false, "Remo sentado en máquina|Seated machine row|Remada sentada na máquina|Rowing assis à la machine|シーテッドロー", 5.0),
        x("low_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS", "LOW_ROW", C, 1, false, "Remo bajo en máquina|Low row machine|Remada baixa|Rowing bas|ローロー", 5.0),
        x("cable_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS", "CABLE", C, 1, false, "Remo en polea baja|Seated cable row|Remada na polia baixa|Tirage horizontal à la poulie|ケーブルロー"),
        x("barbell_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS,HAMSTRINGS", "BARBELL", C, 3, false, "Remo con barra|Barbell bent-over row|Remada curvada com barra|Rowing barre buste penché|バーベルベントオーバーロウ"),
        x("db_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS", "DUMBBELL+BENCH", C, 1, true, "Remo con mancuerna a una mano|One-arm dumbbell row|Remada unilateral com halter|Rowing unilatéral à l'haltère|ワンハンドダンベルロウ", 2.0),
        x("chest_supported_db_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS,SHOULDERS", "DUMBBELL+BENCH", C, 1, false, "Remo con apoyo en banco inclinado|Chest-supported dumbbell row|Remada com apoio no banco|Rowing buste appuyé aux haltères|インクラインダンベルロウ", 2.0),
        x("smith_row", Pattern.HPULL, Muscle.BACK, "BICEPS,TRAPS", "SMITH", C, 2, false, "Remo en Smith|Smith machine row|Remada no Smith|Rowing à la Smith|スミスマシンロウ"),
        x("inverted_row", Pattern.HPULL, Muscle.BACK, "BICEPS,ABS", "SMITH", C, 2, false, "Remo invertido|Inverted row|Remada invertida|Rowing inversé|インバーテッドロウ", 0.0),
        x("band_row", Pattern.HPULL, Muscle.BACK, "BICEPS", "BANDS", C, 1, false, "Remo con banda|Band row|Remada com elástico|Rowing avec élastique|バンドロウ", 0.0),
        x("single_arm_cable_row", Pattern.HPULL, Muscle.BACK, "BICEPS", "CABLE", C, 1, true, "Remo unilateral en polea|Single-arm cable row|Remada unilateral na polia|Rowing unilatéral à la poulie|ワンアームケーブルロウ"),
        // ---------- Shoulders ----------
        x("reverse_pec_deck", Pattern.REAR_DELT, Muscle.SHOULDERS, "TRAPS,BACK", "PEC_DECK", I, 1, false, "Pec deck invertido|Reverse pec deck|Crucifixo invertido na máquina|Pec deck inversé|リアデルトマシン", 5.0),
        x("face_pull", Pattern.REAR_DELT, Muscle.SHOULDERS, "TRAPS,BACK", "CABLE", I, 1, false, "Face pull|Face pull|Face pull|Face pull|フェイスプル"),
        x("rear_delt_db_fly", Pattern.REAR_DELT, Muscle.SHOULDERS, "TRAPS", "DUMBBELL", I, 2, false, "Pájaros con mancuernas|Bent-over rear delt fly|Crucifixo invertido com halteres|Oiseau aux haltères|リアレイズ", 1.0),
        x("band_pull_apart", Pattern.REAR_DELT, Muscle.SHOULDERS, "TRAPS", "BANDS", I, 1, false, "Separación de banda|Band pull-apart|Abertura com elástico|Écartement d'élastique|バンドプルアパート", 0.0),
        x("cable_rear_delt_fly", Pattern.REAR_DELT, Muscle.SHOULDERS, "TRAPS", "CABLE", I, 2, false, "Aperturas posteriores en polea|Cable rear delt fly|Crucifixo invertido na polia|Oiseau à la poulie|ケーブルリアデルトフライ"),
        x("machine_shoulder_press", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "SHOULDER_PRESS", C, 1, false, "Press de hombros en máquina|Machine shoulder press|Desenvolvimento na máquina|Développé épaules à la machine|ショルダープレスマシン", 5.0),
        x("db_shoulder_press", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "DUMBBELL+BENCH", C, 2, false, "Press de hombros con mancuernas|Seated dumbbell shoulder press|Desenvolvimento com halteres|Développé épaules aux haltères|ダンベルショルダープレス", 2.0),
        x("barbell_ohp", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS,ABS", "BARBELL", C, 3, false, "Press militar con barra|Barbell overhead press|Desenvolvimento militar com barra|Développé militaire|オーバーヘッドプレス"),
        x("smith_shoulder_press", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "SMITH+BENCH", C, 1, false, "Press de hombros en Smith|Smith machine shoulder press|Desenvolvimento no Smith|Développé épaules à la Smith|スミスマシンショルダープレス"),
        x("arnold_press", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "DUMBBELL+BENCH", C, 2, false, "Press Arnold|Arnold press|Desenvolvimento Arnold|Développé Arnold|アーノルドプレス", 2.0),
        x("pike_push_up", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "BODYWEIGHT", C, 2, false, "Flexiones en pica|Pike push-up|Flexão pike|Pompes piquées|パイクプッシュアップ", 0.0),
        x("band_shoulder_press", Pattern.VPUSH, Muscle.SHOULDERS, "TRICEPS", "BANDS", C, 1, false, "Press de hombros con banda|Band overhead press|Desenvolvimento com elástico|Développé épaules avec élastique|バンドショルダープレス", 0.0),
        x("db_lateral_raise", Pattern.LATERAL, Muscle.SHOULDERS, "TRAPS", "DUMBBELL", I, 1, false, "Elevaciones laterales con mancuernas|Dumbbell lateral raise|Elevação lateral com halteres|Élévations latérales aux haltères|サイドレイズ", 1.0),
        x("cable_lateral_raise", Pattern.LATERAL, Muscle.SHOULDERS, "TRAPS", "CABLE", I, 2, true, "Elevación lateral en polea|Cable lateral raise|Elevação lateral na polia|Élévation latérale à la poulie|ケーブルサイドレイズ", 1.25),
        x("db_front_raise", Pattern.LATERAL, Muscle.SHOULDERS, "CHEST", "DUMBBELL", I, 1, false, "Elevaciones frontales|Dumbbell front raise|Elevação frontal com halteres|Élévations frontales aux haltères|フロントレイズ", 1.0),
        x("band_lateral_raise", Pattern.LATERAL, Muscle.SHOULDERS, "TRAPS", "BANDS", I, 1, false, "Elevaciones laterales con banda|Band lateral raise|Elevação lateral com elástico|Élévations latérales avec élastique|バンドサイドレイズ", 0.0),
        x("upright_row_ez", Pattern.LATERAL, Muscle.SHOULDERS, "TRAPS,BICEPS", "EZ_BAR", C, 2, false, "Remo al mentón con barra Z|EZ-bar upright row|Remada alta com barra W|Rowing menton à la barre EZ|EZバーアップライトロウ"),
        x("db_shrug", Pattern.SHRUG, Muscle.TRAPS, "FOREARMS", "DUMBBELL", I, 1, false, "Encogimientos con mancuernas|Dumbbell shrug|Encolhimento com halteres|Shrugs aux haltères|ダンベルシュラッグ", 2.0),
        x("barbell_shrug", Pattern.SHRUG, Muscle.TRAPS, "FOREARMS", "BARBELL", I, 1, false, "Encogimientos con barra|Barbell shrug|Encolhimento com barra|Shrugs à la barre|バーベルシュラッグ"),
        x("smith_shrug", Pattern.SHRUG, Muscle.TRAPS, "FOREARMS", "SMITH", I, 1, false, "Encogimientos en Smith|Smith machine shrug|Encolhimento no Smith|Shrugs à la Smith|スミスマシンシュラッグ"),
        // ---------- Legs: squat ----------
        x("back_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES,HAMSTRINGS,ABS", "BARBELL", C, 3, false, "Sentadilla con barra|Barbell back squat|Agachamento livre com barra|Squat arrière à la barre|バーベルスクワット"),
        x("smith_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES", "SMITH", C, 2, false, "Sentadilla en Smith|Smith machine squat|Agachamento no Smith|Squat à la Smith|スミスマシンスクワット"),
        x("leg_press", Pattern.SQUAT, Muscle.QUADS, "GLUTES,HAMSTRINGS", "LEG_PRESS", C, 1, false, "Prensa de piernas|Leg press|Leg press 45°|Presse à cuisses|レッグプレス", 10.0),
        x("hack_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES", "HACK_SQUAT", C, 2, false, "Sentadilla hack|Hack squat|Agachamento hack|Hack squat|ハックスクワット", 5.0),
        x("goblet_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES,ABS", "DUMBBELL", C, 1, false, "Sentadilla goblet|Goblet squat|Agachamento goblet|Squat goblet|ゴブレットスクワット", 2.0),
        x("bodyweight_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES", "BODYWEIGHT", C, 1, false, "Sentadilla con peso corporal|Bodyweight squat|Agachamento livre|Squat au poids du corps|自重スクワット", 0.0),
        x("front_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES,ABS", "BARBELL", C, 3, false, "Sentadilla frontal|Front squat|Agachamento frontal|Squat avant|フロントスクワット"),
        x("single_leg_press", Pattern.SQUAT, Muscle.QUADS, "GLUTES", "LEG_PRESS", C, 2, true, "Prensa a una pierna|Single-leg leg press|Leg press unilateral|Presse à cuisses unilatérale|シングルレッグプレス", 5.0),
        x("band_squat", Pattern.SQUAT, Muscle.QUADS, "GLUTES", "BANDS", C, 1, false, "Sentadilla con banda|Band squat|Agachamento com elástico|Squat avec élastique|バンドスクワット", 0.0),
        // ---------- Legs: hinge ----------
        x("romanian_deadlift", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES,BACK", "BARBELL", C, 2, false, "Peso muerto rumano|Romanian deadlift|Levantamento terra romeno|Soulevé de terre roumain|ルーマニアンデッドリフト"),
        x("db_rdl", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES,BACK", "DUMBBELL", C, 1, false, "Peso muerto rumano con mancuernas|Dumbbell Romanian deadlift|Terra romeno com halteres|Soulevé de terre roumain aux haltères|ダンベルルーマニアンデッドリフト", 2.0),
        x("deadlift", Pattern.HINGE, Muscle.GLUTES, "HAMSTRINGS,BACK,TRAPS,FOREARMS", "BARBELL+PLATES", C, 3, false, "Peso muerto|Conventional deadlift|Levantamento terra|Soulevé de terre|デッドリフト", 5.0),
        x("smith_rdl", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES", "SMITH", C, 2, false, "Peso muerto rumano en Smith|Smith machine Romanian deadlift|Terra romeno no Smith|Soulevé de terre roumain à la Smith|スミスマシンRDL"),
        x("good_morning", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES,BACK", "BARBELL", C, 3, false, "Buenos días con barra|Good morning|Bom dia com barra|Good morning|グッドモーニング"),
        x("cable_pull_through", Pattern.HINGE, Muscle.GLUTES, "HAMSTRINGS", "CABLE", C, 2, false, "Pull-through en polea|Cable pull-through|Pull-through na polia|Pull-through à la poulie|ケーブルプルスルー"),
        x("back_extension", Pattern.HINGE, Muscle.GLUTES, "HAMSTRINGS,BACK", "BENCH", C, 1, false, "Hiperextensiones|Back extension|Extensão lombar|Extension lombaire|バックエクステンション", 0.0),
        x("single_leg_db_rdl", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES", "DUMBBELL", C, 2, true, "Peso muerto rumano a una pierna|Single-leg dumbbell RDL|Terra romeno unilateral|Soulevé de terre roumain unijambiste|シングルレッグRDL", 2.0),
        x("band_good_morning", Pattern.HINGE, Muscle.HAMSTRINGS, "GLUTES", "BANDS", C, 1, false, "Buenos días con banda|Band good morning|Bom dia com elástico|Good morning avec élastique|バンドグッドモーニング", 0.0),
        // ---------- Legs: lunge ----------
        x("db_walking_lunge", Pattern.LUNGE, Muscle.QUADS, "GLUTES,HAMSTRINGS", "DUMBBELL", C, 2, true, "Zancadas con mancuernas|Dumbbell walking lunge|Avanço com halteres|Fentes marchées aux haltères|ダンベルウォーキングランジ", 2.0),
        x("bulgarian_split_squat", Pattern.LUNGE, Muscle.QUADS, "GLUTES", "DUMBBELL+BENCH", C, 2, true, "Sentadilla búlgara|Bulgarian split squat|Agachamento búlgaro|Squat bulgare|ブルガリアンスクワット", 2.0),
        x("smith_split_squat", Pattern.LUNGE, Muscle.QUADS, "GLUTES", "SMITH", C, 2, true, "Zancada estática en Smith|Smith machine split squat|Afundo no Smith|Fente à la Smith|スミスマシンスプリットスクワット"),
        x("reverse_lunge", Pattern.LUNGE, Muscle.QUADS, "GLUTES", "BODYWEIGHT", C, 1, true, "Zancada inversa|Reverse lunge|Avanço reverso|Fente arrière|リバースランジ", 0.0),
        x("step_up", Pattern.LUNGE, Muscle.QUADS, "GLUTES", "DUMBBELL+BENCH", C, 1, true, "Subidas al banco|Dumbbell step-up|Subida no banco com halteres|Step-up aux haltères|ステップアップ", 2.0),
        x("lateral_lunge", Pattern.LUNGE, Muscle.QUADS, "GLUTES", "BODYWEIGHT", C, 1, true, "Zancada lateral|Lateral lunge|Avanço lateral|Fente latérale|サイドランジ", 0.0),
        // ---------- Legs: knee ----------
        x("leg_extension", Pattern.KNEE_EXT, Muscle.QUADS, "", "LEG_EXTENSION", I, 1, false, "Extensión de cuádriceps|Leg extension|Cadeira extensora|Leg extension|レッグエクステンション", 5.0),
        x("single_leg_extension", Pattern.KNEE_EXT, Muscle.QUADS, "", "LEG_EXTENSION", I, 1, true, "Extensión de cuádriceps a una pierna|Single-leg extension|Extensora unilateral|Leg extension unilatéral|シングルレッグエクステンション", 2.5),
        x("sissy_squat", Pattern.KNEE_EXT, Muscle.QUADS, "", "BODYWEIGHT", I, 3, false, "Sentadilla sissy|Sissy squat|Agachamento sissy|Sissy squat|シシースクワット", 0.0),
        x("seated_leg_curl", Pattern.KNEE_FLEX, Muscle.HAMSTRINGS, "CALVES", "SEATED_LEG_CURL", I, 1, false, "Curl femoral sentado|Seated leg curl|Cadeira flexora|Leg curl assis|シーテッドレッグカール", 5.0),
        x("lying_leg_curl", Pattern.KNEE_FLEX, Muscle.HAMSTRINGS, "CALVES", "LYING_LEG_CURL", I, 1, false, "Curl femoral acostado|Lying leg curl|Mesa flexora|Leg curl allongé|ライイングレッグカール", 5.0),
        x("single_leg_curl", Pattern.KNEE_FLEX, Muscle.HAMSTRINGS, "", "SEATED_LEG_CURL", I, 1, true, "Curl femoral a una pierna|Single-leg seated curl|Flexora unilateral|Leg curl unilatéral|シングルレッグカール", 2.5),
        x("band_leg_curl", Pattern.KNEE_FLEX, Muscle.HAMSTRINGS, "", "BANDS", I, 1, false, "Curl femoral con banda|Band leg curl|Flexora com elástico|Leg curl avec élastique|バンドレッグカール", 0.0),
        x("nordic_curl", Pattern.KNEE_FLEX, Muscle.HAMSTRINGS, "GLUTES", "BODYWEIGHT", I, 3, false, "Curl nórdico|Nordic hamstring curl|Flexão nórdica|Nordic curl|ノルディックハムストリングカール", 0.0),
        // ---------- Glutes / hips ----------
        x("hip_thrust", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "BARBELL+BENCH", C, 2, false, "Hip thrust con barra|Barbell hip thrust|Elevação pélvica com barra|Hip thrust à la barre|バーベルヒップスラスト", 5.0),
        x("hip_thrust_machine", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "HIP_THRUST_MACHINE", C, 1, false, "Hip thrust en máquina|Hip thrust machine|Elevação pélvica na máquina|Hip thrust à la machine|ヒップスラストマシン", 5.0),
        x("glute_kickback_machine", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "GLUTE_MACHINE", I, 1, true, "Patada de glúteo en máquina|Glute kickback machine|Glúteo na máquina|Kickback fessier à la machine|グルートマシン", 5.0),
        x("cable_kickback", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "CABLE", I, 1, true, "Patada de glúteo en polea|Cable glute kickback|Coice na polia|Kickback à la poulie|ケーブルキックバック", 1.25),
        x("glute_bridge", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "BODYWEIGHT", C, 1, false, "Puente de glúteo|Glute bridge|Ponte de glúteo|Pont fessier|グルートブリッジ", 0.0),
        x("smith_hip_thrust", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "SMITH+BENCH", C, 1, false, "Hip thrust en Smith|Smith machine hip thrust|Elevação pélvica no Smith|Hip thrust à la Smith|スミスマシンヒップスラスト", 5.0),
        x("single_leg_glute_bridge", Pattern.HIP_EXT, Muscle.GLUTES, "HAMSTRINGS", "BODYWEIGHT", C, 1, true, "Puente de glúteo a una pierna|Single-leg glute bridge|Ponte unilateral|Pont fessier unijambiste|シングルレッグブリッジ", 0.0),
        x("abductor_machine", Pattern.HIP_ABD, Muscle.GLUTES, "", "ABDUCTOR", I, 1, false, "Máquina de abductores|Hip abductor machine|Cadeira abdutora|Machine à abducteurs|アブダクター", 5.0),
        x("cable_hip_abduction", Pattern.HIP_ABD, Muscle.GLUTES, "", "CABLE", I, 1, true, "Abducción de cadera en polea|Cable hip abduction|Abdução na polia|Abduction à la poulie|ケーブルヒップアブダクション", 1.25),
        x("band_lateral_walk", Pattern.HIP_ABD, Muscle.GLUTES, "", "BANDS", I, 1, false, "Caminata lateral con banda|Banded lateral walk|Caminhada lateral com elástico|Marche latérale avec élastique|バンドサイドウォーク", 0.0),
        x("adductor_machine", Pattern.HIP_ADD, Muscle.QUADS, "GLUTES", "ADDUCTOR", I, 1, false, "Máquina de aductores|Hip adductor machine|Cadeira adutora|Machine à adducteurs|アダクター", 5.0),
        x("cable_hip_adduction", Pattern.HIP_ADD, Muscle.QUADS, "", "CABLE", I, 1, true, "Aducción de cadera en polea|Cable hip adduction|Adução na polia|Adduction à la poulie|ケーブルヒップアダクション", 1.25),
        x("copenhagen_plank", Pattern.HIP_ADD, Muscle.QUADS, "OBLIQUES", "BENCH", I, 3, true, "Plancha Copenhague|Copenhagen plank|Prancha Copenhagen|Planche de Copenhague|コペンハーゲンプランク", 0.0),
        // ---------- Calves ----------
        x("standing_calf_machine", Pattern.CALF, Muscle.CALVES, "", "CALF_MACHINE", I, 1, false, "Elevación de talones de pie en máquina|Standing calf raise machine|Panturrilha em pé na máquina|Mollets debout à la machine|スタンディングカーフレイズ", 5.0),
        x("leg_press_calf", Pattern.CALF, Muscle.CALVES, "", "LEG_PRESS", I, 1, false, "Pantorrillas en prensa|Leg press calf raise|Panturrilha no leg press|Mollets à la presse|レッグプレスカーフレイズ", 10.0),
        x("smith_calf_raise", Pattern.CALF, Muscle.CALVES, "", "SMITH", I, 1, false, "Pantorrillas en Smith|Smith machine calf raise|Panturrilha no Smith|Mollets à la Smith|スミスマシンカーフレイズ"),
        x("db_calf_raise", Pattern.CALF, Muscle.CALVES, "", "DUMBBELL", I, 1, true, "Pantorrilla a una pierna con mancuerna|Single-leg dumbbell calf raise|Panturrilha unilateral com halter|Mollet unilatéral à l'haltère|ワンレッグカーフレイズ", 2.0),
        x("bodyweight_calf_raise", Pattern.CALF, Muscle.CALVES, "", "BODYWEIGHT", I, 1, false, "Elevación de talones|Bodyweight calf raise|Elevação de panturrilha|Extension des mollets|カーフレイズ", 0.0),
        // ---------- Biceps / elbow flexors ----------
        x("db_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "DUMBBELL", I, 1, false, "Curl de bíceps con mancuernas|Dumbbell biceps curl|Rosca direta com halteres|Curl biceps aux haltères|ダンベルカール", 1.0),
        x("alternating_db_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "DUMBBELL", I, 1, true, "Curl alterno|Alternating dumbbell curl|Rosca alternada|Curl alterné|オルタネイトダンベルカール", 1.0),
        x("hammer_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "DUMBBELL", I, 1, false, "Curl martillo|Hammer curl|Rosca martelo|Curl marteau|ハンマーカール", 1.0),
        x("incline_db_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "DUMBBELL+BENCH", I, 2, false, "Curl inclinado|Incline dumbbell curl|Rosca inclinada|Curl incliné|インクラインダンベルカール", 1.0),
        x("concentration_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "", "DUMBBELL+BENCH", I, 1, true, "Curl concentrado|Concentration curl|Rosca concentrada|Curl concentré|コンセントレーションカール", 1.0),
        x("preacher_curl_ez", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "EZ_BAR+BENCH", I, 1, false, "Curl predicador|Preacher curl|Rosca Scott|Curl pupitre|プリーチャーカール", 1.25),
        x("cable_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "CABLE", I, 1, false, "Curl en polea baja|Cable biceps curl|Rosca na polia baixa|Curl à la poulie basse|ケーブルカール", 1.25),
        x("ez_bar_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "EZ_BAR", I, 1, false, "Curl con barra Z|EZ-bar curl|Rosca com barra W|Curl à la barre EZ|EZバーカール", 1.25),
        x("reverse_curl", Pattern.ELBOW_FLEX, Muscle.FOREARMS, "BICEPS", "EZ_BAR", I, 1, false, "Curl inverso|Reverse curl|Rosca inversa|Curl en pronation|リバースカール", 1.25),
        x("machine_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "", "BICEPS_MACHINE", I, 1, false, "Curl en máquina|Biceps curl machine|Rosca na máquina|Curl biceps à la machine|バイセップスカールマシン", 2.5),
        x("barbell_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "BARBELL", I, 1, false, "Curl con barra recta|Barbell curl|Rosca direta com barra|Curl à la barre droite|バーベルカール", 1.25),
        x("cable_hammer_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "CABLE", I, 1, false, "Curl martillo con cuerda|Cable rope hammer curl|Rosca martelo na corda|Curl marteau à la corde|ロープハンマーカール", 1.25),
        x("band_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "FOREARMS", "BANDS", I, 1, false, "Curl con banda|Band biceps curl|Rosca com elástico|Curl avec élastique|バンドカール", 0.0),
        x("spider_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "", "DUMBBELL+BENCH", I, 2, false, "Curl araña|Spider curl|Rosca spider|Spider curl|スパイダーカール", 1.0),
        x("bayesian_cable_curl", Pattern.ELBOW_FLEX, Muscle.BICEPS, "", "CABLE", I, 2, true, "Curl bayesiano en polea|Bayesian cable curl|Rosca bayesiana na polia|Curl bayésien à la poulie|ベイジアンケーブルカール", 1.25),
        // ---------- Triceps ----------
        x("triceps_pushdown", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "CABLE", I, 1, false, "Extensión de tríceps en polea|Cable triceps pushdown|Tríceps na polia|Extension triceps à la poulie|トライセプスプッシュダウン", 1.25),
        x("rope_pushdown", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "CABLE", I, 1, false, "Extensión con cuerda|Rope triceps pushdown|Tríceps corda|Extension triceps à la corde|ロープトライセプスプッシュダウン", 1.25),
        x("overhead_cable_ext", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "CABLE", I, 2, false, "Extensión por encima de la cabeza en polea|Overhead cable triceps extension|Tríceps francês na polia|Extension au-dessus de la tête à la poulie|オーバーヘッドケーブルエクステンション", 1.25),
        x("single_arm_pushdown", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "CABLE", I, 1, true, "Extensión unilateral en polea|Single-arm cable pushdown|Tríceps unilateral na polia|Extension unilatérale à la poulie|ワンアームプッシュダウン", 1.25),
        x("db_overhead_ext", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "DUMBBELL+BENCH", I, 1, false, "Extensión de tríceps con mancuerna|Dumbbell overhead triceps extension|Tríceps francês com halter|Extension nuque à l'haltère|ダンベルオーバーヘッドエクステンション", 2.0),
        x("ez_skull_crusher", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "EZ_BAR+BENCH", I, 2, false, "Press francés con barra Z|EZ-bar skull crusher|Tríceps testa com barra W|Barre au front (EZ)|EZバースカルクラッシャー", 1.25),
        x("close_grip_bench", Pattern.ELBOW_EXT, Muscle.TRICEPS, "CHEST,SHOULDERS", "BARBELL+BENCH", C, 2, false, "Press cerrado|Close-grip bench press|Supino fechado|Développé couché prise serrée|ナローベンチプレス"),
        x("smith_close_grip", Pattern.ELBOW_EXT, Muscle.TRICEPS, "CHEST", "SMITH+BENCH", C, 1, false, "Press cerrado en Smith|Smith machine close-grip press|Supino fechado no Smith|Développé serré à la Smith|スミスマシンナロープレス"),
        x("triceps_machine", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "TRICEPS_MACHINE", I, 1, false, "Máquina de tríceps|Triceps extension machine|Tríceps na máquina|Machine à triceps|トライセプスマシン", 2.5),
        x("db_kickback", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "DUMBBELL+BENCH", I, 1, true, "Patada de tríceps|Dumbbell triceps kickback|Tríceps coice|Kickback triceps|ダンベルキックバック", 1.0),
        x("bench_dip", Pattern.ELBOW_EXT, Muscle.TRICEPS, "CHEST,SHOULDERS", "BENCH", C, 1, false, "Fondos en banco|Bench dip|Mergulho no banco|Dips sur banc|ベンチディップ", 0.0),
        x("diamond_push_up", Pattern.ELBOW_EXT, Muscle.TRICEPS, "CHEST", "BODYWEIGHT", C, 2, false, "Flexiones diamante|Diamond push-up|Flexão diamante|Pompes diamant|ダイヤモンドプッシュアップ", 0.0),
        x("band_pushdown", Pattern.ELBOW_EXT, Muscle.TRICEPS, "", "BANDS", I, 1, false, "Extensión de tríceps con banda|Band triceps pushdown|Tríceps com elástico|Extension triceps avec élastique|バンドプッシュダウン", 0.0),
        // ---------- Forearms ----------
        x("wrist_curl", Pattern.WRIST, Muscle.FOREARMS, "", "DUMBBELL+BENCH", I, 1, false, "Flexión de muñeca|Dumbbell wrist curl|Rosca de punho|Curl des poignets|リストカール", 1.0),
        x("reverse_wrist_curl", Pattern.WRIST, Muscle.FOREARMS, "", "DUMBBELL+BENCH", I, 1, false, "Extensión de muñeca|Reverse wrist curl|Rosca de punho inversa|Curl inversé des poignets|リバースリストカール", 1.0),
        x("barbell_wrist_curl", Pattern.WRIST, Muscle.FOREARMS, "", "BARBELL+BENCH", I, 1, false, "Flexión de muñeca con barra|Barbell wrist curl|Rosca de punho com barra|Curl poignets à la barre|バーベルリストカール", 1.25),
        x("farmer_walk", Pattern.WRIST, Muscle.FOREARMS, "TRAPS,ABS", "DUMBBELL", C, 1, false, "Paseo del granjero|Farmer's walk|Caminhada do fazendeiro|Marche du fermier|ファーマーズウォーク", 2.0),
        x("cable_wrist_curl", Pattern.WRIST, Muscle.FOREARMS, "", "CABLE", I, 1, false, "Flexión de muñeca en polea|Cable wrist curl|Rosca de punho na polia|Curl poignets à la poulie|ケーブルリストカール", 1.25),
        // ---------- Core ----------
        x("ab_machine", Pattern.CORE, Muscle.ABS, "", "AB_MACHINE", I, 1, false, "Crunch en máquina|Ab crunch machine|Abdominal na máquina|Crunch à la machine|アブドミナルマシン", 5.0),
        x("cable_crunch", Pattern.CORE, Muscle.ABS, "", "CABLE", I, 1, false, "Crunch en polea|Cable crunch|Abdominal na polia|Crunch à la poulie|ケーブルクランチ"),
        x("plank", Pattern.CORE, Muscle.ABS, "OBLIQUES", "BODYWEIGHT", I, 1, false, "Plancha|Plank|Prancha|Planche|プランク", 0.0),
        x("side_plank", Pattern.CORE, Muscle.OBLIQUES, "ABS", "BODYWEIGHT", I, 1, true, "Plancha lateral|Side plank|Prancha lateral|Planche latérale|サイドプランク", 0.0),
        x("crunch", Pattern.CORE, Muscle.ABS, "", "BODYWEIGHT", I, 1, false, "Abdominales crunch|Crunch|Abdominal crunch|Crunch|クランチ", 0.0),
        x("hanging_knee_raise", Pattern.CORE, Muscle.ABS, "OBLIQUES,FOREARMS", "PULLUP_BAR", I, 2, false, "Elevación de rodillas colgado|Hanging knee raise|Elevação de joelhos na barra|Relevé de genoux suspendu|ハンギングニーレイズ", 0.0),
        x("pallof_press", Pattern.CORE, Muscle.OBLIQUES, "ABS", "CABLE", I, 1, true, "Press Pallof|Pallof press|Pallof press|Presse Pallof|パロフプレス", 1.25),
        x("dead_bug", Pattern.CORE, Muscle.ABS, "", "BODYWEIGHT", I, 1, false, "Bicho muerto (dead bug)|Dead bug|Dead bug|Dead bug|デッドバグ", 0.0),
        x("cable_woodchop", Pattern.CORE, Muscle.OBLIQUES, "ABS", "CABLE", I, 2, true, "Leñador en polea|Cable woodchop|Lenhador na polia|Bûcheron à la poulie|ケーブルウッドチョップ", 1.25),
        x("reverse_crunch", Pattern.CORE, Muscle.ABS, "", "BENCH", I, 1, false, "Crunch inverso|Reverse crunch|Abdominal reverso|Crunch inversé|リバースクランチ", 0.0),
        // ---------- Cardio ----------
        x("treadmill_walk", Pattern.CARDIO, Muscle.CALVES, "QUADS,GLUTES", "TREADMILL", K, 1, false, "Caminata inclinada en caminadora|Incline treadmill walk|Caminhada inclinada na esteira|Marche inclinée sur tapis|トレッドミル傾斜ウォーク"),
        x("bike", Pattern.CARDIO, Muscle.QUADS, "CALVES", "BIKE", K, 1, false, "Bicicleta estática|Stationary bike|Bicicleta ergométrica|Vélo stationnaire|エアロバイク"),
        x("recumbent_bike", Pattern.CARDIO, Muscle.QUADS, "GLUTES", "RECUMBENT_BIKE", K, 1, false, "Bicicleta reclinada|Recumbent bike|Bicicleta horizontal|Vélo semi-allongé|リカンベントバイク"),
        x("elliptical", Pattern.CARDIO, Muscle.QUADS, "GLUTES,SHOULDERS", "ELLIPTICAL", K, 1, false, "Elíptica|Elliptical trainer|Elíptico|Vélo elliptique|エリプティカル"),
        x("stair_climber", Pattern.CARDIO, Muscle.GLUTES, "QUADS,CALVES", "STAIR_CLIMBER", K, 2, false, "Escaladora|Stair climber|Escada ergométrica|Simulateur d'escaliers|ステアクライマー"),
        x("rower", Pattern.CARDIO, Muscle.BACK, "QUADS,BICEPS", "ROWER", K, 2, false, "Remo cardiovascular|Rowing machine|Remo ergométrico|Rameur|ローイングマシン"),
        x("jumping_jacks", Pattern.CARDIO, Muscle.CALVES, "SHOULDERS", "BODYWEIGHT", K, 1, false, "Saltos de tijera|Jumping jacks|Polichinelo|Jumping jacks|ジャンピングジャック"),
        // ---------- Mobility ----------
        x("arm_circles", Pattern.MOBILITY, Muscle.SHOULDERS, "", "BODYWEIGHT", M, 1, false, "Círculos de brazos|Arm circles|Círculos com os braços|Cercles de bras|アームサークル"),
        x("hip_circles", Pattern.MOBILITY, Muscle.GLUTES, "", "BODYWEIGHT", M, 1, false, "Círculos de cadera|Hip circles|Rotação de quadril|Cercles de hanches|ヒップサークル"),
        x("cat_cow", Pattern.MOBILITY, Muscle.BACK, "ABS", "BODYWEIGHT", M, 1, false, "Gato-vaca|Cat-cow|Gato-vaca|Chat-vache|キャットカウ"),
        x("worlds_greatest_stretch", Pattern.MOBILITY, Muscle.GLUTES, "HAMSTRINGS,BACK", "BODYWEIGHT", M, 1, false, "Estiramiento del mejor del mundo|World's greatest stretch|Melhor alongamento do mundo|Meilleur étirement du monde|ワールドグレイテストストレッチ"),
        x("thoracic_rotation", Pattern.MOBILITY, Muscle.BACK, "OBLIQUES", "BODYWEIGHT", M, 1, false, "Rotación torácica|Thoracic rotation|Rotação torácica|Rotation thoracique|胸椎回旋"),
        x("band_dislocates", Pattern.MOBILITY, Muscle.SHOULDERS, "CHEST", "BANDS", M, 1, false, "Dislocaciones con banda|Band shoulder dislocates|Deslocamento de ombro com elástico|Dislocations d'épaules à l'élastique|バンドショルダーディスロケート"),
        x("hamstring_stretch", Pattern.MOBILITY, Muscle.HAMSTRINGS, "", "BODYWEIGHT", M, 1, false, "Estiramiento de isquiotibiales|Hamstring stretch|Alongamento de posteriores|Étirement des ischio-jambiers|ハムストリングストレッチ"),
        x("chest_stretch", Pattern.MOBILITY, Muscle.CHEST, "SHOULDERS", "BODYWEIGHT", M, 1, false, "Estiramiento de pecho|Chest stretch|Alongamento de peitoral|Étirement des pectoraux|胸のストレッチ"),
        x("quad_stretch", Pattern.MOBILITY, Muscle.QUADS, "", "BODYWEIGHT", M, 1, false, "Estiramiento de cuádriceps|Quadriceps stretch|Alongamento de quadríceps|Étirement des quadriceps|大腿四頭筋ストレッチ"),
        x("child_pose", Pattern.MOBILITY, Muscle.BACK, "", "BODYWEIGHT", M, 1, false, "Postura del niño|Child's pose|Postura da criança|Posture de l'enfant|チャイルドポーズ"),
        x("deep_breathing", Pattern.MOBILITY, Muscle.ABS, "", "BODYWEIGHT", M, 1, false, "Respiración diafragmática|Diaphragmatic breathing|Respiração diafragmática|Respiration diaphragmatique|腹式呼吸"),
    )

    private val byId: Map<String, Exercise> = all.associateBy { it.id }

    fun get(id: String): Exercise? = byId[id]

    fun search(query: String): List<Exercise> {
        val q = normalize(query)
        if (q.isBlank()) return all
        return all.filter { e ->
            listOf(e.name.es, e.name.en, e.name.pt, e.name.fr, e.name.ja, e.id).any { normalize(it).contains(q) }
        }
    }

    /**
     * Biomechanically reasonable alternatives: same pattern and primary muscle first, then same pattern,
     * then same primary muscle and mechanic. Only exercises the user can do with [owned] equipment.
     */
    fun alternatives(exercise: Exercise, owned: Set<Equipment>, exclude: Set<String> = emptySet()): List<Exercise> {
        val pool = all.filter { it.id != exercise.id && it.id !in exclude && it.isAvailable(owned) }
        fun score(e: Exercise): Int {
            var s = 0
            if (e.pattern == exercise.pattern) s += 4
            if (e.primary == exercise.primary) s += 3
            if (e.mechanic == exercise.mechanic) s += 1
            if (e.unilateral == exercise.unilateral) s += 1
            s -= kotlin.math.abs(e.difficulty - exercise.difficulty)
            return s
        }
        return pool.filter { it.pattern == exercise.pattern || (it.primary == exercise.primary && it.mechanic == exercise.mechanic) }
            .sortedWith(compareByDescending<Exercise> { score(it) }.thenBy { it.id })
    }

    private fun normalize(s: String): String =
        java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
