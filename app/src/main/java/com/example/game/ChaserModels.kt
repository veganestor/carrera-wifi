package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BerryMom

enum class ObstacleTheme {
    FAMILY_CHORE,
    NUTRITION_SNACK,
    NUTRITION_FITNESS,
    SCHOOL_HOMEWORK,
    DIGITAL_DISTRACTION
}

data class ThematicObstacleSpec(
    val label: String,
    val emoji: String,
    val isHighObstacle: Boolean,
    val theme: ObstacleTheme,
    val chaserSurgeMeters: Float = 16f
)

/**
 * Universal extensible chaser registry.
 * Any playable runner (Giuly, Ludma, Nestor) can freely choose ANY chaser,
 * each bringing distinct personality, obstacles, special ability, campaign, and final boss.
 */
enum class ChaserType(
    val id: String,
    val displayName: String,
    val shortName: String,
    val roleLabel: String,
    val badgeText: String,
    val personalityTag: String,
    val specialTrait: String,
    val personalityBio: String,
    val tipText: String,
    @DrawableRes val portraitRes: Int,
    @DrawableRes val spriteSheetRes: Int,
    @DrawableRes val rearSpriteSheetRes: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val pressureMultiplier: Float,
    val trackSpeedMultiplier: Float,
    val linkedFamilyCharacter: FamilyCharacter? = null
) {
    LA_NUTRIOLOGA(
        id = "la_nutriologa",
        displayName = "La Nutrióloga",
        shortName = "Nutrióloga",
        roleLabel = "Guardiana Saludable",
        badgeText = "RÉGIMEN ESTRICTO",
        personalityTag = "Exigente · Enérgica · Perseverante",
        specialTrait = "Desafíos de hábitos, hidratación y pausas activas",
        personalityBio = "Exigente, enérgica y con su portapapeles siempre listo. Persigue a cualquier corredor con consejos breves, humor y retos de alimentación saludable.",
        tipText = "Recoge botellas 💧 y elige opciones saludables durante Régimen Estricto.",
        portraitRes = R.drawable.img_chaser_nutriologa_1797857405506,
        spriteSheetRes = R.drawable.img_edit_nutriologa_3d_1797862288040,
        rearSpriteSheetRes = R.drawable.img_rear_nutriologa_3d_1797863101260,
        accentColor = Color(0xFF00C896),
        secondaryColor = Color(0xFF69F0AE),
        pressureMultiplier = 1.04f,
        trackSpeedMultiplier = 1.04f
    ),
    LA_CANIVARE(
        id = "la_canivare",
        displayName = "La Canívare",
        shortName = "Canívare",
        roleLabel = "Maestra de Grado",
        badgeText = "TAREA URGENTE",
        personalityTag = "Exigente · Insistente · Divertida",
        specialTrait = "Útiles escolares y retos de rapidez mental en vivo",
        personalityBio = "Maestra incansable y divertida con su carpeta en alto. Lanza cuadernos, libros y ejercicios mentales que ponen a prueba tus reflejos.",
        tipText = "Salta libros, deslízate bajo carpetas y resuelve rápido sus cálculos de Tarea Urgente.",
        portraitRes = R.drawable.img_chaser_canivare_1797857407419,
        spriteSheetRes = R.drawable.img_edit_canivare_3d_1797862288123,
        rearSpriteSheetRes = R.drawable.img_rear_canivare_3d_1797863078021,
        accentColor = Color(0xFFE65100),
        secondaryColor = Color(0xFFFFB74D),
        pressureMultiplier = 1.06f,
        trackSpeedMultiplier = 1.06f
    ),
    CARO(
        id = "caro",
        displayName = "Caro",
        shortName = "Caro",
        roleLabel = "Guardiana Anti-Pantallas",
        badgeText = "CONTROL PARENTAL",
        personalityTag = "Insistente · Decidida · Anti-Pantallas",
        specialTrait = "Alertas de pantalla in-game y bloqueo breve de poderes",
        personalityBio = "Insistente y decidida a atrapar a cualquiera que abuse del celular. Desata notificaciones distractivas, límites de uso y aceleraciones por errores.",
        tipText = "Mantén la concentración ante sus alertas in-game y evita errores seguidos para que no acelere.",
        portraitRes = R.drawable.img_portrait_caro_3d,
        spriteSheetRes = R.drawable.img_front_caro_3d_1797861574512,
        rearSpriteSheetRes = R.drawable.img_rear_caro_3d_1797863072790,
        accentColor = BerryMom,
        secondaryColor = Color(0xFFFF80AB),
        pressureMultiplier = 1.03f,
        trackSpeedMultiplier = 1.03f,
        linkedFamilyCharacter = FamilyCharacter.CARO
    );

    val specialAbility: ChaserSpecialAbility
        get() = ChaserSpecialAbility.forChaser(this)

    val campaign: CampaignDefinition
        get() = CampaignCatalog.forChaser(this)

    val bossSpec: BossSpec
        get() = campaign.boss

    val chaseQuotes: List<String>
        get() = when (this) {
            CARO -> listOf(
                "¡Dejen el celular!",
                "¡Tiempo de pantalla al límite!",
                "¡Basta de notificaciones!",
                "¡Se acaba el WiFi!",
                "¡Modo Control Parental activo!",
                "¡A concentrarse sin pantallas!"
            )
            LA_NUTRIOLOGA -> listOf(
                "¡Revisemos esa merienda!",
                "¡Cinco minutos de movimiento!",
                "¡No todo es galletita!",
                "¡La hidratación cuenta!",
                "¡Más agua y frutas!",
                "¡A cumplir el Régimen Estricto!"
            )
            LA_CANIVARE -> listOf(
                "¡Falta completar el cuaderno!",
                "¡Esa tarea sigue pendiente!",
                "¡Mañana en el escritorio!",
                "¡Resolvé ese ejercicio ya!",
                "¡Carpeta completa hoy!",
                "¡Correr no te salva del examen!"
            )
        }

    val signatureIntroQuote: String
        get() = when (this) {
            CARO -> "¡Basta de pantallas! ¡El Control Parental está en marcha!"
            LA_NUTRIOLOGA -> "¡Esa merienda necesita revisión y mucho movimiento!"
            LA_CANIVARE -> "¡Esa tarea sigue pendiente! ¡A sacar el cuaderno!"
        }

    fun personalizedIntroQuote(runner: FamilyCharacter): String = when (this) {
        CARO -> "¡${runner.displayName}, basta de celular! ¡Llegó el Control Parental!"
        LA_NUTRIOLOGA -> "¡${runner.displayName}, a hidratarse y cumplir el Régimen Estricto!"
        LA_CANIVARE -> "¡${runner.displayName}, esa tarea todavía está sin terminar!"
    }

    val lowObstacles: List<ThematicObstacleSpec>
        get() = when (this) {
            CARO -> listOf(
                ThematicObstacleSpec("¡Celular Bloqueado!", "📵", false, ObstacleTheme.DIGITAL_DISTRACTION, 17f),
                ThematicObstacleSpec("¡Límite de Pantalla!", "⏰", false, ObstacleTheme.DIGITAL_DISTRACTION, 18f),
                ThematicObstacleSpec("¡Pila de Celus!", "📱", false, ObstacleTheme.DIGITAL_DISTRACTION, 17f)
            )
            LA_NUTRIOLOGA -> listOf(
                ThematicObstacleSpec("¡Galletita Extra!", "🍪", false, ObstacleTheme.NUTRITION_SNACK, 19f),
                ThematicObstacleSpec("¡Gaseosa Dulce!", "🥤", false, ObstacleTheme.NUTRITION_SNACK, 18f),
                ThematicObstacleSpec("¡Pausa Activa!", "🏃", false, ObstacleTheme.NUTRITION_FITNESS, 15f)
            )
            LA_CANIVARE -> listOf(
                ThematicObstacleSpec("¡Cuaderno!", "📓", false, ObstacleTheme.SCHOOL_HOMEWORK, 17f),
                ThematicObstacleSpec("¡Pila de Libros!", "📚", false, ObstacleTheme.SCHOOL_HOMEWORK, 18f),
                ThematicObstacleSpec("¡Útiles!", "✏️", false, ObstacleTheme.SCHOOL_HOMEWORK, 16f)
            )
        }

    val highObstacles: List<ThematicObstacleSpec>
        get() = when (this) {
            CARO -> listOf(
                ThematicObstacleSpec("¡Notificación Push!", "🔔", true, ObstacleTheme.DIGITAL_DISTRACTION, 17f),
                ThematicObstacleSpec("¡Modo Avión!", "✈️", true, ObstacleTheme.DIGITAL_DISTRACTION, 16f),
                ThematicObstacleSpec("¡Corte de WiFi!", "📡", true, ObstacleTheme.DIGITAL_DISTRACTION, 18f)
            )
            LA_NUTRIOLOGA -> listOf(
                ThematicObstacleSpec("¡Tabla Nutricional!", "📋", true, ObstacleTheme.NUTRITION_FITNESS, 16f),
                ThematicObstacleSpec("¡Snack Ultra-Dulce!", "🍩", true, ObstacleTheme.NUTRITION_SNACK, 19f),
                ThematicObstacleSpec("¡Chequeo Merienda!", "🥗", true, ObstacleTheme.NUTRITION_FITNESS, 16f)
            )
            LA_CANIVARE -> listOf(
                ThematicObstacleSpec("¡Carpeta en Alto!", "📁", true, ObstacleTheme.SCHOOL_HOMEWORK, 18f),
                ThematicObstacleSpec("¡Hojas de Tarea!", "📝", true, ObstacleTheme.SCHOOL_HOMEWORK, 17f),
                ThematicObstacleSpec("¡Regla Escolar!", "📏", true, ObstacleTheme.SCHOOL_HOMEWORK, 16f)
            )
        }

    val groundedActivities: List<HouseChore>
        get() = when (this) {
            CARO -> listOf(
                HouseChore(
                    title = "Guardar el celular en la mesa",
                    emoji = "📵",
                    caroQuote = "¡Tiempo de descanso digital! Guarda el teléfono y despeja la mente.",
                    requiredTaps = 7
                ),
                HouseChore(
                    title = "Ordenar el cuarto",
                    emoji = "🧹",
                    caroQuote = "¡Menos notificaciones y más orden! ¡A juntar todo ahora!",
                    requiredTaps = 8
                ),
                HouseChore(
                    title = "Lavar los platos",
                    emoji = "🍽️",
                    caroQuote = "¡Primero ayudamos en casa, después vuelve el WiFi!",
                    requiredTaps = 8
                )
            )
            LA_NUTRIOLOGA -> listOf(
                HouseChore(
                    title = "Tomar agua y estirarse",
                    emoji = "💧",
                    caroQuote = "¡Muy bien! Un vaso de agua fresca y a estirar un ratito.",
                    requiredTaps = 7
                ),
                HouseChore(
                    title = "Armar merienda con fruta",
                    emoji = "🍏",
                    caroQuote = "¡No todo se soluciona con una galletita! Sumemos una fruta rica.",
                    requiredTaps = 8
                ),
                HouseChore(
                    title = "5 minutos de movimiento",
                    emoji = "🏃",
                    caroQuote = "¡Cinco minutos de movimiento y después seguimos corriendo!",
                    requiredTaps = 8
                )
            )
            LA_CANIVARE -> listOf(
                HouseChore(
                    title = "Completar el cuaderno",
                    emoji = "📓",
                    caroQuote = "¡No te escapes! Falta completar los ejercicios del cuaderno.",
                    requiredTaps = 8
                ),
                HouseChore(
                    title = "Ordenar la carpeta",
                    emoji = "📁",
                    caroQuote = "¡Mañana quiero todas esas hojas prolijas en el escritorio!",
                    requiredTaps = 8
                ),
                HouseChore(
                    title = "Terminar la actividad",
                    emoji = "📝",
                    caroQuote = "¡Volvé, que tenemos una actividad pendiente de lengua y mate!",
                    requiredTaps = 9
                )
            )
        }

    val captureTitle: String
        get() = when (this) {
            CARO -> "¡Caro activó el Límite!"
            LA_NUTRIOLOGA -> "¡La Nutrióloga te alcanzó!"
            LA_CANIVARE -> "¡La Canívare te atrapó!"
        }

    val captureSubtitle: String
        get() = when (this) {
            CARO -> "Completa la pausa sin pantallas para recuperar el celular y seguir corriendo."
            LA_NUTRIOLOGA -> "Completa esta pausa saludable para recargar pilas y volver a la carrera."
            LA_CANIVARE -> "Termina los ejercicios pendientes del cuaderno para volver a correr."
        }

    val gameOverTitle: String
        get() = when (this) {
            CARO -> "¡Caro Ganó la Carrera!"
            LA_NUTRIOLOGA -> "¡Merienda Revisada!"
            LA_CANIVARE -> "¡Tarea Entregada!"
        }

    val gameOverSubtitle: String
        get() = when (this) {
            CARO -> "Se agotó el tiempo de pantalla y el celular quedó guardado por hoy."
            LA_NUTRIOLOGA -> "La Nutrióloga te alcanzó: ¡toca hidratarse y hacer una pausa activa!"
            LA_CANIVARE -> "La Canívare te puso el cuaderno al día. ¡Vuelve a intentarlo!"
        }

    val supervisingLabel: String
        get() = when (this) {
            CARO -> "Caro vigilando"
            LA_NUTRIOLOGA -> "Nutrióloga guiando"
            LA_CANIVARE -> "Canívare corrigiendo"
        }

    val returnedPhoneMessage: String
        get() = when (this) {
            CARO -> "¡Pausa cumplida! Caro te devolvió el celular 📱"
            LA_NUTRIOLOGA -> "¡Hábito genial! La Nutrióloga te felicita y te deja seguir 🍏"
            LA_CANIVARE -> "¡Cuaderno completo! La Canívare te puso un 10 y puedes correr ⭐"
        }

    companion object {
        fun fromId(id: String?): ChaserType? = entries.firstOrNull { it.id == id }

        /**
         * Classic suggested pairing preserved as a fallback/default recommendation;
         * the player is always free to pick any runner with any chaser.
         */
        fun forRunner(runner: FamilyCharacter): ChaserType {
            return when (runner) {
                FamilyCharacter.GIULY -> LA_NUTRIOLOGA
                FamilyCharacter.LUDMA -> LA_CANIVARE
                FamilyCharacter.NESTOR -> CARO
                FamilyCharacter.CARO -> CARO
            }
        }
    }
}
