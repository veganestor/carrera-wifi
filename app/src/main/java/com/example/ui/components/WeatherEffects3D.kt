package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WifiCyan
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Twinkling night sky starfield rendered cleanly above the suburban horizon.
 */
fun DrawScope.drawNightStars(
    horizonY: Float,
    nightFactor: Float,
    weatherTimeSec: Float
) {
    if (nightFactor <= 0.12f) return
    val w = size.width
    val starCount = 34
    for (i in 0 until starCount) {
        val sx = (((i * 73 + 19) % 100) / 100f) * w
        val sy = (((i * 41 + 11) % 86) / 100f) * horizonY
        val twinkle = 0.45f + 0.55f * sin(weatherTimeSec * (2.2f + (i % 4) * 0.7f) + i * 1.3f)
        val alpha = (nightFactor * twinkle * 0.90f).coerceIn(0f, 1f)
        val radius = if (i % 5 == 0) 2.2.dp.toPx() else 1.25.dp.toPx()
        drawCircle(
            color = Color(0xFFEAF6FF).copy(alpha = alpha),
            radius = radius,
            center = Offset(sx, sy)
        )
    }
}

/**
 * Warm diagonal golden sunset god-rays sweeping from the low setting sun across the horizon and street.
 */
fun DrawScope.drawSunsetLightRays(
    orbCenter: Offset,
    horizonY: Float,
    sunsetFactor: Float,
    weatherTimeSec: Float
) {
    if (sunsetFactor <= 0.05f) return
    val w = size.width
    val h = size.height
    val shimmer = 0.85f + 0.15f * sin(weatherTimeSec * 1.4f)

    // Warm horizon glow band
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                SunsetCoral.copy(alpha = 0.34f * sunsetFactor * shimmer),
                MangoGold.copy(alpha = 0.22f * sunsetFactor * shimmer),
                Color.Transparent
            ),
            startY = horizonY * 0.35f,
            endY = horizonY + h * 0.22f
        ),
        topLeft = Offset(0f, horizonY * 0.35f),
        size = Size(w, h * 0.40f)
    )

    // 3 soft diagonal golden sunbeams emanating from the setting sun
    for (rayIdx in 0..2) {
        val spread = (rayIdx - 1) * w * 0.24f
        val beamPath = Path().apply {
            moveTo(orbCenter.x - w * 0.03f, orbCenter.y)
            lineTo(orbCenter.x + w * 0.03f, orbCenter.y)
            lineTo(w * 0.48f + spread + w * 0.12f, h * 0.78f)
            lineTo(w * 0.48f + spread - w * 0.12f, h * 0.78f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    MangoGold.copy(alpha = 0.22f * sunsetFactor * shimmer),
                    SunsetCoral.copy(alpha = 0.08f * sunsetFactor),
                    Color.Transparent
                ),
                startY = orbCenter.y,
                endY = h * 0.78f
            )
        )
    }
}

/**
 * Wet asphalt reflections & raindrop puddle ripples projected into 3D road perspective during rain.
 */
fun DrawScope.drawWetRoadReflections(
    horizonY: Float,
    roadTopHalf: Float,
    roadBotHalf: Float,
    scrollOffset: Float,
    rainIntensity: Float,
    streetLightsAlpha: Float,
    weatherTimeSec: Float,
    cameraShiftX: Float = 0f
) {
    if (rainIntensity <= 0.08f) return
    val w = size.width
    val h = size.height
    val cxTop = w * 0.5f + cameraShiftX
    val cxBot = w * 0.5f + cameraShiftX * 0.35f

    // Glossy wet-road sheen over the asphalt
    val wetRoadPath = Path().apply {
        moveTo(cxTop - roadTopHalf, horizonY)
        lineTo(cxTop + roadTopHalf, horizonY)
        lineTo(cxBot + roadBotHalf, h)
        lineTo(cxBot - roadBotHalf, h)
        close()
    }
    drawPath(
        path = wetRoadPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF7FB3D5).copy(alpha = 0.16f * rainIntensity),
                Color(0xFF3E688A).copy(alpha = 0.10f * rainIntensity),
                Color(0xFF1A2A44).copy(alpha = 0.22f * rainIntensity)
            ),
            startY = horizonY,
            endY = h
        )
    )

    // Scrolling streetlamp & WiFi reflections smeared along the wet asphalt
    val puddleCount = 7
    for (i in 0 until puddleCount) {
        val z = ((i / puddleCount.toFloat()) + scrollOffset) % 1f
        if (z < 0.08f) continue
        val p = Perspective3D.depthProgress(z)
        val y = horizonY + p * (h - horizonY)
        val rh = roadTopHalf + (roadBotHalf - roadTopHalf) * p
        val cx = w * 0.5f + cameraShiftX * (1f - p * 0.65f)
        val laneOffset = when (i % 3) {
            0 -> -0.58f
            1 -> 0.58f
            else -> 0f
        }
        val px = cx + rh * laneOffset
        val rw = (14f + 46f * p)
        val rHeight = (4f + 12f * p)

        val reflColor = if (i % 2 == 0) {
            Color(0xFFFFE082).copy(alpha = (0.22f + 0.16f * streetLightsAlpha) * rainIntensity)
        } else {
            WifiCyan.copy(alpha = 0.24f * rainIntensity)
        }
        drawOval(
            color = reflColor,
            topLeft = Offset(px - rw * 0.5f, y - rHeight * 0.5f),
            size = Size(rw, rHeight)
        )

        // Subtle expanding raindrop splash ring on the wet asphalt
        val rippleCycle = ((weatherTimeSec * 2.4f + i * 0.37f) % 1f)
        val ringR = (3f + 15f * p) * rippleCycle
        val ringAlpha = (1f - rippleCycle) * 0.38f * rainIntensity
        drawOval(
            color = Color(0xFFD6EEFF).copy(alpha = ringAlpha),
            topLeft = Offset(px - ringR, y - ringR * 0.38f),
            size = Size(ringR * 2f, ringR * 0.76f),
            style = Stroke(width = (1f + 1.2f * p))
        )
    }
}

/**
 * Multi-layered 3D diagonal rain streaks, distant sky lightning bolt, and atmospheric color grading overlay.
 */
fun DrawScope.drawWeatherAtmosphereOverlay(
    horizonY: Float,
    rainIntensity: Float,
    nightFactor: Float,
    sunsetFactor: Float,
    lightningFlash: Float,
    weatherTimeSec: Float
) {
    val w = size.width
    val h = size.height

    // Subtle atmospheric color grade so houses, lawn, and street unify under sunset or night lighting
    if (sunsetFactor > 0.05f) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    SunsetCoral.copy(alpha = 0.14f * sunsetFactor),
                    MangoGold.copy(alpha = 0.10f * sunsetFactor),
                    Color(0xFF4A1942).copy(alpha = 0.16f * sunsetFactor)
                )
            )
        )
    }

    if (nightFactor > 0.05f) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF060B24).copy(alpha = 0.20f * nightFactor),
                    Color(0xFF0A1438).copy(alpha = 0.24f * nightFactor),
                    Color(0xFF060A1C).copy(alpha = 0.30f * nightFactor)
                )
            )
        )
    }

    // Falling angled 3D rain streaks (background fine drops + foreground fast streaks)
    if (rainIntensity > 0.05f) {
        val dropCount = (54 * rainIntensity).toInt().coerceAtLeast(12)
        val slantX = -w * 0.042f
        for (i in 0 until dropCount) {
            val isNear = i % 3 == 0
            val speed = if (isNear) 1.55f else 1.05f
            val seedX = ((i * 97 + 31) % 1000) / 1000f
            val seedY = ((i * 53 + 17) % 1000) / 1000f
            val t = (seedY + weatherTimeSec * speed) % 1.15f - 0.10f
            val startX = (seedX * (w + w * 0.14f)) - (t * w * 0.08f)
            val startY = t * h
            val dropLen = if (isNear) h * 0.068f else h * 0.038f
            val alpha = (if (isNear) 0.46f else 0.26f) * rainIntensity

            drawLine(
                color = Color(0xFFCDE9FF).copy(alpha = alpha),
                start = Offset(startX, startY),
                end = Offset(startX + slantX * (if (isNear) 0.55f else 0.35f), startY + dropLen),
                strokeWidth = if (isNear) 2.dp.toPx() else 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Dramatic Lightning Bolt in Sky + Brief Storm Illumination Flash
    if (lightningFlash > 0.02f) {
        val boltX = w * (0.28f + 0.44f * ((sin(weatherTimeSec * 1.7f) + 1f) * 0.5f))
        val boltPath = Path().apply {
            moveTo(boltX, 0f)
            lineTo(boltX - w * 0.04f, horizonY * 0.42f)
            lineTo(boltX + w * 0.025f, horizonY * 0.50f)
            lineTo(boltX - w * 0.03f, horizonY * 1.02f)
        }
        drawPath(
            path = boltPath,
            color = Color(0xFFE0F7FA).copy(alpha = lightningFlash.coerceIn(0f, 1f)),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRect(
            color = Color(0xFFD6EEFF).copy(alpha = (lightningFlash * 0.34f).coerceIn(0f, 0.36f))
        )
    }
}

/**
 * Draws a warm glowing conical light beam cast onto the suburban street from an evening/night streetlamp.
 */
fun DrawScope.drawStreetLampLightCone(
    lampX: Float,
    lampTopY: Float,
    groundY: Float,
    scale: Float,
    streetLightsAlpha: Float,
    isLeft: Boolean
) {
    if (streetLightsAlpha <= 0.1f) return
    val inwardDir = if (isLeft) 1f else -1f
    val coneWidth = 34f * scale
    val conePath = Path().apply {
        moveTo(lampX, lampTopY + 3f * scale)
        lineTo(lampX + inwardDir * coneWidth * 1.25f, groundY + 6f * scale)
        lineTo(lampX - inwardDir * coneWidth * 0.55f, groundY + 6f * scale)
        close()
    }
    drawPath(
        path = conePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFE599).copy(alpha = 0.34f * streetLightsAlpha),
                Color(0xFFFFE599).copy(alpha = 0.08f * streetLightsAlpha),
                Color.Transparent
            ),
            startY = lampTopY,
            endY = groundY + 6f * scale
        )
    )
    // Soft glowing bulb halo
    val haloRadius = (26f * scale).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFE599).copy(alpha = 0.60f * streetLightsAlpha),
                Color.Transparent
            ),
            center = Offset(lampX, lampTopY),
            radius = haloRadius
        ),
        radius = haloRadius,
        center = Offset(lampX, lampTopY)
    )
}
