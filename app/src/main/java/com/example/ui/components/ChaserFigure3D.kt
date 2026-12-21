package com.example.ui.components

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.AccessoryStyle
import com.example.game.ChaserType
import com.example.game.FamilyCharacter
import com.example.game.OutfitStyle
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium 3D cartoon animated chaser renderer supporting:
 *  - CARO (La Madre, with customizable shop outfits & accessories)
 *  - LA_NUTRIOLOGA (white lab coat, mint blouse, glossy high ponytail, nutrition clipboard & green apple!)
 *  - LA_CANIVARE (burgundy teacher cardigan, tortoiseshell glasses, voluminous bun with yellow pencil, waving homework folder!)
 */
@Composable
fun AnimatedChaserFigure(
    chaser: ChaserType,
    runPhase: Float,
    modifier: Modifier = Modifier,
    height: Dp = 136.dp,
    leanTilt: Float = 0f,
    warningAura: Boolean = false,
    isFrustrated: Boolean = false,
    isSurging: Boolean = false,
    entranceProgress: Float = 1f,
    caroOutfitStyle: OutfitStyle = OutfitStyle.ORIGINAL,
    caroAccessoryStyle: AccessoryStyle = AccessoryStyle.NONE,
    showDust: Boolean = true,
    chasePerspective: Boolean = true
) {
    // Use the dedicated 2x2 3D cartoon sprite sheets (rear view when chasing in-run, front view in menus)
    val targetSheetRes = if (chasePerspective) chaser.rearSpriteSheetRes else chaser.spriteSheetRes
    if (rememberSpriteSheetBitmap(targetSheetRes) != null) {
        SpriteChaserFigure3D(
            chaser = chaser,
            runPhase = runPhase,
            modifier = modifier,
            height = height,
            leanTilt = leanTilt,
            warningAura = warningAura,
            isFrustrated = isFrustrated,
            isSurging = isSurging,
            entranceProgress = entranceProgress,
            caroOutfitStyle = caroOutfitStyle,
            caroAccessoryStyle = caroAccessoryStyle,
            showDust = showDust,
            chasePerspective = chasePerspective
        )
        return
    }

    val entranceScale = (0.72f + entranceProgress.coerceIn(0f, 1f) * 0.28f)
    val entranceAlpha = entranceProgress.coerceIn(0.1f, 1f)

    if (chaser == ChaserType.CARO) {
        AnimatedRunnerFigure(
            character = FamilyCharacter.CARO,
            runPhase = runPhase,
            modifier = modifier
                .scale(entranceScale)
                .alpha(entranceAlpha),
            height = height,
            leanTilt = leanTilt,
            holdingPhone = false,
            warningAura = warningAura,
            outfitStyle = caroOutfitStyle,
            accessoryStyle = caroAccessoryStyle,
            showDust = showDust,
            chasePerspective = chasePerspective,
            isFrustrated = isFrustrated
        )
        return
    }

    val width = if (chasePerspective) height * 0.78f else height * 0.84f
    val smoothLean by animateFloatAsState(
        targetValue = leanTilt.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "chaserLean"
    )
    val frustrationBlend by animateFloatAsState(
        targetValue = if (isFrustrated) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "chaserFrustration"
    )

    val blinkProgress = if (!chasePerspective) {
        val blinkTransition = rememberInfiniteTransition(label = "chaserBlink")
        val cycle by blinkTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "chaserBlinkCycle"
        )
        when {
            cycle in 0.92f..0.955f -> ((cycle - 0.92f) / 0.035f).coerceIn(0f, 1f)
            cycle in 0.955f..0.99f -> (1f - (cycle - 0.955f) / 0.035f).coerceIn(0f, 1f)
            else -> 0f
        }
    } else {
        0f
    }

    val stride = sin(runPhase)
    val oppStride = sin(runPhase + PI.toFloat())
    val smoothBounce = (sin(runPhase * 2f - PI.toFloat() * 0.5f) * 0.5f + 0.5f)
    val tiltDeg = smoothLean * (if (chasePerspective) 11f else 8f) +
        stride * 2.2f +
        frustrationBlend * sin(runPhase * 5.6f) * 9.5f

    val isNutriologa = chaser == ChaserType.LA_NUTRIOLOGA
    val coatLight = if (isNutriologa) Color(0xFFFDFEFF) else Color(0xFF9E2A48)
    val coatDark = if (isNutriologa) Color(0xFFD5E4E8) else Color(0xFF64152A)
    val innerShirt = if (isNutriologa) Color(0xFF2ED997) else Color(0xFFFFF4DC)
    val pantsLight = if (isNutriologa) Color(0xFF1F6F63) else Color(0xFF2D3142)
    val pantsDark = if (isNutriologa) Color(0xFF12463E) else Color(0xFF171A26)
    val shoeColor = if (isNutriologa) Color(0xFF00B894) else Color(0xFF4A2525)
    val skinLight = Color(0xFFF6C6A0)
    val skinMid = Color(0xFFE5AC84)
    val skinDark = Color(0xFFC2855E)

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .scale(entranceScale)
            .alpha(entranceAlpha)
            .semantics { contentDescription = "${chaser.displayName} persiguiendo" },
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val cx = w * 0.5f

            // 1. Anchored Ground Perspective Shadow
            val shadowScale = (1f - smoothBounce * 0.12f).coerceIn(0.84f, 1.05f)
            val shadowW = w * 0.82f * shadowScale
            val shadowH = h * 0.085f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.54f), Color.Black.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx, h * 0.945f),
                    radius = (shadowW * 0.58f).coerceAtLeast(1f)
                ),
                topLeft = Offset(cx - shadowW * 0.5f, h * 0.945f - shadowH * 0.5f),
                size = Size(shadowW, shadowH)
            )

            // 2. Chase Dust / Surge Speed Puffs
            if (showDust) {
                val puffAlpha = ((1f - smoothBounce) * (if (isSurging) 0.58f else 0.36f)).coerceIn(0f, 0.58f)
                val puffColor = if (isSurging) chaser.accentColor else Color(0xFFE7DFD5)
                val puffOff = (1f - smoothBounce) * w * 0.15f
                drawCircle(puffColor.copy(alpha = puffAlpha), radius = w * 0.08f, center = Offset(cx - w * 0.18f - puffOff, h * 0.91f))
                drawCircle(puffColor.copy(alpha = puffAlpha * 0.72f), radius = w * 0.06f, center = Offset(cx + w * 0.16f + puffOff, h * 0.92f))
            }

            // 3. Chaser Warning / Surge Aura Ring
            if (warningAura || isSurging) {
                drawOval(
                    color = (if (isSurging) EnergyLow else chaser.accentColor).copy(alpha = 0.62f),
                    topLeft = Offset(cx - w * 0.44f, h * 0.84f),
                    size = Size(w * 0.88f, h * 0.145f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            val bouncePx = -smoothBounce * h * (if (isSurging) 0.044f else 0.036f)
            val hipSwayX = stride * w * 0.028f
            val spineTwist = -stride * w * 0.042f
            val bodyCx = cx + hipSwayX

            val hipY = h * (if (chasePerspective) 0.615f else 0.665f) + bouncePx
            val shoulderY = h * (if (chasePerspective) 0.355f else 0.425f) + bouncePx
            val headRadius = if (chasePerspective) h * 0.132f else h * 0.158f
            val headCenter = Offset(
                x = bodyCx + spineTwist * 0.25f - smoothLean * w * 0.025f,
                y = shoulderY - headRadius * 1.08f
            )

            val shoulderW = w * (if (chasePerspective) 0.46f else 0.42f)
            val waistW = shoulderW * 0.76f
            val legLength = h * (if (chasePerspective) 0.315f else 0.265f)
            val hipSpread = waistW * 0.32f

            rotate(degrees = tiltDeg, pivot = Offset(bodyCx, hipY)) {
                fun drawChaserLeg(hipX: Float, phaseVal: Float, isLeftLeg: Boolean) {
                    val sideOut = if (isLeftLeg) -1f else 1f
                    val kickBack = phaseVal.coerceAtLeast(0f)
                    val driveForward = (-phaseVal).coerceAtLeast(0f)
                    val kickCurve = kickBack * kickBack * 0.45f + kickBack * 0.55f
                    val depthScale = if (chasePerspective) (1f + phaseVal * 0.26f).coerceIn(0.80f, 1.28f) else 1f

                    val knee = if (chasePerspective) {
                        Offset(
                            hipX + sideOut * (w * 0.024f + kickCurve * w * 0.032f),
                            hipY + legLength * (0.48f - driveForward * 0.09f - kickCurve * 0.05f)
                        )
                    } else {
                        val lift = kickBack * h * 0.052f
                        val swingX = phaseVal * w * 0.13f
                        val fx = hipX + swingX
                        val fy = (hipY + legLength - lift).coerceAtMost(h * 0.925f)
                        Offset((hipX + fx) * 0.5f + swingX * 0.25f, (hipY + fy) * 0.5f - lift * 0.38f)
                    }
                    val foot = if (chasePerspective) {
                        Offset(
                            hipX + sideOut * (w * 0.034f + kickCurve * w * 0.038f),
                            (hipY + legLength * (0.98f - kickCurve * 0.36f - driveForward * 0.05f)).coerceAtMost(h * 0.935f)
                        )
                    } else {
                        Offset(
                            hipX + phaseVal * w * 0.13f,
                            (hipY + legLength - kickBack * h * 0.052f).coerceAtMost(h * 0.925f)
                        )
                    }

                    val thighR = w * (if (chasePerspective) 0.078f else 0.066f) * (0.94f + (depthScale - 1f) * 0.30f)
                    drawTaperedLimb3D(Offset(hipX, hipY), knee, thighR, thighR * 0.76f, pantsLight, pantsDark)
                    drawTaperedLimb3D(knee, foot, thighR * 0.74f, thighR * 0.56f * depthScale, pantsLight, pantsDark)
                    drawSculptedFootwear3D(
                        footCenter = foot,
                        footWidth = w * 0.172f * depthScale,
                        footHeight = h * 0.068f * depthScale,
                        shoeColor = shoeColor,
                        isBackKickSoleVisible = chasePerspective && phaseVal > 0.18f,
                        skinLight = skinLight,
                        isSandalStyle = false
                    )
                }

                // Articulated arms: right hand holds elevated thematic prop (clipboard or homework folder!),
                // left hand pumps energetically (or holds green apple for La Nutrióloga!)
                val leftShoulder = Offset(bodyCx - shoulderW * 0.48f + spineTwist * 0.35f, shoulderY + h * 0.035f)
                val rightShoulder = Offset(bodyCx + shoulderW * 0.48f + spineTwist * 0.35f, shoulderY + h * 0.035f)
                val propWave = sin(runPhase * (if (isFrustrated) 4.8f else 1.8f)) * h * (if (isFrustrated) 0.045f else 0.025f)

                val leftElbow = Offset(
                    leftShoulder.x - w * 0.11f - oppStride * w * 0.03f,
                    leftShoulder.y + h * (if (isNutriologa) 0.095f else 0.115f) - oppStride * h * 0.03f
                )
                val leftHand = if (isNutriologa) {
                    Offset(leftElbow.x - w * 0.05f, leftElbow.y - h * 0.045f + propWave * 0.6f)
                } else {
                    Offset(leftElbow.x - w * 0.03f - oppStride * w * 0.05f, leftElbow.y + h * 0.06f - oppStride * h * 0.06f)
                }

                val rightElbow = Offset(
                    rightShoulder.x + w * 0.12f,
                    rightShoulder.y + h * 0.05f - propWave * 0.4f
                )
                // Raised high waving clipboard / homework folder!
                val rightHand = Offset(
                    rightShoulder.x + w * 0.21f + stride * w * 0.025f,
                    rightShoulder.y - h * (if (isFrustrated) 0.13f else 0.075f) + propWave
                )

                val armR = w * 0.058f
                fun drawCoatArm(shoulder: Offset, elbow: Offset, hand: Offset) {
                    drawTaperedLimb3D(shoulder, elbow, armR, armR * 0.82f, coatLight, coatDark)
                    drawTaperedLimb3D(elbow, hand, armR * 0.80f, armR * 0.65f, coatLight, coatDark)
                    drawSculptedHand3D(hand, armR * 0.78f, skinLight, skinDark)
                }

                // Back leg
                if (stride < 0f) drawChaserLeg(bodyCx - hipSpread, stride, true)
                else drawChaserLeg(bodyCx + hipSpread, oppStride, false)

                // Back arm
                drawCoatArm(leftShoulder, leftElbow, leftHand)

                // Sculpted Neck + Under-chin AO
                val neckW = shoulderW * 0.26f
                drawTaperedLimb3D(
                    Offset(bodyCx + spineTwist * 0.25f, shoulderY - h * 0.065f),
                    Offset(bodyCx + spineTwist * 0.25f, shoulderY + h * 0.025f),
                    neckW * 0.46f,
                    neckW * 0.56f,
                    skinLight,
                    skinDark
                )

                // Sculpted 3D Lab Coat / Teacher Cardigan Torso with coat tails & collar lapels!
                val torsoH = (hipY - shoulderY).coerceAtLeast(12f)
                val coatTailBottom = hipY + torsoH * (if (isNutriologa) 0.56f else 0.36f)
                val coatFlutter = sin(runPhase - 0.5f) * w * 0.04f
                val coatPath = Path().apply {
                    moveTo(bodyCx - shoulderW * 0.50f + spineTwist * 0.3f, shoulderY + torsoH * 0.06f)
                    quadraticTo(bodyCx + spineTwist * 0.25f, shoulderY - torsoH * 0.06f, bodyCx + shoulderW * 0.50f + spineTwist * 0.3f, shoulderY + torsoH * 0.06f)
                    cubicTo(
                        bodyCx + shoulderW * 0.48f, shoulderY + torsoH * 0.65f,
                        bodyCx + waistW * 0.66f + coatFlutter, coatTailBottom - torsoH * 0.14f,
                        bodyCx + waistW * 0.68f + coatFlutter, coatTailBottom
                    )
                    quadraticTo(bodyCx + coatFlutter * 0.4f, coatTailBottom + torsoH * 0.09f, bodyCx - waistW * 0.68f + coatFlutter, coatTailBottom)
                    cubicTo(
                        bodyCx - waistW * 0.66f + coatFlutter, coatTailBottom - torsoH * 0.14f,
                        bodyCx - shoulderW * 0.48f, shoulderY + torsoH * 0.65f,
                        bodyCx - shoulderW * 0.50f + spineTwist * 0.3f, shoulderY + torsoH * 0.06f
                    )
                    close()
                }
                drawPath(
                    path = coatPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(shadeColor(coatLight, 1.04f), coatLight, coatDark),
                        startX = bodyCx - shoulderW * 0.55f,
                        endX = bodyCx + shoulderW * 0.55f
                    )
                )

                if (chasePerspective) {
                    // Rear tailored seam & waist belt detail for crisp 3D coat back
                    drawLine(
                        color = shadeColor(coatDark, 0.72f).copy(alpha = 0.55f),
                        start = Offset(bodyCx + spineTwist * 0.22f, shoulderY + torsoH * 0.12f),
                        end = Offset(bodyCx + coatFlutter * 0.5f, coatTailBottom - torsoH * 0.06f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        color = if (isNutriologa) chaser.accentColor else Color(0xFF4A0E1E),
                        topLeft = Offset(bodyCx - waistW * 0.48f, hipY - torsoH * 0.12f),
                        size = Size(waistW * 0.96f, torsoH * 0.14f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                } else {
                    // Front V-neck inner shirt + crisp lapels + enamel pin / cardigan buttons!
                    val vPath = Path().apply {
                        moveTo(bodyCx - shoulderW * 0.22f, shoulderY + torsoH * 0.02f)
                        lineTo(bodyCx + shoulderW * 0.22f, shoulderY + torsoH * 0.02f)
                        lineTo(bodyCx, hipY + torsoH * 0.08f)
                        close()
                    }
                    drawPath(vPath, color = innerShirt)
                    // Coat lapels
                    drawLine(
                        color = shadeColor(coatDark, 0.78f),
                        start = Offset(bodyCx - shoulderW * 0.23f, shoulderY + torsoH * 0.04f),
                        end = Offset(bodyCx, hipY + torsoH * 0.06f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = shadeColor(coatDark, 0.78f),
                        start = Offset(bodyCx + shoulderW * 0.23f, shoulderY + torsoH * 0.04f),
                        end = Offset(bodyCx, hipY + torsoH * 0.06f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    if (isNutriologa) {
                        // Cute apple-heart lapel pin on white lab coat!
                        drawCircle(Color(0xFFFF5252), radius = shoulderW * 0.07f, center = Offset(bodyCx + shoulderW * 0.24f, shoulderY + torsoH * 0.34f))
                        drawCircle(EnergyHigh, radius = shoulderW * 0.038f, center = Offset(bodyCx + shoulderW * 0.28f, shoulderY + torsoH * 0.27f))
                    } else {
                        // Cream collar wings & golden cardigan buttons
                        drawCircle(MangoGold, radius = shoulderW * 0.045f, center = Offset(bodyCx, shoulderY + torsoH * 0.45f))
                        drawCircle(MangoGold, radius = shoulderW * 0.045f, center = Offset(bodyCx, shoulderY + torsoH * 0.72f))
                    }
                }

                // Near leg
                if (stride >= 0f) drawChaserLeg(bodyCx - hipSpread, stride, true)
                else drawChaserLeg(bodyCx + hipSpread, oppStride, false)

                // Near arm holding signature prop!
                drawCoatArm(rightShoulder, rightElbow, rightHand)

                // Signature 3D Props!
                if (isNutriologa) {
                    // Fresh gleaming green apple in left hand
                    val appleR = w * 0.095f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFAEEA00), Color(0xFF43A047), Color(0xFF1B5E20)),
                            center = Offset(leftHand.x - appleR * 0.25f, leftHand.y - appleR * 0.25f),
                            radius = (appleR * 1.4f).coerceAtLeast(1f)
                        ),
                        radius = appleR,
                        center = Offset(leftHand.x, leftHand.y - appleR * 0.35f)
                    )
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = appleR * 0.26f, center = Offset(leftHand.x - appleR * 0.3f, leftHand.y - appleR * 0.65f))
                    drawLine(
                        color = Color(0xFF5D4037),
                        start = Offset(leftHand.x, leftHand.y - appleR * 1.25f),
                        end = Offset(leftHand.x + appleR * 0.15f, leftHand.y - appleR * 1.65f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Blue nutritional clipboard with chart checkmarks in right hand!
                    val boardW = w * 0.26f
                    val boardH = h * 0.165f
                    val bx = rightHand.x - boardW * 0.42f
                    val by = rightHand.y - boardH * 0.76f
                    drawRoundRect(Color(0xFF1976D2), topLeft = Offset(bx, by), size = Size(boardW, boardH), cornerRadius = CornerRadius(6f, 6f))
                    drawRoundRect(Color(0xFFFAFAFA), topLeft = Offset(bx + boardW * 0.10f, by + boardH * 0.14f), size = Size(boardW * 0.80f, boardH * 0.76f), cornerRadius = CornerRadius(3f, 3f))
                    drawRoundRect(Color(0xFFB0BEC5), topLeft = Offset(bx + boardW * 0.28f, by - boardH * 0.08f), size = Size(boardW * 0.44f, boardH * 0.18f), cornerRadius = CornerRadius(4f, 4f))
                    // Colorful nutrition rows on clipboard
                    drawCircle(Color(0xFF4CAF50), radius = boardW * 0.09f, center = Offset(bx + boardW * 0.28f, by + boardH * 0.36f))
                    drawLine(Color(0xFF455A64), Offset(bx + boardW * 0.44f, by + boardH * 0.36f), Offset(bx + boardW * 0.78f, by + boardH * 0.36f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(Color(0xFFFF7043), radius = boardW * 0.09f, center = Offset(bx + boardW * 0.28f, by + boardH * 0.66f))
                    drawLine(Color(0xFF00C896), Offset(bx + boardW * 0.44f, by + boardH * 0.66f), Offset(bx + boardW * 0.78f, by + boardH * 0.66f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                } else {
                    // La Canívare's bright blue homework folder with sticking-out white sheets & red pen!
                    val folderW = w * 0.28f
                    val folderH = h * 0.175f
                    val fx = rightHand.x - folderW * 0.40f
                    val fy = rightHand.y - folderH * 0.78f
                    // Fluttering white homework sheets sticking out the top
                    drawRoundRect(Color(0xFFFFFDE7), topLeft = Offset(fx + folderW * 0.10f, fy - folderH * 0.18f), size = Size(folderW * 0.78f, folderH * 0.42f), cornerRadius = CornerRadius(3f, 3f))
                    drawRoundRect(Color(0xFF2196F3), topLeft = Offset(fx, fy), size = Size(folderW, folderH), cornerRadius = CornerRadius(6f, 6f))
                    drawRoundRect(Color(0xFF0D47A1), topLeft = Offset(fx, fy), size = Size(folderW * 0.18f, folderH), cornerRadius = CornerRadius(4f, 4f))
                    // Homework lines on folder cover
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(fx + folderW * 0.28f, fy + folderH * 0.38f), Offset(fx + folderW * 0.84f, fy + folderH * 0.38f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(MangoGold, Offset(fx + folderW * 0.28f, fy + folderH * 0.62f), Offset(fx + folderW * 0.72f, fy + folderH * 0.62f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    // Red teacher grading pen clipped to corner
                    drawLine(Color(0xFFE53935), Offset(fx + folderW * 0.82f, fy - folderH * 0.12f), Offset(fx + folderW * 0.90f, fy + folderH * 0.22f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                }

                // Sculpted Chaser Head, Signature Hairstyle & Accessories!
                drawChaserHeadAndHair3D(
                    isNutriologa = isNutriologa,
                    headCenter = headCenter,
                    headRadius = headRadius,
                    runPhase = runPhase,
                    leanTilt = smoothLean,
                    chasePerspective = chasePerspective,
                    blinkProgress = blinkProgress,
                    isFrustrated = isFrustrated,
                    skinLight = skinLight,
                    skinMid = skinMid,
                    skinDark = skinDark
                )

                // Comedic Frustration Exclamation Burst
                if (frustrationBlend > 0.05f) {
                    val puff = Offset(headCenter.x + headRadius * 1.02f, headCenter.y - headRadius * 0.92f)
                    drawCircle(EnergyLow.copy(alpha = 0.90f * frustrationBlend), radius = headRadius * 0.25f, center = puff)
                    drawLine(
                        color = Color.White.copy(alpha = 0.95f * frustrationBlend),
                        start = Offset(puff.x, puff.y - headRadius * 0.12f),
                        end = Offset(puff.x, puff.y + headRadius * 0.04f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White.copy(alpha = 0.95f * frustrationBlend), radius = headRadius * 0.045f, center = Offset(puff.x, puff.y + headRadius * 0.12f))
                }
            }
        }
    }
}

private fun DrawScope.drawChaserHeadAndHair3D(
    isNutriologa: Boolean,
    headCenter: Offset,
    headRadius: Float,
    runPhase: Float,
    leanTilt: Float,
    chasePerspective: Boolean,
    blinkProgress: Float,
    isFrustrated: Boolean,
    skinLight: Color,
    skinMid: Color,
    skinDark: Color
) {
    val hairDark = if (isNutriologa) Color(0xFF3A1F14) else Color(0xFF2B1B15)
    val hairMid = if (isNutriologa) Color(0xFF5D3422) else Color(0xFF472F24)
    val hairHighlight = if (isNutriologa) Color(0xFF8D553A) else Color(0xFF6E4B3B)
    val hairWave = sin(runPhase - 0.6f) * headRadius * 0.24f - leanTilt * headRadius * 0.32f

    // 1. Signature Hairstyle Back Volume
    if (isNutriologa) {
        // High energetic flowing ponytail with mint-teal scrunchie!
        val tieCenter = Offset(headCenter.x - headRadius * 0.30f, headCenter.y - headRadius * 0.96f)
        val tailTip = Offset(headCenter.x - headRadius * 1.12f + hairWave, headCenter.y + headRadius * 0.96f)
        val ponyPath = Path().apply {
            moveTo(tieCenter.x, tieCenter.y - headRadius * 0.16f)
            cubicTo(
                tieCenter.x - headRadius * 1.10f, tieCenter.y - headRadius * 0.12f,
                tailTip.x - headRadius * 0.35f, tailTip.y - headRadius * 0.55f,
                tailTip.x, tailTip.y
            )
            cubicTo(
                tailTip.x + headRadius * 0.62f, tailTip.y - headRadius * 0.35f,
                tieCenter.x + headRadius * 0.25f, tieCenter.y + headRadius * 0.52f,
                tieCenter.x + headRadius * 0.16f, tieCenter.y + headRadius * 0.14f
            )
            close()
        }
        drawPath(ponyPath, brush = Brush.verticalGradient(listOf(hairHighlight, hairMid, hairDark), startY = tieCenter.y - headRadius * 0.2f, endY = tailTip.y))
        drawCircle(Color(0xFF26A69A), radius = headRadius * 0.24f, center = tieCenter)
    } else {
        // La Canívare's voluminous high teacher bun with a yellow wooden pencil tucked through it!
        val bunCenter = Offset(headCenter.x, headCenter.y - headRadius * 1.18f)
        // Yellow wooden pencil + pink eraser sticking diagonally out of the bun!
        drawLine(
            color = Color(0xFFFFC107),
            start = Offset(bunCenter.x - headRadius * 0.85f, bunCenter.y + headRadius * 0.26f),
            end = Offset(bunCenter.x + headRadius * 1.05f, bunCenter.y - headRadius * 0.36f),
            strokeWidth = (headRadius * 0.20f).coerceAtLeast(3f),
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFFFF8A80), radius = headRadius * 0.12f, center = Offset(bunCenter.x + headRadius * 1.05f, bunCenter.y - headRadius * 0.36f))
        // Sculpted glossy hair bun
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(hairHighlight, hairMid, hairDark),
                center = Offset(bunCenter.x - headRadius * 0.18f, bunCenter.y - headRadius * 0.18f),
                radius = (headRadius * 0.85f).coerceAtLeast(1f)
            ),
            topLeft = Offset(bunCenter.x - headRadius * 0.64f, bunCenter.y - headRadius * 0.48f),
            size = Size(headRadius * 1.28f, headRadius * 0.92f)
        )
    }

    // 2. Ears & Gold Hoop Earrings
    val earOffset = headRadius * 0.95f
    val earR = headRadius * 0.22f
    for (side in listOf(-1f, 1f)) {
        val earCenter = Offset(headCenter.x + side * earOffset, headCenter.y + headRadius * 0.10f)
        drawCircle(
            brush = Brush.radialGradient(listOf(skinLight, skinDark), center = earCenter, radius = (earR * 1.2f).coerceAtLeast(1f)),
            radius = earR,
            center = earCenter
        )
        drawCircle(
            color = MangoGold,
            radius = headRadius * 0.12f,
            center = Offset(earCenter.x + side * earR * 0.14f, earCenter.y + earR * 0.72f),
            style = Stroke(width = 1.8.dp.toPx())
        )
    }

    // 3. Head Sphere with warm 3D skin shading
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skinMid, skinDark),
            center = Offset(headCenter.x - headRadius * 0.24f, headCenter.y - headRadius * 0.22f),
            radius = (headRadius * 1.45f).coerceAtLeast(1f)
        ),
        topLeft = Offset(headCenter.x - headRadius * 0.95f, headCenter.y - headRadius * 0.98f),
        size = Size(headRadius * 1.90f, headRadius * 1.96f)
    )

    if (chasePerspective) {
        // Rear sculpted hair crown with silky anisotropic sheen
        val crownPath = Path().apply {
            moveTo(headCenter.x - headRadius * 1.00f, headCenter.y + headRadius * 0.18f)
            cubicTo(
                headCenter.x - headRadius * 1.06f, headCenter.y - headRadius * 0.82f,
                headCenter.x - headRadius * 0.45f, headCenter.y - headRadius * 1.12f,
                headCenter.x, headCenter.y - headRadius * 1.10f
            )
            cubicTo(
                headCenter.x + headRadius * 0.45f, headCenter.y - headRadius * 1.12f,
                headCenter.x + headRadius * 1.06f, headCenter.y - headRadius * 0.82f,
                headCenter.x + headRadius * 1.00f, headCenter.y + headRadius * 0.18f
            )
            quadraticTo(headCenter.x + headRadius * 0.50f, headCenter.y + headRadius * 0.68f, headCenter.x, headCenter.y + headRadius * 0.62f)
            quadraticTo(headCenter.x - headRadius * 0.50f, headCenter.y + headRadius * 0.68f, headCenter.x - headRadius * 1.00f, headCenter.y + headRadius * 0.18f)
            close()
        }
        drawPath(crownPath, brush = Brush.verticalGradient(listOf(hairHighlight, hairMid, hairDark), startY = headCenter.y - headRadius * 1.1f, endY = headCenter.y + headRadius * 0.7f))
        drawArc(
            color = Color(0xFFB38466).copy(alpha = 0.56f),
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headRadius * 0.76f, headCenter.y - headRadius * 0.82f),
            size = Size(headRadius * 1.52f, headRadius * 0.84f),
            style = Stroke(width = (headRadius * 0.15f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )
        // Temple tips of glasses visible on sides for La Canívare!
        if (!isNutriologa) {
            for (side in listOf(-1f, 1f)) {
                drawLine(
                    color = Color(0xFF3E2723),
                    start = Offset(headCenter.x + side * headRadius * 0.96f, headCenter.y - headRadius * 0.04f),
                    end = Offset(headCenter.x + side * headRadius * 0.82f, headCenter.y + headRadius * 0.04f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    } else {
        // Expressive Front 3/4 Portrait Face (Lobby / Chaser Spotlight)
        val eyeOpen = (1f - blinkProgress).coerceIn(0.08f, 1f)
        val eyeY = headCenter.y + headRadius * 0.04f
        val eyeSpacing = headRadius * 0.38f
        val eyeR = headRadius * 0.185f

        for (side in listOf(-1f, 1f)) {
            val ex = headCenter.x + side * eyeSpacing
            // Rosy cheek blush
            drawOval(
                color = Color(0xFFFF8A80).copy(alpha = 0.24f),
                topLeft = Offset(headCenter.x + side * headRadius * 0.44f - headRadius * 0.20f, headCenter.y + headRadius * 0.24f),
                size = Size(headRadius * 0.40f, headRadius * 0.20f)
            )
            if (eyeOpen > 0.22f) {
                drawOval(Color(0xFFFFFBF8), Offset(ex - eyeR * 1.1f, eyeY - eyeR * 1.04f * eyeOpen), Size(eyeR * 2.2f, eyeR * 2.08f * eyeOpen))
                drawOval(Color(0xFF2B1810), Offset(ex - eyeR * 0.86f, eyeY - eyeR * 0.86f * eyeOpen), Size(eyeR * 1.72f, eyeR * 1.72f * eyeOpen))
                drawCircle(Color.White, radius = eyeR * 0.30f, center = Offset(ex - eyeR * 0.26f, eyeY - eyeR * 0.24f * eyeOpen))
                drawCircle(Color.White.copy(alpha = 0.85f), radius = eyeR * 0.14f, center = Offset(ex + eyeR * 0.24f, eyeY + eyeR * 0.20f * eyeOpen))
            } else {
                drawArc(
                    color = Color(0xFF281A14),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(ex - eyeR, eyeY - eyeR * 0.4f),
                    size = Size(eyeR * 2f, eyeR * 0.9f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Expressive eyebrows (playful raised brow for Nutrióloga; determined furrowed brow for Canívare!)
            val browY = eyeY - headRadius * 0.32f
            val innerTilt = if (isNutriologa && side < 0f && !isFrustrated) -headRadius * 0.08f else headRadius * 0.09f
            drawLine(
                color = hairMid,
                start = Offset(ex - side * eyeR * 0.90f, browY + innerTilt),
                end = Offset(ex + side * eyeR * 0.96f, browY - innerTilt * 0.45f),
                strokeWidth = (headRadius * 0.115f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        }

        // Stylish Tortoiseshell Teacher Glasses for La Canívare!
        if (!isNutriologa) {
            val gW = headRadius * 0.66f
            val gH = headRadius * 0.46f
            val gY = eyeY - gH * 0.48f
            drawLine(Color(0xFF3E2723), Offset(headCenter.x - headRadius * 0.10f, eyeY - headRadius * 0.02f), Offset(headCenter.x + headRadius * 0.10f, eyeY - headRadius * 0.02f), strokeWidth = 2.2.dp.toPx())
            for (side in listOf(-1f, 1f)) {
                val gx = if (side < 0f) headCenter.x - gW - headRadius * 0.08f else headCenter.x + headRadius * 0.08f
                drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(gx, gY), Size(gW, gH), CornerRadius(7f, 7f))
                drawRoundRect(Color(0xFF3E2723), Offset(gx, gY), Size(gW, gH), CornerRadius(7f, 7f), style = Stroke(width = 2.3.dp.toPx()))
                drawLine(Color.White.copy(alpha = 0.52f), Offset(gx + gW * 0.18f, gY + gH * 0.22f), Offset(gx + gW * 0.38f, gY + gH * 0.72f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
        }

        // Nose & Smile / Expressive Teacher Grin
        val noseY = headCenter.y + headRadius * 0.24f
        drawOval(skinDark.copy(alpha = 0.62f), Offset(headCenter.x - headRadius * 0.08f, noseY), Size(headRadius * 0.16f, headRadius * 0.10f))
        val mouthY = headCenter.y + headRadius * 0.46f
        if (isFrustrated) {
            drawOval(Color(0xFF7A2828), Offset(headCenter.x - headRadius * 0.18f, mouthY - headRadius * 0.02f), Size(headRadius * 0.36f, headRadius * 0.22f))
        } else if (isNutriologa) {
            drawArc(
                color = Color(0xFFB54949),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(headCenter.x - headRadius * 0.26f, mouthY - headRadius * 0.10f),
                size = Size(headRadius * 0.52f, headRadius * 0.26f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                color = Color(0xFF9C3E3A),
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headRadius * 0.28f, mouthY - headRadius * 0.10f),
                size = Size(headRadius * 0.56f, headRadius * 0.30f)
            )
            drawLine(Color.White.copy(alpha = 0.90f), Offset(headCenter.x - headRadius * 0.18f, mouthY + headRadius * 0.02f), Offset(headCenter.x + headRadius * 0.18f, mouthY + headRadius * 0.02f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }

        // Sculpted Side-Swept Front Hair Crown
        val frontHair = Path().apply {
            moveTo(headCenter.x - headRadius * 1.02f, headCenter.y - headRadius * 0.04f)
            cubicTo(
                headCenter.x - headRadius * 1.08f, headCenter.y - headRadius * 0.88f,
                headCenter.x - headRadius * 0.45f, headCenter.y - headRadius * 1.14f,
                headCenter.x, headCenter.y - headRadius * 1.10f
            )
            cubicTo(
                headCenter.x + headRadius * 0.45f, headCenter.y - headRadius * 1.14f,
                headCenter.x + headRadius * 1.08f, headCenter.y - headRadius * 0.88f,
                headCenter.x + headRadius * 1.02f, headCenter.y - headRadius * 0.04f
            )
            lineTo(headCenter.x + headRadius * 0.84f, headCenter.y - headRadius * 0.34f)
            quadraticTo(headCenter.x + headRadius * 0.25f, headCenter.y - headRadius * 0.56f, headCenter.x - headRadius * 0.18f, headCenter.y - headRadius * 0.46f)
            quadraticTo(headCenter.x - headRadius * 0.62f, headCenter.y - headRadius * 0.38f, headCenter.x - headRadius * 0.84f, headCenter.y - headRadius * 0.28f)
            close()
        }
        drawPath(frontHair, brush = Brush.verticalGradient(listOf(hairHighlight, hairMid, hairDark), startY = headCenter.y - headRadius * 1.1f, endY = headCenter.y - headRadius * 0.2f))
        drawArc(
            color = Color(0xFFB38466).copy(alpha = 0.52f),
            startAngle = 212f,
            sweepAngle = 116f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headRadius * 0.72f, headCenter.y - headRadius * 0.92f),
            size = Size(headRadius * 1.44f, headRadius * 0.60f),
            style = Stroke(width = (headRadius * 0.12f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        )
    }
}
