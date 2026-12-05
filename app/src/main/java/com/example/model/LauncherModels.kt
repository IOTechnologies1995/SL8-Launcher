package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class IconToneMode {
    SILVER,
    CYAN
}

enum class IconRenderMode {
    MINIMAL_INTERPRETED,
    ACTUAL_MONOCHROME,
    DEFAULT_ORIGINAL
}

enum class ClockFontStyle {
    JURA,
    EXO2,
    SPACE_GROTESK,
    JETBRAINS_MONO,
    SYSTEM_SANS,
    CLASSIC_SERIF,
    SYSTEM_MONO
}

enum class ClockToneMode {
    SILVER,
    CYAN,
    PURE
}

enum class ClockScaleMode {
    COMPACT,
    STANDARD,
    HERO
}

enum class KeyboardHeightMode {
    COMPACT,
    STANDARD,
    TALL
}

enum class KeyboardAccentMode {
    CYAN,
    SILVER,
    ICE
}

enum class KeyboardFrostMode {
    SHEER,
    FROSTED,
    SOLID
}

enum class KeyboardFontStyle {
    JETBRAINS_MONO,
    JURA,
    SPACE_GROTESK,
    EXO2
}

enum class KeyboardHapticLevel {
    SOFT,
    CRISP,
    SURGE
}

enum class KeyboardSoundProfile {
    CRYSTAL,
    MECH,
    QUANTUM,
    SOFT_TICK
}

enum class KeyboardKeyShape {
    SHARP,
    CHAMFER,
    ROUNDED,
    UNDERLINE
}

enum class KeyboardLayoutMode(
    val shortLabel: String,
    val regionTag: String
) {
    QWERTY("US QWERTY", "EN-US"),
    QWERTY_UK("UK QWERTY", "EN-GB"),
    AZERTY("FR AZERTY", "FR-FR"),
    QWERTZ_DE("DE QWERTZ", "DE-DE"),
    QWERTY_ES("ES QWERTY", "ES-ES"),
    COLEMAK("COLEMAK", "ERGO"),
    DVORAK("DVORAK", "ERGO")
}

enum class KeyboardKeyPressBehavior(
    val shortLabel: String,
    val description: String
) {
    POPUP_MAGNIFY("Key Preview", "Enlarged floating keycap above pressed key"),
    GLOW_HIGHLIGHT("Cyber Glow", "Instant electric accent highlight on key"),
    HIGH_CONTRAST("Invert Flash", "Crisp high-contrast white/black flash"),
    SUBTLE("Minimal", "Understated cyber border pulse on press")
}

enum class KeyboardEnterKeyMode(
    val shortLabel: String
) {
    SMART_AUTO("Smart Auto"),
    ALWAYS_NEWLINE("Always New Line")
}

enum class BatteryWidgetStyle(
    val shortLabel: String
) {
    GAUGE_BAR("Gauge Bar"),
    CYBER_CELL("Cyber Cell"),
    COMPACT_TEXT("Minimal %")
}

enum class ChargingAnimationStyle(
    val shortLabel: String,
    val description: String
) {
    CYBER_REACTOR("Reactor", "Rotating dual cyber arcs & energy core"),
    PLASMA_SURGE("Surge", "Rising plasma energy columns & charge level"),
    FLUX_GRID("Flux Grid", "Radiating cyber shockwave horizon matrix"),
    MINIMAL_PULSE("Minimal", "Sharp architectural charge blade readout")
}

enum class Sl8WallpaperPreset {
    OBSIDIAN_HORIZON,
    CYBER_GRID,
    ORBITAL_VOID,
    MONOLITH_MESH,
    ANIM_PULSE_GRID,
    ANIM_DATA_MATRIX,
    ANIM_ORBITAL_RADAR,
    ANIM_NEURAL_WAVE,
    CUSTOM,
    SYSTEM;

    val isAnimated: Boolean
        get() = when (this) {
            ANIM_PULSE_GRID,
            ANIM_DATA_MATRIX,
            ANIM_ORBITAL_RADAR,
            ANIM_NEURAL_WAVE -> true
            else -> false
        }
}

data class Sl8AppFolder(
    val id: String,
    val name: String,
    val appKeys: List<String>
)

data class Sl8WidgetEntry(
    val appWidgetId: Int,
    val providerComponent: String,
    val label: String,
    val heightDp: Int = 180
)

enum class GlyphCategory {
    PHONE,
    MESSAGES,
    BROWSER,
    CAMERA,
    SETTINGS,
    CLOCK,
    CALENDAR,
    CALCULATOR,
    CONTACTS,
    GALLERY,
    MEDIA,
    MAPS,
    MAIL,
    FILES,
    STORE,
    NOTES,
    TERMINAL,
    WEATHER,
    CUSTOM_EXTRACTED
}

enum class IconOverrideType {
    AUTO,
    GLYPH,
    ACTUAL_MONOCHROME,
    DEFAULT_ORIGINAL
}

data class AppIconOverride(
    val type: IconOverrideType = IconOverrideType.AUTO,
    val glyphCategory: GlyphCategory? = null
)

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val glyphCategory: GlyphCategory,
    val monochromeBitmap: ImageBitmap?,
    val originalBitmap: ImageBitmap?
) {
    val uniqueKey: String
        get() = "$packageName/$activityName"
}

data class DeviceTelemetry(
    val carrierName: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isPluggedIn: Boolean = false,
    val powerSourceLabel: String = "BATTERY",
    val isWifiConnected: Boolean = false,
    val wifiLabel: String = "WIFI",
    val isCellularConnected: Boolean = false,
    val cellularSignalLevel: Int = 0, // 0..4 bars, -1 when no SIM/unavailable
    val isSimReady: Boolean = false,
    val isAudioPlaying: Boolean = false,
    val audioStreamLabel: String = "MEDIA"
)

data class LauncherPreferences(
    val iconTone: IconToneMode = IconToneMode.SILVER,
    val iconRenderMode: IconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
    val gridColumns: Int = 4,
    val glowDurationMs: Long = 280L,
    val keyboardSoundEnabled: Boolean = true,
    val keyboardHapticEnabled: Boolean = true,
    val keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.STANDARD,
    val keyboardAccentMode: KeyboardAccentMode = KeyboardAccentMode.CYAN,
    val keyboardFrostMode: KeyboardFrostMode = KeyboardFrostMode.SHEER,
    val keyboardFontStyle: KeyboardFontStyle = KeyboardFontStyle.JETBRAINS_MONO,
    val keyboardHapticLevel: KeyboardHapticLevel = KeyboardHapticLevel.CRISP,
    val keyboardSoundProfile: KeyboardSoundProfile = KeyboardSoundProfile.CRYSTAL,
    val keyboardKeyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    val keyboardLayoutMode: KeyboardLayoutMode = KeyboardLayoutMode.QWERTY,
    val keyboardKeyPressBehavior: KeyboardKeyPressBehavior = KeyboardKeyPressBehavior.POPUP_MAGNIFY,
    val keyboardEnterKeyMode: KeyboardEnterKeyMode = KeyboardEnterKeyMode.SMART_AUTO,
    val keyboardPrecisionTyping: Boolean = true,
    val keyboardCustomDictionary: Set<String> = emptySet(),
    val keyboardShowNumberRow: Boolean = false,
    val keyboardSuggestionsEnabled: Boolean = true,
    val keyboardSpellCheckEnabled: Boolean = true,
    val keyboardSwipeEnabled: Boolean = true,
    val wallpaperPreset: Sl8WallpaperPreset = Sl8WallpaperPreset.OBSIDIAN_HORIZON,
    val customWallpaperPath: String? = null,
    val weatherEnabled: Boolean = true,
    val weatherUseFahrenheit: Boolean = true,
    val weatherCityName: String = "",
    val weatherLatitude: Double? = null,
    val weatherLongitude: Double? = null,
    val weatherTempC: Double? = null,
    val weatherCode: Int? = null,
    val weatherIsDay: Boolean = true,
    val weatherLastUpdatedMs: Long = 0L,
    val batteryWidgetEnabled: Boolean = true,
    val batteryWidgetStyle: BatteryWidgetStyle = BatteryWidgetStyle.GAUGE_BAR,
    val batteryWidgetShowStatus: Boolean = true,
    val chargingAnimationEnabled: Boolean = true,
    val chargingAnimationStyle: ChargingAnimationStyle = ChargingAnimationStyle.CYBER_REACTOR,
    val chargingAnimationDurationSec: Int = 5, // 0 = Always while plugged in
    val clockFontStyle: ClockFontStyle = ClockFontStyle.JURA,
    val clockToneMode: ClockToneMode = ClockToneMode.SILVER,
    val clockScaleMode: ClockScaleMode = ClockScaleMode.STANDARD,
    val clockUse24Hour: Boolean = true,
    val clockShowDate: Boolean = true,
    val clockShowSecondsBar: Boolean = true,
    val pinnedHomeKeys: List<String>? = null,
    val dockKeys: List<String>? = null,
    val iconOverrides: Map<String, AppIconOverride> = emptyMap(),
    val homeFolders: List<Sl8AppFolder> = emptyList(),
    val homeWidgets: List<Sl8WidgetEntry> = emptyList()
)

sealed interface LauncherUiState {
    data object Loading : LauncherUiState

    data class Ready(
        val allApps: List<InstalledApp>,
        val homeApps: List<InstalledApp>,
        val dockApps: List<InstalledApp>,
        val filteredDrawerApps: List<InstalledApp>,
        val searchQuery: String,
        val telemetry: DeviceTelemetry,
        val preferences: LauncherPreferences,
        val glowingSlotKey: String?,
        val isDrawerOpen: Boolean,
        val isKeyboardOpen: Boolean,
        val isSettingsOpen: Boolean,
        val isKeyboardSettingsOpen: Boolean = false,
        val isMappingsOpen: Boolean,
        val showDefaultLauncherDialog: Boolean,
        val contextMenuApp: InstalledApp?,
        val contextMenuSlotTarget: SlotLocation?,
        val reassignTargetSlot: ReassignRequest?,
        val iconOverrideTargetApp: InstalledApp?,
        val isDefaultLauncher: Boolean,
        val isImeEnabled: Boolean,
        val isImeDefault: Boolean,
        val searchCursorIndex: Int = searchQuery.length,
        val isVoiceListening: Boolean = false,
        val isWeatherLoading: Boolean = false,
        val openFolderId: String? = null,
        val folderAssignTargetApp: InstalledApp? = null,
        val folderAddAppTargetId: String? = null,
        val isWidgetPickerOpen: Boolean = false,
        val showChargingAnimation: Boolean = false
    ) : LauncherUiState
}

enum class SlotLocation {
    HOME,
    DOCK,
    DRAWER
}

data class ReassignRequest(
    val currentApp: InstalledApp,
    val location: SlotLocation
)
