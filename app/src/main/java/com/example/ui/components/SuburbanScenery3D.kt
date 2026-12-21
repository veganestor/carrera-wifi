package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.CityLevelTheme
import com.example.ui.theme.MangoGold
import kotlin.math.abs

private fun darken(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

private fun blendWith(base: Color, target: Color, amount: Float): Color {
    val t = amount.coerceIn(0f, 1f)
    return Color(
        red = base.red + (target.red - base.red) * t,
        green = base.green + (target.green - base.green) * t,
        blue = base.blue + (target.blue - base.blue) * t,
        alpha = base.alpha
    )
}

private fun DrawScope.drawQuad(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    color: Color
) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawQuadBrush(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    brush: Brush
) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, brush = brush)
}

private fun DrawScope.drawQuadStroke(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    color: Color,
    strokeWidth: Float
) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}

/**
 * Draws a large, realistic 2-story suburban residence in true 1-point perspective along
 * the boulevard — complete with receding street facade, solid 3D gable wall facing the camera,
 * pitched shingled roof, brick chimney, recessed mullioned windows with shutters & night glow,
 * front porch/garage, driveway, receding fence, lush multi-layered tree, flowering bushes,
 * mailbox, and glowing evening streetlamp.
 */
fun DrawScope.drawRealisticSuburbanLot3D(
    isLeft: Boolean,
    zCenter: Float,
    theme: CityLevelTheme,
    variant: Int,
    cameraShiftX: Float,
    skyHazeColor: Color,
    streetLightsAlpha: Float,
    sunsetFactor: Float,
    nightFactor: Float
) {
    val side = if (isLeft) -1f else 1f
    val w = size.width
    val h = size.height

    val zBack = (zCenter - 0.056f).coerceIn(0.03f, 1.08f)
    val zFront = (zCenter + 0.058f).coerceIn(0.07f, 1.16f)
    if (zFront <= 0.08f) return

    val depthFront = Perspective3D.depthProgress(zFront)
    val scale = Perspective3D.scaleAt(depthFront)
    val fogFactor = ((0.30f - zCenter) / 0.28f).coerceIn(0f, 0.72f)

    // Helper for projecting corners of this suburban lot in true 1-point perspective
    fun pt(z: Float, yardOff: Float, elev: Float): Offset =
        Perspective3D.projectSideWorld(
            sideSign = side,
            z = z,
            yardOffsetFromWalk = yardOff,
            heightInRoadWidths = elev,
            widthPx = w,
            heightPx = h,
            cameraShiftX = cameraShiftX
        )

    // Architectural palette & style variety (4 distinct realistic suburban house designs)
    val archStyle = Math.floorMod(variant, 4)
    val rawWall = when (archStyle) {
        0 -> theme.houseWalls[Math.floorMod(variant, theme.houseWalls.size)]
        1 -> Color(0xFFE7D8C3) // Warm Craftsman stucco/cedar
        2 -> Color(0xFFA94D3B) // Classic red-brown brick
        else -> Color(0xFFF3E2C7) // Cream Mediterranean chalet
    }
    val rawRoof = when (archStyle) {
        0 -> theme.roofColors[Math.floorMod(variant, theme.roofColors.size)]
        1 -> Color(0xFF444D5A) // Slate charcoal shingles
        2 -> Color(0xFF3A363B) // Dark townhome slate
        else -> Color(0xFFB35334) // Terracotta roof tiles
    }

    // Apply atmospheric time-of-day lighting + distant horizon haze
    val ambientDim = 1f - nightFactor * 0.42f
    val sunlitWall = blendWith(
        darken(rawWall, ambientDim),
        if (sunsetFactor > 0.25f) Color(0xFFFFB07C) else skyHazeColor,
        if (sunsetFactor > 0.25f) sunsetFactor * 0.24f + fogFactor * 0.45f else fogFactor * 0.65f
    )
    val streetFaceWall = blendWith(darken(sunlitWall, 0.86f), skyHazeColor, fogFactor * 0.25f)
    val nearGableWall = blendWith(darken(sunlitWall, 0.98f), skyHazeColor, fogFactor * 0.20f)
    val roofFrontColor = blendWith(darken(rawRoof, ambientDim * 0.94f), skyHazeColor, fogFactor * 0.58f)
    val roofSlopeColor = blendWith(darken(rawRoof, ambientDim * 0.76f), skyHazeColor, fogFactor * 0.58f)
    val trimWhite = blendWith(
        darken(Color(0xFFF6F4EE), 1f - nightFactor * 0.30f),
        skyHazeColor,
        fogFactor * 0.55f
    )
    val foundationStone = blendWith(darken(Color(0xFF6B6E75), ambientDim), skyHazeColor, fogFactor * 0.55f)

    // Large, realistic 2-story house footprint & elevation in road-half-width units!
    // Houses sit just off the sidewalk (yardOff = 0.20) and rise tall (eaveH = 1.48..1.72, ridgeH = 2.15..2.45)
    val innerOff = 0.20f
    val outerOff = 1.55f
    val ridgeOff = (innerOff + outerOff) * 0.48f
    val eaveH = when (archStyle) {
        0 -> 1.62f // Tall 2-story Colonial
        1 -> 1.46f // Broad Craftsman
        2 -> 1.78f // Tall 2.5-story Brick Townhouse
        else -> 1.54f // Mediterranean Chalet
    }
    val ridgeH = eaveH + when (archStyle) {
        1 -> 0.56f
        2 -> 0.70f
        else -> 0.66f
    }

    // 1. Concrete driveway & walkway from front yard to the sidewalk
    val driveZ0 = (zFront + 0.004f).coerceAtMost(1.16f)
    val driveZ1 = (zFront + 0.036f).coerceAtMost(1.17f)
    val driveColor = blendWith(darken(Color(0xFFB8B6AF), ambientDim), skyHazeColor, fogFactor * 0.55f)
    drawQuad(
        p0 = pt(driveZ0, 0.0f, 0f),
        p1 = pt(driveZ0, 0.75f, 0f),
        p2 = pt(driveZ1, 0.75f, 0f),
        p3 = pt(driveZ1, 0.0f, 0f),
        color = driveColor
    )

    // Cast ground shadow beneath the entire house onto the lawn
    drawQuad(
        p0 = pt(zBack, innerOff - 0.14f, 0f),
        p1 = pt(zBack, outerOff + 0.08f, 0f),
        p2 = pt(zFront + 0.015f, outerOff + 0.08f, 0f),
        p3 = pt(zFront + 0.015f, innerOff - 0.14f, 0f),
        color = Color.Black.copy(alpha = (0.28f * (1f - fogFactor)).coerceIn(0.05f, 0.28f))
    )

    // 2. Receding Street-Facing Side Wall (true 1-point perspective quad toward vanishing point!)
    val sBackBot = pt(zBack, innerOff, 0f)
    val sFrontBot = pt(zFront, innerOff, 0f)
    val sFrontTop = pt(zFront, innerOff, eaveH)
    val sBackTop = pt(zBack, innerOff, eaveH)

    drawQuadBrush(
        p0 = sBackBot,
        p1 = sFrontBot,
        p2 = sFrontTop,
        p3 = sBackTop,
        brush = Brush.verticalGradient(
            colors = listOf(darken(streetFaceWall, 0.88f), streetFaceWall),
            startY = sFrontTop.y,
            endY = sFrontBot.y
        )
    )

    // Stone/concrete foundation plinth along the bottom of the street wall
    val foundH = 0.16f
    drawQuad(
        p0 = sBackBot,
        p1 = sFrontBot,
        p2 = pt(zFront, innerOff, foundH),
        p3 = pt(zBack, innerOff, foundH),
        color = foundationStone
    )

    // Horizontal siding / brick course lines receding accurately in perspective on street wall
    if (depthFront > 0.10f) {
        val plankCount = if (archStyle == 2) 9 else 6
        val lineColor = if (archStyle == 2) {
            Color(0xFF4D2016).copy(alpha = 0.24f * (1f - fogFactor))
        } else {
            Color.Black.copy(alpha = 0.11f * (1f - fogFactor))
        }
        for (i in 1 until plankCount) {
            val hFrac = foundH + (eaveH - foundH) * (i / plankCount.toFloat())
            drawLine(
                color = lineColor,
                start = pt(zBack, innerOff, hFrac),
                end = pt(zFront, innerOff, hFrac),
                strokeWidth = (1.1f * scale).coerceAtLeast(0.7f)
            )
        }
    }

    // Second-story horizontal trim band separating 1st & 2nd floors
    val midFloorH = eaveH * 0.50f
    drawLine(
        color = trimWhite.copy(alpha = 0.85f),
        start = pt(zBack, innerOff, midFloorH),
        end = pt(zFront, innerOff, midFloorH),
        strokeWidth = (2.6f * scale).coerceAtLeast(1f)
    )

    // 3. Solid Near-Facing Gable End Wall (faces approaching runner/camera -> huge 3D depth!)
    val gInnerBot = sFrontBot
    val gOuterBot = pt(zFront, outerOff, 0f)
    val gOuterTop = pt(zFront, outerOff, eaveH)
    val gInnerTop = sFrontTop
    val gPeak = pt(zFront, ridgeOff, ridgeH)

    drawQuadBrush(
        p0 = gInnerBot,
        p1 = gOuterBot,
        p2 = gOuterTop,
        p3 = gInnerTop,
        brush = Brush.verticalGradient(
            colors = listOf(darken(nearGableWall, 0.92f), nearGableWall),
            startY = gInnerTop.y,
            endY = gInnerBot.y
        )
    )
    // Gable triangle above eaves
    val gableTri = Path().apply {
        moveTo(gInnerTop.x, gInnerTop.y)
        lineTo(gPeak.x, gPeak.y)
        lineTo(gOuterTop.x, gOuterTop.y)
        close()
    }
    drawPath(gableTri, color = darken(nearGableWall, 0.94f))

    // Lower stone base on near gable wall (Craftsman / Colonial detail)
    val nearFoundH = if (archStyle == 1) 0.44f else foundH
    drawQuad(
        p0 = gInnerBot,
        p1 = gOuterBot,
        p2 = pt(zFront, outerOff, nearFoundH),
        p3 = pt(zFront, innerOff, nearFoundH),
        color = foundationStone
    )

    // Vertical corner trim boards on the front house edge (crisp architectural realism!)
    drawLine(
        color = trimWhite,
        start = sFrontBot,
        end = sFrontTop,
        strokeWidth = (3.4f * scale).coerceAtLeast(1.1f)
    )
    drawLine(
        color = trimWhite.copy(alpha = 0.72f),
        start = sBackBot,
        end = sBackTop,
        strokeWidth = (2.0f * scale).coerceAtLeast(0.8f)
    )

    // 4. Recessed Multi-Pane Windows on Street Wall + Near Gable Wall (glow warm in sunset/rain/night!)
    val windowsLit = streetLightsAlpha > 0.28f
    val glassTopColor = when {
        windowsLit -> Color(0xFFFFE082)
        sunsetFactor > 0.30f -> Color(0xFFFFB270)
        else -> Color(0xFF496B8A)
    }
    val glassBotColor = when {
        windowsLit -> Color(0xFFFFA726)
        sunsetFactor > 0.30f -> Color(0xFF7D4B63)
        else -> Color(0xFF23394F)
    }
    val shutterColor = blendWith(
        darken(
            when (archStyle) {
                0 -> Color(0xFF234B3A)
                1 -> Color(0xFF5D4037)
                2 -> Color(0xFF1F2B3E)
                else -> Color(0xFF2E5C6E)
            },
            ambientDim
        ),
        skyHazeColor,
        fogFactor * 0.55f
    )

    fun drawStreetWindow(z0: Float, z1: Float, h0: Float, h1: Float) {
        val b0 = pt(z0, innerOff, h0)
        val b1 = pt(z1, innerOff, h0)
        val t1 = pt(z1, innerOff, h1)
        val t0 = pt(z0, innerOff, h1)
        // Outer white frame
        drawQuad(b0, b1, t1, t0, color = trimWhite)
        // Glass interior
        val padZ = (z1 - z0) * 0.14f
        val padH = (h1 - h0) * 0.12f
        val gb0 = pt(z0 + padZ, innerOff, h0 + padH)
        val gb1 = pt(z1 - padZ, innerOff, h0 + padH)
        val gt1 = pt(z1 - padZ, innerOff, h1 - padH)
        val gt0 = pt(z0 + padZ, innerOff, h1 - padH)
        drawQuadBrush(
            p0 = gb0,
            p1 = gb1,
            p2 = gt1,
            p3 = gt0,
            brush = Brush.verticalGradient(
                colors = listOf(glassTopColor, glassBotColor),
                startY = gt1.y,
                endY = gb1.y
            )
        )
        // Window mullions (crossbar)
        val zMid = (z0 + z1) * 0.5f
        val hMid = (h0 + h1) * 0.5f
        val mullionW = (1.6f * scale).coerceAtLeast(0.8f)
        drawLine(trimWhite, pt(zMid, innerOff, h0 + padH), pt(zMid, innerOff, h1 - padH), strokeWidth = mullionW)
        drawLine(trimWhite, pt(z0 + padZ, innerOff, hMid), pt(z1 - padZ, innerOff, hMid), strokeWidth = mullionW)
        // Subtle glowing window spill halo at night
        if (windowsLit && depthFront > 0.14f) {
            val center = Offset((gb0.x + gt1.x) * 0.5f, (gb0.y + gt1.y) * 0.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.28f * streetLightsAlpha), Color.Transparent),
                    center = center,
                    radius = (26f * scale).coerceAtLeast(6f)
                ),
                radius = (26f * scale).coerceAtLeast(6f),
                center = center
            )
        }
    }

    // Two upstairs windows + front door + downstairs picture window on the street-facing wall
    val zSpan = zFront - zBack
    drawStreetWindow(zBack + zSpan * 0.16f, zBack + zSpan * 0.42f, eaveH * 0.58f, eaveH * 0.88f)
    drawStreetWindow(zBack + zSpan * 0.56f, zBack + zSpan * 0.84f, eaveH * 0.58f, eaveH * 0.88f)
    drawStreetWindow(zBack + zSpan * 0.16f, zBack + zSpan * 0.44f, foundH + 0.14f, eaveH * 0.44f)

    // Front Porch Door + Covered Awning + Warm Porch Light on Street-Facing Facade
    val doorZ0 = zBack + zSpan * 0.58f
    val doorZ1 = zBack + zSpan * 0.78f
    val doorH = eaveH * 0.42f
    val doorColor = blendWith(darken(Color(0xFF5D331E), ambientDim), skyHazeColor, fogFactor * 0.5f)
    drawQuad(
        p0 = pt(doorZ0, innerOff, foundH),
        p1 = pt(doorZ1, innerOff, foundH),
        p2 = pt(doorZ1, innerOff, doorH),
        p3 = pt(doorZ0, innerOff, doorH),
        color = trimWhite
    )
    drawQuad(
        p0 = pt(doorZ0 + zSpan * 0.025f, innerOff, foundH),
        p1 = pt(doorZ1 - zSpan * 0.025f, innerOff, foundH),
        p2 = pt(doorZ1 - zSpan * 0.025f, innerOff, doorH - 0.03f),
        p3 = pt(doorZ0 + zSpan * 0.025f, innerOff, doorH - 0.03f),
        color = doorColor
    )
    // Projecting front porch awning roof & column!
    val porchOff = innerOff - 0.11f
    val porchAwningTop = doorH + 0.08f
    val porchAwningBot = doorH + 0.01f
    drawQuad(
        p0 = pt(doorZ0 - zSpan * 0.05f, innerOff, porchAwningTop),
        p1 = pt(doorZ1 + zSpan * 0.05f, innerOff, porchAwningTop),
        p2 = pt(doorZ1 + zSpan * 0.05f, porchOff, porchAwningBot),
        p3 = pt(doorZ0 - zSpan * 0.05f, porchOff, porchAwningBot),
        color = roofSlopeColor
    )
    // White porch support posts
    drawLine(trimWhite, pt(doorZ1 + zSpan * 0.04f, porchOff, porchAwningBot), pt(doorZ1 + zSpan * 0.04f, porchOff, 0f), strokeWidth = (2.8f * scale).coerceAtLeast(1f))
    drawLine(trimWhite, pt(doorZ0 - zSpan * 0.04f, porchOff, porchAwningBot), pt(doorZ0 - zSpan * 0.04f, porchOff, 0f), strokeWidth = (2.2f * scale).coerceAtLeast(0.9f))

    // Glowing porch lantern
    if (streetLightsAlpha > 0.2f && depthFront > 0.12f) {
        val porchLamp = pt(doorZ1 + zSpan * 0.04f, innerOff - 0.02f, doorH - 0.06f)
        val porchRadius = (18f * scale).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.78f * streetLightsAlpha), Color.Transparent),
                center = porchLamp,
                radius = porchRadius
            ),
            radius = porchRadius,
            center = porchLamp
        )
        drawCircle(Color(0xFFFFFDE7), radius = 2.6f * scale, center = porchLamp)
    }

    // Near Gable Wall Architectural Features (Garage door or Shuttered Bay Windows + Attic Window!)
    if (depthFront > 0.08f) {
        val gWinLeft = innerOff + (outerOff - innerOff) * 0.16f
        val gWinRight = innerOff + (outerOff - innerOff) * 0.44f
        val gWin2Left = innerOff + (outerOff - innerOff) * 0.56f
        val gWin2Right = innerOff + (outerOff - innerOff) * 0.84f

        fun drawGableWindow(off0: Float, off1: Float, h0: Float, h1: Float, withShutters: Boolean) {
            if (withShutters) {
                val shW = (off1 - off0) * 0.24f
                drawQuad(pt(zFront, off0 - shW, h0), pt(zFront, off0, h0), pt(zFront, off0, h1), pt(zFront, off0 - shW, h1), shutterColor)
                drawQuad(pt(zFront, off1, h0), pt(zFront, off1 + shW, h0), pt(zFront, off1 + shW, h1), pt(zFront, off1, h1), shutterColor)
            }
            drawQuad(pt(zFront, off0, h0), pt(zFront, off1, h0), pt(zFront, off1, h1), pt(zFront, off0, h1), trimWhite)
            val padO = (off1 - off0) * 0.11f
            val padH = (h1 - h0) * 0.11f
            val p0 = pt(zFront, off0 + padO, h0 + padH)
            val p1 = pt(zFront, off1 - padO, h0 + padH)
            val p2 = pt(zFront, off1 - padO, h1 - padH)
            val p3 = pt(zFront, off0 + padO, h1 - padH)
            drawQuadBrush(
                p0, p1, p2, p3,
                Brush.verticalGradient(listOf(glassTopColor, glassBotColor), startY = p2.y, endY = p0.y)
            )
            val midO = (off0 + off1) * 0.5f
            val midH = (h0 + h1) * 0.5f
            val mw = (1.5f * scale).coerceAtLeast(0.8f)
            drawLine(trimWhite, pt(zFront, midO, h0 + padH), pt(zFront, midO, h1 - padH), strokeWidth = mw)
            drawLine(trimWhite, pt(zFront, off0 + padO, midH), pt(zFront, off1 - padO, midH), strokeWidth = mw)
        }

        // Second-floor windows on near gable
        drawGableWindow(gWinLeft, gWinRight, eaveH * 0.58f, eaveH * 0.87f, withShutters = archStyle != 1)
        drawGableWindow(gWin2Left, gWin2Right, eaveH * 0.58f, eaveH * 0.87f, withShutters = archStyle != 1)

        // Attic circular/arched gable window near roof peak
        val atticCenter = pt(zFront, ridgeOff, eaveH + (ridgeH - eaveH) * 0.42f)
        val atticR = (8.5f * scale).coerceAtLeast(2.2f)
        drawCircle(trimWhite, radius = atticR * 1.25f, center = atticCenter)
        drawCircle(glassTopColor, radius = atticR, center = atticCenter)

        // First-floor Garage Door on Craftsman / Colonial or Big Living Room Windows
        if (archStyle == 1 || archStyle == 0) {
            val gar0 = innerOff + (outerOff - innerOff) * 0.14f
            val gar1 = innerOff + (outerOff - innerOff) * 0.62f
            val garH = eaveH * 0.43f
            val garageColor = blendWith(darken(Color(0xFFEAE6DE), ambientDim), skyHazeColor, fogFactor * 0.52f)
            drawQuad(pt(zFront, gar0, 0f), pt(zFront, gar1, 0f), pt(zFront, gar1, garH), pt(zFront, gar0, garH), trimWhite)
            drawQuad(pt(zFront, gar0 + 0.03f, 0f), pt(zFront, gar1 - 0.03f, 0f), pt(zFront, gar1 - 0.03f, garH - 0.04f), pt(zFront, gar0 + 0.03f, garH - 0.04f), garageColor)
            // Horizontal garage door panels
            for (panel in 1..3) {
                val ph = garH * (panel / 4f)
                drawLine(
                    color = Color.Black.copy(alpha = 0.18f),
                    start = pt(zFront, gar0 + 0.03f, ph),
                    end = pt(zFront, gar1 - 0.03f, ph),
                    strokeWidth = (1.4f * scale).coerceAtLeast(0.7f)
                )
            }
        } else {
            drawGableWindow(gWinLeft, gWinRight, foundH + 0.14f, eaveH * 0.45f, withShutters = true)
            drawGableWindow(gWin2Left, gWin2Right, foundH + 0.14f, eaveH * 0.45f, withShutters = true)
        }
    }

    // 5. 3D Brick Chimney rising behind the roof ridge
    val chimZBack = zBack + zSpan * 0.24f
    val chimZFront = zBack + zSpan * 0.42f
    val chimOffInner = ridgeOff - 0.08f
    val chimOffOuter = ridgeOff + 0.12f
    val chimTopH = ridgeH + 0.28f
    val brickColor = blendWith(darken(Color(0xFF7D3A2B), ambientDim), skyHazeColor, fogFactor * 0.55f)
    drawQuad(
        pt(chimZBack, chimOffInner, eaveH + 0.20f),
        pt(chimZFront, chimOffInner, eaveH + 0.20f),
        pt(chimZFront, chimOffInner, chimTopH),
        pt(chimZBack, chimOffInner, chimTopH),
        darken(brickColor, 0.82f)
    )
    drawQuad(
        pt(chimZFront, chimOffInner, eaveH + 0.20f),
        pt(chimZFront, chimOffOuter, eaveH + 0.20f),
        pt(chimZFront, chimOffOuter, chimTopH),
        pt(chimZFront, chimOffInner, chimTopH),
        brickColor
    )

    // 6. Realistic 3D Pitched Roof with Overhanging Eaves & Perspective Shingle Courses
    val eaveOverhangOff = innerOff - 0.09f
    val outerOverhangOff = outerOff + 0.09f
    val eaveDropH = eaveH - 0.06f
    val roofZBack = (zBack - 0.008f).coerceAtLeast(0.025f)
    val roofZFront = (zFront + 0.008f).coerceAtMost(1.16f)

    // Receding street-facing pitched roof slope
    val rBackEave = pt(roofZBack, eaveOverhangOff, eaveDropH)
    val rFrontEave = pt(roofZFront, eaveOverhangOff, eaveDropH)
    val rFrontRidge = pt(roofZFront, ridgeOff, ridgeH)
    val rBackRidge = pt(roofZBack, ridgeOff, ridgeH)

    drawQuadBrush(
        p0 = rBackEave,
        p1 = rFrontEave,
        p2 = rFrontRidge,
        p3 = rBackRidge,
        brush = Brush.verticalGradient(
            colors = listOf(roofFrontColor, roofSlopeColor),
            startY = rFrontRidge.y,
            endY = rFrontEave.y
        )
    )

    // Shingle / roof-tile perspective courses along the roof slope
    if (depthFront > 0.11f) {
        val courses = 5
        val shingleShade = Color.Black.copy(alpha = 0.22f * (1f - fogFactor))
        for (c in 1 until courses) {
            val t = c / courses.toFloat()
            val cOff = Perspective3D.lerpF(eaveOverhangOff, ridgeOff, t)
            val cH = Perspective3D.lerpF(eaveDropH, ridgeH, t)
            drawLine(
                color = shingleShade,
                start = pt(roofZBack, cOff, cH),
                end = pt(roofZFront, cOff, cH),
                strokeWidth = (1.6f * scale).coerceAtLeast(0.8f)
            )
        }
    }

    // Crisp fascia trim along the near gable roof eaves (V-shape)
    val rFrontOuterEave = pt(roofZFront, outerOverhangOff, eaveDropH)
    val fasciaW = (4.2f * scale).coerceAtLeast(1.3f)
    drawLine(trimWhite, rFrontEave, rFrontRidge, strokeWidth = fasciaW, cap = StrokeCap.Round)
    drawLine(trimWhite, rFrontRidge, rFrontOuterEave, strokeWidth = fasciaW, cap = StrokeCap.Round)
    drawLine(trimWhite, rBackEave, rFrontEave, strokeWidth = (3.0f * scale).coerceAtLeast(1.0f))

    // 7. Front Yard White Picket Fence / Low Stone Wall receding along the sidewalk edge
    val fenceOff = 0.03f
    val fenceH = 0.22f
    val fenceColor = if (archStyle == 2) foundationStone else trimWhite
    drawLine(
        color = fenceColor.copy(alpha = 0.90f),
        start = pt(zBack, fenceOff, fenceH * 0.78f),
        end = pt(zFront, fenceOff, fenceH * 0.78f),
        strokeWidth = (2.4f * scale).coerceAtLeast(0.9f)
    )
    drawLine(
        color = fenceColor.copy(alpha = 0.80f),
        start = pt(zBack, fenceOff, fenceH * 0.36f),
        end = pt(zFront, fenceOff, fenceH * 0.36f),
        strokeWidth = (2.0f * scale).coerceAtLeast(0.8f)
    )
    val pickets = 5
    for (k in 0..pickets) {
        val pz = zBack + zSpan * (k / pickets.toFloat())
        drawLine(
            color = fenceColor,
            start = pt(pz, fenceOff, 0f),
            end = pt(pz, fenceOff, fenceH),
            strokeWidth = (2.6f * scale).coerceAtLeast(1.0f)
        )
    }

    // 8. Flowering Garden Hedges & Neighborhood Mailbox by the curb
    val hedgeZ = zBack + zSpan * 0.30f
    val hedgeBase = pt(hedgeZ, innerOff - 0.05f, 0.08f)
    val hedgeR = (13f * scale).coerceAtLeast(3f)
    val foliageDark = blendWith(darken(Color(0xFF1F5D2B), ambientDim), skyHazeColor, fogFactor * 0.55f)
    val foliageMid = blendWith(darken(Color(0xFF398842), ambientDim), skyHazeColor, fogFactor * 0.55f)
    val foliageLit = blendWith(darken(Color(0xFF66B959), ambientDim), skyHazeColor, fogFactor * 0.55f)
    drawCircle(foliageDark, radius = hedgeR, center = hedgeBase)
    drawCircle(foliageLit, radius = hedgeR * 0.72f, center = Offset(hedgeBase.x - side * hedgeR * 0.25f, hedgeBase.y - hedgeR * 0.25f))
    if (depthFront > 0.18f) {
        val flowerColor = if (variant % 2 == 0) Color(0xFFFF6B9D) else MangoGold
        drawCircle(flowerColor, radius = 2.6f * scale, center = Offset(hedgeBase.x - hedgeR * 0.25f, hedgeBase.y - hedgeR * 0.15f))
        drawCircle(flowerColor, radius = 2.3f * scale, center = Offset(hedgeBase.x + hedgeR * 0.30f, hedgeBase.y - hedgeR * 0.08f))
    }

    // Curbside mailbox
    if (depthFront > 0.14f) {
        val mbZ = (zFront + 0.012f).coerceAtMost(1.16f)
        val mbBot = pt(mbZ, -0.02f, 0f)
        val mbTop = pt(mbZ, -0.02f, 0.22f)
        drawLine(darken(Color(0xFF5D4037), ambientDim), mbBot, mbTop, strokeWidth = (2.8f * scale).coerceAtLeast(1f))
        drawOval(
            color = darken(Color(0xFF283593), ambientDim),
            topLeft = Offset(mbTop.x - 5.5f * scale, mbTop.y - 4f * scale),
            size = Size(11f * scale, 7f * scale)
        )
    }

    // 9. Tall, Lush Multi-Layered Suburban Oak/Maple Tree framing the boulevard!
    val treeZ = (zFront + 0.022f).coerceAtMost(1.16f)
    val treeBase = pt(treeZ, 0.14f, 0f)
    val treeTrunkTop = pt(treeZ, 0.14f, 0.76f)
    val treeCanopyCenter = pt(treeZ, 0.14f, 1.18f)
    val trunkDist = abs(treeBase.y - treeTrunkTop.y).coerceAtLeast(6f)
    val canopyR = (trunkDist * 0.68f).coerceIn(8f, 92f)

    // Cast tree shadow across lawn & sidewalk
    drawOval(
        color = Color.Black.copy(alpha = 0.26f * (1f - fogFactor)),
        topLeft = Offset(treeBase.x - canopyR * 0.95f, treeBase.y - canopyR * 0.18f),
        size = Size(canopyR * 1.9f, canopyR * 0.36f)
    )
    // Tapered wooden trunk + forked branches
    val barkColor = blendWith(darken(Color(0xFF5A3822), ambientDim), skyHazeColor, fogFactor * 0.55f)
    drawLine(
        color = barkColor,
        start = treeBase,
        end = treeTrunkTop,
        strokeWidth = (canopyR * 0.22f).coerceAtLeast(2.2f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = barkColor,
        start = Offset(treeTrunkTop.x, treeTrunkTop.y + trunkDist * 0.18f),
        end = Offset(treeCanopyCenter.x - canopyR * 0.36f, treeCanopyCenter.y + canopyR * 0.12f),
        strokeWidth = (canopyR * 0.11f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = barkColor,
        start = Offset(treeTrunkTop.x, treeTrunkTop.y + trunkDist * 0.22f),
        end = Offset(treeCanopyCenter.x + canopyR * 0.36f, treeCanopyCenter.y + canopyR * 0.10f),
        strokeWidth = (canopyR * 0.11f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
    // Layered 3D foliage clusters (deep underside -> mid green -> sunlit crown highlights)
    drawCircle(foliageDark, radius = canopyR * 0.92f, center = Offset(treeCanopyCenter.x, treeCanopyCenter.y + canopyR * 0.16f))
    drawCircle(foliageMid, radius = canopyR * 0.82f, center = Offset(treeCanopyCenter.x - canopyR * 0.42f, treeCanopyCenter.y + canopyR * 0.04f))
    drawCircle(foliageMid, radius = canopyR * 0.78f, center = Offset(treeCanopyCenter.x + canopyR * 0.42f, treeCanopyCenter.y + canopyR * 0.06f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(foliageLit, foliageMid),
            center = Offset(treeCanopyCenter.x - canopyR * 0.18f, treeCanopyCenter.y - canopyR * 0.36f),
            radius = (canopyR * 0.95f).coerceAtLeast(1f)
        ),
        radius = canopyR * 0.86f,
        center = Offset(treeCanopyCenter.x, treeCanopyCenter.y - canopyR * 0.18f)
    )
    drawCircle(
        color = blendWith(foliageLit, if (sunsetFactor > 0.3f) MangoGold else Color(0xFFB9F6CA), 0.32f),
        radius = canopyR * 0.44f,
        center = Offset(treeCanopyCenter.x - canopyR * 0.24f, treeCanopyCenter.y - canopyR * 0.42f)
    )

    // 9B. Parked 3D Suburban Car in alternating driveways + Curbside Street Signs & Fire Hydrants
    val lotPropType = Math.floorMod(variant, 3)
    if (lotPropType == 1 && depthFront > 0.10f) {
        val carZ0 = (driveZ0 + 0.002f).coerceAtMost(1.15f)
        val carZ1 = (driveZ1 - 0.002f).coerceAtMost(1.16f)
        val carInnerOff = 0.08f
        val carOuterOff = 0.44f
        val carBodyH = 0.23f
        val carRoofH = 0.39f
        val carBaseColor = when (Math.floorMod(variant, 4)) {
            0 -> Color(0xFFD84339) // Cherry Red sedan
            1 -> Color(0xFF2B6CB0) // Cobalt Blue hatchback
            2 -> Color(0xFF2F855A) // Forest Green SUV
            else -> Color(0xFFE2E8F0) // Silver Pearl family car
        }
        val carPaint = blendWith(darken(carBaseColor, ambientDim), skyHazeColor, fogFactor * 0.50f)
        val carRoofPaint = darken(carPaint, 0.88f)
        val carGlass = blendWith(
            if (windowsLit) Color(0xFF334155) else Color(0xFF5B87A8),
            skyHazeColor,
            fogFactor * 0.40f
        )

        // Cast ground shadow beneath car
        drawQuad(
            pt(carZ0 - 0.004f, carInnerOff - 0.04f, 0f),
            pt(carZ0 - 0.004f, carOuterOff + 0.04f, 0f),
            pt(carZ1 + 0.006f, carOuterOff + 0.04f, 0f),
            pt(carZ1 + 0.006f, carInnerOff - 0.04f, 0f),
            Color.Black.copy(alpha = 0.30f * (1f - fogFactor))
        )
        // Car side facing the street (receding body)
        drawQuad(
            pt(carZ0, carInnerOff, 0.05f),
            pt(carZ1, carInnerOff, 0.05f),
            pt(carZ1, carInnerOff, carBodyH),
            pt(carZ0, carInnerOff, carBodyH),
            darken(carPaint, 0.86f)
        )
        // Near-facing car bumper / hood / front-end
        drawQuad(
            pt(carZ1, carInnerOff, 0.05f),
            pt(carZ1, carOuterOff, 0.05f),
            pt(carZ1, carOuterOff, carBodyH),
            pt(carZ1, carInnerOff, carBodyH),
            carPaint
        )
        // Roof & cabin greenhouse
        drawQuad(
            pt(carZ1, carInnerOff + 0.05f, carBodyH),
            pt(carZ1, carOuterOff - 0.05f, carBodyH),
            pt(carZ1, carOuterOff - 0.08f, carRoofH),
            pt(carZ1, carInnerOff + 0.08f, carRoofH),
            carRoofPaint
        )
        // Windshield glass
        drawQuad(
            pt(carZ1, carInnerOff + 0.08f, carBodyH + 0.02f),
            pt(carZ1, carOuterOff - 0.08f, carBodyH + 0.02f),
            pt(carZ1, carOuterOff - 0.10f, carRoofH - 0.02f),
            pt(carZ1, carInnerOff + 0.10f, carRoofH - 0.02f),
            carGlass
        )
        // Wheels with alloy hubcaps
        val wheelR = (5.2f * scale).coerceAtLeast(1.8f)
        val wheelL = pt(carZ1, carInnerOff + 0.04f, 0.05f)
        val wheelRPos = pt(carZ1, carOuterOff - 0.04f, 0.05f)
        drawCircle(Color(0xFF1A202C), radius = wheelR, center = wheelL)
        drawCircle(Color(0xFFCBD5E1), radius = wheelR * 0.45f, center = wheelL)
        drawCircle(Color(0xFF1A202C), radius = wheelR, center = wheelRPos)
        drawCircle(Color(0xFFCBD5E1), radius = wheelR * 0.45f, center = wheelRPos)

        // Headlights / Taillights (glow at dusk/night!)
        val lampColor = if (isLeft) Color(0xFFFFF59D) else Color(0xFFFF5252)
        val hl1 = pt(carZ1, carInnerOff + 0.06f, 0.13f)
        val hl2 = pt(carZ1, carOuterOff - 0.06f, 0.13f)
        val lampR = (2.8f * scale).coerceAtLeast(1.0f)
        drawCircle(lampColor, radius = lampR, center = hl1)
        drawCircle(lampColor, radius = lampR, center = hl2)
        if (streetLightsAlpha > 0.25f) {
            val haloR = (14f * scale).coerceAtLeast(3f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lampColor.copy(alpha = 0.42f * streetLightsAlpha), Color.Transparent),
                    center = hl1,
                    radius = haloR
                ),
                radius = haloR,
                center = hl1
            )
        }
    } else if (lotPropType == 0 && depthFront > 0.14f) {
        // Neighborhood street / speed-limit sign near the curb
        val signZ = (zBack + zSpan * 0.12f).coerceIn(0.05f, 1.15f)
        val signBot = pt(signZ, -0.02f, 0f)
        val signTop = pt(signZ, -0.02f, 0.54f)
        drawLine(
            color = blendWith(Color(0xFF64748B), skyHazeColor, fogFactor * 0.45f),
            start = signBot,
            end = signTop,
            strokeWidth = (2.4f * scale).coerceAtLeast(0.9f)
        )
        val signW = (13f * scale).coerceAtLeast(3.5f)
        val signH = (13f * scale).coerceAtLeast(3.5f)
        val isWarning = Math.floorMod(variant, 2) == 0
        if (isWarning) {
            // Yellow diamond crosswalk / neighborhood sign
            val diamond = Path().apply {
                moveTo(signTop.x, signTop.y - signH * 0.68f)
                lineTo(signTop.x + signW * 0.68f, signTop.y)
                lineTo(signTop.x, signTop.y + signH * 0.68f)
                lineTo(signTop.x - signW * 0.68f, signTop.y)
                close()
            }
            drawPath(diamond, color = blendWith(Color(0xFFFFCA28), skyHazeColor, fogFactor * 0.4f))
            drawPath(diamond, color = Color(0xFF1E293B), style = Stroke(width = (1.3f * scale).coerceAtLeast(0.7f)))
        } else {
            // Classic WiFi / Neighborhood blue-white rectangular street sign
            drawRect(
                color = blendWith(Color(0xFF1565C0), skyHazeColor, fogFactor * 0.4f),
                topLeft = Offset(signTop.x - signW * 0.65f, signTop.y - signH * 0.45f),
                size = Size(signW * 1.3f, signH * 0.9f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(signTop.x - signW * 0.65f, signTop.y - signH * 0.45f),
                size = Size(signW * 1.3f, signH * 0.9f),
                style = Stroke(width = (1.2f * scale).coerceAtLeast(0.7f))
            )
        }
    } else if (lotPropType == 2 && depthFront > 0.16f) {
        // Classic bright red suburban fire hydrant on sidewalk edge
        val hydZ = (zBack + zSpan * 0.78f).coerceIn(0.06f, 1.15f)
        val hydBase = pt(hydZ, -0.02f, 0f)
        val hydTop = pt(hydZ, -0.02f, 0.20f)
        val hydRed = blendWith(darken(Color(0xFFD32F2F), ambientDim), skyHazeColor, fogFactor * 0.45f)
        drawLine(hydRed, hydBase, hydTop, strokeWidth = (6.8f * scale).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        drawCircle(blendWith(Color(0xFFFFCDD2), skyHazeColor, fogFactor * 0.45f), radius = (3.6f * scale).coerceAtLeast(1.2f), center = hydTop)
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(hydTop.x - 4.6f * scale, hydTop.y + 3.2f * scale),
            end = Offset(hydTop.x + 4.6f * scale, hydTop.y + 3.2f * scale),
            strokeWidth = (2.0f * scale).coerceAtLeast(0.9f)
        )
    }

    // 10. Tall Curved Suburban Streetlamp on alternating lots with realistic road light cone!
    if (Math.floorMod(variant, 2) == 0) {
        val lampZ = zFront
        val lampBase = pt(lampZ, -0.04f, 0f)
        val lampTop = pt(lampZ, -0.04f, 1.32f)
        val lampArmTip = pt(lampZ, -0.22f, 1.28f)
        val poleColor = darken(Color(0xFF394252), 1f - nightFactor * 0.22f)
        drawLine(
            color = poleColor,
            start = lampBase,
            end = lampTop,
            strokeWidth = (3.6f * scale).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = poleColor,
            start = lampTop,
            end = lampArmTip,
            strokeWidth = (2.8f * scale).coerceAtLeast(1.0f),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (streetLightsAlpha > 0.25f) Color(0xFFFFF1A8) else Color(0xFFE8EEF5),
            radius = (4.8f * scale).coerceAtLeast(1.6f),
            center = lampArmTip
        )
        drawStreetLampLightCone(
            lampX = lampArmTip.x,
            lampTopY = lampArmTip.y,
            groundY = lampBase.y,
            scale = scale * 1.45f,
            streetLightsAlpha = streetLightsAlpha,
            isLeft = isLeft
        )
    }
}

/**
 * Renders dynamic radial speed streaks along the screen edges during Turbo/Coffee Boost/intense chases
 * plus subtle floating atmospheric pollen motes (day/sunset) or golden fireflies (night).
 */
fun DrawScope.drawSpeedLinesAndAmbientMotes(
    timeSec: Float,
    speedIntensity: Float,
    nightFactor: Float,
    sunsetFactor: Float,
    accentColor: Color
) {
    val w = size.width
    val h = size.height
    if (w < 1f || h < 1f) return

    // 1. Dynamic radial cartoon speed lines on peripheral edges
    val clampedSpeed = speedIntensity.coerceIn(0f, 1f)
    if (clampedSpeed > 0.08f) {
        val vanishX = w * 0.5f
        val vanishY = h * Perspective3D.HORIZON_FRAC
        val lineCount = 14
        for (i in 0 until lineCount) {
            val isLeft = i % 2 == 0
            val phase = (timeSec * (5.2f + (i % 4) * 1.3f) + i * 0.37f) % 1f
            val angleSpread = ((i / 2).toFloat() / (lineCount / 2)) * 0.72f + 0.14f
            val edgeX = if (isLeft) w * (0.02f + (1f - angleSpread) * 0.14f) else w * (0.98f - (1f - angleSpread) * 0.14f)
            val edgeY = h * (0.18f + angleSpread * 0.72f)
            val dirX = edgeX - vanishX
            val dirY = edgeY - vanishY
            val startT = (0.48f + phase * 0.36f).coerceIn(0.45f, 0.92f)
            val endT = (startT + 0.18f + clampedSpeed * 0.14f).coerceAtMost(1.12f)
            val alpha = (clampedSpeed * 0.42f * (1f - phase * 0.45f)).coerceIn(0f, 0.5f)
            val streakColor = if (i % 3 == 0) accentColor.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.85f)
            drawLine(
                color = streakColor,
                start = Offset(vanishX + dirX * startT, vanishY + dirY * startT),
                end = Offset(vanishX + dirX * endT, vanishY + dirY * endT),
                strokeWidth = (1.6f + clampedSpeed * 2.4f),
                cap = StrokeCap.Round
            )
        }
    }

    // 2. Floating sunlit pollen motes (day/sunset) or twinkling warm fireflies (night)
    val moteCount = if (nightFactor > 0.35f) 14 else 9
    val moteBaseColor = when {
        nightFactor > 0.35f -> Color(0xFFFFEB3B)
        sunsetFactor > 0.30f -> Color(0xFFFFD180)
        else -> Color(0xFFFFFFFF)
    }
    for (m in 0 until moteCount) {
        val seed = m * 1.731f
        val mx = ((kotlin.math.sin(timeSec * (0.35f + (m % 3) * 0.12f) + seed * 3.1f) * 0.46f + 0.5f) * w)
        val my = ((kotlin.math.cos(timeSec * (0.28f + (m % 4) * 0.09f) + seed * 2.3f) * 0.32f + 0.42f) * h)
        val twinkle = (0.45f + 0.55f * kotlin.math.sin(timeSec * 3.2f + seed * 5f)).coerceIn(0.15f, 1f)
        val baseR = if (nightFactor > 0.35f) 2.8f + (m % 3) * 0.9f else 2.0f + (m % 2) * 0.8f
        if (nightFactor > 0.35f) {
            val glowR = (baseR * 3.8f).coerceAtLeast(3f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(moteBaseColor.copy(alpha = 0.48f * twinkle), Color.Transparent),
                    center = Offset(mx, my),
                    radius = glowR
                ),
                radius = glowR,
                center = Offset(mx, my)
            )
        }
        drawCircle(
            color = moteBaseColor.copy(alpha = (if (nightFactor > 0.35f) 0.85f else 0.36f) * twinkle),
            radius = baseR,
            center = Offset(mx, my)
        )
    }
}

