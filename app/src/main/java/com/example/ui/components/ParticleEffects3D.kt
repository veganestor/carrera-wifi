package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.game.Particle3D
import com.example.game.ParticleShape
import kotlin.math.pow

/**
 * Renders 3D perspective-projected particles (Wi-Fi signal bursts, turbo speed streaks,
 * shattering shield shards, and expanding asphalt shockwave rings) matching the suburban
 * street vanishing-point projection in CityRunnerScreen.
 */
fun DrawScope.drawParticles3D(
    particles: List<Particle3D>,
    cameraShiftX: Float = 0f
) {
    if (particles.isEmpty()) return

    val w = size.width
    val h = size.height
    val liftUnitPx = 152.dp.toPx()

    // Draw back-to-front by z so nearer particles layer naturally above farther ones
    for (p in particles) {
        val alpha = p.life.coerceIn(0f, 1f)
        if (alpha <= 0.01f) continue

        val pt = Perspective3D.projectRoadPoint(
            lane = p.lane,
            z = p.z.coerceIn(0.02f, 1.15f),
            widthPx = w,
            heightPx = h,
            cameraShiftX = cameraShiftX
        )
        val scale = pt.scale
        val x = pt.x
        val y = pt.y - p.altitude * liftUnitPx * scale
        val sizePx = p.sizeDp.dp.toPx() * scale

        when (p.shape) {
            ParticleShape.SHOCKWAVE_RING -> {
                val expand = 0.32f + (1f - alpha) * 1.45f
                val ringW = sizePx * 2.4f * expand
                val ringH = sizePx * 0.88f * expand
                val strokePx = (5.5f * alpha + 1.2f).dp.toPx() * scale
                drawOval(
                    color = p.color.copy(alpha = alpha * 0.78f),
                    topLeft = Offset(x - ringW * 0.5f, y - ringH * 0.5f),
                    size = Size(ringW, ringH),
                    style = Stroke(width = strokePx)
                )
                drawOval(
                    color = p.secondaryColor.copy(alpha = alpha * 0.55f),
                    topLeft = Offset(x - ringW * 0.42f, y - ringH * 0.42f),
                    size = Size(ringW * 0.84f, ringH * 0.84f),
                    style = Stroke(width = strokePx * 0.45f)
                )
            }

            ParticleShape.CIRCLE_GLOW -> {
                val r = sizePx * (0.55f + 0.45f * alpha)
                if (r > 0.5f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                p.secondaryColor.copy(alpha = alpha * 0.92f),
                                p.color.copy(alpha = alpha * 0.70f),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = r * 1.65f
                        ),
                        radius = r * 1.65f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = p.secondaryColor.copy(alpha = alpha * 0.95f),
                        radius = r * 0.42f,
                        center = Offset(x, y)
                    )
                }
            }

            ParticleShape.SPARK_STREAK -> {
                val tailDx = -p.vLane * 14.dp.toPx() * scale
                val tailDy = (-p.vZ * 32.dp.toPx() + p.vAltitude * 16.dp.toPx()) * scale
                val start = Offset(x, y)
                val end = Offset(
                    x + tailDx.coerceIn(-sizePx * 2.6f, sizePx * 2.6f),
                    y + tailDy.coerceIn(-sizePx * 2.6f, sizePx * 2.6f)
                )
                // Outer colored glow stroke
                drawLine(
                    color = p.color.copy(alpha = alpha * 0.85f),
                    start = start,
                    end = end,
                    strokeWidth = (sizePx * 0.42f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
                // Bright white core streak
                drawLine(
                    color = p.secondaryColor.copy(alpha = alpha * 0.92f),
                    start = start,
                    end = Offset((start.x + end.x) * 0.5f, (start.y + end.y) * 0.5f),
                    strokeWidth = (sizePx * 0.18f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round
                )
            }

            ParticleShape.SHIELD_SHARD -> {
                val halfW = sizePx * 0.55f
                val halfH = sizePx * 0.82f
                rotate(degrees = p.rotation, pivot = Offset(x, y)) {
                    val diamond = Path().apply {
                        moveTo(x, y - halfH)
                        lineTo(x + halfW, y)
                        lineTo(x, y + halfH)
                        lineTo(x - halfW, y)
                        close()
                    }
                    // Translucent crystalline body
                    drawPath(
                        path = diamond,
                        color = p.color.copy(alpha = alpha * 0.82f)
                    )
                    // Specular facet glint on upper half
                    val glint = Path().apply {
                        moveTo(x, y - halfH)
                        lineTo(x + halfW * 0.65f, y - halfH * 0.1f)
                        lineTo(x, y)
                        lineTo(x - halfW * 0.45f, y - halfH * 0.25f)
                        close()
                    }
                    drawPath(
                        path = glint,
                        color = p.secondaryColor.copy(alpha = alpha * 0.78f)
                    )
                    // Crisp neon rim
                    drawPath(
                        path = diamond,
                        color = p.secondaryColor.copy(alpha = alpha * 0.92f),
                        style = Stroke(width = 1.4.dp.toPx() * scale)
                    )
                }
            }

            ParticleShape.WIFI_ARC -> {
                val expand = 0.75f + (1f - alpha) * 0.65f
                val arcW = sizePx * 1.55f * expand
                val arcH = sizePx * 1.15f * expand
                val strokePx = (2.6f * alpha + 1.0f).dp.toPx() * scale
                drawArc(
                    color = p.color.copy(alpha = alpha * 0.92f),
                    startAngle = 212f,
                    sweepAngle = 116f,
                    useCenter = false,
                    topLeft = Offset(x - arcW * 0.5f, y - arcH * 0.5f),
                    size = Size(arcW, arcH),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    color = p.secondaryColor.copy(alpha = alpha * 0.65f),
                    startAngle = 224f,
                    sweepAngle = 92f,
                    useCenter = false,
                    topLeft = Offset(x - arcW * 0.34f, y - arcH * 0.34f),
                    size = Size(arcW * 0.68f, arcH * 0.68f),
                    style = Stroke(width = strokePx * 0.65f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
