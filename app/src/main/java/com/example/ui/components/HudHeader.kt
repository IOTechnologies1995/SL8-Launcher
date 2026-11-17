package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.DeviceTelemetry
import com.example.model.LauncherPreferences
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.Exo2Family
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.ObsidianSurface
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
    }
}

@Composable
fun HudHeader(
    telemetry: DeviceTelemetry,
    preferences: LauncherPreferences = LauncherPreferences(),
    isWeatherLoading: Boolean = false,
    onWeatherClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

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
        ClockToneMode.SILVER -> BrushedSilver to ElectricCyan
        ClockToneMode.CYAN -> ElectricCyan to BrushedSilver
        ClockToneMode.PURE -> Color.White to TitaniumSilver
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hud_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_led_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = if (isLandscape) 6.dp else 12.dp
            )
    ) {
        // Top HUD Status Strip (Clean status telemetry — hold anywhere on home for Settings)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // SL8 Brand Identity Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ObsidianSurface.copy(alpha = 0.85f))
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
                    text = stringResource(R.string.hud_brand_tag),
                    style = MaterialTheme.typography.labelMedium,
                    color = BrushedSilver
                )
            }

            // Live Telemetry (Cellular + Wi-Fi + Battery)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Combined Wi-Fi & Cellular Signal Telemetry Capsule
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianSurface.copy(alpha = 0.8f))
                        .border(0.75.dp, HairlineSilver, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("network_telemetry_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cellular Signal Bars Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("cellular_signal_indicator")
                    ) {
                        CellularSignalBars(
                            signalLevel = telemetry.cellularSignalLevel,
                            isActive = telemetry.isSimReady || telemetry.isCellularConnected
                        )
                        Text(
                            text = if (telemetry.isSimReady || telemetry.isCellularConnected) "CELL" else "NO SIM",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (telemetry.isCellularConnected) {
                                ElectricCyan
                            } else if (telemetry.isSimReady) {
                                BrushedSilver
                            } else {
                                TitaniumSilver.copy(alpha = 0.7f)
                            }
                        )
                    }

                    // Hairline Divider between Cellular and Wi-Fi
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(10.dp)
                            .background(GunmetalSilver)
                    )

                    // Wi-Fi Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("wifi_signal_indicator")
                    ) {
                        Icon(
                            imageVector = if (telemetry.isWifiConnected) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                            contentDescription = null,
                            tint = if (telemetry.isWifiConnected) ElectricCyan else TitaniumSilver.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = telemetry.wifiLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (telemetry.isWifiConnected) BrushedSilver else TitaniumSilver.copy(alpha = 0.7f)
                        )
                    }
                }

                // Battery Telemetry Capsule
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianSurface.copy(alpha = 0.8f))
                        .border(
                            0.75.dp,
                            if (telemetry.isCharging) ElectricCyan.copy(alpha = 0.55f) else HairlineSilver,
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (telemetry.isCharging) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (telemetry.isCharging) CyanBright else BrushedSilver
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 18.dp))

        // Customizable Sleek Digital Clock & Optional Weather Widget + Date + Seconds Sweep Bar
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
                    modifier = Modifier.testTag("hud_clock_text")
                )

                if (amPmStr.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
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

            if (preferences.weatherEnabled || preferences.clockShowDate) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    if (preferences.weatherEnabled) {
                        HudWeatherChip(
                            tempC = preferences.weatherTempC,
                            useFahrenheit = preferences.weatherUseFahrenheit,
                            weatherCode = preferences.weatherCode,
                            isDay = preferences.weatherIsDay,
                            cityName = preferences.weatherCityName,
                            isLoading = isWeatherLoading,
                            onClick = onWeatherClick
                        )
                    }

                    if (preferences.clockShowDate) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TitaniumSilver,
                            modifier = Modifier
                                .padding(bottom = if (preferences.weatherEnabled) 4.dp else 10.dp)
                                .testTag("hud_clock_date")
                        )
                    }
                }
            }
        }

        if (preferences.clockShowSecondsBar) {
            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))

            // Seconds Telemetry Progress Hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(GunmetalSilver.copy(alpha = 0.45f))
                    .testTag("hud_seconds_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(secondsProgress.coerceAtLeast(0.03f))
                        .height(2.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    TitaniumSilver.copy(alpha = 0.4f),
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
private fun CellularSignalBars(
    signalLevel: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBars = when {
        !isActive || signalLevel < 0 -> 0
        else -> signalLevel.coerceIn(0, 4)
    }

    Canvas(modifier = modifier.size(width = 16.dp, height = 12.dp)) {
        val barCount = 4
        val spacing = 1.8.dp.toPx()
        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        for (i in 0 until barCount) {
            val heightFraction = 0.35f + (i * 0.21f)
            val barHeight = size.height * heightFraction
            val left = i * (barWidth + spacing)
            val top = size.height - barHeight
            val lit = isActive && i < activeBars

            drawRoundRect(
                color = when {
                    lit -> ElectricCyan
                    isActive -> GunmetalSilver
                    else -> GunmetalSilver.copy(alpha = 0.45f)
                },
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = corner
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
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianSurface.copy(alpha = 0.84f))
                .border(0.75.dp, ElectricCyan.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = ElectricCyan,
                    strokeWidth = 1.6.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(17.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = tempLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrushedSilver,
                    maxLines = 1
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
