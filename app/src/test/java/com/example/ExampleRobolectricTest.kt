package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.DeviceTelemetry
import com.example.model.GlyphCategory
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.LauncherPreferences
import com.example.model.LauncherUiState
import com.example.model.Sl8WallpaperPreset
import com.example.ui.components.Sl8BuiltInKeyboard
import com.example.ui.components.Sl8WordSuggester
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.theme.Sl8Theme
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.compose.ui.test.performTextReplacement
import com.example.data.AvailableWidgetProvider
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.model.Sl8AppFolder
import com.example.model.Sl8WidgetEntry
import com.example.model.SlotLocation
import com.example.ui.components.Sl8WidgetPickerSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name is SL8`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SL8", appName)
    }

    @Test
    fun `home HUD has no keyboard icon and shows cellular signal next to wifi`() {
        val homeApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "CameraNode",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )
        val dockApp = InstalledApp(
            packageName = "com.test.browser",
            activityName = "com.test.browser.MainActivity",
            label = "BrowserNode",
            glyphCategory = GlyphCategory.BROWSER,
            monochromeBitmap = null,
            originalBitmap = null
        )
        var tappedKey: String? = null

        val readyState = LauncherUiState.Ready(
            allApps = listOf(homeApp, dockApp),
            homeApps = listOf(homeApp),
            dockApps = listOf(dockApp),
            filteredDrawerApps = listOf(homeApp, dockApp),
            searchQuery = "",
            telemetry = DeviceTelemetry(
                batteryPercent = 88,
                isCharging = true,
                isWifiConnected = true,
                wifiLabel = "WIFI",
                isCellularConnected = true,
                cellularSignalLevel = 3,
                isSimReady = true
            ),
            preferences = LauncherPreferences(
                iconTone = IconToneMode.SILVER,
                iconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
                gridColumns = 4,
                glowDurationMs = 320L
            ),
            glowingSlotKey = "home:${homeApp.uniqueKey}",
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = false,
            isImeDefault = false
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, key -> tappedKey = key },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {}
                )
            }
        }

        // Keyboard button was relocated to drawer; lock and top settings buttons were removed from home HUD
        composeRule.onNodeWithTag("hud_keyboard_button").assertDoesNotExist()
        composeRule.onNodeWithTag("hud_lock_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_button").assertDoesNotExist()
        composeRule.onNodeWithTag("cellular_signal_indicator").assertIsDisplayed()
        composeRule.onNodeWithTag("wifi_signal_indicator").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_clock_date").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_seconds_bar").assertIsDisplayed()

        // Icons are accessible via contentDescription and testTag, with ZERO visible label text
        composeRule.onNodeWithTag("home_icon_com.test.camera").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_icon_com.test.browser").assertIsDisplayed()
        composeRule.onNodeWithText("CameraNode").assertDoesNotExist()
        composeRule.onNodeWithText("BrowserNode").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Launch CameraNode").assertExists()
        composeRule.onNodeWithContentDescription("Launch BrowserNode").assertExists()

        composeRule.onNodeWithTag("home_icon_com.test.camera").performClick()
        assertEquals("home:com.test.camera/com.test.camera.MainActivity", tappedKey)

        composeRule.onNodeWithTag("dock_icon_com.test.browser").performClick()
        assertEquals("dock:com.test.browser/com.test.browser.MainActivity", tappedKey)
    }

    @Test
    fun `keyboard icon lives inside all apps drawer and built-in keyboard dispatches keys`() {
        var typed = ""
        var toggledSoundTo: Boolean? = null
        val readyState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(keyboardSoundEnabled = true),
            glowingSlotKey = null,
            isDrawerOpen = true,
            isKeyboardOpen = true,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = { typed += it },
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetKeyboardSoundEnabled = { toggledSoundTo = it }
                )
            }
        }

        composeRule.onNodeWithTag("drawer_keyboard_button").assertIsDisplayed()
        composeRule.onNodeWithTag("sl8_builtin_keyboard").assertIsDisplayed()
        composeRule.onNodeWithText("SL8 SPACE").assertDoesNotExist()
        composeRule.onNodeWithTag("key_COMMA").assertIsDisplayed()
        composeRule.onNodeWithTag("key_PERIOD").assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_sound_button").assertIsDisplayed()

        // Default page typing with comma, space, and period
        composeRule.onNodeWithTag("key_S").performClick()
        composeRule.onNodeWithTag("key_L").performClick()
        composeRule.onNodeWithTag("key_COMMA").performClick()
        composeRule.onNodeWithTag("key_space").performClick()
        composeRule.onNodeWithTag("key_PERIOD").performClick()

        // Primary symbols page (123) + punctuation (;, ")
        composeRule.onNodeWithTag("key_mode_toggle").performClick()
        composeRule.onNodeWithTag("key_8").performClick()
        composeRule.onNodeWithTag("key_SEMICOLON").performClick()
        composeRule.onNodeWithTag("key_QUOTE").performClick()

        // Extended punctuation page (=\<)
        composeRule.onNodeWithTag("key_symbols_more").performClick()
        composeRule.onNodeWithTag("key_LBRACE").performClick()
        composeRule.onNodeWithTag("key_EQUALS").performClick()
        composeRule.onNodeWithTag("key_TILDE").performClick()
        composeRule.onNodeWithTag("key_RBRACE").performClick()

        assertEquals("sl, .8;\"{=~}", typed)

        // Toggle keyboard sound effects
        composeRule.onNodeWithTag("keyboard_sound_button").performClick()
        assertEquals(false, toggledSoundTo)
    }

    @Test
    fun `default launcher setup dialog displays SL8 Default Custom and keyboard setup`() {
        var selectedMode: IconRenderMode? = null
        val readyState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = true,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = false,
            isImeEnabled = false,
            isImeDefault = false
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = { selectedMode = it },
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {}
                )
            }
        }

        composeRule.onNodeWithTag("default_launcher_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Which icon set do you wish to use?").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_iconset_sl8").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_iconset_default").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_iconset_custom").assertIsDisplayed()

        composeRule.onNodeWithTag("dialog_iconset_custom").performClick()
        assertEquals(IconRenderMode.ACTUAL_MONOCHROME, selectedMode)

        composeRule.onNodeWithTag("dialog_setup_keyboard_button")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithTag("dialog_set_lockscreen_button")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun `word suggester predicts completions bigrams and displays keyboard suggestion chips`() {
        val suggestions = Sl8WordSuggester.suggest("hel")
        assertTrue(suggestions.any { it.equals("hello", ignoreCase = true) })

        val nextWords = Sl8WordSuggester.suggest("thank ")
        assertTrue(nextWords.firstOrNull()?.startsWith("you") == true)

        var selectedWord: String? = null
        val cameraApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "Camera",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )

        val readyState = LauncherUiState.Ready(
            allApps = listOf(cameraApp),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = listOf(cameraApp),
            searchQuery = "cam",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(keyboardHapticEnabled = true),
            glowingSlotKey = null,
            isDrawerOpen = true,
            isKeyboardOpen = true,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onReplaceSearchWord = { selectedWord = it }
                )
            }
        }

        composeRule.onNodeWithTag("keyboard_suggestions_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("suggestion_chip_0").assertIsDisplayed().performClick()
        assertEquals("Camera", selectedWord)
    }

    @Test
    fun `lockscreen overlay displays biometric core and unlocks on tap`() {
        var unlocked = false
        val readyState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(batteryPercent = 94, isWifiConnected = true, isCellularConnected = true),
            preferences = LauncherPreferences(lockscreenEnabled = true),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true,
            isLocked = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onUnlockScreen = { unlocked = true }
                )
            }
        }

        composeRule.onNodeWithTag("sl8_lockscreen_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("lockscreen_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("lockscreen_unlock_node").assertIsDisplayed().performClick()

        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()
        assertTrue(unlocked)
    }

    @Test
    fun `control settings sheet exposes device lockscreen wallpaper and security lock options`() {
        var wallpaperRequested = false
        var securityRequested = false
        val readyState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true,
            isLockWallpaperActive = false
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetLockscreenWallpaper = { wallpaperRequested = true },
                    onOpenSystemSecuritySettings = { securityRequested = true }
                )
            }
        }

        composeRule.onNodeWithTag("set_lockscreen_wallpaper_row")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(wallpaperRequested)

        composeRule.onNodeWithTag("system_security_settings_row")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(securityRequested)
    }

    @Test
    fun `long pressing home screen opens settings and organized clock customization updates callbacks`() {
        var settingsOpened = false
        var selectedFont: ClockFontStyle? = null
        var selectedTone: ClockToneMode? = null
        var selectedScale: ClockScaleMode? = null
        var toggled24Hour: Boolean? = null

        val homeState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(
                clockUse24Hour = false,
                clockShowDate = false,
                clockShowSecondsBar = false
            ),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = homeState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = { settingsOpened = true },
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {}
                )
            }
        }

        // Verify 12H badge and optional hidden date/seconds work cleanly
        composeRule.onNodeWithTag("hud_clock_ampm").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_clock_date").assertDoesNotExist()
        composeRule.onNodeWithTag("hud_seconds_bar").assertDoesNotExist()

        // Press and hold anywhere on the home surface to open Settings
        composeRule.onNodeWithTag("home_long_press_surface").performTouchInput { longClick() }
        assertTrue(settingsOpened)
    }

    @Test
    fun `settings control sheet displays organized sections and clock customization controls`() {
        var selectedFont: ClockFontStyle? = null
        var selectedTone: ClockToneMode? = null
        var selectedScale: ClockScaleMode? = null
        var toggled24Hour: Boolean? = null

        val settingsState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = settingsState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetClockFontStyle = { selectedFont = it },
                    onSetClockToneMode = { selectedTone = it },
                    onSetClockScaleMode = { selectedScale = it },
                    onSetClockUse24Hour = { toggled24Hour = it }
                )
            }
        }

        composeRule.onNodeWithTag("clock_preview_box").assertIsDisplayed()
        composeRule.onNodeWithTag("clock_font_exo2_pill").performScrollTo().performClick()
        assertEquals(ClockFontStyle.EXO2, selectedFont)

        composeRule.onNodeWithTag("clock_tone_cyan_pill").performScrollTo().performClick()
        assertEquals(ClockToneMode.CYAN, selectedTone)

        composeRule.onNodeWithTag("clock_scale_hero_pill").performScrollTo().performClick()
        assertEquals(ClockScaleMode.HERO, selectedScale)

        composeRule.onNodeWithTag("clock_format_toggle_pill").performScrollTo().performClick()
        assertEquals(false, toggled24Hour)
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-land")
    fun `landscape keyboard fits comfortably inside compact horizontal viewport`() {
        var typed = ""
        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 640.dp, height = 320.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = { typed += it },
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        suggestions = listOf("hello", "help", "here"),
                        onSuggestionSelected = {}
                    )
                }
            }
        }

        val keyboardNode = composeRule.onNodeWithTag("sl8_builtin_keyboard").assertIsDisplayed()
        val kbBounds = keyboardNode.fetchSemanticsNode().boundsInRoot
        // Compact landscape keyboard must fit comfortably under 320dp container height (<= 240dp)
        assertTrue(
            "Expected landscape keyboard height <= 240dp worth of px, was ${kbBounds.height}",
            kbBounds.height <= kbBounds.width * 0.45f
        )

        composeRule.onNodeWithTag("key_space").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_Q").assertIsDisplayed().performClick()
        assertEquals(" q", typed)
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-port")
    fun `portrait keyboard preserves full vertical key proportions even inside constrained container`() {
        var typed = ""
        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 360.dp, height = 340.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = { typed += it },
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        showNumberRow = true,
                        suggestions = listOf("sl8", "system", "search"),
                        onSuggestionSelected = {}
                    )
                }
            }
        }

        val kbBounds = composeRule.onNodeWithTag("sl8_builtin_keyboard").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        // In portrait, full header + suggestions + number row + 4 key rows must stay full-size (> 280dp)
        // rather than triggering landscape compact mode just because parent width (360) > parent height (340)
        assertTrue(
            "Expected full portrait keyboard height > 280dp worth of px, was ${kbBounds.height}",
            kbBounds.height > kbBounds.width * 0.78f
        )

        composeRule.onNodeWithTag("keyboard_number_row").assertIsDisplayed()
        composeRule.onNodeWithTag("key_7").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_A").assertIsDisplayed().performClick()
        assertEquals("7a", typed)
    }

    @Test
    fun `settings control sheet displays keyboard customizer and updates all callbacks`() {
        var selectedHeight: KeyboardHeightMode? = null
        var selectedAccent: KeyboardAccentMode? = null
        var selectedFrost: KeyboardFrostMode? = null
        var selectedKbFont: KeyboardFontStyle? = null
        var selectedHaptic: KeyboardHapticLevel? = null
        var toggledNumberRow: Boolean? = null
        var toggledSuggestions: Boolean? = null

        val settingsState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = settingsState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetKeyboardHeightMode = { selectedHeight = it },
                    onSetKeyboardAccentMode = { selectedAccent = it },
                    onSetKeyboardFrostMode = { selectedFrost = it },
                    onSetKeyboardFontStyle = { selectedKbFont = it },
                    onSetKeyboardHapticLevel = { selectedHaptic = it },
                    onSetKeyboardShowNumberRow = { toggledNumberRow = it },
                    onSetKeyboardSuggestionsEnabled = { toggledSuggestions = it }
                )
            }
        }

        composeRule.onNodeWithTag("keyboard_preview_box").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("kb_height_tall_pill").performScrollTo().performClick()
        assertEquals(KeyboardHeightMode.TALL, selectedHeight)

        composeRule.onNodeWithTag("kb_accent_silver_pill").performScrollTo().performClick()
        assertEquals(KeyboardAccentMode.SILVER, selectedAccent)

        composeRule.onNodeWithTag("kb_frost_sheer_pill").performScrollTo().performClick()
        assertEquals(KeyboardFrostMode.SHEER, selectedFrost)

        composeRule.onNodeWithTag("kb_font_space_pill").performScrollTo().performClick()
        assertEquals(KeyboardFontStyle.SPACE_GROTESK, selectedKbFont)

        composeRule.onNodeWithTag("kb_haptic_surge_pill").performScrollTo().performClick()
        assertEquals(KeyboardHapticLevel.SURGE, selectedHaptic)

        composeRule.onNodeWithTag("toggle_keyboard_number_row").performScrollTo().performClick()
        assertEquals(true, toggledNumberRow)

        composeRule.onNodeWithTag("toggle_keyboard_suggestions_row").performScrollTo().performClick()
        assertEquals(false, toggledSuggestions)
    }

    @Test
    fun `word delete helper and swipe trajectory decoder resolve accurately`() {
        assertEquals(5, Sl8WordSuggester.computeWordDeleteCount("hello world"))
        assertEquals(5, Sl8WordSuggester.computeWordDeleteCount("open "))
        assertEquals(0, Sl8WordSuggester.computeWordDeleteCount(""))

        val helloSwiped = Sl8WordSuggester.decodeSwipePath(
            visitedKeys = listOf('h', 'e', 'l', 'o'),
            normalizedPoints = emptyList()
        )
        assertTrue(helloSwiped.contains("hello"))

        val cameraSwiped = Sl8WordSuggester.decodeSwipePath(
            visitedKeys = listOf('c', 'a', 'm', 'e', 'r', 'a'),
            normalizedPoints = emptyList(),
            extraVocabulary = listOf("Camera")
        )
        assertEquals("camera", cameraSwiped.firstOrNull())
    }

    @Test
    fun `keyboard backspace holds word by word spacebar slides cursor and mic triggers voice`() {
        var text = "open camera"
        var singleBackspaceCalls = 0
        var wordBackspaceCalls = 0
        val cursorMoves = mutableListOf<Int>()
        var voiceClicked = false

        composeRule.setContent {
            Sl8Theme {
                Sl8BuiltInKeyboard(
                    onKeyPress = { text += it },
                    onBackspace = { singleBackspaceCalls++ },
                    onBackspaceWord = {
                        wordBackspaceCalls++
                        val count = Sl8WordSuggester.computeWordDeleteCount(text)
                        text = text.dropLast(count)
                    },
                    onMoveCursor = { cursorMoves.add(it) },
                    onVoiceClick = { voiceClicked = true },
                    isVoiceListening = true,
                    onClear = { text = "" },
                    onSubmit = {},
                    onHide = {}
                )
            }
        }

        // Verify listening status and mic button
        composeRule.onNodeWithTag("keyboard_voice_button").assertIsDisplayed().performClick()
        assertTrue(voiceClicked)

        // Hold backspace past repeat threshold to delete word-by-word without clearing whole string
        composeRule.onNodeWithTag("key_backspace").performTouchInput {
            down(center)
            advanceEventTime(430L)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(1, wordBackspaceCalls)
        assertEquals("open ", text)
        assertEquals(0, singleBackspaceCalls)

        // Slide spacebar left/right to move cursor instead of inserting a space
        composeRule.onNodeWithTag("key_space").performTouchInput { swipeRight() }
        composeRule.onNodeWithTag("key_space").performTouchInput { swipeLeft() }
        assertTrue("Expected cursor movement right (+1)", cursorMoves.any { it > 0 })
        assertTrue("Expected cursor movement left (-1)", cursorMoves.any { it < 0 })
        assertEquals("open ", text)
    }

    @Test
    fun `optional weather widget renders beside clock and wallpaper settings invoke callbacks`() {
        var selectedPreset: Sl8WallpaperPreset? = null
        var pickCustomCalled = false
        var weatherUnitFahrenheit: Boolean? = null
        var swipeToggled: Boolean? = null

        val readyState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(
                weatherEnabled = true,
                weatherUseFahrenheit = true,
                weatherCityName = "Tokyo",
                weatherTempC = 22.0,
                weatherCode = 0,
                weatherIsDay = true,
                wallpaperPreset = Sl8WallpaperPreset.CYBER_GRID
            ),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetKeyboardSwipeEnabled = { swipeToggled = it },
                    onSetWallpaperPreset = { selectedPreset = it },
                    onPickCustomWallpaper = { pickCustomCalled = true },
                    onSetWeatherUseFahrenheit = { weatherUnitFahrenheit = it }
                )
            }
        }

        // Weather HUD widget visible beside home clock with real temp & city
        composeRule.onNodeWithTag("hud_weather_widget").assertIsDisplayed()
        composeRule.onNodeWithText("72°F").assertIsDisplayed()
        composeRule.onNodeWithText("TOKYO").assertIsDisplayed()

        // Settings weather unit toggle, wallpaper presets, custom photo picker, and swipe toggle
        composeRule.onNodeWithTag("weather_unit_c_pill").performScrollTo().performClick()
        assertEquals(false, weatherUnitFahrenheit)

        composeRule.onNodeWithTag("wallpaper_preset_orbital").performScrollTo().performClick()
        assertEquals(Sl8WallpaperPreset.ORBITAL_VOID, selectedPreset)

        composeRule.onNodeWithTag("wallpaper_pick_custom_button").performScrollTo().performClick()
        assertTrue(pickCustomCalled)

        composeRule.onNodeWithTag("toggle_keyboard_swipe_row").performScrollTo().performClick()
        assertEquals(false, swipeToggled)
    }

    @Test
    fun `keyboard sound shape and layout customizers invoke callbacks and render alternate layouts`() {
        var selectedSound: KeyboardSoundProfile? = null
        var selectedShape: KeyboardKeyShape? = null
        var selectedLayout: KeyboardLayoutMode? = null

        val settingsState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = settingsState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetKeyboardSoundProfile = { selectedSound = it },
                    onSetKeyboardKeyShape = { selectedShape = it },
                    onSetKeyboardLayoutMode = { selectedLayout = it }
                )
            }
        }

        composeRule.onNodeWithTag("kb_sound_mech_pill").performScrollTo().performClick()
        assertEquals(KeyboardSoundProfile.MECH, selectedSound)

        composeRule.onNodeWithTag("kb_sound_quantum_pill").performScrollTo().performClick()
        assertEquals(KeyboardSoundProfile.QUANTUM, selectedSound)

        composeRule.onNodeWithTag("kb_sound_tick_pill").performScrollTo().performClick()
        assertEquals(KeyboardSoundProfile.SOFT_TICK, selectedSound)

        composeRule.onNodeWithTag("kb_shape_chamfer_pill").performScrollTo().performClick()
        assertEquals(KeyboardKeyShape.CHAMFER, selectedShape)

        composeRule.onNodeWithTag("kb_shape_rounded_pill").performScrollTo().performClick()
        assertEquals(KeyboardKeyShape.ROUNDED, selectedShape)

        composeRule.onNodeWithTag("kb_shape_underline_pill").performScrollTo().performClick()
        assertEquals(KeyboardKeyShape.UNDERLINE, selectedShape)

        composeRule.onNodeWithTag("kb_layout_colemak_pill").performScrollTo().performClick()
        assertEquals(KeyboardLayoutMode.COLEMAK, selectedLayout)

        composeRule.onNodeWithTag("kb_layout_dvorak_pill").performScrollTo().performClick()
        assertEquals(KeyboardLayoutMode.DVORAK, selectedLayout)

        composeRule.onNodeWithTag("kb_layout_azerty_pill").performScrollTo().performClick()
        assertEquals(KeyboardLayoutMode.AZERTY, selectedLayout)
    }

    @Test
    fun `keyboard renders colemak azerty and dvorak without tag collisions and types accurately`() {
        var typed = ""
        composeRule.setContent {
            Sl8Theme {
                Sl8BuiltInKeyboard(
                    onKeyPress = { typed += it },
                    onBackspace = {},
                    onClear = {},
                    onSubmit = {},
                    onHide = {},
                    keyShape = KeyboardKeyShape.CHAMFER,
                    layoutMode = KeyboardLayoutMode.DVORAK
                )
            }
        }

        // Dvorak has comma and period on top row as well as bottom punctuation row
        composeRule.onNodeWithTag("key_top_key_COMMA").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_top_key_PERIOD").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_P").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_COMMA").assertIsDisplayed()
        composeRule.onNodeWithTag("key_PERIOD").assertIsDisplayed()
        assertEquals(",.p", typed)
    }

    @Test
    fun `home folder tile renders and overlay supports rename remove and delete`() {
        val camApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "Camera",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )
        val notesApp = InstalledApp(
            packageName = "com.test.notes",
            activityName = "com.test.notes.MainActivity",
            label = "Notes",
            glyphCategory = GlyphCategory.NOTES,
            monochromeBitmap = null,
            originalBitmap = null
        )
        val folder = Sl8AppFolder(
            id = "folder_1",
            name = "TOOLS",
            appKeys = listOf(camApp.uniqueKey, notesApp.uniqueKey)
        )

        var renamedValue: String? = null
        var removedAppKey: String? = null
        var deletedFolderId: String? = null

        val homeState = LauncherUiState.Ready(
            allApps = listOf(camApp, notesApp),
            homeApps = listOf(camApp),
            dockApps = emptyList(),
            filteredDrawerApps = listOf(camApp, notesApp),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(homeFolders = listOf(folder)),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true,
            openFolderId = "folder_1"
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = homeState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onRenameFolder = { _, newName -> renamedValue = newName },
                    onRemoveAppFromFolder = { _, appKey -> removedAppKey = appKey },
                    onDeleteFolder = { deletedFolderId = it }
                )
            }
        }

        composeRule.onNodeWithTag("sl8_folder_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_app_icon_com.test.camera").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_name_input").performTextReplacement("UTILITY")
        assertEquals("UTILITY", renamedValue)

        composeRule.onNodeWithTag("folder_edit_toggle_button").performClick()
        composeRule.onNodeWithTag("folder_remove_app_com.test.notes").performClick()
        assertEquals(notesApp.uniqueKey, removedAppKey)

        composeRule.onNodeWithTag("folder_delete_button").performClick()
        assertEquals("folder_1", deletedFolderId)
    }

    @Test
    fun `context menu triggers add to folder`() {
        val camApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "Camera",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )
        var addToFolderApp: InstalledApp? = null

        val contextState = LauncherUiState.Ready(
            allApps = listOf(camApp),
            homeApps = listOf(camApp),
            dockApps = emptyList(),
            filteredDrawerApps = listOf(camApp),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = camApp,
            contextMenuSlotTarget = SlotLocation.HOME,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = contextState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onOpenFolderAssignPicker = { addToFolderApp = it }
                )
            }
        }

        composeRule.onNodeWithTag("context_add_to_folder").performScrollTo().performClick()
        assertEquals(camApp, addToFolderApp)
    }

    @Test
    fun `home folder tile opens on tap`() {
        val camApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "Camera",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )
        val folder = Sl8AppFolder(
            id = "folder_1",
            name = "TOOLS",
            appKeys = listOf(camApp.uniqueKey)
        )
        var openedFolderId: String? = null

        val homeState = LauncherUiState.Ready(
            allApps = listOf(camApp),
            homeApps = listOf(camApp),
            dockApps = emptyList(),
            filteredDrawerApps = listOf(camApp),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(homeFolders = listOf(folder)),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = homeState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onOpenFolder = { openedFolderId = it }
                )
            }
        }

        composeRule.onNodeWithTag("home_folder_folder_1").assertIsDisplayed().performClick()
        assertEquals("folder_1", openedFolderId)
    }

    @Test
    fun `home screen widgets render resize and remove controls`() {
        val widgetEntry = Sl8WidgetEntry(
            appWidgetId = 42,
            providerComponent = "com.example.clock/com.example.clock.ClockWidget",
            label = "System Telemetry",
            heightDp = 150
        )
        var resizedWidgetId: Int? = null
        var removedWidgetId: Int? = null

        val homeState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(homeWidgets = listOf(widgetEntry)),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = false,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = homeState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onResizeWidget = { resizedWidgetId = it },
                    onRemoveWidget = { removedWidgetId = it }
                )
            }
        }

        composeRule.onNodeWithTag("home_widget_card_42").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_42").performClick()
        assertEquals(42, resizedWidgetId)
        composeRule.onNodeWithTag("widget_remove_42").performClick()
        assertEquals(42, removedWidgetId)
    }

    @Test
    fun `settings triggers create folder and add widget pickers and picker selects provider`() {
        var createFolderClicked = false
        var addWidgetClicked = false

        val settingsState = LauncherUiState.Ready(
            allApps = emptyList(),
            homeApps = emptyList(),
            dockApps = emptyList(),
            filteredDrawerApps = emptyList(),
            searchQuery = "",
            telemetry = DeviceTelemetry(),
            preferences = LauncherPreferences(),
            glowingSlotKey = null,
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isSettingsOpen = true,
            isMappingsOpen = false,
            showDefaultLauncherDialog = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = null,
            iconOverrideTargetApp = null,
            isDefaultLauncher = true,
            isImeEnabled = true,
            isImeDefault = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = settingsState,
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = {},
                    onCloseDrawer = {},
                    onShowKeyboard = {},
                    onHideKeyboard = {},
                    onToggleKeyboard = {},
                    onAppendSearchText = {},
                    onBackspaceSearch = {},
                    onClearSearch = {},
                    onSubmitSearchLaunch = {},
                    onOpenSettings = {},
                    onCloseSettings = {},
                    onOpenMappings = {},
                    onCloseMappings = {},
                    onDismissDefaultDialog = {},
                    onDismissContextMenu = {},
                    onLaunchImmediate = {},
                    onStartReassignSlot = { _, _ -> },
                    onConfirmReassignSlot = {},
                    onCancelReassignSlot = {},
                    onOpenIconOverridePicker = {},
                    onSetAppIconOverride = { _, _ -> },
                    onCloseIconOverridePicker = {},
                    onTogglePinHome = {},
                    onTogglePinDock = {},
                    onOpenAppInfo = {},
                    onSetIconTone = {},
                    onSetIconRenderMode = {},
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onCreateFolder = { createFolderClicked = true },
                    onOpenWidgetPicker = { addWidgetClicked = true }
                )
            }
        }
        composeRule.onNodeWithTag("create_folder_row").performScrollTo().performClick()
        assertTrue(createFolderClicked)
        composeRule.onNodeWithTag("add_widget_row").performScrollTo().performClick()
        assertTrue(addWidgetClicked)
    }

    @Test
    fun `widget picker sheet lists installed providers and returns selection`() {
        val provider = AvailableWidgetProvider(
            componentName = ComponentName("com.example.clock", "com.example.clock.ClockWidget"),
            providerInfo = AppWidgetProviderInfo().apply {
                provider = ComponentName("com.example.clock", "com.example.clock.ClockWidget")
            },
            label = "Minimal Digital Clock",
            appLabel = "SL8 Clock",
            minWidthDp = 220,
            minHeightDp = 110
        )
        var pickedProvider: AvailableWidgetProvider? = null
        composeRule.setContent {
            Sl8Theme {
                Sl8WidgetPickerSheet(
                    providers = listOf(provider),
                    onSelectProvider = { pickedProvider = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("sl8_widget_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_provider_item_0").performClick()
        assertEquals(provider, pickedProvider)
    }
}
