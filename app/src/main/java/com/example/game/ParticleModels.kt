package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ParticleShape {
    CIRCLE_GLOW,
    SPARK_STREAK,
    SHIELD_SHARD,
    SHOCKWAVE_RING,
    WIFI_ARC
}

data class Particle3D(
    val id: Long,
    val lane: Float,
    val z: Float,
    val altitude: Float = 0.18f,
    val vLane: Float = 0f,
    val vZ: Float = 0f,
    val vAltitude: Float = 0f,
    val gravity: Float = 0f,
    val sizeDp: Float = 10f,
    val color: Color,
    val secondaryColor: Color = Color.White,
    val shape: ParticleShape = ParticleShape.CIRCLE_GLOW,
    val life: Float = 1f,
    val decayRate: Float = 1.6f,
    val rotation: Float = 0f,
    val spin: Float = 0f
)

object ParticleEmitter {

    private var nextId = 1L

    private fun nextParticleId(): Long = nextId++

    /**
     * Vibrant cyan-emerald Wi-Fi signal surge when entering a Wi-Fi zone.
     */
    fun emitWifiZonePickup(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        // Expanding ground shockwave ring
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.02f,
            sizeDp = 56f,
            color = WifiCyan,
            secondaryColor = EnergyHigh,
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 1.75f
        )
        // Rising Wi-Fi signal arcs
        for (i in 0 until 4) {
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + (Random.nextFloat() - 0.5f) * 0.24f,
                z = z + (Random.nextFloat() - 0.5f) * 0.04f,
                altitude = 0.18f + i * 0.12f,
                vLane = (Random.nextFloat() - 0.5f) * 0.35f,
                vZ = -0.04f,
                vAltitude = 0.72f + i * 0.16f,
                gravity = 0.15f,
                sizeDp = 16f + i * 3.5f,
                color = if (i % 2 == 0) WifiCyan else EnergyHigh,
                secondaryColor = Color.White,
                shape = ParticleShape.WIFI_ARC,
                life = 1f,
                decayRate = 1.25f + Random.nextFloat() * 0.3f
            )
        }
        // Swirling luminous energy orbs
        for (i in 0 until 14) {
            val angle = (i / 14f) * (2f * PI.toFloat()) + Random.nextFloat() * 0.35f
            val speed = 0.55f + Random.nextFloat() * 0.85f
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + cos(angle) * 0.12f,
                z = z + sin(angle) * 0.03f,
                altitude = 0.08f + Random.nextFloat() * 0.26f,
                vLane = cos(angle) * speed,
                vZ = sin(angle) * 0.16f,
                vAltitude = 0.65f + Random.nextFloat() * 0.95f,
                gravity = 0.9f,
                sizeDp = 6f + Random.nextFloat() * 6f,
                color = if (i % 3 == 0) EnergyHigh else WifiCyan,
                secondaryColor = Color.White,
                shape = ParticleShape.CIRCLE_GLOW,
                life = 1f,
                decayRate = 1.35f + Random.nextFloat() * 0.55f
            )
        }
        return out
    }

    /**
     * Continuous gentle energy droplets rising while recharging inside a Wi-Fi zone.
     */
    fun emitWifiZoneTrail(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        for (i in 0 until 3) {
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + (Random.nextFloat() - 0.5f) * 0.42f,
                z = z + (Random.nextFloat() - 0.5f) * 0.06f,
                altitude = 0.05f + Random.nextFloat() * 0.16f,
                vLane = (Random.nextFloat() - 0.5f) * 0.22f,
                vZ = 0.12f,
                vAltitude = 0.85f + Random.nextFloat() * 0.45f,
                gravity = 0.1f,
                sizeDp = 5.5f + Random.nextFloat() * 4.5f,
                color = if (i == 0) EnergyHigh else WifiCyan,
                secondaryColor = Color.White,
                shape = if (i == 0 && Random.nextFloat() < 0.45f) ParticleShape.WIFI_ARC else ParticleShape.CIRCLE_GLOW,
                life = 1f,
                decayRate = 1.65f + Random.nextFloat() * 0.45f
            )
        }
        return out
    }

    /**
     * Explosive golden-orange turbo ignition burst when picking up Speed Boost.
     */
    fun emitSpeedBoostPickup(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        // Twin concentric turbo shockwaves
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.05f,
            sizeDp = 66f,
            color = MangoGold,
            secondaryColor = Color(0xFFFF6D00),
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 1.95f
        )
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.22f,
            sizeDp = 46f,
            color = WifiCyan,
            secondaryColor = Color.White,
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 2.25f
        )
        // High-velocity golden & flame sparks streaming outward and backward
        for (i in 0 until 18) {
            val spread = (Random.nextFloat() - 0.5f) * 2.4f
            val isFlame = i % 3 == 0
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + (Random.nextFloat() - 0.5f) * 0.22f,
                z = z + (Random.nextFloat() - 0.5f) * 0.04f,
                altitude = 0.10f + Random.nextFloat() * 0.35f,
                vLane = spread,
                vZ = 0.22f + Random.nextFloat() * 0.55f,
                vAltitude = 0.35f + Random.nextFloat() * 0.85f,
                gravity = 1.5f,
                sizeDp = 9f + Random.nextFloat() * 9f,
                color = when {
                    isFlame -> Color(0xFFFF6D00)
                    i % 4 == 0 -> WifiCyan
                    else -> MangoGold
                },
                secondaryColor = Color.White,
                shape = if (i % 4 == 0) ParticleShape.CIRCLE_GLOW else ParticleShape.SPARK_STREAK,
                life = 1f,
                decayRate = 1.55f + Random.nextFloat() * 0.65f
            )
        }
        return out
    }

    /**
     * Continuous rocket-spark afterburner trail during Turbo Speed Boost or Coffee Boost.
     */
    fun emitSpeedBoostTrail(lane: Float, z: Float, isCoffee: Boolean = false): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        for (i in 0 until 3) {
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + (Random.nextFloat() - 0.5f) * 0.30f,
                z = z + 0.03f,
                altitude = 0.04f + Random.nextFloat() * 0.24f,
                vLane = (Random.nextFloat() - 0.5f) * 0.65f,
                vZ = 0.52f + Random.nextFloat() * 0.42f,
                vAltitude = 0.18f + Random.nextFloat() * 0.40f,
                gravity = 0.85f,
                sizeDp = 7.5f + Random.nextFloat() * 6.5f,
                color = when {
                    isCoffee && i == 0 -> Color(0xFFFFF3E0)
                    i == 0 -> MangoGold
                    i == 1 -> Color(0xFFFF6D00)
                    else -> if (isCoffee) MangoGold else WifiCyan
                },
                secondaryColor = Color.White,
                shape = if (isCoffee && i == 0) ParticleShape.CIRCLE_GLOW else ParticleShape.SPARK_STREAK,
                life = 1f,
                decayRate = 2.15f + Random.nextFloat() * 0.65f
            )
        }
        return out
    }

    /**
     * Crystalline cyan shield activation burst around the runner.
     */
    fun emitShieldPickup(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.26f,
            sizeDp = 58f,
            color = WifiCyan,
            secondaryColor = Color.White,
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 1.9f
        )
        for (i in 0 until 12) {
            val angle = (i / 12f) * (2f * PI.toFloat())
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + cos(angle) * 0.16f,
                z = z + sin(angle) * 0.03f,
                altitude = 0.24f + sin(angle) * 0.14f,
                vLane = cos(angle) * 0.72f,
                vZ = sin(angle) * 0.18f,
                vAltitude = 0.40f + Random.nextFloat() * 0.45f,
                gravity = 0.65f,
                sizeDp = 8f + Random.nextFloat() * 4.5f,
                color = if (i % 2 == 0) WifiCyan else Color(0xFF80F5FF),
                secondaryColor = Color.White,
                shape = ParticleShape.SHIELD_SHARD,
                life = 1f,
                decayRate = 1.55f + Random.nextFloat() * 0.35f,
                rotation = Random.nextFloat() * 360f,
                spin = (Random.nextFloat() - 0.5f) * 340f
            )
        }
        return out
    }

    /**
     * High-impact crystalline shatter & shockwave when the Anti-Caro Shield absorbs an obstacle
     * or deflects Caro at point-blank range!
     */
    fun emitShieldImpact(lane: Float, z: Float, isClutchCaroBlock: Boolean): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        val shardCount = if (isClutchCaroBlock) 22 else 16
        // High-contrast double impact shockwave rings
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.24f,
            sizeDp = if (isClutchCaroBlock) 82f else 68f,
            color = Color.White,
            secondaryColor = WifiCyan,
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 2.05f
        )
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.08f,
            sizeDp = if (isClutchCaroBlock) 72f else 56f,
            color = WifiCyan,
            secondaryColor = Color(0xFF64B5F6),
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 1f,
            decayRate = 1.55f
        )
        // Spinning crystalline glass/energy shards flying out & bouncing on the street
        for (i in 0 until shardCount) {
            val angle = (i.toFloat() / shardCount) * (2f * PI.toFloat()) + Random.nextFloat() * 0.25f
            val radialSpeed = (if (isClutchCaroBlock) 1.35f else 1.05f) + Random.nextFloat() * 1.1f
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + cos(angle) * 0.14f,
                z = z + sin(angle) * 0.04f,
                altitude = 0.24f + Random.nextFloat() * 0.25f,
                vLane = cos(angle) * radialSpeed,
                vZ = sin(angle) * 0.34f + if (isClutchCaroBlock) 0.18f else -0.10f,
                vAltitude = 0.55f + Random.nextFloat() * 1.15f,
                gravity = 2.45f,
                sizeDp = 9f + Random.nextFloat() * 7.5f,
                color = when (i % 3) {
                    0 -> WifiCyan
                    1 -> Color(0xFFB2F5FF)
                    else -> Color(0xFF29B6F6)
                },
                secondaryColor = Color.White,
                shape = ParticleShape.SHIELD_SHARD,
                life = 1f,
                decayRate = 1.18f + Random.nextFloat() * 0.45f,
                rotation = Random.nextFloat() * 360f,
                spin = (if (i % 2 == 0) 1f else -1f) * (220f + Random.nextFloat() * 300f)
            )
        }
        // Electric deflection spark streaks
        for (i in 0 until 10) {
            val angle = Random.nextFloat() * (2f * PI.toFloat())
            out += Particle3D(
                id = nextParticleId(),
                lane = lane,
                z = z,
                altitude = 0.26f,
                vLane = cos(angle) * (1.4f + Random.nextFloat() * 0.9f),
                vZ = sin(angle) * 0.42f,
                vAltitude = 0.45f + Random.nextFloat() * 0.9f,
                gravity = 1.6f,
                sizeDp = 11f + Random.nextFloat() * 6f,
                color = if (i % 2 == 0) Color.White else WifiCyan,
                secondaryColor = MangoGold,
                shape = ParticleShape.SPARK_STREAK,
                life = 1f,
                decayRate = 1.9f + Random.nextFloat() * 0.5f
            )
        }
        return out
    }

    /**
     * Crisp sparkle burst when grabbing a smartphone or Golden 5G phone.
     */
    fun emitPhonePickup(lane: Float, z: Float, isGolden: Boolean): List<Particle3D> {
        val count = if (isGolden) 12 else 6
        val primary = if (isGolden) MangoGold else EnergyHigh
        val secondary = if (isGolden) Color.White else WifiCyan
        val out = mutableListOf<Particle3D>()
        if (isGolden) {
            out += Particle3D(
                id = nextParticleId(),
                lane = lane,
                z = z,
                altitude = 0.22f,
                sizeDp = 50f,
                color = MangoGold,
                secondaryColor = Color.White,
                shape = ParticleShape.SHOCKWAVE_RING,
                life = 1f,
                decayRate = 2.1f
            )
        }
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + Random.nextFloat() * 0.4f
            out += Particle3D(
                id = nextParticleId(),
                lane = lane,
                z = z,
                altitude = 0.22f,
                vLane = cos(angle) * (0.65f + Random.nextFloat() * 0.55f),
                vZ = sin(angle) * 0.14f,
                vAltitude = 0.50f + Random.nextFloat() * 0.65f,
                gravity = 1.5f,
                sizeDp = if (isGolden) 7.5f + Random.nextFloat() * 4.5f else 5.5f + Random.nextFloat() * 3.5f,
                color = if (i % 2 == 0) primary else secondary,
                secondaryColor = Color.White,
                shape = ParticleShape.CIRCLE_GLOW,
                life = 1f,
                decayRate = 1.75f + Random.nextFloat() * 0.5f
            )
        }
        return out
    }

    /**
     * Signature burst when activating a character's special active ability.
     */
    fun emitAbilityBurst(lane: Float, z: Float, ability: CharacterAbility): List<Particle3D> {
        return when (ability) {
            CharacterAbility.COFFEE_BOOST -> emitSpeedBoostPickup(lane, z)
            CharacterAbility.WIFI_MAGNET -> emitWifiZonePickup(lane, z)
            CharacterAbility.STEALTH_MODE -> {
                val out = mutableListOf<Particle3D>()
                val violet = Color(0xFFB388FF)
                out += Particle3D(
                    id = nextParticleId(),
                    lane = lane,
                    z = z,
                    altitude = 0.24f,
                    sizeDp = 64f,
                    color = violet,
                    secondaryColor = WifiCyan,
                    shape = ParticleShape.SHOCKWAVE_RING,
                    life = 1f,
                    decayRate = 1.65f
                )
                for (i in 0 until 14) {
                    val angle = (i / 14f) * (2f * PI.toFloat())
                    out += Particle3D(
                        id = nextParticleId(),
                        lane = lane + cos(angle) * 0.14f,
                        z = z,
                        altitude = 0.15f + Random.nextFloat() * 0.35f,
                        vLane = cos(angle) * 0.85f,
                        vZ = sin(angle) * 0.15f,
                        vAltitude = 0.55f + Random.nextFloat() * 0.65f,
                        gravity = 0.45f,
                        sizeDp = 7f + Random.nextFloat() * 5.5f,
                        color = if (i % 2 == 0) violet else WifiCyan,
                        secondaryColor = Color.White,
                        shape = ParticleShape.CIRCLE_GLOW,
                        life = 1f,
                        decayRate = 1.35f + Random.nextFloat() * 0.45f
                    )
                }
                out
            }
        }
    }

    /**
     * Snappy dust & air-burst puff under the runner's shoes when jumping.
     */
    fun emitJumpTakeoff(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        out += Particle3D(
            id = nextParticleId(),
            lane = lane,
            z = z,
            altitude = 0.02f,
            sizeDp = 36f,
            color = Color.White,
            secondaryColor = WifiCyan,
            shape = ParticleShape.SHOCKWAVE_RING,
            life = 0.85f,
            decayRate = 2.6f
        )
        for (i in 0 until 6) {
            val angle = (i / 6f) * (2f * PI.toFloat())
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + cos(angle) * 0.08f,
                z = z + sin(angle) * 0.02f,
                altitude = 0.04f,
                vLane = cos(angle) * 0.55f,
                vZ = 0.16f + sin(angle) * 0.10f,
                vAltitude = 0.28f + Random.nextFloat() * 0.25f,
                gravity = 1.3f,
                sizeDp = 5.5f + Random.nextFloat() * 3f,
                color = Color(0xFFE7DFD5),
                secondaryColor = Color.White,
                shape = ParticleShape.CIRCLE_GLOW,
                life = 0.9f,
                decayRate = 2.3f
            )
        }
        return out
    }

    /**
     * Low road-friction sparks & dust streaks while sliding under barriers.
     */
    fun emitSlideSparks(lane: Float, z: Float): List<Particle3D> {
        val out = mutableListOf<Particle3D>()
        for (i in 0 until 3) {
            out += Particle3D(
                id = nextParticleId(),
                lane = lane + (Random.nextFloat() - 0.5f) * 0.24f,
                z = z + 0.02f,
                altitude = 0.03f + Random.nextFloat() * 0.05f,
                vLane = (Random.nextFloat() - 0.5f) * 0.6f,
                vZ = 0.45f + Random.nextFloat() * 0.35f,
                vAltitude = 0.18f + Random.nextFloat() * 0.22f,
                gravity = 1.4f,
                sizeDp = 6f + Random.nextFloat() * 4f,
                color = if (i == 0) MangoGold else Color(0xFFE7DFD5),
                secondaryColor = Color.White,
                shape = if (i == 0) ParticleShape.SPARK_STREAK else ParticleShape.CIRCLE_GLOW,
                life = 0.85f,
                decayRate = 2.5f
            )
        }
        return out
    }
}
