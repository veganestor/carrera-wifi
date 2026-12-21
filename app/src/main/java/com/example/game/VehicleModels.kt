package com.example.game

import androidx.compose.ui.graphics.Color

enum class EscapeVehicleType(
    val id: String,
    val owner: FamilyCharacter,
    val displayName: String,
    val shortLabel: String,
    val emoji: String,
    val tagline: String,
    val description: String,
    val baseDurationSec: Float,
    val baseCooldownSec: Float,
    val baseSpeedMultiplier: Float,
    val baseLaneAgilityMultiplier: Float,
    val baseArmorHits: Int,
    val maxArmorHitsCap: Int,
    val energyRecoveryOnSkillSec: Float,
    val accentColor: Color,
    val secondaryColor: Color
) {
    ELECTRIC_SCOOTER(
        id = "electric_scooter",
        owner = FamilyCharacter.GIULY,
        displayName = "Monopatín Eléctrico",
        shortLabel = "Monopatín",
        emoji = "🛴",
        tagline = "Aceleración eléctrica y zigzag ultrarrápido",
        description = "Alta velocidad punta, cambios de carril relámpago y estela eléctrica. Consumo progresivo de batería.",
        baseDurationSec = 8.0f,
        baseCooldownSec = 17.5f,
        baseSpeedMultiplier = 1.34f,
        baseLaneAgilityMultiplier = 1.65f,
        baseArmorHits = 0,
        maxArmorHitsCap = 1,
        energyRecoveryOnSkillSec = 0f,
        accentColor = Color(0xFFFF6D5A),
        secondaryColor = Color(0xFF00E5FF)
    ),
    BICYCLE(
        id = "bicycle",
        owner = FamilyCharacter.LUDMA,
        displayName = "Bicicleta Urbana",
        shortLabel = "Bicicleta",
        emoji = "🚲",
        tagline = "Pedaleo ágil y recarga por maniobras",
        description = "Excelente maniobrabilidad para esquivar obstáculos. Recupera batería y energía con esquives hábiles y coleccionables.",
        baseDurationSec = 12.0f,
        baseCooldownSec = 15.5f,
        baseSpeedMultiplier = 1.18f,
        baseLaneAgilityMultiplier = 1.38f,
        baseArmorHits = 0,
        maxArmorHitsCap = 1,
        energyRecoveryOnSkillSec = 1.25f,
        accentColor = Color(0xFF43A047),
        secondaryColor = Color(0xFFAEEA00)
    ),
    COMPACT_CAR(
        id = "compact_car",
        owner = FamilyCharacter.NESTOR,
        displayName = "Automóvil Compacto",
        shortLabel = "Auto",
        emoji = "🚗",
        tagline = "Parachoques protector y gran empuje",
        description = "Velocidad elevada y atraviesa obstáculos bajos menores sin perder la partida. Cambios de carril más pesados.",
        baseDurationSec = 10.0f,
        baseCooldownSec = 20.0f,
        baseSpeedMultiplier = 1.28f,
        baseLaneAgilityMultiplier = 0.78f,
        baseArmorHits = 2,
        maxArmorHitsCap = 4,
        energyRecoveryOnSkillSec = 0f,
        accentColor = Color(0xFF1E88E5),
        secondaryColor = Color(0xFF90CAF9)
    );

    companion object {
        fun forRunner(character: FamilyCharacter): EscapeVehicleType? =
            entries.firstOrNull { it.owner == character }

        fun fromId(id: String?): EscapeVehicleType? =
            entries.firstOrNull { it.id == id }
    }
}

enum class VehicleUpgradeStat(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val maxLevel: Int = 3
) {
    ENERGY_CAPACITY(
        id = "energy",
        title = "Capacidad de Energía",
        emoji = "🔋",
        description = "+1.5s de duración activa por nivel"
    ),
    RECHARGE_SPEED(
        id = "recharge",
        title = "Recarga Rápida",
        emoji = "⚡",
        description = "-2.0s de enfriamiento por nivel"
    ),
    ACCELERATION(
        id = "accel",
        title = "Aceleración",
        emoji = "🚀",
        description = "+6% de velocidad máxima por nivel"
    ),
    HANDLING(
        id = "handling",
        title = "Maniobrabilidad",
        emoji = "🎯",
        description = "+14% de agilidad en carriles por nivel"
    ),
    PROTECTION(
        id = "protection",
        title = "Protección",
        emoji = "🛡️",
        description = "Refuerza defensa ante obstáculos menores"
    );

    fun costForNextLevel(currentLevel: Int): Int? {
        return when (currentLevel) {
            0 -> 45
            1 -> 90
            2 -> 150
            else -> null
        }
    }
}

enum class VehicleSkinStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val price: Int,
    val primaryColor: Color?,
    val accentColor: Color?,
    val glowColor: Color
) {
    CLASSIC(
        id = "vskin_classic",
        displayName = "Clásico",
        subtitle = "Estilo original del personaje",
        price = 0,
        primaryColor = null,
        accentColor = null,
        glowColor = Color(0xFF80DEEA)
    ),
    NEON_PULSE(
        id = "vskin_neon",
        displayName = "Neón Turbo",
        subtitle = "Chasis cian con luces magenta",
        price = 75,
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFFF2E93),
        glowColor = Color(0xFF00E5FF)
    ),
    GOLDEN_TURBO(
        id = "vskin_gold",
        displayName = "Dorado Pro",
        subtitle = "Acabado metálico de campeón",
        price = 120,
        primaryColor = Color(0xFFFFC107),
        accentColor = Color(0xFFFF6F00),
        glowColor = Color(0xFFFFE082)
    ),
    GALAXY_CHROME(
        id = "vskin_galaxy",
        displayName = "Galaxia 5G",
        subtitle = "Cromado violeta con destellos",
        price = 160,
        primaryColor = Color(0xFF7C4DFF),
        accentColor = Color(0xFF18FFFF),
        glowColor = Color(0xFFB388FF)
    );

    companion object {
        fun fromId(id: String?): VehicleSkinStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

data class VehicleUpgradeState(
    val vehicle: EscapeVehicleType,
    val energyLevel: Int = 0,
    val rechargeLevel: Int = 0,
    val accelerationLevel: Int = 0,
    val handlingLevel: Int = 0,
    val protectionLevel: Int = 0,
    val equippedSkin: VehicleSkinStyle = VehicleSkinStyle.CLASSIC
) {
    fun levelFor(stat: VehicleUpgradeStat): Int = when (stat) {
        VehicleUpgradeStat.ENERGY_CAPACITY -> energyLevel
        VehicleUpgradeStat.RECHARGE_SPEED -> rechargeLevel
        VehicleUpgradeStat.ACCELERATION -> accelerationLevel
        VehicleUpgradeStat.HANDLING -> handlingLevel
        VehicleUpgradeStat.PROTECTION -> protectionLevel
    }.coerceIn(0, stat.maxLevel)

    fun withIncremented(stat: VehicleUpgradeStat): VehicleUpgradeState = when (stat) {
        VehicleUpgradeStat.ENERGY_CAPACITY -> copy(energyLevel = (energyLevel + 1).coerceAtMost(stat.maxLevel))
        VehicleUpgradeStat.RECHARGE_SPEED -> copy(rechargeLevel = (rechargeLevel + 1).coerceAtMost(stat.maxLevel))
        VehicleUpgradeStat.ACCELERATION -> copy(accelerationLevel = (accelerationLevel + 1).coerceAtMost(stat.maxLevel))
        VehicleUpgradeStat.HANDLING -> copy(handlingLevel = (handlingLevel + 1).coerceAtMost(stat.maxLevel))
        VehicleUpgradeStat.PROTECTION -> copy(protectionLevel = (protectionLevel + 1).coerceAtMost(stat.maxLevel))
    }

    val effectiveDurationSec: Float
        get() = vehicle.baseDurationSec + energyLevel * 1.5f

    val effectiveCooldownSec: Float
        get() = (vehicle.baseCooldownSec - rechargeLevel * 2.0f).coerceAtLeast(8.0f)

    val effectiveSpeedMultiplier: Float
        get() = vehicle.baseSpeedMultiplier + accelerationLevel * 0.06f

    val effectiveLaneAgilityMultiplier: Float
        get() = vehicle.baseLaneAgilityMultiplier * (1f + handlingLevel * 0.14f)

    /**
     * Balanced protection:
     * - Compact Car starts with 2 minor low-obstacle armor charges and reaches max 4 at Lv.2+.
     * - Scooter & Bicycle gain 1 emergency minor-obstacle deflect charge only at Protection Lv.3.
     * High barriers, Dead Zones, and Boss hazards are NEVER auto-negated.
     */
    val effectiveArmorHits: Int
        get() = when (vehicle) {
            EscapeVehicleType.COMPACT_CAR ->
                (vehicle.baseArmorHits + protectionLevel).coerceAtMost(vehicle.maxArmorHitsCap)
            EscapeVehicleType.ELECTRIC_SCOOTER, EscapeVehicleType.BICYCLE ->
                if (protectionLevel >= 3) 1 else 0
        }

    /** Reduces energy/distance penalty slightly on obstacle impacts (max 36%, never full immunity). */
    val impactPenaltyMultiplier: Float
        get() = (1f - protectionLevel * 0.12f).coerceAtLeast(0.64f)

    val resolvedPrimaryColor: Color
        get() = equippedSkin.primaryColor ?: vehicle.accentColor

    val resolvedAccentColor: Color
        get() = equippedSkin.accentColor ?: vehicle.secondaryColor
}

enum class VehicleRidePhase {
    INACTIVE,
    MOUNTING,
    RIDING,
    DISMOUNTING
}

data class ActiveVehicleRuntimeState(
    val vehicle: EscapeVehicleType? = null,
    val phase: VehicleRidePhase = VehicleRidePhase.INACTIVE,
    val transitionProgress: Float = 0f, // 0f (on foot) -> 1f (fully mounted)
    val energyPercent: Float = 0f, // 0f..100f
    val remainingSec: Float = 0f,
    val maxDurationSec: Float = 0f,
    val armorHitsRemaining: Int = 0,
    val armorHitsMax: Int = 0,
    val elapsedRidingSec: Float = 0f
) {
    val isActiveOrTransitioning: Boolean
        get() = vehicle != null && phase != VehicleRidePhase.INACTIVE

    val isRiding: Boolean
        get() = vehicle != null && phase == VehicleRidePhase.RIDING

    val canManualDismount: Boolean
        get() = isRiding && elapsedRidingSec >= 0.65f
}
