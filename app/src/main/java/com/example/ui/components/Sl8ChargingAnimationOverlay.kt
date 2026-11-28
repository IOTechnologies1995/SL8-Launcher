package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChargingAnimationStyle
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen Cyber Charging Animation overlay triggered on charger plug-in or settings preview.
 * Supports 4 live Canvas styles matching SL8's Cyan / White / Grey / Black visual language.
 */
@Composable
fun Sl8ChargingAnimationOverlay(
    visible: Boolean,
    batteryPercent: Int,
    powerSourceLabel: String,
    style: ChargingAnimationStyle,
    durationSec: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = visible) {
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)),
        exit = fadeOut(tween(240)) + scaleOut(targetScale = 0.98f, animationSpec = tween(240)),
        modifier = modifier
    ) {
        val overlayDesc = stringResource(R.string.cd_charging_animation_overlay)
        val clampedPct = batteryPercent.coerceIn(0, 100)
        val interactionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid.copy(alpha = 0.93f))
                .semantics { contentDescription = overlayDesc }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("sl8_charging_animation_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // Live hardware-accelerated Canvas backdrop for the chosen style
            Sl8ChargingStyleCanvas(
                style = style,
                batteryPercent = clampedPct,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("charging_animation_canvas_${style.name.lowercase()}")
            )

            // Central Cyber Power Telemetry Readout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Telemetry Strip
                Row(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .background(ObsidianElevated.copy(alpha = 0.80f), RectangleShape)
                        .border(0.85.dp, ElectricCyan.copy(alpha = 0.55f), RectangleShape)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.charging_overlay_status),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = ElectricCyan
                        )
                    }
                    Text(
                        text = powerSourceLabel.ifBlank { "AC FAST" },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = CyberWhite,
                        modifier = Modifier.testTag("charging_power_source_label")
                    )
                }

                // Center Percentage Monolith
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$clampedPct%",
                        fontFamily = JuraClockFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (style == ChargingAnimationStyle.MINIMAL_PULSE) 68.sp else 58.sp,
                        letterSpacing = 2.sp,
                        color = CyberWhite,
                        modifier = Modifier.testTag("charging_percent_readout")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(CyanBright, RectangleShape)
                        )
                        Text(
                            text = "${style.shortLabel.uppercase()} // ${if (durationSec == 0) "CONTINUOUS" else "${durationSec}S AUTO"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = ElectricCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Sharp Cyber Progress Blade
                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .height(6.dp)
                            .background(GunmetalSilver.copy(alpha = 0.45f), RectangleShape)
                            .border(0.75.dp, HairlineSilver.copy(alpha = 0.65f), RectangleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (clampedPct / 100f).coerceIn(0.02f, 1f))
                                .height(6.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(ElectricCyan, CyanBright, CyberWhite)
                                    ),
                                    RectangleShape
                                )
                        )
                    }
                }

                // Bottom Dismiss Hint
                Box(
                    modifier = Modifier
                        .background(ObsidianElevated.copy(alpha = 0.72f), RectangleShape)
                        .border(0.75.dp, HairlineSilver.copy(alpha = 0.5f), RectangleShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.charging_overlay_tap_dismiss),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TitaniumSilver
                    )
                }
            }
        }
    }
}

@Composable
fun Sl8ChargingStyleCanvas(
    style: ChargingAnimationStyle,
    batteryPercent: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sl8_charging_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "charging_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "charging_pulse"
    )

    val levelFraction = (batteryPercent.coerceIn(0, 100) / 100f).coerceAtLeast(0.04f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val minDim = minOf(w, h)

        when (style) {
            ChargingAnimationStyle.CYBER_REACTOR -> {
                // Radial core glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.22f * pulse),
                            ElectricCyan.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = minDim * 0.46f
                    ),
                    radius = minDim * 0.46f,
                    center = Offset(cx, cy)
                )

                val outerR = minDim * 0.36f
                val midR = minDim * 0.29f
                val innerR = minDim * 0.23f

                // Outer segmented ticks
                val tickCount = 36
                val activeTicks = (tickCount * levelFraction).toInt().coerceAtLeast(1)
                for (i in 0 until tickCount) {
                    val deg = -90f + (i * (360f / tickCount))
                    val rad = deg * (PI / 180.0)
                    val p0 = Offset(
                        cx + cos(rad).toFloat() * (outerR - 6f),
                        cy + sin(rad).toFloat() * (outerR - 6f)
                    )
                    val p1 = Offset(
                        cx + cos(rad).toFloat() * (outerR + 8f),
                        cy + sin(rad).toFloat() * (outerR + 8f)
                    )
                    drawLine(
                        color = if (i < activeTicks) ElectricCyan else GunmetalSilver.copy(alpha = 0.35f),
                        start = p0,
                        end = p1,
                        strokeWidth = if (i < activeTicks) 3f else 1.5f
                    )
                }

                // Rotating primary energy arcs
                val sweepAngle = phase * 360f
                drawArc(
                    color = ElectricCyan.copy(alpha = 0.90f),
                    startAngle = sweepAngle,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - midR, cy - midR),
                    size = Size(midR * 2f, midR * 2f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = CyanBright.copy(alpha = 0.65f),
                    startAngle = sweepAngle + 180f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(cx - midR, cy - midR),
                    size = Size(midR * 2f, midR * 2f),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Butt)
                )

                // Counter-rotating inner precision ring
                drawArc(
                    color = CyberWhite.copy(alpha = 0.55f),
                    startAngle = -sweepAngle * 1.4f,
                    sweepAngle = 160f * levelFraction + 45f,
                    useCenter = false,
                    topLeft = Offset(cx - innerR, cy - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Butt)
                )

                // Expanding power shockwave ring
                val waveR = innerR + (outerR * 0.65f) * phase
                drawCircle(
                    color = ElectricCyan.copy(alpha = (1f - phase) * 0.38f),
                    radius = waveR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6f)
                )
            }

            ChargingAnimationStyle.PLASMA_SURGE -> {
                // Rising cyber energy fill zone from bottom
                val fillTop = h * (1f - levelFraction * 0.72f - 0.12f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ElectricCyan.copy(alpha = 0.14f),
                            ElectricCyan.copy(alpha = 0.30f * pulse)
                        ),
                        startY = fillTop,
                        endY = h
                    ),
                    topLeft = Offset(0f, fillTop),
                    size = Size(w, h - fillTop)
                )

                // Animated horizontal energy waterline
                val wavePath = Path()
                val segments = 32
                for (i in 0..segments) {
                    val x = (w / segments) * i
                    val y = fillTop + sin((i / segments.toFloat()) * 4f * PI + phase * 2f * PI).toFloat() * 10f
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                drawPath(
                    path = wavePath,
                    color = CyanBright.copy(alpha = 0.85f),
                    style = Stroke(width = 2.6f)
                )

                // Rising vertical cyber plasma columns from charging port
                val cols = 14
                for (i in 0 until cols) {
                    val colX = w * ((i + 0.5f) / cols)
                    val colPhase = (phase + i * 0.19f) % 1f
                    val yHead = h - colPhase * (h - fillTop + 80f)
                    val segLen = 58f + (i % 3) * 24f
                    val alpha = (1f - colPhase).coerceIn(0.15f, 0.9f)
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(CyanBright.copy(alpha = alpha), Color.Transparent),
                            startY = yHead,
                            endY = yHead + segLen
                        ),
                        start = Offset(colX, yHead),
                        end = Offset(colX, yHead + segLen),
                        strokeWidth = if (i % 2 == 0) 3.2f else 2f
                    )
                    drawRect(
                        color = CyberWhite.copy(alpha = alpha * 0.9f),
                        topLeft = Offset(colX - 2.5f, yHead - 2.5f),
                        size = Size(5f, 5f)
                    )
                }
            }

            ChargingAnimationStyle.FLUX_GRID -> {
                // Perspective cyber grid surging up from the bottom USB/charging port
                val horizonY = h * 0.34f
                val gridLines = 12
                for (i in -gridLines..gridLines) {
                    val bottomX = cx + i * (w * 0.12f)
                    val topX = cx + i * (w * 0.024f)
                    drawLine(
                        color = ElectricCyan.copy(alpha = 0.18f),
                        start = Offset(topX, horizonY),
                        end = Offset(bottomX, h),
                        strokeWidth = 1.2f
                    )
                }

                // Moving horizontal scan bars rising from bottom to horizon
                val rings = 8
                for (i in 0 until rings) {
                    val t = (phase + i / rings.toFloat()) % 1f
                    val inv = 1f - t
                    val y = horizonY + (h - horizonY) * (inv * inv)
                    drawLine(
                        color = ElectricCyan.copy(alpha = (1f - t) * 0.55f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.5f + inv * 2f
                    )
                }

                // Radiating rectangular cyber monolith pulses at center
                for (k in 0..2) {
                    val wave = (phase + k * 0.33f) % 1f
                    val halfW = minDim * (0.16f + wave * 0.34f)
                    val halfH = minDim * (0.12f + wave * 0.24f)
                    drawRect(
                        color = ElectricCyan.copy(alpha = (1f - wave) * 0.6f),
                        topLeft = Offset(cx - halfW, cy - halfH),
                        size = Size(halfW * 2f, halfH * 2f),
                        style = Stroke(width = 2.2f)
                    )
                }
            }

            ChargingAnimationStyle.MINIMAL_PULSE -> {
                // Architectural sharp corner brackets + clean breathing cyan frame
                val boxW = minDim * 0.72f
                val boxH = minDim * 0.52f
                val left = cx - boxW / 2f
                val top = cy - boxH / 2f
                val right = cx + boxW / 2f
                val bottom = cy + boxH / 2f
                val bracket = 28f

                // Subtle hairline inner frame
                drawRect(
                    color = BrushedSilver.copy(alpha = 0.18f),
                    topLeft = Offset(left, top),
                    size = Size(boxW, boxH),
                    style = Stroke(width = 1f)
                )

                val cColor = ElectricCyan.copy(alpha = 0.55f + 0.45f * pulse)
                val sw = 3.2f
                // Top-left bracket
                drawLine(cColor, Offset(left, top), Offset(left + bracket, top), sw)
                drawLine(cColor, Offset(left, top), Offset(left, top + bracket), sw)
                // Top-right bracket
                drawLine(cColor, Offset(right, top), Offset(right - bracket, top), sw)
                drawLine(cColor, Offset(right, top), Offset(right, top + bracket), sw)
                // Bottom-left bracket
                drawLine(cColor, Offset(left, bottom), Offset(left + bracket, bottom), sw)
                drawLine(cColor, Offset(left, bottom), Offset(left, bottom - bracket), sw)
                // Bottom-right bracket
                drawLine(cColor, Offset(right, bottom), Offset(right - bracket, bottom), sw)
                drawLine(cColor, Offset(right, bottom), Offset(right, bottom - bracket), sw)

                // Sweeping horizontal laser scan line inside monolith
                val scanY = top + (bottom - top) * phase
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, CyanBright.copy(alpha = 0.75f), Color.Transparent),
                        startX = left,
                        endX = right
                    ),
                    start = Offset(left, scanY),
                    end = Offset(right, scanY),
                    strokeWidth = 2f
                )
            }
        }
    }
}
