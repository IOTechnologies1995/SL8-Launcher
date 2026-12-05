package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BatteryWidgetStyle
import com.example.model.ChargingAnimationStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.LauncherPreferences
import com.example.model.Sl8WallpaperPreset
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSettingsSheet(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    onIconToneChange: (IconToneMode) -> Unit,
    onIconRenderModeChange: (IconRenderMode) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onGlowDurationChange: (Long) -> Unit,
    onClockFontStyleChange: (ClockFontStyle) -> Unit,
    onClockToneModeChange: (ClockToneMode) -> Unit,
    onClockScaleModeChange: (ClockScaleMode) -> Unit,
    onClockUse24HourChange: (Boolean) -> Unit,
    onClockShowDateChange: (Boolean) -> Unit,
    onClockShowSecondsBarChange: (Boolean) -> Unit,
    onWallpaperPresetChange: (Sl8WallpaperPreset) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onWeatherEnabledChange: (Boolean) -> Unit,
    onWeatherUseFahrenheitChange: (Boolean) -> Unit,
    onSyncWeatherGps: () -> Unit,
    onSyncWeatherCity: (String) -> Unit,
    onBatteryWidgetEnabledChange: (Boolean) -> Unit = {},
    onBatteryWidgetStyleChange: (BatteryWidgetStyle) -> Unit = {},
    onBatteryWidgetShowStatusChange: (Boolean) -> Unit = {},
    onChargingAnimationEnabledChange: (Boolean) -> Unit = {},
    onChargingAnimationStyleChange: (ChargingAnimationStyle) -> Unit = {},
    onChargingAnimationDurationChange: (Int) -> Unit = {},
    onPreviewChargingAnimation: () -> Unit = {},
    onCreateFolder: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onOpenMappings: () -> Unit,
    onOpenKeyboardSettings: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RectangleShape,
        containerColor = sl8Colors.surface,
        contentColor = sl8Colors.onSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .testTag("home_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = themeAccent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.home_settings_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = sl8Colors.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_settings_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(sl8Colors.surfaceVariant, RectangleShape)
                            .border(0.85.dp, sl8Colors.outlineVariant, RectangleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_settings),
                            tint = sl8Colors.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            com.example.ui.theme.LocalSl8Personalization.current?.let { personalization ->
                Sl8CollapsibleSettingsSection(title = "PERSONALIZATION", icon = Icons.Outlined.Tune) {
                    com.example.ui.theme.Sl8ThemePack.entries.forEach { pack ->
                        Sl8OptionPill(label = pack.label, selected = personalization.pack == pack, onClick = { personalization.select(pack) }, modifier = Modifier.fillMaxWidth())
                    }
                    var hex by remember(personalization.pack, personalization.accent) { mutableStateOf(String.format(java.util.Locale.ROOT, "%06X", personalization.accent.toArgb() and 0xFFFFFF)) }
                    OutlinedTextField(value = hex, onValueChange = { hex = it.take(7) }, label = { Text("Accent color (RRGGBB)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    androidx.compose.material3.TextButton(onClick = {
                        hex.removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16)?.let { personalization.applyCustomAccent(androidx.compose.ui.graphics.Color(0xFF000000L or it)) }
                    }) { Text("Apply color") }
                    androidx.compose.material3.TextButton(onClick = { personalization.resetAccent() }) { Text("Reset theme color") }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Glass app icons", modifier = Modifier.weight(1f))
                        androidx.compose.material3.Switch(checked = personalization.glassIcons, onCheckedChange = { personalization.setGlassIconsEnabled(it) })
                    }
                    var message by remember { mutableStateOf(personalization.inscription) }
                    OutlinedTextField(value = message, onValueChange = { message = it.take(60) }, label = { Text("Home screen message") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    androidx.compose.material3.TextButton(onClick = { personalization.saveInscription(message) }) { Text("Save message") }
                }
            }

            // 01 // CLOCK & WEATHER
            Sl8CollapsibleSettingsSection(
                title = stringResource(R.string.home_section_clock_weather),
                icon = Icons.Outlined.Schedule
            ) {
                ClockLivePreviewBox(preferences = preferences)

                SettingSubGroupLabel(stringResource(R.string.settings_clock_font))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "JURA",
                        selected = preferences.clockFontStyle == ClockFontStyle.JURA,
                        onClick = { onClockFontStyleChange(ClockFontStyle.JURA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_font_jura_pill")
                    )
                    Sl8OptionPill(
                        label = "EXO 2",
                        selected = preferences.clockFontStyle == ClockFontStyle.EXO2,
                        onClick = { onClockFontStyleChange(ClockFontStyle.EXO2) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_font_exo2_pill")
                    )
                    Sl8OptionPill(
                        label = "SPACE",
                        selected = preferences.clockFontStyle == ClockFontStyle.SPACE_GROTESK,
                        onClick = { onClockFontStyleChange(ClockFontStyle.SPACE_GROTESK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_font_space_pill")
                    )
                    Sl8OptionPill(
                        label = "MONO",
                        selected = preferences.clockFontStyle == ClockFontStyle.JETBRAINS_MONO,
                        onClick = { onClockFontStyleChange(ClockFontStyle.JETBRAINS_MONO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_font_mono_pill")
                    )
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(ClockFontStyle.SYSTEM_SANS to "SANS", ClockFontStyle.CLASSIC_SERIF to "SERIF", ClockFontStyle.SYSTEM_MONO to "SYSTEM MONO").forEach { (font, label) ->
                        Sl8OptionPill(label = label, selected = preferences.clockFontStyle == font, onClick = { onClockFontStyleChange(font) }, modifier = Modifier.weight(1f))
                    }
                }
                SettingSubGroupLabel(stringResource(R.string.settings_clock_tone))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = "SILVER",
                        selected = preferences.clockToneMode == ClockToneMode.SILVER,
                        onClick = { onClockToneModeChange(ClockToneMode.SILVER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_tone_silver_pill")
                    )
                    Sl8OptionPill(
                        label = "CYAN",
                        selected = preferences.clockToneMode == ClockToneMode.CYAN,
                        onClick = { onClockToneModeChange(ClockToneMode.CYAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_tone_cyan_pill")
                    )
                    Sl8OptionPill(
                        label = "WHITE",
                        selected = preferences.clockToneMode == ClockToneMode.PURE,
                        onClick = { onClockToneModeChange(ClockToneMode.PURE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_tone_pure_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_clock_scale))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "S",
                        selected = preferences.clockScaleMode == ClockScaleMode.COMPACT,
                        onClick = { onClockScaleModeChange(ClockScaleMode.COMPACT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_scale_compact_pill")
                    )
                    Sl8OptionPill(
                        label = "M",
                        selected = preferences.clockScaleMode == ClockScaleMode.STANDARD,
                        onClick = { onClockScaleModeChange(ClockScaleMode.STANDARD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_scale_standard_pill")
                    )
                    Sl8OptionPill(
                        label = "L",
                        selected = preferences.clockScaleMode == ClockScaleMode.HERO,
                        onClick = { onClockScaleModeChange(ClockScaleMode.HERO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clock_scale_hero_pill")
                    )
                    Sl8OptionPill(
                        label = if (preferences.clockUse24Hour) "24H" else "12H",
                        selected = !preferences.clockUse24Hour,
                        onClick = { onClockUse24HourChange(!preferences.clockUse24Hour) },
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("clock_format_toggle_pill")
                    )
                }

                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)

                SheetSwitchRow(
                    label = stringResource(R.string.settings_clock_show_date),
                    checked = preferences.clockShowDate,
                    onCheckedChange = onClockShowDateChange,
                    testTag = "toggle_clock_date_row"
                )
                SheetSwitchRow(
                    label = stringResource(R.string.settings_clock_show_seconds),
                    checked = preferences.clockShowSecondsBar,
                    onCheckedChange = onClockShowSecondsBarChange,
                    testTag = "toggle_clock_seconds_row"
                )

                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)

                SheetSwitchRow(
                    icon = Icons.Outlined.WbSunny,
                    label = stringResource(R.string.settings_weather_toggle),
                    checked = preferences.weatherEnabled,
                    onCheckedChange = onWeatherEnabledChange,
                    testTag = "toggle_weather_widget_row"
                )

                if (preferences.weatherEnabled) {
                    var cityInput by remember(preferences.weatherCityName) {
                        mutableStateOf(preferences.weatherCityName)
                    }
                    SettingSubGroupLabel(stringResource(R.string.settings_weather_unit))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Sl8OptionPill(
                            label = "°F",
                            selected = preferences.weatherUseFahrenheit,
                            onClick = { onWeatherUseFahrenheitChange(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weather_unit_f_pill")
                        )
                        Sl8OptionPill(
                            label = "°C",
                            selected = !preferences.weatherUseFahrenheit,
                            onClick = { onWeatherUseFahrenheitChange(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weather_unit_c_pill")
                        )
                    }

                    SheetActionRow(
                        icon = Icons.Outlined.MyLocation,
                        label = stringResource(R.string.settings_weather_sync_gps),
                        accent = themeAccent,
                        onClick = onSyncWeatherGps,
                        testTag = "weather_sync_gps_button"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = cityInput,
                            onValueChange = { cityInput = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.settings_weather_city_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sl8Colors.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            },
                            singleLine = true,
                            shape = RectangleShape,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = sl8Colors.onSurface),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = themeAccent,
                                unfocusedBorderColor = sl8Colors.outlineVariant,
                                cursorColor = themeAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weather_city_input")
                        )
                        Sl8OptionPill(
                            label = stringResource(R.string.settings_weather_city_set),
                            selected = cityInput.isNotBlank(),
                            onClick = { onSyncWeatherCity(cityInput) },
                            modifier = Modifier
                                .width(84.dp)
                                .testTag("weather_apply_city_button")
                        )
                    }
                }

                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)

                SheetSwitchRow(
                    icon = Icons.Outlined.BatteryChargingFull,
                    label = stringResource(R.string.settings_battery_widget_toggle),
                    checked = preferences.batteryWidgetEnabled,
                    onCheckedChange = onBatteryWidgetEnabledChange,
                    testTag = "toggle_battery_widget_row"
                )

                if (preferences.batteryWidgetEnabled) {
                    SettingSubGroupLabel(stringResource(R.string.settings_battery_widget_style))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Sl8OptionPill(
                            label = "GAUGE",
                            selected = preferences.batteryWidgetStyle == BatteryWidgetStyle.GAUGE_BAR,
                            onClick = { onBatteryWidgetStyleChange(BatteryWidgetStyle.GAUGE_BAR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("battery_style_gauge_pill")
                        )
                        Sl8OptionPill(
                            label = "CELL",
                            selected = preferences.batteryWidgetStyle == BatteryWidgetStyle.CYBER_CELL,
                            onClick = { onBatteryWidgetStyleChange(BatteryWidgetStyle.CYBER_CELL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("battery_style_cell_pill")
                        )
                        Sl8OptionPill(
                            label = "MINIMAL",
                            selected = preferences.batteryWidgetStyle == BatteryWidgetStyle.COMPACT_TEXT,
                            onClick = { onBatteryWidgetStyleChange(BatteryWidgetStyle.COMPACT_TEXT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("battery_style_compact_pill")
                        )
                    }

                    SheetSwitchRow(
                        label = stringResource(R.string.settings_battery_widget_status),
                        checked = preferences.batteryWidgetShowStatus,
                        onCheckedChange = onBatteryWidgetShowStatusChange,
                        testTag = "toggle_battery_status_row"
                    )
                }
            }

            // 02 // WALLPAPER BACKDROP
            Sl8CollapsibleSettingsSection(
                title = stringResource(R.string.home_section_wallpaper),
                icon = Icons.Outlined.Wallpaper
            ) {
                val context = LocalContext.current
                SheetActionRow(
                    icon = Icons.Outlined.Wallpaper,
                    label = "System / Live Wallpaper",
                    badgeText = if (preferences.wallpaperPreset == Sl8WallpaperPreset.SYSTEM) "ACTIVE" else null,
                    accent = if (preferences.wallpaperPreset == Sl8WallpaperPreset.SYSTEM) themeAccent else sl8Colors.onSurface,
                    onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.SYSTEM) },
                    testTag = "wallpaper_system_button"
                )
                SheetActionRow(
                    icon = Icons.Outlined.AddPhotoAlternate,
                    label = "Browse SKN wallpapers",
                    badgeText = null,
                    accent = sl8Colors.onSurface,
                    onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage("com.aistudio.skn.cyb8x")
                        if (intent != null) {
                            onWallpaperPresetChange(Sl8WallpaperPreset.SYSTEM)
                            runCatching { context.startActivity(intent) }.onFailure {
                                android.widget.Toast.makeText(context, "Unable to open SKN", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            android.widget.Toast.makeText(context, "Install SKN from AXIS first", android.widget.Toast.LENGTH_LONG).show()
                        }
                    },
                    testTag = "wallpaper_skn_button"
                )
                SettingSubGroupLabel(stringResource(R.string.settings_wallpaper_animated_title))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedWallpaperPresetThumb(
                        label = "PULSE",
                        preset = Sl8WallpaperPreset.ANIM_PULSE_GRID,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.ANIM_PULSE_GRID,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.ANIM_PULSE_GRID) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_anim_pulse_grid")
                    )
                    AnimatedWallpaperPresetThumb(
                        label = "MATRIX",
                        preset = Sl8WallpaperPreset.ANIM_DATA_MATRIX,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.ANIM_DATA_MATRIX,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.ANIM_DATA_MATRIX) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_anim_data_matrix")
                    )
                    AnimatedWallpaperPresetThumb(
                        label = "RADAR",
                        preset = Sl8WallpaperPreset.ANIM_ORBITAL_RADAR,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.ANIM_ORBITAL_RADAR,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.ANIM_ORBITAL_RADAR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_anim_orbital_radar")
                    )
                    AnimatedWallpaperPresetThumb(
                        label = "WAVE",
                        preset = Sl8WallpaperPreset.ANIM_NEURAL_WAVE,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.ANIM_NEURAL_WAVE,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.ANIM_NEURAL_WAVE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_anim_neural_wave")
                    )
                }

                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)

                SettingSubGroupLabel(stringResource(R.string.settings_wallpaper_title))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperPresetThumb(
                        label = "HORIZON",
                        drawableRes = R.drawable.img_sl8_backdrop_1794664369862,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.OBSIDIAN_HORIZON,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.OBSIDIAN_HORIZON) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_preset_horizon")
                    )
                    WallpaperPresetThumb(
                        label = "GRID",
                        drawableRes = R.drawable.sl8_wall_grid_1794786497496,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.CYBER_GRID,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.CYBER_GRID) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_preset_grid")
                    )
                    WallpaperPresetThumb(
                        label = "ORBITAL",
                        drawableRes = R.drawable.sl8_wall_orbital_1794786498097,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.ORBITAL_VOID,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.ORBITAL_VOID) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_preset_orbital")
                    )
                    WallpaperPresetThumb(
                        label = "MESH",
                        drawableRes = R.drawable.sl8_wall_monolith_1794786498633,
                        selected = preferences.wallpaperPreset == Sl8WallpaperPreset.MONOLITH_MESH,
                        onClick = { onWallpaperPresetChange(Sl8WallpaperPreset.MONOLITH_MESH) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallpaper_preset_monolith")
                    )
                }

                SheetActionRow(
                    icon = Icons.Outlined.AddPhotoAlternate,
                    label = stringResource(R.string.settings_wallpaper_pick_custom),
                    badgeText = if (preferences.wallpaperPreset == Sl8WallpaperPreset.CUSTOM) "ACTIVE" else null,
                    accent = if (preferences.wallpaperPreset == Sl8WallpaperPreset.CUSTOM) themeAccent else sl8Colors.onSurface,
                    onClick = onPickCustomWallpaper,
                    testTag = "wallpaper_pick_custom_button"
                )
            }

            // 03 // CHARGING ANIMATION
            Sl8CollapsibleSettingsSection(
                title = stringResource(R.string.home_section_charging),
                icon = Icons.Outlined.Bolt
            ) {
                SheetSwitchRow(
                    icon = Icons.Outlined.Bolt,
                    label = stringResource(R.string.settings_charging_anim_toggle),
                    checked = preferences.chargingAnimationEnabled,
                    onCheckedChange = onChargingAnimationEnabledChange,
                    testTag = "toggle_charging_anim_row"
                )

                if (preferences.chargingAnimationEnabled) {
                    SettingSubGroupLabel(stringResource(R.string.settings_charging_anim_style))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Sl8OptionPill(
                            label = "REACTOR",
                            selected = preferences.chargingAnimationStyle == ChargingAnimationStyle.CYBER_REACTOR,
                            onClick = { onChargingAnimationStyleChange(ChargingAnimationStyle.CYBER_REACTOR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_style_reactor_pill")
                        )
                        Sl8OptionPill(
                            label = "SURGE",
                            selected = preferences.chargingAnimationStyle == ChargingAnimationStyle.PLASMA_SURGE,
                            onClick = { onChargingAnimationStyleChange(ChargingAnimationStyle.PLASMA_SURGE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_style_surge_pill")
                        )
                        Sl8OptionPill(
                            label = "FLUX",
                            selected = preferences.chargingAnimationStyle == ChargingAnimationStyle.FLUX_GRID,
                            onClick = { onChargingAnimationStyleChange(ChargingAnimationStyle.FLUX_GRID) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_style_flux_pill")
                        )
                        Sl8OptionPill(
                            label = "MINIMAL",
                            selected = preferences.chargingAnimationStyle == ChargingAnimationStyle.MINIMAL_PULSE,
                            onClick = { onChargingAnimationStyleChange(ChargingAnimationStyle.MINIMAL_PULSE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_style_minimal_pill")
                        )
                    }
                    Text(
                        text = preferences.chargingAnimationStyle.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = sl8Colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)

                    SettingSubGroupLabel(stringResource(R.string.settings_charging_anim_duration))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Sl8OptionPill(
                            label = "3S",
                            selected = preferences.chargingAnimationDurationSec == 3,
                            onClick = { onChargingAnimationDurationChange(3) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_3_pill")
                        )
                        Sl8OptionPill(
                            label = "5S",
                            selected = preferences.chargingAnimationDurationSec == 5,
                            onClick = { onChargingAnimationDurationChange(5) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_5_pill")
                        )
                        Sl8OptionPill(
                            label = "10S",
                            selected = preferences.chargingAnimationDurationSec == 10,
                            onClick = { onChargingAnimationDurationChange(10) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_10_pill")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Sl8OptionPill(
                            label = "15S",
                            selected = preferences.chargingAnimationDurationSec == 15,
                            onClick = { onChargingAnimationDurationChange(15) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_15_pill")
                        )
                        Sl8OptionPill(
                            label = "30S",
                            selected = preferences.chargingAnimationDurationSec == 30,
                            onClick = { onChargingAnimationDurationChange(30) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_30_pill")
                        )
                        Sl8OptionPill(
                            label = "ALWAYS",
                            selected = preferences.chargingAnimationDurationSec == 0,
                            onClick = { onChargingAnimationDurationChange(0) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("charging_dur_0_pill")
                        )
                    }

                    SheetActionRow(
                        icon = Icons.Outlined.PlayArrow,
                        label = stringResource(R.string.settings_charging_anim_preview),
                        badgeText = "LIVE",
                        accent = themeAccent,
                        onClick = onPreviewChargingAnimation,
                        testTag = "charging_anim_preview_button"
                    )
                }
            }

            // 04 // ICONS & GRID MATRIX
            Sl8CollapsibleSettingsSection(
                title = stringResource(R.string.home_section_icons_grid),
                icon = Icons.Outlined.Widgets
            ) {
                SettingSubGroupLabel(stringResource(R.string.settings_icon_style))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = stringResource(R.string.settings_style_minimal),
                        selected = preferences.iconRenderMode == IconRenderMode.MINIMAL_INTERPRETED,
                        onClick = { onIconRenderModeChange(IconRenderMode.MINIMAL_INTERPRETED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_minimal_pill")
                    )
                    Sl8OptionPill(
                        label = stringResource(R.string.settings_style_mono_raw),
                        selected = preferences.iconRenderMode == IconRenderMode.ACTUAL_MONOCHROME,
                        onClick = { onIconRenderModeChange(IconRenderMode.ACTUAL_MONOCHROME) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_mono_raw_pill")
                    )
                    Sl8OptionPill(
                        label = stringResource(R.string.settings_style_default),
                        selected = preferences.iconRenderMode == IconRenderMode.DEFAULT_ORIGINAL,
                        onClick = { onIconRenderModeChange(IconRenderMode.DEFAULT_ORIGINAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_default_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_icon_tone))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = stringResource(R.string.settings_tone_silver),
                        selected = preferences.iconTone == IconToneMode.SILVER,
                        onClick = { onIconToneChange(IconToneMode.SILVER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tone_silver_pill")
                    )
                    Sl8OptionPill(
                        label = stringResource(R.string.settings_tone_cyan),
                        selected = preferences.iconTone == IconToneMode.CYAN,
                        onClick = { onIconToneChange(IconToneMode.CYAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tone_cyan_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_grid_columns))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(3, 4, 5).forEach { cols ->
                        Sl8OptionPill(
                            label = "$cols COL",
                            selected = preferences.gridColumns == cols,
                            onClick = { onGridColumnsChange(cols) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("grid_col_${cols}_pill")
                        )
                    }
                }

                SettingSubGroupLabel(stringResource(R.string.settings_glow_pulse))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(240L to "FAST", 320L to "SYNC", 460L to "DEEP").forEach { (ms, title) ->
                        Sl8OptionPill(
                            label = title,
                            selected = preferences.glowDurationMs == ms,
                            onClick = { onGlowDurationChange(ms) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("glow_${ms}_pill")
                        )
                    }
                }
            }

            // 04 // WIDGETS, FOLDERS & SYSTEM
            Sl8CollapsibleSettingsSection(
                title = stringResource(R.string.home_section_workspace),
                icon = Icons.Outlined.Home
            ) {
                SheetActionRow(
                    icon = Icons.Outlined.CreateNewFolder,
                    label = stringResource(R.string.settings_create_folder),
                    badgeText = preferences.homeFolders.size.takeIf { it > 0 }?.toString(),
                    accent = themeAccent,
                    onClick = onCreateFolder,
                    testTag = "create_folder_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Widgets,
                    label = stringResource(R.string.settings_add_widget),
                    badgeText = preferences.homeWidgets.size.takeIf { it > 0 }?.toString(),
                    accent = themeAccent,
                    onClick = onOpenWidgetPicker,
                    testTag = "add_widget_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Tune,
                    label = stringResource(R.string.settings_manage_mappings),
                    badgeText = preferences.iconOverrides.size.takeIf { it > 0 }?.toString(),
                    accent = sl8Colors.onSurface,
                    onClick = onOpenMappings,
                    testTag = "open_mappings_row"
                )
                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)
                SheetActionRow(
                    icon = Icons.Outlined.Keyboard,
                    label = stringResource(R.string.settings_open_keyboard_settings),
                    badgeText = "SEPARATE",
                    accent = themeAccent,
                    onClick = onOpenKeyboardSettings,
                    testTag = "open_keyboard_settings_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Home,
                    label = stringResource(R.string.settings_set_default),
                    badgeText = if (isDefaultLauncher) "ACTIVE" else null,
                    accent = if (isDefaultLauncher) themeAccent else sl8Colors.onSurface,
                    onClick = onSetDefaultLauncher,
                    testTag = "set_default_launcher_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.RestartAlt,
                    label = stringResource(R.string.settings_reset_layout),
                    accent = sl8Colors.onSurfaceVariant,
                    onClick = onResetLayout,
                    testTag = "reset_layout_row"
                )
            }
        }
    }
}

@Composable
private fun ClockLivePreviewBox(preferences: LauncherPreferences) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val now = remember { Date() }
    val timePattern = if (preferences.clockUse24Hour) "HH:mm" else "hh:mm"
    val formatted = remember(preferences.clockUse24Hour) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    }
    val parts = formatted.split(":")
    val hour = parts.getOrNull(0) ?: "12"
    val minute = parts.getOrNull(1) ?: "00"
    val amPm = if (preferences.clockUse24Hour) "" else SimpleDateFormat("a", Locale.US).format(now).uppercase(Locale.US)
    val dateText = remember {
        SimpleDateFormat("EEE • MMM dd", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
    }
    val (digitColor, colonColor) = when (preferences.clockToneMode) {
        ClockToneMode.SILVER -> sl8Colors.secondary to themeAccent
        ClockToneMode.CYAN -> themeAccent to sl8Colors.onSurface
        ClockToneMode.PURE -> sl8Colors.onSurface to sl8Colors.onSurfaceVariant
    }
    val previewSize = when (preferences.clockScaleMode) {
        ClockScaleMode.COMPACT -> 28.sp
        ClockScaleMode.STANDARD -> 36.sp
        ClockScaleMode.HERO -> 44.sp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(sl8Colors.background.copy(alpha = 0.88f), RectangleShape)
            .border(0.85.dp, themeAccent.copy(alpha = 0.50f), RectangleShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("clock_preview_box"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = digitColor)) { append(hour) }
                        withStyle(SpanStyle(color = colonColor)) { append(":") }
                        withStyle(SpanStyle(color = digitColor)) { append(minute) }
                    },
                    fontFamily = clockFontFamily(preferences.clockFontStyle),
                    fontSize = previewSize,
                    lineHeight = previewSize * 1.05f,
                    letterSpacing = 2.sp
                )
                if (amPm.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = amPm,
                        style = MaterialTheme.typography.labelSmall,
                        color = colonColor,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
            if (preferences.clockShowDate) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = sl8Colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        if (preferences.clockShowSecondsBar) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(sl8Colors.outline.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(2.dp)
                        .background(colonColor)
                )
            }
        }
    }
}


@Composable
private fun Sl8CollapsibleSettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(sl8Colors.surfaceVariant)
                .clickable { expanded = !expanded }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = themeAccent)
            Text(title, modifier = Modifier.weight(1f), color = sl8Colors.onSurface)
            Text(if (expanded) "−" else "+", color = themeAccent)
        }
        if (expanded) {
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
        }
    }
}
