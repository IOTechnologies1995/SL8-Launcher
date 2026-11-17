package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppIconOverride
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.GlyphCategory
import com.example.model.IconOverrideType
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.model.LauncherPreferences
import com.example.model.ReassignRequest
import com.example.model.Sl8WallpaperPreset
import com.example.model.SlotLocation
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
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
fun AppContextSheet(
    app: InstalledApp,
    slotLocation: SlotLocation?,
    iconRenderMode: IconRenderMode,
    iconOverride: AppIconOverride?,
    isPinnedHome: Boolean,
    isPinnedDock: Boolean,
    onLaunchNow: () -> Unit,
    onReassignSlot: () -> Unit,
    onOverrideIcon: () -> Unit,
    onToggleHome: () -> Unit,
    onToggleDock: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onDismiss: () -> Unit,
    onAddToFolder: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = BrushedSilver,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianElevated)
                        .border(0.75.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SingleColorGlyph(
                        app = app,
                        tint = ElectricCyan,
                        iconRenderMode = iconRenderMode,
                        iconOverride = iconOverride,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrushedSilver
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = HairlineSilver, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(10.dp))

            SheetActionRow(
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                label = stringResource(R.string.action_launch_now),
                accent = ElectricCyan,
                onClick = onLaunchNow,
                testTag = "context_launch"
            )
            if (slotLocation == SlotLocation.HOME || slotLocation == SlotLocation.DOCK) {
                SheetActionRow(
                    icon = Icons.Outlined.SwapHoriz,
                    label = stringResource(R.string.action_reassign_slot),
                    onClick = onReassignSlot,
                    testTag = "context_reassign_slot"
                )
            }
            SheetActionRow(
                icon = Icons.Outlined.AutoAwesome,
                label = stringResource(R.string.action_override_icon),
                onClick = onOverrideIcon,
                testTag = "context_override_icon"
            )
            SheetActionRow(
                icon = if (isPinnedHome) Icons.Outlined.BookmarkRemove else Icons.Outlined.BookmarkAdd,
                label = stringResource(
                    if (isPinnedHome) R.string.action_unpin_home else R.string.action_pin_home
                ),
                onClick = onToggleHome,
                testTag = "context_toggle_home"
            )
            SheetActionRow(
                icon = Icons.Outlined.PushPin,
                label = stringResource(
                    if (isPinnedDock) R.string.action_unpin_dock else R.string.action_pin_dock
                ),
                onClick = onToggleDock,
                testTag = "context_toggle_dock"
            )
            SheetActionRow(
                icon = Icons.Outlined.CreateNewFolder,
                label = stringResource(R.string.action_add_to_folder),
                accent = ElectricCyan,
                onClick = onAddToFolder,
                testTag = "context_add_to_folder"
            )
            SheetActionRow(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.action_app_info),
                onClick = onOpenAppInfo,
                testTag = "context_app_info"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sl8ControlSheet(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    isImeEnabled: Boolean,
    isImeDefault: Boolean,
    isLockWallpaperActive: Boolean = false,
    onIconToneChange: (IconToneMode) -> Unit,
    onIconRenderModeChange: (IconRenderMode) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onGlowDurationChange: (Long) -> Unit,
    onOpenMappings: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onSetupSystemKeyboard: () -> Unit,
    onSetLockscreenWallpaper: () -> Unit = {},
    onOpenSystemSecuritySettings: () -> Unit = {},
    onKeyboardSoundChange: (Boolean) -> Unit = {},
    onKeyboardHapticChange: (Boolean) -> Unit = {},
    onKeyboardHeightModeChange: (KeyboardHeightMode) -> Unit = {},
    onKeyboardAccentModeChange: (KeyboardAccentMode) -> Unit = {},
    onKeyboardFrostModeChange: (KeyboardFrostMode) -> Unit = {},
    onKeyboardFontStyleChange: (KeyboardFontStyle) -> Unit = {},
    onKeyboardHapticLevelChange: (KeyboardHapticLevel) -> Unit = {},
    onKeyboardShowNumberRowChange: (Boolean) -> Unit = {},
    onKeyboardSuggestionsEnabledChange: (Boolean) -> Unit = {},
    onLockscreenEnabledChange: (Boolean) -> Unit = {},
    onClockFontStyleChange: (ClockFontStyle) -> Unit = {},
    onClockToneModeChange: (ClockToneMode) -> Unit = {},
    onClockScaleModeChange: (ClockScaleMode) -> Unit = {},
    onClockUse24HourChange: (Boolean) -> Unit = {},
    onClockShowDateChange: (Boolean) -> Unit = {},
    onClockShowSecondsBarChange: (Boolean) -> Unit = {},
    onKeyboardSwipeEnabledChange: (Boolean) -> Unit = {},
    onWallpaperPresetChange: (Sl8WallpaperPreset) -> Unit = {},
    onPickCustomWallpaper: () -> Unit = {},
    onWeatherEnabledChange: (Boolean) -> Unit = {},
    onWeatherUseFahrenheitChange: (Boolean) -> Unit = {},
    onSyncWeatherGps: () -> Unit = {},
    onSyncWeatherCity: (String) -> Unit = {},
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit,
    onKeyboardSoundProfileChange: (KeyboardSoundProfile) -> Unit = {},
    onKeyboardKeyShapeChange: (KeyboardKeyShape) -> Unit = {},
    onKeyboardLayoutModeChange: (KeyboardLayoutMode) -> Unit = {},
    onCreateFolder: () -> Unit = {},
    onOpenWidgetPicker: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = BrushedSilver,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Organized Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.settings_subtitle_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianElevated)
                            .border(0.75.dp, HairlineSilver, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_settings),
                            tint = BrushedSilver,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 01 // HOME CLOCK HUD
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_clock),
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
                        label = "PURE",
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

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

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

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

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
                        accent = ElectricCyan,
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
                                    color = TitaniumSilver.copy(alpha = 0.65f)
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = BrushedSilver),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = HairlineSilver,
                                cursorColor = ElectricCyan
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
            }

            // 02 // MATRIX & ICONS
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_appearance),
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

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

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
                    accent = if (preferences.wallpaperPreset == Sl8WallpaperPreset.CUSTOM) ElectricCyan else BrushedSilver,
                    onClick = onPickCustomWallpaper,
                    testTag = "wallpaper_pick_custom_button"
                )

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

                SheetActionRow(
                    icon = Icons.Outlined.CreateNewFolder,
                    label = stringResource(R.string.settings_create_folder),
                    badgeText = preferences.homeFolders.size.takeIf { it > 0 }?.toString(),
                    accent = ElectricCyan,
                    onClick = onCreateFolder,
                    testTag = "create_folder_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Widgets,
                    label = stringResource(R.string.settings_add_widget),
                    badgeText = preferences.homeWidgets.size.takeIf { it > 0 }?.toString(),
                    accent = ElectricCyan,
                    onClick = onOpenWidgetPicker,
                    testTag = "add_widget_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Tune,
                    label = stringResource(R.string.settings_manage_mappings),
                    badgeText = preferences.iconOverrides.size.takeIf { it > 0 }?.toString(),
                    accent = BrushedSilver,
                    onClick = onOpenMappings,
                    testTag = "open_mappings_row"
                )
            }

            // 03 // KEYBOARD & FEEDBACK
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_keyboard),
                icon = Icons.Outlined.Keyboard
            ) {
                KeyboardLivePreviewBox(preferences = preferences)

                val imeLabel = when {
                    isImeDefault -> stringResource(R.string.settings_system_keyboard)
                    isImeEnabled -> stringResource(R.string.settings_select_ime)
                    else -> stringResource(R.string.settings_enable_ime)
                }
                SheetActionRow(
                    icon = Icons.Outlined.Keyboard,
                    label = imeLabel,
                    badgeText = if (isImeDefault) "ACTIVE" else if (isImeEnabled) "SELECT" else "SETUP",
                    accent = if (isImeDefault) ElectricCyan else BrushedSilver,
                    onClick = onSetupSystemKeyboard,
                    testTag = "setup_system_keyboard_row"
                )

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_height))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = "S",
                        selected = preferences.keyboardHeightMode == KeyboardHeightMode.COMPACT,
                        onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.COMPACT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_height_compact_pill")
                    )
                    Sl8OptionPill(
                        label = "M",
                        selected = preferences.keyboardHeightMode == KeyboardHeightMode.STANDARD,
                        onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.STANDARD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_height_standard_pill")
                    )
                    Sl8OptionPill(
                        label = "L",
                        selected = preferences.keyboardHeightMode == KeyboardHeightMode.TALL,
                        onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.TALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_height_tall_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_accent))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = "CYAN",
                        selected = preferences.keyboardAccentMode == KeyboardAccentMode.CYAN,
                        onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.CYAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_accent_cyan_pill")
                    )
                    Sl8OptionPill(
                        label = "SILVER",
                        selected = preferences.keyboardAccentMode == KeyboardAccentMode.SILVER,
                        onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.SILVER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_accent_silver_pill")
                    )
                    Sl8OptionPill(
                        label = "ICE",
                        selected = preferences.keyboardAccentMode == KeyboardAccentMode.ICE,
                        onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.ICE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_accent_ice_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_frost))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = "SHEER",
                        selected = preferences.keyboardFrostMode == KeyboardFrostMode.SHEER,
                        onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.SHEER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_frost_sheer_pill")
                    )
                    Sl8OptionPill(
                        label = "FROST",
                        selected = preferences.keyboardFrostMode == KeyboardFrostMode.FROSTED,
                        onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.FROSTED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_frost_frosted_pill")
                    )
                    Sl8OptionPill(
                        label = "DARK",
                        selected = preferences.keyboardFrostMode == KeyboardFrostMode.SOLID,
                        onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.SOLID) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_frost_solid_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_font))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "MONO",
                        selected = preferences.keyboardFontStyle == KeyboardFontStyle.JETBRAINS_MONO,
                        onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.JETBRAINS_MONO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_font_mono_pill")
                    )
                    Sl8OptionPill(
                        label = "JURA",
                        selected = preferences.keyboardFontStyle == KeyboardFontStyle.JURA,
                        onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.JURA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_font_jura_pill")
                    )
                    Sl8OptionPill(
                        label = "SPACE",
                        selected = preferences.keyboardFontStyle == KeyboardFontStyle.SPACE_GROTESK,
                        onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.SPACE_GROTESK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_font_space_pill")
                    )
                    Sl8OptionPill(
                        label = "EXO 2",
                        selected = preferences.keyboardFontStyle == KeyboardFontStyle.EXO2,
                        onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.EXO2) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_font_exo2_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_haptic_level))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Sl8OptionPill(
                        label = "SOFT",
                        selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.SOFT,
                        onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.SOFT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_haptic_soft_pill")
                    )
                    Sl8OptionPill(
                        label = "CRISP",
                        selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.CRISP,
                        onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.CRISP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_haptic_crisp_pill")
                    )
                    Sl8OptionPill(
                        label = "SURGE",
                        selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.SURGE,
                        onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.SURGE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_haptic_surge_pill")
                    )
                }

                val previewContext = LocalContext.current
                val soundEngine = remember(previewContext) { Sl8CrystalSoundEngine.getInstance(previewContext) }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_sound_profile))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "CRYSTAL",
                        selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.CRYSTAL,
                        onClick = {
                            soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.CRYSTAL)
                            onKeyboardSoundProfileChange(KeyboardSoundProfile.CRYSTAL)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_sound_crystal_pill")
                    )
                    Sl8OptionPill(
                        label = "MECH",
                        selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.MECH,
                        onClick = {
                            soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.MECH)
                            onKeyboardSoundProfileChange(KeyboardSoundProfile.MECH)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_sound_mech_pill")
                    )
                    Sl8OptionPill(
                        label = "QUANTUM",
                        selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.QUANTUM,
                        onClick = {
                            soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.QUANTUM)
                            onKeyboardSoundProfileChange(KeyboardSoundProfile.QUANTUM)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_sound_quantum_pill")
                    )
                    Sl8OptionPill(
                        label = "TICK",
                        selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.SOFT_TICK,
                        onClick = {
                            soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.SOFT_TICK)
                            onKeyboardSoundProfileChange(KeyboardSoundProfile.SOFT_TICK)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_sound_tick_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_key_shape))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "SHARP",
                        selected = preferences.keyboardKeyShape == KeyboardKeyShape.SHARP,
                        onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.SHARP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_shape_sharp_pill")
                    )
                    Sl8OptionPill(
                        label = "BEVEL",
                        selected = preferences.keyboardKeyShape == KeyboardKeyShape.CHAMFER,
                        onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.CHAMFER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_shape_chamfer_pill")
                    )
                    Sl8OptionPill(
                        label = "ROUND",
                        selected = preferences.keyboardKeyShape == KeyboardKeyShape.ROUNDED,
                        onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.ROUNDED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_shape_rounded_pill")
                    )
                    Sl8OptionPill(
                        label = "LINE",
                        selected = preferences.keyboardKeyShape == KeyboardKeyShape.UNDERLINE,
                        onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.UNDERLINE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_shape_underline_pill")
                    )
                }

                SettingSubGroupLabel(stringResource(R.string.settings_keyboard_layout))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Sl8OptionPill(
                        label = "QWERTY",
                        selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.QWERTY,
                        onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.QWERTY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_layout_qwerty_pill")
                    )
                    Sl8OptionPill(
                        label = "COLEMAK",
                        selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.COLEMAK,
                        onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.COLEMAK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_layout_colemak_pill")
                    )
                    Sl8OptionPill(
                        label = "DVORAK",
                        selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.DVORAK,
                        onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.DVORAK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_layout_dvorak_pill")
                    )
                    Sl8OptionPill(
                        label = "AZERTY",
                        selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.AZERTY,
                        onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.AZERTY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kb_layout_azerty_pill")
                    )
                }

                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)

                SheetSwitchRow(
                    label = stringResource(R.string.settings_keyboard_number_row),
                    checked = preferences.keyboardShowNumberRow,
                    onCheckedChange = onKeyboardShowNumberRowChange,
                    testTag = "toggle_keyboard_number_row"
                )
                SheetSwitchRow(
                    label = stringResource(R.string.settings_keyboard_suggestions),
                    checked = preferences.keyboardSuggestionsEnabled,
                    onCheckedChange = onKeyboardSuggestionsEnabledChange,
                    testTag = "toggle_keyboard_suggestions_row"
                )
                SheetSwitchRow(
                    label = stringResource(R.string.settings_keyboard_swipe),
                    checked = preferences.keyboardSwipeEnabled,
                    onCheckedChange = onKeyboardSwipeEnabledChange,
                    testTag = "toggle_keyboard_swipe_row"
                )
                SheetSwitchRow(
                    icon = if (preferences.keyboardSoundEnabled) {
                        Icons.AutoMirrored.Outlined.VolumeUp
                    } else {
                        Icons.AutoMirrored.Outlined.VolumeOff
                    },
                    label = stringResource(R.string.settings_keyboard_sound),
                    checked = preferences.keyboardSoundEnabled,
                    onCheckedChange = onKeyboardSoundChange,
                    testTag = "toggle_keyboard_sound_row"
                )
                SheetSwitchRow(
                    icon = Icons.Outlined.Vibration,
                    label = stringResource(R.string.settings_keyboard_haptic),
                    checked = preferences.keyboardHapticEnabled,
                    onCheckedChange = onKeyboardHapticChange,
                    testTag = "toggle_keyboard_haptic_row"
                )
            }

            // 04 // LOCKSCREEN & SYSTEM
            SettingsSectionCard(
                title = stringResource(R.string.settings_section_system),
                icon = Icons.Outlined.Security
            ) {
                SheetActionRow(
                    icon = Icons.Outlined.Wallpaper,
                    label = stringResource(R.string.settings_set_lockscreen_wallpaper),
                    badgeText = if (isLockWallpaperActive) "ACTIVE" else null,
                    accent = if (isLockWallpaperActive) ElectricCyan else BrushedSilver,
                    onClick = onSetLockscreenWallpaper,
                    testTag = "set_lockscreen_wallpaper_row"
                )
                SheetSwitchRow(
                    icon = Icons.Outlined.Lock,
                    label = stringResource(R.string.settings_lockscreen_overlay),
                    checked = preferences.lockscreenEnabled,
                    onCheckedChange = onLockscreenEnabledChange,
                    testTag = "toggle_lockscreen_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Security,
                    label = stringResource(R.string.settings_system_security_lock),
                    onClick = onOpenSystemSecuritySettings,
                    testTag = "system_security_settings_row"
                )
                SheetActionRow(
                    icon = Icons.Outlined.Home,
                    label = stringResource(R.string.settings_set_default),
                    badgeText = if (isDefaultLauncher) "ACTIVE" else null,
                    accent = if (isDefaultLauncher) ElectricCyan else BrushedSilver,
                    onClick = onSetDefaultLauncher,
                    testTag = "set_default_launcher_row"
                )
                HorizontalDivider(color = HairlineSilver.copy(alpha = 0.6f), thickness = 0.75.dp)
                SheetActionRow(
                    icon = Icons.Outlined.RestartAlt,
                    label = stringResource(R.string.settings_reset_layout),
                    accent = TitaniumSilver,
                    onClick = onResetLayout,
                    testTag = "reset_layout_row"
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ObsidianElevated.copy(alpha = 0.62f))
            .border(0.75.dp, HairlineSilver, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan
            )
        }
        content()
    }
}

@Composable
private fun SettingSubGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TitaniumSilver
    )
}

@Composable
private fun ClockLivePreviewBox(preferences: LauncherPreferences) {
    val now = remember { Date() }
    val pattern = if (preferences.clockUse24Hour) "HH:mm" else "hh:mm"
    val timeText = remember(preferences.clockUse24Hour) {
        SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    }
    val parts = timeText.split(":")
    val amPm = if (preferences.clockUse24Hour) "" else {
        SimpleDateFormat("a", Locale.US).format(now).uppercase(Locale.US)
    }
    val dateText = remember {
        SimpleDateFormat("EEE • MMM dd", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
    }
    val fontFamily = remember(preferences.clockFontStyle) {
        clockFontFamily(preferences.clockFontStyle)
    }
    val (digitColor, colonColor) = when (preferences.clockToneMode) {
        ClockToneMode.SILVER -> BrushedSilver to ElectricCyan
        ClockToneMode.CYAN -> ElectricCyan to BrushedSilver
        ClockToneMode.PURE -> Color.White to TitaniumSilver
    }
    val previewSize = when (preferences.clockScaleMode) {
        ClockScaleMode.COMPACT -> 28.sp
        ClockScaleMode.STANDARD -> 36.sp
        ClockScaleMode.HERO -> 44.sp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.85f))
            .border(0.75.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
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
                        withStyle(SpanStyle(color = digitColor)) { append(parts.getOrElse(0) { "12" }) }
                        withStyle(SpanStyle(color = colonColor)) { append(":") }
                        withStyle(SpanStyle(color = digitColor)) { append(parts.getOrElse(1) { "00" }) }
                    },
                    fontFamily = fontFamily,
                    fontSize = previewSize,
                    letterSpacing = 2.sp
                )
                if (amPm.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = amPm,
                        style = MaterialTheme.typography.labelSmall,
                        color = colonColor,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
            if (preferences.clockShowDate) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        if (preferences.clockShowSecondsBar) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(HairlineSilver)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(2.dp)
                        .background(colonColor)
                )
            }
        }
    }
}

@Composable
private fun KeyboardLivePreviewBox(preferences: LauncherPreferences) {
    val palette = remember(
        preferences.keyboardAccentMode,
        preferences.keyboardFrostMode,
        preferences.keyboardFontStyle
    ) {
        resolveKeyboardPalette(
            accentMode = preferences.keyboardAccentMode,
            frostMode = preferences.keyboardFrostMode,
            fontStyle = preferences.keyboardFontStyle
        )
    }
    val previewKeyHeight = when (preferences.keyboardHeightMode) {
        KeyboardHeightMode.COMPACT -> 28.dp
        KeyboardHeightMode.STANDARD -> 34.dp
        KeyboardHeightMode.TALL -> 40.dp
    }
    val previewKeyShape = remember(preferences.keyboardKeyShape) {
        resolveKeyboardKeyShape(preferences.keyboardKeyShape)
    }
    val isUnderline = preferences.keyboardKeyShape == KeyboardKeyShape.UNDERLINE
    val previewKeys = remember(preferences.keyboardLayoutMode) {
        keyboardLetterRows(preferences.keyboardLayoutMode).first.take(4)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RectangleShape)
            .background(palette.panelBrush)
            .background(palette.frostSheenBrush)
            .border(0.85.dp, palette.accentColor.copy(alpha = 0.6f), RectangleShape)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("keyboard_preview_box"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (preferences.keyboardSuggestionsEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("sl8", "system", "node").forEachIndexed { idx, word ->
                    val borderCol = if (idx == 0) palette.accentColor.copy(alpha = 0.7f) else palette.keyBorder
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(previewKeyShape)
                            .background(if (idx == 0) palette.submitBg else palette.actionKeyBg)
                            .then(
                                if (isUnderline) {
                                    Modifier.drawBehind {
                                        drawLine(
                                            color = borderCol,
                                            start = Offset(2.dp.toPx(), size.height - 1.dp.toPx()),
                                            end = Offset(size.width - 2.dp.toPx(), size.height - 1.dp.toPx()),
                                            strokeWidth = 1.2.dp.toPx()
                                        )
                                    }
                                } else {
                                    Modifier.border(0.75.dp, borderCol, previewKeyShape)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = word,
                            fontFamily = palette.fontFamily,
                            fontSize = 10.sp,
                            color = if (idx == 0) palette.accentColor else BrushedSilver
                        )
                    }
                }
            }
        }

        if (preferences.keyboardShowNumberRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("1", "2", "3", "4", "5", "6").forEach { d ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(previewKeyShape)
                            .background(palette.actionKeyBg)
                            .then(
                                if (isUnderline) {
                                    Modifier.drawBehind {
                                        drawLine(
                                            color = palette.keyBorder,
                                            start = Offset(2.dp.toPx(), size.height - 1.dp.toPx()),
                                            end = Offset(size.width - 2.dp.toPx(), size.height - 1.dp.toPx()),
                                            strokeWidth = 1.2.dp.toPx()
                                        )
                                    }
                                } else {
                                    Modifier.border(0.75.dp, palette.keyBorder, previewKeyShape)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = d,
                            fontFamily = palette.fontFamily,
                            fontSize = 11.sp,
                            color = BrushedSilver
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            previewKeys.forEach { k ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(previewKeyHeight)
                        .clip(previewKeyShape)
                        .background(palette.keyBg)
                        .then(
                            if (isUnderline) {
                                Modifier.drawBehind {
                                    drawLine(
                                        color = palette.keyBorder,
                                        start = Offset(2.dp.toPx(), size.height - 1.dp.toPx()),
                                        end = Offset(size.width - 2.dp.toPx(), size.height - 1.dp.toPx()),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                }
                            } else {
                                Modifier.border(0.75.dp, palette.keyBorder, previewKeyShape)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = k,
                        fontFamily = palette.fontFamily,
                        fontSize = 13.sp,
                        color = BrushedSilver
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1.7f)
                    .height(previewKeyHeight)
                    .clip(previewKeyShape)
                    .background(palette.submitBg)
                    .then(
                        if (isUnderline) {
                            Modifier.drawBehind {
                                drawLine(
                                    color = palette.accentColor,
                                    start = Offset(2.dp.toPx(), size.height - 1.dp.toPx()),
                                    end = Offset(size.width - 2.dp.toPx(), size.height - 1.dp.toPx()),
                                    strokeWidth = 1.5.dp.toPx()
                                )
                            }
                        } else {
                            Modifier.border(0.95.dp, palette.accentColor, previewKeyShape)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RUN",
                    fontFamily = palette.fontFamily,
                    fontSize = 11.sp,
                    color = palette.accentColor
                )
            }
        }
    }
}

@Composable
private fun SheetSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) ElectricCyan else TitaniumSilver,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (checked) BrushedSilver else TitaniumSilver,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = ElectricCyan,
                checkedBorderColor = ElectricCyan,
                uncheckedThumbColor = TitaniumSilver,
                uncheckedTrackColor = ObsidianSurface,
                uncheckedBorderColor = HairlineSilver
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MappingsManagerSheet(
    homeApps: List<InstalledApp>,
    dockApps: List<InstalledApp>,
    iconRenderMode: IconRenderMode,
    iconOverrides: Map<String, AppIconOverride>,
    onReassignApp: (InstalledApp, SlotLocation) -> Unit,
    onOverrideIcon: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = BrushedSilver,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.mappings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.mappings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TitaniumSilver
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = HairlineSilver, thickness = 0.75.dp)

            LazyColumn(
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = dockApps.map { it to SlotLocation.DOCK } + homeApps.map { it to SlotLocation.HOME },
                    key = { (app, loc) -> "${loc.name}:${app.uniqueKey}" }
                ) { (app, location) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianElevated)
                            .border(0.75.dp, HairlineSilver, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurface)
                                .border(0.75.dp, HairlineSilver, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            SingleColorGlyph(
                                app = app,
                                tint = ElectricCyan,
                                iconRenderMode = iconRenderMode,
                                iconOverride = iconOverrides[app.uniqueKey],
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${location.name} • ${app.label}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrushedSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TitaniumSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Sl8MiniActionButton(
                            label = "APP",
                            onClick = { onReassignApp(app, location) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Sl8MiniActionButton(
                            label = "ICON",
                            onClick = { onOverrideIcon(app) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetAppPickerSheet(
    request: ReassignRequest,
    allApps: List<InstalledApp>,
    preferences: LauncherPreferences = LauncherPreferences(),
    onSelectApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filter by remember { mutableStateOf("") }
    var keyboardVisible by remember { mutableStateOf(false) }

    val filtered = remember(allApps, filter) {
        val q = filter.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = BrushedSilver,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text(
                    text = stringResource(R.string.reassign_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Replacing ${request.location.name} slot: ${request.currentApp.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TitaniumSilver
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianElevated)
                        .border(
                            width = if (keyboardVisible) 1.dp else 0.75.dp,
                            color = if (keyboardVisible) ElectricCyan else HairlineSilver,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { keyboardVisible = true }
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = filter.ifEmpty { stringResource(R.string.drawer_search_placeholder) },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (filter.isEmpty()) TitaniumSilver.copy(alpha = 0.6f) else BrushedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (filter.isNotEmpty()) {
                        IconButton(
                            onClick = { filter = "" },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = TitaniumSilver,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { keyboardVisible = !keyboardVisible },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Keyboard,
                            contentDescription = stringResource(R.string.cd_keyboard_toggle),
                            tint = if (keyboardVisible) ElectricCyan else TitaniumSilver,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filtered,
                        key = { it.uniqueKey }
                    ) { candidate ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianElevated)
                                .border(
                                    width = if (candidate.uniqueKey == request.currentApp.uniqueKey) 1.dp else 0.75.dp,
                                    color = if (candidate.uniqueKey == request.currentApp.uniqueKey) ElectricCyan else HairlineSilver,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectApp(candidate) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (candidate.originalBitmap != null) {
                                Image(
                                    bitmap = candidate.originalBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = categoryVector(candidate.glyphCategory) ?: Icons.Outlined.Widgets,
                                    contentDescription = null,
                                    tint = BrushedSilver,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = candidate.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrushedSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = candidate.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TitaniumSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = keyboardVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Sl8BuiltInKeyboard(
                    onKeyPress = { ch -> if (filter.length < 32) filter += ch },
                    onBackspace = { if (filter.isNotEmpty()) filter = filter.dropLast(1) },
                    onBackspaceWord = {
                        if (filter.isNotEmpty()) {
                            val del = Sl8WordSuggester.computeWordDeleteCount(filter)
                            filter = filter.dropLast(del)
                        }
                    },
                    swipeEnabled = preferences.keyboardSwipeEnabled,
                    extraVocabulary = remember(allApps) { allApps.map { it.label } },
                    onSwipeWord = { topWord, _ ->
                        val spacer = if (filter.isNotEmpty() && !filter.last().isWhitespace()) " " else ""
                        filter = (filter + spacer + topWord).take(32)
                    },
                    onClear = { filter = "" },
                    onSubmit = {
                        filtered.firstOrNull()?.let { onSelectApp(it) }
                    },
                    onHide = { keyboardVisible = false },
                    matchCount = filtered.size,
                    submitEnabled = filtered.isNotEmpty(),
                    soundEnabled = preferences.keyboardSoundEnabled,
                    hapticEnabled = preferences.keyboardHapticEnabled,
                    hapticLevel = preferences.keyboardHapticLevel,
                    heightMode = preferences.keyboardHeightMode,
                    accentMode = preferences.keyboardAccentMode,
                    frostMode = preferences.keyboardFrostMode,
                    fontStyle = preferences.keyboardFontStyle,
                    showNumberRow = preferences.keyboardShowNumberRow,
                    suggestionsEnabled = preferences.keyboardSuggestionsEnabled,
                    soundProfile = preferences.keyboardSoundProfile,
                    keyShape = preferences.keyboardKeyShape,
                    layoutMode = preferences.keyboardLayoutMode
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconOverridePickerSheet(
    app: InstalledApp,
    currentOverride: AppIconOverride?,
    onSelectOverride: (AppIconOverride) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glyphOptions = remember {
        GlyphCategory.entries.filter { it != GlyphCategory.CUSTOM_EXTRACTED }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = BrushedSilver,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.icon_override_title),
                style = MaterialTheme.typography.headlineSmall,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${app.label} (${app.packageName})",
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "AUTO",
                    selected = currentOverride == null || currentOverride.type == IconOverrideType.AUTO,
                    onClick = { onSelectOverride(AppIconOverride(IconOverrideType.AUTO)) },
                    modifier = Modifier.weight(1f)
                )
                Sl8OptionPill(
                    label = "MONO APP",
                    selected = currentOverride?.type == IconOverrideType.ACTUAL_MONOCHROME,
                    onClick = { onSelectOverride(AppIconOverride(IconOverrideType.ACTUAL_MONOCHROME)) },
                    modifier = Modifier.weight(1f)
                )
                Sl8OptionPill(
                    label = "DEFAULT",
                    selected = currentOverride?.type == IconOverrideType.DEFAULT_ORIGINAL,
                    onClick = { onSelectOverride(AppIconOverride(IconOverrideType.DEFAULT_ORIGINAL)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = HairlineSilver, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(glyphOptions) { cat ->
                    val isSelected = currentOverride?.type == IconOverrideType.GLYPH &&
                        currentOverride.glyphCategory == cat
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .height(58.dp)
                            .clip(shape)
                            .background(if (isSelected) CyanSubtle else ObsidianElevated)
                            .border(
                                width = if (isSelected) 1.2.dp else 0.75.dp,
                                color = if (isSelected) ElectricCyan else HairlineSilver,
                                shape = shape
                            )
                            .clickable {
                                onSelectOverride(
                                    AppIconOverride(
                                        type = IconOverrideType.GLYPH,
                                        glyphCategory = cat
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryVector(cat) ?: Icons.Outlined.Widgets,
                            contentDescription = cat.name,
                            tint = if (isSelected) ElectricCyan else BrushedSilver,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Sl8MiniActionButton(
    label: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(shape)
            .background(CyanSubtle)
            .border(0.75.dp, ElectricCyan.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan
        )
    }
}

@Composable
private fun Sl8OptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) CyanSubtle else ObsidianElevated)
            .border(
                width = if (selected) 1.2.dp else 0.75.dp,
                color = if (selected) ElectricCyan else HairlineSilver,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ElectricCyan else BrushedSilver
        )
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    accent: Color = BrushedSilver,
    badgeText: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = accent,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyanSubtle)
                    .border(0.75.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
        }
    }
}

@Composable
private fun WallpaperPresetThumb(
    label: String,
    drawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(78.dp)
            .clip(shape)
            .background(ObsidianVoid)
            .border(
                width = if (selected) 1.5.dp else 0.75.dp,
                color = if (selected) ElectricCyan else HairlineSilver,
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(ObsidianVoid.copy(alpha = 0.72f))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.5.sp,
                color = if (selected) ElectricCyan else BrushedSilver,
                maxLines = 1
            )
        }
    }
}
