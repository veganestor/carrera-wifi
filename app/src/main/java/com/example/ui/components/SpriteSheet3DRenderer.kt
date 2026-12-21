package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.AccessoryStyle
import com.example.game.ChaserType
import com.example.game.FamilyCharacter
import com.example.game.OutfitStyle
import com.example.ui.theme.EnergyHigh
import com.example.ui.theme.EnergyLow
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class SpriteFrameSelection(
    val col: Int,
    val row: Int
)

/**
 * Thread-safe, memory-aware cache for high-resolution 2x2 3D cartoon sprite sheets.
 *
 * Caps decoded sheet dimensions to <= 1024px (512px per frame) and automatically removes
 * flat chroma-key (#FF00FF magenta, #00FF00 green) or pure white (#FFFFFF) backgrounds
 * once on first load with 2px edge anti-aliasing feathering & color despill.
 */
object SpriteSheet3DCache {
    private const val MAX_SHEET_DIM_PX = 1024
    private val bitmapCache = ConcurrentHashMap<Int, Bitmap>()
    private val imageCache = ConcurrentHashMap<Int, ImageBitmap>()

    fun getOrLoadBitmap(context: Context, @DrawableRes resId: Int): Bitmap? {
        bitmapCache[resId]?.let { return it }
        return try {
            val resources = context.applicationContext.resources
            val boundsOpts = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
                inScaled = false
            }
            BitmapFactory.decodeResource(resources, resId, boundsOpts)
            val rawMax = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (rawMax > 0 && rawMax / (sampleSize * 2) >= MAX_SHEET_DIM_PX) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inScaled = false
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val rawBmp = BitmapFactory.decodeResource(resources, resId, decodeOpts) ?: return null
            val processed = removeSolidKeyBackgroundIfNeeded(rawBmp)
            val cached = bitmapCache.putIfAbsent(resId, processed) ?: processed
            cached
        } catch (_: Throwable) {
            null
        }
    }

    fun getOrLoad(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        imageCache[resId]?.let { return it }
        val bmp = getOrLoadBitmap(context, resId) ?: return null
        val imageBitmap = bmp.asImageBitmap()
        return imageCache.putIfAbsent(resId, imageBitmap) ?: imageBitmap
    }

    private enum class BgKeyType { NONE, MAGENTA, GREEN, WHITE }

    private fun removeSolidKeyBackgroundIfNeeded(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 8 || h < 8) return src

        // If already transparently keyed (e.g., legacy alpha PNG), keep untouched
        val cornerA = (src.getPixel(2, 2) ushr 24) and 0xFF
        val cornerB = (src.getPixel(w - 3, 2) ushr 24) and 0xFF
        if (src.hasAlpha() && cornerA < 16 && cornerB < 16) {
            return src
        }

        // Sample average corner color to identify key mode
        val sampleCoords = intArrayOf(
            2, 2,
            w - 3, 2,
            2, h - 3,
            w - 3, h - 3
        )
        var sumR = 0
        var sumG = 0
        var sumB = 0
        for (i in 0 until 4) {
            val px = src.getPixel(sampleCoords[i * 2], sampleCoords[i * 2 + 1])
            sumR += (px ushr 16) and 0xFF
            sumG += (px ushr 8) and 0xFF
            sumB += px and 0xFF
        }
        val bgR = sumR / 4
        val bgG = sumG / 4
        val bgB = sumB / 4

        val keyType = when {
            bgR > 195 && bgB > 195 && bgG < 90 -> BgKeyType.MAGENTA
            bgG > 195 && bgR < 90 && bgB < 90 -> BgKeyType.GREEN
            bgR > 235 && bgG > 235 && bgB > 235 -> BgKeyType.WHITE
            else -> BgKeyType.NONE
        }
        if (keyType == BgKeyType.NONE) return src

        val total = w * h
        val pixels = IntArray(total)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val visited = BooleanArray(total)
        val queue = IntArray(total)
        var qHead = 0
        var qTail = 0

        fun isStrictBackground(px: Int): Boolean {
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            return when (keyType) {
                BgKeyType.MAGENTA -> {
                    val rbMin = minOf(r, b)
                    rbMin - g > 58 && r > 140 && b > 140
                }
                BgKeyType.GREEN -> {
                    val rbMax = maxOf(r, b)
                    g - rbMax > 58 && g > 140
                }
                BgKeyType.WHITE -> {
                    r > 230 && g > 230 && b > 230 && (maxOf(r, g, b) - minOf(r, g, b)) < 24
                }
                BgKeyType.NONE -> false
            }
        }

        fun enqueueIfBg(idx: Int) {
            if (!visited[idx] && isStrictBackground(pixels[idx])) {
                visited[idx] = true
                pixels[idx] = 0x00000000
                queue[qTail++] = idx
            }
        }

        // Seed BFS from all 4 borders + 2x2 grid seam lines
        for (x in 0 until w) {
            enqueueIfBg(x)
            enqueueIfBg((h - 1) * w + x)
            enqueueIfBg((h / 2) * w + x)
        }
        for (y in 0 until h) {
            enqueueIfBg(y * w)
            enqueueIfBg(y * w + (w - 1))
            enqueueIfBg(y * w + (w / 2))
        }

        // For chroma keys (magenta/green), also punch out enclosed loops (e.g., arm-waist triangles)
        if (keyType == BgKeyType.MAGENTA || keyType == BgKeyType.GREEN) {
            for (idx in 0 until total) {
                if (!visited[idx] && isStrictBackground(pixels[idx])) {
                    visited[idx] = true
                    pixels[idx] = 0x00000000
                    queue[qTail++] = idx
                }
            }
        }

        // Fast 4-connected BFS flood fill
        while (qHead < qTail) {
            val curr = queue[qHead++]
            val x = curr % w
            val y = curr / w
            if (x > 0) enqueueIfBg(curr - 1)
            if (x + 1 < w) enqueueIfBg(curr + 1)
            if (y > 0) enqueueIfBg(curr - w)
            if (y + 1 < h) enqueueIfBg(curr + w)
        }

        // Pass 2: 2-pixel fringe anti-aliasing feather & chroma despill (eliminates colored halos)
        val isNearTransparent = BooleanArray(total)
        for (y in 1 until h - 1) {
            val rowOff = y * w
            for (x in 1 until w - 1) {
                val idx = rowOff + x
                if (pixels[idx] == 0) continue
                if (pixels[idx - 1] == 0 || pixels[idx + 1] == 0 ||
                    pixels[idx - w] == 0 || pixels[idx + w] == 0
                ) {
                    isNearTransparent[idx] = true
                }
            }
        }

        // Expand fringe ring 1px further for clean JPEG chroma despill
        val isFringe = isNearTransparent.copyOf()
        for (y in 1 until h - 1) {
            val rowOff = y * w
            for (x in 1 until w - 1) {
                val idx = rowOff + x
                if (pixels[idx] == 0 || isFringe[idx]) continue
                if (isNearTransparent[idx - 1] || isNearTransparent[idx + 1] ||
                    isNearTransparent[idx - w] || isNearTransparent[idx + w]
                ) {
                    isFringe[idx] = true
                }
            }
        }

        for (idx in 0 until total) {
            if (!isFringe[idx]) continue
            val px = pixels[idx]
            var a = (px ushr 24) and 0xFF
            var r = (px ushr 16) and 0xFF
            var g = (px ushr 8) and 0xFF
            var b = px and 0xFF

            when (keyType) {
                BgKeyType.MAGENTA -> {
                    val spill = minOf(r, b) - g
                    if (spill > 0) {
                        val factor = ((spill - 10) / 70f).coerceIn(0f, 1f)
                        a = (a * (1f - factor * 0.85f)).roundToInt().coerceIn(0, 255)
                        // Despill magenta cast by clamping R and B toward G
                        val cap = (g + 16).coerceAtMost(255)
                        if (r > cap) r = cap
                        if (b > cap) b = cap
                    }
                }
                BgKeyType.GREEN -> {
                    val rbMax = maxOf(r, b)
                    val spill = g - rbMax
                    if (spill > 0) {
                        val factor = ((spill - 10) / 70f).coerceIn(0f, 1f)
                        a = (a * (1f - factor * 0.85f)).roundToInt().coerceIn(0, 255)
                        val cap = (rbMax + 14).coerceAtMost(255)
                        if (g > cap) g = cap
                    }
                }
                BgKeyType.WHITE -> {
                    val lum = (r + g + b) / 3
                    val sat = maxOf(r, g, b) - minOf(r, g, b)
                    if (lum > 210 && sat < 28 && isNearTransparent[idx]) {
                        val factor = ((lum - 210) / 35f).coerceIn(0f, 1f)
                        a = (a * (1f - factor * 0.78f)).roundToInt().coerceIn(0, 255)
                    }
                }
                BgKeyType.NONE -> Unit
            }

            pixels[idx] = if (a < 12) 0x00000000 else (a shl 24) or (r shl 16) or (g shl 8) or b
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setHasAlpha(true)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }
}

@Composable
internal fun rememberSpriteSheetBitmap(@DrawableRes resId: Int): ImageBitmap? {
    val context = LocalContext.current
    return remember(resId) { SpriteSheet3DCache.getOrLoad(context, resId) }
}

internal fun selectRunnerForwardFrame(
    character: FamilyCharacter,
    runPhase: Float,
    slideBlend: Float,
    jumpBlend: Float,
    isCelebrating: Boolean,
    isFrustrated: Boolean,
    warningAura: Boolean,
    speedBoostActive: Boolean
): SpriteFrameSelection {
    if (character == FamilyCharacter.CARO) {
        return selectChaserForwardFrame(
            chaser = ChaserType.CARO,
            runPhase = runPhase,
            isFrustrated = isFrustrated,
            isSurging = warningAura || speedBoostActive
        )
    }
    return when {
        slideBlend > 0.45f -> SpriteFrameSelection(col = 1, row = 1)
        jumpBlend > 0.25f || isCelebrating -> SpriteFrameSelection(col = 0, row = 1)
        else -> {
            // Native forward stride cycle (0,0) <-> (1,0) with zero horizontal flipping
            val strideA = sin(runPhase) >= 0f
            if (strideA) SpriteFrameSelection(col = 0, row = 0)
            else SpriteFrameSelection(col = 1, row = 0)
        }
    }
}

internal fun selectChaserForwardFrame(
    chaser: ChaserType,
    runPhase: Float,
    isFrustrated: Boolean,
    isSurging: Boolean
): SpriteFrameSelection {
    if (isFrustrated) {
        return SpriteFrameSelection(col = 1, row = 1)
    }
    val strideA = sin(if (isSurging) runPhase * 1.22f else runPhase) >= 0f
    return when {
        // Surge alternates aggressive forward-lunge frame (0,1) with driving stride (1,0)
        isSurging -> if (strideA) SpriteFrameSelection(col = 0, row = 1) else SpriteFrameSelection(col = 1, row = 0)
        // Standard chase uses native opposite-stride straight-forward frames (0,0) <-> (1,0)
        else -> if (strideA) SpriteFrameSelection(col = 0, row = 0) else SpriteFrameSelection(col = 1, row = 0)
    }
}

/**
 * Renders a playable family runner (or Caro in runner/shop context) using its dedicated
 * Pixar-style 2x2 3D cartoon sprite sheet with fluid squash-and-stretch kinematics,
 * jump/landing spring physics, slide posture, lane banking, power-up & outfit FX,
 * head-anchored shop accessories, and hit/celebration reactions.
 *
 * Verified 2x2 Grid Layout:
 *  - Playable runners (Giuly, Ludma, Nestor):
 *      (0,0) = Run Stride A   |  (1,0) = Run Stride B
 *      (0,1) = Jump/Celebrate |  (1,1) = Low Athletic Slide
 *  - Caro:
 *      (0,0) = Chase Stride A |  (1,0) = Chase Stride B
 *      (0,1) = Furious Surge  |  (1,1) = Stern Hands-on-Hips Stance
 */
@Composable
fun SpriteRunnerFigure3D(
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
    val activeSheetRes = if (chasePerspective) character.rearSpriteSheetRes else character.spriteSheetRes
    val sheet = rememberSpriteSheetBitmap(activeSheetRes)
    val width = height * 0.94f

    val targetSlide = if (isSliding && jumpHeight <= 0.03f) 1f else 0f
    val slideBlend by animateFloatAsState(
        targetValue = targetSlide,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "spriteSlideBlend"
    )
    val jumpBlend by animateFloatAsState(
        targetValue = (jumpHeight / 0.28f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
        label = "spriteJumpBlend"
    )
    val smoothLean by animateFloatAsState(
        targetValue = leanTilt.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "spriteLean"
    )

    // Soft spring landing cushion right after touching down from a jump
    val landCushion = remember { Animatable(0f) }
    var wasAirborne by remember { mutableStateOf(false) }
    LaunchedEffect(jumpHeight > 0.06f) {
        val airborneNow = jumpHeight > 0.06f
        if (wasAirborne && !airborneNow) {
            landCushion.snapTo(1f)
            landCushion.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
            )
        }
        wasAirborne = airborneNow
    }

    val effectiveAlpha = (visualAlpha * if (stealthActive) 0.52f else 1f).coerceIn(0f, 1f)
    val frame = selectRunnerForwardFrame(
        character = character,
        runPhase = runPhase,
        slideBlend = slideBlend,
        jumpBlend = jumpBlend,
        isCelebrating = isCelebrating,
        isFrustrated = isFrustrated,
        warningAura = warningAura,
        speedBoostActive = speedBoostActive
    )

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .semantics {
                contentDescription = "${character.displayName} corriendo"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val groundY = h * 0.93f

            val strideWave = sin(runPhase)
            // Double-frequency push-off wave: 0 = foot-plant compression, 1 = forward knee-drive flight
            val pushCycle = (sin(runPhase * 2f - PI.toFloat() * 0.5f) * 0.5f + 0.5f)
            val footImpact = 1f - pushCycle
            val runWeight = ((1f - slideBlend) * (1f - jumpBlend)).coerceIn(0f, 1f)
            val cushion = landCushion.value
            val isAccelerated = speedBoostActive || coffeeBoostActive

            val liftPx = jumpHeight * h * 0.64f
            val strideBobPx = pushCycle * h * (if (isAccelerated) 0.056f else 0.044f) * runWeight
            val celebrateBobPx = if (isCelebrating) abs(sin(runPhase * 2.1f)) * h * 0.055f else 0f
            val hitTremorX = if (isHitReacting) sin(runPhase * 9f) * w * 0.045f else 0f
            val frustratedTremorX = if (isFrustrated) sin(runPhase * 7.5f) * w * 0.032f else 0f
            val dodgeShiftX = if (isDodging) smoothLean * w * 0.07f else 0f
            val strideShiftX = strideWave * w * 0.020f * runWeight

            // Ground 3D ambient occlusion shadow anchored on the rushing asphalt beneath the runner's feet
            val shadowScale = (1f - jumpBlend * 0.42f + slideBlend * 0.16f + footImpact * 0.06f * runWeight)
                .coerceIn(0.45f, 1.25f)
            val shadowAlpha = ((0.38f - jumpBlend * 0.17f + footImpact * 0.05f * runWeight) * effectiveAlpha)
                .coerceIn(0.08f, 0.44f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = shadowAlpha),
                        Color.Black.copy(alpha = shadowAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(cx + smoothLean * w * 0.04f + strideShiftX * 0.45f, groundY),
                    radius = w * 0.38f * shadowScale
                ),
                topLeft = Offset(
                    cx + strideShiftX * 0.45f - w * 0.36f * shadowScale,
                    groundY - h * 0.055f * shadowScale
                ),
                size = Size(w * 0.72f * shadowScale, h * 0.11f * shadowScale)
            )

            // Running dust puffs & slide sparks sweeping DOWNWARD with the rushing asphalt!
            if (showDust && jumpBlend < 0.25f) {
                drawFootDustAndSparks(
                    cx = cx + strideShiftX * 0.5f,
                    groundY = groundY,
                    w = w,
                    h = h,
                    runPhase = runPhase,
                    isSliding = slideBlend > 0.35f,
                    accentColor = when {
                        isAccelerated -> MangoGold
                        inWifiZone -> WifiCyan
                        else -> Color(0xFFE7DFD5)
                    }
                )
            }

            // Back energy / outfit / ability auras
            drawSpriteBackAuras(
                cx = cx + strideShiftX * 0.4f,
                cy = groundY - h * 0.44f - liftPx,
                w = w,
                h = h,
                runPhase = runPhase,
                inWifiZone = inWifiZone,
                warningAura = warningAura,
                speedBoostActive = speedBoostActive,
                stealthActive = stealthActive,
                coffeeBoostActive = coffeeBoostActive,
                wifiMagnetActive = wifiMagnetActive,
                outfitStyle = outfitStyle,
                accentColor = character.accentColor
            )

            // Flowing shop cape behind torso in front view (drapes OVER back after sprite in rear chase view!)
            if (outfitStyle.hasCape && !chasePerspective) {
                drawEquippedCapeBehindSprite(
                    cx = cx + hitTremorX + dodgeShiftX + strideShiftX * 0.5f,
                    topY = groundY - h * 0.56f - liftPx - strideBobPx + slideBlend * h * 0.18f,
                    w = w,
                    h = h,
                    runPhase = runPhase,
                    leanTilt = smoothLean,
                    capeColor = outfitStyle.previewColor
                )
            }

            // Forward-drive perspective surge: subtle forward-leaning foreshortening & knee-drive scale pulse
            val forwardDriveScale = 1f +
                pushCycle * 0.032f * runWeight +
                (if (isAccelerated) 0.042f * runWeight else 0f)
            val baseSpriteSide = minOf(w * 0.94f, h * 0.92f) * forwardDriveScale
            val squashX = 1f + cushion * 0.11f + slideBlend * 0.10f - jumpBlend * 0.04f +
                footImpact * 0.028f * runWeight +
                (if (isAccelerated) 0.022f * runWeight else 0f) +
                (if (isDodging) 0.04f else 0f)
            val squashY = 1f - cushion * 0.10f - slideBlend * 0.14f + jumpBlend * 0.05f +
                (pushCycle - 0.5f) * 0.045f * runWeight -
                (if (isAccelerated) 0.028f * runWeight else 0f)
            val spriteW = baseSpriteSide * squashX
            val spriteH = baseSpriteSide * squashY

            val spriteCenterX = cx + hitTremorX + frustratedTremorX + dodgeShiftX + strideShiftX + smoothLean * w * 0.04f
            val spriteBottomY = groundY + h * 0.015f - liftPx - strideBobPx - celebrateBobPx +
                slideBlend * h * 0.04f + footImpact * h * 0.012f * runWeight
            val spriteTopY = spriteBottomY - spriteH
            val pivot = Offset(spriteCenterX, spriteBottomY - spriteH * 0.32f)

            // Lane banking strictly follows smoothLean; running alternates natural shoulder counter-rock (no sideways turbo tilt!)
            val tiltDeg = smoothLean * 11.5f +
                strideWave * 2.4f * runWeight +
                (if (isHitReacting) -10f else 0f)

            val hitTint = when {
                isHitReacting -> ColorFilter.tint(EnergyLow.copy(alpha = 0.28f), androidx.compose.ui.graphics.BlendMode.SrcAtop)
                stealthActive -> ColorFilter.tint(WifiCyan.copy(alpha = 0.24f), androidx.compose.ui.graphics.BlendMode.SrcAtop)
                outfitStyle != OutfitStyle.ORIGINAL -> ColorFilter.tint(
                    outfitStyle.previewColor.copy(alpha = 0.12f),
                    androidx.compose.ui.graphics.BlendMode.SrcAtop
                )
                else -> null
            }

            if (sheet != null) {
                val cellW = sheet.width / 2
                val cellH = sheet.height / 2
                val inset = (minOf(cellW, cellH) / 96).coerceIn(2, 6)
                rotate(degrees = tiltDeg, pivot = pivot) {
                    drawImage(
                        image = sheet,
                        srcOffset = IntOffset(frame.col * cellW + inset, frame.row * cellH + inset),
                        srcSize = IntSize((cellW - inset * 2).coerceAtLeast(1), (cellH - inset * 2).coerceAtLeast(1)),
                        dstOffset = IntOffset(
                            (spriteCenterX - spriteW * 0.5f).roundToInt(),
                            spriteTopY.roundToInt()
                        ),
                        dstSize = IntSize(
                            spriteW.roundToInt().coerceAtLeast(1),
                            spriteH.roundToInt().coerceAtLeast(1)
                        ),
                        alpha = effectiveAlpha,
                        colorFilter = hitTint,
                        filterQuality = FilterQuality.High
                    )

                    // In Subway Surfers rear view, equipped cape drapes visibly OVER the runner's back!
                    if (outfitStyle.hasCape && chasePerspective) {
                        drawEquippedCapeBehindSprite(
                            cx = spriteCenterX,
                            topY = spriteTopY + spriteH * (0.34f + slideBlend * 0.14f),
                            w = spriteW * 0.92f,
                            h = spriteH * 0.90f,
                            runPhase = runPhase,
                            leanTilt = smoothLean,
                            capeColor = outfitStyle.previewColor
                        )
                    }

                    // Symmetric twin forward rush wind arcs streaming past shoulders during Turbo / Coffee Boost
                    if (isAccelerated && runWeight > 0.35f) {
                        val windAlpha = (0.48f + 0.24f * pushCycle) * effectiveAlpha
                        val windColor = if (coffeeBoostActive) MangoGold else WifiCyan
                        for (side in listOf(-1f, 1f)) {
                            val startX = spriteCenterX + side * spriteW * 0.38f
                            val startY = spriteTopY + spriteH * 0.26f
                            drawLine(
                                color = windColor.copy(alpha = windAlpha),
                                start = Offset(startX, startY),
                                end = Offset(startX + side * spriteW * 0.10f, startY + spriteH * 0.24f),
                                strokeWidth = 2.6f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Head-anchored shop accessories adapted for rear-view vs front-view orientation
                    if (accessoryStyle != AccessoryStyle.NONE) {
                        val headAnchorX = spriteCenterX + when {
                            slideBlend > 0.45f -> spriteW * 0.04f
                            else -> 0f
                        }
                        val headAnchorY = spriteTopY + spriteH * when {
                            slideBlend > 0.45f -> 0.34f
                            jumpBlend > 0.25f || isCelebrating -> 0.20f
                            else -> 0.17f
                        }
                        drawSpriteAccessoryOverlay(
                            accessory = accessoryStyle,
                            headX = headAnchorX,
                            headY = headAnchorY,
                            headRadius = spriteW * 0.155f,
                            runPhase = runPhase,
                            isRearView = chasePerspective
                        )
                    }
                }
            }

            // Protective translucent 3D shield dome
            if (shieldActive) {
                drawShieldDomeOverlay(
                    cx = spriteCenterX,
                    cy = spriteTopY + spriteH * 0.50f,
                    radius = maxOf(spriteW, spriteH) * 0.54f,
                    runPhase = runPhase
                )
            }

            // Hit recoil dizzy stars
            if (isHitReacting) {
                drawDizzyStars(
                    cx = spriteCenterX,
                    topY = spriteTopY + spriteH * 0.06f,
                    radiusX = spriteW * 0.26f,
                    runPhase = runPhase
                )
            }

            // Celebration sparkles
            if (isCelebrating) {
                drawCelebrationSparkles(
                    cx = spriteCenterX,
                    cy = spriteTopY + spriteH * 0.22f,
                    radius = spriteW * 0.42f,
                    runPhase = runPhase,
                    accentColor = character.accentColor
                )
            }

            // Comic frustration '!' burst
            if (isFrustrated) {
                drawFrustrationBurst(
                    cx = spriteCenterX + spriteW * 0.24f,
                    cy = spriteTopY + spriteH * 0.12f,
                    scalePx = spriteW * 0.16f,
                    accentColor = EnergyLow
                )
            }
        }
    }
}

/**
 * Renders any active chaser (Caro, La Nutrióloga, or La Canívare) using its dedicated
 * 2x2 3D cartoon sprite sheet (`sprite_sheet_caro_3d`, `sprite_sheet_nutriologa_3d`,
 * `sprite_sheet_canivare_3d`) with fluid chase kinematics, surge acceleration,
 * frustration comic stance, entrance scaling, and Caro's customizable shop loadouts.
 */
@Composable
fun SpriteChaserFigure3D(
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
    val activeSheetRes = if (chasePerspective) chaser.rearSpriteSheetRes else chaser.spriteSheetRes
    val sheet = rememberSpriteSheetBitmap(activeSheetRes)
    val entranceScale = (0.72f + entranceProgress.coerceIn(0f, 1f) * 0.28f)
    val entranceAlpha = entranceProgress.coerceIn(0.1f, 1f)
    val width = height * 0.96f

    val smoothLean by animateFloatAsState(
        targetValue = leanTilt.coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "chaserSpriteLean"
    )
    val frustrationBlend by animateFloatAsState(
        targetValue = if (isFrustrated) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "chaserSpriteFrustration"
    )

    val frame = selectChaserForwardFrame(
        chaser = chaser,
        runPhase = runPhase,
        isFrustrated = isFrustrated,
        isSurging = isSurging
    )

    val appliedOutfit = if (chaser == ChaserType.CARO) caroOutfitStyle else OutfitStyle.ORIGINAL
    val appliedAccessory = if (chaser == ChaserType.CARO) caroAccessoryStyle else AccessoryStyle.NONE

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .scale(entranceScale)
            .alpha(entranceAlpha)
            .semantics {
                contentDescription = "${chaser.displayName} persiguiendo"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val groundY = h * 0.93f

            val strideWave = sin(runPhase)
            val pushCycle = (sin(runPhase * 2f - PI.toFloat() * 0.5f) * 0.5f + 0.5f)
            val footImpact = 1f - pushCycle
            val activeRun = (1f - frustrationBlend).coerceIn(0f, 1f)
            val strideBobPx = pushCycle * h * (if (isSurging) 0.058f else 0.044f) * activeRun
            val strideShiftX = strideWave * w * 0.022f * activeRun
            val tremorX = if (isFrustrated) sin(runPhase * 8.5f) * w * 0.036f else 0f
            val surgeScaleBoost = (if (isSurging) 1.06f else 1f) + pushCycle * 0.032f * activeRun

            // Grounded 3D ambient occlusion shadow synced to alternating footsteps
            val shadowScale = (1f + footImpact * 0.06f * activeRun).coerceIn(0.92f, 1.12f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.42f),
                        Color.Black.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(cx + strideShiftX * 0.45f, groundY),
                    radius = w * 0.39f * shadowScale
                ),
                topLeft = Offset(
                    cx + strideShiftX * 0.45f - w * 0.37f * shadowScale,
                    groundY - h * 0.058f * shadowScale
                ),
                size = Size(w * 0.74f * shadowScale, h * 0.116f * shadowScale)
            )

            // Chasing dust clouds sweeping DOWNWARD along the rushing road
            if (showDust && !isFrustrated) {
                drawFootDustAndSparks(
                    cx = cx + strideShiftX * 0.5f,
                    groundY = groundY,
                    w = w,
                    h = h,
                    runPhase = runPhase * 1.12f,
                    isSliding = false,
                    accentColor = if (isSurging || warningAura) chaser.accentColor else Color(0xFFE0D6CC)
                )
            }

            // Fiery / themed chaser pressure aura
            if (warningAura || isSurging || !chasePerspective) {
                val pulse = 0.85f + 0.15f * sin(runPhase * 2.4f)
                val auraAlpha = when {
                    isSurging -> 0.42f * pulse
                    warningAura -> 0.32f * pulse
                    else -> 0.22f
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            chaser.accentColor.copy(alpha = auraAlpha),
                            chaser.secondaryColor.copy(alpha = auraAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(cx + strideShiftX * 0.4f, groundY - h * 0.45f),
                        radius = w * 0.52f * pulse
                    ),
                    radius = w * 0.52f * pulse,
                    center = Offset(cx + strideShiftX * 0.4f, groundY - h * 0.45f)
                )
            }

            // Flowing cape for Caro behind torso in front view (drapes OVER back in rear chase view)
            if (appliedOutfit.hasCape && !chasePerspective) {
                drawEquippedCapeBehindSprite(
                    cx = cx + tremorX + strideShiftX * 0.5f,
                    topY = groundY - h * 0.56f - strideBobPx,
                    w = w,
                    h = h,
                    runPhase = runPhase,
                    leanTilt = smoothLean,
                    capeColor = appliedOutfit.previewColor
                )
            }

            val baseSpriteSide = minOf(w * 0.94f, h * 0.93f) * surgeScaleBoost
            val squashX = 1f + (if (isFrustrated) 0.04f else 0f) + footImpact * 0.025f * activeRun
            val squashY = 1f + (pushCycle - 0.5f) * 0.042f * activeRun -
                (if (isSurging) 0.024f * activeRun else 0f) -
                (if (isFrustrated) 0.03f else 0f)
            val spriteW = baseSpriteSide * squashX
            val spriteH = baseSpriteSide * squashY

            val spriteCenterX = cx + tremorX + strideShiftX + smoothLean * w * 0.045f
            val spriteBottomY = groundY + h * 0.015f - strideBobPx + footImpact * h * 0.012f * activeRun
            val spriteTopY = spriteBottomY - spriteH
            val pivot = Offset(spriteCenterX, spriteBottomY - spriteH * 0.32f)
            // Lane banking + subtle rhythmic sprint roll (zero sideways skew on surge!)
            val tiltDeg = smoothLean * 10f + strideWave * 2.5f * activeRun

            val tintFilter = if (appliedOutfit != OutfitStyle.ORIGINAL) {
                ColorFilter.tint(
                    appliedOutfit.previewColor.copy(alpha = 0.13f),
                    androidx.compose.ui.graphics.BlendMode.SrcAtop
                )
            } else null

            if (sheet != null) {
                val cellW = sheet.width / 2
                val cellH = sheet.height / 2
                val inset = (minOf(cellW, cellH) / 96).coerceIn(2, 6)
                rotate(degrees = tiltDeg, pivot = pivot) {
                    drawImage(
                        image = sheet,
                        srcOffset = IntOffset(frame.col * cellW + inset, frame.row * cellH + inset),
                        srcSize = IntSize((cellW - inset * 2).coerceAtLeast(1), (cellH - inset * 2).coerceAtLeast(1)),
                        dstOffset = IntOffset(
                            (spriteCenterX - spriteW * 0.5f).roundToInt(),
                            spriteTopY.roundToInt()
                        ),
                        dstSize = IntSize(
                            spriteW.roundToInt().coerceAtLeast(1),
                            spriteH.roundToInt().coerceAtLeast(1)
                        ),
                        colorFilter = tintFilter,
                        filterQuality = FilterQuality.High
                    )

                    if (appliedOutfit.hasCape && chasePerspective) {
                        drawEquippedCapeBehindSprite(
                            cx = spriteCenterX,
                            topY = spriteTopY + spriteH * 0.34f,
                            w = spriteW * 0.92f,
                            h = spriteH * 0.90f,
                            runPhase = runPhase,
                            leanTilt = smoothLean,
                            capeColor = appliedOutfit.previewColor
                        )
                    }

                    if (appliedAccessory != AccessoryStyle.NONE) {
                        drawSpriteAccessoryOverlay(
                            accessory = appliedAccessory,
                            headX = spriteCenterX,
                            headY = spriteTopY + spriteH * 0.16f,
                            headRadius = spriteW * 0.155f,
                            runPhase = runPhase,
                            isRearView = chasePerspective
                        )
                    }
                }
            }

            // Frustration comic '!' burst when runner escapes or dodges cleanly
            if (isFrustrated) {
                drawFrustrationBurst(
                    cx = spriteCenterX + spriteW * 0.27f,
                    cy = spriteTopY + spriteH * 0.12f,
                    scalePx = spriteW * 0.18f,
                    accentColor = chaser.accentColor
                )
            }

            // Surge intensity speed chevrons streaming symmetrically on both shoulders
            if (isSurging) {
                val chevronColor = chaser.secondaryColor.copy(alpha = 0.85f)
                for (side in listOf(-1f, 1f)) {
                    val yOff = spriteTopY + spriteH * 0.28f
                    drawLine(
                        color = chevronColor,
                        start = Offset(spriteCenterX + side * spriteW * 0.42f, yOff),
                        end = Offset(spriteCenterX + side * spriteW * 0.52f, yOff + spriteH * 0.16f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Renders road-locked footstep dust & slide sparks that spawn under alternating shoes
 * and sweep DOWNWARD (+Y) and slightly outward in perspective along the approaching road,
 * reinforcing forward momentum and eliminating any backward-skating illusion.
 */
private fun DrawScope.drawFootDustAndSparks(
    cx: Float,
    groundY: Float,
    w: Float,
    h: Float,
    runPhase: Float,
    isSliding: Boolean,
    accentColor: Color
) {
    val count = if (isSliding) 6 else 4
    val normPhase = ((runPhase / (2f * PI.toFloat())) % 1f + 1f) % 1f
    for (i in 0 until count) {
        val phase = (normPhase + i.toFloat() / count.toFloat()) % 1f
        val footSide = if (i % 2 == 0) -1f else 1f
        // Start under left/right shoe, then expand outward & downward with the rushing asphalt
        val spreadX = footSide * (w * 0.11f + phase * w * (if (isSliding) 0.18f else 0.11f))
        val puffY = groundY - h * 0.012f + phase * h * (if (isSliding) 0.075f else 0.060f)
        val puffRadius = (w * (if (isSliding) 0.036f else 0.030f)) * (0.65f + phase * 0.85f)
        val alpha = (1f - phase) * (if (isSliding) 0.62f else 0.42f)
        drawCircle(
            color = accentColor.copy(alpha = alpha.coerceIn(0f, 0.7f)),
            radius = puffRadius.coerceAtLeast(1.5f),
            center = Offset(cx + spreadX, puffY)
        )
        if (isSliding) {
            drawLine(
                color = accentColor.copy(alpha = (alpha * 0.9f).coerceIn(0f, 0.8f)),
                start = Offset(cx + footSide * w * 0.10f, groundY),
                end = Offset(cx + spreadX, puffY),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawSpriteBackAuras(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    runPhase: Float,
    inWifiZone: Boolean,
    warningAura: Boolean,
    speedBoostActive: Boolean,
    stealthActive: Boolean,
    coffeeBoostActive: Boolean,
    wifiMagnetActive: Boolean,
    outfitStyle: OutfitStyle,
    accentColor: Color
) {
    val pulse = 0.90f + 0.10f * sin(runPhase * 2.2f)
    val baseRadius = minOf(w, h) * 0.46f * pulse

    if (outfitStyle != OutfitStyle.ORIGINAL) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    outfitStyle.previewColor.copy(alpha = 0.36f),
                    outfitStyle.previewColor.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 1.12f
            ),
            radius = baseRadius * 1.12f,
            center = Offset(cx, cy)
        )
    }

    if (inWifiZone || wifiMagnetActive) {
        val ringR = baseRadius * (if (wifiMagnetActive) 1.18f else 1.02f)
        drawCircle(
            color = WifiCyan.copy(alpha = if (wifiMagnetActive) 0.55f else 0.34f),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = if (wifiMagnetActive) 3.5f else 2.2f)
        )
    }

    if (speedBoostActive || coffeeBoostActive) {
        val flameColor = if (coffeeBoostActive) Color(0xFFFFA000) else MangoGold
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    flameColor.copy(alpha = 0.44f),
                    SunsetCoral.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 1.15f
            ),
            radius = baseRadius * 1.15f,
            center = Offset(cx, cy)
        )
    }

    if (warningAura) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EnergyLow.copy(alpha = 0.34f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 1.10f
            ),
            radius = baseRadius * 1.10f,
            center = Offset(cx, cy)
        )
    }

    if (stealthActive) {
        drawCircle(
            color = accentColor.copy(alpha = 0.35f),
            radius = baseRadius * 0.96f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.4f)
        )
    }
}

private fun DrawScope.drawEquippedCapeBehindSprite(
    cx: Float,
    topY: Float,
    w: Float,
    h: Float,
    runPhase: Float,
    leanTilt: Float,
    capeColor: Color
) {
    val billow = sin(runPhase * 2.2f) * w * 0.08f - leanTilt * w * 0.12f
    val capePath = Path().apply {
        moveTo(cx - w * 0.12f, topY)
        lineTo(cx + w * 0.12f, topY)
        quadraticTo(
            cx + w * 0.28f + billow,
            topY + h * 0.18f,
            cx + w * 0.24f + billow * 1.3f,
            topY + h * 0.34f
        )
        quadraticTo(
            cx + billow * 0.8f,
            topY + h * 0.30f,
            cx - w * 0.24f + billow * 0.9f,
            topY + h * 0.34f
        )
        quadraticTo(
            cx - w * 0.28f + billow * 0.5f,
            topY + h * 0.18f,
            cx - w * 0.12f,
            topY
        )
        close()
    }
    drawPath(
        path = capePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                capeColor,
                capeColor.copy(alpha = 0.78f),
                MangoGold.copy(alpha = 0.82f)
            ),
            startY = topY,
            endY = topY + h * 0.35f
        )
    )
}

private fun DrawScope.drawSpriteAccessoryOverlay(
    accessory: AccessoryStyle,
    headX: Float,
    headY: Float,
    headRadius: Float,
    runPhase: Float,
    isRearView: Boolean = false
) {
    when (accessory) {
        AccessoryStyle.NONE -> Unit
        AccessoryStyle.GOLDEN_CROWN -> {
            val crownBottom = headY - headRadius * 0.62f
            val crownW = headRadius * 1.15f
            val crownH = headRadius * 0.72f
            val crownPath = Path().apply {
                moveTo(headX - crownW * 0.5f, crownBottom)
                lineTo(headX - crownW * 0.58f, crownBottom - crownH * 0.82f)
                lineTo(headX - crownW * 0.22f, crownBottom - crownH * 0.42f)
                lineTo(headX, crownBottom - crownH)
                lineTo(headX + crownW * 0.22f, crownBottom - crownH * 0.42f)
                lineTo(headX + crownW * 0.58f, crownBottom - crownH * 0.82f)
                lineTo(headX + crownW * 0.5f, crownBottom)
                close()
            }
            drawPath(
                path = crownPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF59D), MangoGold, Color(0xFFE65100)),
                    startY = crownBottom - crownH,
                    endY = crownBottom
                )
            )
            drawCircle(
                color = WifiCyan,
                radius = headRadius * 0.14f,
                center = Offset(headX, crownBottom - crownH * 0.34f)
            )
        }
        AccessoryStyle.COOL_SHADES -> {
            if (isRearView) {
                // Sleek neon sunglasses temple tips peeking past the sides of the head from behind
                for (side in listOf(-1f, 1f)) {
                    drawLine(
                        color = WifiCyan,
                        start = Offset(headX + side * headRadius * 0.92f, headY + headRadius * 0.02f),
                        end = Offset(headX + side * headRadius * 0.74f, headY + headRadius * 0.12f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                val eyeY = headY + headRadius * 0.10f
                val lensW = headRadius * 0.56f
                val lensH = headRadius * 0.34f
                drawRoundRect(
                    color = Color(0xFF0E1324),
                    topLeft = Offset(headX - lensW - headRadius * 0.06f, eyeY - lensH * 0.5f),
                    size = Size(lensW, lensH),
                    cornerRadius = CornerRadius(lensH * 0.35f, lensH * 0.35f)
                )
                drawRoundRect(
                    color = Color(0xFF0E1324),
                    topLeft = Offset(headX + headRadius * 0.06f, eyeY - lensH * 0.5f),
                    size = Size(lensW, lensH),
                    cornerRadius = CornerRadius(lensH * 0.35f, lensH * 0.35f)
                )
                drawLine(
                    color = WifiCyan,
                    start = Offset(headX - lensW * 0.7f, eyeY - lensH * 0.2f),
                    end = Offset(headX - lensW * 0.2f, eyeY + lensH * 0.15f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = WifiCyan,
                    start = Offset(headX + lensW * 0.25f, eyeY - lensH * 0.2f),
                    end = Offset(headX + lensW * 0.75f, eyeY + lensH * 0.15f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
        }
        AccessoryStyle.BASEBALL_CAP -> {
            val capY = headY - headRadius * 0.55f
            drawArc(
                color = SunsetCoral,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headX - headRadius * 0.85f, capY - headRadius * 0.45f),
                size = Size(headRadius * 1.70f, headRadius * 1.05f)
            )
            drawRoundRect(
                color = Color(0xFF1F273D),
                topLeft = Offset(headX - headRadius * 0.40f, capY - headRadius * 0.02f),
                size = Size(headRadius * 1.45f, headRadius * 0.24f),
                cornerRadius = CornerRadius(headRadius * 0.12f, headRadius * 0.12f)
            )
        }
        AccessoryStyle.STAR_HEADBAND -> {
            val bandY = headY - headRadius * 0.58f
            drawArc(
                color = MangoGold,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(headX - headRadius * 0.90f, bandY - headRadius * 0.38f),
                size = Size(headRadius * 1.80f, headRadius * 1.05f),
                style = Stroke(width = 4.2f, cap = StrokeCap.Round)
            )
            drawCircle(
                color = Color(0xFFFFF59D),
                radius = headRadius * 0.22f,
                center = Offset(headX, bandY - headRadius * 0.40f)
            )
        }
        AccessoryStyle.GAMER_HEADSET -> {
            val bandY = headY - headRadius * 0.58f
            drawArc(
                color = Color(0xFF9C27B0),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(headX - headRadius * 0.98f, bandY - headRadius * 0.42f),
                size = Size(headRadius * 1.96f, headRadius * 1.32f),
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )
            drawOval(
                color = WifiCyan,
                topLeft = Offset(headX - headRadius * 1.12f, headY - headRadius * 0.12f),
                size = Size(headRadius * 0.34f, headRadius * 0.56f)
            )
            drawOval(
                color = WifiCyan,
                topLeft = Offset(headX + headRadius * 0.78f, headY - headRadius * 0.12f),
                size = Size(headRadius * 0.34f, headRadius * 0.56f)
            )
        }
        AccessoryStyle.TURBO_BANDANA -> {
            val bandY = headY - headRadius * 0.42f
            val flutter = sin(runPhase * 3.1f) * headRadius * 0.26f
            drawRoundRect(
                color = EnergyHigh,
                topLeft = Offset(headX - headRadius * 0.85f, bandY),
                size = Size(headRadius * 1.70f, headRadius * 0.26f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawLine(
                color = EnergyHigh,
                start = Offset(headX - headRadius * 0.75f, bandY + headRadius * 0.14f),
                end = Offset(headX - headRadius * 1.48f, bandY + flutter),
                strokeWidth = 5.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = EnergyHigh.copy(alpha = 0.85f),
                start = Offset(headX - headRadius * 0.72f, bandY + headRadius * 0.20f),
                end = Offset(headX - headRadius * 1.38f, bandY + headRadius * 0.34f - flutter * 0.7f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawShieldDomeOverlay(
    cx: Float,
    cy: Float,
    radius: Float,
    runPhase: Float
) {
    val pulse = 0.96f + 0.04f * sin(runPhase * 2.5f)
    val r = radius * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                WifiCyan.copy(alpha = 0.14f),
                WifiCyan.copy(alpha = 0.42f)
            ),
            center = Offset(cx, cy),
            radius = r
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = 3.2f)
    )
}

private fun DrawScope.drawDizzyStars(
    cx: Float,
    topY: Float,
    radiusX: Float,
    runPhase: Float
) {
    for (i in 0..2) {
        val angle = runPhase * 3.8f + i * (2f * PI.toFloat() / 3f)
        val sx = cx + cos(angle) * radiusX
        val sy = topY + sin(angle) * radiusX * 0.34f
        drawCircle(
            color = MangoGold,
            radius = 5.2f,
            center = Offset(sx, sy)
        )
        drawCircle(
            color = Color.White,
            radius = 2.4f,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawCelebrationSparkles(
    cx: Float,
    cy: Float,
    radius: Float,
    runPhase: Float,
    accentColor: Color
) {
    for (i in 0..5) {
        val angle = runPhase * 1.8f + i * (PI.toFloat() / 3f)
        val dist = radius * (0.72f + 0.28f * sin(runPhase * 3f + i))
        val sx = cx + cos(angle) * dist
        val sy = cy + sin(angle) * dist * 0.65f
        val starColor = when (i % 3) {
            0 -> MangoGold
            1 -> WifiCyan
            else -> accentColor
        }
        drawCircle(
            color = starColor,
            radius = 4.6f,
            center = Offset(sx, sy)
        )
        drawLine(
            color = Color.White,
            start = Offset(sx - 6f, sy),
            end = Offset(sx + 6f, sy),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(sx, sy - 6f),
            end = Offset(sx, sy + 6f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawFrustrationBurst(
    cx: Float,
    cy: Float,
    scalePx: Float,
    accentColor: Color
) {
    drawCircle(
        color = Color.White,
        radius = scalePx,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = accentColor,
        radius = scalePx,
        center = Offset(cx, cy),
        style = Stroke(width = 3.2f)
    )
    drawLine(
        color = accentColor,
        start = Offset(cx, cy - scalePx * 0.50f),
        end = Offset(cx, cy + scalePx * 0.14f),
        strokeWidth = 4.4f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = accentColor,
        radius = 2.8f,
        center = Offset(cx, cy + scalePx * 0.44f)
    )
}
