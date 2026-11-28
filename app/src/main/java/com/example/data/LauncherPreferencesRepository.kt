package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppIconOverride
import com.example.model.BatteryWidgetStyle
import com.example.model.ChargingAnimationStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.GlyphCategory
import com.example.model.IconOverrideType
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardEnterKeyMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.KeyboardKeyPressBehavior
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.model.LauncherPreferences
import com.example.model.Sl8AppFolder
import com.example.model.Sl8WallpaperPreset
import com.example.model.Sl8WidgetEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sl8DataStore: DataStore<Preferences> by preferencesDataStore(name = "sl8_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val ICON_TONE = stringPreferencesKey("icon_tone")
        val ICON_RENDER_MODE = stringPreferencesKey("icon_render_mode")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GLOW_DURATION_MS = longPreferencesKey("glow_duration_ms")
        val KEYBOARD_SOUND_ENABLED = booleanPreferencesKey("keyboard_sound_enabled")
        val KEYBOARD_HAPTIC_ENABLED = booleanPreferencesKey("keyboard_haptic_enabled")
        val KEYBOARD_HEIGHT_MODE = stringPreferencesKey("keyboard_height_mode")
        val KEYBOARD_ACCENT_MODE = stringPreferencesKey("keyboard_accent_mode")
        val KEYBOARD_FROST_MODE = stringPreferencesKey("keyboard_frost_mode")
        val KEYBOARD_FONT_STYLE = stringPreferencesKey("keyboard_font_style")
        val KEYBOARD_HAPTIC_LEVEL = stringPreferencesKey("keyboard_haptic_level")
        val KEYBOARD_SOUND_PROFILE = stringPreferencesKey("keyboard_sound_profile")
        val KEYBOARD_KEY_SHAPE = stringPreferencesKey("keyboard_key_shape")
        val KEYBOARD_LAYOUT_MODE = stringPreferencesKey("keyboard_layout_mode")
        val KEYBOARD_KEY_PRESS_BEHAVIOR = stringPreferencesKey("keyboard_key_press_behavior")
        val KEYBOARD_ENTER_KEY_MODE = stringPreferencesKey("keyboard_enter_key_mode")
        val KEYBOARD_PRECISION_TYPING = booleanPreferencesKey("keyboard_precision_typing")
        val KEYBOARD_CUSTOM_DICTIONARY = stringPreferencesKey("keyboard_custom_dictionary")
        val KEYBOARD_SHOW_NUMBER_ROW = booleanPreferencesKey("keyboard_show_number_row")
        val KEYBOARD_SUGGESTIONS_ENABLED = booleanPreferencesKey("keyboard_suggestions_enabled")
        val KEYBOARD_SPELLCHECK_ENABLED = booleanPreferencesKey("keyboard_spellcheck_enabled")
        val KEYBOARD_SWIPE_ENABLED = booleanPreferencesKey("keyboard_swipe_enabled")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val WEATHER_USE_FAHRENHEIT = booleanPreferencesKey("weather_use_fahrenheit")
        val WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val WEATHER_TEMP_C = doublePreferencesKey("weather_temp_c")
        val WEATHER_CODE = intPreferencesKey("weather_code")
        val WEATHER_IS_DAY = booleanPreferencesKey("weather_is_day")
        val WEATHER_UPDATED_MS = longPreferencesKey("weather_updated_ms")
        val BATTERY_WIDGET_ENABLED = booleanPreferencesKey("battery_widget_enabled")
        val BATTERY_WIDGET_STYLE = stringPreferencesKey("battery_widget_style")
        val BATTERY_WIDGET_SHOW_STATUS = booleanPreferencesKey("battery_widget_show_status")
        val CHARGING_ANIMATION_ENABLED = booleanPreferencesKey("charging_animation_enabled")
        val CHARGING_ANIMATION_STYLE = stringPreferencesKey("charging_animation_style")
        val CHARGING_ANIMATION_DURATION_SEC = intPreferencesKey("charging_animation_duration_sec")
        val CLOCK_FONT_STYLE = stringPreferencesKey("clock_font_style")
        val CLOCK_TONE_MODE = stringPreferencesKey("clock_tone_mode")
        val CLOCK_SCALE_MODE = stringPreferencesKey("clock_scale_mode")
        val CLOCK_USE_24_HOUR = booleanPreferencesKey("clock_use_24_hour")
        val CLOCK_SHOW_DATE = booleanPreferencesKey("clock_show_date")
        val CLOCK_SHOW_SECONDS_BAR = booleanPreferencesKey("clock_show_seconds_bar")
        val PINNED_HOME_KEYS = stringPreferencesKey("pinned_home_keys")
        val DOCK_KEYS = stringPreferencesKey("dock_keys")
        val ICON_OVERRIDES = stringPreferencesKey("icon_overrides")
        val HOME_FOLDERS = stringPreferencesKey("home_folders")
        val HOME_WIDGETS = stringPreferencesKey("home_widgets")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.sl8DataStore.data.map { prefs ->
        val tone = runCatching {
            IconToneMode.valueOf(prefs[Keys.ICON_TONE] ?: IconToneMode.SILVER.name)
        }.getOrDefault(IconToneMode.SILVER)

        val renderMode = runCatching {
            IconRenderMode.valueOf(
                prefs[Keys.ICON_RENDER_MODE] ?: IconRenderMode.MINIMAL_INTERPRETED.name
            )
        }.getOrDefault(IconRenderMode.MINIMAL_INTERPRETED)

        val columns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 5)
        val glowMs = (prefs[Keys.GLOW_DURATION_MS] ?: 280L).coerceIn(180L, 600L)
        val keyboardSoundEnabled = prefs[Keys.KEYBOARD_SOUND_ENABLED] ?: true
        val keyboardHapticEnabled = prefs[Keys.KEYBOARD_HAPTIC_ENABLED] ?: true
        val keyboardHeightMode = runCatching {
            KeyboardHeightMode.valueOf(
                prefs[Keys.KEYBOARD_HEIGHT_MODE] ?: KeyboardHeightMode.STANDARD.name
            )
        }.getOrDefault(KeyboardHeightMode.STANDARD)
        val keyboardAccentMode = runCatching {
            KeyboardAccentMode.valueOf(
                prefs[Keys.KEYBOARD_ACCENT_MODE] ?: KeyboardAccentMode.CYAN.name
            )
        }.getOrDefault(KeyboardAccentMode.CYAN)
        val keyboardFrostMode = runCatching {
            KeyboardFrostMode.valueOf(
                prefs[Keys.KEYBOARD_FROST_MODE] ?: KeyboardFrostMode.SHEER.name
            )
        }.getOrDefault(KeyboardFrostMode.SHEER)
        val keyboardFontStyle = runCatching {
            KeyboardFontStyle.valueOf(
                prefs[Keys.KEYBOARD_FONT_STYLE] ?: KeyboardFontStyle.JETBRAINS_MONO.name
            )
        }.getOrDefault(KeyboardFontStyle.JETBRAINS_MONO)
        val keyboardHapticLevel = runCatching {
            KeyboardHapticLevel.valueOf(
                prefs[Keys.KEYBOARD_HAPTIC_LEVEL] ?: KeyboardHapticLevel.CRISP.name
            )
        }.getOrDefault(KeyboardHapticLevel.CRISP)
        val keyboardSoundProfile = runCatching {
            KeyboardSoundProfile.valueOf(
                prefs[Keys.KEYBOARD_SOUND_PROFILE] ?: KeyboardSoundProfile.CRYSTAL.name
            )
        }.getOrDefault(KeyboardSoundProfile.CRYSTAL)
        val keyboardKeyShape = runCatching {
            KeyboardKeyShape.valueOf(
                prefs[Keys.KEYBOARD_KEY_SHAPE] ?: KeyboardKeyShape.SHARP.name
            )
        }.getOrDefault(KeyboardKeyShape.SHARP)
        val keyboardLayoutMode = runCatching {
            KeyboardLayoutMode.valueOf(
                prefs[Keys.KEYBOARD_LAYOUT_MODE] ?: KeyboardLayoutMode.QWERTY.name
            )
        }.getOrDefault(KeyboardLayoutMode.QWERTY)
        val keyboardKeyPressBehavior = runCatching {
            KeyboardKeyPressBehavior.valueOf(
                prefs[Keys.KEYBOARD_KEY_PRESS_BEHAVIOR] ?: KeyboardKeyPressBehavior.POPUP_MAGNIFY.name
            )
        }.getOrDefault(KeyboardKeyPressBehavior.POPUP_MAGNIFY)
        val keyboardEnterKeyMode = runCatching {
            KeyboardEnterKeyMode.valueOf(
                prefs[Keys.KEYBOARD_ENTER_KEY_MODE] ?: KeyboardEnterKeyMode.SMART_AUTO.name
            )
        }.getOrDefault(KeyboardEnterKeyMode.SMART_AUTO)
        val keyboardPrecisionTyping = prefs[Keys.KEYBOARD_PRECISION_TYPING] ?: true
        val keyboardCustomDictionary = decodeCustomDictionary(prefs[Keys.KEYBOARD_CUSTOM_DICTIONARY].orEmpty())
        val keyboardShowNumberRow = prefs[Keys.KEYBOARD_SHOW_NUMBER_ROW] ?: false
        val keyboardSuggestionsEnabled = prefs[Keys.KEYBOARD_SUGGESTIONS_ENABLED] ?: true
        val keyboardSpellCheckEnabled = prefs[Keys.KEYBOARD_SPELLCHECK_ENABLED] ?: true
        val keyboardSwipeEnabled = prefs[Keys.KEYBOARD_SWIPE_ENABLED] ?: true
        val wallpaperPreset = runCatching {
            Sl8WallpaperPreset.valueOf(
                prefs[Keys.WALLPAPER_PRESET] ?: Sl8WallpaperPreset.OBSIDIAN_HORIZON.name
            )
        }.getOrDefault(Sl8WallpaperPreset.OBSIDIAN_HORIZON)
        val customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeIf { it.isNotBlank() }
        val weatherEnabled = prefs[Keys.WEATHER_ENABLED] ?: true
        val weatherUseFahrenheit = prefs[Keys.WEATHER_USE_FAHRENHEIT] ?: true
        val weatherCityName = prefs[Keys.WEATHER_CITY_NAME].orEmpty()
        val weatherLat = prefs[Keys.WEATHER_LAT]
        val weatherLon = prefs[Keys.WEATHER_LON]
        val weatherTempC = prefs[Keys.WEATHER_TEMP_C]
        val weatherCode = prefs[Keys.WEATHER_CODE]
        val weatherIsDay = prefs[Keys.WEATHER_IS_DAY] ?: true
        val weatherUpdatedMs = prefs[Keys.WEATHER_UPDATED_MS] ?: 0L
        val batteryWidgetEnabled = prefs[Keys.BATTERY_WIDGET_ENABLED] ?: true
        val batteryWidgetStyle = runCatching {
            BatteryWidgetStyle.valueOf(
                prefs[Keys.BATTERY_WIDGET_STYLE] ?: BatteryWidgetStyle.GAUGE_BAR.name
            )
        }.getOrDefault(BatteryWidgetStyle.GAUGE_BAR)
        val batteryWidgetShowStatus = prefs[Keys.BATTERY_WIDGET_SHOW_STATUS] ?: true
        val chargingAnimationEnabled = prefs[Keys.CHARGING_ANIMATION_ENABLED] ?: true
        val chargingAnimationStyle = runCatching {
            ChargingAnimationStyle.valueOf(
                prefs[Keys.CHARGING_ANIMATION_STYLE] ?: ChargingAnimationStyle.CYBER_REACTOR.name
            )
        }.getOrDefault(ChargingAnimationStyle.CYBER_REACTOR)
        val chargingAnimationDurationSec = (prefs[Keys.CHARGING_ANIMATION_DURATION_SEC] ?: 5).coerceIn(0, 60)

        val clockFontStyle = runCatching {
            ClockFontStyle.valueOf(prefs[Keys.CLOCK_FONT_STYLE] ?: ClockFontStyle.JURA.name)
        }.getOrDefault(ClockFontStyle.JURA)
        val clockToneMode = runCatching {
            ClockToneMode.valueOf(prefs[Keys.CLOCK_TONE_MODE] ?: ClockToneMode.SILVER.name)
        }.getOrDefault(ClockToneMode.SILVER)
        val clockScaleMode = runCatching {
            ClockScaleMode.valueOf(prefs[Keys.CLOCK_SCALE_MODE] ?: ClockScaleMode.STANDARD.name)
        }.getOrDefault(ClockScaleMode.STANDARD)
        val clockUse24Hour = prefs[Keys.CLOCK_USE_24_HOUR] ?: true
        val clockShowDate = prefs[Keys.CLOCK_SHOW_DATE] ?: true
        val clockShowSecondsBar = prefs[Keys.CLOCK_SHOW_SECONDS_BAR] ?: true

        val homeKeys = prefs[Keys.PINNED_HOME_KEYS]?.let { raw ->
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
        }
        val dockKeys = prefs[Keys.DOCK_KEYS]?.let { raw ->
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
        }

        val overrides = decodeOverrides(prefs[Keys.ICON_OVERRIDES].orEmpty())
        val homeFolders = decodeFolders(prefs[Keys.HOME_FOLDERS].orEmpty())
        val homeWidgets = decodeWidgets(prefs[Keys.HOME_WIDGETS].orEmpty())

        LauncherPreferences(
            iconTone = tone,
            iconRenderMode = renderMode,
            gridColumns = columns,
            glowDurationMs = glowMs,
            keyboardSoundEnabled = keyboardSoundEnabled,
            keyboardHapticEnabled = keyboardHapticEnabled,
            keyboardHeightMode = keyboardHeightMode,
            keyboardAccentMode = keyboardAccentMode,
            keyboardFrostMode = keyboardFrostMode,
            keyboardFontStyle = keyboardFontStyle,
            keyboardHapticLevel = keyboardHapticLevel,
            keyboardSoundProfile = keyboardSoundProfile,
            keyboardKeyShape = keyboardKeyShape,
            keyboardLayoutMode = keyboardLayoutMode,
            keyboardKeyPressBehavior = keyboardKeyPressBehavior,
            keyboardEnterKeyMode = keyboardEnterKeyMode,
            keyboardPrecisionTyping = keyboardPrecisionTyping,
            keyboardCustomDictionary = keyboardCustomDictionary,
            keyboardShowNumberRow = keyboardShowNumberRow,
            keyboardSuggestionsEnabled = keyboardSuggestionsEnabled,
            keyboardSpellCheckEnabled = keyboardSpellCheckEnabled,
            keyboardSwipeEnabled = keyboardSwipeEnabled,
            wallpaperPreset = wallpaperPreset,
            customWallpaperPath = customWallpaperPath,
            weatherEnabled = weatherEnabled,
            weatherUseFahrenheit = weatherUseFahrenheit,
            weatherCityName = weatherCityName,
            weatherLatitude = weatherLat,
            weatherLongitude = weatherLon,
            weatherTempC = weatherTempC,
            weatherCode = weatherCode,
            weatherIsDay = weatherIsDay,
            weatherLastUpdatedMs = weatherUpdatedMs,
            batteryWidgetEnabled = batteryWidgetEnabled,
            batteryWidgetStyle = batteryWidgetStyle,
            batteryWidgetShowStatus = batteryWidgetShowStatus,
            chargingAnimationEnabled = chargingAnimationEnabled,
            chargingAnimationStyle = chargingAnimationStyle,
            chargingAnimationDurationSec = chargingAnimationDurationSec,
            clockFontStyle = clockFontStyle,
            clockToneMode = clockToneMode,
            clockScaleMode = clockScaleMode,
            clockUse24Hour = clockUse24Hour,
            clockShowDate = clockShowDate,
            clockShowSecondsBar = clockShowSecondsBar,
            pinnedHomeKeys = homeKeys,
            dockKeys = dockKeys,
            iconOverrides = overrides,
            homeFolders = homeFolders,
            homeWidgets = homeWidgets
        )
    }

    suspend fun setIconTone(tone: IconToneMode) {
        context.sl8DataStore.edit { it[Keys.ICON_TONE] = tone.name }
    }

    suspend fun setIconRenderMode(mode: IconRenderMode) {
        context.sl8DataStore.edit { it[Keys.ICON_RENDER_MODE] = mode.name }
    }

    suspend fun setGridColumns(columns: Int) {
        context.sl8DataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(3, 5) }
    }

    suspend fun setGlowDuration(durationMs: Long) {
        context.sl8DataStore.edit { it[Keys.GLOW_DURATION_MS] = durationMs.coerceIn(180L, 600L) }
    }

    suspend fun setKeyboardSoundEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SOUND_ENABLED] = enabled }
    }

    suspend fun setKeyboardHapticEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_HAPTIC_ENABLED] = enabled }
    }

    suspend fun setKeyboardHeightMode(mode: KeyboardHeightMode) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_HEIGHT_MODE] = mode.name }
    }

    suspend fun setKeyboardAccentMode(mode: KeyboardAccentMode) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_ACCENT_MODE] = mode.name }
    }

    suspend fun setKeyboardFrostMode(mode: KeyboardFrostMode) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_FROST_MODE] = mode.name }
    }

    suspend fun setKeyboardFontStyle(style: KeyboardFontStyle) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_FONT_STYLE] = style.name }
    }

    suspend fun setKeyboardHapticLevel(level: KeyboardHapticLevel) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_HAPTIC_LEVEL] = level.name }
    }

    suspend fun setKeyboardSoundProfile(profile: KeyboardSoundProfile) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SOUND_PROFILE] = profile.name }
    }

    suspend fun setKeyboardKeyShape(shape: KeyboardKeyShape) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_KEY_SHAPE] = shape.name }
    }

    suspend fun setKeyboardLayoutMode(mode: KeyboardLayoutMode) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_LAYOUT_MODE] = mode.name }
    }

    suspend fun setKeyboardKeyPressBehavior(behavior: KeyboardKeyPressBehavior) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_KEY_PRESS_BEHAVIOR] = behavior.name }
    }

    suspend fun setKeyboardEnterKeyMode(mode: KeyboardEnterKeyMode) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_ENTER_KEY_MODE] = mode.name }
    }

    suspend fun setKeyboardPrecisionTyping(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_PRECISION_TYPING] = enabled }
    }

    suspend fun addCustomDictionaryWord(word: String) {
        val clean = word.trim()
        if (clean.length < 2) return
        context.sl8DataStore.edit { prefs ->
            val current = decodeCustomDictionary(prefs[Keys.KEYBOARD_CUSTOM_DICTIONARY].orEmpty()).toMutableSet()
            if (current.none { it.equals(clean, ignoreCase = true) }) {
                current.add(clean)
                prefs[Keys.KEYBOARD_CUSTOM_DICTIONARY] = encodeCustomDictionary(current)
            }
        }
    }

    suspend fun removeCustomDictionaryWord(word: String) {
        val clean = word.trim()
        context.sl8DataStore.edit { prefs ->
            val current = decodeCustomDictionary(prefs[Keys.KEYBOARD_CUSTOM_DICTIONARY].orEmpty())
                .filterNot { it.equals(clean, ignoreCase = true) }
                .toSet()
            prefs[Keys.KEYBOARD_CUSTOM_DICTIONARY] = encodeCustomDictionary(current)
        }
    }

    suspend fun clearCustomDictionary() {
        context.sl8DataStore.edit { it.remove(Keys.KEYBOARD_CUSTOM_DICTIONARY) }
    }

    suspend fun setKeyboardShowNumberRow(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setKeyboardSuggestionsEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setKeyboardSpellCheckEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SPELLCHECK_ENABLED] = enabled }
    }

    suspend fun setKeyboardSwipeEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.KEYBOARD_SWIPE_ENABLED] = enabled }
    }

    suspend fun setWallpaperPreset(preset: Sl8WallpaperPreset) {
        context.sl8DataStore.edit { it[Keys.WALLPAPER_PRESET] = preset.name }
    }

    suspend fun setCustomWallpaper(path: String) {
        context.sl8DataStore.edit {
            it[Keys.CUSTOM_WALLPAPER_PATH] = path
            it[Keys.WALLPAPER_PRESET] = Sl8WallpaperPreset.CUSTOM.name
        }
    }

    suspend fun setWeatherEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.WEATHER_ENABLED] = enabled }
    }

    suspend fun setWeatherUseFahrenheit(useFahrenheit: Boolean) {
        context.sl8DataStore.edit { it[Keys.WEATHER_USE_FAHRENHEIT] = useFahrenheit }
    }

    suspend fun setBatteryWidgetEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.BATTERY_WIDGET_ENABLED] = enabled }
    }

    suspend fun setBatteryWidgetStyle(style: BatteryWidgetStyle) {
        context.sl8DataStore.edit { it[Keys.BATTERY_WIDGET_STYLE] = style.name }
    }

    suspend fun setBatteryWidgetShowStatus(show: Boolean) {
        context.sl8DataStore.edit { it[Keys.BATTERY_WIDGET_SHOW_STATUS] = show }
    }

    suspend fun setChargingAnimationEnabled(enabled: Boolean) {
        context.sl8DataStore.edit { it[Keys.CHARGING_ANIMATION_ENABLED] = enabled }
    }

    suspend fun setChargingAnimationStyle(style: ChargingAnimationStyle) {
        context.sl8DataStore.edit { it[Keys.CHARGING_ANIMATION_STYLE] = style.name }
    }

    suspend fun setChargingAnimationDurationSec(durationSec: Int) {
        context.sl8DataStore.edit { it[Keys.CHARGING_ANIMATION_DURATION_SEC] = durationSec.coerceIn(0, 60) }
    }

    suspend fun updateWeatherData(
        cityName: String,
        lat: Double,
        lon: Double,
        tempC: Double,
        weatherCode: Int,
        isDay: Boolean,
        updatedAtMs: Long
    ) {
        context.sl8DataStore.edit {
            it[Keys.WEATHER_CITY_NAME] = cityName
            it[Keys.WEATHER_LAT] = lat
            it[Keys.WEATHER_LON] = lon
            it[Keys.WEATHER_TEMP_C] = tempC
            it[Keys.WEATHER_CODE] = weatherCode
            it[Keys.WEATHER_IS_DAY] = isDay
            it[Keys.WEATHER_UPDATED_MS] = updatedAtMs
        }
    }

    suspend fun setClockFontStyle(style: ClockFontStyle) {
        context.sl8DataStore.edit { it[Keys.CLOCK_FONT_STYLE] = style.name }
    }

    suspend fun setClockToneMode(tone: ClockToneMode) {
        context.sl8DataStore.edit { it[Keys.CLOCK_TONE_MODE] = tone.name }
    }

    suspend fun setClockScaleMode(scale: ClockScaleMode) {
        context.sl8DataStore.edit { it[Keys.CLOCK_SCALE_MODE] = scale.name }
    }

    suspend fun setClockUse24Hour(use24Hour: Boolean) {
        context.sl8DataStore.edit { it[Keys.CLOCK_USE_24_HOUR] = use24Hour }
    }

    suspend fun setClockShowDate(showDate: Boolean) {
        context.sl8DataStore.edit { it[Keys.CLOCK_SHOW_DATE] = showDate }
    }

    suspend fun setClockShowSecondsBar(showSecondsBar: Boolean) {
        context.sl8DataStore.edit { it[Keys.CLOCK_SHOW_SECONDS_BAR] = showSecondsBar }
    }

    suspend fun setPinnedHomeKeys(keys: List<String>) {
        context.sl8DataStore.edit { it[Keys.PINNED_HOME_KEYS] = keys.distinct().joinToString("|") }
    }

    suspend fun setDockKeys(keys: List<String>) {
        context.sl8DataStore.edit { it[Keys.DOCK_KEYS] = keys.distinct().take(4).joinToString("|") }
    }

    suspend fun setAppIconOverride(appKey: String, override: AppIconOverride) {
        context.sl8DataStore.edit { prefs ->
            val current = decodeOverrides(prefs[Keys.ICON_OVERRIDES].orEmpty()).toMutableMap()
            if (override.type == IconOverrideType.AUTO) {
                current.remove(appKey)
            } else {
                current[appKey] = override
            }
            prefs[Keys.ICON_OVERRIDES] = encodeOverrides(current)
        }
    }

    suspend fun setHomeFolders(folders: List<Sl8AppFolder>) {
        context.sl8DataStore.edit { it[Keys.HOME_FOLDERS] = encodeFolders(folders) }
    }

    suspend fun setHomeWidgets(widgets: List<Sl8WidgetEntry>) {
        context.sl8DataStore.edit { it[Keys.HOME_WIDGETS] = encodeWidgets(widgets) }
    }

    suspend fun resetCuratedLayout() {
        context.sl8DataStore.edit {
            it.remove(Keys.PINNED_HOME_KEYS)
            it.remove(Keys.DOCK_KEYS)
            it.remove(Keys.ICON_OVERRIDES)
            it.remove(Keys.HOME_FOLDERS)
        }
    }

    private fun decodeFolders(raw: String): List<Sl8AppFolder> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size < 2) return@mapNotNull null
            val id = Uri.decode(parts[0])
            val name = Uri.decode(parts[1])
            val keysRaw = parts.getOrNull(2).orEmpty()
            val appKeys = if (keysRaw.isBlank()) {
                emptyList()
            } else {
                keysRaw.split("~").filter { it.isNotBlank() }.map { Uri.decode(it) }.distinct()
            }
            if (id.isBlank()) null else Sl8AppFolder(id = id, name = name.ifBlank { "FOLDER" }, appKeys = appKeys)
        }
    }

    private fun encodeFolders(folders: List<Sl8AppFolder>): String {
        return folders.joinToString(";") { folder ->
            val idEnc = Uri.encode(folder.id)
            val nameEnc = Uri.encode(folder.name)
            val keysEnc = folder.appKeys.distinct().joinToString("~") { Uri.encode(it) }
            "$idEnc,$nameEnc,$keysEnc"
        }
    }

    private fun decodeWidgets(raw: String): List<Sl8WidgetEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0].toIntOrNull() ?: return@mapNotNull null
            val provider = Uri.decode(parts[1])
            val label = Uri.decode(parts[2])
            val heightDp = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(96, 360) ?: 180
            if (provider.isBlank()) null else Sl8WidgetEntry(id, provider, label, heightDp)
        }
    }

    private fun encodeWidgets(widgets: List<Sl8WidgetEntry>): String {
        return widgets.joinToString(";") { widget ->
            val provEnc = Uri.encode(widget.providerComponent)
            val labelEnc = Uri.encode(widget.label)
            "${widget.appWidgetId},$provEnc,$labelEnc,${widget.heightDp}"
        }
    }

    private fun decodeOverrides(raw: String): Map<String, AppIconOverride> {
        if (raw.isBlank()) return emptyMap()
        val result = mutableMapOf<String, AppIconOverride>()
        raw.split(";").forEach { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) {
                val appKey = parts[0]
                val valParts = parts[1].split(":")
                val type = runCatching { IconOverrideType.valueOf(valParts[0]) }.getOrNull()
                val glyph = valParts.getOrNull(1)?.takeIf { it.isNotBlank() }?.let {
                    runCatching { GlyphCategory.valueOf(it) }.getOrNull()
                }
                if (appKey.isNotBlank() && type != null) {
                    result[appKey] = AppIconOverride(type = type, glyphCategory = glyph)
                }
            }
        }
        return result
    }

    private fun encodeOverrides(map: Map<String, AppIconOverride>): String {
        return map.entries.joinToString(";") { (appKey, ov) ->
            val glyphStr = ov.glyphCategory?.name.orEmpty()
            "$appKey=${ov.type.name}:$glyphStr"
        }
    }

    private fun decodeCustomDictionary(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return raw.split("|")
            .map { Uri.decode(it).trim() }
            .filter { it.length >= 2 }
            .toCollection(LinkedHashSet())
    }

    private fun encodeCustomDictionary(words: Set<String>): String {
        return words
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinctBy { it.lowercase() }
            .joinToString("|") { Uri.encode(it) }
    }
}
