package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import com.example.model.Sl8WallpaperPreset
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Hardware-accelerated procedural Cyber Animated Wallpapers strictly matching SL8's
 * Cyan, White, Grey, and Black futuristic aesthetic.
 */
@Composable
fun Sl8AnimatedWallpaperCanvas(
    preset: Sl8WallpaperPreset,
    modifier: Modifier = Modifier,
    isThumbnail: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "sl8_animated_wallpaper")
    val phaseFast by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThumbnail) 5200 else 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_fast"
    )
    val phaseSlow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThumbnail) 9500 else 13000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_slow"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(if (!isThumbnail) Modifier.testTag("home_animated_wallpaper") else Modifier)
    ) {
        when (preset) {
            Sl8WallpaperPreset.ANIM_PULSE_GRID -> drawPulseGrid(phaseFast, pulse)
            Sl8WallpaperPreset.ANIM_DATA_MATRIX -> drawDataMatrix(phaseFast, phaseSlow, isThumbnail)
            Sl8WallpaperPreset.ANIM_ORBITAL_RADAR -> drawOrbitalRadar(phaseFast, phaseSlow, pulse)
            Sl8WallpaperPreset.ANIM_NEURAL_WAVE -> drawNeuralWave(phaseFast, phaseSlow, pulse)
            else -> drawPulseGrid(phaseFast, pulse)
        }
    }
}

private fun DrawScope.drawPulseGrid(phase: Float, pulse: Float) {
    // Deep cyber black-to-graphite background
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ObsidianVoid,
                Color(0xFF040910),
                ObsidianSurface,
                ObsidianVoid
            )
        )
    )

    val w = size.width
    val h = size.height
    val horizonY = h * 0.42f

    // Subtle upper horizon cyan glow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                ElectricCyan.copy(alpha = 0.14f + 0.06f * pulse),
                ElectricCyan.copy(alpha = 0.03f),
                Color.Transparent
            ),
            center = Offset(w * 0.5f, horizonY),
            radius = w * 0.85f
        )
    )

    // Upper subtle cyber stars / telemetry nodes
    for (i in 0 until 16) {
        val nx = ((i * 0.6180339f) % 1f) * w
        val ny = ((i * 0.371f) % 0.88f) * horizonY
        val twinkle = 0.25f + 0.55f * ((sin((phase * 2f * PI + i * 1.3).toDouble()).toFloat() + 1f) * 0.5f)
        val dotColor = if (i % 3 == 0) CyanBright else CyberWhite
        drawRect(
            color = dotColor.copy(alpha = twinkle * 0.65f),
            topLeft = Offset(nx, ny),
            size = Size(2.2f, 2.2f)
        )
    }

    // Horizon line
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                ElectricCyan.copy(alpha = 0.65f + 0.25f * pulse),
                CyberWhite.copy(alpha = 0.7f),
                ElectricCyan.copy(alpha = 0.65f + 0.25f * pulse),
                Color.Transparent
            )
        ),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 1.6f
    )

    // Perspective vertical rays converging to vanishing point
    val vanishX = w * 0.5f
    val rayCount = 12
    for (i in -rayCount..rayCount) {
        val spread = i.toFloat() / rayCount.toFloat()
        val bottomX = vanishX + spread * w * 1.45f
        val topX = vanishX + spread * w * 0.18f
        drawLine(
            color = ElectricCyan.copy(alpha = if (i == 0) 0.36f else 0.17f),
            start = Offset(topX, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = if (i == 0) 1.4f else 1f
        )
    }

    // Animated advancing perspective horizontal grid lines
    val gridRows = 10
    val lowerHeight = h - horizonY
    for (r in 0 until gridRows) {
        val tRaw = (r.toFloat() / gridRows.toFloat() + phase) % 1f
        // Quadratic spacing for true 3D depth motion
        val depth = tRaw * tRaw
        val y = horizonY + depth * lowerHeight
        val alpha = (0.08f + depth * 0.42f).coerceIn(0f, 0.55f)
        drawLine(
            color = ElectricCyan.copy(alpha = alpha),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 0.8f + depth * 1.2f
        )
    }

    // Sweeping horizontal telemetry scan bar
    val scanY = horizonY + phase * lowerHeight
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                CyanBright.copy(alpha = 0.18f),
                Color.Transparent
            ),
            startY = scanY - 24f,
            endY = scanY + 24f
        ),
        topLeft = Offset(0f, scanY - 24f),
        size = Size(w, 48f)
    )
}

private fun DrawScope.drawDataMatrix(phaseFast: Float, phaseSlow: Float, isThumbnail: Boolean) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ObsidianVoid,
                Color(0xFF04080E),
                ObsidianVoid
            )
        )
    )

    val w = size.width
    val h = size.height
    val columns = if (isThumbnail) 12 else 22
    val colWidth = w / columns.toFloat()
    val segHeight = (h / (if (isThumbnail) 16f else 28f)).coerceAtLeast(5f)

    // Subtle background micro-grid
    for (c in 0..columns) {
        val x = c * colWidth
        drawLine(
            color = TitaniumSilver.copy(alpha = 0.04f),
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = 0.8f
        )
    }

    // Cascading cyber telemetry bars
    for (c in 0 until columns) {
        val speedFactor = 1f + (c % 4) * 0.35f
        val offsetSeed = ((c * 0.317f) % 1f)
        val basePhase = if (c % 2 == 0) phaseFast else phaseSlow
        val headNorm = ((basePhase * speedFactor) + offsetSeed) % 1.35f - 0.15f
        val headY = headNorm * h
        val trailSteps = 6 + (c % 5) * 2
        val x = c * colWidth + colWidth * 0.32f
        val barW = (colWidth * 0.34f).coerceAtLeast(2.2f)

        for (step in 0 until trailSteps) {
            val y = headY - step * (segHeight * 1.15f)
            if (y < -segHeight || y > h + segHeight) continue
            val frac = 1f - (step.toFloat() / trailSteps.toFloat())
            val color = when {
                step == 0 -> CyberWhite.copy(alpha = 0.88f)
                step <= 2 -> CyanBright.copy(alpha = 0.62f * frac)
                c % 3 == 0 -> ElectricCyan.copy(alpha = 0.38f * frac)
                else -> TitaniumSilver.copy(alpha = 0.24f * frac)
            }
            drawRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, segHeight * 0.68f)
            )
        }
    }
}

private fun DrawScope.drawOrbitalRadar(phaseFast: Float, phaseSlow: Float, pulse: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ObsidianVoid,
                Color(0xFF050A12),
                ObsidianVoid
            )
        )
    )

    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val maxR = min(w, h) * 0.46f

    // Radial telemetry glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                ElectricCyan.copy(alpha = 0.16f + 0.06f * pulse),
                ElectricCyan.copy(alpha = 0.03f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = maxR * 1.25f
        ),
        radius = maxR * 1.25f,
        center = Offset(cx, cy)
    )

    // Crosshairs
    drawLine(
        color = TitaniumSilver.copy(alpha = 0.12f),
        start = Offset(0f, cy),
        end = Offset(w, cy),
        strokeWidth = 1f
    )
    drawLine(
        color = TitaniumSilver.copy(alpha = 0.12f),
        start = Offset(cx, 0f),
        end = Offset(cx, h),
        strokeWidth = 1f
    )

    // Concentric cyber rings
    val ringScales = floatArrayOf(0.28f, 0.52f, 0.76f, 1.0f)
    ringScales.forEachIndexed { idx, scale ->
        val r = maxR * scale
        drawCircle(
            color = if (idx == 2) ElectricCyan.copy(alpha = 0.34f) else TitaniumSilver.copy(alpha = 0.18f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = if (idx == 2) 1.5f else 1f)
        )
    }

    // Expanding ping ring
    val pingR = maxR * (0.15f + phaseFast * 0.95f)
    val pingAlpha = (1f - phaseFast).coerceIn(0f, 1f) * 0.45f
    drawCircle(
        color = CyanBright.copy(alpha = pingAlpha),
        radius = pingR,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )

    // Rotating orbital arc segments
    val outerAngle = phaseSlow * 360f
    val innerAngle = -phaseFast * 360f
    drawArc(
        color = ElectricCyan.copy(alpha = 0.75f),
        startAngle = outerAngle,
        sweepAngle = 58f,
        useCenter = false,
        topLeft = Offset(cx - maxR, cy - maxR),
        size = Size(maxR * 2f, maxR * 2f),
        style = Stroke(width = 2.6f)
    )
    drawArc(
        color = CyberWhite.copy(alpha = 0.65f),
        startAngle = outerAngle + 180f,
        sweepAngle = 36f,
        useCenter = false,
        topLeft = Offset(cx - maxR, cy - maxR),
        size = Size(maxR * 2f, maxR * 2f),
        style = Stroke(width = 2.0f)
    )
    val midR = maxR * 0.52f
    drawArc(
        color = CyanBright.copy(alpha = 0.72f),
        startAngle = innerAngle,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(cx - midR, cy - midR),
        size = Size(midR * 2f, midR * 2f),
        style = Stroke(width = 2.2f)
    )

    // Rotating radar sweep line + tip node
    val sweepRad = (phaseFast * 2f * PI).toDouble()
    val endX = cx + (cos(sweepRad) * maxR).toFloat()
    val endY = cy + (sin(sweepRad) * maxR).toFloat()
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(ElectricCyan.copy(alpha = 0.1f), CyanBright.copy(alpha = 0.85f)),
            start = Offset(cx, cy),
            end = Offset(endX, endY)
        ),
        start = Offset(cx, cy),
        end = Offset(endX, endY),
        strokeWidth = 2f
    )
    drawRect(
        color = CyberWhite,
        topLeft = Offset(endX - 3f, endY - 3f),
        size = Size(6f, 6f)
    )
}

private fun DrawScope.drawNeuralWave(phaseFast: Float, phaseSlow: Float, pulse: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ObsidianVoid,
                Color(0xFF050B14),
                ObsidianSurface,
                ObsidianVoid
            )
        )
    )

    val w = size.width
    val h = size.height
    val baseY = h * 0.52f
    val samples = 48

    // Draw 5 layered harmonic oscilloscope ribbons
    for (layer in 0 until 5) {
        val path = Path()
        val freq = 1.4f + layer * 0.42f
        val amp = h * (0.045f + layer * 0.016f) * (0.88f + 0.18f * pulse)
        val layerY = baseY + (layer - 2) * (h * 0.045f)
        val speedShift = (if (layer % 2 == 0) phaseFast else phaseSlow) * 2f * PI.toFloat() * (if (layer % 2 == 0) 1f else -1f)

        for (s in 0..samples) {
            val t = s.toFloat() / samples.toFloat()
            val x = t * w
            val envelope = sin(t * PI).toFloat()
            val wave = sin((t * freq * 2f * PI).toDouble() + speedShift + layer * 0.9).toFloat()
            val y = layerY + wave * amp * (0.35f + 0.65f * envelope)
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        val strokeColor = when (layer) {
            0 -> TitaniumSilver.copy(alpha = 0.22f)
            1 -> ElectricCyan.copy(alpha = 0.36f)
            2 -> CyanBright.copy(alpha = 0.72f)
            3 -> CyberWhite.copy(alpha = 0.45f)
            else -> ElectricCyan.copy(alpha = 0.28f)
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = if (layer == 2) 2.4f else 1.4f)
        )
    }

    // Subtle vertical telemetry tick marks along center axis
    val ticks = 16
    for (t in 1 until ticks) {
        val x = w * (t.toFloat() / ticks.toFloat())
        val tickH = if (t % 4 == 0) 14f else 6f
        drawLine(
            color = ElectricCyan.copy(alpha = 0.22f),
            start = Offset(x, baseY - tickH),
            end = Offset(x, baseY + tickH),
            strokeWidth = 1f
        )
    }
}
