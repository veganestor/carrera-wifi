package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AccessoryStyle
import com.example.game.ActiveVehicleRuntimeState
import com.example.game.EscapeVehicleType
import com.example.game.FamilyCharacter
import com.example.game.OutfitStyle
import com.example.game.VehicleRidePhase
import com.example.game.VehicleUpgradeState
import com.example.ui.theme.ArcadeIndigoDark
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Composites an exclusive 3D cartoon Escape Vehicle around the existing AnimatedRunnerFigure
 * with smooth mount/dismount transitions, banking lean, spinning wheels/pedals, taillights,
 * electric sparks, and custom shop skin colors — without touching existing spritesheets.
 */
@Composable
fun VehicleRunner3DComposite(
    character: FamilyCharacter,
    runPhase: Float,
    height: Dp,
    vehicleState: ActiveVehicleRuntimeState,
    vehicleUpgrades: VehicleUpgradeState?,
    modifier: Modifier = Modifier,
    leanTilt: Float = 0f,
    holdingPhone: Boolean = true,
    inWifiZone: Boolean = false,
    warningAura: Boolean = false,
    speedBoostActive: Boolean = false,
    shieldActive: Boolean = false,
    stealthActive: Boolean = false,
    coffeeBoostActive: Boolean = false,
    wifiMagnetActive: Boolean = false,
    outfitStyle: OutfitStyle = OutfitStyle.ORIGINAL,
    accessoryStyle: AccessoryStyle = AccessoryStyle.NONE,
    showDust: Boolean = true,
    jumpHeight: Float = 0f,
    isSliding: Boolean = false,
    chasePerspective: Boolean = true,
    isHitReacting: Boolean = false,
    isCelebrating: Boolean = false,
    isDodging: Boolean = false,
    visualAlpha: Float = 1f
) {
    val activeVehicle = vehicleState.vehicle
    val transition = vehicleState.transitionProgress.coerceIn(0f, 1f)

    if (activeVehicle == null || !vehicleState.isActiveOrTransitioning || transition <= 0.01f) {
        AnimatedRunnerFigure(
            character = character,
            runPhase = runPhase,
            height = height,
            modifier = modifier,
            leanTilt = leanTilt,
            holdingPhone = holdingPhone,
            inWifiZone = inWifiZone,
            warningAura = warningAura,
            speedBoostActive = speedBoostActive,
            shieldActive = shieldActive,
            stealthActive = stealthActive,
            coffeeBoostActive = coffeeBoostActive,
            wifiMagnetActive = wifiMagnetActive,
            outfitStyle = outfitStyle,
            accessoryStyle = accessoryStyle,
            showDust = showDust,
            jumpHeight = jumpHeight,
            isSliding = isSliding,
            chasePerspective = chasePerspective,
            isHitReacting = isHitReacting,
            isCelebrating = isCelebrating,
            isDodging = isDodging,
            visualAlpha = visualAlpha
        )
        return
    }

    val upgrades = vehicleUpgrades ?: VehicleUpgradeState(activeVehicle)
    val primaryColor = upgrades.resolvedPrimaryColor
    val accentColor = upgrades.resolvedAccentColor
    val glowColor = upgrades.equippedSkin.glowColor
    val widthDp = height * if (activeVehicle == EscapeVehicleType.COMPACT_CAR) 1.02f else 0.90f

    // Vertical hop during mount/dismount transition + subtle riding suspension bounce
    val mountArc = sin(transition * PI.toFloat()) * 10f
    val rideBounce = when (activeVehicle) {
        EscapeVehicleType.ELECTRIC_SCOOTER -> sin(runPhase * 2f) * 1.4f
        EscapeVehicleType.BICYCLE -> sin(runPhase * 2f) * 2.6f
        EscapeVehicleType.COMPACT_CAR -> sin(runPhase * 2.5f) * 1.2f
    } * transition
    val jumpOffsetDp = (-jumpHeight * 72f).dp
    val bankDeg = leanTilt * when (activeVehicle) {
        EscapeVehicleType.ELECTRIC_SCOOTER -> 11f
        EscapeVehicleType.BICYCLE -> 13f
        EscapeVehicleType.COMPACT_CAR -> 6.5f
    } * transition

    val runnerScale = when (activeVehicle) {
        EscapeVehicleType.ELECTRIC_SCOOTER -> 1f - 0.10f * transition
        EscapeVehicleType.BICYCLE -> 1f - 0.12f * transition
        EscapeVehicleType.COMPACT_CAR -> 1f - 0.34f * transition
    }
    val runnerLiftDp = when (activeVehicle) {
        EscapeVehicleType.ELECTRIC_SCOOTER -> (-16f * transition - mountArc * 0.45f).dp
        EscapeVehicleType.BICYCLE -> (-20f * transition - mountArc * 0.55f).dp
        EscapeVehicleType.COMPACT_CAR -> (-26f * transition - mountArc * 0.35f).dp
    }

    Box(
        modifier = modifier
            .size(width = widthDp, height = height)
            .testTag("active_vehicle_3d_${activeVehicle.id}"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Layer A: Vehicle rear chassis, underglow, handlebars & shadow (BEHIND runner)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = jumpOffsetDp + rideBounce.dp)
                .graphicsLayer {
                    rotationZ = bankDeg
                    scaleX = 0.72f + 0.28f * transition
                    scaleY = 0.72f + 0.28f * transition
                    alpha = transition * visualAlpha
                }
        ) {
            when (activeVehicle) {
                EscapeVehicleType.ELECTRIC_SCOOTER -> drawScooterBackLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase,
                    chasePerspective = chasePerspective
                )
                EscapeVehicleType.BICYCLE -> drawBicycleBackLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase,
                    chasePerspective = chasePerspective
                )
                EscapeVehicleType.COMPACT_CAR -> drawCompactCarBackLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase,
                    chasePerspective = chasePerspective
                )
            }
        }

        // Layer B: Runner character riding / driving the vehicle
        Box(
            modifier = Modifier
                .offset(y = runnerLiftDp + (rideBounce * 0.65f).dp)
                .scale(runnerScale)
        ) {
            AnimatedRunnerFigure(
                character = character,
                runPhase = if (activeVehicle == EscapeVehicleType.BICYCLE) runPhase * 1.15f else runPhase * 0.45f,
                height = height,
                leanTilt = leanTilt * 0.7f,
                holdingPhone = holdingPhone && activeVehicle != EscapeVehicleType.COMPACT_CAR,
                inWifiZone = inWifiZone,
                warningAura = warningAura,
                speedBoostActive = speedBoostActive || activeVehicle == EscapeVehicleType.ELECTRIC_SCOOTER,
                shieldActive = shieldActive,
                stealthActive = stealthActive,
                coffeeBoostActive = coffeeBoostActive,
                wifiMagnetActive = wifiMagnetActive,
                outfitStyle = outfitStyle,
                accessoryStyle = accessoryStyle,
                showDust = false,
                jumpHeight = jumpHeight,
                isSliding = isSliding && activeVehicle != EscapeVehicleType.COMPACT_CAR,
                chasePerspective = chasePerspective,
                isHitReacting = isHitReacting,
                isCelebrating = isCelebrating,
                isDodging = isDodging,
                visualAlpha = visualAlpha
            )
        }

        // Layer C: Foreground 3D vehicle shell (deck/rear wheel/fender/car trunk + armor pips)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = jumpOffsetDp + rideBounce.dp)
                .graphicsLayer {
                    rotationZ = bankDeg
                    scaleX = 0.72f + 0.28f * transition
                    scaleY = 0.72f + 0.28f * transition
                    alpha = transition * visualAlpha
                }
        ) {
            when (activeVehicle) {
                EscapeVehicleType.ELECTRIC_SCOOTER -> drawScooterFrontLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase
                )
                EscapeVehicleType.BICYCLE -> drawBicycleFrontLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase
                )
                EscapeVehicleType.COMPACT_CAR -> drawCompactCarFrontLayer(
                    primary = primaryColor,
                    accent = accentColor,
                    glow = glowColor,
                    phase = runPhase,
                    armorHitsRemaining = vehicleState.armorHitsRemaining,
                    chasePerspective = chasePerspective
                )
            }
        }
    }
}

private fun DrawScope.drawVehicleShadowAndGlow(glow: Color, widthFrac: Float) {
    val w = size.width
    val h = size.height
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(w * (0.5f - widthFrac * 0.5f), h * 0.86f),
        size = Size(w * widthFrac, h * 0.11f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.46f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.90f),
            radius = w * widthFrac * 0.58f
        ),
        topLeft = Offset(w * (0.5f - widthFrac * 0.56f), h * 0.82f),
        size = Size(w * widthFrac * 1.12f, h * 0.16f)
    )
}

private fun DrawScope.drawScooterBackLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float,
    chasePerspective: Boolean
) {
    val w = size.width
    val h = size.height
    drawVehicleShadowAndGlow(glow, 0.56f)

    // Forward headlight cone in Subway Surfers chase view
    if (chasePerspective) {
        val beam = Path().apply {
            moveTo(w * 0.46f, h * 0.44f)
            lineTo(w * 0.34f, h * 0.18f)
            lineTo(w * 0.66f, h * 0.18f)
            lineTo(w * 0.54f, h * 0.44f)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, accent.copy(alpha = 0.24f)),
                startY = h * 0.18f,
                endY = h * 0.44f
            )
        )
    }

    // Steering column & T-bar handlebars
    drawLine(
        color = Color(0xFF1F273B),
        start = Offset(w * 0.50f, h * 0.78f),
        end = Offset(w * 0.50f, h * 0.42f),
        strokeWidth = w * 0.055f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = primary,
        start = Offset(w * 0.50f, h * 0.75f),
        end = Offset(w * 0.50f, h * 0.45f),
        strokeWidth = w * 0.025f,
        cap = StrokeCap.Round
    )
    // Wide cartoon handlebars with glowing grips
    drawLine(
        color = Color(0xFF1E2433),
        start = Offset(w * 0.26f, h * 0.43f),
        end = Offset(w * 0.74f, h * 0.43f),
        strokeWidth = w * 0.052f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.25f, h * 0.43f),
        end = Offset(w * 0.35f, h * 0.43f),
        strokeWidth = w * 0.062f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.65f, h * 0.43f),
        end = Offset(w * 0.75f, h * 0.43f),
        strokeWidth = w * 0.062f,
        cap = StrokeCap.Round
    )

    // Electric speed arc behind scooter
    val pulse = 0.5f + 0.5f * sin(phase * 3f)
    drawArc(
        color = accent.copy(alpha = 0.35f + pulse * 0.35f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.16f, h * 0.68f),
        size = Size(w * 0.68f, h * 0.24f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawScooterFrontLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float
) {
    val w = size.width
    val h = size.height

    // 3D Scooter Deck (angled trapezoid with metallic side rail & LED neon strip)
    val deckPath = Path().apply {
        moveTo(w * 0.34f, h * 0.74f)
        lineTo(w * 0.66f, h * 0.74f)
        lineTo(w * 0.73f, h * 0.85f)
        lineTo(w * 0.27f, h * 0.85f)
        close()
    }
    drawPath(
        path = deckPath,
        brush = Brush.verticalGradient(
            colors = listOf(primary, primary.copy(alpha = 0.78f), Color(0xFF1A2033)),
            startY = h * 0.74f,
            endY = h * 0.86f
        )
    )
    drawPath(
        path = deckPath,
        color = Color.White.copy(alpha = 0.45f),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Neon LED strip along deck rim
    drawLine(
        color = glow,
        start = Offset(w * 0.29f, h * 0.84f),
        end = Offset(w * 0.71f, h * 0.84f),
        strokeWidth = 3.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Rear rubber wheel + rotating tread notch + brake taillight
    val wheelRect = Size(w * 0.14f, h * 0.135f)
    val wheelTopLeft = Offset(w * 0.43f, h * 0.80f)
    drawRoundRect(
        color = Color(0xFF171B26),
        topLeft = wheelTopLeft,
        size = wheelRect,
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Animated tread stripe
    val treadY = wheelTopLeft.y + ((phase / (2f * PI.toFloat())) % 1f) * wheelRect.height
    drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(w * 0.45f, treadY),
        end = Offset(w * 0.55f, treadY),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Glowing red/cyan tail brake LED on rear mudguard
    drawRoundRect(
        color = Color(0xFFFF3D57),
        topLeft = Offset(w * 0.45f, h * 0.785f),
        size = Size(w * 0.10f, h * 0.028f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Electric spark crackles on left & right of rear wheel
    val sparkShift = sin(phase * 4.5f) * w * 0.03f
    drawLine(
        color = accent,
        start = Offset(w * 0.32f, h * 0.86f),
        end = Offset(w * 0.22f + sparkShift, h * 0.90f),
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.68f, h * 0.86f),
        end = Offset(w * 0.78f - sparkShift, h * 0.90f),
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBicycleBackLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float,
    chasePerspective: Boolean
) {
    val w = size.width
    val h = size.height
    drawVehicleShadowAndGlow(glow, 0.52f)

    // Front handlebars & brake levers
    drawLine(
        color = Color(0xFF232A3A),
        start = Offset(w * 0.20f, h * 0.44f),
        end = Offset(w * 0.80f, h * 0.44f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
    // Colored handlebar grips
    drawLine(
        color = accent,
        start = Offset(w * 0.19f, h * 0.44f),
        end = Offset(w * 0.30f, h * 0.44f),
        strokeWidth = w * 0.056f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.70f, h * 0.44f),
        end = Offset(w * 0.81f, h * 0.44f),
        strokeWidth = w * 0.056f,
        cap = StrokeCap.Round
    )
    // Front stem & bicycle bell shimmer
    drawLine(
        color = primary,
        start = Offset(w * 0.50f, h * 0.44f),
        end = Offset(w * 0.50f, h * 0.76f),
        strokeWidth = w * 0.042f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = MangoGold,
        radius = w * 0.032f,
        center = Offset(w * 0.62f, h * 0.415f)
    )

    // Tubular frame stays & saddle support
    drawLine(
        color = primary,
        start = Offset(w * 0.50f, h * 0.62f),
        end = Offset(w * 0.38f, h * 0.83f),
        strokeWidth = w * 0.034f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = primary,
        start = Offset(w * 0.50f, h * 0.62f),
        end = Offset(w * 0.62f, h * 0.83f),
        strokeWidth = w * 0.034f,
        cap = StrokeCap.Round
    )

    // Animated Pedaling Crank Arms (alternating left/right vertical stroke!)
    val leftPedalY = h * 0.77f + sin(phase) * h * 0.055f
    val rightPedalY = h * 0.77f - sin(phase) * h * 0.055f
    drawLine(
        color = Color(0xFFCFD8DC),
        start = Offset(w * 0.42f, h * 0.77f),
        end = Offset(w * 0.28f, leftPedalY),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = Color(0xFF263238),
        topLeft = Offset(w * 0.22f, leftPedalY - 3.dp.toPx()),
        size = Size(w * 0.11f, 6.dp.toPx()),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawLine(
        color = Color(0xFFCFD8DC),
        start = Offset(w * 0.58f, h * 0.77f),
        end = Offset(w * 0.72f, rightPedalY),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = Color(0xFF263238),
        topLeft = Offset(w * 0.67f, rightPedalY - 3.dp.toPx()),
        size = Size(w * 0.11f, 6.dp.toPx()),
        cornerRadius = CornerRadius(3f, 3f)
    )

    if (!chasePerspective) {
        // Front basket hint in shop showcase view
        drawRoundRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.39f, h * 0.47f),
            size = Size(w * 0.22f, h * 0.10f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

private fun DrawScope.drawBicycleFrontLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float
) {
    val w = size.width
    val h = size.height

    // Rear curved mudguard
    drawArc(
        color = primary,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(w * 0.38f, h * 0.69f),
        size = Size(w * 0.24f, h * 0.14f),
        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Rear slender bicycle tire with rotating spokes/treads
    val tireW = w * 0.11f
    val tireH = h * 0.22f
    val tireLeft = w * 0.5f - tireW * 0.5f
    val tireTop = h * 0.72f
    drawRoundRect(
        color = Color(0xFF1A1F2B),
        topLeft = Offset(tireLeft, tireTop),
        size = Size(tireW, tireH),
        cornerRadius = CornerRadius(tireW * 0.5f, tireW * 0.5f)
    )
    // Alloy rim highlight & moving spoke glints
    drawRoundRect(
        color = accent.copy(alpha = 0.85f),
        topLeft = Offset(tireLeft + tireW * 0.22f, tireTop + tireH * 0.08f),
        size = Size(tireW * 0.56f, tireH * 0.84f),
        cornerRadius = CornerRadius(tireW * 0.3f, tireW * 0.3f),
        style = Stroke(width = 1.6.dp.toPx())
    )
    for (s in 0 until 3) {
        val t = ((phase / (2f * PI.toFloat()) + s / 3f) % 1f)
        val sy = tireTop + tireH * (0.12f + t * 0.76f)
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(tireLeft + tireW * 0.18f, sy),
            end = Offset(tireLeft + tireW * 0.82f, sy),
            strokeWidth = 1.6.dp.toPx()
        )
    }

    // Rear red/amber safety reflector + agile energy leaf glint
    drawCircle(
        color = Color(0xFFFF5252),
        radius = w * 0.030f,
        center = Offset(w * 0.50f, h * 0.715f)
    )
    val glintAlpha = 0.4f + 0.45f * sin(phase * 3f)
    drawCircle(
        color = glow.copy(alpha = glintAlpha),
        radius = w * 0.025f,
        center = Offset(w * 0.34f, h * 0.78f)
    )
    drawCircle(
        color = glow.copy(alpha = glintAlpha),
        radius = w * 0.025f,
        center = Offset(w * 0.66f, h * 0.78f)
    )
}

private fun DrawScope.drawCompactCarBackLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float,
    chasePerspective: Boolean
) {
    val w = size.width
    val h = size.height
    drawVehicleShadowAndGlow(glow, 0.92f)

    // Wide chunky cartoon rear wheels sticking out slightly on left & right
    val wheelW = w * 0.18f
    val wheelH = h * 0.20f
    drawRoundRect(
        color = Color(0xFF151922),
        topLeft = Offset(w * 0.07f, h * 0.72f),
        size = Size(wheelW, wheelH),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawRoundRect(
        color = Color(0xFF151922),
        topLeft = Offset(w * 0.75f, h * 0.72f),
        size = Size(wheelW, wheelH),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Animated tire treads
    val treadFrac = ((phase / (2f * PI.toFloat())) % 1f)
    val ty = h * (0.74f + treadFrac * 0.14f)
    drawLine(Color.White.copy(alpha = 0.28f), Offset(w * 0.09f, ty), Offset(w * 0.23f, ty), 2.dp.toPx())
    drawLine(Color.White.copy(alpha = 0.28f), Offset(w * 0.77f, ty), Offset(w * 0.91f, ty), 2.dp.toPx())

    // Side mirrors
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.04f, h * 0.44f),
        size = Size(w * 0.12f, h * 0.065f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.84f, h * 0.44f),
        size = Size(w * 0.12f, h * 0.065f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Roof & Cabin interior silhouette (behind driver Néstor)
    val cabinPath = Path().apply {
        moveTo(w * 0.20f, h * 0.29f)
        lineTo(w * 0.80f, h * 0.29f)
        lineTo(w * 0.88f, h * 0.56f)
        lineTo(w * 0.12f, h * 0.56f)
        close()
    }
    drawPath(
        path = cabinPath,
        brush = Brush.verticalGradient(
            colors = listOf(primary, Color(0xFF1A233A)),
            startY = h * 0.28f,
            endY = h * 0.56f
        )
    )
    // Sporty roof spoiler
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.17f, h * 0.26f),
        size = Size(w * 0.66f, h * 0.048f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    if (chasePerspective) {
        // Subtle front headlight glow spill on road ahead
        drawOval(
            color = Color(0xFFFFF59D).copy(alpha = 0.18f),
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.16f)
        )
    }
}

private fun DrawScope.drawCompactCarFrontLayer(
    primary: Color,
    accent: Color,
    glow: Color,
    phase: Float,
    armorHitsRemaining: Int,
    chasePerspective: Boolean
) {
    val w = size.width
    val h = size.height

    // Tinted translucent rear glass frame (driver stays clearly visible inside!)
    val glassPath = Path().apply {
        moveTo(w * 0.24f, h * 0.34f)
        lineTo(w * 0.76f, h * 0.34f)
        lineTo(w * 0.82f, h * 0.54f)
        lineTo(w * 0.18f, h * 0.54f)
        close()
    }
    drawPath(
        path = glassPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF81D4FA).copy(alpha = 0.28f), Color(0xFF0D1B2A).copy(alpha = 0.32f)),
            startY = h * 0.34f,
            endY = h * 0.54f
        )
    )
    drawPath(
        path = glassPath,
        color = primary,
        style = Stroke(width = 4.2.dp.toPx())
    )
    // Specular glass streak
    drawLine(
        color = Color.White.copy(alpha = 0.42f),
        start = Offset(w * 0.29f, h * 0.37f),
        end = Offset(w * 0.40f, h * 0.49f),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Lower 3D metallic hatchback body / trunk
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(primary, primary.copy(alpha = 0.86f), Color(0xFF122340)),
            startY = h * 0.52f,
            endY = h * 0.82f
        ),
        topLeft = Offset(w * 0.08f, h * 0.53f),
        size = Size(w * 0.84f, h * 0.29f),
        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
    )
    // Racing center stripe
    drawRect(
        color = accent.copy(alpha = 0.85f),
        topLeft = Offset(w * 0.44f, h * 0.535f),
        size = Size(w * 0.12f, h * 0.26f)
    )

    // Glowing twin taillights (or headlights in front view)
    val lampColor = if (chasePerspective) Color(0xFFFF3D57) else Color(0xFFFFF59D)
    drawRoundRect(
        color = lampColor,
        topLeft = Offset(w * 0.12f, h * 0.58f),
        size = Size(w * 0.17f, h * 0.085f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = lampColor,
        topLeft = Offset(w * 0.71f, h * 0.58f),
        size = Size(w * 0.17f, h * 0.085f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    // Lamp specular core
    drawCircle(Color.White.copy(alpha = 0.75f), w * 0.028f, Offset(w * 0.20f, h * 0.62f))
    drawCircle(Color.White.copy(alpha = 0.75f), w * 0.028f, Offset(w * 0.80f, h * 0.62f))

    // Cartoon License Plate
    drawRoundRect(
        color = Color(0xFFFFF8E1),
        topLeft = Offset(w * 0.37f, h * 0.64f),
        size = Size(w * 0.26f, h * 0.08f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(w * 0.37f, h * 0.64f),
        size = Size(w * 0.26f, h * 0.08f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Reinforced Protective Bumper Bar with glowing Armor Pips
    val bumperColor = if (armorHitsRemaining > 0) Color(0xFFE0F7FA) else Color(0xFF546E7A)
    drawRoundRect(
        color = bumperColor,
        topLeft = Offset(w * 0.06f, h * 0.76f),
        size = Size(w * 0.88f, h * 0.085f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    if (armorHitsRemaining > 0) {
        val pipCount = armorHitsRemaining.coerceIn(1, 4)
        val spacing = w * 0.11f
        val startX = w * 0.5f - ((pipCount - 1) * spacing) * 0.5f
        for (i in 0 until pipCount) {
            drawCircle(
                color = WifiCyan,
                radius = w * 0.028f,
                center = Offset(startX + i * spacing, h * 0.802f)
            )
        }
    }

    // Animated twin exhaust puffs
    val puff = 0.5f + 0.5f * cos(phase * 3.5f)
    drawCircle(
        color = glow.copy(alpha = 0.30f + puff * 0.32f),
        radius = w * (0.032f + puff * 0.022f),
        center = Offset(w * 0.26f, h * 0.875f)
    )
    drawCircle(
        color = glow.copy(alpha = 0.30f + (1f - puff) * 0.32f),
        radius = w * (0.032f + (1f - puff) * 0.022f),
        center = Offset(w * 0.74f, h * 0.875f)
    )
}

/**
 * Dedicated floating Vehicle Activation / Dismount button for CityRunnerScreen (bottom-left),
 * mirroring ActiveAbilityButton (bottom-right) with >= 48.dp accessible touch target.
 */
@Composable
fun VehicleControlButton(
    vehicle: EscapeVehicleType,
    upgrades: VehicleUpgradeState,
    vehicleState: ActiveVehicleRuntimeState,
    cooldownRemainingSec: Float,
    pulse: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSizeDp: Int = 74,
    enabled: Boolean = true
) {
    val isActive = vehicleState.vehicle == vehicle && vehicleState.isActiveOrTransitioning
    val isReady = !isActive && cooldownRemainingSec <= 0.05f
    val maxCd = upgrades.effectiveCooldownSec.coerceAtLeast(1f)
    val ringProgress = when {
        isActive -> (vehicleState.energyPercent / 100f).coerceIn(0f, 1f)
        isReady -> 1f
        else -> (1f - cooldownRemainingSec / maxCd).coerceIn(0f, 1f)
    }

    val ringColor = when {
        isActive -> if (vehicleState.energyPercent < 25f) EnergyLow else upgrades.resolvedPrimaryColor
        isReady -> upgrades.resolvedPrimaryColor
        else -> Color.White.copy(alpha = 0.38f)
    }

    val labelText = when {
        isActive && vehicleState.phase == VehicleRidePhase.MOUNTING -> "SUBIENDO"
        isActive && vehicleState.phase == VehicleRidePhase.DISMOUNTING -> "BAJANDO"
        isActive && vehicleState.canManualDismount -> "${String.format(Locale.US, "%.1f", vehicleState.remainingSec)}s·BAJAR"
        isActive -> "${String.format(Locale.US, "%.1f", vehicleState.remainingSec)}s"
        isReady -> vehicle.shortLabel.uppercase()
        else -> "${ceil(cooldownRemainingSec).toInt()}s"
    }

    val scaleAnim = if (isReady && enabled) 0.96f + 0.06f * pulse else 1f
    val cdDescription = if (isActive) {
        "Bajar de ${vehicle.displayName}"
    } else if (isReady) {
        "Activar ${vehicle.displayName}"
    } else {
        "${vehicle.displayName} recargando"
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = ArcadeIndigoDark.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (isActive || isReady) 2.2.dp else 1.2.dp,
            color = ringColor
        ),
        shadowElevation = if (isActive || isReady) 10.dp else 4.dp,
        modifier = modifier
            .size(buttonSizeDp.coerceAtLeast(48).dp)
            .scale(scaleAnim)
            .semantics { contentDescription = cdDescription }
            .testTag("activate_vehicle_button")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ringProgress,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = vehicle.emoji,
                    fontSize = 22.sp
                )
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.5.sp,
                    color = if (isActive || isReady) Color.White else Color.White.copy(alpha = 0.65f),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Compact top HUD battery & armor bar displayed while riding an Escape Vehicle.
 */
@Composable
fun ActiveVehicleHudBar(
    vehicleState: ActiveVehicleRuntimeState,
    upgrades: VehicleUpgradeState?,
    modifier: Modifier = Modifier
) {
    val vehicle = vehicleState.vehicle ?: return
    if (!vehicleState.isActiveOrTransitioning) return
    val primary = upgrades?.resolvedPrimaryColor ?: vehicle.accentColor
    val pct = (vehicleState.energyPercent / 100f).coerceIn(0f, 1f)
    val barColor = when {
        pct > 0.45f -> EnergyHigh
        pct > 0.22f -> MangoGold
        else -> EnergyLow
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = primary.copy(alpha = 0.20f),
        border = BorderStroke(1.4.dp, primary),
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_vehicle_hud_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = vehicle.emoji, fontSize = 15.sp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = vehicle.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = "🔋 ${vehicleState.energyPercent.toInt()}% · ${String.format(Locale.US, "%.1f", vehicleState.remainingSec)}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                    )
                }
            }
            if (vehicleState.armorHitsMax > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArcadeIndigoDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, WifiCyan.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = "🛡️ ${vehicleState.armorHitsRemaining}/${vehicleState.armorHitsMax}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WifiCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
