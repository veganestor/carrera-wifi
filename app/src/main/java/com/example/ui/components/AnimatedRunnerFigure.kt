package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.AccessoryStyle
import com.example.game.FamilyCharacter
import com.example.game.OutfitStyle
import com.example.ui.theme.BerryMom
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t
private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset = Offset(lerpFloat(a.x, b.x, t), lerpFloat(a.y, b.y, t))

/**
 * Articulated, realistic 3D-shaded animated family runner featuring tapered organic limbs,
 * sculpted torso & clothing folds, lifelike Pixar-style sculpted head & animated hair,
 * and fluid spring-blended running, jumping, landing-cushion, sliding, and lane-banking kinematics.
 */
@Composable
fun AnimatedRunnerFigure(
    character: FamilyCharacter,
    runPhase: Float,
    modifier: Modifier = Modifier,
    height: Dp = 114.dp,
    leanTilt: Float = 0f,
    holdingPhone: Boolean = character != FamilyCharacter.CARO,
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
    chasePerspective: Boolean = false,
    isHitReacting: Boolean = false,
    isCelebrating: Boolean = false,
    isFrustrated: Boolean = false,
    isDodging: Boolean = false,
    visualAlpha: Float = 1f
) {
    // Use the high-resolution Pixar-style 3D cartoon sprite sheet (rear chase view in-run, front view in menus)
    val targetSheetRes = if (chasePerspective) character.rearSpriteSheetRes else character.spriteSheetRes
    if (rememberSpriteSheetBitmap(targetSheetRes) != null) {
        SpriteRunnerFigure3D(
            character = character,
            runPhase = runPhase,
            modifier = modifier,
            height = height,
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
            isFrustrated = isFrustrated,
            isDodging = isDodging,
            visualAlpha = visualAlpha
        )
        return
    }

    val outfit = outfitPaletteFor(character, outfitStyle)
    val width = if (chasePerspective) height * 0.74f else height * 0.80f

    // Smooth spring-damped kinematic blend weights so poses glide seamlessly without snapping
    val targetSlide = if (isSliding && jumpHeight <= 0.03f) 1f else 0f
    val slideBlend by animateFloatAsState(
        targetValue = targetSlide,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "slideBlend"
    )
    val jumpBlend by animateFloatAsState(
        targetValue = (jumpHeight / 0.28f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMedium),
        label = "jumpBlend"
    )
    val hitBlend by animateFloatAsState(
        targetValue = if (isHitReacting) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "hitBlend"
    )
    val celebrateBlend by animateFloatAsState(
        targetValue = if (isCelebrating) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "celebrateBlend"
    )
    val frustrationBlend by animateFloatAsState(
        targetValue = if (isFrustrated) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMedium),
        label = "frustrationBlend"
    )
    val smoothLean by animateFloatAsState(
        targetValue = leanTilt.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "smoothLean"
    )

    // Elastic knee-compression squash on landing from a jump!
    var wasAirborne by remember { mutableStateOf(false) }
    val landingSquash = remember { Animatable(0f) }
    LaunchedEffect(jumpHeight > 0.05f) {
        val airborneNow = jumpHeight > 0.05f
        if (wasAirborne && !airborneNow) {
            landingSquash.snapTo(1f)
            landingSquash.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
            )
        }
        wasAirborne = airborneNow
    }

    // Subtle natural periodic eye blink when viewed from the front (Lobby & Shop)
    val blinkProgress = if (!chasePerspective) {
        val blinkTransition = rememberInfiniteTransition(label = "eyeBlink")
        val blinkCycle by blinkTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "blinkCycle"
        )
        when {
            blinkCycle in 0.91f..0.95f -> ((blinkCycle - 0.91f) / 0.04f).coerceIn(0f, 1f)
            blinkCycle in 0.95f..0.99f -> (1f - (blinkCycle - 0.95f) / 0.04f).coerceIn(0f, 1f)
            else -> 0f
        }
    } else {
        0f
    }

    val stride = sin(runPhase)
    val oppStride = sin(runPhase + PI.toFloat())
    // Smooth double-frequency sinusoidal push-off bounce (no sharp corners at foot plant!)
    val smoothBounce = (sin(runPhase * 2f - PI.toFloat() * 0.5f) * 0.5f + 0.5f)
    val groundMotionWeight = ((1f - jumpBlend) * (1f - slideBlend)).coerceIn(0f, 1f)
    val squashVal = landingSquash.value
    val figureAlpha = if (stealthActive) 0.52f + 0.14f * abs(sin(runPhase * 1.3f)) else 1f

    val isAccelerated = speedBoostActive || coffeeBoostActive
    val hitShakeDeg = hitBlend * sin(runPhase * 4.5f) * 14f
    val frustrationShakeDeg = frustrationBlend * sin(runPhase * 5.2f) * 9f
    val dodgeExtraDeg = if (isDodging) smoothLean * 8f else 0f
    val accelLeanBoost = if (isAccelerated && chasePerspective) 3.5f * smoothLean else 0f

    val bodyTiltDeg = lerpFloat(
        a = lerpFloat(
            a = smoothLean * (if (chasePerspective) 12.5f else 9.5f) + stride * (if (chasePerspective) 1.8f else 2.6f) + dodgeExtraDeg + accelLeanBoost,
            b = smoothLean * 14f + 4f,
            t = jumpBlend
        ),
        b = smoothLean * 7f - 16f,
        t = slideBlend
    ) + hitShakeDeg + frustrationShakeDeg

    val activeExpression = when {
        isHitReacting -> CharacterExpression.HIT_WINCE
        isFrustrated -> CharacterExpression.FRUSTRATED
        isCelebrating -> CharacterExpression.CELEBRATING
        isAccelerated || inWifiZone -> CharacterExpression.EXCITED
        character == FamilyCharacter.CARO -> CharacterExpression.DETERMINED
        else -> CharacterExpression.NORMAL
    }

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .semantics { contentDescription = "${character.displayName} corriendo" },
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(figureAlpha)
        ) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val cx = w * 0.5f

            // 1. Anchored Ground Perspective Shadow (always stays flat on the asphalt!)
            val shadowScale = lerpFloat(
                a = lerpFloat(1f - smoothBounce * 0.12f + squashVal * 0.16f, (1f - jumpHeight * 0.85f).coerceIn(0.32f, 1f), jumpBlend),
                b = 1.24f,
                t = slideBlend
            )
            val shadowAlpha = lerpFloat(0.54f, (0.50f - jumpHeight * 0.42f).coerceIn(0.16f, 0.50f), jumpBlend)
            val shadowW = w * (if (chasePerspective) 0.84f else 0.74f) * shadowScale
            val shadowH = h * (if (chasePerspective) 0.082f else 0.105f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha),
                        Color.Black.copy(alpha = shadowAlpha * 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.945f),
                    radius = (shadowW * 0.58f).coerceAtLeast(1f)
                ),
                topLeft = Offset(cx - shadowW * 0.5f, h * 0.945f - shadowH * 0.5f),
                size = Size(shadowW, shadowH)
            )

            // 2. Running Dust Puffs, Golden Turbo Flames, or Slide Skid Sparks
            if (showDust && jumpBlend < 0.35f) {
                val groundAlpha = (1f - jumpBlend * 2.8f).coerceIn(0f, 1f)
                val puffAlpha = ((1f - smoothBounce) * 0.36f * groundAlpha).coerceIn(0f, 0.38f)
                val puffOffset = (1f - smoothBounce) * w * 0.14f
                if (slideBlend > 0.35f) {
                    val sparkAlpha = slideBlend * groundAlpha
                    drawLine(
                        color = WifiCyan.copy(alpha = 0.88f * sparkAlpha),
                        start = Offset(cx - w * 0.10f, h * 0.90f),
                        end = Offset(cx - w * 0.34f - puffOffset * 0.5f, h * 0.96f),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = MangoGold.copy(alpha = 0.82f * sparkAlpha),
                        start = Offset(cx + w * 0.10f, h * 0.91f),
                        end = Offset(cx + w * 0.32f + puffOffset * 0.5f, h * 0.97f),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else if (speedBoostActive || coffeeBoostActive) {
                    drawCircle(
                        color = MangoGold.copy(alpha = 0.68f * groundAlpha),
                        radius = w * 0.10f,
                        center = Offset(cx - w * 0.16f - puffOffset, h * 0.90f)
                    )
                    drawCircle(
                        color = Color(0xFFFF6D00).copy(alpha = 0.60f * groundAlpha),
                        radius = w * 0.08f,
                        center = Offset(cx + w * 0.14f + puffOffset, h * 0.92f)
                    )
                    drawLine(
                        color = MangoGold.copy(alpha = 0.82f * groundAlpha),
                        start = Offset(cx - w * 0.14f, h * 0.88f),
                        end = Offset(cx - w * 0.24f, h * 0.99f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = WifiCyan.copy(alpha = 0.82f * groundAlpha),
                        start = Offset(cx + w * 0.14f, h * 0.88f),
                        end = Offset(cx + w * 0.24f, h * 0.99f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else {
                    drawCircle(
                        color = Color(0xFFE7DFD5).copy(alpha = puffAlpha),
                        radius = w * 0.075f,
                        center = Offset(cx - w * 0.18f - puffOffset, h * 0.91f)
                    )
                    drawCircle(
                        color = Color(0xFFE7DFD5).copy(alpha = puffAlpha * 0.72f),
                        radius = w * 0.058f,
                        center = Offset(cx + w * 0.16f + puffOffset, h * 0.92f)
                    )
                }
            }

            // 3. Ground Status Aura Ring
            if (inWifiZone || warningAura || speedBoostActive || shieldActive || stealthActive || coffeeBoostActive || wifiMagnetActive) {
                val auraColor = when {
                    stealthActive -> Color(0xFFB388FF)
                    coffeeBoostActive -> MangoGold
                    wifiMagnetActive -> EnergyHigh
                    shieldActive -> WifiCyan
                    speedBoostActive -> MangoGold
                    warningAura -> EnergyLow
                    else -> WifiCyan
                }
                drawOval(
                    color = auraColor.copy(alpha = 0.56f),
                    topLeft = Offset(cx - w * 0.44f, h * 0.84f),
                    size = Size(w * 0.88f, h * 0.145f),
                    style = Stroke(width = 2.8.dp.toPx())
                )
            }

            // 4. Whole-Body Kinematic Rig (rotates smoothly around pelvis/ground pivot!)
            val bodyBouncePx = -smoothBounce * h * (if (chasePerspective) 0.036f else 0.032f) * groundMotionWeight
            val squashDropPx = squashVal * h * 0.055f
            val jumpLiftPx = -jumpHeight * h * 0.68f
            val slideDropPx = slideBlend * h * 0.22f
            val poseShiftPx = bodyBouncePx + squashDropPx + jumpLiftPx + slideDropPx

            val hipSwayX = stride * w * 0.026f * groundMotionWeight
            val spineTwistPx = -stride * w * 0.042f * groundMotionWeight
            val bodyCx = cx + hipSwayX

            val hipY = h * (if (chasePerspective) 0.615f else 0.665f) + poseShiftPx
            val shoulderY = h * (if (chasePerspective) 0.355f else 0.425f) + poseShiftPx + squashVal * h * 0.015f
            val headRadius = if (chasePerspective) h * 0.132f else h * 0.158f
            val headCenter = Offset(
                x = bodyCx + spineTwistPx * 0.28f - smoothLean * w * 0.03f,
                y = shoulderY - headRadius * (if (chasePerspective) 1.06f else 1.08f) + slideBlend * h * 0.02f
            )

            val shoulderW = w * (if (chasePerspective) 0.48f else 0.42f) * (if (character == FamilyCharacter.NESTOR) 1.06f else 0.96f)
            val waistW = shoulderW * (if (character == FamilyCharacter.NESTOR) 0.82f else 0.74f)
            val legLength = h * (if (chasePerspective) 0.315f else 0.265f)
            val hipSpread = waistW * 0.32f
            val isSandalStyle = outfitStyle == OutfitStyle.ORIGINAL &&
                (character == FamilyCharacter.GIULY || character == FamilyCharacter.LUDMA)

            rotate(degrees = bodyTiltDeg, pivot = Offset(bodyCx, hipY)) {

                fun drawCape3D() {
                    outfit.capeColor?.let { capeCol ->
                        val lagWave = sin(runPhase - 0.58f)
                        val flutter = (lagWave * w * 0.09f - smoothLean * w * 0.11f) + jumpBlend * w * 0.08f
                        val capeBottomY = hipY + h * (0.16f - jumpBlend * 0.05f + slideBlend * 0.02f)
                        val capePath = Path().apply {
                            moveTo(bodyCx - shoulderW * 0.46f + spineTwistPx * 0.3f, shoulderY + h * 0.015f)
                            lineTo(bodyCx + shoulderW * 0.46f + spineTwistPx * 0.3f, shoulderY + h * 0.015f)
                            cubicTo(
                                bodyCx + shoulderW * 0.64f + flutter * 0.5f, (shoulderY + capeBottomY) * 0.55f,
                                bodyCx + shoulderW * 0.78f + flutter, capeBottomY - h * 0.03f,
                                bodyCx + shoulderW * 0.70f + flutter, capeBottomY
                            )
                            quadraticTo(
                                bodyCx + flutter * 0.55f, capeBottomY + h * 0.055f,
                                bodyCx - shoulderW * 0.70f + flutter, capeBottomY
                            )
                            cubicTo(
                                bodyCx - shoulderW * 0.78f + flutter, capeBottomY - h * 0.03f,
                                bodyCx - shoulderW * 0.64f + flutter * 0.5f, (shoulderY + capeBottomY) * 0.55f,
                                bodyCx - shoulderW * 0.46f + spineTwistPx * 0.3f, shoulderY + h * 0.015f
                            )
                            close()
                        }
                        drawPath(
                            path = capePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(capeCol, shadeColor(capeCol, 0.78f).copy(alpha = 0.88f)),
                                startY = shoulderY,
                                endY = capeBottomY + h * 0.05f
                            )
                        )
                        // Subtle fabric highlight fold down cape
                        drawLine(
                            color = Color.White.copy(alpha = 0.24f),
                            start = Offset(bodyCx - shoulderW * 0.12f, shoulderY + h * 0.04f),
                            end = Offset(bodyCx - shoulderW * 0.24f + flutter * 0.75f, capeBottomY - h * 0.02f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                fun drawArticulatedLeg3D(hipX: Float, phaseVal: Float, isLeftLeg: Boolean) {
                    val sideOut = if (isLeftLeg) -1f else 1f
                    // Compute smooth running leg joint targets
                    val runKnee: Offset
                    val runFoot: Offset
                    val depthScale: Float
                    if (chasePerspective) {
                        val kickBack = phaseVal.coerceAtLeast(0f)
                        val driveForward = (-phaseVal).coerceAtLeast(0f)
                        val kickCurve = kickBack * kickBack * 0.45f + kickBack * 0.55f
                        depthScale = lerpFloat(
                            a = (1f + phaseVal * 0.26f).coerceIn(0.80f, 1.28f),
                            b = 1f,
                            t = maxOf(jumpBlend, slideBlend)
                        )
                        runKnee = Offset(
                            x = hipX + sideOut * (w * 0.025f + kickCurve * w * 0.032f + squashVal * w * 0.05f),
                            y = hipY + legLength * (0.48f - driveForward * 0.09f - kickCurve * 0.05f - squashVal * 0.08f)
                        )
                        runFoot = Offset(
                            x = hipX + sideOut * (w * 0.035f + kickCurve * w * 0.038f),
                            y = (hipY + legLength * (0.98f - kickCurve * 0.36f - driveForward * 0.05f))
                                .coerceAtMost(h * 0.935f)
                        )
                    } else {
                        depthScale = 1f
                        val lift = phaseVal.coerceAtLeast(0f) * h * 0.052f
                        val swingX = phaseVal * w * 0.135f
                        val fx = hipX + swingX
                        val fy = (hipY + legLength - lift).coerceAtMost(h * 0.925f)
                        runKnee = Offset(
                            x = (hipX + fx) * 0.5f + swingX * 0.28f + sideOut * squashVal * w * 0.04f,
                            y = (hipY + fy) * 0.5f - lift * 0.40f - squashVal * h * 0.025f
                        )
                        runFoot = Offset(fx, fy)
                    }

                    // Jumping tucked athletic pose
                    val jumpKnee = Offset(
                        x = hipX + sideOut * w * 0.14f,
                        y = hipY + legLength * (if (isLeftLeg) 0.36f else 0.48f)
                    )
                    val jumpFoot = Offset(
                        x = hipX + sideOut * w * 0.07f,
                        y = hipY + legLength * (if (isLeftLeg) 0.72f else 0.84f)
                    )

                    // Sliding baseball-slide pose (lead leg extended, trailing leg tucked)
                    val slideKnee = if (isLeftLeg) {
                        Offset(hipX - w * 0.18f, hipY + h * 0.035f)
                    } else {
                        Offset(hipX + w * 0.16f, hipY + h * 0.085f)
                    }
                    val slideFoot = if (isLeftLeg) {
                        Offset(hipX - w * 0.35f, hipY + h * 0.085f)
                    } else {
                        Offset(hipX + w * 0.04f, hipY + h * 0.135f)
                    }

                    // Smoothly blend run -> jump -> slide with zero snapping!
                    val knee = lerpOffset(lerpOffset(runKnee, jumpKnee, jumpBlend), slideKnee, slideBlend)
                    val foot = lerpOffset(lerpOffset(runFoot, jumpFoot, jumpBlend), slideFoot, slideBlend)

                    val thighTopR = w * (if (chasePerspective) 0.082f else 0.068f) * (0.94f + (depthScale - 1f) * 0.32f)
                    val kneeR = thighTopR * 0.76f
                    val ankleR = thighTopR * 0.56f * depthScale

                    // Tapered sculpted thigh
                    drawTaperedLimb3D(
                        start = Offset(hipX, hipY),
                        end = knee,
                        startRadius = thighTopR,
                        endRadius = kneeR,
                        lightColor = outfit.pantsLight,
                        darkColor = outfit.pantsDark
                    )
                    // Tapered sculpted calf / shin
                    drawTaperedLimb3D(
                        start = knee,
                        end = foot,
                        startRadius = kneeR * 0.96f,
                        endRadius = ankleR,
                        lightColor = if (outfit.isLongPants) outfit.pantsLight else outfit.skinLight,
                        darkColor = if (outfit.isLongPants) outfit.pantsDark else outfit.skinDark
                    )

                    // Sculpted 3D sneaker or sandal
                    val shoeW = w * (if (chasePerspective) 0.178f else 0.155f) * depthScale
                    val shoeH = h * (if (chasePerspective) 0.072f else 0.056f) * depthScale
                    val showBackSole = chasePerspective && phaseVal > 0.18f && slideBlend < 0.35f && jumpBlend < 0.45f
                    drawSculptedFootwear3D(
                        footCenter = foot,
                        footWidth = shoeW,
                        footHeight = shoeH,
                        shoeColor = outfit.shoeColor,
                        isBackKickSoleVisible = showBackSole,
                        skinLight = outfit.skinLight,
                        isSandalStyle = isSandalStyle
                    )
                }

                // Compute articulated 2-segment bent arm poses (shoulder -> elbow -> wrist/hand)
                val leftShoulder = Offset(bodyCx - shoulderW * 0.49f + spineTwistPx * 0.35f, shoulderY + h * 0.032f)
                val rightShoulder = Offset(bodyCx + shoulderW * 0.49f + spineTwistPx * 0.35f, shoulderY + h * 0.032f)

                val runLeftElbow = Offset(
                    x = leftShoulder.x - w * (if (chasePerspective) 0.095f else 0.085f) - oppStride * w * 0.03f,
                    y = leftShoulder.y + h * 0.115f - oppStride * h * 0.032f
                )
                val runLeftHand = Offset(
                    x = runLeftElbow.x - w * 0.025f - oppStride * w * 0.055f,
                    y = runLeftElbow.y + h * 0.072f - oppStride * h * 0.068f
                )
                val jumpLeftElbow = Offset(leftShoulder.x - w * 0.12f, leftShoulder.y - h * 0.02f)
                val jumpLeftHand = Offset(leftShoulder.x - w * 0.16f, leftShoulder.y - h * 0.10f)
                val slideLeftElbow = Offset(leftShoulder.x - w * 0.12f, leftShoulder.y + h * 0.08f)
                val slideLeftHand = Offset(leftShoulder.x - w * 0.20f, leftShoulder.y + h * 0.14f)

                var leftElbow = lerpOffset(lerpOffset(runLeftElbow, jumpLeftElbow, jumpBlend), slideLeftElbow, slideBlend)
                var leftHand = lerpOffset(lerpOffset(runLeftHand, jumpLeftHand, jumpBlend), slideLeftHand, slideBlend)

                // Blend triumphant fist-pump, startled hit recoil, or frustrated shake onto left arm!
                if (celebrateBlend > 0.02f) {
                    leftElbow = lerpOffset(leftElbow, Offset(leftShoulder.x - w * 0.14f, leftShoulder.y - h * 0.06f), celebrateBlend)
                    leftHand = lerpOffset(leftHand, Offset(leftShoulder.x - w * 0.17f, leftShoulder.y - h * 0.18f), celebrateBlend)
                }
                if (hitBlend > 0.02f) {
                    leftElbow = lerpOffset(leftElbow, Offset(leftShoulder.x - w * 0.17f, leftShoulder.y + h * 0.02f), hitBlend)
                    leftHand = lerpOffset(leftHand, Offset(leftShoulder.x - w * 0.24f, leftShoulder.y - h * 0.05f), hitBlend)
                }
                if (frustrationBlend > 0.02f) {
                    val shakeY = sin(runPhase * 6f) * h * 0.035f
                    leftElbow = lerpOffset(leftElbow, Offset(leftShoulder.x - w * 0.14f, leftShoulder.y - h * 0.04f), frustrationBlend)
                    leftHand = lerpOffset(leftHand, Offset(leftShoulder.x - w * 0.18f, leftShoulder.y - h * 0.15f + shakeY), frustrationBlend)
                }

                val runRightElbow = Offset(
                    x = rightShoulder.x + w * (if (chasePerspective) 0.095f else 0.085f) + stride * w * 0.03f,
                    y = rightShoulder.y + h * 0.112f - stride * h * 0.028f
                )
                val runRightHand = if (holdingPhone) {
                    Offset(
                        x = runRightElbow.x + w * 0.042f + stride * w * 0.025f,
                        y = runRightElbow.y - h * 0.012f - smoothBounce * h * 0.022f
                    )
                } else {
                    Offset(
                        x = runRightElbow.x + w * 0.028f + stride * w * 0.055f,
                        y = runRightElbow.y + h * 0.068f - stride * h * 0.068f
                    )
                }
                val jumpRightElbow = Offset(rightShoulder.x + w * 0.12f, rightShoulder.y - h * 0.01f)
                val jumpRightHand = Offset(
                    rightShoulder.x + w * (if (holdingPhone) 0.15f else 0.16f),
                    rightShoulder.y - h * (if (holdingPhone) 0.06f else 0.095f)
                )
                val slideRightElbow = Offset(rightShoulder.x + w * 0.12f, rightShoulder.y + h * 0.06f)
                val slideRightHand = Offset(rightShoulder.x + w * 0.18f, rightShoulder.y + h * 0.09f)

                var rightElbow = lerpOffset(lerpOffset(runRightElbow, jumpRightElbow, jumpBlend), slideRightElbow, slideBlend)
                var rightHand = lerpOffset(lerpOffset(runRightHand, jumpRightHand, jumpBlend), slideRightHand, slideBlend)

                if (celebrateBlend > 0.02f) {
                    rightElbow = lerpOffset(rightElbow, Offset(rightShoulder.x + w * 0.14f, rightShoulder.y - h * 0.05f), celebrateBlend)
                    rightHand = lerpOffset(rightHand, Offset(rightShoulder.x + w * 0.18f, rightShoulder.y - h * 0.17f), celebrateBlend)
                }
                if (frustrationBlend > 0.02f) {
                    val shakeY = cos(runPhase * 6f) * h * 0.035f
                    rightElbow = lerpOffset(rightElbow, Offset(rightShoulder.x + w * 0.14f, rightShoulder.y - h * 0.04f), frustrationBlend)
                    rightHand = lerpOffset(rightHand, Offset(rightShoulder.x + w * 0.18f, rightShoulder.y - h * 0.15f + shakeY), frustrationBlend)
                }

                val upperArmLight = if (outfit.isSleeveless) outfit.skinLight else outfit.shirtLight
                val upperArmDark = if (outfit.isSleeveless) outfit.skinDark else outfit.shirtDark
                val isLongSleeve = !outfit.isSleeveless && outfitStyle != OutfitStyle.SPORT_PRO
                val forearmLight = if (isLongSleeve) outfit.shirtLight else outfit.skinLight
                val forearmDark = if (isLongSleeve) outfit.shirtDark else outfit.skinDark
                val armShoulderR = w * (if (chasePerspective) 0.062f else 0.052f)
                val elbowR = armShoulderR * 0.80f
                val wristR = armShoulderR * 0.64f

                fun drawArticulatedArm3D(shoulder: Offset, elbow: Offset, hand: Offset) {
                    drawTaperedLimb3D(
                        start = shoulder,
                        end = elbow,
                        startRadius = armShoulderR,
                        endRadius = elbowR,
                        lightColor = upperArmLight,
                        darkColor = upperArmDark
                    )
                    drawTaperedLimb3D(
                        start = elbow,
                        end = hand,
                        startRadius = elbowR * 0.94f,
                        endRadius = wristR,
                        lightColor = forearmLight,
                        darkColor = forearmDark
                    )
                    drawSculptedHand3D(
                        center = hand,
                        radius = wristR * 1.18f,
                        skinLight = outfit.skinLight,
                        skinDark = outfit.skinDark
                    )
                }

                // === LAYERED 3D PAINTER'S ORDER ===
                // A. Cape behind torso in front view
                if (!chasePerspective) {
                    drawCape3D()
                }

                // B. Farther leg (behind torso)
                if (stride < 0f) {
                    drawArticulatedLeg3D(bodyCx - hipSpread, stride, isLeftLeg = true)
                } else {
                    drawArticulatedLeg3D(bodyCx + hipSpread, oppStride, isLeftLeg = false)
                }

                // C. Farther arm (pumping forward away from camera)
                if (oppStride < 0f) {
                    drawArticulatedArm3D(leftShoulder, leftElbow, leftHand)
                } else {
                    drawArticulatedArm3D(rightShoulder, rightElbow, rightHand)
                }

                // D. Sculpted 3D Torso, Neck & Pelvis
                drawSculptedTorsoAndPelvis3D(
                    character = character,
                    outfit = outfit,
                    outfitStyle = outfitStyle,
                    cx = bodyCx,
                    shoulderY = shoulderY,
                    hipY = hipY,
                    shoulderW = shoulderW,
                    waistW = waistW,
                    spineTwistPx = spineTwistPx,
                    chasePerspective = chasePerspective
                )

                // E. Cape draping cleanly over back of shoulders in rear chase perspective!
                if (chasePerspective) {
                    drawCape3D()
                }

                // F. Nearer (back-kicking / camera-side) leg
                if (stride >= 0f) {
                    drawArticulatedLeg3D(bodyCx - hipSpread, stride, isLeftLeg = true)
                } else {
                    drawArticulatedLeg3D(bodyCx + hipSpread, oppStride, isLeftLeg = false)
                }

                // G. Nearer arm
                if (oppStride >= 0f) {
                    drawArticulatedArm3D(leftShoulder, leftElbow, leftHand)
                } else {
                    drawArticulatedArm3D(rightShoulder, rightElbow, rightHand)
                }

                // H. Glowing 3D Smartphone in runner's right hand
                if (holdingPhone) {
                    val phoneW = w * 0.145f
                    val phoneH = h * 0.102f
                    val phoneX = rightHand.x - phoneW * 0.38f
                    val phoneY = rightHand.y - phoneH * 0.72f
                    if (inWifiZone) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(WifiCyan.copy(alpha = 0.45f), Color.Transparent),
                                center = Offset(phoneX + phoneW * 0.5f, phoneY + phoneH * 0.5f),
                                radius = phoneW * 1.15f
                            ),
                            radius = phoneW * 1.15f,
                            center = Offset(phoneX + phoneW * 0.5f, phoneY + phoneH * 0.5f)
                        )
                    }
                    drawRoundRect(
                        color = Color(0xFF141928),
                        topLeft = Offset(phoneX, phoneY),
                        size = Size(phoneW, phoneH),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawRoundRect(
                        color = if (inWifiZone) WifiCyan else MangoGold,
                        topLeft = Offset(phoneX + 1.8.dp.toPx(), phoneY + 1.8.dp.toPx()),
                        size = Size(phoneW - 3.6.dp.toPx(), phoneH - 3.6.dp.toPx()),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }

                // I. Realistic Pixar-Style 3D Head & Dynamically Flowing Hair!
                drawRealisticHeadAndHair3D(
                    character = character,
                    headCenter = headCenter,
                    headRadius = headRadius,
                    runPhase = runPhase,
                    leanTilt = smoothLean,
                    jumpHeight = jumpHeight,
                    isSliding = slideBlend > 0.35f,
                    chasePerspective = chasePerspective,
                    blinkProgress = blinkProgress,
                    skinLight = outfit.skinLight,
                    skinMid = outfit.skinMid,
                    skinDark = outfit.skinDark,
                    expression = activeExpression
                )

                // J. Equipped Shop Head Accessory anchored cleanly to the 3D Head!
                if (accessoryStyle != AccessoryStyle.NONE) {
                    drawEquippedAccessory3D(
                        accessory = accessoryStyle,
                        headCenter = headCenter,
                        headRadius = headRadius,
                        runPhase = runPhase,
                        chasePerspective = chasePerspective
                    )
                }

                // K. Comedic Animation Overlays (Hit Dizzy Stars / Escape Celebration Sparkles / Chaser Frustration Burst)
                if (hitBlend > 0.05f) {
                    for (starIdx in 0..2) {
                        val angle = runPhase * 2.8f + starIdx * (2f * PI.toFloat() / 3f)
                        val sx = headCenter.x + cos(angle) * headRadius * 1.18f
                        val sy = headCenter.y - headRadius * 1.05f + sin(angle) * headRadius * 0.28f
                        drawCircle(
                            color = MangoGold.copy(alpha = 0.92f * hitBlend),
                            radius = headRadius * 0.18f,
                            center = Offset(sx, sy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.90f * hitBlend),
                            radius = headRadius * 0.08f,
                            center = Offset(sx, sy)
                        )
                    }
                }
                if (celebrateBlend > 0.05f) {
                    for (spIdx in 0..3) {
                        val ang = runPhase * 2.2f + spIdx * (PI.toFloat() * 0.5f)
                        val spX = headCenter.x + cos(ang) * headRadius * 1.38f
                        val spY = headCenter.y - headRadius * 0.55f + sin(ang) * headRadius * 0.55f
                        drawCircle(
                            color = (if (spIdx % 2 == 0) EnergyHigh else MangoGold).copy(alpha = 0.88f * celebrateBlend),
                            radius = headRadius * 0.16f,
                            center = Offset(spX, spY)
                        )
                    }
                }
                if (frustrationBlend > 0.05f) {
                    // Comic exclamation & anger puff sparks above frustrated chaser!
                    val puffCenter = Offset(headCenter.x + headRadius * 0.96f, headCenter.y - headRadius * 0.92f)
                    drawCircle(
                        color = EnergyLow.copy(alpha = 0.88f * frustrationBlend),
                        radius = headRadius * 0.24f,
                        center = puffCenter
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.95f * frustrationBlend),
                        start = Offset(puffCenter.x, puffCenter.y - headRadius * 0.12f),
                        end = Offset(puffCenter.x, puffCenter.y + headRadius * 0.04f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.95f * frustrationBlend),
                        radius = headRadius * 0.045f,
                        center = Offset(puffCenter.x, puffCenter.y + headRadius * 0.12f)
                    )
                }
            }

            // 5. Active Character Ability 3D Aura Overlays (Stealth / 5G Magnet / Coffee Steam)
            if (stealthActive || wifiMagnetActive || coffeeBoostActive) {
                val auraCy = h * 0.48f + poseShiftPx
                val pulse = ((runPhase * 0.35f) % 1f + 1f) % 1f

                if (stealthActive) {
                    val stealthViolet = Color(0xFFB388FF)
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                stealthViolet.copy(alpha = 0.06f),
                                stealthViolet.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(cx, auraCy),
                            radius = w * 0.64f
                        ),
                        topLeft = Offset(cx - w * 0.52f, auraCy - h * 0.44f),
                        size = Size(w * 1.04f, h * 0.88f)
                    )
                    for (ringIdx in 0..1) {
                        val ringFrac = (pulse + ringIdx * 0.5f) % 1f
                        val ringY = auraCy + h * (0.38f - ringFrac * 0.72f)
                        val ringAlpha = (1f - abs(ringFrac - 0.5f) * 2f).coerceIn(0.15f, 0.85f)
                        drawOval(
                            color = if (ringIdx == 0) stealthViolet.copy(alpha = ringAlpha) else WifiCyan.copy(alpha = ringAlpha * 0.85f),
                            topLeft = Offset(cx - w * 0.46f, ringY - h * 0.055f),
                            size = Size(w * 0.92f, h * 0.11f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                if (wifiMagnetActive) {
                    for (waveIdx in 0..2) {
                        val waveFrac = (pulse + waveIdx * 0.33f) % 1f
                        val radius = w * (0.28f + waveFrac * 0.52f)
                        val waveAlpha = (1f - waveFrac).coerceIn(0f, 1f) * 0.85f
                        drawCircle(
                            color = if (waveIdx % 2 == 0) EnergyHigh.copy(alpha = waveAlpha) else WifiCyan.copy(alpha = waveAlpha),
                            radius = radius,
                            center = Offset(cx, auraCy + h * 0.06f),
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                    }
                }

                if (coffeeBoostActive) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MangoGold.copy(alpha = 0.24f),
                                Color(0xFFFF6D00).copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(cx, auraCy),
                            radius = w * 0.62f
                        ),
                        radius = w * 0.62f,
                        center = Offset(cx, auraCy)
                    )
                    for (wisp in 0..2) {
                        val wispFrac = (pulse + wisp * 0.33f) % 1f
                        val wx = cx + (wisp - 1) * w * 0.22f + sin(runPhase * 2f + wisp) * w * 0.05f
                        val wy = auraCy + h * (0.22f - wispFrac * 0.58f)
                        val wispAlpha = (1f - wispFrac).coerceIn(0f, 0.78f)
                        drawCircle(
                            color = Color(0xFFFFF3E0).copy(alpha = wispAlpha * 0.75f),
                            radius = w * (0.052f + wispFrac * 0.038f),
                            center = Offset(wx, wy)
                        )
                    }
                }
            }

            // 6. Translucent 3D Holographic Protective Shield Dome
            if (shieldActive) {
                val shieldCy = h * 0.48f + poseShiftPx
                val r = w * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            WifiCyan.copy(alpha = 0.16f),
                            WifiCyan.copy(alpha = 0.44f)
                        ),
                        center = Offset(cx, shieldCy),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(cx, shieldCy)
                )
                drawCircle(
                    color = WifiCyan.copy(alpha = 0.88f),
                    radius = r,
                    center = Offset(cx, shieldCy),
                    style = Stroke(width = 2.4.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.42f),
                    radius = r * 0.22f,
                    center = Offset(cx - r * 0.36f, shieldCy - r * 0.36f)
                )
            }
        }
    }
}

private fun DrawScope.drawEquippedAccessory3D(
    accessory: AccessoryStyle,
    headCenter: Offset,
    headRadius: Float,
    runPhase: Float,
    chasePerspective: Boolean
) {
    val cx = headCenter.x
    val cy = headCenter.y
    val tailWave = sin(runPhase - 0.55f) * headRadius * 0.28f

    when (accessory) {
        AccessoryStyle.NONE -> Unit

        AccessoryStyle.COOL_SHADES -> {
            if (chasePerspective) {
                // Sleek neon temple arms wrapping around the sides of the head from behind
                for (side in listOf(-1f, 1f)) {
                    drawLine(
                        color = WifiCyan,
                        start = Offset(cx + side * headRadius * 0.96f, cy - headRadius * 0.02f),
                        end = Offset(cx + side * headRadius * 0.80f, cy + headRadius * 0.06f),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                val eyeY = cy - headRadius * 0.10f
                val lensW = headRadius * 0.64f
                val lensH = headRadius * 0.38f
                drawLine(
                    color = Color(0xFF0E1320),
                    start = Offset(cx - headRadius * 0.12f, eyeY + lensH * 0.28f),
                    end = Offset(cx + headRadius * 0.12f, eyeY + lensH * 0.28f),
                    strokeWidth = 2.4.dp.toPx()
                )
                for (side in listOf(-1f, 1f)) {
                    val lx = if (side < 0f) cx - lensW - headRadius * 0.08f else cx + headRadius * 0.08f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF0A1228), Color(0xFF005F73))),
                        topLeft = Offset(lx, eyeY),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = WifiCyan,
                        topLeft = Offset(lx, eyeY),
                        size = Size(lensW, lensH),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(lx + lensW * 0.18f, eyeY + lensH * 0.22f),
                        end = Offset(lx + lensW * 0.42f, eyeY + lensH * 0.72f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        AccessoryStyle.BASEBALL_CAP -> {
            val capTop = cy - headRadius * 1.24f
            val capH = headRadius * 0.62f
            drawArc(
                brush = Brush.verticalGradient(listOf(SunsetCoral, Color(0xFFB71C1C))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headRadius * 0.98f, capTop),
                size = Size(headRadius * 1.96f, capH * 2f)
            )
            if (chasePerspective) {
                // Rear snapback strap & buckle seen from behind!
                drawRoundRect(
                    color = Color(0xFF1E2B6F),
                    topLeft = Offset(cx - headRadius * 0.42f, capTop + capH * 0.80f),
                    size = Size(headRadius * 0.84f, headRadius * 0.20f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            } else {
                drawRoundRect(
                    color = Color(0xFF1E2B6F),
                    topLeft = Offset(cx - headRadius * 0.98f, capTop + capH * 0.82f),
                    size = Size(headRadius * 2.12f, headRadius * 0.22f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(
                    color = MangoGold,
                    radius = headRadius * 0.14f,
                    center = Offset(cx, capTop + capH * 0.45f)
                )
            }
        }

        AccessoryStyle.STAR_HEADBAND -> {
            val bandTop = cy - headRadius * 1.08f
            drawArc(
                color = MangoGold,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - headRadius * 1.00f, bandTop),
                size = Size(headRadius * 2.00f, headRadius * 1.65f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            for ((dx, dy, r) in listOf(
                Triple(-0.44f, -1.04f, 0.16f),
                Triple(0f, -1.20f, 0.22f),
                Triple(0.44f, -1.04f, 0.16f)
            )) {
                val sx = cx + headRadius * dx
                val sy = cy + headRadius * dy
                drawCircle(MangoGold, radius = headRadius * r, center = Offset(sx, sy))
                drawCircle(Color.White, radius = headRadius * r * 0.45f, center = Offset(sx, sy))
            }
        }

        AccessoryStyle.GAMER_HEADSET -> {
            val topY = cy - headRadius * 1.15f
            drawArc(
                color = Color(0xFF2B194D),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(cx - headRadius * 1.08f, topY),
                size = Size(headRadius * 2.16f, headRadius * 2.05f),
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = WifiCyan,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - headRadius * 1.08f, topY),
                size = Size(headRadius * 2.16f, headRadius * 2.05f),
                style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
            )
            val earW = headRadius * 0.34f
            val earH = headRadius * 0.66f
            for (side in listOf(-1f, 1f)) {
                val ex = if (side < 0f) cx - headRadius * 1.18f else cx + headRadius * 0.84f
                drawRoundRect(
                    color = Color(0xFF1B1233),
                    topLeft = Offset(ex, cy - earH * 0.42f),
                    size = Size(earW, earH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = if (side < 0f) WifiCyan else BerryMom,
                    topLeft = Offset(ex + earW * 0.22f, cy - earH * 0.22f),
                    size = Size(earW * 0.56f, earH * 0.5f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }

        AccessoryStyle.TURBO_BANDANA -> {
            val bandY = cy - headRadius * 0.58f
            drawRoundRect(
                color = EnergyHigh,
                topLeft = Offset(cx - headRadius * 1.00f, bandY),
                size = Size(headRadius * 2.00f, headRadius * 0.26f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Fluttering bandana knot & tails streaming in the wind!
            val tailStartX = if (chasePerspective) cx else cx + headRadius * 0.92f
            drawCircle(EnergyHigh, radius = headRadius * 0.16f, center = Offset(tailStartX, bandY + headRadius * 0.13f))
            drawLine(
                color = EnergyHigh,
                start = Offset(tailStartX, bandY + headRadius * 0.14f),
                end = Offset(tailStartX + headRadius * 0.62f + tailWave, bandY + headRadius * 0.52f),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = WifiCyan,
                start = Offset(tailStartX, bandY + headRadius * 0.16f),
                end = Offset(tailStartX + headRadius * 0.48f - tailWave * 0.7f, bandY + headRadius * 0.76f),
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        AccessoryStyle.GOLDEN_CROWN -> {
            val baseY = cy - headRadius * 0.94f
            val crownW = headRadius * 1.28f
            val crownH = headRadius * 0.64f
            val left = cx - crownW * 0.5f
            val crownPath = Path().apply {
                moveTo(left, baseY)
                lineTo(left - crownW * 0.06f, baseY - crownH * 0.88f)
                lineTo(cx - crownW * 0.22f, baseY - crownH * 0.42f)
                lineTo(cx, baseY - crownH * 1.08f)
                lineTo(cx + crownW * 0.22f, baseY - crownH * 0.42f)
                lineTo(left + crownW * 1.06f, baseY - crownH * 0.88f)
                lineTo(left + crownW, baseY)
                close()
            }
            drawPath(
                path = crownPath,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFEA70), MangoGold, Color(0xFFD98200)))
            )
            drawPath(
                path = crownPath,
                color = Color.White.copy(alpha = 0.7f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(WifiCyan, radius = headRadius * 0.11f, center = Offset(cx, baseY - crownH * 0.26f))
            drawCircle(BerryMom, radius = headRadius * 0.08f, center = Offset(cx - crownW * 0.28f, baseY - crownH * 0.22f))
            drawCircle(BerryMom, radius = headRadius * 0.08f, center = Offset(cx + crownW * 0.28f, baseY - crownH * 0.22f))
        }
    }
}
