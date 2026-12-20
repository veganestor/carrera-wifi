package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan

enum class CharacterAbility(
    val owner: FamilyCharacter,
    val displayName: String,
    val shortButtonLabel: String,
    val emoji: String,
    val description: String,
    val durationSec: Float,
    val cooldownSec: Float,
    val accentColor: Color
) {
    STEALTH_MODE(
        owner = FamilyCharacter.GIULY,
        displayName = "Modo Sigilo",
        shortButtonLabel = "SIGILO",
        emoji = "👻",
        description = "Vuélvete invisible para Caro y atraviesa obstáculos sin perder energía.",
        durationSec = 5.0f,
        cooldownSec = 16.0f,
        accentColor = Color(0xFFB388FF)
    ),
    WIFI_MAGNET(
        owner = FamilyCharacter.LUDMA,
        displayName = "Imán 5G",
        shortButtonLabel = "IMÁN 5G",
        emoji = "🧲",
        description = "Atrae celulares y power-ups de los 3 carriles mientras recargas energía.",
        durationSec = 6.0f,
        cooldownSec = 15.0f,
        accentColor = EnergyHigh
    ),
    COFFEE_BOOST(
        owner = FamilyCharacter.NESTOR,
        displayName = "Café Turbo",
        shortButtonLabel = "CAFÉ",
        emoji = "☕",
        description = "Shot de café: +22 energía al instante, velocidad turbo y destruye obstáculos.",
        durationSec = 5.5f,
        cooldownSec = 16.0f,
        accentColor = MangoGold
    );

    companion object {
        fun forCharacter(character: FamilyCharacter): CharacterAbility? = when (character) {
            FamilyCharacter.GIULY -> STEALTH_MODE
            FamilyCharacter.LUDMA -> WIFI_MAGNET
            FamilyCharacter.NESTOR -> COFFEE_BOOST
            FamilyCharacter.CARO -> null
        }
    }
}
