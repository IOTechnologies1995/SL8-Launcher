package com.example.ui.components

import android.content.res.Configuration
import android.content.Intent
import android.provider.Settings
import android.media.AudioManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Slider
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BatteryWidgetStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.DeviceTelemetry
import com.example.model.LauncherPreferences
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.Exo2Family
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TitaniumSilver
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun clockFontFamily(style: ClockFontStyle): FontFamily {
    return when (style) {
        ClockFontStyle.JURA -> JuraClockFamily
        ClockFontStyle.EXO2 -> Exo2Family
        ClockFontStyle.SPACE_GROTESK -> SpaceGroteskFamily
        ClockFontStyle.JETBRAINS_MONO -> JetBrainsMonoFamily
        ClockFontStyle.SYSTEM_SANS -> FontFamily.SansSerif
        ClockFontStyle.CLASSIC_SERIF -> FontFamily.Serif
        ClockFontStyle.SYSTEM_MONO -> FontFamily.Monospace
    }
}

@Composable
fun HudHeader(
    telemetry: DeviceTelemetry,
    preferences: LauncherPreferences = LauncherPreferences(),
    isWeatherLoading: Boolean = false,
    onWeatherClick: () -> Unit = {},
    onMediaKey: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var isIslandExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val dateSnapshot = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val use24Hour = preferences.clockUse24Hour

    val hourStr = remember(currentTimeMillis / 60_000L, use24Hour) {
        SimpleDateFormat(if (use24Hour) "HH" else "hh", Locale.getDefault()).format(dateSnapshot)
    }
    val minuteStr = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateSnapshot)
    }
    val amPmStr = remember(currentTimeMillis / 60_000L, use24Hour) {
        if (use24Hour) "" else SimpleDateFormat("a", Locale.US).format(dateSnapshot).uppercase(Locale.US)
    }
    val secondsProgress = remember(currentTimeMillis / 1_000L) {
        val sec = SimpleDateFormat("ss", Locale.getDefault()).format(dateSnapshot).toIntOrNull() ?: 0
        (sec / 59f).coerceIn(0f, 1f)
    }
    val dateLabel = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEE • MMM dd", Locale.getDefault()).format(dateSnapshot).uppercase(Locale.getDefault())
    }

    val clockFont = remember(preferences.clockFontStyle) {
        clockFontFamily(preferences.clockFontStyle)
    }
    val clockFontSize = when (preferences.clockScaleMode) {
        ClockScaleMode.COMPACT -> if (isLandscape) 38.sp else 46.sp
        ClockScaleMode.STANDARD -> if (isLandscape) 46.sp else 62.sp
        ClockScaleMode.HERO -> if (isLandscape) 54.sp else 74.sp
    }
    val (digitColor, colonColor) = when (preferences.clockToneMode) {
        ClockToneMode.SILVER -> sl8Colors.secondary to themeAccent
        ClockToneMode.CYAN -> themeAccent to sl8Colors.onSurface
        ClockToneMode.PURE -> sl8Colors.onSurface to sl8Colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = if (isLandscape) 4.dp else 8.dp
            )
    ) {
        // Always-Displayed Top Cyber Status Bar
        // Left -> Right: [Carrier Name] [Cell Signal] [Wi-Fi Signal] [Battery Gauge] ... [Far Right: Now Playing Dynamic Island]
        CyberStatusBar(
            telemetry = telemetry,
            isIslandExpanded = isIslandExpanded,
            onToggleIsland = { isIslandExpanded = !isIslandExpanded },
            onMediaKey = onMediaKey
        )

        Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 16.dp))

        // Customizable Sleek Digital Clock & Weather Indicator + Date + Seconds Sweep Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = digitColor)) {
                            append(hourStr)
                        }
                        withStyle(SpanStyle(color = colonColor)) {
                            append(":")
                        }
                        withStyle(SpanStyle(color = digitColor)) {
                            append(minuteStr)
                        }
                    },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = clockFont,
                        fontSize = clockFontSize,
                        lineHeight = clockFontSize * 1.04f,
                        letterSpacing = if (preferences.clockFontStyle == ClockFontStyle.JETBRAINS_MONO) 2.sp else 4.sp
                    ),
                    modifier = Modifier.clickable { openSl8Companion(context, "CLK", Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)) }.testTag("hud_clock_text")
                )

                if (amPmStr.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = amPmStr,
                        style = MaterialTheme.typography.labelMedium,
                        color = colonColor,
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .testTag("hud_clock_ampm")
                    )
                }
            }

            if (preferences.weatherEnabled || preferences.batteryWidgetEnabled || preferences.clockShowDate) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    if (preferences.weatherEnabled || preferences.batteryWidgetEnabled) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (preferences.batteryWidgetEnabled) {
                                Box(Modifier.clickable { runCatching { context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) } }) {
                                HudBatteryWidget(
                                    percent = telemetry.batteryPercent,
                                    isCharging = telemetry.isCharging,
                                    style = preferences.batteryWidgetStyle,
                                    showStatus = preferences.batteryWidgetShowStatus
                                )
                                }
                            }
                            if (preferences.weatherEnabled) {
                                HudWeatherChip(
                                    tempC = preferences.weatherTempC,
                                    useFahrenheit = preferences.weatherUseFahrenheit,
                                    weatherCode = preferences.weatherCode,
                                    isDay = preferences.weatherIsDay,
                                    cityName = preferences.weatherCityName,
                                    isLoading = isWeatherLoading,
                                    onClick = { if (!openSl8Companion(context, "STRMCHSR", null)) onWeatherClick() }
                                )
                            }
                        }
                    }

                    if (preferences.clockShowDate) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = sl8Colors.onSurfaceVariant,
                            modifier = Modifier
                                .padding(bottom = if (preferences.weatherEnabled || preferences.batteryWidgetEnabled) 2.dp else 8.dp)
                                .testTag("hud_clock_date")
                        )
                    }
                }
            }
        }

        if (preferences.clockShowSecondsBar) {
            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))

            // Sharp Cyber Seconds Progress Hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(sl8Colors.outline.copy(alpha = 0.55f))
                    .testTag("hud_seconds_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(secondsProgress.coerceAtLeast(0.03f))
                        .height(2.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    sl8Colors.onSurfaceVariant.copy(alpha = 0.45f),
                                    colonColor
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun CyberStatusBar(
    telemetry: DeviceTelemetry,
    isIslandExpanded: Boolean,
    onToggleIsland: () -> Unit,
    onMediaKey: (Int) -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    var controlsExpanded by remember { mutableStateOf(false) }
    val carrierLabel = telemetry.carrierName
        .trim()
        .ifBlank { stringResource(R.string.hud_carrier_fallback) }
        .uppercase(Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_status_bar"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(sl8Colors.background.copy(alpha = 0.48f))
                .pointerInput(Unit) { detectVerticalDragGestures { change, amount -> if (kotlin.math.abs(amount) > 3f) { change.consume(); controlsExpanded = amount > 0 } } }
                .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left telemetry cluster: Carrier -> Cell Signal -> Wi-Fi Signal -> Battery Gauge
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Cellular Carrier Name (Far Left)
                Text(
                    text = carrierLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (telemetry.isSimReady || telemetry.isCellularConnected) {
                        sl8Colors.onSurface
                    } else {
                        sl8Colors.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .widthIn(max = 88.dp)
                        .testTag("status_carrier_name")
                )

                // 2. Cellular Signal Bars Indicator
                Box(
                    modifier = Modifier.testTag("cellular_signal_indicator"),
                    contentAlignment = Alignment.Center
                ) {
                    CellularSignalBars(
                        signalLevel = telemetry.cellularSignalLevel,
                        isActive = telemetry.isSimReady || telemetry.isCellularConnected
                    )
                }

                // 3. Wi-Fi Signal Indicator
                Box(
                    modifier = Modifier.testTag("wifi_signal_indicator"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (telemetry.isWifiConnected) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                        contentDescription = telemetry.wifiLabel,
                        tint = if (telemetry.isWifiConnected) themeAccent else sl8Colors.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Subtle vertical cyber divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(10.dp)
                        .background(sl8Colors.outline)
                )

                // 4. Minimalistic Battery Indicator (Sharp gauge + percentage)
                MinimalBatteryIndicator(
                    percent = telemetry.batteryPercent,
                    isCharging = telemetry.isCharging,
                    modifier = Modifier.testTag("status_battery_indicator")
                )
            }

            Text(if (controlsExpanded) "−" else "+", color = themeAccent, modifier = Modifier.clickable { controlsExpanded = !controlsExpanded }.padding(10.dp))
            Spacer(modifier = Modifier.width(6.dp))

            // 5. Far Right: Now Playing Dynamic Island Pill
            NowPlayingDynamicIsland(
                isAudioPlaying = telemetry.isAudioPlaying,
                streamLabel = telemetry.audioStreamLabel,
                expanded = isIslandExpanded,
                onClick = onToggleIsland
            )
        }

        if (controlsExpanded) Sl8ControlPanel()

        // Expandable Dynamic Island Cyber Media Transport Tray
        AnimatedVisibility(
            visible = isIslandExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sl8Colors.surface.copy(alpha = 0.94f))
                    .border(1.dp, themeAccent.copy(alpha = 0.65f), RectangleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("now_playing_expanded_tray"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = if (telemetry.isAudioPlaying) themeAccent else sl8Colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (telemetry.isAudioPlaying) {
                                stringResource(R.string.hud_now_playing_active)
                            } else {
                                stringResource(R.string.hud_now_playing_idle)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                letterSpacing = 1.sp
                            ),
                            color = if (telemetry.isAudioPlaying) themeAccent else sl8Colors.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = telemetry.audioStreamLabel.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = sl8Colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("media_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_media_prev),
                            tint = sl8Colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("media_play_pause_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(themeAccent.copy(alpha = 0.15f), RectangleShape)
                                .border(0.9.dp, themeAccent, RectangleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (telemetry.isAudioPlaying) {
                                    Icons.Outlined.Pause
                                } else {
                                    Icons.Outlined.PlayArrow
                                },
                                contentDescription = stringResource(R.string.cd_media_play_pause),
                                tint = themeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("media_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SkipNext,
                            contentDescription = stringResource(R.string.cd_media_next),
                            tint = sl8Colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingDynamicIsland(
    isAudioPlaying: Boolean,
    streamLabel: String,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val islandDesc = stringResource(R.string.cd_now_playing_island)
    val islandShape = RoundedCornerShape(14.dp)
    val transition = rememberInfiniteTransition(label = "island_eq")
    val eq1 by transition.animateFloat(
        initialValue = 0.30f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "eq1"
    )
    val eq2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "eq2"
    )
    val eq3 by transition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "eq3"
    )

    val labelText = when {
        isAudioPlaying -> streamLabel.uppercase(Locale.getDefault())
        else -> "MEDIA"
    }

    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 28.dp)
            .clip(islandShape)
            .background(if (expanded || isAudioPlaying) Color(0xFF000000) else sl8Colors.surfaceVariant)
            .border(
                width = if (expanded || isAudioPlaying) 1.dp else 0.75.dp,
                color = if (expanded || isAudioPlaying) themeAccent else sl8Colors.outline,
                shape = islandShape
            )
            .semantics { contentDescription = islandDesc }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp)
            .testTag("now_playing_island"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Equalizer bars (animated when active, compact resting waveform when idle)
        Canvas(modifier = Modifier.size(width = 12.dp, height = 10.dp)) {
            val fractions = if (isAudioPlaying) {
                floatArrayOf(eq1, eq2, eq3)
            } else {
                floatArrayOf(0.35f, 0.55f, 0.35f)
            }
            val barW = 2.dp.toPx()
            val gap = (size.width - barW * 3f) / 2f
            val color = if (isAudioPlaying) themeAccent else sl8Colors.onSurfaceVariant
            for (i in 0 until 3) {
                val h = (size.height * fractions[i]).coerceAtLeast(2f)
                drawRect(
                    color = color,
                    topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                    size = Size(barW, h)
                )
            }
        }

        Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp
            ),
            color = if (isAudioPlaying) sl8Colors.onPrimaryContainer else sl8Colors.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 64.dp)
        )
    }
}

@Composable
private fun MinimalBatteryIndicator(
    percent: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val clamped = percent.coerceIn(0, 100)
    val fillColor = when {
        isCharging -> themeAccent
        clamped <= 20 -> sl8Colors.onSurface
        else -> sl8Colors.secondary
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Canvas(modifier = Modifier.size(width = 18.dp, height = 9.dp)) {
            val capW = 2.dp.toPx()
            val bodyW = size.width - capW - 1.dp.toPx()
            val strokePx = 1.dp.toPx()

            // Outer sharp rectangular cell frame
            drawRect(
                color = if (isCharging) themeAccent else sl8Colors.onSurfaceVariant,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(bodyW - strokePx, size.height - strokePx),
                style = Stroke(width = strokePx)
            )
            // Positive terminal nub
            drawRect(
                color = if (isCharging) themeAccent else sl8Colors.onSurfaceVariant,
                topLeft = Offset(bodyW + 1.dp.toPx(), size.height * 0.28f),
                size = Size(capW, size.height * 0.44f)
            )
            // Charge fill bar
            val innerPad = 2.dp.toPx()
            val fillMaxW = (bodyW - innerPad * 2f).coerceAtLeast(0f)
            val fillW = fillMaxW * (clamped / 100f)
            if (fillW > 0.5f) {
                drawRect(
                    color = fillColor,
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(fillW, size.height - innerPad * 2f)
                )
            }
        }

        if (isCharging) {
            Icon(
                imageVector = Icons.Outlined.Bolt,
                contentDescription = null,
                tint = themeAccent,
                modifier = Modifier.size(11.dp)
            )
        }

        Text(
            text = "$clamped%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.5.sp
            ),
            color = if (isCharging) sl8Colors.onPrimaryContainer else sl8Colors.secondary,
            maxLines = 1
        )
    }
}

@Composable
private fun CellularSignalBars(
    signalLevel: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val activeBars = when {
        !isActive || signalLevel < 0 -> 0
        else -> signalLevel.coerceIn(0, 4)
    }

    Canvas(modifier = modifier.size(width = 16.dp, height = 11.dp)) {
        val barCount = 4
        val spacing = 1.8.dp.toPx()
        val barWidth = (size.width - spacing * (barCount - 1)) / barCount

        for (i in 0 until barCount) {
            val heightFraction = 0.30f + (i * 0.23f)
            val barHeight = size.height * heightFraction
            val left = i * (barWidth + spacing)
            val top = size.height - barHeight
            val lit = isActive && i < activeBars

            drawRect(
                color = when {
                    lit -> themeAccent
                    isActive -> sl8Colors.outline
                    else -> sl8Colors.outline.copy(alpha = 0.45f)
                },
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

@Composable
private fun HudWeatherChip(
    tempC: Double?,
    useFahrenheit: Boolean,
    weatherCode: Int?,
    isDay: Boolean,
    cityName: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val widgetDesc = stringResource(R.string.cd_weather_widget)
    val tempLabel = if (tempC != null) {
        val display = if (useFahrenheit) (tempC * 9.0 / 5.0 + 32.0).roundToInt() else tempC.roundToInt()
        val unit = if (useFahrenheit) "°F" else "°C"
        "$display$unit"
    } else {
        "--°"
    }
    val subLabel = when {
        isLoading -> "SYNC"
        cityName.isNotBlank() -> cityName.uppercase(Locale.getDefault())
        else -> stringResource(R.string.weather_tap_sync)
    }
    val icon = weatherIconForCode(weatherCode, isDay)

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics {
                contentDescription = widgetDesc
            }
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("hud_weather_widget"),
        contentAlignment = Alignment.CenterEnd
    ) {
        Row(
            modifier = Modifier
                .background(sl8Colors.surface.copy(alpha = 0.86f), RectangleShape)
                .border(0.85.dp, themeAccent.copy(alpha = 0.60f), RectangleShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = themeAccent,
                    strokeWidth = 1.6.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = themeAccent,
                    modifier = Modifier.size(17.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = tempLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = sl8Colors.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = sl8Colors.onSurfaceVariant,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HudBatteryWidget(
    percent: Int,
    isCharging: Boolean,
    style: BatteryWidgetStyle,
    showStatus: Boolean
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val clamped = percent.coerceIn(0, 100)
    val widgetDesc = stringResource(R.string.cd_battery_widget)
    val accent = when {
        isCharging -> sl8Colors.onPrimaryContainer
        clamped <= 20 -> sl8Colors.onSurface
        else -> themeAccent
    }
    val statusText = when {
        isCharging -> "CHG"
        clamped >= 98 -> "FULL"
        clamped <= 20 -> "LOW"
        else -> "PWR"
    }

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics { contentDescription = "$widgetDesc $clamped%" }
            .testTag("hud_battery_widget"),
        contentAlignment = Alignment.CenterEnd
    ) {
        when (style) {
            BatteryWidgetStyle.GAUGE_BAR -> {
                Column(
                    modifier = Modifier
                        .background(sl8Colors.surface.copy(alpha = 0.86f), RectangleShape)
                        .border(0.85.dp, accent.copy(alpha = 0.60f), RectangleShape)
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = sl8Colors.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "$clamped%",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = sl8Colors.onSurface,
                            maxLines = 1
                        )
                    }

                    // Segmented cyber gauge bar
                    Canvas(modifier = Modifier.size(width = 48.dp, height = 5.dp)) {
                        val segments = 5
                        val gap = 2.dp.toPx()
                        val segW = (size.width - gap * (segments - 1)) / segments
                        val litSegments = ((clamped / 100f) * segments).roundToInt().coerceIn(0, segments)
                        for (i in 0 until segments) {
                            val lit = i < litSegments || (i == 0 && clamped > 0)
                            drawRect(
                                color = if (lit) accent else sl8Colors.outline.copy(alpha = 0.55f),
                                topLeft = Offset(i * (segW + gap), 0f),
                                size = Size(segW, size.height)
                            )
                        }
                    }

                    if (showStatus) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (isCharging) sl8Colors.onPrimaryContainer else sl8Colors.onSurfaceVariant,
                            fontSize = 8.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            BatteryWidgetStyle.CYBER_CELL -> {
                Row(
                    modifier = Modifier
                        .background(sl8Colors.surface.copy(alpha = 0.86f), RectangleShape)
                        .border(0.85.dp, accent.copy(alpha = 0.60f), RectangleShape)
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Vertical sharp cyber battery cell
                    Canvas(modifier = Modifier.size(width = 13.dp, height = 22.dp)) {
                        val capH = 2.5.dp.toPx()
                        val capW = size.width * 0.48f
                        val bodyTop = capH + 1.dp.toPx()
                        val bodyH = size.height - bodyTop
                        val strokePx = 1.1.dp.toPx()

                        drawRect(
                            color = accent,
                            topLeft = Offset((size.width - capW) / 2f, 0f),
                            size = Size(capW, capH)
                        )
                        drawRect(
                            color = accent,
                            topLeft = Offset(strokePx / 2f, bodyTop + strokePx / 2f),
                            size = Size(size.width - strokePx, bodyH - strokePx),
                            style = Stroke(width = strokePx)
                        )
                        val pad = 2.2.dp.toPx()
                        val maxFillH = (bodyH - pad * 2f).coerceAtLeast(0f)
                        val fillH = maxFillH * (clamped / 100f)
                        if (fillH > 0.5f) {
                            drawRect(
                                color = accent,
                                topLeft = Offset(pad, bodyTop + pad + (maxFillH - fillH)),
                                size = Size(size.width - pad * 2f, fillH)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isCharging) {
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = null,
                                    tint = sl8Colors.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "$clamped%",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = sl8Colors.onSurface,
                                maxLines = 1
                            )
                        }
                        if (showStatus) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = sl8Colors.onSurfaceVariant,
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            BatteryWidgetStyle.COMPACT_TEXT -> {
                Column(
                    modifier = Modifier
                        .background(sl8Colors.surface.copy(alpha = 0.86f), RectangleShape)
                        .border(0.85.dp, accent.copy(alpha = 0.60f), RectangleShape)
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = sl8Colors.onPrimaryContainer,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "BAT $clamped%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp
                            ),
                            color = sl8Colors.onSurface,
                            maxLines = 1
                        )
                    }
                    if (showStatus) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = accent,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun weatherIconForCode(code: Int?, isDay: Boolean): ImageVector {
    return when (code) {
        0, 1 -> if (isDay) Icons.Outlined.WbSunny else Icons.Outlined.NightsStay
        2, 3, 45, 48 -> Icons.Outlined.Cloud
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Outlined.WaterDrop
        71, 73, 75, 77, 85, 86 -> Icons.Outlined.AcUnit
        95, 96, 99 -> Icons.Outlined.Thunderstorm
        else -> if (isDay) Icons.Outlined.WbSunny else Icons.Outlined.Cloud
    }
}


private fun openSl8Companion(context: Context, label: String, fallback: Intent?): Boolean {
    val pm = context.packageManager
    val packageName = when (label) {
        "CLK" -> "com.aistudio.clk.x7k9qm"
        "STRMCHSR" -> "com.aistudio.strmchsr.kxmvqr"
        else -> return false
    }
    val intent = pm.getLaunchIntentForPackage(packageName) ?: fallback ?: return false
    return runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true }.getOrDefault(false)
}

@Composable
private fun Sl8ControlPanel() {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    var volume by remember { mutableStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }
    Column(Modifier.fillMaxWidth().background(sl8Colors.background.copy(alpha = 0.55f)).border(0.8.dp, themeAccent.copy(alpha = 0.65f), RectangleShape).padding(12.dp)) {
        Text("SL8 // CONTROL CENTER", color = themeAccent)
        Text("MEDIA VOLUME", color = sl8Colors.onSurface)
        Slider(value = volume, onValueChange = { volume = it; audio.setStreamVolume(AudioManager.STREAM_MUSIC, it.roundToInt(), 0) }, valueRange = 0f..max.toFloat())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("WI-FI" to Settings.ACTION_WIFI_SETTINGS, "BLUETOOTH" to Settings.ACTION_BLUETOOTH_SETTINGS, "SYSTEM" to Settings.ACTION_SETTINGS).forEach { (label, action) ->
                Text(label, color = themeAccent, modifier = Modifier.clickable { runCatching { context.startActivity(Intent(action)) } }.padding(vertical = 12.dp))
            }
        }
    }
}
