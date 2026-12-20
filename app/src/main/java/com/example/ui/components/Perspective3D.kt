package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import kotlin.math.pow

/**
 * Shared low-angle, eye-level 3D third-person chase camera projection used across
 * the suburban street, towering houses, obstacles, particles, and weather effects.
 */
object Perspective3D {
    /** Eye-level horizon line (~35% from top of playfield) — eliminates top-down look. */
    const val HORIZON_FRAC = 0.35f

    /** Strong perspective foreshortening exponent for authentic street depth. */
    const val DEPTH_EXPONENT = 1.92f

    /** Narrow vanishing-point boulevard half-width at horizon -> wide hero avenue at camera bottom. */
    const val ROAD_TOP_HALF_FRAC = 0.048f
    const val ROAD_BOT_HALF_FRAC = 0.62f

    /** Raised concrete sidewalks flanking the 3-lane suburban avenue. */
    const val WALK_TOP_HALF_FRAC = 0.078f
    const val WALK_BOT_HALF_FRAC = 0.88f

    fun lerpF(start: Float, end: Float, t: Float): Float = start + (end - start) * t

    fun horizonY(heightPx: Float): Float = heightPx * HORIZON_FRAC

    /** Subtle lateral camera parallax opposite the runner's lane for immersive 3D depth. */
    fun cameraShiftX(playerVisualLane: Float, widthPx: Float): Float =
        -(playerVisualLane - 1f) * widthPx * 0.042f

    fun depthProgress(z: Float): Float = z.coerceIn(0f, 1.18f).pow(DEPTH_EXPONENT)

    fun roadHalfWidthAt(depth: Float, widthPx: Float): Float =
        lerpF(widthPx * ROAD_TOP_HALF_FRAC, widthPx * ROAD_BOT_HALF_FRAC, depth)

    fun walkHalfWidthAt(depth: Float, widthPx: Float): Float =
        lerpF(widthPx * WALK_TOP_HALF_FRAC, widthPx * WALK_BOT_HALF_FRAC, depth)

    fun scaleAt(depth: Float): Float = lerpF(0.15f, 1.24f, depth)

    fun groundYAt(depth: Float, heightPx: Float): Float {
        val hy = horizonY(heightPx)
        return hy + depth * (heightPx - hy)
    }

    /**
     * Projects a lane coordinate (0..2) and normalized depth z (0=horizon..1=camera bottom)
     * into 3D perspective screen coordinates.
     */
    fun projectRoadPoint(
        lane: Float,
        z: Float,
        widthPx: Float,
        heightPx: Float,
        cameraShiftX: Float = 0f
    ): PerspectivePoint {
        val depth = depthProgress(z)
        val y = groundYAt(depth, heightPx)
        val roadHalfW = roadHalfWidthAt(depth, widthPx)
        val cx = widthPx * 0.5f + cameraShiftX * (1f - depth * 0.65f)
        val laneOffsetNorm = (lane - 1f) * 0.64f
        val x = cx + laneOffsetNorm * roadHalfW
        val scale = scaleAt(depth)
        return PerspectivePoint(
            x = x,
            y = y,
            scale = scale,
            roadHalfWidth = roadHalfW,
            depth = depth
        )
    }

    /**
     * Projects an architectural 3D point on the left (-1f) or right (+1f) side of the avenue.
     *
     * @param sideSign -1f for left neighborhood side, +1f for right neighborhood side.
     * @param z Depth along the avenue (0=horizon .. 1.15=passing camera).
     * @param yardOffsetFromWalk Multiplier of roadHalfWidth outward from the outer sidewalk edge.
     * @param heightInRoadWidths Vertical elevation above ground measured in units of local roadHalfWidth.
     */
    fun projectSideWorld(
        sideSign: Float,
        z: Float,
        yardOffsetFromWalk: Float,
        heightInRoadWidths: Float,
        widthPx: Float,
        heightPx: Float,
        cameraShiftX: Float = 0f
    ): Offset {
        val depth = depthProgress(z)
        val gy = groundYAt(depth, heightPx)
        val roadHalfW = roadHalfWidthAt(depth, widthPx)
        val walkHalfW = walkHalfWidthAt(depth, widthPx)
        val cx = widthPx * 0.5f + cameraShiftX * (1f - depth * 0.65f)
        val x = cx + sideSign * (walkHalfW + yardOffsetFromWalk * roadHalfW)
        val y = gy - heightInRoadWidths * roadHalfW
        return Offset(x, y)
    }
}

data class PerspectivePoint(
    val x: Float,
    val y: Float,
    val scale: Float,
    val roadHalfWidth: Float,
    val depth: Float = 0.5f
)
