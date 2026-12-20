package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.game.AccessoryStyle
import com.example.game.FamilyCharacter
import com.example.game.GameUiState
import com.example.game.OutfitStyle
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.screens.CityRunnerScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.CarreraWiFiTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `render all realistic 3d characters in chase and front views without crashing`() {
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                for (character in FamilyCharacter.entries) {
                    AnimatedRunnerFigure(
                        character = character,
                        runPhase = 1.2f,
                        leanTilt = 0.5f,
                        jumpHeight = 0.15f,
                        isSliding = false,
                        outfitStyle = OutfitStyle.SUPER_HERO,
                        accessoryStyle = AccessoryStyle.GOLDEN_CROWN,
                        shieldActive = true,
                        chasePerspective = true
                    )
                    AnimatedRunnerFigure(
                        character = character,
                        runPhase = 2.4f,
                        leanTilt = -0.3f,
                        jumpHeight = 0f,
                        isSliding = true,
                        outfitStyle = OutfitStyle.ORIGINAL,
                        accessoryStyle = AccessoryStyle.COOL_SHADES,
                        chasePerspective = false
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `render lobby and city runner screens without crashing`() {
        val sampleState = GameUiState(
            selectedRunner = FamilyCharacter.GIULY,
            speedBoostSec = 3.5f,
            shieldSec = 4.0f
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                LobbyScreen(
                    state = sampleState,
                    onSelectRunner = {},
                    onSelectWeather = {},
                    onStartGame = {},
                    onOpenShop = {},
                    onOpenMissions = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onToggleVoices = {}
                )
                CityRunnerScreen(
                    state = sampleState,
                    onMoveLeft = {},
                    onMoveRight = {},
                    onJump = {},
                    onSlide = {},
                    onPlayfieldTap = {},
                    onSwitchRunner = {},
                    onActivateAbility = {},
                    onEnterHomeShelter = {},
                    onCycleWeather = {},
                    onPause = {},
                    onToggleSound = {},
                    onToggleMusic = {}
                )
            }
        }
        composeTestRule.waitForIdle()
    }
}
