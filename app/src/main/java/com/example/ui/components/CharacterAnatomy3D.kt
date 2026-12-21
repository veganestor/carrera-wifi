package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.FamilyCharacter
import com.example.game.OutfitStyle
import com.example.ui.theme.BerryMom
import com.example.ui.theme.MangoGold
import com.example.ui.theme.WifiCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class CharacterExpression {
    NORMAL,
    EXCITED,
    HIT_WINCE,
    CELEBRATING,
    DETERMINED,
    FRUSTRATED
}

internal data class CharacterOutfitPalette(
    val shirtLight: Color,
    val shirtDark: Color,
    val pantsLight: Color,
    val pantsDark: Color,
    val shoeColor: Color,
    val isLongPants: Boolean,
    val accentStripe: Color? = null,
    val capeColor: Color? = null,
    val skinLight: Color = Color(0xFFF6CBA8),
    val skinMid: Color = Color(0xFFE6B088),
    val skinDark: Color = Color(0xFFC58B65),
    val isSleeveless: Boolean = false
)

internal fun outfitPaletteFor(
    character: FamilyCharacter,
    style: OutfitStyle
): CharacterOutfitPalette {
    val defaultLongPants = character == FamilyCharacter.CARO
    return when (style) {
        OutfitStyle.ORIGINAL -> when (character) {
            FamilyCharacter.GIULY -> CharacterOutfitPalette(
                shirtLight = Color(0xFFFF6D5E),
                shirtDark = Color(0xFFC8382F),
                pantsLight = Color(0xFF6B7D49),
                pantsDark = Color(0xFF45542B),
                shoeColor = Color(0xFF3E3A39),
                isLongPants = false,
                isSleeveless = true
            )
            FamilyCharacter.LUDMA -> CharacterOutfitPalette(
                shirtLight = Color(0xFFE2EE38),
                shirtDark = Color(0xFFA0B414),
                pantsLight = Color(0xFFA8B884),
                pantsDark = Color(0xFF7B8C57),
                shoeColor = Color(0xFF403D3B),
                isLongPants = false,
                isSleeveless = true
            )
            FamilyCharacter.NESTOR -> CharacterOutfitPalette(
                shirtLight = Color(0xFF284370),
                shirtDark = Color(0xFF13223D),
                pantsLight = Color(0xFF5D626B),
                pantsDark = Color(0xFF363A42),
                shoeColor = Color(0xFF223452),
                isLongPants = false,
                isSleeveless = true
            )
            FamilyCharacter.CARO -> CharacterOutfitPalette(
                shirtLight = Color(0xFFFDF8F0),
                shirtDark = Color(0xFFD7CEC0),
                pantsLight = Color(0xFF2E3038),
                pantsDark = Color(0xFF14161C),
                shoeColor = Color(0xFF413530),
                isLongPants = true,
                isSleeveless = true
            )
        }
        OutfitStyle.NEON_GAMER -> CharacterOutfitPalette(
            shirtLight = Color(0xFF2B205C),
            shirtDark = Color(0xFF110B2B),
            pantsLight = Color(0xFF1E2D58),
            pantsDark = Color(0xFF0D1630),
            shoeColor = WifiCyan,
            isLongPants = true,
            accentStripe = WifiCyan
        )
        OutfitStyle.PAJAMA_COZY -> CharacterOutfitPalette(
            shirtLight = Color(0xFFC9A7FF),
            shirtDark = Color(0xFF8B62D8),
            pantsLight = Color(0xFFB388FF),
            pantsDark = Color(0xFF7A4DFF),
            shoeColor = Color(0xFFFFD180),
            isLongPants = true,
            accentStripe = MangoGold
        )
        OutfitStyle.SPORT_PRO -> CharacterOutfitPalette(
            shirtLight = Color(0xFF1CD982),
            shirtDark = Color(0xFF0B8C50),
            pantsLight = Color(0xFF23293D),
            pantsDark = Color(0xFF111522),
            shoeColor = Color(0xFFFFFFFF),
            isLongPants = defaultLongPants,
            accentStripe = Color.White
        )
        OutfitStyle.SUPER_HERO -> CharacterOutfitPalette(
            shirtLight = Color(0xFFE83A36),
            shirtDark = Color(0xFF991513),
            pantsLight = Color(0xFF1F3C8E),
            pantsDark = Color(0xFF0F2054),
            shoeColor = MangoGold,
            isLongPants = true,
            accentStripe = MangoGold,
            capeColor = Color(0xFFFFB703)
        )
        OutfitStyle.GALAXY_VIP -> CharacterOutfitPalette(
            shirtLight = Color(0xFF802EC6),
            shirtDark = Color(0xFF26004A),
            pantsLight = Color(0xFF3E0970),
            pantsDark = Color(0xFF11002E),
            shoeColor = MangoGold,
            isLongPants = true,
            accentStripe = WifiCyan,
            capeColor = BerryMom
        )
        OutfitStyle.CYBER_NINJA -> CharacterOutfitPalette(
            shirtLight = Color(0xFF20283B),
            shirtDark = Color(0xFF0A0E18),
            pantsLight = Color(0xFF171D2C),
            pantsDark = Color(0xFF090C14),
            shoeColor = Color(0xFF00E676),
            isLongPants = true,
            accentStripe = Color(0xFF00E676)
        )
        OutfitStyle.WIFI_WIZARD -> CharacterOutfitPalette(
            shirtLight = Color(0xFF2145B8),
            shirtDark = Color(0xFF0F1F5C),
            pantsLight = Color(0xFF332F88),
            pantsDark = Color(0xFF1D1A4A),
            shoeColor = WifiCyan,
            isLongPants = true,
            accentStripe = WifiCyan,
            capeColor = Color(0xFF00D4FF)
        )
        OutfitStyle.GOLDEN_CHAMPION -> CharacterOutfitPalette(
            shirtLight = Color(0xFFFFD857),
            shirtDark = Color(0xFFD67E00),
            pantsLight = Color(0xFF212D5C),
            pantsDark = Color(0xFF0E1433),
            shoeColor = Color(0xFFFFEA70),
            isLongPants = true,
            accentStripe = Color.White,
            capeColor = Color(0xFFFFF8E1)
        )
    }
}

internal fun shadeColor(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

/**
 * Draws an anatomically tapered, 3D-shaded organic limb segment (quadriceps, calf, bicep, forearm)
 * with directional cylindrical lighting, subtle rim highlight, and smooth joint caps.
 */
internal fun DrawScope.drawTaperedLimb3D(
    start: Offset,
    end: Offset,
    startRadius: Float,
    endRadius: Float,
    lightColor: Color,
    darkColor: Color
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(0.01f)
    val nx = -dy / len
    val ny = dx / len

    val sLeft = Offset(start.x + nx * startRadius, start.y + ny * startRadius)
    val sRight = Offset(start.x - nx * startRadius, start.y - ny * startRadius)
    val eRight = Offset(end.x - nx * endRadius, end.y - ny * endRadius)
    val eLeft = Offset(end.x + nx * endRadius, end.y + ny * endRadius)

    val brush = Brush.linearGradient(
        colors = listOf(lightColor, lightColor, darkColor),
        start = Offset((sLeft.x + eLeft.x) * 0.5f, (sLeft.y + eLeft.y) * 0.5f),
        end = Offset((sRight.x + eRight.x) * 0.5f, (sRight.y + eRight.y) * 0.5f)
    )

    val path = Path().apply {
        moveTo(sLeft.x, sLeft.y)
        lineTo(eLeft.x, eLeft.y)
        lineTo(eRight.x, eRight.y)
        lineTo(sRight.x, sRight.y)
        close()
    }
    drawPath(path, brush = brush)
    // Smooth rounded joint caps at both ends so knees, elbows & shoulders never show seams
    drawCircle(brush = brush, radius = startRadius, center = start)
    drawCircle(brush = brush, radius = endRadius, center = end)

    // Soft 3D cylindrical specular highlight along the lit edge
    drawLine(
        color = Color.White.copy(alpha = 0.22f),
        start = Offset(start.x + nx * startRadius * 0.45f, start.y + ny * startRadius * 0.45f),
        end = Offset(end.x + nx * endRadius * 0.45f, end.y + ny * endRadius * 0.45f),
        strokeWidth = (startRadius * 0.34f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
}

/**
 * Draws a sculpted 3D sneaker or sandal with heel counter, midsole, lacing/strap accent,
 * and visible ribbed outsole tread when kicking back toward the chase camera!
 */
internal fun DrawScope.drawSculptedFootwear3D(
    footCenter: Offset,
    footWidth: Float,
    footHeight: Float,
    shoeColor: Color,
    isBackKickSoleVisible: Boolean,
    skinLight: Color,
    isSandalStyle: Boolean
) {
    val left = footCenter.x - footWidth * 0.5f
    val top = footCenter.y - footHeight * 0.44f

    if (isBackKickSoleVisible) {
        // Raised sneaker/sandal seen from behind — shows crisp white midsole + textured outsole tread!
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(shadeColor(shoeColor, 1.15f), shadeColor(shoeColor, 0.72f)),
                startY = top,
                endY = top + footHeight
            ),
            topLeft = Offset(left, top - footHeight * 0.14f),
            size = Size(footWidth, footHeight * 1.12f),
            cornerRadius = CornerRadius(footHeight * 0.45f, footHeight * 0.45f)
        )
        // Bright athletic sole pad
        drawRoundRect(
            color = Color(0xFFF2F5FA),
            topLeft = Offset(left + footWidth * 0.10f, top + footHeight * 0.12f),
            size = Size(footWidth * 0.80f, footHeight * 0.78f),
            cornerRadius = CornerRadius(footHeight * 0.35f, footHeight * 0.35f)
        )
        // Tread grip lines across the sneaker sole
        val treadColor = shadeColor(shoeColor, 0.65f).copy(alpha = 0.55f)
        for (row in 0..2) {
            val ty = top + footHeight * (0.30f + row * 0.21f)
            drawLine(
                color = treadColor,
                start = Offset(footCenter.x - footWidth * 0.28f, ty),
                end = Offset(footCenter.x + footWidth * 0.28f, ty),
                strokeWidth = (footHeight * 0.10f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
        }
        return
    }

    // Standard / planted 3D footwear silhouette
    if (isSandalStyle) {
        // Dark contoured sole + skin foot + dual dark straps (matching Giuly & Ludma's original look)
        drawRoundRect(
            color = shoeColor,
            topLeft = Offset(left, top + footHeight * 0.42f),
            size = Size(footWidth, footHeight * 0.58f),
            cornerRadius = CornerRadius(footHeight * 0.32f, footHeight * 0.32f)
        )
        drawRoundRect(
            color = skinLight,
            topLeft = Offset(left + footWidth * 0.10f, top + footHeight * 0.08f),
            size = Size(footWidth * 0.80f, footHeight * 0.52f),
            cornerRadius = CornerRadius(footHeight * 0.30f, footHeight * 0.30f)
        )
        drawLine(
            color = shoeColor,
            start = Offset(left + footWidth * 0.12f, top + footHeight * 0.30f),
            end = Offset(left + footWidth * 0.88f, top + footHeight * 0.30f),
            strokeWidth = (footHeight * 0.24f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    } else {
        // Athletic 3D sneaker with upper body, collar highlight, and crisp white midsole
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(shadeColor(shoeColor, 1.2f), shadeColor(shoeColor, 0.72f)),
                startY = top,
                endY = top + footHeight
            ),
            topLeft = Offset(left, top),
            size = Size(footWidth, footHeight * 0.88f),
            cornerRadius = CornerRadius(footHeight * 0.42f, footHeight * 0.42f)
        )
        // White cushioned athletic midsole stripe
        drawRoundRect(
            color = Color(0xFFF5F7FB),
            topLeft = Offset(left + footWidth * 0.04f, top + footHeight * 0.66f),
            size = Size(footWidth * 0.92f, footHeight * 0.28f),
            cornerRadius = CornerRadius(footHeight * 0.18f, footHeight * 0.18f)
        )
        // Specular toe-box gleam
        drawRoundRect(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(left + footWidth * 0.16f, top + footHeight * 0.14f),
            size = Size(footWidth * 0.54f, footHeight * 0.22f),
            cornerRadius = CornerRadius(footHeight * 0.14f, footHeight * 0.14f)
        )
    }
}

/**
 * Draws a sculpted realistic hand with soft palm shading & thumb contour.
 */
internal fun DrawScope.drawSculptedHand3D(
    center: Offset,
    radius: Float,
    skinLight: Color,
    skinDark: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skinDark),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = (radius * 1.25f).coerceAtLeast(1f)
        ),
        radius = radius,
        center = center
    )
    // Subtle curled thumb highlight
    drawCircle(
        color = skinLight,
        radius = radius * 0.46f,
        center = Offset(center.x + radius * 0.58f, center.y - radius * 0.12f)
    )
}

/**
 * Draws a 3D-shaded realistic sculpted torso with natural shoulders, neck/collar, cloth folds,
 * waist seam, shorts/trousers pelvis, and character/shop outfit details!
 */
internal fun DrawScope.drawSculptedTorsoAndPelvis3D(
    character: FamilyCharacter,
    outfit: CharacterOutfitPalette,
    outfitStyle: OutfitStyle,
    cx: Float,
    shoulderY: Float,
    hipY: Float,
    shoulderW: Float,
    waistW: Float,
    spineTwistPx: Float,
    chasePerspective: Boolean
) {
    val torsoH = (hipY - shoulderY).coerceAtLeast(12f)
    val leftShoulderX = cx - shoulderW * 0.5f + spineTwistPx * 0.35f
    val rightShoulderX = cx + shoulderW * 0.5f + spineTwistPx * 0.35f
    val leftWaistX = cx - waistW * 0.5f
    val rightWaistX = cx + waistW * 0.5f

    // 1. Sculpted organic neck connecting shoulders to head + soft under-chin ambient occlusion
    val neckW = shoulderW * 0.26f
    drawTaperedLimb3D(
        start = Offset(cx + spineTwistPx * 0.25f, shoulderY - torsoH * 0.26f),
        end = Offset(cx + spineTwistPx * 0.25f, shoulderY + torsoH * 0.08f),
        startRadius = neckW * 0.46f,
        endRadius = neckW * 0.56f,
        lightColor = outfit.skinLight,
        darkColor = outfit.skinDark
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.20f),
        topLeft = Offset(cx + spineTwistPx * 0.25f - neckW * 0.52f, shoulderY - torsoH * 0.22f),
        size = Size(neckW * 1.04f, torsoH * 0.14f)
    )

    // 2. Sculpted 3D Torso path with curved collarbone/shoulders & slight natural waist taper
    val torsoPath = Path().apply {
        moveTo(leftShoulderX, shoulderY + torsoH * 0.08f)
        quadraticTo(cx + spineTwistPx * 0.3f, shoulderY - torsoH * 0.07f, rightShoulderX, shoulderY + torsoH * 0.08f)
        cubicTo(
            rightShoulderX - shoulderW * 0.04f, shoulderY + torsoH * 0.46f,
            rightWaistX + waistW * 0.05f, shoulderY + torsoH * 0.72f,
            rightWaistX, hipY + torsoH * 0.04f
        )
        quadraticTo(cx, hipY + torsoH * 0.14f, leftWaistX, hipY + torsoH * 0.04f)
        cubicTo(
            leftWaistX - waistW * 0.05f, shoulderY + torsoH * 0.72f,
            leftShoulderX + shoulderW * 0.04f, shoulderY + torsoH * 0.46f,
            leftShoulderX, shoulderY + torsoH * 0.08f
        )
        close()
    }

    drawPath(
        path = torsoPath,
        brush = Brush.horizontalGradient(
            colors = listOf(
                shadeColor(outfit.shirtLight, 1.06f),
                outfit.shirtLight,
                outfit.shirtDark
            ),
            startX = leftShoulderX,
            endX = rightShoulderX
        )
    )

    // Subtle fabric fold & core shading down torso for 3D realism
    drawLine(
        color = Color.Black.copy(alpha = if (chasePerspective) 0.16f else 0.09f),
        start = Offset(cx + spineTwistPx * 0.25f, shoulderY + torsoH * 0.14f),
        end = Offset(cx, hipY - torsoH * 0.06f),
        strokeWidth = (shoulderW * 0.07f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    // Soft sunlit shoulder rim light
    drawArc(
        color = Color.White.copy(alpha = 0.28f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(leftShoulderX + shoulderW * 0.04f, shoulderY - torsoH * 0.04f),
        size = Size(shoulderW * 0.92f, torsoH * 0.24f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )

    // Collar / neckline detail (or Caro's signature cream ruffled front blouse / Nestor's Adventure text badge)
    if (!chasePerspective) {
        drawArc(
            color = outfit.skinMid.copy(alpha = 0.85f),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = true,
            topLeft = Offset(cx - shoulderW * 0.18f, shoulderY - torsoH * 0.04f),
            size = Size(shoulderW * 0.36f, torsoH * 0.20f)
        )
        if (outfitStyle == OutfitStyle.ORIGINAL && character == FamilyCharacter.CARO) {
            // Signature ruffled front pleat down Caro's cream blouse
            val rufflePath = Path().apply {
                moveTo(cx, shoulderY + torsoH * 0.14f)
                for (r in 0..3) {
                    val ry = shoulderY + torsoH * (0.24f + r * 0.18f)
                    val sideX = if (r % 2 == 0) shoulderW * 0.08f else -shoulderW * 0.08f
                    quadraticTo(cx + sideX, ry - torsoH * 0.06f, cx, ry)
                }
            }
            drawPath(
                path = rufflePath,
                color = Color(0xFFBDB3A3),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        } else if (outfitStyle == OutfitStyle.ORIGINAL && character == FamilyCharacter.NESTOR) {
            // Subtle white chest logo script accent matching Nestor's navy "Adventure" tank top
            drawLine(
                color = Color.White.copy(alpha = 0.82f),
                start = Offset(cx - shoulderW * 0.24f, shoulderY + torsoH * 0.42f),
                end = Offset(cx + shoulderW * 0.24f, shoulderY + torsoH * 0.38f),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = MangoGold.copy(alpha = 0.85f),
                start = Offset(cx - shoulderW * 0.02f, shoulderY + torsoH * 0.50f),
                end = Offset(cx + shoulderW * 0.22f, shoulderY + torsoH * 0.48f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Shop outfit chest/back emblems & neon trim
    outfit.accentStripe?.let { stripeColor ->
        val ecX = cx + spineTwistPx * 0.18f
        when (outfitStyle) {
            OutfitStyle.SUPER_HERO, OutfitStyle.GALAXY_VIP, OutfitStyle.GOLDEN_CHAMPION -> {
                val emblemPath = Path().apply {
                    moveTo(ecX, shoulderY + torsoH * 0.22f)
                    lineTo(ecX + shoulderW * 0.20f, shoulderY + torsoH * 0.48f)
                    lineTo(ecX, shoulderY + torsoH * 0.74f)
                    lineTo(ecX - shoulderW * 0.20f, shoulderY + torsoH * 0.48f)
                    close()
                }
                drawPath(emblemPath, color = stripeColor)
            }
            OutfitStyle.WIFI_WIZARD -> {
                drawArc(
                    color = stripeColor,
                    startAngle = 215f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(ecX - shoulderW * 0.22f, shoulderY + torsoH * 0.26f),
                    size = Size(shoulderW * 0.44f, torsoH * 0.42f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(MangoGold, radius = shoulderW * 0.065f, center = Offset(ecX, shoulderY + torsoH * 0.62f))
            }
            OutfitStyle.CYBER_NINJA -> {
                drawLine(
                    color = stripeColor,
                    start = Offset(leftShoulderX + shoulderW * 0.14f, shoulderY + torsoH * 0.18f),
                    end = Offset(rightWaistX - waistW * 0.10f, hipY - torsoH * 0.08f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = WifiCyan,
                    start = Offset(rightShoulderX - shoulderW * 0.14f, shoulderY + torsoH * 0.18f),
                    end = Offset(leftWaistX + waistW * 0.10f, hipY - torsoH * 0.08f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            OutfitStyle.PAJAMA_COZY -> {
                drawCircle(stripeColor, radius = shoulderW * 0.065f, center = Offset(ecX - shoulderW * 0.16f, shoulderY + torsoH * 0.36f))
                drawCircle(stripeColor, radius = shoulderW * 0.055f, center = Offset(ecX + shoulderW * 0.18f, shoulderY + torsoH * 0.60f))
                drawCircle(Color.White, radius = shoulderW * 0.045f, center = Offset(ecX, shoulderY + torsoH * 0.30f))
            }
            else -> {
                drawLine(
                    color = stripeColor,
                    start = Offset(leftWaistX + waistW * 0.04f, shoulderY + torsoH * 0.50f),
                    end = Offset(rightWaistX - waistW * 0.04f, shoulderY + torsoH * 0.50f),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // 3. Sculpted Shorts / Trousers Pelvis Band with subtle waistband shadow & drawstring/belt accent
    val pelvisW = waistW * 1.06f
    val pelvisH = torsoH * 0.36f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(outfit.pantsLight, outfit.pantsLight, outfit.pantsDark),
            startX = cx - pelvisW * 0.5f,
            endX = cx + pelvisW * 0.5f
        ),
        topLeft = Offset(cx - pelvisW * 0.5f, hipY - pelvisH * 0.25f),
        size = Size(pelvisW, pelvisH),
        cornerRadius = CornerRadius(pelvisH * 0.42f, pelvisH * 0.42f)
    )
    // Shirt hem cast shadow on top of shorts/pants
    drawLine(
        color = Color.Black.copy(alpha = 0.20f),
        start = Offset(cx - pelvisW * 0.44f, hipY - pelvisH * 0.16f),
        end = Offset(cx + pelvisW * 0.44f, hipY - pelvisH * 0.16f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
}

/**
 * Draws a richly detailed, Pixar-inspired 3D sculpted head and dynamically flowing hairstyle
 * faithfully modeled after Giuly, Ludma, Nestor, and Caro!
 *
 * - In [chasePerspective] = true: renders a cohesive 3/4 rear chase view with layered glossy hair,
 *   dynamic secondary-motion sway & ponytail whip, subtle profile cheek/ear/pearl earring on lane turns,
 *   so the character genuinely looks like a lifelike 3D runner sprinting down the suburban street!
 * - In [chasePerspective] = false: renders an expressive 3/4 front view with realistic facial shading,
 *   blinking eyes with specular catchlights, eyebrows, cute nose highlight, smile/determined expression,
 *   and character-accurate bangs/hairstyles!
 */
internal fun DrawScope.drawRealisticHeadAndHair3D(
    character: FamilyCharacter,
    headCenter: Offset,
    headRadius: Float,
    runPhase: Float,
    leanTilt: Float,
    jumpHeight: Float,
    isSliding: Boolean,
    chasePerspective: Boolean,
    blinkProgress: Float,
    skinLight: Color,
    skinMid: Color,
    skinDark: Color,
    expression: CharacterExpression = if (character == FamilyCharacter.CARO) CharacterExpression.DETERMINED else CharacterExpression.NORMAL
) {
    val hairDark = Color(0xFF281A14)
    val hairMid = Color(0xFF432C21)
    val hairHighlight = Color(0xFF6B4A38)

    // Secondary-motion hair physics lagging slightly behind stride, jump & lateral banking!
    val hairLagWave = sin(runPhase - 0.65f)
    val hairLift = (jumpHeight * 1.4f + if (isSliding) 0.35f else 0f).coerceIn(0f, 1.2f)
    val hairWindX = -leanTilt * headRadius * 0.38f + hairLagWave * headRadius * 0.16f

    // 1. Back Hair Volume (for Giuly, Ludma, Caro) drawn behind head/neck so it flows over shoulders
    if (character != FamilyCharacter.NESTOR) {
        val hairBottomY = headCenter.y + headRadius * (if (character == FamilyCharacter.LUDMA) 1.26f else 1.48f) - hairLift * headRadius * 0.25f
        val backHairPath = Path().apply {
            moveTo(headCenter.x - headRadius * 1.06f, headCenter.y - headRadius * 0.10f)
            cubicTo(
                headCenter.x - headRadius * 1.18f, headCenter.y + headRadius * 0.65f,
                headCenter.x - headRadius * 1.10f + hairWindX, hairBottomY - headRadius * 0.18f,
                headCenter.x - headRadius * 0.84f + hairWindX * 1.15f, hairBottomY
            )
            // Soft layered wavy hair tips across the bottom
            quadraticTo(
                headCenter.x - headRadius * 0.36f + hairWindX, hairBottomY + headRadius * 0.16f,
                headCenter.x + hairWindX * 0.9f, hairBottomY - headRadius * 0.04f
            )
            quadraticTo(
                headCenter.x + headRadius * 0.42f + hairWindX, hairBottomY + headRadius * 0.16f,
                headCenter.x + headRadius * 0.86f + hairWindX * 1.15f, hairBottomY
            )
            cubicTo(
                headCenter.x + headRadius * 1.12f + hairWindX, hairBottomY - headRadius * 0.18f,
                headCenter.x + headRadius * 1.18f, headCenter.y + headRadius * 0.65f,
                headCenter.x + headRadius * 1.06f, headCenter.y - headRadius * 0.10f
            )
            close()
        }
        drawPath(
            path = backHairPath,
            brush = Brush.verticalGradient(
                colors = listOf(hairMid, hairDark),
                startY = headCenter.y - headRadius * 0.2f,
                endY = hairBottomY + headRadius * 0.2f
            )
        )
    }

    // Ludma's signature lively side ponytail with bright yellow scrunchie!
    if (character == FamilyCharacter.LUDMA) {
        val tieCenter = Offset(
            headCenter.x - headRadius * 0.86f,
            headCenter.y - headRadius * 0.44f
        )
        val tailTip = Offset(
            tieCenter.x - headRadius * 0.56f + hairWindX * 1.35f,
            tieCenter.y + headRadius * 1.48f - hairLift * headRadius * 0.45f
        )
        val ponyPath = Path().apply {
            moveTo(tieCenter.x, tieCenter.y - headRadius * 0.16f)
            cubicTo(
                tieCenter.x - headRadius * 0.62f, tieCenter.y + headRadius * 0.18f,
                tailTip.x - headRadius * 0.28f, tailTip.y - headRadius * 0.42f,
                tailTip.x, tailTip.y
            )
            cubicTo(
                tailTip.x + headRadius * 0.42f, tailTip.y - headRadius * 0.36f,
                tieCenter.x + headRadius * 0.10f, tieCenter.y + headRadius * 0.46f,
                tieCenter.x + headRadius * 0.12f, tieCenter.y + headRadius * 0.12f
            )
            close()
        }
        drawPath(
            path = ponyPath,
            brush = Brush.verticalGradient(listOf(hairHighlight, hairMid, hairDark), startY = tieCenter.y, endY = tailTip.y)
        )
        // Bright yellow hair scrunchie (exact match to Ludma's photo!)
        drawCircle(color = Color(0xFFFFEA00), radius = headRadius * 0.22f, center = tieCenter)
        drawCircle(color = Color(0xFFFFF9C4), radius = headRadius * 0.09f, center = Offset(tieCenter.x - headRadius * 0.05f, tieCenter.y - headRadius * 0.05f))
    }

    // 2. Sculpted 3D Head / Ears
    val earOffset = headRadius * 0.96f
    val earR = headRadius * 0.23f
    for (side in listOf(-1f, 1f)) {
        val earCenter = Offset(headCenter.x + side * earOffset, headCenter.y + headRadius * 0.10f)
        drawCircle(
            brush = Brush.radialGradient(listOf(skinLight, skinDark), center = earCenter, radius = (earR * 1.2f).coerceAtLeast(1f)),
            radius = earR,
            center = earCenter
        )
        // Caro's signature white pearl stud earrings!
        if (character == FamilyCharacter.CARO) {
            drawCircle(
                color = Color(0xFFF5F7FA),
                radius = headRadius * 0.10f,
                center = Offset(earCenter.x + side * earR * 0.18f, earCenter.y + earR * 0.62f)
            )
        }
    }

    // Head cranium / jaw sphere with warm subsurface skin lighting
    val headTopLeft = Offset(headCenter.x - headRadius * 0.96f, headCenter.y - headRadius * 0.98f)
    val headSize = Size(headRadius * 1.92f, headRadius * 1.96f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(skinLight, skinMid, skinDark),
            center = Offset(headCenter.x - headRadius * 0.26f, headCenter.y - headRadius * 0.22f),
            radius = (headRadius * 1.45f).coerceAtLeast(1f)
        ),
        topLeft = headTopLeft,
        size = headSize
    )

    if (chasePerspective) {
        // === REAR / 3-4 CHASE PERSPECTIVE HEAD ===
        // Full sculpted back-of-head hair crown with silky anisotropic shine streaks!
        val crownPath = Path().apply {
            moveTo(headCenter.x - headRadius * 1.00f, headCenter.y + headRadius * 0.14f)
            cubicTo(
                headCenter.x - headRadius * 1.06f, headCenter.y - headRadius * 0.82f,
                headCenter.x - headRadius * 0.45f, headCenter.y - headRadius * 1.12f,
                headCenter.x, headCenter.y - headRadius * 1.10f
            )
            cubicTo(
                headCenter.x + headRadius * 0.45f, headCenter.y - headRadius * 1.12f,
                headCenter.x + headRadius * 1.06f, headCenter.y - headRadius * 0.82f,
                headCenter.x + headRadius * 1.00f, headCenter.y + headRadius * 0.14f
            )
            if (character == FamilyCharacter.NESTOR) {
                // Clean tapered men's haircut hairline revealing neck & ears
                quadraticTo(headCenter.x + headRadius * 0.50f, headCenter.y + headRadius * 0.56f, headCenter.x, headCenter.y + headRadius * 0.52f)
                quadraticTo(headCenter.x - headRadius * 0.50f, headCenter.y + headRadius * 0.56f, headCenter.x - headRadius * 1.00f, headCenter.y + headRadius * 0.14f)
            } else {
                // Smooth long hair cascading down over back of head & shoulders
                quadraticTo(
                    headCenter.x + headRadius * 0.96f + hairWindX * 0.65f,
                    headCenter.y + headRadius * 1.12f,
                    headCenter.x + hairWindX * 0.85f,
                    headCenter.y + headRadius * 1.38f - hairLift * headRadius * 0.22f
                )
                quadraticTo(
                    headCenter.x - headRadius * 0.96f + hairWindX * 0.65f,
                    headCenter.y + headRadius * 1.12f,
                    headCenter.x - headRadius * 1.00f,
                    headCenter.y + headRadius * 0.14f
                )
            }
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                colors = listOf(hairHighlight, hairMid, hairDark),
                startY = headCenter.y - headRadius * 1.10f,
                endY = headCenter.y + headRadius * 1.25f
            )
        )

        // Realistic anisotropic glossy hair shine band curving across the back crown
        drawArc(
            color = Color(0xFFA1785E).copy(alpha = 0.55f),
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headRadius * 0.78f, headCenter.y - headRadius * 0.82f),
            size = Size(headRadius * 1.56f, headRadius * 0.86f),
            style = Stroke(width = (headRadius * 0.16f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        )
        // Subtle individual hair strand grooves for rich texture
        for (s in -2..2) {
            val sx = headCenter.x + s * headRadius * 0.26f
            drawLine(
                color = hairDark.copy(alpha = 0.36f),
                start = Offset(sx, headCenter.y - headRadius * 0.65f),
                end = Offset(sx + hairWindX * (if (character == FamilyCharacter.NESTOR) 0.05f else 0.75f), headCenter.y + headRadius * (if (character == FamilyCharacter.NESTOR) 0.35f else 1.15f)),
                strokeWidth = (headRadius * 0.055f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }

        // Dynamic 3/4 glance profile hint when banking sharply left or right
        if (kotlin.math.abs(leanTilt) > 0.25f) {
            val glanceSide = if (leanTilt > 0f) 1f else -1f
            val cheekCenter = Offset(headCenter.x + glanceSide * headRadius * 0.74f, headCenter.y + headRadius * 0.22f)
            drawCircle(color = skinLight, radius = headRadius * 0.24f, center = cheekCenter)
        }
    } else {
        // === FRONT 3/4 EXPRESSIVE PORTRAIT HEAD (Lobby & Shop) ===
        val lookShiftX = leanTilt * headRadius * 0.12f

        // Warm subtle blush on cheeks
        for (side in listOf(-1f, 1f)) {
            drawOval(
                color = Color(0xFFFF8A80).copy(alpha = 0.22f),
                topLeft = Offset(headCenter.x + side * headRadius * 0.44f - headRadius * 0.20f + lookShiftX, headCenter.y + headRadius * 0.22f),
                size = Size(headRadius * 0.40f, headRadius * 0.22f)
            )
        }

        // Expressive Animated Eyes with natural blinking, wince/happy squint & glossy catchlights
        val eyeOpenScale = when (expression) {
            CharacterExpression.HIT_WINCE -> 0.14f
            else -> (1f - blinkProgress).coerceIn(0.08f, 1f)
        }
        val eyeY = headCenter.y + headRadius * 0.04f
        val eyeSpacing = headRadius * 0.38f
        val eyeR = headRadius * 0.185f
        for (side in listOf(-1f, 1f)) {
            val ex = headCenter.x + side * eyeSpacing + lookShiftX
            if (expression == CharacterExpression.HIT_WINCE) {
                // Comedic "> <" impact wince eyes!
                val d = eyeR * 0.72f
                drawLine(
                    color = Color(0xFF281A14),
                    start = Offset(ex - side * d, eyeY - d * 0.6f),
                    end = Offset(ex + side * d * 0.5f, eyeY),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF281A14),
                    start = Offset(ex - side * d, eyeY + d * 0.6f),
                    end = Offset(ex + side * d * 0.5f, eyeY),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            } else if (eyeOpenScale > 0.22f) {
                // Crisp sclera highlight ring for true Pixar cartoon 3D depth!
                drawOval(
                    color = Color(0xFFFFFBF8),
                    topLeft = Offset(ex - eyeR * 1.12f, eyeY - eyeR * 1.06f * eyeOpenScale),
                    size = Size(eyeR * 2.24f, eyeR * 2.12f * eyeOpenScale)
                )
                // Dark glossy iris/pupil
                drawOval(
                    color = Color(0xFF1A1412),
                    topLeft = Offset(ex - eyeR * 0.88f, eyeY - eyeR * 0.88f * eyeOpenScale),
                    size = Size(eyeR * 1.76f, eyeR * 1.76f * eyeOpenScale)
                )
                // Warm amber-brown iris glow ring
                drawArc(
                    color = Color(0xFF7B4B2A).copy(alpha = 0.85f),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(ex - eyeR * 0.70f, eyeY - eyeR * 0.70f * eyeOpenScale),
                    size = Size(eyeR * 1.40f, eyeR * 1.40f * eyeOpenScale),
                    style = Stroke(width = (eyeR * 0.26f).coerceAtLeast(1.1f))
                )
                // Dual animated specular catchlights
                drawCircle(
                    color = Color.White,
                    radius = eyeR * 0.32f,
                    center = Offset(ex - eyeR * 0.28f, eyeY - eyeR * 0.26f * eyeOpenScale)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.88f),
                    radius = eyeR * 0.15f,
                    center = Offset(ex + eyeR * 0.26f, eyeY + eyeR * 0.22f * eyeOpenScale)
                )
                // Upper eyelid crease & eyelashes
                drawArc(
                    color = Color(0xFF1F1613),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(ex - eyeR * 1.12f, eyeY - eyeR * 1.08f * eyeOpenScale),
                    size = Size(eyeR * 2.24f, eyeR * 1.60f * eyeOpenScale),
                    style = Stroke(width = (eyeR * 0.22f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                )
                if (character != FamilyCharacter.NESTOR) {
                    drawLine(
                        color = Color(0xFF1A1412),
                        start = Offset(ex + side * eyeR * 0.85f, eyeY - eyeR * 0.38f * eyeOpenScale),
                        end = Offset(ex + side * eyeR * 1.38f, eyeY - eyeR * 0.74f * eyeOpenScale),
                        strokeWidth = (eyeR * 0.24f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                // Closed blinking eyelid arc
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

            // Expressive Eyebrows adapting dynamically to gameplay emotion!
            val browY = eyeY - headRadius * (if (expression == CharacterExpression.EXCITED || expression == CharacterExpression.CELEBRATING) 0.36f else 0.31f)
            val browInnerTilt = when (expression) {
                CharacterExpression.DETERMINED, CharacterExpression.FRUSTRATED -> headRadius * 0.10f
                CharacterExpression.HIT_WINCE -> -headRadius * 0.08f
                else -> -headRadius * 0.03f
            }
            drawLine(
                color = hairMid,
                start = Offset(ex - side * eyeR * 0.88f, browY + browInnerTilt),
                end = Offset(ex + side * eyeR * 0.98f, browY - browInnerTilt * 0.55f),
                strokeWidth = (headRadius * 0.115f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        }

        // Cute 3D sculpted nose bridge & shadow
        val noseY = headCenter.y + headRadius * 0.25f
        drawOval(
            color = skinDark.copy(alpha = 0.65f),
            topLeft = Offset(headCenter.x - headRadius * 0.09f + lookShiftX, noseY),
            size = Size(headRadius * 0.18f, headRadius * 0.11f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.46f),
            radius = headRadius * 0.048f,
            center = Offset(headCenter.x - headRadius * 0.02f + lookShiftX, noseY)
        )

        // Expressive Mouth matching current gameplay animation state
        val mouthY = headCenter.y + headRadius * 0.48f
        when (expression) {
            CharacterExpression.FRUSTRATED -> {
                drawOval(
                    color = Color(0xFF7A2828),
                    topLeft = Offset(headCenter.x - headRadius * 0.20f + lookShiftX, mouthY - headRadius * 0.04f),
                    size = Size(headRadius * 0.40f, headRadius * 0.24f)
                )
            }
            CharacterExpression.HIT_WINCE -> {
                drawArc(
                    color = Color(0xFF8C3D38),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 0.22f + lookShiftX, mouthY),
                    size = Size(headRadius * 0.44f, headRadius * 0.20f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            CharacterExpression.CELEBRATING, CharacterExpression.EXCITED -> {
                drawArc(
                    color = Color(0xFF9C3E3A),
                    startAngle = 8f,
                    sweepAngle = 164f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 0.28f + lookShiftX, mouthY - headRadius * 0.12f),
                    size = Size(headRadius * 0.56f, headRadius * 0.34f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.92f),
                    start = Offset(headCenter.x - headRadius * 0.20f + lookShiftX, mouthY + headRadius * 0.02f),
                    end = Offset(headCenter.x + headRadius * 0.20f + lookShiftX, mouthY + headRadius * 0.02f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            CharacterExpression.DETERMINED -> {
                drawArc(
                    color = Color(0xFF9C4D46),
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 0.22f + lookShiftX, mouthY),
                    size = Size(headRadius * 0.44f, headRadius * 0.18f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            CharacterExpression.NORMAL -> {
                drawArc(
                    color = Color(0xFF9C4D46),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 0.26f + lookShiftX, mouthY - headRadius * 0.10f),
                    size = Size(headRadius * 0.52f, headRadius * 0.26f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Front Sculpted Hair Top & Character-Accurate Bangs!
        val topHairPath = Path().apply {
            moveTo(headCenter.x - headRadius * 1.02f, headCenter.y - headRadius * 0.06f)
            cubicTo(
                headCenter.x - headRadius * 1.08f, headCenter.y - headRadius * 0.88f,
                headCenter.x - headRadius * 0.46f, headCenter.y - headRadius * 1.15f,
                headCenter.x, headCenter.y - headRadius * 1.12f
            )
            cubicTo(
                headCenter.x + headRadius * 0.46f, headCenter.y - headRadius * 1.15f,
                headCenter.x + headRadius * 1.08f, headCenter.y - headRadius * 0.88f,
                headCenter.x + headRadius * 1.02f, headCenter.y - headRadius * 0.06f
            )
            if (character == FamilyCharacter.NESTOR) {
                // Short side-parted men's haircut with textured fringe
                lineTo(headCenter.x + headRadius * 0.84f, headCenter.y - headRadius * 0.42f)
                quadraticTo(headCenter.x + headRadius * 0.25f, headCenter.y - headRadius * 0.58f, headCenter.x - headRadius * 0.22f, headCenter.y - headRadius * 0.42f)
                quadraticTo(headCenter.x - headRadius * 0.62f, headCenter.y - headRadius * 0.50f, headCenter.x - headRadius * 0.84f, headCenter.y - headRadius * 0.38f)
            } else if (character == FamilyCharacter.CARO) {
                // Soft center-parted feathered bangs (matching Caro's photo!)
                lineTo(headCenter.x + headRadius * 0.80f, headCenter.y - headRadius * 0.28f)
                quadraticTo(headCenter.x + headRadius * 0.38f, headCenter.y - headRadius * 0.34f, headCenter.x, headCenter.y - headRadius * 0.64f)
                quadraticTo(headCenter.x - headRadius * 0.38f, headCenter.y - headRadius * 0.34f, headCenter.x - headRadius * 0.80f, headCenter.y - headRadius * 0.28f)
            } else {
                // Full textured fringe bangs (matching Giuly & Ludma's photos!)
                lineTo(headCenter.x + headRadius * 0.86f, headCenter.y - headRadius * 0.30f)
                quadraticTo(headCenter.x + headRadius * 0.44f, headCenter.y - headRadius * 0.24f, headCenter.x + headRadius * 0.14f, headCenter.y - headRadius * 0.36f)
                quadraticTo(headCenter.x - headRadius * 0.12f, headCenter.y - headRadius * 0.24f, headCenter.x - headRadius * 0.46f, headCenter.y - headRadius * 0.36f)
                quadraticTo(headCenter.x - headRadius * 0.72f, headCenter.y - headRadius * 0.26f, headCenter.x - headRadius * 0.86f, headCenter.y - headRadius * 0.30f)
            }
            close()
        }
        drawPath(
            path = topHairPath,
            brush = Brush.verticalGradient(
                colors = listOf(hairHighlight, hairMid, hairDark),
                startY = headCenter.y - headRadius * 1.12f,
                endY = headCenter.y - headRadius * 0.15f
            )
        )
        // Hair crown gloss highlight
        drawArc(
            color = Color(0xFF9C7258).copy(alpha = 0.55f),
            startAngle = 212f,
            sweepAngle = 116f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headRadius * 0.72f, headCenter.y - headRadius * 0.94f),
            size = Size(headRadius * 1.44f, headRadius * 0.62f),
            style = Stroke(width = (headRadius * 0.13f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )
    }
}
