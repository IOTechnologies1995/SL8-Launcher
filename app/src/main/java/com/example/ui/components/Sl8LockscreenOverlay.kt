package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceTelemetry
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Sl8LockscreenOverlay(
    telemetry: DeviceTelemetry,
    soundEnabled: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) {
        // Consume system Back on lockscreen so unlock happens intentionally
    }

    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val hapticEngine = remember(context) { Sl8HapticEngine.getInstance(context) }
    val soundEngine = remember(context) { Sl8CrystalSoundEngine.getInstance(context) }

    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val dateSnapshot = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val hourStr = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("HH", Locale.getDefault()).format(dateSnapshot)
    }
    val minuteStr = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateSnapshot)
    }
    val dateLabel = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEEE • MMM dd", Locale.getDefault()).format(dateSnapshot).uppercase(Locale.getDefault())
    }
    val secondsProgress = remember(currentTimeMillis / 1_000L) {
        val sec = SimpleDateFormat("ss", Locale.getDefault()).format(dateSnapshot).toIntOrNull() ?: 0
        (sec / 59f).coerceIn(0f, 1f)
    }

    var isUnlocking by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    val unlockAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "lockscreen_orbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lock_pulse"
    )

    fun triggerUnlockSequence() {
        if (isUnlocking) return
        isUnlocking = true
        hapticEngine.trigger(Sl8HapticStrength.UNLOCK_SURGE, view)
        if (soundEnabled) {
            soundEngine.play(Sl8KeySound.RETURN)
        }
        scope.launch {
            unlockAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
            )
            onUnlocked()
        }
    }

    val p = unlockAnim.value
    // Phase 1 (0..0.3): laser seam ignition & reticle flare
    // Phase 2 (0.24..1.0): dual cybernetic doors slide apart top/bottom
    val splitFraction = ((p - 0.22f) / 0.78f).coerceIn(0f, 1f)
    val seamGlow = if (p < 0.3f) {
        (p / 0.3f).coerceIn(0f, 1f)
    } else {
        (1f - splitFraction * 0.65f).coerceIn(0f, 1f)
    }
    val effectivePull = maxOf(dragProgress, (p / 0.3f).coerceIn(0f, 1f))
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 120.dp.toPx() }
    val unlockDesc = stringResource(R.string.cd_lockscreen_unlock)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isUnlocking) {
                if (isUnlocking) return@pointerInput
                var accumulatedUp = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumulatedUp = 0f },
                    onDragEnd = {
                        if (dragProgress >= 0.48f) {
                            triggerUnlockSequence()
                        } else {
                            dragProgress = 0f
                        }
                    },
                    onDragCancel = { dragProgress = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount < 0f) {
                            accumulatedUp += -dragAmount
                        } else {
                            accumulatedUp = (accumulatedUp - dragAmount * 0.7f).coerceAtLeast(0f)
                        }
                        dragProgress = (accumulatedUp / swipeThresholdPx).coerceIn(0f, 1f)
                        if (dragProgress >= 0.92f) {
                            triggerUnlockSequence()
                        }
                    }
                )
            }
            .testTag("sl8_lockscreen_overlay")
    ) {
        val fullHeightPx = with(density) { maxHeight.toPx() }
        val doorShiftPx = fullHeightPx * 0.56f * splitFraction

        // Top Armor Shutter Plate (holds Telemetry Strip + Hero Clock)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    translationY = -doorShiftPx
                    alpha = (1f - splitFraction * 0.45f).coerceIn(0f, 1f)
                }
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid,
                            ObsidianSurface,
                            ObsidianElevated
                        )
                    )
                )
        ) {
            LockGridBackdrop(
                accentAlpha = 0.08f + effectivePull * 0.12f,
                modifier = Modifier.fillMaxSize()
            )

            // Cyan laser seam on bottom edge of top shutter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                HairlineSilver,
                                ElectricCyan.copy(alpha = (0.35f + seamGlow * 0.65f).coerceIn(0f, 1f)),
                                HairlineSilver
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Lockscreen Top HUD Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ObsidianVoid.copy(alpha = 0.8f))
                            .border(0.75.dp, HairlineSilver, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.lockscreen_security_tag),
                            style = MaterialTheme.typography.labelMedium,
                            color = BrushedSilver
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ObsidianVoid.copy(alpha = 0.8f))
                            .border(0.75.dp, HairlineSilver, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (telemetry.isCellularConnected) "CELL" else if (telemetry.isSimReady) "SIM" else "NO SIM",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (telemetry.isCellularConnected) ElectricCyan else TitaniumSilver
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(10.dp)
                                .background(GunmetalSilver)
                        )
                        Icon(
                            imageVector = if (telemetry.isWifiConnected) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                            contentDescription = null,
                            tint = if (telemetry.isWifiConnected) ElectricCyan else TitaniumSilver.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(10.dp)
                                .background(GunmetalSilver)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (telemetry.isCharging) {
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (telemetry.isCharging) CyanBright else BrushedSilver
                            )
                        }
                    }
                }

                // Hero Lockscreen Sleek Jura Clock
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = BrushedSilver)) {
                                append(hourStr)
                            }
                            withStyle(SpanStyle(color = ElectricCyan)) {
                                append(":")
                            }
                            withStyle(SpanStyle(color = BrushedSilver)) {
                                append(minuteStr)
                            }
                        },
                        fontFamily = JuraClockFamily,
                        fontSize = 72.sp,
                        letterSpacing = 3.sp,
                        modifier = Modifier.testTag("lockscreen_clock_text")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = TitaniumSilver,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Seconds Progress Telemetry Line
                    Box(
                        modifier = Modifier
                            .width(196.dp)
                            .height(2.dp)
                            .background(GunmetalSilver.copy(alpha = 0.45f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(secondsProgress.coerceAtLeast(0.04f))
                                .height(2.dp)
                                .background(ElectricCyan)
                        )
                    }
                }
            }
        }

        // Bottom Armor Shutter Plate (holds Telemetry Prompt & Interactive Unlock Iris Core)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    translationY = doorShiftPx
                    alpha = (1f - splitFraction * 0.45f).coerceIn(0f, 1f)
                }
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianElevated,
                            ObsidianSurface,
                            ObsidianVoid
                        )
                    )
                )
        ) {
            LockGridBackdrop(
                accentAlpha = 0.08f + effectivePull * 0.12f,
                modifier = Modifier.fillMaxSize()
            )

            // Cyan laser seam on top edge of bottom shutter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                HairlineSilver,
                                ElectricCyan.copy(alpha = (0.35f + seamGlow * 0.65f).coerceIn(0f, 1f)),
                                HairlineSilver
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Breach Readiness Readout
                Text(
                    text = when {
                        isUnlocking -> stringResource(R.string.lockscreen_unlocking_status)
                        dragProgress > 0.05f -> "ENGAGING BREACH // ${(dragProgress * 100).toInt()}%"
                        else -> stringResource(R.string.lockscreen_standby_status)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocking || dragProgress > 0.05f) ElectricCyan else TitaniumSilver,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(top = 14.dp)
                )

                // Interactive Cybernetic Iris Unlock Core (Tap OR Drag Up)
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            val lift = dragProgress * 26f
                            translationY = -lift
                            val scale = 1f + effectivePull * 0.16f
                            scaleX = scale
                            scaleY = scale
                        }
                        .semantics { contentDescription = unlockDesc }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = { triggerUnlockSequence() }
                        )
                        .testTag("lockscreen_unlock_node"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension * 0.46f
                        val innerR = size.minDimension * 0.34f
                        val bracketLen = 11.dp.toPx()

                        // Sharp corner reticle brackets
                        val half = size.minDimension * 0.48f
                        val corners = listOf(
                            Offset(center.x - half, center.y - half) to Pair(Offset(1f, 0f), Offset(0f, 1f)),
                            Offset(center.x + half, center.y - half) to Pair(Offset(-1f, 0f), Offset(0f, 1f)),
                            Offset(center.x - half, center.y + half) to Pair(Offset(1f, 0f), Offset(0f, -1f)),
                            Offset(center.x + half, center.y + half) to Pair(Offset(-1f, 0f), Offset(0f, -1f))
                        )
                        val bracketColor = ElectricCyan.copy(alpha = 0.55f + effectivePull * 0.45f)
                        corners.forEach { (pt, dirs) ->
                            drawLine(
                                color = bracketColor,
                                start = pt,
                                end = pt + dirs.first * bracketLen,
                                strokeWidth = 1.6.dp.toPx()
                            )
                            drawLine(
                                color = bracketColor,
                                start = pt,
                                end = pt + dirs.second * bracketLen,
                                strokeWidth = 1.6.dp.toPx()
                            )
                        }

                        // Outer rotating silver/cyan arc segments
                        val speedBoost = orbitAngle + effectivePull * 180f
                        drawArc(
                            color = BrushedSilver.copy(alpha = 0.6f),
                            startAngle = speedBoost,
                            sweepAngle = 72f,
                            useCenter = false,
                            topLeft = Offset(center.x - outerR, center.y - outerR),
                            size = Size(outerR * 2f, outerR * 2f),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Butt)
                        )
                        drawArc(
                            color = ElectricCyan,
                            startAngle = speedBoost + 180f,
                            sweepAngle = 72f + effectivePull * 90f,
                            useCenter = false,
                            topLeft = Offset(center.x - outerR, center.y - outerR),
                            size = Size(outerR * 2f, outerR * 2f),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Butt)
                        )

                        // Inner counter-rotating reticle ring
                        drawArc(
                            color = ElectricCyan.copy(alpha = 0.85f),
                            startAngle = -speedBoost * 1.4f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(center.x - innerR, center.y - innerR),
                            size = Size(innerR * 2f, innerR * 2f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Butt)
                        )
                        drawArc(
                            color = TitaniumSilver.copy(alpha = 0.5f),
                            startAngle = -speedBoost * 1.4f + 180f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(center.x - innerR, center.y - innerR),
                            size = Size(innerR * 2f, innerR * 2f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Butt)
                        )

                        // Center diamond core
                        val coreR = size.minDimension * 0.19f
                        val diamond = Path().apply {
                            moveTo(center.x, center.y - coreR)
                            lineTo(center.x + coreR, center.y)
                            lineTo(center.x, center.y + coreR)
                            lineTo(center.x - coreR, center.y)
                            close()
                        }
                        drawPath(
                            path = diamond,
                            color = if (effectivePull > 0.1f) ElectricCyan.copy(alpha = 0.45f) else CyanSubtle
                        )
                        drawPath(
                            path = diamond,
                            color = ElectricCyan,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                        tint = if (effectivePull > 0.1f) CyanBright else BrushedSilver,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Bottom Prompt Bar
                Box(
                    modifier = Modifier
                        .clip(RectangleShape)
                        .background(ObsidianVoid.copy(alpha = 0.72f))
                        .border(0.75.dp, HairlineSilver, RectangleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lockscreen_unlock_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }

        // Center Laser Flash Bar during door split initiation
        if (seamGlow > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.Center)
                    .graphicsLayer { alpha = seamGlow }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ElectricCyan,
                                CyanBright,
                                ElectricCyan,
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun LockGridBackdrop(
    accentAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val step = 36.dp.toPx()
        val lineColor = ElectricCyan.copy(alpha = accentAlpha.coerceIn(0.03f, 0.25f))
        var x = step
        while (x < size.width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.6.dp.toPx()
            )
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.6.dp.toPx()
            )
            y += step
        }
    }
}
