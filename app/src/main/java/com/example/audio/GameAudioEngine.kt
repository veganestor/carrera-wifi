package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

enum class MusicMood {
    LOBBY_HOME,
    CITY_CHASE,
    BOSS_BATTLE,
    GROUNDED_CHORE,
    GAME_OVER
}

enum class SfxType {
    UI_CLICK,
    LANE_SWIPE,
    RUNNER_SWITCH,
    PHONE_PICKUP,
    GOLDEN_PHONE,
    WIFI_PULSE,
    ALLY_BOOST,
    OBSTACLE_HIT,
    CAUGHT_BY_CARO,
    CHORE_TAP,
    CHORE_DONE,
    LEVEL_UP,
    HOME_ENTER,
    HOME_BOOST,
    HOME_BUSTED,
    GAME_OVER,
    SPEED_BOOST,
    SHIELD_PICKUP,
    SHIELD_BREAK,
    THUNDER,
    ABILITY_STEALTH,
    ABILITY_MAGNET,
    ABILITY_COFFEE,
    ABILITY_READY,
    JUMP,
    SLIDE,
    CHASER_APPEAR,
    HYDRATION_PICKUP,
    SCHOOL_OBSTACLE,
    ESCAPE_CHEER,
    CHASER_ABILITY,
    BOSS_INTRO,
    BOSS_HIT,
    BOSS_VICTORY,
    QUIZ_CORRECT,
    QUIZ_WRONG,
    CARO_NOTIFICATION,
    VEHICLE_SCOOTER_START,
    VEHICLE_BIKE_START,
    VEHICLE_CAR_START,
    VEHICLE_DISMOUNT,
    VEHICLE_ARMOR_SMASH,
    VEHICLE_ENERGY_RECOVER,
    VEHICLE_UPGRADE,
    VEHICLE_READY,
    COMBO_STREAK,
    NEAR_MISS_WHOOSH,
    LOW_ENERGY_BEEP,
    VEHICLE_LOW_BATTERY,
    CHASER_LAUGH,
    CHASER_GRUMBLE,
    CHASER_WHISTLE,
    CHASER_FOOTSTEPS_CLOSE,
    SCOOTER_ZAP,
    BIKE_BELL_RING,
    CAR_HORN_HONK,
    BOING_SPRING,
    WEATHER_SHIFT,
    RUN_START_WHISTLE,
    PROXIMITY_SIREN_BURST,
    PROXIMITY_RADAR_PING,
    CHASER_FOOTSTEPS_FAST,
    DEVICE_WIFI_DROP_ALERT,
    DEVICE_RING_VIBRATE,
    DEVICE_ALARM_CRITICAL,
    CHASER_HEARTBEAT_THUMP
}

private data class SfxVoice(
    val notes: List<SfxNote>,
    var noteIndex: Int = 0,
    var sampleInNote: Int = 0,
    var phase: Double = 0.0,
    val pan: Float = 0f // -1f = left ear, 0f = center, +1f = right ear
)

private data class SfxNote(
    val startHz: Double,
    val endHz: Double,
    val durationSamples: Int,
    val volume: Double,
    val waveform: WaveType = WaveType.BELL,
    val noiseAmount: Double = 0.0,
    val formant1Hz: Double = 0.0,
    val formant2Hz: Double = 0.0,
    val vibratoHz: Double = 0.0
)

private enum class WaveType {
    SINE,
    BELL,
    TRIANGLE,
    SQUARE_SOFT,
    FORMANT_VOICE
}

enum class SynthVoiceContour {
    EXCITED,
    SCOLDING,
    SNEAKY,
    PANIC,
    COZY,
    TRIUMPHANT,
    GIGGLING,
    GRUMPY
}

/**
 * Unified real-time polyphonic software synthesizer and mixer for Android/Jetpack Compose.
 * Runs on a single low-latency AudioTrack (MODE_STREAM) on Dispatchers.IO so background music
 * and overlapping sound effects mix smoothly without AudioTrack exhaustion or latency spikes.
 */
class GameAudioEngine {
    private val sampleRate = 22050
    private val chunkSamples = 512 // ~23ms low-latency mixing chunks
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var engineJob: Job? = null

    private val pendingVoices = ConcurrentLinkedQueue<SfxVoice>()
    private val activeVoices = mutableListOf<SfxVoice>()

    @Volatile
    private var sfxEnabled: Boolean = true

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = true

    @Volatile
    private var mood: MusicMood = MusicMood.LOBBY_HOME

    @Volatile
    private var speedScale: Float = 1f

    @Volatile
    private var caroTense: Boolean = false

    @Volatile
    private var rainAmbienceLevel: Float = 0f

    @Volatile
    private var proximityTension: Float = 0f // 0f = safe, 1f = imminent capture

    @Volatile
    private var proximityPan: Float = 0f // -1f..+1f stereo position of chaser

    @Volatile
    private var proximityChaserTone: Int = 0 // 0 = Caro, 1 = La Nutrióloga, 2 = La Canívare

    @Volatile
    private var voicesEnabled: Boolean = true

    @Volatile
    private var duckUntilMs: Long = 0L

    // --- Musical patterns (32-step = 4-bar A/B sections for lively non-repetitive loops) ---
    // Upbeat Suburban Chase (C major / A minor bright adventure feel)
    private val chaseBass = intArrayOf(
        48, 48, 55, 48,  43, 43, 50, 43,  45, 45, 52, 45,  41, 41, 48, 43,
        48, 52, 55, 48,  43, 47, 50, 43,  41, 45, 48, 45,  43, 47, 50, 55
    )
    private val chaseLead = intArrayOf(
        72, -1, 76, 79,  79, 76, 74, -1,  72, 76, 79, 81,  79, 76, 74, 71,
        76, 79, 84, -1,  83, 79, 74, -1,  77, 76, 72, 76,  74, -1, 71, 74
    )
    private val chaseChords = arrayOf(
        intArrayOf(60, 64, 67), // C
        intArrayOf(59, 62, 67), // G
        intArrayOf(57, 60, 64), // Am
        intArrayOf(57, 60, 65), // F
        intArrayOf(60, 64, 67), // C
        intArrayOf(59, 62, 67), // G
        intArrayOf(57, 60, 65), // F
        intArrayOf(59, 62, 67)  // G
    )

    // Warm Cozy Suburban Lobby / Home Recharge Groove
    private val cozyBass = intArrayOf(
        41, -1, 48, -1,  40, -1, 47, -1,  38, -1, 45, -1,  36, -1, 43, 47,
        41, -1, 48, 45,  40, -1, 47, 43,  38, -1, 45, 43,  36, -1, 43, -1
    )
    private val cozyLead = intArrayOf(
        69, -1, 72, -1,  71, -1, 74, 71,  69, -1, 65, 69,  67, -1, 72, -1,
        72, -1, 76, 72,  71, -1, 67, -1,  69, 72, 74, 69,  72, -1, -1, -1
    )
    private val cozyChords = arrayOf(
        intArrayOf(57, 60, 64), // Fmaj7
        intArrayOf(55, 59, 62), // Em7
        intArrayOf(53, 57, 60), // Dm7
        intArrayOf(55, 60, 64), // Cmaj7
        intArrayOf(57, 60, 64),
        intArrayOf(55, 59, 62),
        intArrayOf(53, 57, 60),
        intArrayOf(55, 60, 64)
    )

    // Playful Mischievous Grounded-Chore Loop
    private val choreBass = intArrayOf(
        38, 45, 38, 45,  45, 40, 45, 43,  38, 45, 38, 45,  43, 47, 50, 45,
        38, 45, 38, 45,  41, 45, 48, 45,  43, 47, 50, 47,  45, 43, 41, 40
    )
    private val choreLead = intArrayOf(
        62, 65, 69, -1,  67, 64, 61, -1,  62, 65, 69, 74,  71, 67, 69, -1,
        69, 65, 62, -1,  65, 69, 72, -1,  71, 67, 64, 67,  69, -1, 61, -1
    )

    // Soft Reflective Game-Over Loop
    private val gameOverBass = intArrayOf(
        45, -1, -1, -1,  41, -1, -1, -1,  48, -1, -1, -1,  43, -1, -1, -1
    )
    private val gameOverLead = intArrayOf(
        69, -1, 67, -1,  65, -1, 64, -1,  60, -1, 64, -1,  62, -1, -1, -1
    )

    // High-Energy Final Boss Showdown Groove (D minor heroic urgency)
    private val bossBass = intArrayOf(
        38, 38, 45, 38,  41, 41, 48, 41,  43, 43, 50, 43,  45, 43, 41, 40,
        38, 41, 45, 50,  46, 46, 53, 46,  45, 45, 52, 45,  43, 45, 48, 50
    )
    private val bossLead = intArrayOf(
        74, -1, 77, 81,  81, 79, 77, 74,  76, 79, 82, 81,  79, 77, 76, 73,
        74, 77, 81, 86,  84, 81, 79, -1,  81, 79, 77, 76,  74, 77, 81, 86
    )
    private val bossChords = arrayOf(
        intArrayOf(50, 53, 57), // Dm
        intArrayOf(53, 57, 60), // F
        intArrayOf(55, 58, 62), // Gm
        intArrayOf(57, 61, 64), // A
        intArrayOf(50, 53, 57), // Dm
        intArrayOf(58, 62, 65), // Bb
        intArrayOf(57, 61, 64), // A
        intArrayOf(55, 58, 62)  // Gm
    )

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
        ensureRunning()
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        ensureRunning()
    }

    fun setForeground(foreground: Boolean) {
        appInForeground = foreground
        ensureRunning()
    }

    fun updateMusicState(newMood: MusicMood, level: Int, isCaroClose: Boolean) {
        mood = newMood
        speedScale = (1f + (level - 1) * 0.045f).coerceIn(1f, 1.26f)
        caroTense = isCaroClose
        ensureRunning()
    }

    fun setRainAmbience(intensity: Float) {
        rainAmbienceLevel = intensity.coerceIn(0f, 1f)
    }

    /**
     * Continuously modulates enveloping spatial pursuit tension (stereo siren swell,
     * accelerating heartbeat pulse, and chase tempo urgency) as the chaser closes in.
     */
    fun updateProximityTension(tension: Float, pan: Float = 0f, chaserToneIndex: Int = 0) {
        proximityTension = tension.coerceIn(0f, 1f)
        proximityPan = pan.coerceIn(-1f, 1f)
        proximityChaserTone = chaserToneIndex.coerceIn(0, 2)
    }

    fun getProximityTensionSnapshot(): Float = proximityTension

    fun setVoicesEnabled(enabled: Boolean) {
        voicesEnabled = enabled
        ensureRunning()
    }

    /**
     * Temporarily lowers background music volume so spoken TTS catchphrases stand out clearly.
     */
    fun duckMusicFor(durationMs: Long) {
        val target = System.currentTimeMillis() + durationMs.coerceIn(400L, 3800L)
        if (target > duckUntilMs) {
            duckUntilMs = target
        }
    }

    /**
     * Procedural cartoon formant voice synthesizer: builds expressive vowel-formant syllables
     * with character-specific fundamental pitch (F0), resonant vocal formants (F1/F2), and
     * emotional intonation curves so funny voice reactions work even without TTS packs installed.
     */
    fun playSyntheticVoicePhrase(
        basePitchHz: Double,
        syllableCount: Int,
        contour: SynthVoiceContour
    ) {
        if (!voicesEnabled || !appInForeground) return
        val count = syllableCount.coerceIn(3, 8)
        val rng = Random(System.nanoTime())
        // Spanish vowel formant pairs (F1, F2) in Hz: a, e, i, o, u
        val vowels = arrayOf(
            730.0 to 1090.0,
            530.0 to 1840.0,
            290.0 to 2250.0,
            570.0 to 840.0,
            340.0 to 870.0
        )
        val notes = mutableListOf<SfxNote>()
        for (i in 0 until count) {
            val frac = i.toDouble() / (count - 1).coerceAtLeast(1)
            val (f1, f2) = vowels[rng.nextInt(vowels.size)]
            val (startMul, endMul, durMs, vib) = when (contour) {
                SynthVoiceContour.EXCITED -> Quad(
                    0.96 + frac * 0.24 + rng.nextDouble(-0.04, 0.05),
                    1.05 + frac * 0.30,
                    if (i == count - 1) 140 else 74,
                    6.5
                )
                SynthVoiceContour.SCOLDING -> Quad(
                    1.14 - frac * 0.14 + (if (i % 2 == 0) 0.12 else -0.06),
                    0.98 - frac * 0.12,
                    if (i == count - 1) 130 else 68,
                    4.0
                )
                SynthVoiceContour.SNEAKY -> Quad(
                    0.90 + sin(frac * PI) * 0.18,
                    0.86 + sin(frac * PI) * 0.14,
                    82,
                    5.0
                )
                SynthVoiceContour.PANIC -> Quad(
                    1.22 + (if (i % 2 == 0) 0.18 else -0.08),
                    1.08 + rng.nextDouble(-0.06, 0.12),
                    62,
                    11.0
                )
                SynthVoiceContour.COZY -> Quad(
                    0.94 - frac * 0.08,
                    0.88 - frac * 0.10,
                    108,
                    3.2
                )
                SynthVoiceContour.TRIUMPHANT -> Quad(
                    0.95 + frac * 0.28,
                    1.06 + frac * 0.34,
                    if (i == count - 1) 165 else 78,
                    5.5
                )
                SynthVoiceContour.GIGGLING -> Quad(
                    1.26 - frac * 0.12 + (if (i % 2 == 0) 0.20 else -0.10),
                    1.12 - frac * 0.14,
                    if (i == count - 1) 110 else 64,
                    9.5
                )
                SynthVoiceContour.GRUMPY -> Quad(
                    0.88 + (if (i % 2 == 0) 0.16 else -0.09) - frac * 0.10,
                    0.78 - frac * 0.12,
                    if (i == count - 1) 145 else 66,
                    12.5
                )
            }
            val pitchScale = (basePitchHz / 200.0).coerceIn(0.65, 1.55)
            notes += SfxNote(
                startHz = (basePitchHz * startMul).coerceIn(95.0, 560.0),
                endHz = (basePitchHz * endMul).coerceIn(95.0, 620.0),
                durationSamples = (sampleRate * durMs) / 1000,
                volume = 0.34,
                waveform = WaveType.FORMANT_VOICE,
                noiseAmount = 0.04,
                formant1Hz = f1 * (0.85 + 0.18 * pitchScale),
                formant2Hz = f2 * (0.85 + 0.18 * pitchScale),
                vibratoHz = vib
            )
            // Short consonant gap between syllables
            if (i < count - 1) {
                notes += SfxNote(
                    startHz = 120.0,
                    endHz = 120.0,
                    durationSamples = (sampleRate * 24) / 1000,
                    volume = 0.0,
                    waveform = WaveType.SINE
                )
            }
        }
        duckMusicFor((count * 105L) + 220L)
        pendingVoices.offer(SfxVoice(notes))
        ensureRunning()
    }

    /**
     * Short comic formant vocal stinger ("ja-ja-ja!" chuckle or "grr-agh!" indignant grunt)
     * pitched specifically to each chaser so chases feel bursting with cartoon personality.
     */
    fun playChaserVocalStinger(basePitchHz: Double, isLaugh: Boolean) {
        if (!voicesEnabled || !appInForeground) return
        val clampedBase = basePitchHz.coerceIn(130.0, 340.0)
        val notes = if (isLaugh) {
            listOf(
                SfxNote(clampedBase * 1.32, clampedBase * 1.10, (sampleRate * 68) / 1000, 0.32, WaveType.FORMANT_VOICE, 0.05, 730.0, 1180.0, 8.0),
                SfxNote(120.0, 120.0, (sampleRate * 26) / 1000, 0.0, WaveType.SINE),
                SfxNote(clampedBase * 1.24, clampedBase * 1.02, (sampleRate * 68) / 1000, 0.33, WaveType.FORMANT_VOICE, 0.05, 680.0, 1240.0, 8.5),
                SfxNote(120.0, 120.0, (sampleRate * 24) / 1000, 0.0, WaveType.SINE),
                SfxNote(clampedBase * 1.18, clampedBase * 0.96, (sampleRate * 95) / 1000, 0.34, WaveType.FORMANT_VOICE, 0.05, 740.0, 1080.0, 9.0)
            )
        } else {
            listOf(
                SfxNote(clampedBase * 0.96, clampedBase * 0.78, (sampleRate * 85) / 1000, 0.32, WaveType.FORMANT_VOICE, 0.09, 540.0, 920.0, 13.0),
                SfxNote(120.0, 120.0, (sampleRate * 22) / 1000, 0.0, WaveType.SINE),
                SfxNote(clampedBase * 0.88, clampedBase * 0.68, (sampleRate * 125) / 1000, 0.34, WaveType.FORMANT_VOICE, 0.11, 460.0, 860.0, 14.5)
            )
        }
        pendingVoices.offer(SfxVoice(notes))
        ensureRunning()
    }

    fun playSfx(type: SfxType, pitchScale: Float = 1f, pan: Float = 0f) {
        if (!sfxEnabled || !appInForeground) return
        val p = pitchScale.coerceIn(0.75f, 1.6f).toDouble()
        val clampedPan = pan.coerceIn(-1f, 1f)
        val rawVoice = when (type) {
            SfxType.UI_CLICK -> SfxVoice(
                listOf(note(580.0 * p, 690.0 * p, 42, 0.24, WaveType.SINE))
            )
            SfxType.LANE_SWIPE -> SfxVoice(
                listOf(note(310.0 * p, 520.0 * p, 58, 0.20, WaveType.TRIANGLE, noiseAmount = 0.08))
            )
            SfxType.RUNNER_SWITCH -> SfxVoice(
                listOf(
                    note(523.0, 523.0, 48, 0.28, WaveType.BELL),
                    note(784.0, 880.0, 75, 0.30, WaveType.BELL)
                )
            )
            SfxType.PHONE_PICKUP -> SfxVoice(
                listOf(
                    note(660.0 * p, 660.0 * p, 48, 0.34, WaveType.BELL),
                    note(990.0 * p, 1046.0 * p, 85, 0.36, WaveType.BELL)
                )
            )
            SfxType.GOLDEN_PHONE -> SfxVoice(
                listOf(
                    note(784.0, 784.0, 50, 0.34, WaveType.BELL),
                    note(988.0, 988.0, 50, 0.35, WaveType.BELL),
                    note(1175.0, 1175.0, 55, 0.36, WaveType.BELL),
                    note(1568.0, 1568.0, 115, 0.38, WaveType.BELL)
                )
            )
            SfxType.WIFI_PULSE -> SfxVoice(
                listOf(
                    note(523.0, 659.0, 55, 0.24, WaveType.SINE),
                    note(784.0, 988.0, 75, 0.22, WaveType.SINE)
                )
            )
            SfxType.ALLY_BOOST -> SfxVoice(
                listOf(
                    note(523.0, 659.0, 55, 0.32, WaveType.TRIANGLE),
                    note(659.0, 784.0, 55, 0.34, WaveType.TRIANGLE),
                    note(1046.0, 1175.0, 110, 0.36, WaveType.BELL)
                )
            )
            SfxType.OBSTACLE_HIT -> SfxVoice(
                listOf(
                    note(260.0, 145.0, 95, 0.42, WaveType.SQUARE_SOFT, noiseAmount = 0.25),
                    note(150.0, 95.0, 120, 0.36, WaveType.SQUARE_SOFT, noiseAmount = 0.14)
                )
            )
            SfxType.CAUGHT_BY_CARO -> SfxVoice(
                listOf(
                    note(440.0, 415.0, 105, 0.38, WaveType.SQUARE_SOFT),
                    note(392.0, 370.0, 105, 0.38, WaveType.SQUARE_SOFT),
                    note(349.0, 260.0, 210, 0.40, WaveType.SQUARE_SOFT)
                )
            )
            SfxType.CHORE_TAP -> SfxVoice(
                listOf(note(480.0 * p, 640.0 * p, 52, 0.30, WaveType.TRIANGLE))
            )
            SfxType.CHORE_DONE -> SfxVoice(
                listOf(
                    note(523.0, 523.0, 55, 0.34, WaveType.BELL),
                    note(659.0, 659.0, 55, 0.35, WaveType.BELL),
                    note(784.0, 784.0, 60, 0.36, WaveType.BELL),
                    note(1046.0, 1046.0, 130, 0.38, WaveType.BELL)
                )
            )
            SfxType.LEVEL_UP -> SfxVoice(
                listOf(
                    note(523.0, 523.0, 60, 0.34, WaveType.BELL),
                    note(659.0, 659.0, 60, 0.35, WaveType.BELL),
                    note(784.0, 784.0, 60, 0.36, WaveType.BELL),
                    note(988.0, 988.0, 65, 0.37, WaveType.BELL),
                    note(1046.0, 1046.0, 160, 0.40, WaveType.BELL)
                )
            )
            SfxType.HOME_ENTER -> SfxVoice(
                listOf(
                    note(587.0, 587.0, 80, 0.32, WaveType.BELL),
                    note(440.0, 440.0, 120, 0.32, WaveType.BELL)
                )
            )
            SfxType.HOME_BOOST -> SfxVoice(
                listOf(note(620.0 * p, 820.0 * p, 58, 0.28, WaveType.BELL))
            )
            SfxType.HOME_BUSTED -> SfxVoice(
                listOf(
                    note(320.0, 180.0, 110, 0.40, WaveType.SQUARE_SOFT, noiseAmount = 0.22),
                    note(520.0, 290.0, 140, 0.36, WaveType.SQUARE_SOFT)
                )
            )
            SfxType.GAME_OVER -> SfxVoice(
                listOf(
                    note(392.0, 392.0, 120, 0.38, WaveType.SQUARE_SOFT),
                    note(370.0, 370.0, 120, 0.38, WaveType.SQUARE_SOFT),
                    note(349.0, 349.0, 120, 0.38, WaveType.SQUARE_SOFT),
                    note(330.0, 220.0, 280, 0.40, WaveType.SQUARE_SOFT)
                )
            )
            SfxType.SPEED_BOOST -> SfxVoice(
                listOf(
                    note(440.0, 720.0, 75, 0.34, WaveType.TRIANGLE, noiseAmount = 0.08),
                    note(720.0, 1240.0, 110, 0.38, WaveType.BELL, noiseAmount = 0.05),
                    note(1240.0, 1568.0, 115, 0.34, WaveType.BELL)
                )
            )
            SfxType.SHIELD_PICKUP -> SfxVoice(
                listOf(
                    note(523.0, 659.0, 65, 0.32, WaveType.SINE),
                    note(784.0, 1046.0, 95, 0.36, WaveType.BELL),
                    note(1046.0, 1318.0, 125, 0.32, WaveType.SINE)
                )
            )
            SfxType.SHIELD_BREAK -> SfxVoice(
                listOf(
                    note(1180.0, 620.0, 80, 0.38, WaveType.BELL, noiseAmount = 0.14),
                    note(640.0, 880.0, 95, 0.32, WaveType.TRIANGLE)
                )
            )
            SfxType.THUNDER -> SfxVoice(
                listOf(
                    note(95.0, 62.0, 140, 0.26, WaveType.TRIANGLE, noiseAmount = 0.55),
                    note(68.0, 42.0, 320, 0.22, WaveType.SINE, noiseAmount = 0.42)
                )
            )
            SfxType.ABILITY_STEALTH -> SfxVoice(
                listOf(
                    note(880.0, 440.0, 90, 0.30, WaveType.SINE, noiseAmount = 0.10),
                    note(523.0, 1046.0, 130, 0.28, WaveType.BELL)
                )
            )
            SfxType.ABILITY_MAGNET -> SfxVoice(
                listOf(
                    note(330.0, 660.0, 70, 0.30, WaveType.TRIANGLE),
                    note(660.0, 990.0, 80, 0.32, WaveType.SINE),
                    note(990.0, 1320.0, 110, 0.34, WaveType.BELL)
                )
            )
            SfxType.ABILITY_COFFEE -> SfxVoice(
                listOf(
                    note(440.0, 554.0, 55, 0.34, WaveType.TRIANGLE),
                    note(554.0, 659.0, 55, 0.36, WaveType.BELL),
                    note(659.0, 1175.0, 135, 0.40, WaveType.BELL, noiseAmount = 0.06)
                )
            )
            SfxType.ABILITY_READY -> SfxVoice(
                listOf(
                    note(784.0, 1046.0, 65, 0.22, WaveType.BELL)
                )
            )
            SfxType.JUMP -> SfxVoice(
                listOf(
                    note(280.0 * p, 640.0 * p, 95, 0.30, WaveType.TRIANGLE),
                    note(640.0 * p, 820.0 * p, 55, 0.22, WaveType.SINE)
                )
            )
            SfxType.SLIDE -> SfxVoice(
                listOf(
                    note(420.0 * p, 170.0 * p, 120, 0.26, WaveType.TRIANGLE, noiseAmount = 0.22)
                )
            )
            SfxType.CHASER_APPEAR -> SfxVoice(
                listOf(
                    note(330.0, 440.0, 75, 0.34, WaveType.SQUARE_SOFT),
                    note(440.0, 587.0, 85, 0.36, WaveType.TRIANGLE),
                    note(659.0, 784.0, 120, 0.38, WaveType.BELL)
                )
            )
            SfxType.HYDRATION_PICKUP -> SfxVoice(
                listOf(
                    note(520.0 * p, 780.0 * p, 55, 0.30, WaveType.SINE),
                    note(780.0 * p, 1180.0 * p, 75, 0.34, WaveType.BELL),
                    note(1180.0 * p, 1480.0 * p, 85, 0.32, WaveType.SINE)
                )
            )
            SfxType.SCHOOL_OBSTACLE -> SfxVoice(
                listOf(
                    note(390.0, 210.0, 85, 0.38, WaveType.SQUARE_SOFT, noiseAmount = 0.28),
                    note(240.0, 140.0, 110, 0.34, WaveType.TRIANGLE, noiseAmount = 0.16)
                )
            )
            SfxType.ESCAPE_CHEER -> SfxVoice(
                listOf(
                    note(659.0 * p, 784.0 * p, 52, 0.30, WaveType.BELL),
                    note(880.0 * p, 1175.0 * p, 88, 0.34, WaveType.BELL)
                )
            )
            SfxType.CHASER_ABILITY -> SfxVoice(
                listOf(
                    note(440.0 * p, 587.0 * p, 80, 0.36, WaveType.SQUARE_SOFT, noiseAmount = 0.08),
                    note(587.0 * p, 880.0 * p, 95, 0.38, WaveType.TRIANGLE),
                    note(880.0 * p, 659.0 * p, 110, 0.34, WaveType.BELL)
                )
            )
            SfxType.BOSS_INTRO -> SfxVoice(
                listOf(
                    note(220.0, 294.0, 120, 0.42, WaveType.SQUARE_SOFT, noiseAmount = 0.10),
                    note(294.0, 349.0, 120, 0.42, WaveType.SQUARE_SOFT),
                    note(349.0, 440.0, 130, 0.44, WaveType.TRIANGLE),
                    note(587.0, 880.0, 210, 0.46, WaveType.BELL)
                )
            )
            SfxType.BOSS_HIT -> SfxVoice(
                listOf(
                    note(523.0 * p, 784.0 * p, 60, 0.36, WaveType.TRIANGLE, noiseAmount = 0.12),
                    note(784.0 * p, 1175.0 * p, 90, 0.38, WaveType.BELL)
                )
            )
            SfxType.BOSS_VICTORY -> SfxVoice(
                listOf(
                    note(523.0, 523.0, 70, 0.36, WaveType.BELL),
                    note(659.0, 659.0, 70, 0.38, WaveType.BELL),
                    note(784.0, 784.0, 75, 0.40, WaveType.BELL),
                    note(1046.0, 1046.0, 95, 0.42, WaveType.BELL),
                    note(1318.0, 1568.0, 220, 0.44, WaveType.BELL)
                )
            )
            SfxType.QUIZ_CORRECT -> SfxVoice(
                listOf(
                    note(659.0, 880.0, 65, 0.34, WaveType.BELL),
                    note(880.0, 1318.0, 115, 0.38, WaveType.BELL)
                )
            )
            SfxType.QUIZ_WRONG -> SfxVoice(
                listOf(
                    note(310.0, 220.0, 95, 0.36, WaveType.SQUARE_SOFT, noiseAmount = 0.14),
                    note(220.0, 165.0, 135, 0.36, WaveType.SQUARE_SOFT)
                )
            )
            SfxType.CARO_NOTIFICATION -> SfxVoice(
                listOf(
                    note(880.0, 1175.0, 46, 0.32, WaveType.BELL),
                    note(1175.0, 1568.0, 62, 0.34, WaveType.BELL)
                )
            )
            SfxType.VEHICLE_SCOOTER_START -> SfxVoice(
                // Electric motor ascending whirr + futuristic zap
                listOf(
                    note(260.0, 620.0, 85, 0.32, WaveType.TRIANGLE, noiseAmount = 0.06),
                    note(620.0, 1280.0, 115, 0.36, WaveType.SINE, noiseAmount = 0.04),
                    note(1280.0, 1520.0, 75, 0.28, WaveType.BELL)
                )
            )
            SfxType.VEHICLE_BIKE_START -> SfxVoice(
                // Cheerful twin bicycle bell ring-ding + pedal click
                listOf(
                    note(1318.0, 1340.0, 62, 0.34, WaveType.BELL),
                    note(1568.0, 1568.0, 110, 0.36, WaveType.BELL),
                    note(420.0, 560.0, 55, 0.22, WaveType.TRIANGLE, noiseAmount = 0.08)
                )
            )
            SfxType.VEHICLE_CAR_START -> SfxVoice(
                // Punchy compact car ignition & engine rev
                listOf(
                    note(95.0, 145.0, 95, 0.42, WaveType.SQUARE_SOFT, noiseAmount = 0.20),
                    note(145.0, 255.0, 125, 0.40, WaveType.SQUARE_SOFT, noiseAmount = 0.16),
                    note(255.0, 185.0, 95, 0.34, WaveType.TRIANGLE, noiseAmount = 0.10)
                )
            )
            SfxType.VEHICLE_DISMOUNT -> SfxVoice(
                // Smooth hydraulic power-down / dismount
                listOf(
                    note(640.0, 340.0, 75, 0.28, WaveType.TRIANGLE),
                    note(340.0, 210.0, 85, 0.24, WaveType.SINE)
                )
            )
            SfxType.VEHICLE_ARMOR_SMASH -> SfxVoice(
                // Metallic cartoon bumper smash through minor obstacle
                listOf(
                    note(220.0, 110.0, 70, 0.42, WaveType.SQUARE_SOFT, noiseAmount = 0.28),
                    note(520.0, 880.0, 90, 0.32, WaveType.BELL)
                )
            )
            SfxType.VEHICLE_ENERGY_RECOVER -> SfxVoice(
                // Crisp bicycle energy-gain chime
                listOf(
                    note(740.0, 988.0, 52, 0.28, WaveType.BELL),
                    note(988.0, 1318.0, 76, 0.32, WaveType.BELL)
                )
            )
            SfxType.VEHICLE_UPGRADE -> SfxVoice(
                // Garage wrench + victory chord
                listOf(
                    note(523.0, 659.0, 55, 0.32, WaveType.TRIANGLE),
                    note(784.0, 1046.0, 105, 0.38, WaveType.BELL)
                )
            )
            SfxType.VEHICLE_READY -> SfxVoice(
                listOf(
                    note(659.0, 880.0, 52, 0.24, WaveType.BELL),
                    note(880.0, 1175.0, 68, 0.26, WaveType.BELL)
                )
            )
            SfxType.COMBO_STREAK -> SfxVoice(
                // Sparkling ascending arcade combo fanfare scaling with streak pitch
                listOf(
                    note(587.0 * p, 659.0 * p, 45, 0.30, WaveType.BELL),
                    note(784.0 * p, 880.0 * p, 48, 0.33, WaveType.BELL),
                    note(1046.0 * p, 1318.0 * p, 95, 0.36, WaveType.BELL)
                )
            )
            SfxType.NEAR_MISS_WHOOSH -> SfxVoice(
                // Crisp Doppler air-swipe + celebratory sparkle chime
                listOf(
                    note(640.0 * p, 290.0 * p, 68, 0.24, WaveType.TRIANGLE, noiseAmount = 0.22),
                    note(988.0 * p, 1318.0 * p, 62, 0.26, WaveType.BELL)
                )
            )
            SfxType.LOW_ENERGY_BEEP -> SfxVoice(
                // Urgent gentle double battery-low alert pip
                listOf(
                    note(880.0, 740.0, 58, 0.26, WaveType.SINE),
                    note(120.0, 120.0, 42, 0.0, WaveType.SINE),
                    note(740.0, 587.0, 78, 0.28, WaveType.SINE)
                )
            )
            SfxType.VEHICLE_LOW_BATTERY -> SfxVoice(
                // Descending sputter warning when escape vehicle energy drops low
                listOf(
                    note(520.0 * p, 340.0 * p, 65, 0.26, WaveType.SQUARE_SOFT, noiseAmount = 0.08),
                    note(120.0, 120.0, 35, 0.0, WaveType.SINE),
                    note(340.0 * p, 220.0 * p, 82, 0.26, WaveType.TRIANGLE, noiseAmount = 0.10)
                )
            )
            SfxType.CHASER_LAUGH -> SfxVoice(
                // Comical cartoon staccato "ja-ja-ja!" pitched per chaser
                listOf(
                    SfxNote(275.0 * p, 220.0 * p, (sampleRate * 62) / 1000, 0.32, WaveType.FORMANT_VOICE, 0.04, 730.0, 1140.0, 8.0),
                    note(120.0, 120.0, 26, 0.0, WaveType.SINE),
                    SfxNote(260.0 * p, 208.0 * p, (sampleRate * 62) / 1000, 0.33, WaveType.FORMANT_VOICE, 0.04, 680.0, 1220.0, 8.5),
                    note(120.0, 120.0, 24, 0.0, WaveType.SINE),
                    SfxNote(245.0 * p, 190.0 * p, (sampleRate * 86) / 1000, 0.34, WaveType.FORMANT_VOICE, 0.04, 740.0, 1080.0, 9.0)
                )
            )
            SfxType.CHASER_GRUMBLE -> SfxVoice(
                // Frustrated cartoon "grrr-blub!" when outrun, dodged, or blocked
                listOf(
                    SfxNote(215.0 * p, 165.0 * p, (sampleRate * 78) / 1000, 0.32, WaveType.FORMANT_VOICE, 0.10, 520.0, 920.0, 13.5),
                    note(120.0, 120.0, 22, 0.0, WaveType.SINE),
                    SfxNote(185.0 * p, 132.0 * p, (sampleRate * 112) / 1000, 0.34, WaveType.FORMANT_VOICE, 0.12, 460.0, 850.0, 14.0)
                )
            )
            SfxType.CHASER_WHISTLE -> SfxVoice(
                // Sharp cartoon whistle (gym coach / school bell / mom warning!)
                listOf(
                    note(1880.0 * p, 2320.0 * p, 85, 0.25, WaveType.SINE, noiseAmount = 0.06),
                    note(2320.0 * p, 2050.0 * p, 95, 0.24, WaveType.SINE, noiseAmount = 0.05)
                )
            )
            SfxType.CHASER_FOOTSTEPS_CLOSE -> SfxVoice(
                // Subtle rapid cartoon footsteps when chaser is dangerously close
                listOf(
                    note(165.0 * p, 98.0 * p, 36, 0.22, WaveType.TRIANGLE, noiseAmount = 0.16),
                    note(120.0, 120.0, 62, 0.0, WaveType.SINE),
                    note(182.0 * p, 108.0 * p, 36, 0.20, WaveType.TRIANGLE, noiseAmount = 0.14)
                )
            )
            SfxType.SCOOTER_ZAP -> SfxVoice(
                // Zippy electric scooter lane-change surge
                listOf(
                    note(480.0 * p, 960.0 * p, 52, 0.24, WaveType.SINE, noiseAmount = 0.05),
                    note(960.0 * p, 1280.0 * p, 42, 0.20, WaveType.TRIANGLE)
                )
            )
            SfxType.BIKE_BELL_RING -> SfxVoice(
                // Classic playful bicycle "ring-ring!" chime
                listOf(
                    note(1396.0 * p, 1410.0 * p, 46, 0.26, WaveType.BELL),
                    note(120.0, 120.0, 22, 0.0, WaveType.SINE),
                    note(1568.0 * p, 1568.0 * p, 72, 0.28, WaveType.BELL)
                )
            )
            SfxType.CAR_HORN_HONK -> SfxVoice(
                // Classic comical cartoon "beep-beep!" compact car horn
                listOf(
                    note(440.0 * p, 448.0 * p, 64, 0.28, WaveType.SQUARE_SOFT),
                    note(120.0, 120.0, 38, 0.0, WaveType.SINE),
                    note(554.0 * p, 560.0 * p, 84, 0.30, WaveType.SQUARE_SOFT)
                )
            )
            SfxType.BOING_SPRING -> SfxVoice(
                // Bouncy cartoon spring boing when vaulting cleanly over an obstacle
                listOf(
                    note(240.0 * p, 520.0 * p, 55, 0.28, WaveType.SINE),
                    note(520.0 * p, 380.0 * p, 42, 0.25, WaveType.SINE),
                    note(380.0 * p, 740.0 * p, 75, 0.28, WaveType.BELL)
                )
            )
            SfxType.WEATHER_SHIFT -> SfxVoice(
                // Breezy sparkling chime when weather shifts in the neighborhood
                listOf(
                    note(523.0, 784.0, 95, 0.18, WaveType.SINE, noiseAmount = 0.14),
                    note(784.0, 1046.0, 115, 0.16, WaveType.BELL, noiseAmount = 0.08)
                )
            )
            SfxType.RUN_START_WHISTLE -> SfxVoice(
                // Energetic chase start whistle + upbeat chord
                listOf(
                    note(523.0, 659.0, 58, 0.30, WaveType.BELL),
                    note(784.0, 1046.0, 68, 0.34, WaveType.BELL),
                    note(1568.0, 1760.0, 96, 0.28, WaveType.SINE, noiseAmount = 0.04)
                )
            )
            SfxType.PROXIMITY_SIREN_BURST -> SfxVoice(
                // Urgent dual-cycle cartoon pursuit siren burst (wi-uu wi-uu!)
                listOf(
                    note(620.0 * p, 980.0 * p, 125, 0.28, WaveType.TRIANGLE, noiseAmount = 0.03),
                    note(980.0 * p, 640.0 * p, 125, 0.26, WaveType.TRIANGLE, noiseAmount = 0.03),
                    note(640.0 * p, 1060.0 * p, 120, 0.28, WaveType.TRIANGLE, noiseAmount = 0.03),
                    note(1060.0 * p, 680.0 * p, 130, 0.24, WaveType.SINE)
                )
            )
            SfxType.PROXIMITY_RADAR_PING -> SfxVoice(
                // Escalating proximity radar warning ping
                listOf(
                    note(1180.0 * p, 1240.0 * p, 42, 0.24, WaveType.SINE),
                    note(1560.0 * p, 1520.0 * p, 34, 0.16, WaveType.BELL)
                )
            )
            SfxType.CHASER_FOOTSTEPS_FAST -> SfxVoice(
                // Rapid pounding sprint footsteps with gritty asphalt crunch
                listOf(
                    note(190.0 * p, 96.0 * p, 32, 0.29, WaveType.TRIANGLE, noiseAmount = 0.26),
                    note(120.0, 120.0, 42, 0.0, WaveType.SINE),
                    note(215.0 * p, 108.0 * p, 32, 0.27, WaveType.TRIANGLE, noiseAmount = 0.24)
                )
            )
            SfxType.DEVICE_WIFI_DROP_ALERT -> SfxVoice(
                // Crisp smartphone Wi-Fi signal-loss triple descending digital chime
                listOf(
                    note(1320.0 * p, 1280.0 * p, 42, 0.26, WaveType.SINE),
                    note(120.0, 120.0, 22, 0.0, WaveType.SINE),
                    note(990.0 * p, 940.0 * p, 44, 0.26, WaveType.SINE),
                    note(120.0, 120.0, 22, 0.0, WaveType.SINE),
                    note(660.0 * p, 520.0 * p, 82, 0.28, WaveType.SQUARE_SOFT, noiseAmount = 0.04)
                )
            )
            SfxType.DEVICE_RING_VIBRATE -> SfxVoice(
                // Smartphone haptic buzz + urgent incoming parental/device alert trill
                listOf(
                    SfxNote(155.0, 148.0, (sampleRate * 95) / 1000, 0.28, WaveType.SQUARE_SOFT, 0.14, 0.0, 0.0, 24.0),
                    note(120.0, 120.0, 26, 0.0, WaveType.SINE),
                    note(1396.0 * p, 1760.0 * p, 48, 0.26, WaveType.BELL),
                    note(1760.0 * p, 1396.0 * p, 48, 0.26, WaveType.BELL),
                    note(1760.0 * p, 2093.0 * p, 64, 0.28, WaveType.BELL)
                )
            )
            SfxType.DEVICE_ALARM_CRITICAL -> SfxVoice(
                // High-urgency smartwatch/phone critical danger triple-chirp
                listOf(
                    note(1760.0 * p, 2093.0 * p, 46, 0.28, WaveType.SQUARE_SOFT),
                    note(120.0, 120.0, 24, 0.0, WaveType.SINE),
                    note(1760.0 * p, 2093.0 * p, 46, 0.28, WaveType.SQUARE_SOFT),
                    note(120.0, 120.0, 24, 0.0, WaveType.SINE),
                    note(2093.0 * p, 2349.0 * p, 64, 0.30, WaveType.BELL)
                )
            )
            SfxType.CHASER_HEARTBEAT_THUMP -> SfxVoice(
                // Visceral stereo lub-dub tension thump
                listOf(
                    note(112.0 * p, 54.0 * p, 72, 0.34, WaveType.SINE),
                    note(120.0, 120.0, 68, 0.0, WaveType.SINE),
                    note(96.0 * p, 46.0 * p, 92, 0.30, WaveType.SINE)
                )
            )
        }
        val voice = if (clampedPan != 0f) rawVoice.copy(pan = clampedPan) else rawVoice
        pendingVoices.offer(voice)
        ensureRunning()
    }

    fun release() {
        engineJob?.cancel()
        engineJob = null
        pendingVoices.clear()
        activeVoices.clear()
    }

    private fun note(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Double,
        waveform: WaveType,
        noiseAmount: Double = 0.0
    ): SfxNote = SfxNote(
        startHz = startHz,
        endHz = endHz,
        durationSamples = (sampleRate * durationMs) / 1000,
        volume = volume,
        waveform = waveform,
        noiseAmount = noiseAmount
    )

    private fun midiToHz(midi: Int): Double = 440.0 * Math.pow(2.0, (midi - 69) / 12.0)

    private fun ensureRunning() {
        val needsAudio = appInForeground && (musicEnabled || sfxEnabled || voicesEnabled)
        if (needsAudio && engineJob?.isActive != true) {
            startMixerLoop()
        } else if (!needsAudio && engineJob?.isActive == true) {
            engineJob?.cancel()
            engineJob = null
            pendingVoices.clear()
        }
    }

    private fun startMixerLoop() {
        engineJob?.cancel()
        engineJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSamples * 8)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(maxOf(minBuf, chunkSamples * 8))
                    .build()

                track.play()

                // Interleaved stereo PCM buffer (L, R, L, R, ...)
                val pcm = ShortArray(chunkSamples * 2)
                val rng = Random(1337)
                var musicStep = 0
                var sampleInStep = 0
                var bassPhase = 0.0
                var leadPhase = 0.0
                val chordPhases = DoubleArray(3)
                var rainFilterL = 0.0
                var rainFilterR = 0.0
                var sirenLfoPhase = 0.0
                var sirenCarrierPhase = 0.0
                var heartbeatSampleAcc = 0
                var currentTension = 0.0
                var currentPan = 0.0

                var currentDuckGain = 1.0

                while (isActive && appInForeground && (musicEnabled || sfxEnabled || voicesEnabled)) {
                    // Drain newly queued SFX/Voice voices into active list (cap polyphony at 12)
                    while (true) {
                        val next = pendingVoices.poll() ?: break
                        if (activeVoices.size >= 12) activeVoices.removeAt(0)
                        activeVoices.add(next)
                    }
                    val targetDuck = if (System.currentTimeMillis() < duckUntilMs) 0.36 else 1.0
                    currentDuckGain += (targetDuck - currentDuckGain) * 0.22

                    val targetTension = proximityTension.toDouble()
                    val targetPan = proximityPan.toDouble()
                    currentTension += (targetTension - currentTension) * 0.18
                    currentPan += (targetPan - currentPan) * 0.22
                    val chaserTone = proximityChaserTone

                    val currentMood = mood
                    val tensionBpmBoost = if (currentMood == MusicMood.CITY_CHASE || currentMood == MusicMood.BOSS_BATTLE) {
                        currentTension * 16.0
                    } else {
                        0.0
                    }
                    val bpm = when (currentMood) {
                        MusicMood.LOBBY_HOME -> 102.0
                        MusicMood.CITY_CHASE -> 128.0 * speedScale + (if (caroTense) 7.0 else 0.0) + tensionBpmBoost
                        MusicMood.BOSS_BATTLE -> 144.0 * speedScale + (if (caroTense) 8.0 else 0.0) + tensionBpmBoost
                        MusicMood.GROUNDED_CHORE -> 118.0
                        MusicMood.GAME_OVER -> 88.0
                    }
                    val samplesPerStep = ((sampleRate * (60.0 / bpm / 2.0)).toInt()).coerceIn(1400, 12000)

                    for (i in 0 until chunkSamples) {
                        var leftMix = 0.0
                        var rightMix = 0.0

                        // --- 1. Procedural Background Music Synthesis ---
                        if (musicEnabled) {
                            if (sampleInStep >= samplesPerStep) {
                                sampleInStep = 0
                                musicStep++
                            }
                            val stepT = sampleInStep.toDouble() / sampleRate
                            val normT = sampleInStep.toDouble() / samplesPerStep
                            val attack = (normT / 0.035).coerceAtMost(1.0)

                            val idx32 = musicStep % 32
                            val idx16 = musicStep % 16
                            val bar8 = idx32 / 4

                            val bassMidi = when (currentMood) {
                                MusicMood.LOBBY_HOME -> cozyBass[idx32]
                                MusicMood.CITY_CHASE -> chaseBass[idx32]
                                MusicMood.BOSS_BATTLE -> bossBass[idx32]
                                MusicMood.GROUNDED_CHORE -> choreBass[idx32]
                                MusicMood.GAME_OVER -> gameOverBass[idx16]
                            }
                            val leadMidi = when (currentMood) {
                                MusicMood.LOBBY_HOME -> cozyLead[idx32]
                                MusicMood.CITY_CHASE -> {
                                    val base = chaseLead[idx32]
                                    if (base > 0 && caroTense && idx32 % 4 == 3) base + 2 else base
                                }
                                MusicMood.BOSS_BATTLE -> {
                                    val base = bossLead[idx32]
                                    if (base > 0 && caroTense && idx32 % 2 == 1) base + 1 else base
                                }
                                MusicMood.GROUNDED_CHORE -> choreLead[idx32]
                                MusicMood.GAME_OVER -> gameOverLead[idx16]
                            }
                            val chord = when (currentMood) {
                                MusicMood.LOBBY_HOME -> cozyChords[bar8]
                                MusicMood.CITY_CHASE -> chaseChords[bar8]
                                MusicMood.BOSS_BATTLE -> bossChords[bar8]
                                MusicMood.GROUNDED_CHORE -> chaseChords[bar8 % 4]
                                MusicMood.GAME_OVER -> cozyChords[idx16 / 4]
                            }

                            var musicSample = 0.0

                            // Warm Bass
                            if (bassMidi > 0) {
                                val bassHz = midiToHz(bassMidi)
                                bassPhase += 2.0 * PI * bassHz / sampleRate
                                if (bassPhase > 2.0 * PI) bassPhase -= 2.0 * PI
                                val env = attack * exp(-3.4 * normT)
                                musicSample += (sin(bassPhase) + 0.25 * sin(bassPhase * 2.0)) * env * 0.24
                            }

                            // Rhodes-like Electric Piano Chords
                            val playChord = (idx32 % 4 == 0) || ((currentMood == MusicMood.CITY_CHASE || currentMood == MusicMood.BOSS_BATTLE) && idx32 % 4 == 2)
                            if (playChord) {
                                val env = attack * exp(-3.8 * normT)
                                var cSum = 0.0
                                for (c in 0 until 3) {
                                    val cHz = midiToHz(chord[c])
                                    chordPhases[c] += 2.0 * PI * cHz / sampleRate
                                    if (chordPhases[c] > 2.0 * PI) chordPhases[c] -= 2.0 * PI
                                    cSum += sin(chordPhases[c]) + 0.14 * sin(chordPhases[c] * 3.0)
                                }
                                musicSample += (cSum / 3.0) * env * 0.18
                            }

                            // Playful Bell/Marimba Lead Melody
                            if (leadMidi > 0) {
                                val leadHz = midiToHz(leadMidi)
                                leadPhase += 2.0 * PI * leadHz / sampleRate
                                if (leadPhase > 2.0 * PI) leadPhase -= 2.0 * PI
                                val env = attack * exp(-4.6 * normT)
                                val tone = sin(leadPhase) * 0.74 + sin(leadPhase * 2.0) * 0.18 + sin(leadPhase * 3.0) * 0.08
                                val vol = if (currentMood == MusicMood.CITY_CHASE || currentMood == MusicMood.BOSS_BATTLE) 0.22 else 0.15
                                musicSample += tone * env * vol
                            }

                            // Soft Kick & Snare/Shaker Drums
                            val hasKick = when (currentMood) {
                                MusicMood.CITY_CHASE -> idx32 % 4 == 0 || (caroTense && idx32 % 4 == 2)
                                MusicMood.BOSS_BATTLE -> idx32 % 2 == 0
                                MusicMood.LOBBY_HOME -> idx32 % 8 == 0
                                MusicMood.GROUNDED_CHORE -> idx32 % 4 == 0
                                MusicMood.GAME_OVER -> false
                            }
                            if (hasKick && stepT < 0.085) {
                                val kickEnv = exp(-34.0 * stepT)
                                val kickFreq = 130.0 * exp(-22.0 * stepT) + 46.0
                                musicSample += sin(2.0 * PI * kickFreq * stepT) * kickEnv * 0.24
                            }

                            val hasSnare = (currentMood == MusicMood.CITY_CHASE && idx32 % 8 == 4) ||
                                (currentMood == MusicMood.BOSS_BATTLE && idx32 % 4 == 2)
                            if (hasSnare && stepT < 0.065) {
                                val snareEnv = exp(-48.0 * stepT)
                                musicSample += ((rng.nextDouble() * 2.0 - 1.0) * 0.7 + sin(2.0 * PI * 195.0 * stepT) * 0.3) * snareEnv * 0.14
                            }

                            val hasHat = when (currentMood) {
                                MusicMood.CITY_CHASE -> idx32 % 2 == 1 || caroTense
                                MusicMood.BOSS_BATTLE -> true
                                MusicMood.LOBBY_HOME -> idx32 % 4 == 2
                                MusicMood.GROUNDED_CHORE -> idx32 % 2 == 1
                                MusicMood.GAME_OVER -> false
                            }
                            if (hasHat && stepT < 0.028) {
                                val hatEnv = exp(-105.0 * stepT)
                                musicSample += (rng.nextDouble() * 2.0 - 1.0) * hatEnv * 0.055
                            }

                            val musicOut = musicSample * 0.62 * currentDuckGain
                            leftMix += musicOut
                            rightMix += musicOut
                            sampleInStep++
                        }

                        // --- 2. Polyphonic Spatialized Sound Effects & Cartoon Voice Mixing ---
                        if ((sfxEnabled || voicesEnabled) && activeVoices.isNotEmpty()) {
                            var vIdx = activeVoices.size - 1
                            while (vIdx >= 0) {
                                val voice = activeVoices[vIdx]
                                val curNote = voice.notes[voice.noteIndex]
                                val isFormantVoice = curNote.waveform == WaveType.FORMANT_VOICE
                                val voiceAllowed = if (isFormantVoice) voicesEnabled else sfxEnabled
                                val progress = voice.sampleInNote.toDouble() / curNote.durationSamples.coerceAtLeast(1)
                                val baseFreq = curNote.startHz + (curNote.endHz - curNote.startHz) * progress
                                val freq = if (curNote.vibratoHz > 0.0) {
                                    val tSec = voice.sampleInNote.toDouble() / sampleRate
                                    baseFreq * (1.0 + 0.025 * sin(2.0 * PI * curNote.vibratoHz * tSec))
                                } else {
                                    baseFreq
                                }
                                voice.phase += 2.0 * PI * freq / sampleRate
                                if (voice.phase > 2.0 * PI) voice.phase -= 2.0 * PI

                                val env = when {
                                    progress < 0.08 -> progress / 0.08
                                    progress > 0.72 -> (1.0 - progress) / 0.28
                                    else -> 1.0
                                }.coerceIn(0.0, 1.0)

                                if (voiceAllowed && curNote.volume > 0.0) {
                                    val rawWave = when (curNote.waveform) {
                                        WaveType.SINE -> sin(voice.phase)
                                        WaveType.BELL -> sin(voice.phase) * 0.72 + sin(voice.phase * 2.0) * 0.20 + sin(voice.phase * 3.0) * 0.08
                                        WaveType.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(voice.phase))
                                        WaveType.SQUARE_SOFT -> tanh(sin(voice.phase) * 2.4)
                                        WaveType.FORMANT_VOICE -> {
                                            val tSec = voice.sampleInNote.toDouble() / sampleRate
                                            // Glottal buzz modulated by two vocal tract vowel formants (F1 + F2)
                                            val glottal = 0.55 * sin(voice.phase) + 0.30 * sin(voice.phase * 2.0) + 0.15 * sin(voice.phase * 3.0)
                                            val f1Wave = sin(2.0 * PI * curNote.formant1Hz * tSec)
                                            val f2Wave = sin(2.0 * PI * curNote.formant2Hz * tSec)
                                            val glottalGate = 0.5 + 0.5 * sin(voice.phase)
                                            tanh((glottal * 0.55 + (f1Wave * 0.42 + f2Wave * 0.24) * glottalGate) * 1.45)
                                        }
                                    }
                                    val noise = if (curNote.noiseAmount > 0.0) (rng.nextDouble() * 2.0 - 1.0) * curNote.noiseAmount else 0.0
                                    val sampleVal = (rawWave + noise) * env * curNote.volume
                                    val pNorm = voice.pan.toDouble().coerceIn(-1.0, 1.0)
                                    val gainL = (1.0 - pNorm * 0.48).coerceIn(0.42, 1.32)
                                    val gainR = (1.0 + pNorm * 0.48).coerceIn(0.42, 1.32)
                                    leftMix += sampleVal * gainL
                                    rightMix += sampleVal * gainR
                                }

                                voice.sampleInNote++
                                if (voice.sampleInNote >= curNote.durationSamples) {
                                    voice.noteIndex++
                                    voice.sampleInNote = 0
                                    if (voice.noteIndex >= voice.notes.size) {
                                        activeVoices.removeAt(vIdx)
                                    }
                                }
                                vIdx--
                            }
                        } else if (!sfxEnabled && !voicesEnabled && activeVoices.isNotEmpty()) {
                            activeVoices.clear()
                        }

                        // --- 3. Enveloping Stereo Proximity Tension Bed (Dynamic Siren + Heartbeat) ---
                        if (sfxEnabled && currentTension > 0.30 && (currentMood == MusicMood.CITY_CHASE || currentMood == MusicMood.BOSS_BATTLE)) {
                            val tensionNorm = ((currentTension - 0.30) / 0.70).coerceIn(0.0, 1.0)
                            // Chaser-specific stereo sweeping siren swell
                            val lfoHz = 0.85 + tensionNorm * 1.95
                            sirenLfoPhase += 2.0 * PI * lfoHz / sampleRate
                            if (sirenLfoPhase > 2.0 * PI) sirenLfoPhase -= 2.0 * PI
                            val lfoWave = sin(sirenLfoPhase)
                            val sirenHz = when (chaserTone) {
                                1 -> 680.0 + lfoWave * 210.0 // La Nutrióloga: energetic cardio emergency wail
                                2 -> if (lfoWave >= 0.0) 840.0 else 610.0 // La Canívare: urgent school alarm klaxon
                                else -> 590.0 + lfoWave * 180.0 // Caro: WiFi Control patrol cartoon siren
                            }
                            sirenCarrierPhase += 2.0 * PI * sirenHz / sampleRate
                            if (sirenCarrierPhase > 2.0 * PI) sirenCarrierPhase -= 2.0 * PI
                            val sirenTone = sin(sirenCarrierPhase) * 0.72 + sin(sirenCarrierPhase * 2.0) * 0.18
                            val sirenVol = tensionNorm * tensionNorm * 0.135 * currentDuckGain
                            // Subtle stereo rotation around the chaser's actual lane pan!
                            val dynPan = (currentPan + sin(sirenLfoPhase * 0.5) * 0.32).coerceIn(-1.0, 1.0)
                            leftMix += sirenTone * sirenVol * (1.0 - dynPan * 0.45)
                            rightMix += sirenTone * sirenVol * (1.0 + dynPan * 0.45)

                            // Accelerating double-thump heartbeat pulse at high danger
                            if (currentTension > 0.42) {
                                val hbNorm = ((currentTension - 0.42) / 0.58).coerceIn(0.0, 1.0)
                                val hbBpm = 88.0 + hbNorm * 72.0
                                val hbPeriodSamples = ((sampleRate * 60.0) / hbBpm).toInt().coerceAtLeast(4500)
                                heartbeatSampleAcc = (heartbeatSampleAcc + 1) % hbPeriodSamples
                                val tBeat = heartbeatSampleAcc.toDouble() / sampleRate
                                var hbSample = 0.0
                                if (tBeat < 0.075) {
                                    hbSample = sin(2.0 * PI * (72.0 - 180.0 * tBeat).coerceAtLeast(44.0) * tBeat) * exp(-34.0 * tBeat)
                                } else if (tBeat in 0.135..0.210) {
                                    val t2 = tBeat - 0.135
                                    hbSample = sin(2.0 * PI * (64.0 - 150.0 * t2).coerceAtLeast(40.0) * t2) * exp(-38.0 * t2) * 0.78
                                }
                                val hbOut = hbSample * (0.14 + hbNorm * 0.16) * currentDuckGain
                                leftMix += hbOut
                                rightMix += hbOut
                            }
                        }

                        // --- 4. Subtle Soft-Filtered Stereo Rain Ambience Bed ---
                        val rainLvl = rainAmbienceLevel
                        if (sfxEnabled && rainLvl > 0.02f) {
                            val whiteL = rng.nextDouble() * 2.0 - 1.0
                            val whiteR = rng.nextDouble() * 2.0 - 1.0
                            rainFilterL = rainFilterL * 0.84 + whiteL * 0.16
                            rainFilterR = rainFilterR * 0.84 + whiteR * 0.16
                            leftMix += rainFilterL * rainLvl * 0.12
                            rightMix += rainFilterR * rainLvl * 0.12
                        }

                        // Soft-limit each stereo channel with tanh so overlapping music + SFX + sirens never clip
                        val limitedL = tanh(leftMix * 1.15)
                        val limitedR = tanh(rightMix * 1.15)
                        val outIdx = i * 2
                        pcm[outIdx] = (limitedL * 14500.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                        pcm[outIdx + 1] = (limitedR * 14500.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }

                    val written = track.write(pcm, 0, pcm.size)
                    if (written < 0) break
                }
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/muted environments
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                }
            }
        }
    }
}

private data class Quad(
    val a: Double,
    val b: Double,
    val c: Int,
    val d: Double
)
