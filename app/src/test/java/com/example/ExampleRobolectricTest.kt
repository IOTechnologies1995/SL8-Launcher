package com.example

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.AvailableWidgetProvider
import com.example.ime.Sl8EnterKeyResolver
import com.example.model.BatteryWidgetStyle
import com.example.model.ChargingAnimationStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.DeviceTelemetry
import com.example.model.GlyphCategory
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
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
import com.example.model.LauncherUiState
import com.example.model.Sl8AppFolder
import com.example.model.Sl8WallpaperPreset
import com.example.model.Sl8WidgetEntry
import com.example.model.SlotLocation
import com.example.ui.components.AppContextSheet
import com.example.ui.components.AppMatrixDrawer
import com.example.ui.components.CyberDock
import com.example.ui.components.Sl8BuiltInKeyboard
import com.example.ui.components.Sl8ChargingAnimationOverlay
import com.example.ui.components.Sl8SuggestionType
import com.example.ui.components.Sl8WidgetPickerSheet
import com.example.ui.components.Sl8WordSuggester
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.theme.Sl8Theme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    private fun baseReadyState(
        allApps: List<InstalledApp> = emptyList(),
        homeApps: List<InstalledApp> = emptyList(),
        dockApps: List<InstalledApp> = emptyList(),
        filteredDrawerApps: List<InstalledApp> = allApps,
        searchQuery: String = "",
        telemetry: DeviceTelemetry = DeviceTelemetry(),
        preferences: LauncherPreferences = LauncherPreferences(),
        glowingSlotKey: String? = null,
        isDrawerOpen: Boolean = false,
        isKeyboardOpen: Boolean = false,
        isSettingsOpen: Boolean = false,
        isKeyboardSettingsOpen: Boolean = false,
        showDefaultLauncherDialog: Boolean = false,
        openFolderId: String? = null
    ): LauncherUiState.Ready = LauncherUiState.Ready(
        allApps = allApps,
        homeApps = homeApps,
        dockApps = dockApps,
        filteredDrawerApps = filteredDrawerApps,
        searchQuery = searchQuery,
        telemetry = telemetry,
        preferences = preferences,
        glowingSlotKey = glowingSlotKey,
        isDrawerOpen = isDrawerOpen,
        isKeyboardOpen = isKeyboardOpen,
        isSettingsOpen = isSettingsOpen,
        isKeyboardSettingsOpen = isKeyboardSettingsOpen,
        isMappingsOpen = false,
        showDefaultLauncherDialog = showDefaultLauncherDialog,
        contextMenuApp = null,
        contextMenuSlotTarget = null,
        reassignTargetSlot = null,
        iconOverrideTargetApp = null,
        isDefaultLauncher = !showDefaultLauncherDialog,
        isImeEnabled = true,
        isImeDefault = true,
        openFolderId = openFolderId
    )

    @Test
    fun `app name is SL8`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SL8", context.getString(R.string.app_name))
    }

    @Test
    fun `cyber status bar renders left to right carrier cell wifi battery and far right dynamic island`() {
        val dispatchedKeys = mutableListOf<Int>()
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

        val readyState = baseReadyState(
            allApps = listOf(homeApp, dockApp),
            homeApps = listOf(homeApp),
            dockApps = listOf(dockApp),
            telemetry = DeviceTelemetry(
                batteryPercent = 88,
                isCharging = true,
                isWifiConnected = true,
                wifiLabel = "WIFI",
                isCellularConnected = true,
                cellularSignalLevel = 4,
                isSimReady = true,
                carrierName = "CYBERNET",
                isAudioPlaying = true,
                audioStreamLabel = "MEDIA"
            ),
            glowingSlotKey = "home:${homeApp.uniqueKey}"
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
                    onResetLayout = {},
                    onMediaKey = { dispatchedKeys.add(it) }
                )
            }
        }

        // Verify left-to-right status bar ordering
        val carrierBounds = composeRule.onNodeWithTag("status_carrier_name").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val cellBounds = composeRule.onNodeWithTag("cellular_signal_indicator").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val wifiBounds = composeRule.onNodeWithTag("wifi_signal_indicator").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val batteryBounds = composeRule.onNodeWithTag("status_battery_indicator").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val islandBounds = composeRule.onNodeWithTag("now_playing_island").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot

        assertTrue("Carrier must be left of Cell bars", carrierBounds.left < cellBounds.left)
        assertTrue("Cell bars must be left of Wi-Fi", cellBounds.left < wifiBounds.left)
        assertTrue("Wi-Fi must be left of Battery", wifiBounds.left < batteryBounds.left)
        assertTrue("Battery must be left of Dynamic Island", batteryBounds.left < islandBounds.left)
        composeRule.onNodeWithText("CYBERNET").assertIsDisplayed()

        // Tap Now Playing Dynamic Island to expand cyber transport controls
        composeRule.onNodeWithTag("now_playing_island").performClick()
        composeRule.onNodeWithTag("now_playing_expanded_tray").assertIsDisplayed()
        composeRule.onNodeWithTag("media_prev_button").performClick()
        composeRule.onNodeWithTag("media_play_pause_button").performClick()
        composeRule.onNodeWithTag("media_next_button").performClick()
        assertEquals(
            listOf(
                KeyEvent.KEYCODE_MEDIA_PREVIOUS,
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_NEXT
            ),
            dispatchedKeys
        )

        // Confirm no lockscreen exists and clock + weather render cleanly
        composeRule.onNodeWithTag("sl8_lockscreen_overlay").assertDoesNotExist()
        composeRule.onNodeWithTag("hud_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_weather_widget").assertIsDisplayed()

        // Zero-text rectangular icons dispatch tap
        composeRule.onNodeWithTag("home_icon_com.test.camera").performClick()
        assertEquals("home:com.test.camera/com.test.camera.MainActivity", tappedKey)
        composeRule.onNodeWithTag("dock_icon_com.test.browser").performClick()
        assertEquals("dock:com.test.browser/com.test.browser.MainActivity", tappedKey)
    }

    @Test
    fun `home screen swipe from right opens all apps swipe down opens notification center and hold opens settings`() {
        var drawerOpenCount = 0
        var notificationsExpanded = false
        var settingsOpened = false

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = baseReadyState(),
                    onAppTap = { _, _ -> },
                    onAppLongPress = { _, _ -> },
                    onOpenDrawer = { drawerOpenCount++ },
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
                    onResetLayout = {},
                    onExpandNotificationShade = { notificationsExpanded = true }
                )
            }
        }

        // Swipe up should NO LONGER open the drawer
        composeRule.onNodeWithTag("home_long_press_surface").performTouchInput { swipeUp() }
        assertEquals("Swipe up should not open All Apps drawer", 0, drawerOpenCount)

        // Swiping from right to left opens All Apps drawer
        composeRule.onNodeWithTag("home_long_press_surface").performTouchInput { swipeLeft() }
        assertEquals("Right-to-left swipe should open All Apps drawer", 1, drawerOpenCount)

        // Right-edge handle is visible and opens All Apps drawer
        composeRule.onNodeWithTag("home_right_drawer_edge_handle").assertIsDisplayed().performClick()
        assertEquals("Right-edge handle click should open All Apps drawer", 2, drawerOpenCount)

        composeRule.onNodeWithTag("home_long_press_surface").performTouchInput { swipeDown() }
        assertTrue("Swipe down should expand Notification Center", notificationsExpanded)

        composeRule.onNodeWithTag("home_long_press_surface").performTouchInput { longClick() }
        assertTrue("Long press should open Homescreen Settings", settingsOpened)
    }

    @Test
    fun `independent homescreen settings configures clock weather wallpapers standard vs mono icons and opens keyboard settings`() {
        var selectedFont: ClockFontStyle? = null
        var selectedTone: ClockToneMode? = null
        var selectedScale: ClockScaleMode? = null
        var selectedWallpaper: Sl8WallpaperPreset? = null
        var selectedIconStyle: IconRenderMode? = null
        var weatherUnitF: Boolean? = null
        var openedKeyboardSettings = false

        val state = baseReadyState(
            preferences = LauncherPreferences(
                weatherEnabled = true,
                weatherUseFahrenheit = false,
                weatherCityName = "Tokyo",
                weatherTempC = 21.0
            ),
            isSettingsOpen = true
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = state,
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
                    onOpenKeyboardSettings = { openedKeyboardSettings = true },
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
                    onSetIconRenderMode = { selectedIconStyle = it },
                    onSetGridColumns = {},
                    onSetGlowDuration = {},
                    onSetDefaultLauncher = {},
                    onSetupSystemKeyboard = {},
                    onResetLayout = {},
                    onSetClockFontStyle = { selectedFont = it },
                    onSetClockToneMode = { selectedTone = it },
                    onSetClockScaleMode = { selectedScale = it },
                    onSetWallpaperPreset = { selectedWallpaper = it },
                    onSetWeatherUseFahrenheit = { weatherUnitF = it }
                )
            }
        }

        composeRule.onNodeWithTag("home_settings_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("clock_preview_box").assertIsDisplayed()
        composeRule.onNodeWithTag("clock_font_exo2_pill").performScrollTo().performClick()
        assertEquals(ClockFontStyle.EXO2, selectedFont)

        composeRule.onNodeWithTag("clock_tone_cyan_pill").performScrollTo().performClick()
        assertEquals(ClockToneMode.CYAN, selectedTone)

        composeRule.onNodeWithTag("clock_scale_hero_pill").performScrollTo().performClick()
        assertEquals(ClockScaleMode.HERO, selectedScale)

        composeRule.onNodeWithTag("weather_unit_f_pill").performScrollTo().performClick()
        assertEquals(true, weatherUnitF)

        composeRule.onNodeWithTag("wallpaper_preset_orbital").performScrollTo().performClick()
        assertEquals(Sl8WallpaperPreset.ORBITAL_VOID, selectedWallpaper)

        composeRule.onNodeWithTag("style_default_pill").performScrollTo().performClick()
        assertEquals(IconRenderMode.DEFAULT_ORIGINAL, selectedIconStyle)

        composeRule.onNodeWithTag("open_keyboard_settings_row").performScrollTo().performClick()
        assertTrue(openedKeyboardSettings)
    }

    @Test
    fun `independent keyboard settings configures international layouts glass transparency tones shapes and spell check`() {
        var selectedLayout: KeyboardLayoutMode? = null
        var selectedFrost: KeyboardFrostMode? = null
        var selectedAccent: KeyboardAccentMode? = null
        var selectedShape: KeyboardKeyShape? = null
        var selectedHeight: KeyboardHeightMode? = null
        var selectedFont: KeyboardFontStyle? = null
        var selectedSound: KeyboardSoundProfile? = null
        var selectedHaptic: KeyboardHapticLevel? = null
        var toggledSpellCheck: Boolean? = null

        val state = baseReadyState(isKeyboardSettingsOpen = true)

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = state,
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
                    onSetKeyboardLayoutMode = { selectedLayout = it },
                    onSetKeyboardFrostMode = { selectedFrost = it },
                    onSetKeyboardAccentMode = { selectedAccent = it },
                    onSetKeyboardKeyShape = { selectedShape = it },
                    onSetKeyboardHeightMode = { selectedHeight = it },
                    onSetKeyboardFontStyle = { selectedFont = it },
                    onSetKeyboardSoundProfile = { selectedSound = it },
                    onSetKeyboardHapticLevel = { selectedHaptic = it },
                    onSetKeyboardSpellCheckEnabled = { toggledSpellCheck = it }
                )
            }
        }

        composeRule.onNodeWithTag("keyboard_settings_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("keyboard_preview_box").assertIsDisplayed()

        composeRule.onNodeWithTag("kb_layout_qwertz_de_pill").performScrollTo().performClick()
        assertEquals(KeyboardLayoutMode.QWERTZ_DE, selectedLayout)

        composeRule.onNodeWithTag("kb_frost_frosted_pill").performScrollTo().performClick()
        assertEquals(KeyboardFrostMode.FROSTED, selectedFrost)

        composeRule.onNodeWithTag("kb_accent_silver_pill").performScrollTo().performClick()
        assertEquals(KeyboardAccentMode.SILVER, selectedAccent)

        composeRule.onNodeWithTag("kb_shape_chamfer_pill").performScrollTo().performClick()
        assertEquals(KeyboardKeyShape.CHAMFER, selectedShape)

        composeRule.onNodeWithTag("kb_height_tall_pill").performScrollTo().performClick()
        assertEquals(KeyboardHeightMode.TALL, selectedHeight)

        composeRule.onNodeWithTag("kb_font_space_pill").performScrollTo().performClick()
        assertEquals(KeyboardFontStyle.SPACE_GROTESK, selectedFont)

        composeRule.onNodeWithTag("kb_sound_quantum_pill").performScrollTo().performClick()
        assertEquals(KeyboardSoundProfile.QUANTUM, selectedSound)

        composeRule.onNodeWithTag("kb_haptic_surge_pill").performScrollTo().performClick()
        assertEquals(KeyboardHapticLevel.SURGE, selectedHaptic)

        composeRule.onNodeWithTag("toggle_keyboard_spellcheck_row").performScrollTo().performClick()
        assertEquals(false, toggledSpellCheck)
    }

    @Test
    fun `floating glass keyboard supports multi finger simultaneous typing and settings shortcut`() {
        var typed = ""
        var settingsClicked = false

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 360.dp, height = 340.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = { typed += it },
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        onOpenKeyboardSettings = { settingsClicked = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("keyboard_settings_button").assertIsDisplayed().performClick()
        assertTrue(settingsClicked)

        // Multi-finger simultaneous chord: Finger 0 presses 'A' while Finger 1 presses 'L' before Finger 0 lifts
        val surfaceBounds = composeRule.onNodeWithTag("keyboard_touch_surface").fetchSemanticsNode().boundsInRoot
        val keyABounds = composeRule.onNodeWithTag("key_A").fetchSemanticsNode().boundsInRoot
        val keyLBounds = composeRule.onNodeWithTag("key_L").fetchSemanticsNode().boundsInRoot

        val posA = keyABounds.center - surfaceBounds.topLeft
        val posL = keyLBounds.center - surfaceBounds.topLeft

        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            down(pointerId = 0, position = posA)
            down(pointerId = 1, position = posL)
            up(pointerId = 0)
            up(pointerId = 1)
        }
        composeRule.waitForIdle()
        assertEquals("al", typed)
    }

    @Test
    fun `spell checker fixes transpositions typos and predicts completions`() {
        assertEquals("the", Sl8WordSuggester.autoCorrectWord("teh"))
        assertEquals("keyboard", Sl8WordSuggester.autoCorrectWord("keybord"))

        val rich = Sl8WordSuggester.suggestRich("teh", spellCheckEnabled = true)
        assertTrue(rich.any { it.word == "the" && it.isSpellCorrection })

        val nextWords = Sl8WordSuggester.suggest("thank ")
        assertTrue(nextWords.firstOrNull()?.startsWith("you") == true)

        val helloSwiped = Sl8WordSuggester.decodeSwipePath(
            visitedKeys = listOf('h', 'e', 'l', 'o'),
            normalizedPoints = emptyList()
        )
        assertTrue(helloSwiped.contains("hello"))
    }

    @Test
    fun `international spanish keyboard layout renders letter N tilde and dispatches cleanly`() {
        var typed = ""
        composeRule.setContent {
            Sl8Theme {
                Sl8BuiltInKeyboard(
                    onKeyPress = { typed += it },
                    onBackspace = {},
                    onClear = {},
                    onSubmit = {},
                    onHide = {},
                    layoutMode = KeyboardLayoutMode.QWERTY_ES
                )
            }
        }

        composeRule.onNodeWithTag("key_Ñ").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_A").assertIsDisplayed().performClick()
        assertEquals("ña", typed)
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

        composeRule.onNodeWithTag("keyboard_voice_button").assertIsDisplayed().performClick()
        assertTrue(voiceClicked)

        composeRule.onNodeWithTag("key_backspace").performTouchInput {
            down(center)
            advanceEventTime(430L)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(1, wordBackspaceCalls)
        assertEquals("open ", text)
        assertEquals(0, singleBackspaceCalls)

        composeRule.onNodeWithTag("key_space").performTouchInput { swipeRight() }
        composeRule.onNodeWithTag("key_space").performTouchInput { swipeLeft() }
        assertTrue("Expected cursor movement right (+1)", cursorMoves.any { it > 0 })
        assertTrue("Expected cursor movement left (-1)", cursorMoves.any { it < 0 })
        assertEquals("open ", text)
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

        val kbBounds = composeRule.onNodeWithTag("sl8_builtin_keyboard").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected landscape keyboard height <= 240dp worth of px, was ${kbBounds.height}",
            kbBounds.height <= kbBounds.width * 0.45f
        )

        composeRule.onNodeWithTag("key_space").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_Q").assertIsDisplayed().performClick()
        assertEquals(" q", typed)
    }

    @Test
    fun `home folders and widgets render and dispatch resize rename and delete actions`() {
        val cameraApp = InstalledApp(
            packageName = "com.test.camera",
            activityName = "com.test.camera.MainActivity",
            label = "Camera",
            glyphCategory = GlyphCategory.CAMERA,
            monochromeBitmap = null,
            originalBitmap = null
        )
        val folder = Sl8AppFolder(
            id = "fld_media",
            name = "MEDIA",
            appKeys = listOf(cameraApp.uniqueKey)
        )
        val widget = Sl8WidgetEntry(
            appWidgetId = 77,
            providerComponent = "com.test.clock/.ClockWidget",
            label = "Cyber Clock",
            heightDp = 150
        )

        var renamedTo: String? = null
        var deletedFolderId: String? = null
        var resizedWidgetId: Int? = null
        var removedWidgetId: Int? = null

        val readyState = baseReadyState(
            allApps = listOf(cameraApp),
            homeApps = listOf(cameraApp),
            preferences = LauncherPreferences(
                homeFolders = listOf(folder),
                homeWidgets = listOf(widget)
            ),
            openFolderId = folder.id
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
                    onRenameFolder = { _, name -> renamedTo = name },
                    onDeleteFolder = { deletedFolderId = it },
                    onResizeWidget = { resizedWidgetId = it },
                    onRemoveWidget = { removedWidgetId = it }
                )
            }
        }

        composeRule.onNodeWithTag("home_widget_card_77").assertExists()
        composeRule.onNodeWithTag("widget_resize_77").performClick()
        assertEquals(77, resizedWidgetId)
        composeRule.onNodeWithTag("widget_remove_77").performClick()
        assertEquals(77, removedWidgetId)

        composeRule.onNodeWithTag("sl8_folder_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_app_icon_com.test.camera").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_name_input").performTextReplacement("IMAGING")
        assertEquals("IMAGING", renamedTo)
        composeRule.onNodeWithTag("folder_delete_button").performClick()
        assertEquals("fld_media", deletedFolderId)
    }

    @Test
    fun `widget picker sheet lists installed widget providers and dispatches selection`() {
        var selectedProvider: AvailableWidgetProvider? = null
        val mockProvider = AvailableWidgetProvider(
            providerInfo = AppWidgetProviderInfo(),
            componentName = ComponentName("com.test.notes", "com.test.notes.WidgetProvider"),
            label = "Quick Notes",
            appLabel = "Notes",
            minWidthDp = 240,
            minHeightDp = 160
        )

        composeRule.setContent {
            Sl8Theme {
                Sl8WidgetPickerSheet(
                    providers = listOf(mockProvider),
                    onSelectProvider = { selectedProvider = it },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("sl8_widget_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_provider_item_0").assertIsDisplayed().performClick()
        assertEquals("Quick Notes", selectedProvider?.label)
    }

    @Test
    fun `default launcher setup dialog has no lockscreen option and toggles standard vs mono icons`() {
        var selectedMode: IconRenderMode? = null
        val state = baseReadyState(showDefaultLauncherDialog = true)

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = state,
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
        composeRule.onNodeWithTag("dialog_set_lockscreen_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dialog_iconset_default").performClick()
        assertEquals(IconRenderMode.DEFAULT_ORIGINAL, selectedMode)
    }

    @Test
    fun `keyboard keeps accepting touch input across page switches shift toggles suggestion shifts and touch cancel`() {
        var typed = ""
        var backspaceCount = 0
        var showSuggestions by androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 360.dp, height = 380.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = { typed += it },
                        onBackspace = { backspaceCount++ },
                        onClear = { typed = "" },
                        onSubmit = {},
                        onHide = {},
                        showShiftKey = true,
                        showNumberRow = true,
                        suggestionsEnabled = true,
                        suggestions = if (showSuggestions) listOf("hello", "help", "hero") else emptyList(),
                        onSuggestionSelected = { typed += "[$it]" }
                    )
                }
            }
        }

        fun tapKeyByTouch(tag: String) {
            composeRule.waitForIdle()
            val surfaceBounds = composeRule.onNodeWithTag("keyboard_touch_surface").fetchSemanticsNode().boundsInRoot
            val keyBounds = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            val localPos = keyBounds.center - surfaceBounds.topLeft
            composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
                down(pointerId = 0, position = localPos)
                up(pointerId = 0)
            }
            composeRule.waitForIdle()
        }

        // 1. Initial typing right after composition & LaunchedEffect
        tapKeyByTouch("key_H")
        tapKeyByTouch("key_I")
        assertEquals("hi", typed)

        // 2. Toggle Shift -> type uppercase -> auto-returns to lowercase
        composeRule.onNodeWithTag("key_shift").performTouchInput { click() }
        composeRule.waitForIdle()
        tapKeyByTouch("key_A")
        tapKeyByTouch("key_B")
        assertEquals("hiAb", typed)

        // 3. Switch to SYMBOLS_1 (?123) -> type symbol -> switch back to ABC -> continue typing letters
        composeRule.onNodeWithTag("key_mode_toggle").performTouchInput { click() }
        composeRule.waitForIdle()
        tapKeyByTouch("key_1")
        composeRule.onNodeWithTag("key_mode_toggle").performTouchInput { click() }
        composeRule.waitForIdle()
        tapKeyByTouch("key_Z")
        assertEquals("hiAb1z", typed)

        // 4. Suggestion bar pops in above keyboard (shifts vertical bounds) -> touch must still work
        showSuggestions = true
        composeRule.waitForIdle()
        tapKeyByTouch("key_K")
        assertEquals("hiAb1zk", typed)

        // 5. Simulate OS gesture CANCEL mid-touch (palm rejection / back swipe) -> subsequent taps must work
        val surfaceBounds = composeRule.onNodeWithTag("keyboard_touch_surface").fetchSemanticsNode().boundsInRoot
        val keyMBounds = composeRule.onNodeWithTag("key_M").fetchSemanticsNode().boundsInRoot
        val posM = keyMBounds.center - surfaceBounds.topLeft
        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            down(pointerId = 0, position = posM)
            cancel()
        }
        composeRule.waitForIdle()
        tapKeyByTouch("key_O")
        assertEquals("hiAb1zko", typed)

        // 6. Tapping Backspace via real touch must fire backspace without emitting adjacent 'm'
        composeRule.onNodeWithTag("key_backspace").performTouchInput { click() }
        composeRule.waitForIdle()
        assertEquals(1, backspaceCount)
        assertEquals("hiAb1zko", typed)
    }

    @Test
    fun `keyboard header reads strictly SL8 and globe tap cycles layout without switching keyboard`() {
        var layoutCycled = 0
        var imePickerOpened = 0

        composeRule.setContent {
            Sl8Theme {
                Sl8BuiltInKeyboard(
                    onKeyPress = {},
                    onBackspace = {},
                    onClear = {},
                    onSubmit = {},
                    onHide = {},
                    showSystemSwitch = true,
                    onCycleLayout = { layoutCycled++ },
                    onShowImePicker = { imePickerOpened++ },
                    layoutMode = KeyboardLayoutMode.QWERTY
                )
            }
        }

        composeRule.onNodeWithTag("keyboard_brand_label")
            .assertIsDisplayed()
            .assertTextEquals("SL8")

        composeRule.onNodeWithTag("keyboard_switch_ime_button").performTouchInput { click() }
        composeRule.waitForIdle()
        assertEquals(1, layoutCycled)
        assertEquals(0, imePickerOpened)
    }

    @Test
    fun `switching between ABC and 123 keeps keyboard height identical even with number row enabled`() {
        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 390.dp, height = 420.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = {},
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        showShiftKey = true,
                        showNumberRow = true
                    )
                }
            }
        }

        val lettersHeight = composeRule.onNodeWithTag("keyboard_panel_container")
            .fetchSemanticsNode().boundsInRoot.height

        composeRule.onNodeWithTag("key_mode_toggle").performTouchInput { click() }
        composeRule.waitForIdle()
        val symbols1Height = composeRule.onNodeWithTag("keyboard_panel_container")
            .fetchSemanticsNode().boundsInRoot.height

        composeRule.onNodeWithTag("key_symbols_more").performTouchInput { click() }
        composeRule.waitForIdle()
        val symbols2Height = composeRule.onNodeWithTag("keyboard_panel_container")
            .fetchSemanticsNode().boundsInRoot.height

        assertEquals(lettersHeight, symbols1Height, 1f)
        assertEquals(lettersHeight, symbols2Height, 1f)
    }

    @Test
    fun `enlarged key preview popup displays while holding key when POPUP_MAGNIFY is selected`() {
        var behavior by mutableStateOf(KeyboardKeyPressBehavior.POPUP_MAGNIFY)

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 380.dp, height = 380.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = {},
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        keyPressBehavior = behavior
                    )
                }
            }
        }

        val surfaceBounds = composeRule.onNodeWithTag("keyboard_touch_surface").fetchSemanticsNode().boundsInRoot
        val keyKBounds = composeRule.onNodeWithTag("key_K").fetchSemanticsNode().boundsInRoot
        val posK = keyKBounds.center - surfaceBounds.topLeft

        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            down(pointerId = 0, position = posK)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_press_preview_popup").assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            up(pointerId = 0)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_press_preview_popup").assertDoesNotExist()

        // Switching to GLOW_HIGHLIGHT suppresses floating popup
        behavior = KeyboardKeyPressBehavior.GLOW_HIGHLIGHT
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            down(pointerId = 0, position = posK)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_press_preview_popup").assertDoesNotExist()
        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            up(pointerId = 0)
        }
    }

    @Test
    fun `enter key resolver prevents random send actions in multiline and IME_FLAG_NO_ENTER_ACTION editors`() {
        val multiLineWithSend = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            imeOptions = EditorInfo.IME_ACTION_SEND
        }
        val specMulti = Sl8EnterKeyResolver.resolve(multiLineWithSend, KeyboardEnterKeyMode.SMART_AUTO)
        assertFalse(specMulti.performEditorAction)
        assertEquals("ENTER", specMulti.label)

        val noEnterFlag = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEND or EditorInfo.IME_FLAG_NO_ENTER_ACTION
        }
        val specNoEnter = Sl8EnterKeyResolver.resolve(noEnterFlag, KeyboardEnterKeyMode.SMART_AUTO)
        assertFalse(specNoEnter.performEditorAction)
        assertEquals("ENTER", specNoEnter.label)

        val singleLineSearch = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        val specSearch = Sl8EnterKeyResolver.resolve(singleLineSearch, KeyboardEnterKeyMode.SMART_AUTO)
        assertTrue(specSearch.performEditorAction)
        assertEquals(EditorInfo.IME_ACTION_SEARCH, specSearch.actionId)
        assertEquals("SEARCH", specSearch.label)

        val forcedNewline = Sl8EnterKeyResolver.resolve(singleLineSearch, KeyboardEnterKeyMode.ALWAYS_NEWLINE)
        assertFalse(forcedNewline.performEditorAction)
        assertEquals("ENTER", forcedNewline.label)
    }

    @Test
    @Config(qualifiers = "w1024dp-h768dp")
    fun `keyboard and homescreen dock scale cleanly on larger tablet displays`() {
        val dockApp = InstalledApp(
            packageName = "com.test.phone",
            activityName = "com.test.phone.MainActivity",
            label = "Phone",
            glyphCategory = GlyphCategory.PHONE,
            monochromeBitmap = null,
            originalBitmap = null
        )
        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 1024.dp, height = 768.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = {},
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {}
                    )
                    CyberDock(
                        dockApps = listOf(dockApp),
                        iconTone = IconToneMode.SILVER,
                        iconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
                        iconOverrides = emptyMap(),
                        glowingSlotKey = null,
                        onAppTap = { _, _ -> },
                        onAppLongPress = {},
                        onOpenDrawer = {}
                    )
                }
            }
        }

        val kbBounds = composeRule.onNodeWithTag("keyboard_panel_container").fetchSemanticsNode().boundsInRoot
        val dockBounds = composeRule.onNodeWithTag("cyber_dock_container").fetchSemanticsNode().boundsInRoot
        val keyABounds = composeRule.onNodeWithTag("key_A").fetchSemanticsNode().boundsInRoot
        val drawerBtnBounds = composeRule.onNodeWithTag("open_drawer_button").fetchSemanticsNode().boundsInRoot

        assertTrue("Tablet keyboard should expand beyond 600dp width", kbBounds.width > 720f)
        assertTrue("Tablet keyboard keys should scale taller than phone 47dp", keyABounds.height > 54f)
        assertTrue("Tablet dock should expand beyond 520dp width", dockBounds.width > 680f)
        assertTrue("Tablet dock slots should scale larger than 66dp", drawerBtnBounds.height >= 74f)
    }

    @Test
    fun `animated wallpaper and customizable battery widget pair with weather and context sheet uninstalls app`() {
        val testApp = InstalledApp(
            packageName = "com.test.customapp",
            activityName = "com.test.customapp.MainActivity",
            label = "CyberNotes",
            glyphCategory = GlyphCategory.NOTES,
            monochromeBitmap = null,
            originalBitmap = null
        )
        var uninstalledPkg: String? = null

        val readyState = baseReadyState(
            allApps = listOf(testApp),
            homeApps = listOf(testApp),
            telemetry = DeviceTelemetry(batteryPercent = 76, isCharging = true),
            preferences = LauncherPreferences(
                wallpaperPreset = Sl8WallpaperPreset.ANIM_ORBITAL_RADAR,
                weatherEnabled = true,
                batteryWidgetEnabled = true,
                batteryWidgetStyle = BatteryWidgetStyle.CYBER_CELL,
                batteryWidgetShowStatus = true
            )
        )

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = readyState.copy(
                        contextMenuApp = testApp,
                        contextMenuSlotTarget = SlotLocation.HOME
                    ),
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
                    canUninstallApp = { true },
                    onUninstallApp = { uninstalledPkg = it.packageName }
                )
            }
        }

        composeRule.onNodeWithTag("home_animated_wallpaper").assertExists()
        composeRule.onNodeWithTag("hud_battery_widget").assertExists()
        composeRule.onNodeWithTag("hud_weather_widget").assertExists()
        composeRule.onNodeWithTag("context_uninstall_app").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("com.test.customapp", uninstalledPkg)
    }

    @Test
    fun `precision typing stabilizes key tap and spacebar trackpad moves cursor up down left right`() {
        val typed = mutableListOf<String>()
        val cursorMoves = mutableListOf<Pair<Int, Int>>()

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 390.dp, height = 380.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = { typed.add(it) },
                        onBackspace = {},
                        onMoveCursor2D = { dx, dy -> cursorMoves.add(dx to dy) },
                        precisionTyping = true,
                        onClear = {},
                        onSubmit = {},
                        onHide = {}
                    )
                }
            }
        }

        // Slight finger roll inside precision typing still types the pressed key without triggering swipe
        val surfaceBounds = composeRule.onNodeWithTag("keyboard_touch_surface").fetchSemanticsNode().boundsInRoot
        val keyGBounds = composeRule.onNodeWithTag("key_G").fetchSemanticsNode().boundsInRoot
        val centerG = keyGBounds.center - surfaceBounds.topLeft
        composeRule.onNodeWithTag("keyboard_touch_surface").performTouchInput {
            down(pointerId = 0, position = centerG)
            moveBy(pointerId = 0, delta = androidx.compose.ui.geometry.Offset(14f, 6f))
            up(pointerId = 0)
        }
        composeRule.waitForIdle()
        assertEquals(listOf("g"), typed)

        // 2D Spacebar cursor control: right, left, down, up
        composeRule.onNodeWithTag("key_space").performTouchInput {
            down(center)
            moveBy(androidx.compose.ui.geometry.Offset(50f, 0f))
            moveBy(androidx.compose.ui.geometry.Offset(-90f, 0f))
            moveBy(androidx.compose.ui.geometry.Offset(0f, 55f))
            moveBy(androidx.compose.ui.geometry.Offset(0f, -100f))
            up()
        }
        composeRule.waitForIdle()

        assertTrue("Expected cursor right movement (dx > 0)", cursorMoves.any { it.first > 0 })
        assertTrue("Expected cursor left movement (dx < 0)", cursorMoves.any { it.first < 0 })
        assertTrue("Expected cursor down movement (dy > 0)", cursorMoves.any { it.second > 0 })
        assertTrue("Expected cursor up movement (dy < 0)", cursorMoves.any { it.second < 0 })
    }

    @Test
    fun `enter key resolver performs done and go for single line and explicit action fields`() {
        val singleLineUnspecified = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_UNSPECIFIED
        }
        val specDone = Sl8EnterKeyResolver.resolve(singleLineUnspecified, KeyboardEnterKeyMode.SMART_AUTO)
        assertTrue(specDone.performEditorAction)
        assertEquals(EditorInfo.IME_ACTION_DONE, specDone.actionId)
        assertEquals("DONE", specDone.label)

        val uriField = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_UNSPECIFIED
        }
        val specGo = Sl8EnterKeyResolver.resolve(uriField, KeyboardEnterKeyMode.SMART_AUTO)
        assertTrue(specGo.performEditorAction)
        assertEquals(EditorInfo.IME_ACTION_GO, specGo.actionId)
        assertEquals("GO", specGo.label)

        // Explicit IME_ACTION_GO even on a Compose/WebView field with MULTI_LINE flag still acts as GO
        val explicitGoWithMulti = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            imeOptions = EditorInfo.IME_ACTION_GO
        }
        val specExplicitGo = Sl8EnterKeyResolver.resolve(explicitGoWithMulti, KeyboardEnterKeyMode.SMART_AUTO)
        assertTrue(specExplicitGo.performEditorAction)
        assertEquals(EditorInfo.IME_ACTION_GO, specExplicitGo.actionId)
        assertEquals("GO", specExplicitGo.label)
    }

    @Test
    fun `predictive text confirms typed word and adds unknown words to personal dictionary`() {
        val initial = Sl8WordSuggester.suggestRich(
            textBeforeCursor = "sl8cyber",
            spellCheckEnabled = true,
            customDictionary = emptySet()
        )
        assertTrue("Slot 0 should offer adding unknown word to dictionary", initial.isNotEmpty())
        assertEquals("sl8cyber", initial.first().word)
        assertEquals(Sl8SuggestionType.ADD_TO_DICTIONARY, initial.first().type)

        var confirmedWord: String? = null
        var addedWord: String? = null
        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 390.dp, height = 380.dp)) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = {},
                        onBackspace = {},
                        onClear = {},
                        onSubmit = {},
                        onHide = {},
                        suggestionsEnabled = true,
                        richSuggestions = initial,
                        onConfirmWord = { confirmedWord = it },
                        onAddDictionaryWord = { addedWord = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("suggestion_chip_0").performClick()
        assertEquals("sl8cyber", addedWord)
        assertEquals("sl8cyber", confirmedWord)

        // Once saved to personal dictionary, word is recognized as known and never auto-corrected away (returns null = no change)
        val customDict = setOf("sl8cyber")
        assertEquals(null, Sl8WordSuggester.autoCorrectWord("sl8cyber", customDictionary = customDict))
        val afterAdd = Sl8WordSuggester.suggestRich(
            textBeforeCursor = "sl8cyber",
            spellCheckEnabled = true,
            customDictionary = customDict
        )
        assertEquals(Sl8SuggestionType.CONFIRM_TYPED, afterAdd.first().type)
    }

    @Test
    fun `app drawer navigates right to left across horizontal pages with page counter`() {
        val manyApps = (1..28).map { i ->
            InstalledApp(
                packageName = "com.test.app$i",
                activityName = "com.test.app$i.MainActivity",
                label = "App $i",
                glyphCategory = GlyphCategory.TERMINAL,
                monochromeBitmap = null,
                originalBitmap = null
            )
        }

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 390.dp, height = 740.dp)) {
                    AppMatrixDrawer(
                        isOpen = true,
                        isKeyboardOpen = false,
                        apps = manyApps,
                        searchQuery = "",
                        gridColumns = 4,
                        iconTone = IconToneMode.CYAN,
                        iconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
                        iconOverrides = emptyMap(),
                        glowingSlotKey = null,
                        onShowKeyboard = {},
                        onHideKeyboard = {},
                        onToggleKeyboard = {},
                        onAppendChar = {},
                        onBackspace = {},
                        onClearSearch = {},
                        onSubmitSearch = {},
                        onAppTap = { _, _ -> },
                        onAppLongPress = {},
                        onClose = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("drawer_app_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_page_indicator").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_page_counter").assertTextEquals("PAGE 01 / 03")

        // Swipe right-to-left to move to page 2
        composeRule.onNodeWithTag("drawer_app_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_page_counter").assertTextEquals("PAGE 02 / 03")
    }

    @Test
    fun `custom charging animation overlay renders live telemetry and dismisses on tap`() {
        var dismissed = false

        composeRule.setContent {
            Sl8Theme {
                Box(modifier = Modifier.size(width = 390.dp, height = 780.dp)) {
                    Sl8ChargingAnimationOverlay(
                        visible = true,
                        batteryPercent = 88,
                        powerSourceLabel = "AC FAST CHARGE",
                        style = ChargingAnimationStyle.PLASMA_SURGE,
                        durationSec = 10,
                        onDismiss = { dismissed = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("sl8_charging_animation_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("charging_percent_readout", useUnmergedTree = true).assertTextEquals("88%")
        composeRule.onNodeWithTag("charging_power_source_label", useUnmergedTree = true).assertTextEquals("AC FAST CHARGE")
        composeRule.onNodeWithTag("sl8_charging_animation_overlay").performClick()
        assertTrue("Tapping charging animation overlay should dismiss it", dismissed)
    }

    @Test
    fun `home settings configures charging animation style duration and preview`() {
        var selectedStyle = ChargingAnimationStyle.CYBER_REACTOR
        var selectedDuration = 5
        var previewClicked = false

        composeRule.setContent {
            Sl8Theme {
                LauncherHomeScreen(
                    uiState = baseReadyState(
                        preferences = LauncherPreferences(
                            chargingAnimationEnabled = true,
                            chargingAnimationStyle = selectedStyle,
                            chargingAnimationDurationSec = selectedDuration
                        )
                    ).copy(isSettingsOpen = true),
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
                    onSetChargingAnimationStyle = { selectedStyle = it },
                    onSetChargingAnimationDurationSec = { selectedDuration = it },
                    onPreviewChargingAnimation = { previewClicked = true }
                )
            }
        }

        composeRule.onNodeWithTag("charging_style_surge_pill").performScrollTo().performClick()
        assertEquals(ChargingAnimationStyle.PLASMA_SURGE, selectedStyle)

        composeRule.onNodeWithTag("charging_dur_15_pill").performScrollTo().performClick()
        assertEquals(15, selectedDuration)

        composeRule.onNodeWithTag("charging_dur_0_pill").performScrollTo().performClick()
        assertEquals(0, selectedDuration)

        composeRule.onNodeWithTag("charging_anim_preview_button").performScrollTo().performClick()
        assertTrue("Preview button should trigger live charging animation", previewClicked)
    }
}
