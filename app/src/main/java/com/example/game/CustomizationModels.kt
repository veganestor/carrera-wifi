package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan

enum class OutfitStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val price: Int,
    val previewColor: Color,
    val hasCape: Boolean = false,
    val exclusiveAchievementHint: String? = null
) {
    ORIGINAL(
        id = "outfit_original",
        displayName = "Clásico",
        subtitle = "Look original de la familia",
        price = 0,
        previewColor = Color(0xFF8D99AE)
    ),
    NEON_GAMER(
        id = "outfit_neon_gamer",
        displayName = "Gamer Neón",
        subtitle = "Buzo gamer con luces 5G",
        price = 50,
        previewColor = WifiCyan
    ),
    PAJAMA_COZY(
        id = "outfit_pajama",
        displayName = "Pijama Pro",
        subtitle = "Súper cómodo para cama y TV",
        price = 60,
        previewColor = Color(0xFFB388FF)
    ),
    SPORT_PRO(
        id = "outfit_sport",
        displayName = "Runner Pro",
        subtitle = "Conjunto deportivo de barrio",
        price = 75,
        previewColor = EnergyHigh
    ),
    SUPER_HERO(
        id = "outfit_superhero",
        displayName = "Súper Capa",
        subtitle = "Traje heroico con capa al viento",
        price = 95,
        previewColor = SunsetCoral,
        hasCape = true
    ),
    GALAXY_VIP(
        id = "outfit_galaxy",
        displayName = "Galaxia 5G",
        subtitle = "Edición estelar dorada",
        price = 130,
        previewColor = BerryMom,
        hasCape = true
    ),
    CYBER_NINJA(
        id = "outfit_cyber_ninja",
        displayName = "Ninja 5G",
        subtitle = "Sigilo cibernético anti-Caro",
        price = 0,
        previewColor = Color(0xFF00E676),
        exclusiveAchievementHint = "Logro: Coleccionista 5G"
    ),
    WIFI_WIZARD(
        id = "outfit_wifi_wizard",
        displayName = "Mago del WiFi",
        subtitle = "Túnica mística con capa 5G",
        price = 0,
        previewColor = Color(0xFF00D4FF),
        hasCape = true,
        exclusiveAchievementHint = "Logro: Adicto al WiFi"
    ),
    GOLDEN_CHAMPION(
        id = "outfit_golden_champion",
        displayName = "Campeón Dorado",
        subtitle = "Chaqueta real y capa de leyenda",
        price = 0,
        previewColor = MangoGold,
        hasCape = true,
        exclusiveAchievementHint = "Logro: Leyenda del Barrio"
    );

    val isAchievementExclusive: Boolean
        get() = exclusiveAchievementHint != null

    companion object {
        fun fromId(id: String?): OutfitStyle = entries.firstOrNull { it.id == id } ?: ORIGINAL
    }
}

enum class AccessoryStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val price: Int,
    val previewColor: Color
) {
    NONE(
        id = "acc_none",
        displayName = "Ninguno",
        subtitle = "Sin accesorio extra",
        price = 0,
        previewColor = Color(0xFF7B819A)
    ),
    COOL_SHADES(
        id = "acc_shades",
        displayName = "Lentes Facha",
        subtitle = "Gafas oscuras con brillo 3D",
        price = 40,
        previewColor = WifiCyan
    ),
    BASEBALL_CAP(
        id = "acc_cap",
        displayName = "Gorra Urbana",
        subtitle = "Visera lista para correr",
        price = 45,
        previewColor = SunsetCoral
    ),
    STAR_HEADBAND(
        id = "acc_star_band",
        displayName = "Vincha Estrella",
        subtitle = "Brillo estelar en movimiento",
        price = 50,
        previewColor = MangoGold
    ),
    GAMER_HEADSET(
        id = "acc_headset",
        displayName = "Auriculares 5G",
        subtitle = "Sonido pro sin escuchar retos",
        price = 60,
        previewColor = Color(0xFF9C27B0)
    ),
    TURBO_BANDANA(
        id = "acc_bandana",
        displayName = "Cinta Turbo",
        subtitle = "Cinta ninja con colas al viento",
        price = 65,
        previewColor = EnergyHigh
    ),
    GOLDEN_CROWN(
        id = "acc_crown",
        displayName = "Corona WiFi",
        subtitle = "Realeza absoluta del barrio",
        price = 90,
        previewColor = MangoGold
    );

    companion object {
        fun fromId(id: String?): AccessoryStyle = entries.firstOrNull { it.id == id } ?: NONE
    }
}

data class CharacterLoadout(
    val outfit: OutfitStyle = OutfitStyle.ORIGINAL,
    val accessory: AccessoryStyle = AccessoryStyle.NONE
)
