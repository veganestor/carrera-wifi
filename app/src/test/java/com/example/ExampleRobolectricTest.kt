package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.audio.FamilyVoiceEngine
import com.example.audio.GameAudioEngine
import com.example.audio.SfxType
import com.example.audio.SynthVoiceContour
import com.example.audio.VoiceBubbleState
import com.example.audio.VoiceReactionEvent
import com.example.data.GamePreferences
import java.io.File
import com.example.game.AccessoryStyle
import com.example.game.ActiveVehicleRuntimeState
import com.example.game.BossBattlePhase
import com.example.game.BossBattleState
import com.example.game.CampaignCatalog
import com.example.game.CharacterAbility
import com.example.game.ChaserSpecialAbility
import com.example.game.ChaserType
import com.example.game.ControlSizeMode
import com.example.game.EntityType
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import com.example.game.GameDifficulty
import com.example.game.GamePhase
import com.example.game.GameRunMode
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.InGameNotificationPopup
import com.example.game.ObstacleTheme
import com.example.game.OutfitStyle
import com.example.game.QuestionChallengeOutcome
import com.example.game.RoadEntity
import com.example.game.StageVictorySummary
import com.example.game.VehicleRidePhase
import com.example.game.VehicleSkinStyle
import com.example.game.VehicleUpgradeStat
import com.example.game.VehicleUpgradeState
import com.example.ui.components.AnimatedChaserFigure
import com.example.ui.components.AnimatedRunnerFigure
import com.example.ui.components.CaroProximityBar
import com.example.ui.components.Perspective3D
import com.example.ui.components.SpriteFrameSelection
import com.example.ui.components.SpriteSheet3DCache
import com.example.ui.components.VoiceReactionBubble
import com.example.ui.components.selectChaserForwardFrame
import com.example.ui.components.selectRunnerForwardFrame
import com.example.ui.screens.CityRunnerScreen
import com.example.ui.screens.CustomizationShopScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GroundedChoreScreen
import com.example.ui.screens.HomeRechargeScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.StageVictoryScreen
import com.example.ui.theme.CarreraWiFiTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun `all 6 3d sprite sheets and 3d portraits are wired and decodable`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(R.drawable.img_portrait_giuly_3d, FamilyCharacter.GIULY.imageRes)
        assertEquals(R.drawable.img_portrait_ludma_3d, FamilyCharacter.LUDMA.imageRes)
        assertEquals(R.drawable.img_portrait_nestor_3d, FamilyCharacter.NESTOR.imageRes)
        assertEquals(R.drawable.img_portrait_caro_3d, FamilyCharacter.CARO.imageRes)
        assertEquals(R.drawable.img_portrait_caro_3d, ChaserType.CARO.portraitRes)
        assertEquals(R.drawable.img_chaser_nutriologa_1797857405506, ChaserType.LA_NUTRIOLOGA.portraitRes)
        assertEquals(R.drawable.img_chaser_canivare_1797857407419, ChaserType.LA_CANIVARE.portraitRes)

        val allSheetIds = (FamilyCharacter.entries.map { it.spriteSheetRes } +
            ChaserType.entries.map { it.spriteSheetRes }).toSet()
        assertEquals("Expected 6 unique 3D sprite sheets", 6, allSheetIds.size)

        for (sheetRes in allSheetIds) {
            val bitmap = SpriteSheet3DCache.getOrLoad(context, sheetRes)
            assertNotNull("Expected sprite sheet $sheetRes to decode cleanly", bitmap)
            assertTrue("Expected positive sprite sheet width", bitmap!!.width >= 2)
            assertTrue("Expected positive sprite sheet height", bitmap.height >= 2)
        }
    }

    @Test
    fun `chaser registry maps each playable runner to the right pursuer with rich thematic content`() {
        assertEquals(ChaserType.LA_NUTRIOLOGA, ChaserType.forRunner(FamilyCharacter.GIULY))
        assertEquals(ChaserType.LA_CANIVARE, ChaserType.forRunner(FamilyCharacter.LUDMA))
        assertEquals(ChaserType.CARO, ChaserType.forRunner(FamilyCharacter.NESTOR))

        val ids = ChaserType.entries.map { it.id }.toSet()
        assertEquals("Every chaser must have a unique id", ChaserType.entries.size, ids.size)

        for (chaser in ChaserType.entries) {
            assertTrue("Missing chase quotes for ${chaser.id}", chaser.chaseQuotes.size >= 5)
            assertTrue("Missing low obstacles for ${chaser.id}", chaser.lowObstacles.isNotEmpty())
            assertTrue("Missing high obstacles for ${chaser.id}", chaser.highObstacles.isNotEmpty())
            assertTrue("Missing grounded activities for ${chaser.id}", chaser.groundedActivities.isNotEmpty())
            assertTrue("Missing signature intro quote for ${chaser.id}", chaser.signatureIntroQuote.isNotBlank())
        }
    }

    @Test
    fun `render all realistic 3d characters and animation states without crashing`() {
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
                        isHitReacting = true,
                        isCelebrating = false,
                        isDodging = true,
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
                        isCelebrating = true,
                        chasePerspective = false
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `render all three chasers in chase, portrait, surging, and frustrated states without crashing`() {
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                for (chaser in ChaserType.entries) {
                    AnimatedChaserFigure(
                        chaser = chaser,
                        runPhase = 1.8f,
                        leanTilt = 0.35f,
                        caroOutfitStyle = OutfitStyle.SUPER_HERO,
                        caroAccessoryStyle = AccessoryStyle.COOL_SHADES,
                        warningAura = true,
                        isSurging = true,
                        isFrustrated = false,
                        entranceProgress = 1f,
                        chasePerspective = true
                    )
                    AnimatedChaserFigure(
                        chaser = chaser,
                        runPhase = 0.9f,
                        leanTilt = -0.2f,
                        warningAura = false,
                        isSurging = false,
                        isFrustrated = true,
                        entranceProgress = 0.7f,
                        chasePerspective = false
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `lobby screen highlights La Nutriologa when Giuly is selected`() {
        val giulyState = GameUiState(
            selectedRunner = FamilyCharacter.GIULY,
            activeChaser = ChaserType.LA_NUTRIOLOGA
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                LobbyScreen(
                    state = giulyState,
                    onSelectRunner = {},
                    onSelectWeather = {},
                    onStartGame = {},
                    onOpenShop = {},
                    onOpenMissions = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onToggleVoices = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lobby_chaser_spotlight_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("La Nutrióloga · Guardiana Saludable").assertIsDisplayed()
    }

    @Test
    fun `lobby screen highlights La Canivare when Ludma is selected`() {
        val ludmaState = GameUiState(
            selectedRunner = FamilyCharacter.LUDMA,
            activeChaser = ChaserType.LA_CANIVARE
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                LobbyScreen(
                    state = ludmaState,
                    onSelectRunner = {},
                    onSelectWeather = {},
                    onStartGame = {},
                    onOpenShop = {},
                    onOpenMissions = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onToggleVoices = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lobby_chaser_spotlight_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("La Canívare · Maestra de Grado").assertIsDisplayed()
    }

    @Test
    fun `city runner screen renders thematic obstacles, hydration pickup, and active chasers`() {
        val entities = listOf(
            RoadEntity(
                id = 1L,
                type = EntityType.HYDRATION_PICKUP,
                lane = 0,
                y = 0.45f,
                label = "Hidratación",
                obstacleEmoji = "💧",
                obstacleTheme = ObstacleTheme.NUTRITION_FITNESS
            ),
            RoadEntity(
                id = 2L,
                type = EntityType.CHORE_OBSTACLE,
                lane = 1,
                y = 0.62f,
                label = "Carpeta Voladora",
                obstacleEmoji = "📁",
                isHighObstacle = true,
                obstacleTheme = ObstacleTheme.SCHOOL_HOMEWORK
            ),
            RoadEntity(
                id = 3L,
                type = EntityType.CHORE_OBSTACLE,
                lane = 2,
                y = 0.72f,
                label = "Montaña de Galletas",
                obstacleEmoji = "🍪",
                isHighObstacle = false,
                obstacleTheme = ObstacleTheme.NUTRITION_SNACK
            )
        )
        val giulyRunState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.GIULY,
            activeChaser = ChaserType.LA_NUTRIOLOGA,
            entities = entities,
            speedBoostSec = 3.5f,
            shieldSec = 4.0f,
            caroDistance = 28f,
            playerCelebrateSec = 0.4f,
            chaserFrustratedSec = 0.5f
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = giulyRunState,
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
        composeTestRule.onNodeWithTag("active_chaser_la_nutriologa").assertIsDisplayed()
    }

    @Test
    fun `grounded chore, home recharge, and game over screens render cleanly for every chaser`() {
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                for (chaser in ChaserType.entries) {
                    val runner = when (chaser) {
                        ChaserType.LA_NUTRIOLOGA -> FamilyCharacter.GIULY
                        ChaserType.LA_CANIVARE -> FamilyCharacter.LUDMA
                        ChaserType.CARO -> FamilyCharacter.NESTOR
                    }
                    val state = GameUiState(
                        selectedRunner = runner,
                        activeChaser = chaser,
                        currentChore = chaser.groundedActivities.first()
                    )
                    GroundedChoreScreen(
                        state = state,
                        onTapChore = {},
                        onResumeAfterChore = {}
                    )
                    HomeRechargeScreen(
                        state = state,
                        onSelectMode = {},
                        onTapBoost = {},
                        onLeaveHome = {}
                    )
                    GameOverScreen(
                        state = state,
                        onPlayAgain = {},
                        onOpenShop = {},
                        onOpenMissions = {},
                        onBackToLobby = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `voice engine produces non-blocking Spanish reactions for all chasers even when muted`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audioEngine = GameAudioEngine()
        audioEngine.setSfxEnabled(false)
        audioEngine.setMusicEnabled(false)
        val voiceEngine = FamilyVoiceEngine(context, audioEngine)
        voiceEngine.setEnabled(false)

        try {
            val events = listOf(
                VoiceReactionEvent.CHASER_APPEAR,
                VoiceReactionEvent.CARO_CLOSE_TAUNT,
                VoiceReactionEvent.CHASER_ESCAPE,
                VoiceReactionEvent.CAUGHT_BY_CARO,
                VoiceReactionEvent.HYDRATION_BONUS,
                VoiceReactionEvent.SNACK_TEMPTATION
            )
            for (chaser in ChaserType.entries) {
                for (event in events) {
                    val bubble = voiceEngine.triggerChaserReaction(
                        chaser = chaser,
                        event = event,
                        forceImmediate = true
                    )
                    assertNotNull("Expected voice bubble for ${chaser.id} / $event", bubble)
                    assertEquals(chaser, bubble!!.chaserSpeaker)
                    assertEquals(chaser.displayName, bubble.speakerName)
                    assertTrue("Expected non-blank quote", bubble.text.isNotBlank())
                }
            }
        } finally {
            voiceEngine.release()
            audioEngine.release()
        }
    }

    @Test
    fun `viewModel supports all 9 independent runner and chaser combinations and preserves chaser on mid-run relay`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            // Mute audio during JVM unit test
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            // Verify every single one of the 9 (Runner x Chaser) combinations starts cleanly
            var testedCombos = 0
            for (runner in FamilyCharacter.playableRunners) {
                for (chaser in ChaserType.entries) {
                    viewModel.selectRunner(runner)
                    viewModel.selectChaser(chaser)
                    assertEquals(runner, viewModel.uiState.value.selectedRunner)
                    assertEquals(chaser, viewModel.uiState.value.selectedChaser)
                    assertEquals(chaser, viewModel.uiState.value.activeChaser)

                    viewModel.startGame()
                    assertEquals(GamePhase.RUNNING, viewModel.uiState.value.phase)
                    assertEquals(runner, viewModel.uiState.value.selectedRunner)
                    assertEquals(chaser, viewModel.uiState.value.activeChaser)
                    viewModel.returnToLobby()
                    assertEquals(GamePhase.LOBBY, viewModel.uiState.value.phase)
                    testedCombos++
                }
            }
            assertEquals("Expected all 9 runner x chaser combinations to pass", 9, testedCombos)

            // Selecting a different runner in lobby must NOT overwrite the chosen chaser
            viewModel.selectChaser(ChaserType.LA_CANIVARE)
            viewModel.selectRunner(FamilyCharacter.NESTOR)
            assertEquals(FamilyCharacter.NESTOR, viewModel.uiState.value.selectedRunner)
            assertEquals(ChaserType.LA_CANIVARE, viewModel.uiState.value.selectedChaser)

            // Mid-run runner relay preserves the chosen chaser!
            viewModel.startGame()
            viewModel.switchRunnerMidRun(FamilyCharacter.GIULY)
            assertEquals(FamilyCharacter.GIULY, viewModel.uiState.value.selectedRunner)
            assertEquals(ChaserType.LA_CANIVARE, viewModel.uiState.value.activeChaser)

            // Pause, resume, and return to lobby safely
            viewModel.pauseGame()
            assertEquals(GamePhase.PAUSED, viewModel.uiState.value.phase)
            viewModel.resumeGame()
            assertEquals(GamePhase.RUNNING, viewModel.uiState.value.phase)
            viewModel.returnToLobby()
            assertEquals(GamePhase.LOBBY, viewModel.uiState.value.phase)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `shop and missions screens render 3d sprite previews and portraits cleanly`() {
        val sampleState = GameUiState(
            selectedRunner = FamilyCharacter.LUDMA,
            activeChaser = ChaserType.LA_CANIVARE,
            recentlyUnlockedOutfitBanner = OutfitStyle.SUPER_HERO
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CustomizationShopScreen(
                    state = sampleState,
                    onUnlockOrEquipOutfit = { _, _ -> },
                    onUnlockOrEquipAccessory = { _, _ -> },
                    onBackToLobby = {},
                    onStartGame = {}
                )
                MissionsScreen(
                    state = sampleState,
                    onClaimDailyMission = {},
                    onClaimDailyBonusChest = {},
                    onClaimAchievement = {},
                    onDismissOutfitBanner = {},
                    onOpenShop = {},
                    onBackToLobby = {},
                    onStartGame = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("shop_char_giuly").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shop_char_ludma").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shop_char_nestor").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shop_char_caro").assertIsDisplayed()
    }

    @Test
    fun `city runner renders Ludma vs La Canivare and Nestor vs Caro across jump, slide, and surge states`() {
        val ludmaState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.LUDMA,
            activeChaser = ChaserType.LA_CANIVARE,
            playerJumpHeight = 0.44f,
            invulnerableSec = 0.8f,
            chaserSurgeSec = 1.2f,
            caroQuote = "¡Ludma, esa tarea todavía está sin terminar!"
        )
        val nestorState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.NESTOR,
            activeChaser = ChaserType.CARO,
            playerSlideSec = 0.4f,
            speedBoostSec = 2.0f,
            caroQuote = "¡Dejen el celular!"
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = ludmaState,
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
                CityRunnerScreen(
                    state = nestorState,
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
        composeTestRule.onNodeWithTag("active_chaser_la_canivare").assertIsDisplayed()
        composeTestRule.onNodeWithTag("active_chaser_caro").assertIsDisplayed()
    }

    @Test
    fun `all 6 3d sprite sheets have transparent background corners and populated 2x2 frames`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sheets = listOf(
            R.drawable.sprite_sheet_giuly_3d,
            R.drawable.sprite_sheet_ludma_3d,
            R.drawable.sprite_sheet_nestor_3d,
            R.drawable.sprite_sheet_caro_3d,
            R.drawable.sprite_sheet_nutriologa_3d,
            R.drawable.sprite_sheet_canivare_3d
        )
        for (resId in sheets) {
            val img = context.resources.openRawResource(resId).use { stream ->
                javax.imageio.ImageIO.read(stream)
            }
            assertNotNull("Expected PNG image for $resId", img)
            assertTrue("Expected alpha channel on $resId", img.colorModel.hasAlpha())
            val halfW = img.width / 2
            val halfH = img.height / 2
            // Outer corners must be transparent (no black/white solid background box)
            assertEquals("Top-left corner should be transparent on $resId", 0, (img.getRGB(2, 2) ushr 24) and 0xFF)
            assertEquals("Top-right corner should be transparent on $resId", 0, (img.getRGB(img.width - 3, 2) ushr 24) and 0xFF)
            assertEquals("Bottom-left corner should be transparent on $resId", 0, (img.getRGB(2, img.height - 3) ushr 24) and 0xFF)
            assertEquals("Bottom-right corner should be transparent on $resId", 0, (img.getRGB(img.width - 3, img.height - 3) ushr 24) and 0xFF)
            // Every 2x2 cell must have opaque character pixels near its center region
            for (row in 0..1) {
                for (col in 0..1) {
                    var opaqueHits = 0
                    val startX = col * halfW + halfW / 4
                    val endX = col * halfW + (halfW * 3) / 4
                    val startY = row * halfH + halfH / 4
                    val endY = row * halfH + (halfH * 3) / 4
                    var y = startY
                    while (y < endY) {
                        var x = startX
                        while (x < endX) {
                            val alpha = (img.getRGB(x, y) ushr 24) and 0xFF
                            if (alpha > 180) {
                                opaqueHits++
                            }
                            x += 12
                        }
                        y += 12
                    }
                    assertTrue("Expected populated sprite content in cell ($col,$row) of $resId", opaqueHits > 20)
                }
            }
        }
    }

    @Test
    fun `all 6 active forward-facing 3d sprite sheets key out backgrounds cleanly and preserve character bodies`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val activeForwardSheets = listOf(
            FamilyCharacter.GIULY.spriteSheetRes,
            FamilyCharacter.LUDMA.spriteSheetRes,
            FamilyCharacter.NESTOR.spriteSheetRes,
            ChaserType.CARO.spriteSheetRes,
            ChaserType.LA_NUTRIOLOGA.spriteSheetRes,
            ChaserType.LA_CANIVARE.spriteSheetRes
        )
        assertEquals(6, activeForwardSheets.toSet().size)

        for (resId in activeForwardSheets) {
            val bmp = SpriteSheet3DCache.getOrLoadBitmap(context, resId)
            assertNotNull("Expected processed bitmap for forward sheet $resId", bmp)
            assertTrue("Expected alpha channel after keying on $resId", bmp!!.hasAlpha())
            val w = bmp.width
            val h = bmp.height
            assertTrue("Expected high-res forward sheet width", w >= 256)
            assertTrue("Expected high-res forward sheet height", h >= 256)

            // All 4 outer corners + exact center seam must be keyed transparent (alpha == 0)
            assertEquals("Top-left corner must be transparent on $resId", 0, (bmp.getPixel(2, 2) ushr 24) and 0xFF)
            assertEquals("Top-right corner must be transparent on $resId", 0, (bmp.getPixel(w - 3, 2) ushr 24) and 0xFF)
            assertEquals("Bottom-left corner must be transparent on $resId", 0, (bmp.getPixel(2, h - 3) ushr 24) and 0xFF)
            assertEquals("Bottom-right corner must be transparent on $resId", 0, (bmp.getPixel(w - 3, h - 3) ushr 24) and 0xFF)
            assertEquals("Grid center seam must be transparent on $resId", 0, (bmp.getPixel(w / 2, h / 2) ushr 24) and 0xFF)

            // Every 2x2 cell must still have solid character pixels in its center region
            val halfW = w / 2
            val halfH = h / 2
            for (row in 0..1) {
                for (col in 0..1) {
                    var opaqueHits = 0
                    var y = row * halfH + halfH / 4
                    while (y < row * halfH + (halfH * 3) / 4) {
                        var x = col * halfW + halfW / 4
                        while (x < col * halfW + (halfW * 3) / 4) {
                            if (((bmp.getPixel(x, y) ushr 24) and 0xFF) > 200) {
                                opaqueHits++
                            }
                            x += 12
                        }
                        y += 12
                    }
                    assertTrue("Expected solid character body in cell ($col,$row) of forward sheet $resId", opaqueHits > 20)
                }
            }
        }
    }

    @Test
    fun `house slots and road markings advance strictly forward across scrollOffset wrap boundaries`() {
        val slots = 7
        val zMin = 0.04f
        val zSpan = 1.10f
        var prevMap = Perspective3D.houseSlotPositions(slots, 0.0f, zMin, zSpan)
            .associate { (z, id) -> id to z }

        // Step across multiple full cycles including the old buggy 1.0f wrap boundary
        for (step in 1..60) {
            val scroll = step * 0.05f // 0.05f .. 3.00f
            val currentList = Perspective3D.houseSlotPositions(slots, scroll, zMin, zSpan)
            // Back-to-front sorted
            for (i in 1 until currentList.size) {
                assertTrue("House list must stay sorted back-to-front", currentList[i].first >= currentList[i - 1].first)
            }
            val currMap = currentList.associate { (z, id) -> id to z }
            // Every persistent house ID must advance strictly forward (+0.05f in Z), NEVER backward
            for ((id, newZ) in currMap) {
                val oldZ = prevMap[id]
                if (oldZ != null) {
                    val delta = newZ - oldZ
                    assertTrue(
                        "House $id jumped backward at scroll=$scroll (oldZ=$oldZ, newZ=$newZ)",
                        delta > 0.045f && delta < 0.055f
                    )
                }
            }
            prevMap = currMap
        }

        // Road markings must also advance 1:1 with scrollOffset within a segment
        val segZ0 = Perspective3D.roadSegmentZ(segmentIndex = 3, numSegments = 10, scrollOffset = 0.02f)
        val segZ1 = Perspective3D.roadSegmentZ(segmentIndex = 3, numSegments = 10, scrollOffset = 0.06f)
        assertEquals("Road markings must advance 1:1 with scrollOffset", 0.04f, segZ1 - segZ0, 0.001f)
    }

    @Test
    fun `approaching road entities grow progressively in perspective size and move downward toward camera`() {
        val far = Perspective3D.projectRoadPoint(lane = 1f, z = 0.15f, widthPx = 1080f, heightPx = 1920f)
        val mid = Perspective3D.projectRoadPoint(lane = 1f, z = 0.50f, widthPx = 1080f, heightPx = 1920f)
        val near = Perspective3D.projectRoadPoint(lane = 1f, z = 0.85f, widthPx = 1080f, heightPx = 1920f)

        assertTrue("Y must increase downward from horizon toward camera", far.y < mid.y && mid.y < near.y)
        assertTrue("Scale must grow progressively as obstacles approach", far.scale < mid.scale && mid.scale < near.scale)
        assertTrue("Road width must widen progressively toward bottom", far.roadHalfWidth < mid.roadHalfWidth && mid.roadHalfWidth < near.roadHalfWidth)
    }

    @Test
    fun `forward sprite frame selectors alternate native stride frames without horizontal flipping`() {
        for (runner in FamilyCharacter.playableRunners) {
            val strideA = selectRunnerForwardFrame(
                character = runner,
                runPhase = 0.5f,
                slideBlend = 0f,
                jumpBlend = 0f,
                isCelebrating = false,
                isFrustrated = false,
                warningAura = false,
                speedBoostActive = false
            )
            val strideB = selectRunnerForwardFrame(
                character = runner,
                runPhase = 4.0f,
                slideBlend = 0f,
                jumpBlend = 0f,
                isCelebrating = false,
                isFrustrated = false,
                warningAura = false,
                speedBoostActive = false
            )
            val jump = selectRunnerForwardFrame(
                character = runner,
                runPhase = 0.5f,
                slideBlend = 0f,
                jumpBlend = 0.8f,
                isCelebrating = false,
                isFrustrated = false,
                warningAura = false,
                speedBoostActive = false
            )
            val slide = selectRunnerForwardFrame(
                character = runner,
                runPhase = 0.5f,
                slideBlend = 0.9f,
                jumpBlend = 0f,
                isCelebrating = false,
                isFrustrated = false,
                warningAura = false,
                speedBoostActive = false
            )
            assertEquals(SpriteFrameSelection(col = 0, row = 0), strideA)
            assertEquals(SpriteFrameSelection(col = 1, row = 0), strideB)
            assertEquals(SpriteFrameSelection(col = 0, row = 1), jump)
            assertEquals(SpriteFrameSelection(col = 1, row = 1), slide)
        }

        for (chaser in ChaserType.entries) {
            val chaseA = selectChaserForwardFrame(chaser, runPhase = 0.5f, isFrustrated = false, isSurging = false)
            val chaseB = selectChaserForwardFrame(chaser, runPhase = 4.0f, isFrustrated = false, isSurging = false)
            val surgeA = selectChaserForwardFrame(chaser, runPhase = 0.5f, isFrustrated = false, isSurging = true)
            val frustrated = selectChaserForwardFrame(chaser, runPhase = 0.5f, isFrustrated = true, isSurging = false)
            assertEquals(SpriteFrameSelection(col = 0, row = 0), chaseA)
            assertEquals(SpriteFrameSelection(col = 1, row = 0), chaseB)
            assertEquals(SpriteFrameSelection(col = 0, row = 1), surgeA)
            assertEquals(SpriteFrameSelection(col = 1, row = 1), frustrated)
        }
    }

    @Test
    fun `all 6 rear-view Subway Surfers 3d sprite sheets are distinct from front sheets, key cleanly, and populate 2x2 frames`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rearSheets = listOf(
            FamilyCharacter.GIULY.rearSpriteSheetRes,
            FamilyCharacter.LUDMA.rearSpriteSheetRes,
            FamilyCharacter.NESTOR.rearSpriteSheetRes,
            ChaserType.CARO.rearSpriteSheetRes,
            ChaserType.LA_NUTRIOLOGA.rearSpriteSheetRes,
            ChaserType.LA_CANIVARE.rearSpriteSheetRes
        )
        assertEquals("Expected 6 unique rear-view 3D sprite sheets", 6, rearSheets.toSet().size)

        // Every character & chaser must have a dedicated rear-view sheet distinct from its frontal menu sheet
        for (character in FamilyCharacter.entries) {
            assertTrue(
                "Rear sheet must differ from front sheet for ${character.name}",
                character.rearSpriteSheetRes != character.spriteSheetRes
            )
        }
        for (chaser in ChaserType.entries) {
            assertTrue(
                "Rear sheet must differ from front sheet for ${chaser.name}",
                chaser.rearSpriteSheetRes != chaser.spriteSheetRes
            )
        }

        for (resId in rearSheets) {
            val bmp = SpriteSheet3DCache.getOrLoadBitmap(context, resId)
            assertNotNull("Expected processed bitmap for rear sheet $resId", bmp)
            assertTrue("Expected alpha channel after keying on rear sheet $resId", bmp!!.hasAlpha())
            val w = bmp.width
            val h = bmp.height
            assertTrue("Expected high-res rear sheet width", w >= 256)
            assertTrue("Expected high-res rear sheet height", h >= 256)

            // Outer corners and center cross seam must be cleanly transparent (zero grid lines or halos)
            assertEquals("Top-left corner must be transparent on rear sheet $resId", 0, (bmp.getPixel(2, 2) ushr 24) and 0xFF)
            assertEquals("Top-right corner must be transparent on rear sheet $resId", 0, (bmp.getPixel(w - 3, 2) ushr 24) and 0xFF)
            assertEquals("Bottom-left corner must be transparent on rear sheet $resId", 0, (bmp.getPixel(2, h - 3) ushr 24) and 0xFF)
            assertEquals("Bottom-right corner must be transparent on rear sheet $resId", 0, (bmp.getPixel(w - 3, h - 3) ushr 24) and 0xFF)
            assertEquals("Center seam must be transparent on rear sheet $resId", 0, (bmp.getPixel(w / 2, h / 2) ushr 24) and 0xFF)

            val halfW = w / 2
            val halfH = h / 2
            for (row in 0..1) {
                for (col in 0..1) {
                    var opaqueHits = 0
                    var y = row * halfH + halfH / 4
                    while (y < row * halfH + (halfH * 3) / 4) {
                        var x = col * halfW + halfW / 4
                        while (x < col * halfW + (halfW * 3) / 4) {
                            if (((bmp.getPixel(x, y) ushr 24) and 0xFF) > 200) {
                                opaqueHits++
                            }
                            x += 12
                        }
                        y += 12
                    }
                    assertTrue("Expected solid rear character pixels in cell ($col,$row) of $resId", opaqueHits > 20)
                }
            }
        }
    }

    @Test
    fun `all 3 campaigns have 4 progressive stages, distinct final bosses, and exclusive chaser abilities`() {
        val campaigns = CampaignCatalog.allCampaigns
        assertEquals(3, campaigns.size)
        for (chaser in ChaserType.entries) {
            val campaign = CampaignCatalog.forChaser(chaser)
            assertEquals(chaser, campaign.chaser)
            assertEquals("Campaign ${campaign.title} must have 4 stages", 4, campaign.stages.size)
            assertFalse("Stage 1 should not be boss", campaign.stages[0].isBossStage)
            assertFalse("Stage 2 should not be boss", campaign.stages[1].isBossStage)
            assertFalse("Stage 3 should not be boss", campaign.stages[2].isBossStage)
            assertTrue("Stage 4 must be final boss", campaign.stages[3].isBossStage)
            assertNotNull("Stage 4 must include BossSpec", campaign.stages[3].bossSpec)
            assertEquals(chaser.bossSpec, campaign.stages[3].bossSpec)
            assertTrue("Reward coins must grow on boss stage", campaign.stages[3].rewardCoins > campaign.stages[0].rewardCoins)
        }
        assertEquals(ChaserSpecialAbility.REGIMEN_ESTRICTO, ChaserType.LA_NUTRIOLOGA.specialAbility)
        assertEquals(ChaserSpecialAbility.TAREA_URGENTE, ChaserType.LA_CANIVARE.specialAbility)
        assertEquals(ChaserSpecialAbility.CONTROL_PARENTAL, ChaserType.CARO.specialAbility)
        assertTrue(
            "Caro must include DIGITAL_DISTRACTION obstacles",
            (ChaserType.CARO.lowObstacles + ChaserType.CARO.highObstacles).any { it.theme == ObstacleTheme.DIGITAL_DISTRACTION }
        )
    }

    @Test
    fun `each chaser special ability triggers thematic obstacles, quick challenges, and Caro in-game ability lock`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.GIULY)

            for (chaser in ChaserType.entries) {
                viewModel.selectChaser(chaser)
                viewModel.startGame()
                val beforeEntities = viewModel.uiState.value.entities.size
                viewModel.triggerChaserSpecialAbilityNow()

                val afterAbility = viewModel.uiState.value
                assertEquals(GamePhase.PAUSED_FOR_QUESTION, afterAbility.phase)
                assertEquals(chaser.specialAbility, afterAbility.activeChaserAbility)
                assertTrue("Chaser ability duration must be active", afterAbility.chaserAbilityRemainingSec > 0f)
                assertTrue("Ability sequence should spawn new thematic entities", afterAbility.entities.size > beforeEntities)
                assertNotNull("Ability should launch a Quick Challenge for ${chaser.id}", afterAbility.activeQuickChallenge)

                if (chaser == ChaserType.CARO) {
                    assertTrue("Caro Control Parental must lock runner ability in-game", afterAbility.isRunnerAbilityBlockedByCaro)
                    assertTrue("Caro Control Parental must emit fictional in-game notification", afterAbility.caroNotifications.isNotEmpty())
                    // Trying to activate runner ability while blocked must not activate it
                    viewModel.activateCharacterAbility()
                    assertNull("Runner ability must remain blocked while Control Parental is active", viewModel.uiState.value.activeAbility)
                }

                // Answering correctly grants points, shows brief feedback, clears Caro lock, and resumes safely
                val challenge = afterAbility.activeQuickChallenge!!
                assertEquals("Question challenges must offer 4 selectable options", 4, challenge.options.size)
                val scoreBefore = afterAbility.score
                viewModel.answerQuickChallenge(challenge.correctIndex)
                val afterAnswer = viewModel.uiState.value
                assertEquals(QuestionChallengeOutcome.CORRECT, afterAnswer.activeQuickChallenge?.outcome)
                assertTrue("Correct answer must award points", afterAnswer.score > scoreBefore)
                assertEquals(1, afterAnswer.stageChallengesSolved)
                if (chaser == ChaserType.CARO) {
                    assertFalse("Correct focus response clears Caro in-game ability lock", afterAnswer.isRunnerAbilityBlockedByCaro)
                }
                viewModel.continueAfterQuestionFeedback()
                assertEquals(GamePhase.RESUMING, viewModel.uiState.value.phase)
                assertNull("Challenge must clear when transitioning to RESUMING", viewModel.uiState.value.activeQuickChallenge)
                repeat(25) { viewModel.stepSimulationForTest(0.05f) }
                assertEquals(GamePhase.RUNNING, viewModel.uiState.value.phase)
                viewModel.returnToLobby()
            }
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `final boss battles transition through intro, active resistance damage, and victory rewards for all 3 chasers`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunner(FamilyCharacter.LUDMA)

            for (chaser in ChaserType.entries) {
                val coinsBefore = viewModel.uiState.value.coins
                viewModel.startBossBattle(chaser)

                val introState = viewModel.uiState.value
                assertEquals(GamePhase.RUNNING, introState.phase)
                assertEquals(GameRunMode.CAMPAIGN, introState.runMode)
                assertEquals(chaser, introState.activeChaser)
                assertEquals(BossBattlePhase.INTRO, introState.bossState.phase)
                assertEquals(chaser.bossSpec, introState.bossState.spec)

                // Transition to ACTIVE phase and defeat boss via progress damage
                viewModel.advanceBossIntroToActiveForTest()
                assertEquals(BossBattlePhase.ACTIVE, viewModel.uiState.value.bossState.phase)

                val maxHp = introState.bossState.resistanceMax
                assertTrue("Boss resistance max should be positive", maxHp >= 100)
                viewModel.applyBossDamageForProgress(maxHp)

                val victoryState = viewModel.uiState.value
                assertEquals(GamePhase.STAGE_VICTORY, victoryState.phase)
                assertEquals(BossBattlePhase.VICTORY, victoryState.bossState.phase)
                val summary = victoryState.stageVictorySummary
                assertNotNull("Victory summary must be present", summary)
                assertTrue("Must flag boss victory", summary!!.isBossVictory)
                assertEquals(chaser.bossSpec.rewardBadgeLabel, summary.unlockedBadgeLabel)
                assertTrue("Coins must increase by boss reward", victoryState.coins >= coinsBefore + CampaignCatalog.stageFor(chaser, 4).rewardCoins)
                val campProgress = victoryState.campaignProgressFor(chaser)
                assertEquals(4, campProgress.highestStageCleared)
                assertTrue("Boss defeat counter must increment", campProgress.bossDefeats >= 1)
                assertTrue("Reward badge must be unlocked", chaser.bossSpec.rewardBadgeId in campProgress.unlockedRewards)

                viewModel.returnToLobby()
            }
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `game preferences persist universal runner, chaser, run mode, and independent campaign progress without resetting existing data`() = runBlocking(Dispatchers.IO) {
        val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            withTimeout(15_000L) {
                val context = ApplicationProvider.getApplicationContext<Context>()
                val testFile = File(context.filesDir, "test_carrera_wifi_${System.nanoTime()}.preferences_pb")
                val testDataStore = PreferenceDataStoreFactory.create(
                    scope = dataStoreScope,
                    produceFile = { testFile }
                )
                val prefs = GamePreferences(context, testDataStore)

                // Seed existing coins & best score first
                prefs.saveRunAndMissionProgress(
                    runScore = 320,
                    runLevel = 3,
                    runPhones = 14,
                    coinsEarned = 75,
                    deltaPhones = 14,
                    deltaWifi = 2,
                    deltaPowerUps = 1,
                    deltaHomeRecharges = 1,
                    deltaChores = 0,
                    deltaScore = 320
                )

                // Persist independent runner, chaser, run mode, and campaign progress for each chaser
                prefs.setSelectedRunner(FamilyCharacter.GIULY)
                prefs.setSelectedChaser(ChaserType.CARO)
                prefs.setSelectedRunMode(GameRunMode.CAMPAIGN)

                prefs.saveCampaignStageCompletion(
                    chaser = ChaserType.CARO,
                    stageNumber = 4,
                    runScore = 540,
                    totalCoinsEarned = 210,
                    isBossDefeat = true,
                    rewardBadgeId = ChaserType.CARO.bossSpec.rewardBadgeId
                )
                prefs.saveCampaignStageCompletion(
                    chaser = ChaserType.LA_CANIVARE,
                    stageNumber = 2,
                    runScore = 260,
                    totalCoinsEarned = 80,
                    isBossDefeat = false,
                    rewardBadgeId = null
                )

                val records = prefs.recordsFlow.first()
                assertEquals(FamilyCharacter.GIULY, records.selectedRunner)
                assertEquals(ChaserType.CARO, records.selectedChaser)
                assertEquals(GameRunMode.CAMPAIGN, records.runMode)
                assertTrue("Existing best score must be preserved", records.bestScore >= 320)
                assertTrue("Existing coins must be preserved", records.coins >= 75)

                val caroProgress = records.campaignProgressMap[ChaserType.CARO]!!
                assertEquals(4, caroProgress.highestStageCleared)
                assertTrue(caroProgress.bossDefeats >= 1)
                assertTrue(caroProgress.bestScore >= 540)
                assertTrue(ChaserType.CARO.bossSpec.rewardBadgeId in caroProgress.unlockedRewards)

                val canivareProgress = records.campaignProgressMap[ChaserType.LA_CANIVARE]!!
                assertTrue(canivareProgress.highestStageCleared >= 2)
                assertTrue(canivareProgress.bestScore >= 260)
            }
        } finally {
            dataStoreScope.cancel()
        }
    }

    @Test
    fun `lobby universal chaser selector, boss hud, quick challenge, and stage victory screen render cleanly`() {
        val bossSpec = ChaserType.CARO.bossSpec
        val challenge = CampaignCatalog.createQuickChallenge(id = 1L, chaser = ChaserType.LA_CANIVARE, difficultyTier = 2, isBossPhase = true)
        val runningBossState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.GIULY,
            selectedChaser = ChaserType.CARO,
            activeChaser = ChaserType.CARO,
            runMode = GameRunMode.CAMPAIGN,
            activeCampaignStage = CampaignCatalog.stageFor(ChaserType.CARO, 4),
            activeChaserAbility = ChaserSpecialAbility.CONTROL_PARENTAL,
            chaserAbilityRemainingSec = 4.2f,
            runnerAbilityBlockedSec = 3.5f,
            caroNotifications = listOf(
                InGameNotificationPopup(
                    id = 1L,
                    title = "⏱ Tiempo de Pantalla",
                    body = "Caro activó el aviso de pantalla en el juego",
                    emoji = "📵",
                    remainingSec = 4.0f,
                    accentColor = ChaserType.CARO.accentColor
                )
            ),
            activeQuickChallenge = challenge,
            bossState = BossBattleState(
                phase = BossBattlePhase.ACTIVE,
                spec = bossSpec,
                resistanceCurrent = 72,
                resistanceMax = bossSpec.maxResistance,
                currentWavePhase = 2
            )
        )
        val victoryState = GameUiState(
            phase = GamePhase.STAGE_VICTORY,
            selectedRunner = FamilyCharacter.GIULY,
            selectedChaser = ChaserType.CARO,
            activeChaser = ChaserType.CARO,
            stageVictorySummary = StageVictorySummary(
                chaser = ChaserType.CARO,
                stage = CampaignCatalog.stageFor(ChaserType.CARO, 4),
                runner = FamilyCharacter.GIULY,
                score = 620,
                phonesCollected = 22,
                dodgesCompleted = 9,
                challengesSolved = 4,
                baseRunCoins = 60,
                stageRewardCoins = 160,
                unlockedBadgeLabel = bossSpec.rewardBadgeLabel,
                isBossVictory = true,
                isNewCampaignRecord = true
            )
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = runningBossState,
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
                    onToggleMusic = {},
                    onAnswerQuickChallenge = {}
                )
                StageVictoryScreen(
                    state = victoryState,
                    onNextStage = {},
                    onReplayStage = {},
                    onOpenShop = {},
                    onBackToLobby = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("boss_resistance_hud").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chaser_ability_active_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("caro_ingame_notifications_stack").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_challenge_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stage_victory_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("boss_reward_badge_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `escape vehicles map exclusively per runner with configured base durations and coexist with character abilities`() {
        assertEquals(EscapeVehicleType.ELECTRIC_SCOOTER, EscapeVehicleType.forRunner(FamilyCharacter.GIULY))
        assertEquals(EscapeVehicleType.BICYCLE, EscapeVehicleType.forRunner(FamilyCharacter.LUDMA))
        assertEquals(EscapeVehicleType.COMPACT_CAR, EscapeVehicleType.forRunner(FamilyCharacter.NESTOR))
        assertNull(EscapeVehicleType.forRunner(FamilyCharacter.CARO))

        assertEquals(8.0f, EscapeVehicleType.ELECTRIC_SCOOTER.baseDurationSec, 0.01f)
        assertEquals(12.0f, EscapeVehicleType.BICYCLE.baseDurationSec, 0.01f)
        assertEquals(10.0f, EscapeVehicleType.COMPACT_CAR.baseDurationSec, 0.01f)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.GIULY)
            viewModel.startGame()

            // Activate vehicle AND existing character ability simultaneously — neither replaces the other
            viewModel.activateOrDismountVehicle()
            viewModel.activateCharacterAbility()

            val state = viewModel.uiState.value
            assertEquals(EscapeVehicleType.ELECTRIC_SCOOTER, state.activeVehicleState.vehicle)
            assertEquals(VehicleRidePhase.MOUNTING, state.activeVehicleState.phase)
            assertEquals(CharacterAbility.STEALTH_MODE, state.activeAbility)
            assertTrue("Character ability must remain active alongside vehicle", state.activeAbilityRemainingSec > 0f)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `vehicle lifecycle transitions through mounting, progressive battery drain, auto dismount, cooldown, and safe manual cancel`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.GIULY)
            viewModel.startGame()
            viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)

            // 1. Activate -> MOUNTING
            viewModel.activateOrDismountVehicle()
            assertEquals(VehicleRidePhase.MOUNTING, viewModel.uiState.value.activeVehicleState.phase)

            // 2. Immediate double-tap during MOUNTING must NOT accidentally cancel
            viewModel.activateOrDismountVehicle()
            assertEquals(VehicleRidePhase.MOUNTING, viewModel.uiState.value.activeVehicleState.phase)

            // 3. Step through mount animation (~0.4s) -> RIDING
            repeat(12) { viewModel.stepSimulationForTest(0.04f) }
            assertEquals(VehicleRidePhase.RIDING, viewModel.uiState.value.activeVehicleState.phase)

            // 4. Tap right after mount (< 0.65s riding grace) must still guard against accidental cancel
            viewModel.activateOrDismountVehicle()
            assertEquals(VehicleRidePhase.RIDING, viewModel.uiState.value.activeVehicleState.phase)

            // 5. Step 2.0s and verify progressive battery drain
            val batteryBefore = viewModel.uiState.value.activeVehicleState.energyPercent
            repeat(50) { viewModel.stepSimulationForTest(0.04f) }
            val batteryAfter = viewModel.uiState.value.activeVehicleState.energyPercent
            assertTrue("Vehicle energy must drain progressively ($batteryAfter < $batteryBefore)", batteryAfter < batteryBefore - 15f)

            // 6. Step remaining duration until auto-deactivation -> DISMOUNTING -> INACTIVE + Cooldown
            repeat(220) {
                viewModel.keepRunnerHealthyForTest()
                viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)
                viewModel.stepSimulationForTest(0.04f)
            }
            val postDrain = viewModel.uiState.value
            assertEquals(VehicleRidePhase.INACTIVE, postDrain.activeVehicleState.phase)
            assertNull(postDrain.activeVehicleState.vehicle)
            assertTrue("Vehicle must enter recharge cooldown after depletion", postDrain.selectedVehicleCooldownSec > 1f)
            assertFalse("Vehicle must not be ready during cooldown", postDrain.isSelectedVehicleReady)

            // 7. Advance through full recharge cooldown -> Ready again
            repeat(500) {
                viewModel.keepRunnerHealthyForTest()
                viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)
                viewModel.stepSimulationForTest(0.04f)
            }
            assertTrue("Vehicle should recharge and be ready again", viewModel.uiState.value.isSelectedVehicleReady)

            // 8. Activate again, wait past 0.65s grace, and verify intentional manual dismount works cleanly
            viewModel.activateOrDismountVehicle()
            repeat(30) {
                viewModel.keepRunnerHealthyForTest()
                viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)
                viewModel.stepSimulationForTest(0.04f)
            }
            assertTrue("Should allow safe manual dismount after grace period", viewModel.uiState.value.activeVehicleState.canManualDismount)
            viewModel.activateOrDismountVehicle()
            assertEquals(VehicleRidePhase.DISMOUNTING, viewModel.uiState.value.activeVehicleState.phase)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `compact car absorbs minor low obstacles with limited armor charges without granting permanent invulnerability`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.NESTOR)
            viewModel.startGame()

            viewModel.activateOrDismountVehicle()
            repeat(12) {
                viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)
                viewModel.stepSimulationForTest(0.04f)
            }
            assertEquals(EscapeVehicleType.COMPACT_CAR, viewModel.uiState.value.activeVehicleState.vehicle)
            assertEquals(2, viewModel.uiState.value.activeVehicleState.armorHitsRemaining)

            // 1. Hit a minor LOW obstacle -> Car bumper absorbs it, armor drops 2 -> 1, no stumble hit
            val scoreBeforeLow = viewModel.uiState.value.score
            viewModel.injectEntitiesForTest(
                listOf(
                    RoadEntity(
                        id = 901L,
                        type = EntityType.CHORE_OBSTACLE,
                        lane = 1,
                        y = 0.70f,
                        height = 0.09f,
                        label = "Escoba",
                        isHighObstacle = false
                    )
                ),
                clearInvulnerability = true
            )
            viewModel.stepSimulationForTest(0.02f)
            val afterLow = viewModel.uiState.value
            assertEquals("Low obstacle should consume 1 car armor charge", 1, afterLow.activeVehicleState.armorHitsRemaining)
            assertTrue("Smashing minor obstacle should award points", afterLow.score >= scoreBeforeLow + 25)
            assertEquals("Should not trigger hit recoil when armor absorbs", 0f, afterLow.playerHitReactionSec, 0.01f)

            // 2. Hit an OVERHEAD HIGH barrier -> Car does NOT auto-negate high hazards (balanced!)
            val energyBeforeHigh = afterLow.energy
            viewModel.injectEntitiesForTest(
                listOf(
                    RoadEntity(
                        id = 902L,
                        type = EntityType.CHORE_OBSTACLE,
                        lane = 1,
                        y = 0.70f,
                        height = 0.09f,
                        label = "Barrera Alta",
                        isHighObstacle = true
                    )
                ),
                clearInvulnerability = true
            )
            viewModel.stepSimulationForTest(0.02f)
            val afterHigh = viewModel.uiState.value
            assertTrue("High barrier must still deal damage while in car", afterHigh.energy < energyBeforeHigh - 5f)
            assertTrue("High barrier must trigger hit reaction", afterHigh.playerHitReactionSec > 0f)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `bicycle recovers energy on skilled jump dodge and electric scooter turns faster than compact car`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.LUDMA)
            viewModel.startGame()
            viewModel.activateOrDismountVehicle()
            // Drain ~2s of bike battery first so recovery has headroom
            repeat(60) {
                viewModel.injectEntitiesForTest(emptyList(), clearInvulnerability = false)
                viewModel.stepSimulationForTest(0.04f)
            }
            val bikeRemBefore = viewModel.uiState.value.activeVehicleState.remainingSec
            viewModel.triggerJump()
            viewModel.stepSimulationForTest(0.05f) // rise above jump threshold
            viewModel.injectEntitiesForTest(
                listOf(
                    RoadEntity(
                        id = 910L,
                        type = EntityType.CHORE_OBSTACLE,
                        lane = 1,
                        y = 0.70f,
                        height = 0.09f,
                        label = "Cono",
                        isHighObstacle = false
                    )
                ),
                clearInvulnerability = true
            )
            viewModel.stepSimulationForTest(0.02f)
            val bikeRemAfter = viewModel.uiState.value.activeVehicleState.remainingSec
            assertTrue(
                "Bicycle skilled jump dodge must recover vehicle battery ($bikeRemAfter > $bikeRemBefore)",
                bikeRemAfter > bikeRemBefore + 0.5f
            )

            // Compare lane-change agility: Giuly's Scooter vs Néstor's Compact Car
            viewModel.returnToLobby()
            viewModel.selectRunner(FamilyCharacter.GIULY)
            viewModel.startGame()
            viewModel.activateOrDismountVehicle()
            repeat(12) { viewModel.stepSimulationForTest(0.04f) }
            viewModel.moveRight()
            viewModel.stepSimulationForTest(0.04f)
            val scooterProgress = viewModel.uiState.value.playerVisualLane - 1f

            viewModel.returnToLobby()
            viewModel.selectRunner(FamilyCharacter.NESTOR)
            viewModel.startGame()
            viewModel.activateOrDismountVehicle()
            repeat(12) { viewModel.stepSimulationForTest(0.04f) }
            viewModel.moveRight()
            viewModel.stepSimulationForTest(0.04f)
            val carProgress = viewModel.uiState.value.playerVisualLane - 1f

            assertTrue(
                "Electric Scooter lane change ($scooterProgress) must be faster than Compact Car ($carProgress)",
                scooterProgress > carProgress + 0.12f
            )
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `vehicles work with all 3 universal chasers and safely dismount on mid-run runner relay`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            for (chaser in ChaserType.entries) {
                viewModel.selectChaser(chaser)
                viewModel.selectRunner(FamilyCharacter.GIULY)
                viewModel.startGame()
                viewModel.activateOrDismountVehicle()
                assertEquals(chaser, viewModel.uiState.value.activeChaser)
                assertEquals(EscapeVehicleType.ELECTRIC_SCOOTER, viewModel.uiState.value.activeVehicleState.vehicle)

                // Mid-run relay to Ludma must keep chaser AND dismount Giuly's scooter cleanly
                viewModel.switchRunnerMidRun(FamilyCharacter.LUDMA)
                assertEquals(chaser, viewModel.uiState.value.activeChaser)
                assertEquals(VehicleRidePhase.INACTIVE, viewModel.uiState.value.activeVehicleState.phase)
                assertEquals(EscapeVehicleType.BICYCLE, viewModel.uiState.value.selectedVehicle)

                // Ludma can immediately activate her own Bicycle
                viewModel.activateOrDismountVehicle()
                assertEquals(EscapeVehicleType.BICYCLE, viewModel.uiState.value.activeVehicleState.vehicle)
                assertEquals(chaser, viewModel.uiState.value.activeChaser)
                viewModel.returnToLobby()
            }
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `vehicle shop upgrades and visual skins deduct coins and persist without losing prior records`() = runBlocking(Dispatchers.IO) {
        val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            withTimeout(15_000L) {
                val context = ApplicationProvider.getApplicationContext<Context>()
                val testFile = File(context.filesDir, "test_vehicle_prefs_${System.nanoTime()}.preferences_pb")
                val testDataStore = PreferenceDataStoreFactory.create(
                    scope = dataStoreScope,
                    produceFile = { testFile }
                )
                val prefs = GamePreferences(context, testDataStore)

                // Seed prior player records & coins (starting 60 + 240 = 300 coins)
                prefs.saveRunAndMissionProgress(
                    runScore = 410,
                    runLevel = 3,
                    runPhones = 18,
                    coinsEarned = 240,
                    deltaPhones = 18,
                    deltaWifi = 2,
                    deltaPowerUps = 1,
                    deltaHomeRecharges = 0,
                    deltaChores = 0,
                    deltaScore = 410
                )

                val upgOk = prefs.upgradeVehicleStat(EscapeVehicleType.COMPACT_CAR, VehicleUpgradeStat.PROTECTION)
                assertTrue("Protection upgrade Lv.0->1 (45 coins) must succeed", upgOk)
                val upgEnergyOk = prefs.upgradeVehicleStat(EscapeVehicleType.ELECTRIC_SCOOTER, VehicleUpgradeStat.ENERGY_CAPACITY)
                assertTrue("Energy upgrade Lv.0->1 (45 coins) must succeed", upgEnergyOk)
                val skinOk = prefs.unlockOrEquipVehicleSkin(EscapeVehicleType.BICYCLE, VehicleSkinStyle.NEON_PULSE)
                assertTrue("Neon skin unlock (75 coins) must succeed", skinOk)

                val records = prefs.recordsFlow.first()
                assertEquals("Existing bestScore must be preserved", 410, records.bestScore)
                assertEquals("Coins must deduct 45 + 45 + 75 = 165 from 300", 135, records.coins)
                val carUpg = records.vehicleUpgrades[EscapeVehicleType.COMPACT_CAR]!!
                assertEquals(1, carUpg.protectionLevel)
                assertEquals(3, carUpg.effectiveArmorHits)
                val scooterUpg = records.vehicleUpgrades[EscapeVehicleType.ELECTRIC_SCOOTER]!!
                assertEquals(1, scooterUpg.energyLevel)
                assertEquals(9.5f, scooterUpg.effectiveDurationSec, 0.01f)
                val bikeUpg = records.vehicleUpgrades[EscapeVehicleType.BICYCLE]!!
                assertEquals(VehicleSkinStyle.NEON_PULSE, bikeUpg.equippedSkin)
                assertTrue(VehicleSkinStyle.NEON_PULSE.id in records.unlockedVehicleSkinIds)
            }
        } finally {
            dataStoreScope.cancel()
        }
    }

    @Test
    fun `city runner vehicle hud controls render and respond cleanly alongside character ability`() {
        var vehicleBtnClicked = false

        val activeCarState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.NESTOR,
            selectedChaser = ChaserType.LA_CANIVARE,
            activeChaser = ChaserType.LA_CANIVARE,
            coins = 250,
            activeVehicleState = ActiveVehicleRuntimeState(
                vehicle = EscapeVehicleType.COMPACT_CAR,
                phase = VehicleRidePhase.RIDING,
                transitionProgress = 1f,
                energyPercent = 78f,
                remainingSec = 7.8f,
                maxDurationSec = 10.0f,
                armorHitsRemaining = 2,
                armorHitsMax = 2,
                elapsedRidingSec = 2.2f
            )
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = activeCarState,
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
                    onToggleMusic = {},
                    onAnswerQuickChallenge = {},
                    onActivateOrDismountVehicle = { vehicleBtnClicked = true }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activate_vehicle_button").assertIsDisplayed().performClick()
        assertTrue("Vehicle HUD button callback must fire", vehicleBtnClicked)
        composeTestRule.onNodeWithTag("active_vehicle_hud_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("active_vehicle_3d_compact_car").assertIsDisplayed()
        composeTestRule.onNodeWithTag("activate_ability_button").assertIsDisplayed()
    }

    @Test
    fun `shop vehicles tab renders exclusive vehicles, upgrades, and visual skins cleanly`() {
        var upgradedPair: Pair<EscapeVehicleType, VehicleUpgradeStat>? = null
        val shopState = GameUiState(
            phase = GamePhase.SHOP,
            selectedRunner = FamilyCharacter.NESTOR,
            coins = 250
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CustomizationShopScreen(
                    state = shopState,
                    onUnlockOrEquipOutfit = { _, _ -> },
                    onUnlockOrEquipAccessory = { _, _ -> },
                    onBackToLobby = {},
                    onStartGame = {},
                    onUpgradeVehicleStat = { v, s -> upgradedPair = v to s },
                    onUnlockOrEquipVehicleSkin = { _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("shop_tab_vehicles").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vehicle_shop_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shop_vehicle_select_electric_scooter").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vehicle_shop_section")
            .performScrollToNode(hasTestTag("upgrade_vehicle_electric_scooter_energy"))
        composeTestRule.onNodeWithTag("upgrade_vehicle_electric_scooter_energy").performClick()
        assertEquals(EscapeVehicleType.ELECTRIC_SCOOTER to VehicleUpgradeStat.ENERGY_CAPACITY, upgradedPair)
    }

    @Test
    fun `expanded audio engine synthesizes all new sfx and comic chaser vocal stingers safely`() {
        val engine = GameAudioEngine()
        engine.setForeground(false) // prevent real AudioTrack spinup in JVM test while exercising all synthesis builders
        engine.setSfxEnabled(true)
        engine.setVoicesEnabled(true)
        engine.setForeground(true)

        val newSfx = listOf(
            SfxType.COMBO_STREAK,
            SfxType.NEAR_MISS_WHOOSH,
            SfxType.LOW_ENERGY_BEEP,
            SfxType.VEHICLE_LOW_BATTERY,
            SfxType.CHASER_LAUGH,
            SfxType.CHASER_GRUMBLE,
            SfxType.CHASER_WHISTLE,
            SfxType.CHASER_FOOTSTEPS_CLOSE,
            SfxType.SCOOTER_ZAP,
            SfxType.BIKE_BELL_RING,
            SfxType.CAR_HORN_HONK,
            SfxType.BOING_SPRING,
            SfxType.WEATHER_SHIFT,
            SfxType.RUN_START_WHISTLE
        )
        newSfx.forEach { sfx ->
            engine.playSfx(sfx, pitchScale = 1.08f)
        }
        engine.playChaserVocalStinger(basePitchHz = 222.0, isLaugh = true)
        engine.playChaserVocalStinger(basePitchHz = 178.0, isLaugh = false)
        engine.playSyntheticVoicePhrase(basePitchHz = 258.0, syllableCount = 5, contour = SynthVoiceContour.GIGGLING)
        engine.playSyntheticVoicePhrase(basePitchHz = 178.0, syllableCount = 5, contour = SynthVoiceContour.GRUMPY)
        engine.release()
    }

    @Test
    fun `all chasers deliver funny situational voices for trips, banter, tricks, and escape vehicles`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audioEngine = GameAudioEngine()
        val voiceEngine = FamilyVoiceEngine(context, audioEngine)
        val newEvents = listOf(
            VoiceReactionEvent.CHASER_MOCK_TRIP,
            VoiceReactionEvent.CHASER_FRUSTRATED_BY_TRICK,
            VoiceReactionEvent.CHASER_FUNNY_BANTER,
            VoiceReactionEvent.CHASER_NEAR_MISS_REACT
        )

        ChaserType.entries.forEach { chaser ->
            newEvents.forEach { ev ->
                val bubble = voiceEngine.triggerChaserReaction(chaser, ev, forceImmediate = true)
                assertNotNull("Chaser $chaser must emit voice bubble for $ev", bubble)
                assertEquals(chaser, bubble!!.chaserSpeaker)
                assertTrue("Catchphrase for $chaser/$ev must be non-empty", bubble.text.isNotBlank())
            }
            EscapeVehicleType.entries.forEach { veh ->
                val vehBubble = voiceEngine.triggerChaserVehicleReaction(chaser, veh, forceImmediate = true)
                assertNotNull("Chaser $chaser must react humorously to $veh", vehBubble)
                assertEquals(chaser, vehBubble!!.chaserSpeaker)
                assertEquals(SynthVoiceContour.GRUMPY, vehBubble.emotion)
                assertTrue("Vehicle reaction for $chaser/$veh must be non-empty", vehBubble.text.isNotBlank())
            }
        }
        voiceEngine.release()
        audioEngine.release()

        // End-to-end check inside GameViewModel: mounting a vehicle triggers funny chaser voice reaction
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)
        vm.selectRunner(FamilyCharacter.NESTOR)
        vm.selectChaser(ChaserType.LA_NUTRIOLOGA)
        vm.startGame()
        vm.activateOrDismountVehicle()
        val activeBubble = vm.uiState.value.activeVoiceBubble
        assertNotNull("Mounting vehicle must show chaser funny voice reaction", activeBubble)
        assertEquals(ChaserType.LA_NUTRIOLOGA, activeBubble!!.chaserSpeaker)
        assertEquals(SynthVoiceContour.GRUMPY, activeBubble.emotion)
    }

    @Test
    fun `voice reaction bubble renders chaser comic emotions and badge cleanly`() {
        val laughBubble = VoiceBubbleState(
            id = 42L,
            speaker = FamilyCharacter.CARO,
            text = "¡Jajaja! ¡Eso te pasa por correr mirando el celular!",
            emotion = SynthVoiceContour.GIGGLING,
            chaserSpeaker = ChaserType.CARO
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                VoiceReactionBubble(
                    bubble = laughBubble,
                    voicesEnabled = true
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("voice_reaction_bubble").assertIsDisplayed()
        composeTestRule.onNodeWithText("PERSEGUIDOR").assertIsDisplayed()
        composeTestRule.onNodeWithText("«¡Jajaja! ¡Eso te pasa por correr mirando el celular!»").assertIsDisplayed()
    }

    @Test
    fun `stereo proximity audio tension escalates as chaser nears and resets on pause`() {
        val engine = GameAudioEngine()
        engine.setSfxEnabled(true)
        engine.setForeground(true)

        val proximitySfx = listOf(
            SfxType.PROXIMITY_SIREN_BURST,
            SfxType.PROXIMITY_RADAR_PING,
            SfxType.CHASER_FOOTSTEPS_FAST,
            SfxType.DEVICE_WIFI_DROP_ALERT,
            SfxType.DEVICE_RING_VIBRATE,
            SfxType.DEVICE_ALARM_CRITICAL,
            SfxType.CHASER_HEARTBEAT_THUMP
        )
        proximitySfx.forEachIndexed { idx, sfx ->
            val pan = when (idx % 3) {
                0 -> -0.75f
                1 -> 0f
                else -> 0.75f
            }
            engine.playSfx(sfx, pitchScale = 1.12f, pan = pan)
        }
        engine.updateProximityTension(tension = 0.85f, pan = -0.6f, chaserToneIndex = 1)
        assertEquals(0.85f, engine.getProximityTensionSnapshot(), 0.01f)
        engine.release()

        // End-to-end ViewModel proximity escalation & pause reset
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)
        vm.selectRunner(FamilyCharacter.GIULY)
        vm.selectChaser(ChaserType.CARO)
        vm.startGame()
        vm.stepSimulationForTest(0.05f)
        assertEquals("Safe distance should start with 0 proximity tension", 0f, vm.getProximityTensionForTest(), 0.01f)

        vm.setChaserDistanceForTest(distance = 14f, chaserVisualLane = 0f)
        repeat(6) {
            vm.stepSimulationForTest(0.05f)
        }
        assertTrue(
            "Critical chaser distance must escalate audio proximity tension above 0.75",
            vm.getProximityTensionForTest() > 0.75f
        )

        vm.pauseGame()
        assertEquals("Pausing must silence proximity tension bed cleanly", 0f, vm.getProximityTensionForTest(), 0.01f)
    }

    @Test
    fun `proximity bar shows critical siren indicator when chaser is dangerously close`() {
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CaroProximityBar(
                    caroDistance = 15f,
                    chaser = ChaserType.CARO
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("🚨 ¡Caro AL LÍMITE!").assertIsDisplayed()
        composeTestRule.onNodeWithText("15m").assertIsDisplayed()
    }

    @Test
    fun `ergonomic controls place lateral arrows on bottom left, jump and slide on bottom right, and relay in top hud`() {
        var movedLeft = 0
        var movedRight = 0
        var jumped = 0
        var slid = 0
        var relayedTo: FamilyCharacter? = null
        var abilityPressed = 0
        var vehiclePressed = 0

        val runningState = GameUiState(
            phase = GamePhase.RUNNING,
            selectedRunner = FamilyCharacter.GIULY,
            selectedChaser = ChaserType.LA_NUTRIOLOGA,
            activeChaser = ChaserType.LA_NUTRIOLOGA,
            selectedDifficulty = GameDifficulty.HARD,
            controlSizeMode = ControlSizeMode.LARGE
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = runningState,
                    onMoveLeft = { movedLeft++ },
                    onMoveRight = { movedRight++ },
                    onJump = { jumped++ },
                    onSlide = { slid++ },
                    onPlayfieldTap = {},
                    onSwitchRunner = { relayedTo = it },
                    onActivateAbility = { abilityPressed++ },
                    onEnterHomeShelter = {},
                    onCycleWeather = {},
                    onPause = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onAnswerQuickChallenge = {},
                    onActivateOrDismountVehicle = { vehiclePressed++ }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hud_difficulty_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_relay_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ergonomic_control_dock").assertIsDisplayed()
        composeTestRule.onNodeWithTag("left_movement_controls").assertIsDisplayed()
        composeTestRule.onNodeWithTag("right_action_controls").assertIsDisplayed()

        composeTestRule.onNodeWithTag("move_left_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("move_right_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("jump_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("slide_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("relay_nestor").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("activate_ability_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("activate_vehicle_button").assertIsDisplayed().performClick()

        assertEquals(1, movedLeft)
        assertEquals(1, movedRight)
        assertEquals(1, jumped)
        assertEquals(1, slid)
        assertEquals(FamilyCharacter.NESTOR, relayedTo)
        assertEquals(1, abilityPressed)
        assertEquals(1, vehiclePressed)
    }

    @Test
    fun `smart question pause freezes all race movement, timers, vehicles, and prevents double answering`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectDifficulty(GameDifficulty.NORMAL)
            viewModel.selectRunner(FamilyCharacter.GIULY)
            viewModel.selectChaser(ChaserType.LA_NUTRIOLOGA)
            viewModel.startGame()

            // Mount vehicle & activate ability, step briefly into RIDING
            viewModel.activateOrDismountVehicle()
            viewModel.activateCharacterAbility()
            repeat(12) { viewModel.stepSimulationForTest(0.04f) }

            // Trigger Question Challenge -> must immediately pause the entire race
            viewModel.triggerChaserSpecialAbilityNow()
            val pausedSnap = viewModel.uiState.value
            assertEquals(GamePhase.PAUSED_FOR_QUESTION, pausedSnap.phase)
            assertEquals(0f, viewModel.getProximityTensionForTest(), 0.01f)
            val challengeBefore = pausedSnap.activeQuickChallenge!!
            assertEquals(4, challengeBefore.options.size)
            assertEquals(GameDifficulty.NORMAL.config.questionTimeLimitSec, challengeBefore.maxDurationSec, 0.01f)

            val scrollBefore = pausedSnap.scrollOffset
            val laneBefore = pausedSnap.playerVisualLane
            val energyBefore = pausedSnap.energy
            val chaserDistBefore = pausedSnap.caroDistance
            val scoreBefore = pausedSnap.score
            val vehRemBefore = pausedSnap.activeVehicleState.remainingSec
            val abilityRemBefore = pausedSnap.activeAbilityRemainingSec
            val entityYsBefore = pausedSnap.entities.map { it.id to it.y }

            // Try moving/jumping/sliding while paused for question -> must be ignored
            viewModel.moveLeft()
            viewModel.triggerJump()
            viewModel.triggerSlide()

            // Step 2.0 seconds during PAUSED_FOR_QUESTION
            repeat(40) { viewModel.stepSimulationForTest(0.05f) }
            val afterFreeze = viewModel.uiState.value

            assertEquals(GamePhase.PAUSED_FOR_QUESTION, afterFreeze.phase)
            assertEquals("Road scroll must stay completely frozen", scrollBefore, afterFreeze.scrollOffset, 0.0001f)
            assertEquals("Player lane must not change while paused", laneBefore, afterFreeze.playerVisualLane, 0.0001f)
            assertEquals("Player jump must remain 0 while paused", 0f, afterFreeze.playerJumpHeight, 0.0001f)
            assertEquals("Energy must stay frozen", energyBefore, afterFreeze.energy, 0.0001f)
            assertEquals("Chaser distance must stay frozen", chaserDistBefore, afterFreeze.caroDistance, 0.0001f)
            assertEquals("Score must stay frozen", scoreBefore, afterFreeze.score)
            assertEquals("Vehicle battery timer must stay frozen", vehRemBefore, afterFreeze.activeVehicleState.remainingSec, 0.0001f)
            assertEquals("Ability timer must stay frozen", abilityRemBefore, afterFreeze.activeAbilityRemainingSec, 0.0001f)
            assertEquals("All obstacle positions must stay frozen", entityYsBefore, afterFreeze.entities.map { it.id to it.y })
            assertTrue(
                "Only the question countdown timer must decrease while paused",
                afterFreeze.activeQuickChallenge!!.remainingSec < challengeBefore.remainingSec - 1.5f
            )

            // Answer once -> locks answer and prevents double scoring on rapid second tap
            val correctIdx = afterFreeze.activeQuickChallenge!!.correctIndex
            val wrongIdx = (correctIdx + 1) % 4
            viewModel.answerQuickChallenge(correctIdx)
            val afterFirstTap = viewModel.uiState.value
            val scoreAfterFirst = afterFirstTap.score
            val coinsAfterFirst = afterFirstTap.coins
            assertEquals(QuestionChallengeOutcome.CORRECT, afterFirstTap.activeQuickChallenge?.outcome)
            assertTrue(afterFirstTap.activeQuickChallenge?.isLocked == true)

            // Rapid second tap with wrong option must be completely ignored!
            viewModel.answerQuickChallenge(wrongIdx)
            assertEquals("Second answer tap must not change score", scoreAfterFirst, viewModel.uiState.value.score)
            assertEquals("Second answer tap must not change coins", coinsAfterFirst, viewModel.uiState.value.coins)
            assertEquals(QuestionChallengeOutcome.CORRECT, viewModel.uiState.value.activeQuickChallenge?.outcome)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `question challenge handles wrong answer feedback, timeout, safe resumption grace, and consecutive challenges`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectDifficulty(GameDifficulty.HARD)
            viewModel.selectRunner(FamilyCharacter.LUDMA)
            viewModel.selectChaser(ChaserType.LA_CANIVARE)
            viewModel.startGame()

            // 1. Trigger challenge #1 and pick WRONG answer
            viewModel.triggerChaserSpecialAbilityNow()
            val c1 = viewModel.uiState.value.activeQuickChallenge!!
            val energyBeforeWrong = viewModel.uiState.value.energy
            val wrongIdx = (c1.correctIndex + 1) % c1.options.size
            viewModel.answerQuickChallenge(wrongIdx)

            val afterWrong = viewModel.uiState.value
            assertEquals(QuestionChallengeOutcome.WRONG, afterWrong.activeQuickChallenge?.outcome)
            assertTrue("Wrong answer must reduce energy according to difficulty", afterWrong.energy < energyBeforeWrong)
            assertTrue(
                "Feedback explanation must reveal correct answer",
                afterWrong.activeQuickChallenge!!.explanationText.contains(c1.correctAnswerText)
            )

            // Wait for automatic feedback timer -> RESUMING -> RUNNING
            repeat(40) { viewModel.stepSimulationForTest(0.05f) }
            assertEquals(GamePhase.RESUMING, viewModel.uiState.value.phase)
            assertTrue("Safe grace invulnerability must be active while resuming", viewModel.uiState.value.invulnerableSec >= 1.2f)
            repeat(22) { viewModel.stepSimulationForTest(0.05f) }
            assertEquals(GamePhase.RUNNING, viewModel.uiState.value.phase)

            // 2. Trigger consecutive challenge #2 and let timer expire -> TIMEOUT -> RESUMING -> RUNNING
            viewModel.keepRunnerHealthyForTest()
            viewModel.triggerChaserSpecialAbilityNow()
            assertEquals(GamePhase.PAUSED_FOR_QUESTION, viewModel.uiState.value.phase)
            val energyBeforeTimeout = viewModel.uiState.value.energy
            val limit = viewModel.uiState.value.activeQuickChallenge!!.maxDurationSec
            assertEquals(GameDifficulty.HARD.config.questionTimeLimitSec, limit, 0.01f)

            // Step past the 10s Hard limit -> TIMEOUT feedback state
            val ticksToExpire = ((limit + 0.25f) / 0.1f).toInt()
            repeat(ticksToExpire) { viewModel.stepSimulationForTest(0.1f) }
            val afterTimeout = viewModel.uiState.value
            assertEquals(QuestionChallengeOutcome.TIMEOUT, afterTimeout.activeQuickChallenge?.outcome)
            assertTrue("Timeout must penalize energy", afterTimeout.energy < energyBeforeTimeout)

            // Tap continue -> RESUMING -> RUNNING cleanly
            viewModel.continueAfterQuestionFeedback()
            assertEquals(GamePhase.RESUMING, viewModel.uiState.value.phase)
            repeat(20) { viewModel.stepSimulationForTest(0.05f) }
            assertEquals(GamePhase.RUNNING, viewModel.uiState.value.phase)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `centralized difficulty system scales speed, question timers, rewards, and penalties across easy normal and hard`() {
        val easyCfg = GameDifficulty.EASY.config
        val normalCfg = GameDifficulty.NORMAL.config
        val hardCfg = GameDifficulty.HARD.config

        assertTrue(easyCfg.initialSpeedMultiplier < normalCfg.initialSpeedMultiplier)
        assertTrue(normalCfg.initialSpeedMultiplier < hardCfg.initialSpeedMultiplier)
        assertTrue(easyCfg.questionTimeLimitSec > normalCfg.questionTimeLimitSec)
        assertTrue(normalCfg.questionTimeLimitSec > hardCfg.questionTimeLimitSec)
        assertTrue(easyCfg.damageMultiplier < normalCfg.damageMultiplier)
        assertTrue(normalCfg.damageMultiplier < hardCfg.damageMultiplier)
        assertTrue(easyCfg.scoreRewardMultiplier < normalCfg.scoreRewardMultiplier)
        assertTrue(normalCfg.scoreRewardMultiplier < hardCfg.scoreRewardMultiplier)
        assertTrue(easyCfg.coinRewardMultiplier < normalCfg.coinRewardMultiplier)
        assertTrue(normalCfg.coinRewardMultiplier < hardCfg.coinRewardMultiplier)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(app)
        try {
            if (viewModel.uiState.value.soundEnabled) viewModel.toggleSound()
            if (viewModel.uiState.value.musicEnabled) viewModel.toggleMusic()
            if (viewModel.uiState.value.voicesEnabled) viewModel.toggleVoices()

            viewModel.selectRunMode(GameRunMode.ENDLESS)
            viewModel.selectRunner(FamilyCharacter.NESTOR)
            viewModel.selectChaser(ChaserType.CARO)

            val speeds = mutableMapOf<GameDifficulty, Float>()
            val timeLimits = mutableMapOf<GameDifficulty, Float>()
            val rewards = mutableMapOf<GameDifficulty, Int>()

            for (diff in GameDifficulty.entries) {
                viewModel.selectDifficulty(diff)
                viewModel.startGame()
                speeds[diff] = viewModel.getEffectiveRoadSpeedForTest()
                viewModel.triggerChaserSpecialAbilityNow()
                val ch = viewModel.uiState.value.activeQuickChallenge!!
                timeLimits[diff] = ch.maxDurationSec
                rewards[diff] = ch.rewardScore
                viewModel.returnToLobby()
            }

            assertTrue("Easy speed < Normal speed", speeds[GameDifficulty.EASY]!! < speeds[GameDifficulty.NORMAL]!!)
            assertTrue("Normal speed < Hard speed", speeds[GameDifficulty.NORMAL]!! < speeds[GameDifficulty.HARD]!!)
            assertEquals(20.0f, timeLimits[GameDifficulty.EASY]!!, 0.01f)
            assertEquals(15.0f, timeLimits[GameDifficulty.NORMAL]!!, 0.01f)
            assertEquals(10.0f, timeLimits[GameDifficulty.HARD]!!, 0.01f)
            assertTrue("Hard question reward > Normal reward", rewards[GameDifficulty.HARD]!! > rewards[GameDifficulty.NORMAL]!!)
            assertTrue("Normal question reward > Easy reward", rewards[GameDifficulty.NORMAL]!! > rewards[GameDifficulty.EASY]!!)
        } finally {
            viewModel.returnToLobby()
            viewModel.onAppForegroundChanged(false)
            viewModel.cleanupForTest()
        }
    }

    @Test
    fun `lobby difficulty comparison modal renders cleanly and confirms selected difficulty`() {
        var selectedDiff = GameDifficulty.NORMAL
        var modalConfirmed: GameDifficulty? = null

        val lobbyState = GameUiState(
            phase = GamePhase.LOBBY,
            selectedDifficulty = GameDifficulty.NORMAL,
            controlSizeMode = ControlSizeMode.COMPACT,
            showDifficultyModal = true
        )

        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                LobbyScreen(
                    state = lobbyState,
                    onSelectRunner = {},
                    onSelectWeather = {},
                    onStartGame = {},
                    onOpenShop = {},
                    onOpenMissions = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onToggleVoices = {},
                    onSelectDifficulty = { selectedDiff = it },
                    onConfirmDifficultyAndStart = { modalConfirmed = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("difficulty_selection_modal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("modal_difficulty_option_hard").performScrollTo().performClick()
        assertEquals(GameDifficulty.HARD, selectedDiff)
        composeTestRule.onNodeWithTag("difficulty_modal_start_button").assertIsDisplayed().performClick()
        assertEquals(GameDifficulty.NORMAL, modalConfirmed)
    }

    @Test
    fun `question challenge modal renders pause banner, badges, timer, and all 4 selectable options`() {
        var selectedOption = -1
        val qChallenge = CampaignCatalog.createQuickChallenge(
            id = 55L,
            chaser = ChaserType.LA_NUTRIOLOGA,
            difficultyTier = 2,
            isBossPhase = false,
            difficulty = GameDifficulty.EASY
        )
        val pausedQuestionState = GameUiState(
            phase = GamePhase.PAUSED_FOR_QUESTION,
            selectedDifficulty = GameDifficulty.EASY,
            controlSizeMode = ControlSizeMode.LARGE,
            activeQuickChallenge = qChallenge
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                CityRunnerScreen(
                    state = pausedQuestionState,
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
                    onToggleMusic = {},
                    onAnswerQuickChallenge = { selectedOption = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("question_pause_indicator").assertIsDisplayed()
        composeTestRule.onNodeWithTag("question_difficulty_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("question_reward_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("question_timer_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_challenge_option_0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_challenge_option_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_challenge_option_2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_challenge_option_3").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(3, selectedOption)
    }

    @Test
    fun `pause overlay displays active difficulty badge and toggles control size mode`() {
        var pausedSizeToggled = false
        val pausedState = GameUiState(
            phase = GamePhase.PAUSED,
            selectedDifficulty = GameDifficulty.EASY,
            controlSizeMode = ControlSizeMode.LARGE
        )
        composeTestRule.setContent {
            CarreraWiFiTheme(darkTheme = true) {
                PauseOverlay(
                    state = pausedState,
                    onResume = {},
                    onRestart = {},
                    onBackToLobby = {},
                    onToggleMusic = {},
                    onToggleSound = {},
                    onToggleVoices = {},
                    onCycleWeather = {},
                    onToggleControlSize = { pausedSizeToggled = true }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pause_difficulty_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pause_control_size_toggle").assertIsDisplayed().performClick()
        assertTrue("Pause control size toggle must fire", pausedSizeToggled)
    }

    @Test
    fun `game preferences persist difficulty and control size mode without losing existing coins or records`() = runBlocking(Dispatchers.IO) {
        val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            withTimeout(15_000L) {
                val context = ApplicationProvider.getApplicationContext<Context>()
                val testFile = File(context.filesDir, "test_difficulty_prefs_${System.nanoTime()}.preferences_pb")
                val testDataStore = PreferenceDataStoreFactory.create(
                    scope = dataStoreScope,
                    produceFile = { testFile }
                )
                val prefs = GamePreferences(context, testDataStore)

                // Seed prior player records & coins
                prefs.saveRunAndMissionProgress(
                    runScore = 510,
                    runLevel = 4,
                    runPhones = 25,
                    coinsEarned = 140,
                    deltaPhones = 25,
                    deltaWifi = 3,
                    deltaPowerUps = 2,
                    deltaHomeRecharges = 1,
                    deltaChores = 0,
                    deltaScore = 510
                )

                // Persist Difficulty & Control Size Mode
                prefs.setGameDifficulty(GameDifficulty.HARD)
                prefs.setControlSizeMode(ControlSizeMode.LARGE)

                val records = prefs.recordsFlow.first()
                assertEquals(GameDifficulty.HARD, records.gameDifficulty)
                assertEquals(ControlSizeMode.LARGE, records.controlSizeMode)
                assertEquals("Existing bestScore must be preserved", 510, records.bestScore)
                assertTrue("Existing coins must be preserved", records.coins >= 200)
            }
        } finally {
            dataStoreScope.cancel()
        }
    }
}
