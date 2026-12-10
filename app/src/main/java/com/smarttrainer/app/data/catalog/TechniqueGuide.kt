package com.smarttrainer.app.data.catalog

import com.smarttrainer.app.domain.model.Equipment
import com.smarttrainer.app.domain.model.LText
import com.smarttrainer.app.domain.model.Mechanic
import com.smarttrainer.app.domain.model.Muscle
import com.smarttrainer.app.domain.model.Pattern

/** Original technique guidance written for this app (no third-party text), by movement pattern. */
data class Technique(
    val setup: LText,
    val steps: List<LText>,
    val errors: List<LText>,
)

object TechniqueGuide {
    private fun t(setup: String, steps: List<String>, errors: List<String>) =
        Technique(LText.of(setup), steps.map(LText::of), errors.map(LText::of))

    private val map: Map<Pattern, Technique> = mapOf(
        Pattern.HPUSH to t(
            "Ajusta el asiento o banco para que las manos queden a la altura media del pecho.|Set the seat or bench so your hands line up with mid-chest.|Ajuste o banco para que as mãos fiquem na altura do meio do peito.|Règle le siège ou le banc pour que les mains soient à mi-poitrine.|手が胸の中央の高さに来るようにシートやベンチを調整します。",
            listOf(
                "Junta las escápulas y apoya firmes los pies.|Pull your shoulder blades together and plant your feet.|Junte as escápulas e firme os pés no chão.|Serre les omoplates et ancre les pieds au sol.|肩甲骨を寄せ、足を床にしっかりつけます。",
                "Baja controlando hasta un estiramiento cómodo del pecho, codos a unos 45°.|Lower under control to a comfortable chest stretch, elbows about 45°.|Desça controlando até um alongamento confortável, cotovelos a cerca de 45°.|Descends sous contrôle jusqu'à un étirement confortable, coudes à environ 45°.|肘を約45°に保ち、胸が心地よく伸びるまでコントロールして下ろします。",
                "Empuja hasta casi extender los codos sin perder la posición de los hombros.|Press until the elbows are almost straight while keeping the shoulders set.|Empurre até quase estender os cotovelos mantendo os ombros encaixados.|Pousse jusqu'à presque tendre les coudes en gardant les épaules en place.|肩の位置を保ったまま、肘がほぼ伸びるまで押します。",
            ),
            listOf(
                "Rebotar el peso o despegar la cadera.|Bouncing the weight or lifting the hips.|Quicar o peso ou tirar o quadril do banco.|Faire rebondir la charge ou décoller les hanches.|反動を使う、またはお尻を浮かせる。",
                "Codos abiertos a 90° que cargan el hombro.|Elbows flared to 90°, stressing the shoulder.|Cotovelos abertos a 90°, sobrecarregando o ombro.|Coudes écartés à 90° qui sollicitent l'épaule.|肘を90°に開きすぎて肩に負担をかける。",
            ),
        ),
        Pattern.VPUSH to t(
            "Ajusta el asiento para que los agarres queden a la altura de los hombros.|Set the seat so the handles start at shoulder height.|Ajuste o banco para que as pegadas fiquem na altura dos ombros.|Règle le siège pour que les poignées soient à hauteur d'épaules.|グリップが肩の高さから始まるようにシートを調整します。",
            listOf(
                "Abdomen firme y espalda apoyada.|Brace your core and keep your back supported.|Abdômen firme e costas apoiadas.|Gaine les abdos et garde le dos en appui.|腹筋を固め、背中を支えます。",
                "Empuja hacia arriba en línea con las orejas.|Press up in line with your ears.|Empurre para cima alinhado com as orelhas.|Pousse vers le haut dans l'alignement des oreilles.|耳のラインに沿って押し上げます。",
                "Baja lento hasta la barbilla o los hombros.|Lower slowly to chin or shoulder level.|Desça devagar até o queixo ou ombros.|Redescends lentement au niveau du menton ou des épaules.|あごか肩の高さまでゆっくり下ろします。",
            ),
            listOf(
                "Arquear en exceso la zona lumbar.|Over-arching the lower back.|Arquear demais a lombar.|Cambrer excessivement le bas du dos.|腰を反らせすぎる。",
                "Bloquear los codos de golpe.|Snapping the elbows into lockout.|Travar os cotovelos com impacto.|Verrouiller les coudes brutalement.|肘を勢いよくロックする。",
            ),
        ),
        Pattern.FLY to t(
            "Ajusta el asiento para que los brazos queden a la altura del pecho.|Set the seat so your arms are at chest height.|Ajuste o banco para que os braços fiquem na altura do peito.|Règle le siège pour que les bras soient à hauteur de poitrine.|腕が胸の高さになるようにシートを調整します。",
            listOf(
                "Codos ligeramente flexionados y fijos.|Keep a slight, fixed bend in the elbows.|Cotovelos levemente flexionados e fixos.|Garde les coudes légèrement fléchis et fixes.|肘を軽く曲げて固定します。",
                "Abre los brazos hasta sentir estiramiento sin dolor.|Open the arms until you feel a pain-free stretch.|Abra os braços até sentir alongamento sem dor.|Ouvre les bras jusqu'à un étirement sans douleur.|痛みのない伸びを感じるまで腕を開きます。",
                "Cierra abrazando un árbol, apretando el pecho.|Close as if hugging a tree, squeezing the chest.|Feche como se abraçasse uma árvore, contraindo o peito.|Referme comme pour enlacer un arbre en serrant les pectoraux.|木を抱くように閉じ、胸を締めます。",
            ),
            listOf(
                "Convertirlo en un press doblando los codos.|Turning it into a press by bending the elbows.|Transformar em supino dobrando os cotovelos.|En faire un développé en pliant les coudes.|肘を曲げてプレス動作にしてしまう。",
                "Estirar más allá del rango cómodo del hombro.|Stretching past the shoulder's comfortable range.|Alongar além da amplitude confortável do ombro.|Étirer au-delà de l'amplitude confortable de l'épaule.|肩の快適な可動域を超えて伸ばす。",
            ),
        ),
        Pattern.HPULL to t(
            "Ajusta el pecho contra el apoyo y alcanza los agarres con brazos estirados.|Set the chest pad so you reach the handles with straight arms.|Ajuste o apoio do peito para alcançar as pegadas com braços estendidos.|Règle l'appui pour atteindre les poignées bras tendus.|腕を伸ばしてグリップに届くようにチェストパッドを調整します。",
            listOf(
                "Pecho alto y columna neutra.|Chest up, neutral spine.|Peito aberto e coluna neutra.|Poitrine haute, dos neutre.|胸を張り、背骨を中立に保ちます。",
                "Tira con los codos hacia la cadera juntando las escápulas.|Pull the elbows toward your hips, squeezing the shoulder blades.|Puxe os cotovelos em direção ao quadril juntando as escápulas.|Tire les coudes vers les hanches en serrant les omoplates.|肩甲骨を寄せながら肘を腰の方へ引きます。",
                "Regresa lento dejando que las escápulas se separen.|Return slowly, letting the shoulder blades spread.|Volte devagar deixando as escápulas se afastarem.|Reviens lentement en laissant les omoplates s'écarter.|肩甲骨が離れるのを感じながらゆっくり戻します。",
            ),
            listOf(
                "Balancear el torso para mover más peso.|Swinging the torso to move more weight.|Balançar o tronco para mover mais peso.|Balancer le buste pour déplacer plus de charge.|上体を振って重量を動かす。",
                "Encoger los hombros hacia las orejas.|Shrugging the shoulders toward the ears.|Encolher os ombros em direção às orelhas.|Hausser les épaules vers les oreilles.|肩をすくめる。",
            ),
        ),
        Pattern.VPULL to t(
            "Ajusta el rodillo para que fije los muslos y toma la barra un poco más abierta que los hombros.|Set the thigh pad snug and grip slightly wider than shoulders.|Ajuste o apoio das coxas e segure um pouco mais aberto que os ombros.|Règle le boudin sur les cuisses et prends la barre un peu plus large que les épaules.|太ももパッドを固定し、肩幅より少し広く握ります。",
            listOf(
                "Inclina el torso levemente hacia atrás con el pecho alto.|Lean back slightly with your chest up.|Incline levemente o tronco para trás com o peito aberto.|Incline-toi légèrement en arrière, poitrine haute.|胸を張って少し後ろに傾きます。",
                "Lleva la barra a la parte alta del pecho bajando los codos.|Pull the bar to your upper chest by driving the elbows down.|Leve a barra ao alto do peito descendo os cotovelos.|Amène la barre en haut de la poitrine en descendant les coudes.|肘を下げてバーを胸の上部まで引きます。",
                "Sube controlando hasta estirar la espalda.|Return under control to a full lat stretch.|Suba controlando até alongar as costas.|Remonte sous contrôle jusqu'à l'étirement du dos.|背中が伸びるまでコントロールして戻します。",
            ),
            listOf(
                "Llevar la barra detrás de la nuca.|Pulling behind the neck.|Puxar atrás da nuca.|Tirer derrière la nuque.|首の後ろに引く。",
                "Usar impulso con el cuerpo.|Using body momentum.|Usar impulso do corpo.|Utiliser l'élan du corps.|体の反動を使う。",
            ),
        ),
        Pattern.REAR_DELT to t(
            "Ajusta los agarres a la altura de los hombros.|Set the handles at shoulder height.|Ajuste as pegadas na altura dos ombros.|Règle les poignées à hauteur d'épaules.|グリップを肩の高さに合わせます。",
            listOf(
                "Brazos casi estirados y hombros abajo.|Arms nearly straight, shoulders down.|Braços quase estendidos e ombros baixos.|Bras presque tendus, épaules basses.|腕をほぼ伸ばし、肩を下げます。",
                "Abre hacia atrás en arco amplio.|Open back in a wide arc.|Abra para trás em arco amplo.|Ouvre vers l'arrière en grand arc.|大きな弧を描いて後ろに開きます。",
                "Pausa un segundo y regresa lento.|Pause for a second, then return slowly.|Pause um segundo e volte devagar.|Marque une pause d'une seconde puis reviens lentement.|1秒止めてゆっくり戻します。",
            ),
            listOf(
                "Usar demasiado peso y remar con la espalda.|Going too heavy and rowing with the back.|Usar peso demais e remar com as costas.|Prendre trop lourd et ramer avec le dos.|重すぎて背中で漕いでしまう。",
                "Encoger los hombros.|Shrugging.|Encolher os ombros.|Hausser les épaules.|肩をすくめる。",
            ),
        ),
        Pattern.LATERAL to t(
            "De pie, rodillas suaves, peso a los costados.|Stand tall, soft knees, weights at your sides.|Em pé, joelhos levemente flexionados, pesos ao lado do corpo.|Debout, genoux souples, charges le long du corps.|膝を軽く緩めて立ち、重りを体の横に持ちます。",
            listOf(
                "Codos ligeramente flexionados.|Keep a slight bend in the elbows.|Cotovelos levemente flexionados.|Coudes légèrement fléchis.|肘を軽く曲げます。",
                "Eleva hacia los lados hasta la altura de los hombros.|Raise out to the sides up to shoulder height.|Eleve para os lados até a altura dos ombros.|Monte sur les côtés jusqu'à hauteur d'épaules.|肩の高さまで横に上げます。",
                "Baja en 2–3 segundos.|Lower over 2–3 seconds.|Desça em 2–3 segundos.|Redescends en 2–3 secondes.|2〜3秒かけて下ろします。",
            ),
            listOf(
                "Balancear el cuerpo.|Swinging the body.|Balançar o corpo.|Balancer le corps.|体を振る。",
                "Subir por encima de los hombros encogiendo.|Raising above shoulder level by shrugging.|Subir acima dos ombros encolhendo.|Monter au-dessus des épaules en haussant.|肩をすくめて肩より高く上げる。",
            ),
        ),
        Pattern.SHRUG to t(
            "De pie, peso a los costados, brazos relajados.|Stand with the weight at your sides, arms relaxed.|Em pé, peso ao lado do corpo, braços relaxados.|Debout, charges le long du corps, bras relâchés.|重りを体の横に持ち、腕の力を抜きます。",
            listOf(
                "Eleva los hombros hacia las orejas.|Lift your shoulders toward your ears.|Eleve os ombros em direção às orelhas.|Monte les épaules vers les oreilles.|肩を耳に向けて上げます。",
                "Mantén un segundo arriba.|Hold for a second at the top.|Segure um segundo no alto.|Tiens une seconde en haut.|上で1秒キープします。",
                "Baja lento sin girar los hombros.|Lower slowly without rolling the shoulders.|Desça devagar sem girar os ombros.|Redescends lentement sans rouler les épaules.|肩を回さずにゆっくり下ろします。",
            ),
            listOf(
                "Rotar los hombros en círculos.|Rolling the shoulders in circles.|Girar os ombros em círculos.|Faire des rotations d'épaules.|肩を回す。",
                "Doblar los codos para ayudar.|Bending the elbows to help.|Dobrar os cotovelos para ajudar.|Plier les coudes pour aider.|肘を曲げて補助する。",
            ),
        ),
        Pattern.SQUAT to t(
            "Pies al ancho de los hombros; en máquina, ajusta el respaldo para que las rodillas flexionen cómodamente.|Feet shoulder-width; on machines, set the backrest so your knees bend comfortably.|Pés na largura dos ombros; na máquina, ajuste o encosto para flexionar os joelhos com conforto.|Pieds largeur d'épaules ; sur machine, règle le dossier pour fléchir les genoux confortablement.|足は肩幅。マシンでは膝が楽に曲がるよう背もたれを調整します。",
            listOf(
                "Abdomen firme, toma aire antes de bajar.|Brace and take a breath before descending.|Abdômen firme, respire antes de descer.|Gaine-toi et inspire avant de descendre.|腹圧をかけ、下ろす前に息を吸います。",
                "Baja con las rodillas en línea con los pies hasta donde mantengas la espalda neutra.|Descend with knees tracking over toes as deep as you keep a neutral back.|Desça com os joelhos alinhados aos pés até onde mantiver a coluna neutra.|Descends genoux dans l'axe des pieds aussi bas que le dos reste neutre.|背中を中立に保てる深さまで、膝をつま先の方向に向けて下ろします。",
                "Empuja el suelo con todo el pie para subir.|Drive through the whole foot to stand.|Empurre o chão com o pé inteiro para subir.|Pousse dans le sol avec tout le pied pour remonter.|足裏全体で床を押して立ち上がります。",
            ),
            listOf(
                "Rodillas que se van hacia adentro.|Knees caving inward.|Joelhos caindo para dentro.|Genoux qui rentrent vers l'intérieur.|膝が内側に入る。",
                "Despegar los talones o redondear la espalda.|Lifting the heels or rounding the back.|Tirar os calcanhares ou arredondar as costas.|Décoller les talons ou arrondir le dos.|かかとが浮く、背中が丸まる。",
            ),
        ),
        Pattern.HINGE to t(
            "Pies al ancho de la cadera, peso cerca de las piernas.|Feet hip-width, load close to your legs.|Pés na largura do quadril, peso perto das pernas.|Pieds largeur de hanches, charge près des jambes.|足は腰幅、重りを脚の近くに保ちます。",
            listOf(
                "Rodillas ligeramente flexionadas y espalda neutra.|Soft knees and a neutral spine.|Joelhos levemente flexionados e coluna neutra.|Genoux souples et dos neutre.|膝を軽く曲げ、背骨を中立に保ちます。",
                "Lleva la cadera hacia atrás hasta sentir estiramiento en los isquiotibiales.|Push the hips back until you feel a hamstring stretch.|Leve o quadril para trás até sentir alongar os posteriores.|Recule les hanches jusqu'à sentir l'étirement des ischios.|ハムストリングが伸びるまでお尻を後ろに引きます。",
                "Sube apretando glúteos, sin hiperextender la espalda.|Stand up squeezing the glutes without over-arching.|Suba contraindo os glúteos sem hiperestender a lombar.|Remonte en serrant les fessiers sans cambrer.|腰を反らさずにお尻を締めて立ち上がります。",
            ),
            listOf(
                "Redondear la zona lumbar.|Rounding the lower back.|Arredondar a lombar.|Arrondir le bas du dos.|腰を丸める。",
                "Convertirlo en sentadilla doblando mucho las rodillas.|Turning it into a squat by bending the knees too much.|Transformar em agachamento dobrando demais os joelhos.|En faire un squat en pliant trop les genoux.|膝を曲げすぎてスクワットになる。",
            ),
        ),
        Pattern.LUNGE to t(
            "Paso amplio y estable; usa apoyo si el equilibrio es un límite.|Take a long, stable stance; hold support if balance limits you.|Passo amplo e estável; use apoio se o equilíbrio limitar.|Grande fente stable ; tiens un appui si l'équilibre limite.|大きく安定したスタンスを取り、バランスが不安なら支えを使います。",
            listOf(
                "Torso erguido y abdomen firme.|Tall torso, braced core.|Tronco ereto e abdômen firme.|Buste droit, abdos gainés.|上体を起こし、腹筋を固めます。",
                "Baja la rodilla trasera hacia el suelo de forma controlada.|Lower the back knee toward the floor under control.|Desça o joelho de trás em direção ao chão com controle.|Descends le genou arrière vers le sol sous contrôle.|後ろ膝を床に向けてコントロールして下ろします。",
                "Empuja con la pierna delantera para subir.|Drive through the front leg to rise.|Empurre com a perna da frente para subir.|Pousse avec la jambe avant pour remonter.|前脚で押して上がります。",
            ),
            listOf(
                "Rodilla delantera que colapsa hacia adentro.|Front knee collapsing inward.|Joelho da frente caindo para dentro.|Genou avant qui rentre.|前膝が内側に入る。",
                "Paso demasiado corto.|Stance too short.|Passo curto demais.|Fente trop courte.|歩幅が狭すぎる。",
            ),
        ),
        Pattern.KNEE_EXT to t(
            "Alinea la rodilla con el eje de la máquina y el rodillo sobre el tobillo.|Line up your knee with the machine pivot and the pad above the ankle.|Alinhe o joelho com o eixo da máquina e o rolo acima do tornozelo.|Aligne le genou avec l'axe de la machine et le boudin au-dessus de la cheville.|膝をマシンの回転軸に合わせ、パッドを足首の上に当てます。",
            listOf(
                "Sujeta los agarres y apoya la espalda.|Hold the handles and keep your back on the pad.|Segure as pegadas e apoie as costas.|Tiens les poignées, dos en appui.|グリップを握り、背中をつけます。",
                "Extiende las rodillas hasta casi bloquear y aprieta.|Extend almost to lockout and squeeze.|Estenda quase até travar e contraia.|Tends presque complètement et contracte.|ほぼ伸びきるまで伸ばして締めます。",
                "Baja en 2–3 segundos.|Lower over 2–3 seconds.|Desça em 2–3 segundos.|Redescends en 2–3 secondes.|2〜3秒かけて下ろします。",
            ),
            listOf(
                "Despegar la cadera del asiento.|Lifting the hips off the seat.|Tirar o quadril do banco.|Décoller les hanches du siège.|お尻をシートから浮かせる。",
                "Dejar caer el peso.|Dropping the weight.|Deixar o peso cair.|Laisser retomber la charge.|重りを落とす。",
            ),
        ),
        Pattern.KNEE_FLEX to t(
            "Alinea la rodilla con el eje y el rodillo justo encima del talón.|Align the knee with the pivot and the pad just above the heel.|Alinhe o joelho com o eixo e o rolo logo acima do calcanhar.|Aligne le genou avec l'axe et le boudin juste au-dessus du talon.|膝を軸に合わせ、パッドをかかとのすぐ上に当てます。",
            listOf(
                "Fija la cadera contra el asiento.|Keep the hips pinned to the seat.|Mantenha o quadril fixo no banco.|Garde les hanches plaquées.|お尻をシートに固定します。",
                "Flexiona las rodillas al máximo rango cómodo.|Curl through your full comfortable range.|Flexione os joelhos em toda a amplitude confortável.|Fléchis sur toute l'amplitude confortable.|快適な最大可動域まで膝を曲げます。",
                "Regresa lento sin dejar caer el peso.|Return slowly without letting the stack drop.|Volte devagar sem deixar o peso cair.|Reviens lentement sans laisser tomber la charge.|重りを落とさずゆっくり戻します。",
            ),
            listOf(
                "Arquear la espalda para ayudar.|Arching the back to help.|Arquear as costas para ajudar.|Cambrer pour aider.|背中を反らせて補助する。",
                "Rango de movimiento incompleto.|Partial range of motion.|Amplitude incompleta.|Amplitude incomplète.|可動域が不十分。",
            ),
        ),
        Pattern.HIP_EXT to t(
            "Apoya la parte alta de la espalda o el pecho en el soporte; pies firmes.|Rest the upper back or chest on the pad; feet planted.|Apoie a parte alta das costas ou o peito; pés firmes.|Appuie le haut du dos ou la poitrine ; pieds ancrés.|背中上部または胸をパッドに当て、足を固定します。",
            listOf(
                "Mentón metido y costillas abajo.|Tuck the chin and keep the ribs down.|Queixo recolhido e costelas para baixo.|Menton rentré, côtes basses.|あごを引き、肋骨を下げます。",
                "Extiende la cadera apretando los glúteos.|Extend the hips by squeezing the glutes.|Estenda o quadril contraindo os glúteos.|Tends les hanches en serrant les fessiers.|お尻を締めて股関節を伸ばします。",
                "Pausa arriba y baja controlando.|Pause at the top and lower under control.|Pause no alto e desça controlando.|Marque une pause en haut puis redescends.|上で止めてコントロールして下ろします。",
            ),
            listOf(
                "Hiperextender la zona lumbar.|Over-extending the lower back.|Hiperestender a lombar.|Hyperextension lombaire.|腰を反らせすぎる。",
                "Empujar con las puntas en lugar de los talones.|Pushing through the toes instead of the heels.|Empurrar com as pontas em vez dos calcanhares.|Pousser sur les orteils au lieu des talons.|かかとではなくつま先で押す。",
            ),
        ),
        Pattern.HIP_ABD to t(
            "Ajusta la apertura inicial a un estiramiento cómodo.|Set the starting width to a comfortable stretch.|Ajuste a abertura inicial a um alongamento confortável.|Règle l'écart de départ sur un étirement confortable.|開始位置を快適な伸びに設定します。",
            listOf(
                "Espalda apoyada y torso quieto.|Back supported, torso still.|Costas apoiadas e tronco parado.|Dos en appui, buste immobile.|背中をつけ、上体を動かしません。",
                "Abre las piernas con control.|Open the legs under control.|Abra as pernas com controle.|Écarte les jambes sous contrôle.|コントロールして脚を開きます。",
                "Regresa lento sin golpear las placas.|Return slowly without banging the plates.|Volte devagar sem bater as placas.|Reviens lentement sans cogner les plaques.|プレートをぶつけずにゆっくり戻します。",
            ),
            listOf(
                "Usar impulso.|Using momentum.|Usar impulso.|Utiliser l'élan.|反動を使う。",
                "Despegar la espalda del respaldo.|Lifting the back off the pad.|Tirar as costas do encosto.|Décoller le dos du dossier.|背中を背もたれから離す。",
            ),
        ),
        Pattern.HIP_ADD to t(
            "Ajusta la apertura inicial sin forzar la ingle.|Set the starting width without forcing the groin.|Ajuste a abertura inicial sem forçar a virilha.|Règle l'écart de départ sans forcer l'aine.|股関節に無理のない開始幅に設定します。",
            listOf(
                "Espalda apoyada.|Back supported.|Costas apoiadas.|Dos en appui.|背中をつけます。",
                "Cierra las piernas apretando los aductores.|Bring the legs together squeezing the inner thighs.|Feche as pernas contraindo os adutores.|Rapproche les jambes en serrant les adducteurs.|内ももを締めて脚を閉じます。",
                "Abre lento hasta la posición inicial.|Open slowly back to the start.|Abra devagar até a posição inicial.|Rouvre lentement jusqu'au départ.|ゆっくり開始位置に戻します。",
            ),
            listOf(
                "Abrir demasiado al inicio.|Starting too wide.|Abrir demais no início.|Partir trop écarté.|開始幅が広すぎる。",
                "Rebotar al final.|Bouncing at the end range.|Quicar no final da amplitude.|Rebondir en fin d'amplitude.|終点で反動を使う。",
            ),
        ),
        Pattern.CALF to t(
            "Apoya la parte delantera del pie en el borde; talones libres.|Place the balls of your feet on the edge, heels free.|Apoie a frente do pé na borda, calcanhares livres.|Pose l'avant du pied sur le bord, talons libres.|つま先側を台の縁に乗せ、かかとを浮かせます。",
            listOf(
                "Baja los talones hasta un estiramiento completo.|Lower the heels to a full stretch.|Desça os calcanhares até alongar bem.|Descends les talons jusqu'à l'étirement complet.|かかとを十分に下ろして伸ばします。",
                "Pausa un segundo abajo.|Pause one second at the bottom.|Pause um segundo embaixo.|Marque une seconde en bas.|下で1秒止めます。",
                "Sube lo más alto posible y aprieta.|Rise as high as possible and squeeze.|Suba o máximo possível e contraia.|Monte le plus haut possible et contracte.|できるだけ高く上がって締めます。",
            ),
            listOf(
                "Rebotar en el estiramiento.|Bouncing at the bottom.|Quicar no alongamento.|Rebondir en bas.|伸びた位置で反動を使う。",
                "Doblar las rodillas para ayudar.|Bending the knees to help.|Dobrar os joelhos para ajudar.|Plier les genoux pour aider.|膝を曲げて補助する。",
            ),
        ),
        Pattern.ELBOW_FLEX to t(
            "Ajusta el apoyo para que el codo quede alineado con el eje (en máquina o predicador).|Set the pad so your elbow lines up with the pivot (machine or preacher).|Ajuste o apoio para alinhar o cotovelo com o eixo (máquina ou Scott).|Règle l'appui pour aligner le coude avec l'axe (machine ou pupitre).|肘が回転軸と一致するようにパッドを調整します（マシンやプリーチャー）。",
            listOf(
                "Codos quietos junto al cuerpo.|Keep the elbows still by your sides.|Cotovelos parados junto ao corpo.|Coudes immobiles le long du corps.|肘を体の横で固定します。",
                "Flexiona hasta contraer el bíceps sin mover los hombros.|Curl up until the biceps are fully contracted without moving the shoulders.|Flexione até contrair o bíceps sem mover os ombros.|Fléchis jusqu'à contraction complète sans bouger les épaules.|肩を動かさず、上腕二頭筋が収縮するまで曲げます。",
                "Baja en 2–3 segundos hasta casi estirar.|Lower over 2–3 seconds to almost straight.|Desça em 2–3 segundos até quase estender.|Redescends en 2–3 secondes presque bras tendus.|2〜3秒かけてほぼ伸びるまで下ろします。",
            ),
            listOf(
                "Balancear la espalda.|Swinging with the back.|Balançar as costas.|Balancer le dos.|背中で反動をつける。",
                "Recortar el recorrido abajo.|Cutting the range short at the bottom.|Encurtar a amplitude embaixo.|Raccourcir l'amplitude en bas.|下の可動域を省略する。",
            ),
        ),
        Pattern.ELBOW_EXT to t(
            "Ajusta la polea o el asiento para que el codo sea el único punto que se mueva.|Set the cable or seat so only the elbow moves.|Ajuste a polia ou o banco para que só o cotovelo se mova.|Règle la poulie ou le siège pour que seul le coude bouge.|肘だけが動くようにケーブルやシートを調整します。",
            listOf(
                "Codos fijos y hombros abajo.|Elbows fixed, shoulders down.|Cotovelos fixos e ombros baixos.|Coudes fixes, épaules basses.|肘を固定し、肩を下げます。",
                "Extiende los codos por completo y aprieta el tríceps.|Fully extend the elbows and squeeze the triceps.|Estenda totalmente os cotovelos e contraia o tríceps.|Tends complètement les coudes et contracte les triceps.|肘を完全に伸ばして上腕三頭筋を締めます。",
                "Regresa lento hasta un estiramiento cómodo.|Return slowly to a comfortable stretch.|Volte devagar até um alongamento confortável.|Reviens lentement jusqu'à un étirement confortable.|快適に伸びる位置までゆっくり戻します。",
            ),
            listOf(
                "Mover los codos hacia adelante y atrás.|Letting the elbows drift forward and back.|Mover os cotovelos para frente e para trás.|Laisser les coudes avancer et reculer.|肘が前後に動く。",
                "Inclinar el cuerpo para empujar con el peso.|Leaning over to push with bodyweight.|Inclinar o corpo para empurrar com o peso.|Se pencher pour pousser avec le poids du corps.|体重をかけて押す。",
            ),
        ),
        Pattern.WRIST to t(
            "Apoya los antebrazos en el banco o muslos con las muñecas libres.|Rest the forearms on a bench or thighs with the wrists free.|Apoie os antebraços no banco ou coxas com os punhos livres.|Pose les avant-bras sur un banc ou les cuisses, poignets libres.|前腕をベンチか太ももに置き、手首を自由にします。",
            listOf(
                "Agarre firme pero relajado.|Firm but relaxed grip.|Pegada firme mas relaxada.|Prise ferme mais détendue.|しっかり、しかし力みすぎずに握ります。",
                "Mueve solo la muñeca en todo su rango.|Move only the wrist through its full range.|Mova só o punho em toda a amplitude.|Bouge seulement le poignet sur toute l'amplitude.|手首だけを全可動域で動かします。",
                "Controla el regreso.|Control the return.|Controle a volta.|Contrôle le retour.|戻りをコントロールします。",
            ),
            listOf(
                "Usar demasiado peso.|Using too much weight.|Usar peso demais.|Prendre trop lourd.|重すぎる重量を使う。",
                "Mover los codos o los hombros.|Moving the elbows or shoulders.|Mover os cotovelos ou ombros.|Bouger les coudes ou les épaules.|肘や肩を動かす。",
            ),
        ),
        Pattern.CORE to t(
            "Busca una posición estable; en máquina ajusta el asiento al largo del torso.|Find a stable position; on machines set the seat to your torso length.|Busque uma posição estável; na máquina ajuste o banco ao tamanho do tronco.|Trouve une position stable ; sur machine, règle le siège à la longueur du buste.|安定した姿勢を取り、マシンでは胴の長さにシートを合わせます。",
            listOf(
                "Exhala y lleva las costillas hacia la pelvis.|Exhale and bring the ribs toward the pelvis.|Expire e aproxime as costelas da pelve.|Expire et rapproche les côtes du bassin.|息を吐き、肋骨を骨盤に近づけます。",
                "Mantén el cuello neutro.|Keep the neck neutral.|Mantenha o pescoço neutro.|Garde la nuque neutre.|首を中立に保ちます。",
                "Controla cada repetición o segundo.|Control every rep or second.|Controle cada repetição ou segundo.|Contrôle chaque répétition ou seconde.|1回1回（1秒1秒）をコントロールします。",
            ),
            listOf(
                "Tirar del cuello con las manos.|Pulling on the neck with the hands.|Puxar o pescoço com as mãos.|Tirer sur la nuque avec les mains.|手で首を引っ張る。",
                "Dejar caer la cadera en la plancha.|Letting the hips sag in planks.|Deixar o quadril cair na prancha.|Laisser tomber les hanches en planche.|プランクで腰が落ちる。",
            ),
        ),
        Pattern.CARDIO to t(
            "Ajusta el asiento o la velocidad para un ritmo en el que puedas hablar con frases cortas.|Set seat or speed for a pace where you can talk in short sentences.|Ajuste o banco ou a velocidade para um ritmo em que consiga falar frases curtas.|Règle le siège ou la vitesse pour un rythme où tu peux parler en phrases courtes.|短い文で会話できるペースになるようシートや速度を調整します。",
            listOf(
                "Empieza suave 2–3 minutos.|Start easy for 2–3 minutes.|Comece leve por 2–3 minutos.|Commence doucement 2–3 minutes.|最初の2〜3分は軽めに始めます。",
                "Mantén una postura erguida y respiración rítmica.|Keep an upright posture and rhythmic breathing.|Mantenha postura ereta e respiração ritmada.|Garde une posture droite et une respiration rythmée.|姿勢を正し、リズミカルに呼吸します。",
                "Reduce la intensidad al final.|Reduce the intensity at the end.|Reduza a intensidade no final.|Réduis l'intensité à la fin.|最後に強度を下げます。",
            ),
            listOf(
                "Agarrarse de las barandas cargando el peso.|Hanging on the rails.|Apoiar o peso no corrimão.|S'appuyer sur les rampes.|手すりに体重を預ける。",
                "Empezar demasiado intenso.|Starting too hard.|Começar intenso demais.|Partir trop fort.|最初から強度を上げすぎる。",
            ),
        ),
        Pattern.MOBILITY to t(
            "Espacio libre y movimientos lentos, sin dolor.|Clear space and slow, pain-free movement.|Espaço livre e movimentos lentos, sem dor.|Espace dégagé, mouvements lents et sans douleur.|周りに空間を確保し、痛みなくゆっくり動きます。",
            listOf(
                "Respira profundo y relaja los hombros.|Breathe deeply and relax the shoulders.|Respire fundo e relaxe os ombros.|Respire profondément et relâche les épaules.|深く呼吸し、肩の力を抜きます。",
                "Muévete en el rango cómodo, aumentando poco a poco.|Move within a comfortable range, increasing gradually.|Movimente-se na amplitude confortável, aumentando aos poucos.|Bouge dans l'amplitude confortable, puis augmente progressivement.|快適な範囲で動き、少しずつ広げます。",
                "Mantén 20–30 s si es un estiramiento.|Hold 20–30 s if it is a stretch.|Segure 20–30 s se for alongamento.|Tiens 20–30 s s'il s'agit d'un étirement.|ストレッチなら20〜30秒キープします。",
            ),
            listOf(
                "Rebotar.|Bouncing.|Quicar.|Faire des rebonds.|反動をつける。",
                "Forzar hasta sentir dolor.|Forcing into pain.|Forçar até sentir dor.|Forcer jusqu'à la douleur.|痛みが出るまで無理をする。",
            ),
        ),
    )

    fun forPattern(p: Pattern): Technique = map.getValue(p)

    fun breathing(mechanic: Mechanic): LText = when (mechanic) {
        Mechanic.CARDIO -> LText.of("Respira de forma rítmica por nariz y boca.|Breathe rhythmically through nose and mouth.|Respire de forma ritmada pelo nariz e pela boca.|Respire de façon rythmée par le nez et la bouche.|鼻と口でリズミカルに呼吸します。")
        Mechanic.MOBILITY -> LText.of("Inhala por la nariz, exhala lento al aumentar el rango.|Inhale through the nose, exhale slowly as you deepen the range.|Inspire pelo nariz e expire devagar ao aumentar a amplitude.|Inspire par le nez, expire lentement en augmentant l'amplitude.|鼻から吸い、可動域を広げるときにゆっくり吐きます。")
        else -> LText.of("Inhala en la fase de bajada y exhala al hacer el esfuerzo. No contengas la respiración de forma prolongada.|Inhale on the lowering phase and exhale on the effort. Don't hold your breath for long.|Inspire na descida e expire no esforço. Não prenda a respiração por muito tempo.|Inspire pendant la descente et expire pendant l'effort. Ne bloque pas longtemps ta respiration.|下ろすときに吸い、力を出すときに吐きます。長く息を止めないでください。")
    }

    val safety: LText = LText.of(
        "Detente si sientes dolor agudo, mareo, dolor en el pecho o falta de aire anormal. Usa una carga que te permita mantener la técnica.|Stop if you feel sharp pain, dizziness, chest pain or unusual shortness of breath. Use a load that lets you keep good technique.|Pare se sentir dor aguda, tontura, dor no peito ou falta de ar incomum. Use uma carga que permita manter a técnica.|Arrête-toi en cas de douleur vive, de vertige, de douleur thoracique ou d'essoufflement inhabituel. Choisis une charge qui permet de garder la technique.|鋭い痛み、めまい、胸の痛み、異常な息切れを感じたら中止してください。正しいフォームを保てる重量を使いましょう。"
    )

    val noVideo: LText = LText.of(
        "Video no disponible: sigue la guía ilustrada original.|Video not available: follow the original illustrated guide.|Vídeo indisponível: siga o guia ilustrado original.|Vidéo indisponible : suis le guide illustré original.|動画はありません。オリジナルの図解ガイドを参照してください。"
    )
}

object Names {
    val muscles: Map<Muscle, LText> = mapOf(
        Muscle.CHEST to LText.of("Pecho|Chest|Peito|Pectoraux|胸"),
        Muscle.BACK to LText.of("Espalda|Back|Costas|Dos|背中"),
        Muscle.SHOULDERS to LText.of("Hombros|Shoulders|Ombros|Épaules|肩"),
        Muscle.BICEPS to LText.of("Bíceps|Biceps|Bíceps|Biceps|上腕二頭筋"),
        Muscle.TRICEPS to LText.of("Tríceps|Triceps|Tríceps|Triceps|上腕三頭筋"),
        Muscle.FOREARMS to LText.of("Antebrazos|Forearms|Antebraços|Avant-bras|前腕"),
        Muscle.ABS to LText.of("Abdomen|Abs|Abdômen|Abdominaux|腹筋"),
        Muscle.OBLIQUES to LText.of("Oblicuos|Obliques|Oblíquos|Obliques|腹斜筋"),
        Muscle.GLUTES to LText.of("Glúteos|Glutes|Glúteos|Fessiers|臀筋"),
        Muscle.QUADS to LText.of("Cuádriceps|Quadriceps|Quadríceps|Quadriceps|大腿四頭筋"),
        Muscle.HAMSTRINGS to LText.of("Isquiotibiales|Hamstrings|Posteriores da coxa|Ischio-jambiers|ハムストリング"),
        Muscle.CALVES to LText.of("Pantorrillas|Calves|Panturrilhas|Mollets|ふくらはぎ"),
        Muscle.TRAPS to LText.of("Trapecios|Traps|Trapézios|Trapèzes|僧帽筋"),
    )

    val equipment: Map<Equipment, LText> = mapOf(
        Equipment.BODYWEIGHT to LText.of("Peso corporal|Bodyweight|Peso corporal|Poids du corps|自重"),
        Equipment.BARBELL to LText.of("Barra|Barbell|Barra|Barre|バーベル"),
        Equipment.DUMBBELL to LText.of("Mancuernas|Dumbbells|Halteres|Haltères|ダンベル"),
        Equipment.EZ_BAR to LText.of("Barra Z|EZ bar|Barra W|Barre EZ|EZバー"),
        Equipment.PLATES to LText.of("Discos|Weight plates|Anilhas|Disques|プレート"),
        Equipment.BENCH to LText.of("Banco ajustable|Adjustable bench|Banco ajustável|Banc réglable|アジャスタブルベンチ"),
        Equipment.SMITH to LText.of("Máquina Smith|Smith machine|Smith|Smith machine|スミスマシン"),
        Equipment.CABLE to LText.of("Poleas (alta/baja, cruce)|Cable station (high/low, crossover)|Polias (alta/baixa, cross-over)|Poulies (haute/basse, vis-à-vis)|ケーブル（ハイ/ロー、クロスオーバー）"),
        Equipment.BANDS to LText.of("Bandas elásticas|Resistance bands|Elásticos|Élastiques|レジスタンスバンド"),
        Equipment.PULLUP_BAR to LText.of("Barra de dominadas|Pull-up bar|Barra fixa|Barre de traction|懸垂バー"),
        Equipment.CHEST_PRESS to LText.of("Chest press|Chest press|Supino máquina|Presse pectorale|チェストプレス"),
        Equipment.SHOULDER_PRESS to LText.of("Shoulder press|Shoulder press|Desenvolvimento máquina|Presse épaules|ショルダープレス"),
        Equipment.PEC_DECK to LText.of("Pec deck / Reverse pec deck|Pec deck / Reverse pec deck|Voador / voador invertido|Pec deck / inversé|ペックデック/リアデルト"),
        Equipment.LAT_PULLDOWN to LText.of("Jalón (lat pulldown)|Lat pulldown|Puxada|Tirage vertical|ラットプルダウン"),
        Equipment.SEATED_ROW to LText.of("Remo sentado|Seated row|Remada sentada|Rowing assis|シーテッドロー"),
        Equipment.LOW_ROW to LText.of("Remo bajo (low row)|Low row|Remada baixa|Rowing bas|ローロー"),
        Equipment.LEG_PRESS to LText.of("Prensa de piernas|Leg press|Leg press|Presse à cuisses|レッグプレス"),
        Equipment.HACK_SQUAT to LText.of("Hack squat|Hack squat|Hack|Hack squat|ハックスクワット"),
        Equipment.LEG_EXTENSION to LText.of("Extensión de piernas|Leg extension|Cadeira extensora|Leg extension|レッグエクステンション"),
        Equipment.SEATED_LEG_CURL to LText.of("Curl femoral sentado|Seated leg curl|Cadeira flexora|Leg curl assis|シーテッドレッグカール"),
        Equipment.LYING_LEG_CURL to LText.of("Curl femoral acostado|Lying leg curl|Mesa flexora|Leg curl allongé|ライイングレッグカール"),
        Equipment.ASSISTED_PULLUP_DIP to LText.of("Dominadas/fondos asistidos|Assisted pull-up / dip|Barra/mergulho assistido|Tractions/dips assistés|アシストチン/ディップ"),
        Equipment.BICEPS_MACHINE to LText.of("Máquina de bíceps|Biceps machine|Máquina de bíceps|Machine à biceps|バイセップスマシン"),
        Equipment.TRICEPS_MACHINE to LText.of("Máquina de tríceps|Triceps machine|Máquina de tríceps|Machine à triceps|トライセプスマシン"),
        Equipment.AB_MACHINE to LText.of("Máquina de abdominales|Ab machine|Máquina de abdominal|Machine à abdos|アブドミナルマシン"),
        Equipment.ABDUCTOR to LText.of("Abductores|Abductor machine|Abdutora|Abducteurs|アブダクター"),
        Equipment.ADDUCTOR to LText.of("Aductores|Adductor machine|Adutora|Adducteurs|アダクター"),
        Equipment.GLUTE_MACHINE to LText.of("Máquina de glúteos|Glute machine|Máquina de glúteos|Machine à fessiers|グルートマシン"),
        Equipment.HIP_THRUST_MACHINE to LText.of("Hip thrust en máquina|Hip thrust machine|Máquina de elevação pélvica|Machine hip thrust|ヒップスラストマシン"),
        Equipment.CALF_MACHINE to LText.of("Máquina de pantorrillas|Calf machine|Máquina de panturrilha|Machine à mollets|カーフマシン"),
        Equipment.TREADMILL to LText.of("Caminadora|Treadmill|Esteira|Tapis de course|トレッドミル"),
        Equipment.BIKE to LText.of("Bicicleta estática|Stationary bike|Bicicleta|Vélo stationnaire|エアロバイク"),
        Equipment.RECUMBENT_BIKE to LText.of("Bicicleta reclinada|Recumbent bike|Bicicleta horizontal|Vélo semi-allongé|リカンベントバイク"),
        Equipment.ELLIPTICAL to LText.of("Elíptica|Elliptical|Elíptico|Elliptique|エリプティカル"),
        Equipment.STAIR_CLIMBER to LText.of("Escaladora|Stair climber|Escada|Escaliers|ステアクライマー"),
        Equipment.ROWER to LText.of("Remo cardiovascular|Rowing machine|Remo ergométrico|Rameur|ローイングマシン"),
    )

    /** Equipment typically present at home: used for the home-training preset. */
    val homeEquipment = setOf(Equipment.BODYWEIGHT, Equipment.DUMBBELL, Equipment.BANDS)
}
