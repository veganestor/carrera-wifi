package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.game.ChaserType
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

enum class VoiceReactionEvent(val priority: Int, val defaultEmotion: SynthVoiceContour) {
    RUNNER_SELECTED(priority = 2, defaultEmotion = SynthVoiceContour.EXCITED),
    RUN_START(priority = 3, defaultEmotion = SynthVoiceContour.EXCITED),
    RELAY_SWITCH(priority = 2, defaultEmotion = SynthVoiceContour.EXCITED),
    ABILITY_ACTIVATED(priority = 4, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    GOLDEN_PHONE_OR_COMBO(priority = 1, defaultEmotion = SynthVoiceContour.EXCITED),
    POWERUP_TURBO(priority = 2, defaultEmotion = SynthVoiceContour.EXCITED),
    POWERUP_SHIELD(priority = 2, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    OBSTACLE_HIT(priority = 2, defaultEmotion = SynthVoiceContour.PANIC),
    CARO_CLOSE_TAUNT(priority = 2, defaultEmotion = SynthVoiceContour.SCOLDING),
    CHASER_APPEAR(priority = 4, defaultEmotion = SynthVoiceContour.EXCITED),
    CHASER_ESCAPE(priority = 2, defaultEmotion = SynthVoiceContour.GRUMPY),
    CHASER_MOCK_TRIP(priority = 3, defaultEmotion = SynthVoiceContour.GIGGLING),
    CHASER_VEHICLE_REACTION(priority = 4, defaultEmotion = SynthVoiceContour.GRUMPY),
    CHASER_FRUSTRATED_BY_TRICK(priority = 3, defaultEmotion = SynthVoiceContour.GRUMPY),
    CHASER_FUNNY_BANTER(priority = 2, defaultEmotion = SynthVoiceContour.SCOLDING),
    CHASER_NEAR_MISS_REACT(priority = 2, defaultEmotion = SynthVoiceContour.GRUMPY),
    HYDRATION_BONUS(priority = 2, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    SNACK_TEMPTATION(priority = 3, defaultEmotion = SynthVoiceContour.SCOLDING),
    CAUGHT_BY_CARO(priority = 5, defaultEmotion = SynthVoiceContour.SCOLDING),
    CHORE_COMPLETED(priority = 3, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    HOME_RECHARGE_ENTER(priority = 3, defaultEmotion = SynthVoiceContour.COZY),
    HOME_BUSTED_BY_CARO(priority = 5, defaultEmotion = SynthVoiceContour.SCOLDING),
    LEVEL_UP(priority = 4, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    CHASER_ABILITY(priority = 4, defaultEmotion = SynthVoiceContour.SCOLDING),
    BOSS_INTRO(priority = 5, defaultEmotion = SynthVoiceContour.SCOLDING),
    BOSS_VICTORY(priority = 5, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    CHALLENGE_SUCCESS(priority = 3, defaultEmotion = SynthVoiceContour.TRIUMPHANT),
    GAME_OVER(priority = 5, defaultEmotion = SynthVoiceContour.SCOLDING)
}

data class VoiceBubbleState(
    val id: Long,
    val speaker: FamilyCharacter,
    val text: String,
    val emotion: SynthVoiceContour,
    val durationSec: Float = 2.6f,
    val chaserSpeaker: ChaserType? = null
) {
    val speakerName: String
        get() = chaserSpeaker?.displayName ?: speaker.displayName

    val speakerAccentColor: Color
        get() = chaserSpeaker?.accentColor ?: speaker.accentColor

    @get:DrawableRes
    val speakerPortraitRes: Int
        get() = chaserSpeaker?.portraitRes ?: speaker.imageRes
}

private data class CharacterVoiceProfile(
    val ttsPitch: Float,
    val ttsRate: Float,
    val synthBaseHz: Double
)

/**
 * Hybrid synthetic voice engine for Nestor, Caro, Giuly, and Ludma.
 * Uses Android's on-device TextToSpeech tuned with distinct per-character pitch & rate profiles
 * (plus music ducking), and automatically falls back to GameAudioEngine's real-time formant
 * cartoon voice synthesizer whenever a device/emulator lacks a Spanish TTS voice pack.
 */
class FamilyVoiceEngine(
    context: Context,
    private val audioEngine: GameAudioEngine
) {
    private val appContext = context.applicationContext
    @Volatile
    private var tts: TextToSpeech? = null
    private val utteranceCounter = AtomicLong(1L)
    private val ttsExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "FamilyVoiceTts").apply { isDaemon = true }
    }

    @Volatile
    private var ttsReady: Boolean = false

    @Volatile
    private var released: Boolean = false

    @Volatile
    private var voicesEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = true

    private var lastSpokenTimeMs: Long = 0L
    private var lastSpokenPriority: Int = 0
    private val lastLineByKey = mutableMapOf<String, String>()

    private val profiles = mapOf(
        FamilyCharacter.NESTOR to CharacterVoiceProfile(ttsPitch = 0.78f, ttsRate = 1.05f, synthBaseHz = 132.0),
        FamilyCharacter.CARO to CharacterVoiceProfile(ttsPitch = 1.08f, ttsRate = 1.15f, synthBaseHz = 216.0),
        FamilyCharacter.GIULY to CharacterVoiceProfile(ttsPitch = 1.26f, ttsRate = 1.17f, synthBaseHz = 266.0),
        FamilyCharacter.LUDMA to CharacterVoiceProfile(ttsPitch = 1.48f, ttsRate = 1.22f, synthBaseHz = 322.0)
    )

    private val chaserProfiles = mapOf(
        ChaserType.CARO to CharacterVoiceProfile(ttsPitch = 1.12f, ttsRate = 1.16f, synthBaseHz = 222.0),
        ChaserType.LA_NUTRIOLOGA to CharacterVoiceProfile(ttsPitch = 1.24f, ttsRate = 1.15f, synthBaseHz = 258.0),
        ChaserType.LA_CANIVARE to CharacterVoiceProfile(ttsPitch = 0.90f, ttsRate = 1.13f, synthBaseHz = 178.0)
    )

    init {
        ttsExecutor.execute {
            if (released) return@execute
            try {
                tts = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS && !released) {
                        ttsExecutor.execute { configureTts() }
                    } else {
                        ttsReady = false
                    }
                }
            } catch (_: Throwable) {
                ttsReady = false
            }
        }
    }

    private fun configureTts() {
        if (released) return
        val engine = tts ?: return
        try {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            val candidateLocales = listOf(
                Locale.forLanguageTag("es-AR"),
                Locale.forLanguageTag("es-419"),
                Locale.forLanguageTag("es-MX"),
                Locale.forLanguageTag("es-ES"),
                Locale.forLanguageTag("es")
            )
            var localeOk = false
            for (loc in candidateLocales) {
                val res = engine.setLanguage(loc)
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    localeOk = true
                    break
                }
            }
            ttsReady = localeOk && !released
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun setEnabled(enabled: Boolean) {
        voicesEnabled = enabled
        audioEngine.setVoicesEnabled(enabled)
        if (!enabled) {
            stopSpeaking()
        }
    }

    fun setForeground(foreground: Boolean) {
        appInForeground = foreground
        if (!foreground) {
            stopSpeaking()
        }
    }

    fun stopSpeaking() {
        if (released) return
        runCatching {
            ttsExecutor.execute {
                runCatching { tts?.stop() }
            }
        }
    }

    fun release() {
        released = true
        ttsReady = false
        runCatching {
            ttsExecutor.execute {
                runCatching {
                    tts?.stop()
                    tts?.shutdown()
                }
                tts = null
            }
            ttsExecutor.shutdown()
        }
    }

    /**
     * Triggers a funny spoken catchphrase for the given character and gameplay event.
     * Respects smart priority cooldowns so rapid events never talk over each other chaotically.
     * Returns the chosen [VoiceBubbleState] for UI display (or null if throttled).
     */
    fun triggerReaction(
        speaker: FamilyCharacter,
        event: VoiceReactionEvent,
        customLine: String? = null,
        forceImmediate: Boolean = false
    ): VoiceBubbleState? {
        val now = System.currentTimeMillis()
        val elapsed = now - lastSpokenTimeMs
        val minGapMs = when {
            forceImmediate -> 240L
            event.priority >= 4 -> 900L
            event.priority == 3 -> 1600L
            event.priority == 2 -> 2400L
            else -> 3600L
        }
        if (!forceImmediate && elapsed < minGapMs && event.priority <= lastSpokenPriority) {
            return null
        }

        val phrase = customLine ?: pickCatchphrase(speaker, event)
        val emotion = when {
            event == VoiceReactionEvent.ABILITY_ACTIVATED && speaker == FamilyCharacter.GIULY -> SynthVoiceContour.SNEAKY
            else -> event.defaultEmotion
        }

        lastSpokenTimeMs = now
        lastSpokenPriority = event.priority

        if (voicesEnabled && appInForeground) {
            speakAudio(speaker, phrase, emotion)
        }

        val id = utteranceCounter.incrementAndGet()
        val displaySec = (1.9f + (phrase.length * 0.032f)).coerceIn(2.1f, 3.3f)
        return VoiceBubbleState(
            id = id,
            speaker = speaker,
            text = phrase,
            emotion = emotion,
            durationSec = displaySec
        )
    }

    /**
     * Triggers a humorous spoken catchphrase for any active chaser (Caro, La Nutrióloga, or La Canívare).
     * Always returns a [VoiceBubbleState] when not throttled (even if audio voices are muted) so
     * visual comedy bubbles remain responsive and non-blocking.
     */
    fun triggerChaserReaction(
        chaser: ChaserType,
        event: VoiceReactionEvent,
        customLine: String? = null,
        forceImmediate: Boolean = false
    ): VoiceBubbleState? {
        val now = System.currentTimeMillis()
        val elapsed = now - lastSpokenTimeMs
        val minGapMs = when {
            forceImmediate -> 220L
            event.priority >= 4 -> 850L
            event.priority == 3 -> 1500L
            event.priority == 2 -> 2200L
            else -> 3400L
        }
        if (!forceImmediate && elapsed < minGapMs && event.priority <= lastSpokenPriority) {
            return null
        }

        val phrase = customLine ?: pickChaserCatchphrase(chaser, event)
        val emotion = when (event) {
            VoiceReactionEvent.HYDRATION_BONUS -> SynthVoiceContour.TRIUMPHANT
            VoiceReactionEvent.CHASER_APPEAR -> SynthVoiceContour.EXCITED
            else -> event.defaultEmotion
        }

        lastSpokenTimeMs = now
        lastSpokenPriority = event.priority

        if (voicesEnabled && appInForeground) {
            val profile = chaserProfiles[chaser] ?: CharacterVoiceProfile(1.12f, 1.16f, 222.0)
            if (emotion == SynthVoiceContour.GIGGLING) {
                audioEngine.playChaserVocalStinger(profile.synthBaseHz, isLaugh = true)
            } else if (emotion == SynthVoiceContour.GRUMPY) {
                audioEngine.playChaserVocalStinger(profile.synthBaseHz, isLaugh = false)
            }
            speakAudioWithProfile(profile, phrase, emotion)
        }

        val id = utteranceCounter.incrementAndGet()
        val displaySec = (2.1f + (phrase.length * 0.032f)).coerceIn(2.3f, 3.6f)
        return VoiceBubbleState(
            id = id,
            speaker = chaser.linkedFamilyCharacter ?: FamilyCharacter.CARO,
            text = phrase,
            emotion = emotion,
            durationSec = displaySec,
            chaserSpeaker = chaser
        )
    }

    /**
     * Triggers a hilarious chaser voice line reacting specifically to the runner's escape vehicle
     * (Giuly's Electric Scooter, Ludma's Bicycle, or Néstor's Compact Car).
     */
    fun triggerChaserVehicleReaction(
        chaser: ChaserType,
        vehicle: EscapeVehicleType,
        forceImmediate: Boolean = false
    ): VoiceBubbleState? {
        val options = chaserVehicleQuotesFor(chaser, vehicle)
        val key = "CHASER_VEH_${chaser.name}_${vehicle.name}"
        val last = lastLineByKey[key]
        val filtered = options.filter { it != last }
        val chosen = (if (filtered.isNotEmpty()) filtered else options).random()
        lastLineByKey[key] = chosen
        return triggerChaserReaction(
            chaser = chaser,
            event = VoiceReactionEvent.CHASER_VEHICLE_REACTION,
            customLine = chosen,
            forceImmediate = forceImmediate
        )
    }

    private fun speakAudio(
        speaker: FamilyCharacter,
        phrase: String,
        emotion: SynthVoiceContour
    ) {
        val profile = profiles[speaker] ?: CharacterVoiceProfile(1.0f, 1.1f, 220.0)
        speakAudioWithProfile(profile, phrase, emotion)
    }

    private fun speakAudioWithProfile(
        profile: CharacterVoiceProfile,
        phrase: String,
        emotion: SynthVoiceContour
    ) {
        val pitchMod = when (emotion) {
            SynthVoiceContour.EXCITED -> 1.06f
            SynthVoiceContour.SCOLDING -> 1.04f
            SynthVoiceContour.SNEAKY -> 0.94f
            SynthVoiceContour.PANIC -> 1.12f
            SynthVoiceContour.COZY -> 0.93f
            SynthVoiceContour.TRIUMPHANT -> 1.08f
            SynthVoiceContour.GIGGLING -> 1.18f
            SynthVoiceContour.GRUMPY -> 0.91f
        }
        val rateMod = when (emotion) {
            SynthVoiceContour.EXCITED -> 1.06f
            SynthVoiceContour.SCOLDING -> 1.08f
            SynthVoiceContour.SNEAKY -> 0.94f
            SynthVoiceContour.PANIC -> 1.16f
            SynthVoiceContour.COZY -> 0.88f
            SynthVoiceContour.TRIUMPHANT -> 1.02f
            SynthVoiceContour.GIGGLING -> 1.14f
            SynthVoiceContour.GRUMPY -> 1.10f
        }

        if (released) return
        runCatching {
            ttsExecutor.execute {
                if (released || !voicesEnabled || !appInForeground) return@execute
                val spokenViaTts = if (ttsReady) {
                    try {
                        val engine = tts
                        if (engine != null) {
                            engine.setPitch((profile.ttsPitch * pitchMod).coerceIn(0.6f, 1.85f))
                            engine.setSpeechRate((profile.ttsRate * rateMod).coerceIn(0.75f, 1.65f))
                            val params = Bundle().apply {
                                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                            }
                            val estDurationMs = (phrase.length * 62L + 450L).coerceIn(1100L, 3200L)
                            audioEngine.duckMusicFor(estDurationMs)
                            val result = engine.speak(
                                phrase,
                                TextToSpeech.QUEUE_FLUSH,
                                params,
                                "cw_${utteranceCounter.incrementAndGet()}"
                            )
                            result == TextToSpeech.SUCCESS
                        } else {
                            false
                        }
                    } catch (_: Throwable) {
                        false
                    }
                } else {
                    false
                }

                if (!spokenViaTts) {
                    // Fallback to procedural formant cartoon voice chatter tuned to this character!
                    val wordCount = phrase.split(" ").count { it.isNotBlank() }.coerceIn(3, 7)
                    audioEngine.playSyntheticVoicePhrase(
                        basePitchHz = profile.synthBaseHz,
                        syllableCount = wordCount,
                        contour = emotion
                    )
                }
            }
        }
    }

    private fun pickCatchphrase(speaker: FamilyCharacter, event: VoiceReactionEvent): String {
        val options = catchphrasesFor(speaker, event)
        if (options.size <= 1) return options.firstOrNull() ?: "¡Vamos!"
        val key = "${speaker.name}_${event.name}"
        val last = lastLineByKey[key]
        val filtered = options.filter { it != last }
        val chosen = (if (filtered.isNotEmpty()) filtered else options).random()
        lastLineByKey[key] = chosen
        return chosen
    }

    private fun pickChaserCatchphrase(chaser: ChaserType, event: VoiceReactionEvent): String {
        val options = chaserCatchphrasesFor(chaser, event)
        if (options.size <= 1) return options.firstOrNull() ?: chaser.signatureIntroQuote
        val key = "CHASER_${chaser.name}_${event.name}"
        val last = lastLineByKey[key]
        val filtered = options.filter { it != last }
        val chosen = (if (filtered.isNotEmpty()) filtered else options).random()
        lastLineByKey[key] = chosen
        return chosen
    }

    private fun chaserVehicleQuotesFor(chaser: ChaserType, vehicle: EscapeVehicleType): List<String> {
        return when (chaser) {
            ChaserType.CARO -> when (vehicle) {
                EscapeVehicleType.ELECTRIC_SCOOTER -> listOf(
                    "¡Ey! ¡Bajate de ese monopatín que te voy a esconder el cargador!",
                    "¡Con monopatín eléctrico no vale! ¡Igual te cambio la clave del WiFi!",
                    "¡¿Encima con rueditas turbo?! ¡Cuando llegues a casa lavás los platos!"
                )
                EscapeVehicleType.BICYCLE -> listOf(
                    "¡Pedaleá todo lo que quieras, mamá corre más rápido con la chancla!",
                    "¡Bonito timbre, eh! ¡Pero el módem sigue bajo mi control!",
                    "¡En bici por la vereda no te salvás de ordenar el cuarto!"
                )
                EscapeVehicleType.COMPACT_CAR -> listOf(
                    "¡Néstor! ¡¿Cómo que sacaste el auto para escapar del WiFi?!",
                    "¡Pará ese autito que ni cinturón de tareas te pusiste!",
                    "¡Beep beep mis polainas! ¡Te alcanzo en la próxima esquina!"
                )
            }
            ChaserType.LA_NUTRIOLOGA -> when (vehicle) {
                EscapeVehicleType.ELECTRIC_SCOOTER -> listOf(
                    "¡Pará con el monopatín eléctrico, eso no suma ni dos pasos de cardio!",
                    "¡Ajá! ¡Motorcito eléctrico para no transpirar! ¡Te atrapo igual!",
                    "¡Bajate del monopatín y hacé diez sentadillas saludables!"
                )
                EscapeVehicleType.BICYCLE -> listOf(
                    "¡Bueno, en bicicleta al menos hacés cardio, pero igual reviso tu merienda!",
                    "¡Excelente pedaleo! ¡Ahora frená que te falta el vaso de agua!",
                    "¡Diez puntos en ciclismo, pero cero si te escapás de la fruta!"
                )
                EscapeVehicleType.COMPACT_CAR -> listOf(
                    "¡¿Un auto compacto?! ¡Eso es sedentarismo con bocina!",
                    "¡Estacioná ya mismo y vení a trotar un poquito!",
                    "¡Ese auto gasta nafta, pero vos tenés que gastar calorías!"
                )
            }
            ChaserType.LA_CANIVARE -> when (vehicle) {
                EscapeVehicleType.ELECTRIC_SCOOTER -> listOf(
                    "¡Prohibido andar en monopatín por el pasillo de la escuela!",
                    "¡Aunque vayas en monopatín eléctrico te alcanzo con tres fotocopias!",
                    "¡Frená ese monopatín que te faltó copiar la consigna dos!"
                )
                EscapeVehicleType.BICYCLE -> listOf(
                    "¡En bicicleta tampoco te escapás de las tablas de multiplicar!",
                    "¡Deja de tocar el timbre que estamos en hora de lectura!",
                    "¡Qué buen equilibrio en bici, pero el cuaderno sigue en blanco!"
                )
                EscapeVehicleType.COMPACT_CAR -> listOf(
                    "¡¿Metiste un auto en el patio?! ¡Directo a dirección con tarea doble!",
                    "¡Ni con paragolpes blindado vas a atravesar el examen sorpresa!",
                    "¡Tocá la bocina todo lo que quieras, igual pasás al pizarrón!"
                )
            }
        }
    }

    private fun chaserCatchphrasesFor(chaser: ChaserType, event: VoiceReactionEvent): List<String> {
        return when (chaser) {
            ChaserType.CARO -> when (event) {
                VoiceReactionEvent.CHASER_APPEAR -> listOf(
                    "¡Basta de pantallas! ¡El Control Parental está en marcha!",
                    "¡Acá llegó Caro, se terminó el recreo del WiFi!",
                    "¡A correr, que hoy reviso historiales y tareas!"
                )
                VoiceReactionEvent.CHASER_ABILITY -> listOf(
                    "¡Control Parental activado en el juego! ¡A concentrarse!",
                    "¡Alerta de tiempo de pantalla! ¡Sin distracciones!",
                    "¡Se bloqueó el poder! ¡A ver qué hacés ahora sin trucos!"
                )
                VoiceReactionEvent.BOSS_INTRO -> listOf(
                    "¡Prepárate para El Control Total! ¡A demostrar concentración!",
                    "¡Modo Control Total activado! ¡No te distraigas!"
                )
                VoiceReactionEvent.BOSS_VICTORY -> listOf(
                    "¡Qué concentración increíble! ¡Te ganaste el pase WiFi!",
                    "¡Superaste El Control Total! ¡Muy bien hecho!"
                )
                VoiceReactionEvent.CHASER_ESCAPE -> listOf(
                    "¡Eh! ¡Qué reflejos, no te me escapes!",
                    "¡Muy rápido hoy, pero sigo vigilando!",
                    "¡Uff, casi te agarro de la mochila!"
                )
                VoiceReactionEvent.CHASER_MOCK_TRIP -> listOf(
                    "¡Jajaja! ¡Eso te pasa por correr mirando el celular!",
                    "¡Upa! ¡El piso no tiene señal cinco G, eh!",
                    "¡Tropezón en vivo! ¡Te voy a confiscar el cargador!",
                    "¡Jaja, mirá por dónde pisás! ¡Ya te estoy alcanzando!"
                )
                VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK -> listOf(
                    "¡Ay no! ¡¿Otro escudo anti-mamá?! ¡Qué trampa!",
                    "¡Grrr! ¡¿Modo fantasma?! ¡Igual te escucho respirar!",
                    "¡Tomate diez cafés si querés, yo no me rindo jamás!",
                    "¡Oye! ¡Reboté como pelota! ¡Me las vas a pagar con platos!"
                )
                VoiceReactionEvent.CHASER_FUNNY_BANTER -> listOf(
                    "¡Voy a cambiar la clave del WiFi por algo imposible!",
                    "¡A ver si corrés así de rápido cuando te llamo a poner la mesa!",
                    "¡Escuché ese ruidito de notificación, dame ese celu!",
                    "¡Estoy a dos cuadras de desenchufar el módem!",
                    "¡Si no frenás te anoto en taller intensivo de doblar medias!"
                )
                VoiceReactionEvent.CHASER_NEAR_MISS_REACT -> listOf(
                    "¡Uyy! ¡Por un pelito no te tropezaste!",
                    "¡Qué suerte tenés, pero la próxima no te salvás!",
                    "¡Mirá ese salto acrobático! ¡Usá esa energía para barrer!"
                )
                else -> catchphrasesFor(FamilyCharacter.CARO, event)
            }

            ChaserType.LA_NUTRIOLOGA -> when (event) {
                VoiceReactionEvent.CHASER_APPEAR -> listOf(
                    "¡Esa merienda necesita una revisión saludable!",
                    "¡Vamos! ¡Un poquito de actividad y movimiento!",
                    "¡Llegó La Nutrióloga con el portapapeles listo!"
                )
                VoiceReactionEvent.CHASER_ABILITY -> listOf(
                    "¡Régimen Estricto activado! ¡Precisión y energía saludable!",
                    "¡Hora del circuito activo! ¡Agua, fruta y reflejos!",
                    "¡Silbato de cardio! ¡A esquivar los ultraprocesados!"
                )
                VoiceReactionEvent.BOSS_INTRO -> listOf(
                    "¡Llegó El Desafío Saludable! ¡Demuestra tu resistencia!",
                    "¡A todo cardio! ¡El Desafío Saludable comienza ya!"
                )
                VoiceReactionEvent.BOSS_VICTORY -> listOf(
                    "¡Diez en hábitos saludables! ¡Superaste el desafío!",
                    "¡Excelente energía! ¡Sos campeón de la vida activa!"
                )
                VoiceReactionEvent.CARO_CLOSE_TAUNT -> listOf(
                    "¡Cinco minutos de movimiento y después hablamos!",
                    "¡No todo se soluciona con una galletita!",
                    "¡La hidratación también cuenta!",
                    "¡Un poquito más de actividad física!",
                    "¡Ya te escucho respirar agitado, tomá agua!"
                )
                VoiceReactionEvent.SNACK_TEMPTATION -> listOf(
                    "¡No todo se soluciona con una galletita!",
                    "¡Ajá! ¡Te vi con ese snack ultra-dulce!",
                    "¡Esa merienda necesita una fruta fresca!",
                    "¡Jajaja! ¡Caíste en la trampa del alfajor gigante!"
                )
                VoiceReactionEvent.HYDRATION_BONUS -> listOf(
                    "¡Eso sí! ¡La hidratación también cuenta!",
                    "¡Excelente elección saludable, seguí así!",
                    "¡Agua fresca y energía positiva, diez puntos!"
                )
                VoiceReactionEvent.CHASER_ESCAPE -> listOf(
                    "¡Uff, qué buen ritmo cardio llevás!",
                    "¡Al menos estás haciendo ejercicio corriendo así!",
                    "¡Ey, esperame que todavía falta revisar el vaso de agua!"
                )
                VoiceReactionEvent.CHASER_MOCK_TRIP -> listOf(
                    "¡Jajaja! ¡Te faltó potasio para ese salto!",
                    "¡Upa! ¡Eso con una banana y agua no pasaba!",
                    "¡Jaja, tropezón! ¡Más elongación y menos galletitas!",
                    "¡Te patinaste por saltearte el desayuno completo!"
                )
                VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK -> listOf(
                    "¡Eh! ¡Ese café tiene demasiada cafeína, bajá un cambio!",
                    "¡Grrr! ¡Ningún escudo frena el plan nutricional!",
                    "¡Qué truco raro! ¡Igual te espero con la ensalada de frutas!",
                    "¡Oye! ¡No vale desaparecer justo en la hora de pesaje!"
                )
                VoiceReactionEvent.CHASER_FUNNY_BANTER -> listOf(
                    "¡Traigo brócoli al vapor en un tupper y no tengo miedo de usarlo!",
                    "¡Corrés genial, pero decime cuántos vasos de agua tomaste hoy!",
                    "¡Ojo que esta corrida ya cuenta como media clase de zumba!",
                    "¡Si frenás te doy una rodaja de manzana con canela!",
                    "¡Tengo ensalada tibia de quinoa esperando en la esquina!"
                )
                VoiceReactionEvent.CHASER_NEAR_MISS_REACT -> listOf(
                    "¡Wow, qué flexibilidad! ¡Se nota que elongaste!",
                    "¡Pasaste raspando! ¡Corazón a ciento cuarenta pulsaciones!",
                    "¡Casi te caés, pero excelente postura deportiva!"
                )
                VoiceReactionEvent.CAUGHT_BY_CARO -> listOf(
                    "¡Te alcancé! ¡Pausa saludable y después seguís!",
                    "¡Cinco minutos de movimiento y después hablamos!",
                    "¡A hidratarse y armar una merienda rica con fruta!"
                )
                VoiceReactionEvent.HOME_BUSTED_BY_CARO -> listOf(
                    "¡Ajá! ¡Menos cama con galletitas y más movimiento!",
                    "¡Te encontré! ¡A tomar agua y estirar las piernas!"
                )
                VoiceReactionEvent.GAME_OVER -> listOf(
                    "¡Merienda revisada! ¡Mañana sumamos fruta y agua!",
                    "¡Buena carrera! ¡Ahora hidratación y descanso!"
                )
                else -> listOf("¡Vamos! ¡Un poquito de actividad saludable!")
            }

            ChaserType.LA_CANIVARE -> when (event) {
                VoiceReactionEvent.CHASER_APPEAR -> listOf(
                    "¡Esa tarea todavía está sin terminar!",
                    "¡Volvé, que tenemos una actividad pendiente!",
                    "¡Acá llegó La Canívare con la carpeta lista!"
                )
                VoiceReactionEvent.CHASER_ABILITY -> listOf(
                    "¡Tarea Urgente! ¡A resolver rápido sin tropezar!",
                    "¡Saquen los lápices! ¡Ejercicios mentales en marcha!",
                    "¡Prueba sorpresa en plena carrera! ¡Sin copiarse!"
                )
                VoiceReactionEvent.BOSS_INTRO -> listOf(
                    "¡Saquen una hoja! ¡Comienza El Examen Definitivo!",
                    "¡Atención! ¡El Examen Definitivo no perdona errores!"
                )
                VoiceReactionEvent.BOSS_VICTORY -> listOf(
                    "¡Un diez sobresaliente! ¡Aprobaste El Examen Definitivo!",
                    "¡Directo al cuadro de honor! ¡Excelente rapidez mental!"
                )
                VoiceReactionEvent.CARO_CLOSE_TAUNT -> listOf(
                    "¡No te escapes! ¡Falta completar el cuaderno!",
                    "¡Mañana quiero todo en el escritorio!",
                    "¡Esa carrera no te salva de la tarea!",
                    "¡Volvé, que tenemos una actividad pendiente!",
                    "¡Ya casi te alcanzo con la lapicera roja!"
                )
                VoiceReactionEvent.CHASER_ESCAPE -> listOf(
                    "¡Esa carrera no te salva de la tarea!",
                    "¡Ey! ¡No corras que te dejaste la carpeta abierta!",
                    "¡Uff, qué velocidad! ¡Pero mañana reviso el cuaderno!"
                )
                VoiceReactionEvent.CHASER_MOCK_TRIP -> listOf(
                    "¡Jajaja! ¡Un uno en Educación Física y en Matemática!",
                    "¡Tropezaste justo antes del examen oral!",
                    "¡Jaja! ¡Ese porrazo va directo con nota al cuaderno de comunicados!",
                    "¡Upa! ¡Por distraerte te ganaste dos ejercicios extra!"
                )
                VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK -> listOf(
                    "¡Grrr! ¡No te hagas invisible que igual te llamo al pizarrón!",
                    "¡Ni con imán mágico se resuelve solo el trabajo práctico!",
                    "¡Qué atrevimiento bloquearme el paso! ¡Doble tarea!",
                    "¡Oye! ¡Ningún escudo justifica no traer la carpeta!"
                )
                VoiceReactionEvent.CHASER_FUNNY_BANTER -> listOf(
                    "¡Atención! ¡El que corre más rápido igual pasa primero al pizarrón!",
                    "¡Tengo tres fotocopias calentitas recién salidas para vos!",
                    "¡Te olvidaste de subrayar el título con regla y color!",
                    "¡Hoy hay evaluación sorpresa de verbos irregulares!",
                    "¡Pará de correr que se me vuela la planilla de asistencia!"
                )
                VoiceReactionEvent.CHASER_NEAR_MISS_REACT -> listOf(
                    "¡Ay, por un centímetro! ¡Qué nervios de acero!",
                    "¡Esquive aprobado con siete, pero todavía falta el oral!",
                    "¡Casi te engancho con el borrador del pizarrón!"
                )
                VoiceReactionEvent.CAUGHT_BY_CARO -> listOf(
                    "¡Te alcancé! ¡A completar el cuaderno ahora mismo!",
                    "¡No te escapes! ¡Falta completar el cuaderno!",
                    "¡Mañana quiero todo prolijo en el escritorio!"
                )
                VoiceReactionEvent.HOME_BUSTED_BY_CARO -> listOf(
                    "¡Ajá! ¡Escondido sin terminar la tarea!",
                    "¡Volvé, que tenemos una actividad pendiente!"
                )
                VoiceReactionEvent.GAME_OVER -> listOf(
                    "¡Cuaderno al día! ¡Te pusiste al día con la tarea!",
                    "¡Mañana quiero todo en el escritorio! ¡Buen intento!"
                )
                else -> listOf("¡Esa tarea todavía está sin terminar!")
            }
        }
    }

    private fun catchphrasesFor(speaker: FamilyCharacter, event: VoiceReactionEvent): List<String> {
        return when (speaker) {
            FamilyCharacter.NESTOR -> when (event) {
                VoiceReactionEvent.RUNNER_SELECTED -> listOf(
                    "¡Papá al rescate del WiFi!",
                    "¡Con un buen café corro más que todos!",
                    "¡A mí no me atrapa Caro ni de chiste!"
                )
                VoiceReactionEvent.RUN_START -> listOf(
                    "¡Corran chicas, ahí viene mamá!",
                    "¡Modo papá veloz activado!",
                    "¡Vamos por esa señal cinco G!"
                )
                VoiceReactionEvent.RELAY_SWITCH -> listOf(
                    "¡Dejen que papá se encarga!",
                    "¡Relevo paternal, allá voy!",
                    "¡Cubro la retaguardia, chicas!"
                )
                VoiceReactionEvent.ABILITY_ACTIVATED -> listOf(
                    "¡Café doble y a volar!",
                    "¡Este expreso me da superpoderes!",
                    "¡Nadie frena a papá con café!"
                )
                VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO -> listOf(
                    "¡Celular cinco G de lujo!",
                    "¡Qué ofertón de batería!",
                    "¡Esto sí que es buena señal!"
                )
                VoiceReactionEvent.POWERUP_TURBO -> listOf(
                    "¡A toda máquina, chicas!",
                    "¡Zapatillas en modo turbo!",
                    "¡Agárrense que despego!"
                )
                VoiceReactionEvent.POWERUP_SHIELD -> listOf(
                    "¡Escudo papá invencible!",
                    "¡Hoy no me toca lavar los platos!",
                    "¡Rebotado el reto de mamá!"
                )
                VoiceReactionEvent.OBSTACLE_HIT -> listOf(
                    "¡Uy, mi espalda!",
                    "¡Esa escoba salió de la nada!",
                    "¡Casi me pongo a barrer!"
                )
                VoiceReactionEvent.CHORE_COMPLETED -> listOf(
                    "¡Listo Caro, todo impecable!",
                    "¡Misión doméstica cumplida, devuélveme el celu!",
                    "¡Brilla todo, ahora a correr!"
                )
                VoiceReactionEvent.HOME_RECHARGE_ENTER -> listOf(
                    "¡Cinco minutitos en el sillón!",
                    "¡Shhh, estoy mirando el partido!",
                    "¡Qué paz, a recargar batería!"
                )
                VoiceReactionEvent.LEVEL_UP -> listOf(
                    "¡Vamos familia, subimos de nivel!",
                    "¡Otro barrio conquistado!"
                )
                else -> listOf("¡Sigamos corriendo, familia!")
            }

            FamilyCharacter.GIULY -> when (event) {
                VoiceReactionEvent.RUNNER_SELECTED -> listOf(
                    "¡Nadie tiene mejor señal que yo!",
                    "¡Modo sigilo listo, mamá ni me ve!",
                    "¡Soy la reina del cinco G!"
                )
                VoiceReactionEvent.RUN_START -> listOf(
                    "¡Full cinco G, nos vemos mamá!",
                    "¡A juntar celulares por todo el barrio!",
                    "¡Batería al cien, allá vamos!"
                )
                VoiceReactionEvent.RELAY_SWITCH -> listOf(
                    "¡Mi turno, traigan esa señal!",
                    "¡Ahí entra la pro del WiFi!",
                    "¡Déjenme el carril libre!"
                )
                VoiceReactionEvent.ABILITY_ACTIVATED -> listOf(
                    "¡Ahora me ves, ahora no me ves!",
                    "¡Modo fantasma activado, chau mamá!",
                    "¡Invisible nivel ninja!"
                )
                VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO -> listOf(
                    "¡Celular dorado, qué épico!",
                    "¡Racha imparable de cinco G!",
                    "¡Directo para mis historias!"
                )
                VoiceReactionEvent.POWERUP_TURBO -> listOf(
                    "¡Velocidad fibra óptica!",
                    "¡No me atrapás ni en cohete!",
                    "¡Turbo activado, bye mamá!"
                )
                VoiceReactionEvent.POWERUP_SHIELD -> listOf(
                    "¡Escudo anti tareas activado!",
                    "¡Hoy zafé de ordenar el cuarto!",
                    "¡Bloqueo perfecto!"
                )
                VoiceReactionEvent.OBSTACLE_HIT -> listOf(
                    "¡Ay no, casi me caigo!",
                    "¡Uf, qué cartel molesto!",
                    "¡Me distraje un segundo!"
                )
                VoiceReactionEvent.CHORE_COMPLETED -> listOf(
                    "¡Tarea lista, devuélvanme el celu!",
                    "¡Al fin libre, a correr otra vez!",
                    "¡Todo ordenado, chau!"
                )
                VoiceReactionEvent.HOME_RECHARGE_ENTER -> listOf(
                    "¡A la cama un ratito con el celu!",
                    "¡Silencio total, recargando batería!",
                    "¡Por favor que no entre mamá!"
                )
                VoiceReactionEvent.LEVEL_UP -> listOf(
                    "¡Nivel superado, somos imparables!",
                    "¡Qué pro que somos!"
                )
                else -> listOf("¡A buscar el mejor WiFi!")
            }

            FamilyCharacter.LUDMA -> when (event) {
                VoiceReactionEvent.RUNNER_SELECTED -> listOf(
                    "¡Yupi, vamos a correr!",
                    "¡Mi imán cinco G atrapa todo!",
                    "¡Soy la más rápida del barrio!"
                )
                VoiceReactionEvent.RUN_START -> listOf(
                    "¡A la una, a las dos y a correr!",
                    "¡No me alcanzás, má!",
                    "¡Vamos a juntar muchos celus!"
                )
                VoiceReactionEvent.RELAY_SWITCH -> listOf(
                    "¡Ahora corro yo, qué divertido!",
                    "¡Abran paso que llegó Ludma!",
                    "¡Yuupi, me toca!"
                )
                VoiceReactionEvent.ABILITY_ACTIVATED -> listOf(
                    "¡Imán cinco G, vengan todos los celus!",
                    "¡Súper imán activado, yupii!",
                    "¡Todos los celulares para mí!"
                )
                VoiceReactionEvent.GOLDEN_PHONE_OR_COMBO -> listOf(
                    "¡Mira qué celu brillante!",
                    "¡Wuju, puntos gigantes!",
                    "¡Otro más para mi colección!"
                )
                VoiceReactionEvent.POWERUP_TURBO -> listOf(
                    "¡Fiuuum, voy súper rápido!",
                    "¡Modo cohete activado!",
                    "¡Vuelo como un rayo!"
                )
                VoiceReactionEvent.POWERUP_SHIELD -> listOf(
                    "¡Burbuja mágica anti mamá!",
                    "¡No me tocas, tengo escudo!",
                    "¡Rebotó, jajaja!"
                )
                VoiceReactionEvent.OBSTACLE_HIT -> listOf(
                    "¡Auch, qué susto!",
                    "¡Ups, me tropecé!",
                    "¡Cuidado con ese cartel!"
                )
                VoiceReactionEvent.CHORE_COMPLETED -> listOf(
                    "¡Terminé súper rápido, yupi!",
                    "¡Cama tendida, deme mi celu!",
                    "¡Listo mamá, ya puedo jugar!"
                )
                VoiceReactionEvent.HOME_RECHARGE_ENTER -> listOf(
                    "¡Qué calentita está la cama!",
                    "¡A mirar dibujitos en la tele!",
                    "¡Shhh, escondida bajo la frazada!"
                )
                VoiceReactionEvent.LEVEL_UP -> listOf(
                    "¡Siii, nuevo barrio, qué genial!",
                    "¡Ganamos monedas, yupi!"
                )
                else -> listOf("¡Vamos a jugar!")
            }

            FamilyCharacter.CARO -> when (event) {
                VoiceReactionEvent.CARO_CLOSE_TAUNT -> listOf(
                    "¡Los estoy viendo con ese celular!",
                    "¡Ya les voy a desconectar el módem!",
                    "¡Basta de pantallas, vengan para acá!",
                    "¡Corran lo que quieran, igual los alcanzo!"
                )
                VoiceReactionEvent.CAUGHT_BY_CARO -> listOf(
                    "¡Atrapados! ¡Sin celular y a hacer tareas!",
                    "¡Se terminó el WiFi, a ordenar ahora mismo!",
                    "¡Dame ese teléfono ya, a colaborar en casa!"
                )
                VoiceReactionEvent.HOME_BUSTED_BY_CARO -> listOf(
                    "¡Ajá! ¡Te agarré en la cama con el celular!",
                    "¡Con que escondidos mirando la tele, eh!",
                    "¡Te descubrí! ¡Arriba ahora mismo!"
                )
                VoiceReactionEvent.GAME_OVER -> listOf(
                    "¡Ganó mamá! ¡Ahora todos a estudiar!",
                    "¡Módem apagado, victoria total de mamá!",
                    "¡Se acabaron las pantallas por hoy!"
                )
                else -> listOf("¡Dejen el celular y a hacer la tarea!")
            }
        }
    }
}
