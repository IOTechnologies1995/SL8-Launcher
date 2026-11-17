package com.example.ui.screens

import android.appwidget.AppWidgetHostView
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvailableWidgetProvider
import com.example.model.AppIconOverride
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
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
import com.example.model.LauncherUiState
import com.example.model.Sl8WallpaperPreset
import com.example.model.Sl8WidgetEntry
import com.example.model.SlotLocation
import com.example.ui.components.AppContextSheet
import com.example.ui.components.AppMatrixDrawer
import com.example.ui.components.CyberDock
import com.example.ui.components.GlowingAppIcon
import com.example.ui.components.HudHeader
import com.example.ui.components.IconOverridePickerSheet
import com.example.ui.components.MappingsManagerSheet
import com.example.ui.components.Sl8ControlSheet
import com.example.ui.components.Sl8DefaultLauncherDialog
import com.example.ui.components.Sl8FolderAddAppsSheet
import com.example.ui.components.Sl8FolderAssignSheet
import com.example.ui.components.Sl8FolderOverlay
import com.example.ui.components.Sl8FolderTile
import com.example.ui.components.Sl8HapticEngine
import com.example.ui.components.Sl8HapticStrength
import com.example.ui.components.Sl8HomeWidgetCard
import com.example.ui.components.Sl8LockscreenOverlay
import com.example.ui.components.Sl8WidgetPickerSheet
import com.example.ui.components.TargetAppPickerSheet
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LauncherHomeScreen(
    uiState: LauncherUiState,
    onAppTap: (InstalledApp, String) -> Unit,
    onAppLongPress: (InstalledApp, SlotLocation) -> Unit,
    onOpenDrawer: (Boolean) -> Unit,
    onCloseDrawer: () -> Unit,
    onShowKeyboard: () -> Unit,
    onHideKeyboard: () -> Unit,
    onToggleKeyboard: () -> Unit,
    onAppendSearchText: (String) -> Unit,
    onBackspaceSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onSubmitSearchLaunch: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenMappings: () -> Unit,
    onCloseMappings: () -> Unit,
    onDismissDefaultDialog: () -> Unit,
    onDismissContextMenu: () -> Unit,
    onLaunchImmediate: (InstalledApp) -> Unit,
    onStartReassignSlot: (InstalledApp, SlotLocation) -> Unit,
    onConfirmReassignSlot: (InstalledApp) -> Unit,
    onCancelReassignSlot: () -> Unit,
    onOpenIconOverridePicker: (InstalledApp) -> Unit,
    onSetAppIconOverride: (InstalledApp, AppIconOverride) -> Unit,
    onCloseIconOverridePicker: () -> Unit,
    onTogglePinHome: (InstalledApp) -> Unit,
    onTogglePinDock: (InstalledApp) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onSetIconTone: (IconToneMode) -> Unit,
    onSetIconRenderMode: (IconRenderMode) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetGlowDuration: (Long) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onSetupSystemKeyboard: () -> Unit,
    onResetLayout: () -> Unit,
    onSetKeyboardSoundEnabled: (Boolean) -> Unit = {},
    onSetKeyboardHapticEnabled: (Boolean) -> Unit = {},
    onSetKeyboardHeightMode: (KeyboardHeightMode) -> Unit = {},
    onSetKeyboardAccentMode: (KeyboardAccentMode) -> Unit = {},
    onSetKeyboardFrostMode: (KeyboardFrostMode) -> Unit = {},
    onSetKeyboardFontStyle: (KeyboardFontStyle) -> Unit = {},
    onSetKeyboardHapticLevel: (KeyboardHapticLevel) -> Unit = {},
    onSetKeyboardShowNumberRow: (Boolean) -> Unit = {},
    onSetKeyboardSuggestionsEnabled: (Boolean) -> Unit = {},
    onSetLockscreenEnabled: (Boolean) -> Unit = {},
    onSetLockscreenWallpaper: () -> Unit = {},
    onOpenSystemSecuritySettings: () -> Unit = {},
    onSetClockFontStyle: (ClockFontStyle) -> Unit = {},
    onSetClockToneMode: (ClockToneMode) -> Unit = {},
    onSetClockScaleMode: (ClockScaleMode) -> Unit = {},
    onSetClockUse24Hour: (Boolean) -> Unit = {},
    onSetClockShowDate: (Boolean) -> Unit = {},
    onSetClockShowSecondsBar: (Boolean) -> Unit = {},
    onReplaceSearchWord: (String) -> Unit = {},
    onUnlockScreen: () -> Unit = {},
    onBackspaceSearchWord: () -> Unit = onBackspaceSearch,
    onMoveSearchCursor: (Int) -> Unit = {},
    onVoiceInputClick: (() -> Unit)? = null,
    onSetKeyboardSwipeEnabled: (Boolean) -> Unit = {},
    onSetWallpaperPreset: (Sl8WallpaperPreset) -> Unit = {},
    onPickCustomWallpaper: () -> Unit = {},
    onSetWeatherEnabled: (Boolean) -> Unit = {},
    onSetWeatherUseFahrenheit: (Boolean) -> Unit = {},
    onSyncWeatherGps: () -> Unit = {},
    onSyncWeatherCity: (String) -> Unit = {},
    onWeatherClick: () -> Unit = onSyncWeatherGps,
    onSetKeyboardSoundProfile: (KeyboardSoundProfile) -> Unit = {},
    onSetKeyboardKeyShape: (KeyboardKeyShape) -> Unit = {},
    onSetKeyboardLayoutMode: (KeyboardLayoutMode) -> Unit = {},
    onOpenFolder: (String) -> Unit = {},
    onCloseFolder: () -> Unit = {},
    onCreateFolder: () -> Unit = {},
    onRenameFolder: (String, String) -> Unit = { _, _ -> },
    onDeleteFolder: (String) -> Unit = {},
    onOpenFolderAssignPicker: (InstalledApp) -> Unit = {},
    onCloseFolderAssignPicker: () -> Unit = {},
    onAssignAppToFolder: (String, InstalledApp) -> Unit = { _, _ -> },
    onCreateNewFolderWithApp: (InstalledApp) -> Unit = {},
    onOpenFolderAddAppPicker: (String) -> Unit = {},
    onCloseFolderAddAppPicker: () -> Unit = {},
    onAddAppToFolder: (String, InstalledApp) -> Unit = { _, _ -> },
    onRemoveAppFromFolder: (String, String) -> Unit = { _, _ -> },
    availableWidgets: List<AvailableWidgetProvider> = emptyList(),
    onOpenWidgetPicker: () -> Unit = {},
    onCloseWidgetPicker: () -> Unit = {},
    onSelectWidgetProvider: (AvailableWidgetProvider) -> Unit = {},
    onResizeWidget: (Int) -> Unit = {},
    onRemoveWidget: (Int) -> Unit = {},
    widgetHostViewFactory: ((Sl8WidgetEntry) -> AppWidgetHostView?)? = null,
    modifier: Modifier = Modifier
) {
    val activeWallpaperPreset = (uiState as? LauncherUiState.Ready)?.preferences?.wallpaperPreset
        ?: Sl8WallpaperPreset.OBSIDIAN_HORIZON
    val customWallpaperPath = (uiState as? LauncherUiState.Ready)?.preferences?.customWallpaperPath
    val customWallpaperBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = activeWallpaperPreset,
        key2 = customWallpaperPath
    ) {
        value = if (activeWallpaperPreset == Sl8WallpaperPreset.CUSTOM && !customWallpaperPath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(customWallpaperPath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else {
                        null
                    }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Futuristic obsidian-titanium-cyan wallpaper layer (built-in themes or custom photo)
        val bitmapToRender = customWallpaperBitmap
        if (bitmapToRender != null) {
            Image(
                bitmap = bitmapToRender,
                contentDescription = stringResource(R.string.cd_backdrop),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_wallpaper_image")
            )
        } else {
            val presetRes = when (activeWallpaperPreset) {
                Sl8WallpaperPreset.CYBER_GRID -> R.drawable.sl8_wall_grid_1794786497496
                Sl8WallpaperPreset.ORBITAL_VOID -> R.drawable.sl8_wall_orbital_1794786498097
                Sl8WallpaperPreset.MONOLITH_MESH -> R.drawable.sl8_wall_monolith_1794786498633
                Sl8WallpaperPreset.OBSIDIAN_HORIZON,
                Sl8WallpaperPreset.CUSTOM -> R.drawable.img_sl8_backdrop_1794664369862
            }
            Image(
                painter = painterResource(id = presetRes),
                contentDescription = stringResource(R.string.cd_backdrop),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_wallpaper_image")
            )
        }

        // Contrast scrim ensuring razor-sharp legibility for HUD & monochrome silver/cyan icons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.72f),
                            Color.Transparent,
                            ObsidianVoid.copy(alpha = 0.55f),
                            ObsidianVoid.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        when (uiState) {
            LauncherUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        trackColor = TitaniumSilver.copy(alpha = 0.2f),
                        strokeWidth = 2.dp
                    )
                }
            }

            is LauncherUiState.Ready -> {
                val context = LocalContext.current
                val view = LocalView.current
                val hapticEngine = remember(context) { Sl8HapticEngine.getInstance(context) }
                val longPressLabel = stringResource(R.string.cd_home_long_press_settings)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            onLongClick(label = longPressLabel) {
                                hapticEngine.trigger(Sl8HapticStrength.KEY_ACTION, view)
                                onOpenSettings()
                                true
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {
                                    hapticEngine.trigger(Sl8HapticStrength.KEY_ACTION, view)
                                    onOpenSettings()
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -36f) {
                                    onOpenDrawer(false)
                                }
                            }
                        }
                        .testTag("home_long_press_surface"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                    ) {
                        HudHeader(
                            telemetry = uiState.telemetry,
                            preferences = uiState.preferences,
                            isWeatherLoading = uiState.isWeatherLoading,
                            onWeatherClick = onWeatherClick
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Main Minimalist Home Grid (Widgets + Folders + Zero-text apps)
                        val appLookup = remember(uiState.allApps) {
                            uiState.allApps.associateBy { it.uniqueKey }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            val hasContent = uiState.homeApps.isNotEmpty() ||
                                uiState.preferences.homeFolders.isNotEmpty() ||
                                uiState.preferences.homeWidgets.isNotEmpty()

                            if (!hasContent) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Widgets,
                                        contentDescription = null,
                                        tint = ElectricCyan.copy(alpha = 0.65f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.home_empty_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrushedSilver
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.home_empty_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TitaniumSilver
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(uiState.preferences.gridColumns),
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("home_app_grid")
                                ) {
                                    if (uiState.preferences.homeWidgets.isNotEmpty()) {
                                        items(
                                            items = uiState.preferences.homeWidgets,
                                            key = { "widget:${it.appWidgetId}" },
                                            span = { GridItemSpan(maxLineSpan) }
                                        ) { widget ->
                                            Sl8HomeWidgetCard(
                                                entry = widget,
                                                hostViewFactory = widgetHostViewFactory,
                                                onResizeWidget = { onResizeWidget(widget.appWidgetId) },
                                                onRemoveWidget = { onRemoveWidget(widget.appWidgetId) }
                                            )
                                        }
                                    }

                                    if (uiState.preferences.homeFolders.isNotEmpty()) {
                                        items(
                                            items = uiState.preferences.homeFolders,
                                            key = { "folder:${it.id}" }
                                        ) { folder ->
                                            val folderPreviewApps = folder.appKeys.mapNotNull { appLookup[it] }
                                            Box(contentAlignment = Alignment.Center) {
                                                Sl8FolderTile(
                                                    folder = folder,
                                                    previewApps = folderPreviewApps,
                                                    iconTone = uiState.preferences.iconTone,
                                                    iconRenderMode = uiState.preferences.iconRenderMode,
                                                    iconOverrides = uiState.preferences.iconOverrides,
                                                    onTap = { onOpenFolder(folder.id) }
                                                )
                                            }
                                        }
                                    }

                                    items(
                                        items = uiState.homeApps,
                                        key = { it.uniqueKey }
                                    ) { app ->
                                        val slotKey = "home:${app.uniqueKey}"
                                        Box(contentAlignment = Alignment.Center) {
                                            GlowingAppIcon(
                                                app = app,
                                                iconTone = uiState.preferences.iconTone,
                                                iconRenderMode = uiState.preferences.iconRenderMode,
                                                iconOverride = uiState.preferences.iconOverrides[app.uniqueKey],
                                                isGlowing = uiState.glowingSlotKey == slotKey,
                                                onTap = { onAppTap(app, slotKey) },
                                                onLongPress = { onAppLongPress(app, SlotLocation.HOME) },
                                                testTag = "home_icon_${app.packageName}"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Floating Cyber-Silver Dock
                        CyberDock(
                            dockApps = uiState.dockApps,
                            iconTone = uiState.preferences.iconTone,
                            iconRenderMode = uiState.preferences.iconRenderMode,
                            iconOverrides = uiState.preferences.iconOverrides,
                            glowingSlotKey = uiState.glowingSlotKey,
                            onAppTap = onAppTap,
                            onAppLongPress = { app -> onAppLongPress(app, SlotLocation.DOCK) },
                            onOpenDrawer = { onOpenDrawer(false) }
                        )
                    }
                }

                // All-Apps Matrix Drawer Overlay with Built-In SL8 Keyboard
                AppMatrixDrawer(
                    isOpen = uiState.isDrawerOpen,
                    isKeyboardOpen = uiState.isKeyboardOpen,
                    apps = uiState.filteredDrawerApps,
                    searchQuery = uiState.searchQuery,
                    gridColumns = uiState.preferences.gridColumns,
                    iconTone = uiState.preferences.iconTone,
                    iconRenderMode = uiState.preferences.iconRenderMode,
                    iconOverrides = uiState.preferences.iconOverrides,
                    glowingSlotKey = uiState.glowingSlotKey,
                    onShowKeyboard = onShowKeyboard,
                    onHideKeyboard = onHideKeyboard,
                    onToggleKeyboard = onToggleKeyboard,
                    onAppendChar = onAppendSearchText,
                    onBackspace = onBackspaceSearch,
                    onClearSearch = onClearSearch,
                    onSubmitSearch = onSubmitSearchLaunch,
                    onAppTap = onAppTap,
                    onAppLongPress = { app -> onAppLongPress(app, SlotLocation.DRAWER) },
                    onClose = onCloseDrawer,
                    keyboardSoundEnabled = uiState.preferences.keyboardSoundEnabled,
                    onToggleKeyboardSound = {
                        onSetKeyboardSoundEnabled(!uiState.preferences.keyboardSoundEnabled)
                    },
                    keyboardHapticEnabled = uiState.preferences.keyboardHapticEnabled,
                    preferences = uiState.preferences,
                    searchCursorIndex = uiState.searchCursorIndex,
                    onBackspaceWord = onBackspaceSearchWord,
                    onMoveCursor = onMoveSearchCursor,
                    onVoiceClick = onVoiceInputClick,
                    isVoiceListening = uiState.isVoiceListening,
                    onReplaceSearchWord = onReplaceSearchWord
                )

                // Long-Press App Context Modal
                val contextApp = uiState.contextMenuApp
                if (contextApp != null) {
                    val loc = uiState.contextMenuSlotTarget
                    AppContextSheet(
                        app = contextApp,
                        slotLocation = loc,
                        iconRenderMode = uiState.preferences.iconRenderMode,
                        iconOverride = uiState.preferences.iconOverrides[contextApp.uniqueKey],
                        isPinnedHome = uiState.homeApps.any { it.uniqueKey == contextApp.uniqueKey },
                        isPinnedDock = uiState.dockApps.any { it.uniqueKey == contextApp.uniqueKey },
                        onLaunchNow = { onLaunchImmediate(contextApp) },
                        onReassignSlot = {
                            if (loc != null) onStartReassignSlot(contextApp, loc)
                        },
                        onOverrideIcon = { onOpenIconOverridePicker(contextApp) },
                        onToggleHome = { onTogglePinHome(contextApp) },
                        onToggleDock = { onTogglePinDock(contextApp) },
                        onOpenAppInfo = { onOpenAppInfo(contextApp) },
                        onDismiss = onDismissContextMenu,
                        onAddToFolder = { onOpenFolderAssignPicker(contextApp) }
                    )
                }

                // SL8 Control Settings Modal
                if (uiState.isSettingsOpen) {
                    Sl8ControlSheet(
                        preferences = uiState.preferences,
                        isDefaultLauncher = uiState.isDefaultLauncher,
                        isImeEnabled = uiState.isImeEnabled,
                        isImeDefault = uiState.isImeDefault,
                        isLockWallpaperActive = uiState.isLockWallpaperActive,
                        onIconToneChange = onSetIconTone,
                        onIconRenderModeChange = onSetIconRenderMode,
                        onGridColumnsChange = onSetGridColumns,
                        onGlowDurationChange = onSetGlowDuration,
                        onOpenMappings = onOpenMappings,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onSetupSystemKeyboard = onSetupSystemKeyboard,
                        onSetLockscreenWallpaper = onSetLockscreenWallpaper,
                        onOpenSystemSecuritySettings = onOpenSystemSecuritySettings,
                        onKeyboardSoundChange = onSetKeyboardSoundEnabled,
                        onKeyboardHapticChange = onSetKeyboardHapticEnabled,
                        onKeyboardHeightModeChange = onSetKeyboardHeightMode,
                        onKeyboardAccentModeChange = onSetKeyboardAccentMode,
                        onKeyboardFrostModeChange = onSetKeyboardFrostMode,
                        onKeyboardFontStyleChange = onSetKeyboardFontStyle,
                        onKeyboardHapticLevelChange = onSetKeyboardHapticLevel,
                        onKeyboardShowNumberRowChange = onSetKeyboardShowNumberRow,
                        onKeyboardSuggestionsEnabledChange = onSetKeyboardSuggestionsEnabled,
                        onLockscreenEnabledChange = onSetLockscreenEnabled,
                        onClockFontStyleChange = onSetClockFontStyle,
                        onClockToneModeChange = onSetClockToneMode,
                        onClockScaleModeChange = onSetClockScaleMode,
                        onClockUse24HourChange = onSetClockUse24Hour,
                        onClockShowDateChange = onSetClockShowDate,
                        onClockShowSecondsBarChange = onSetClockShowSecondsBar,
                        onKeyboardSwipeEnabledChange = onSetKeyboardSwipeEnabled,
                        onWallpaperPresetChange = onSetWallpaperPreset,
                        onPickCustomWallpaper = onPickCustomWallpaper,
                        onWeatherEnabledChange = onSetWeatherEnabled,
                        onWeatherUseFahrenheitChange = onSetWeatherUseFahrenheit,
                        onSyncWeatherGps = onSyncWeatherGps,
                        onSyncWeatherCity = onSyncWeatherCity,
                        onResetLayout = onResetLayout,
                        onDismiss = onCloseSettings,
                        onKeyboardSoundProfileChange = onSetKeyboardSoundProfile,
                        onKeyboardKeyShapeChange = onSetKeyboardKeyShape,
                        onKeyboardLayoutModeChange = onSetKeyboardLayoutMode,
                        onCreateFolder = onCreateFolder,
                        onOpenWidgetPicker = onOpenWidgetPicker
                    )
                }

                // App Target & Icon Mappings Manager Modal
                if (uiState.isMappingsOpen) {
                    MappingsManagerSheet(
                        homeApps = uiState.homeApps,
                        dockApps = uiState.dockApps,
                        iconRenderMode = uiState.preferences.iconRenderMode,
                        iconOverrides = uiState.preferences.iconOverrides,
                        onReassignApp = onStartReassignSlot,
                        onOverrideIcon = onOpenIconOverridePicker,
                        onDismiss = onCloseMappings
                    )
                }

                // Reassign Slot Target App Picker
                val reassignRequest = uiState.reassignTargetSlot
                if (reassignRequest != null) {
                    TargetAppPickerSheet(
                        request = reassignRequest,
                        allApps = uiState.allApps,
                        preferences = uiState.preferences,
                        onSelectApp = onConfirmReassignSlot,
                        onDismiss = onCancelReassignSlot
                    )
                }

                // Per-App Icon Override Picker
                val iconTarget = uiState.iconOverrideTargetApp
                if (iconTarget != null) {
                    IconOverridePickerSheet(
                        app = iconTarget,
                        currentOverride = uiState.preferences.iconOverrides[iconTarget.uniqueKey],
                        onSelectOverride = { ov -> onSetAppIconOverride(iconTarget, ov) },
                        onDismiss = onCloseIconOverridePicker
                    )
                }

                // Open App Folder Modal Overlay
                val activeFolder = uiState.openFolderId?.let { id ->
                    uiState.preferences.homeFolders.firstOrNull { it.id == id }
                }
                if (activeFolder != null) {
                    val appMap = remember(uiState.allApps) { uiState.allApps.associateBy { it.uniqueKey } }
                    val resolvedApps = activeFolder.appKeys.mapNotNull { appMap[it] }
                    Sl8FolderOverlay(
                        folder = activeFolder,
                        folderApps = resolvedApps,
                        iconTone = uiState.preferences.iconTone,
                        iconRenderMode = uiState.preferences.iconRenderMode,
                        iconOverrides = uiState.preferences.iconOverrides,
                        glowingSlotKey = uiState.glowingSlotKey,
                        onAppTap = onAppTap,
                        onRenameFolder = { newName -> onRenameFolder(activeFolder.id, newName) },
                        onAddAppsClick = { onOpenFolderAddAppPicker(activeFolder.id) },
                        onRemoveAppFromFolder = { key -> onRemoveAppFromFolder(activeFolder.id, key) },
                        onDeleteFolder = { onDeleteFolder(activeFolder.id) },
                        onDismiss = onCloseFolder
                    )
                }

                // Assign App to Folder Picker (triggered from Context Menu)
                val folderAssignApp = uiState.folderAssignTargetApp
                if (folderAssignApp != null) {
                    Sl8FolderAssignSheet(
                        targetApp = folderAssignApp,
                        folders = uiState.preferences.homeFolders,
                        onSelectFolder = { folder -> onAssignAppToFolder(folder.id, folderAssignApp) },
                        onCreateNewFolderWithApp = { onCreateNewFolderWithApp(folderAssignApp) },
                        onDismiss = onCloseFolderAssignPicker
                    )
                }

                // Add/Toggle Installed Apps Inside Open Folder
                val addAppsFolder = uiState.folderAddAppTargetId?.let { id ->
                    uiState.preferences.homeFolders.firstOrNull { it.id == id }
                }
                if (addAppsFolder != null) {
                    Sl8FolderAddAppsSheet(
                        folder = addAppsFolder,
                        allApps = uiState.allApps,
                        onToggleApp = { app, currentlyInFolder ->
                            if (currentlyInFolder) {
                                onRemoveAppFromFolder(addAppsFolder.id, app.uniqueKey)
                            } else {
                                onAddAppToFolder(addAppsFolder.id, app)
                            }
                        },
                        onDismiss = onCloseFolderAddAppPicker
                    )
                }

                // Home Screen Widget Picker Modal
                if (uiState.isWidgetPickerOpen) {
                    Sl8WidgetPickerSheet(
                        providers = availableWidgets,
                        onSelectProvider = onSelectWidgetProvider,
                        onDismiss = onCloseWidgetPicker
                    )
                }

                // Default Launcher Setup & Customization Dialog when SL8 is not default launcher
                if (uiState.showDefaultLauncherDialog) {
                    Sl8DefaultLauncherDialog(
                        preferences = uiState.preferences,
                        isImeEnabled = uiState.isImeEnabled,
                        isImeDefault = uiState.isImeDefault,
                        isLockWallpaperActive = uiState.isLockWallpaperActive,
                        onIconRenderModeChange = onSetIconRenderMode,
                        onIconToneChange = onSetIconTone,
                        onGridColumnsChange = onSetGridColumns,
                        onGlowDurationChange = onSetGlowDuration,
                        onOpenOverrides = onOpenMappings,
                        onSetupSystemKeyboard = onSetupSystemKeyboard,
                        onSetLockscreenWallpaper = onSetLockscreenWallpaper,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onDismiss = onDismissDefaultDialog
                    )
                }

                // Futuristic SL8 Lockscreen Overlay with Unique Split-Shutter Unlock Animation
                if (uiState.isLocked) {
                    Sl8LockscreenOverlay(
                        telemetry = uiState.telemetry,
                        soundEnabled = uiState.preferences.keyboardSoundEnabled,
                        onUnlocked = onUnlockScreen
                    )
                }
            }
        }
    }
}
