package com.example.ui.screens

import android.appwidget.AppWidgetHostView
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvailableWidgetProvider
import com.example.model.AppIconOverride
import com.example.model.BatteryWidgetStyle
import com.example.model.ChargingAnimationStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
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
import com.example.model.LauncherUiState
import com.example.model.Sl8WallpaperPreset
import com.example.model.Sl8WidgetEntry
import com.example.model.SlotLocation
import com.example.ui.components.AppContextSheet
import com.example.ui.components.AppMatrixDrawer
import com.example.ui.components.CyberDock
import com.example.ui.components.GlowingAppIcon
import com.example.ui.components.HomeSettingsSheet
import com.example.ui.components.HudHeader
import com.example.ui.components.IconOverridePickerSheet
import com.example.ui.components.KeyboardSettingsSheet
import com.example.ui.components.MappingsManagerSheet
import com.example.ui.components.SingleColorGlyph
import com.example.ui.components.Sl8AnimatedWallpaperCanvas
import com.example.ui.components.Sl8ChargingAnimationOverlay
import com.example.ui.components.Sl8DefaultLauncherDialog
import com.example.ui.components.Sl8FolderAddAppsSheet
import com.example.ui.components.Sl8FolderAssignSheet
import com.example.ui.components.Sl8FolderOverlay
import com.example.ui.components.Sl8FolderTile
import com.example.ui.components.Sl8HapticEngine
import com.example.ui.components.Sl8HapticStrength
import com.example.ui.components.Sl8HomeWidgetCard
import com.example.ui.components.Sl8WidgetPickerSheet
import com.example.ui.components.TargetAppPickerSheet
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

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
    onOpenKeyboardSettings: () -> Unit = {},
    onCloseKeyboardSettings: () -> Unit = {},
    onExpandNotificationShade: () -> Unit = {},
    onMediaKey: (Int) -> Unit = {},
    onSetKeyboardSoundEnabled: (Boolean) -> Unit = {},
    onSetKeyboardHapticEnabled: (Boolean) -> Unit = {},
    onSetKeyboardHeightMode: (KeyboardHeightMode) -> Unit = {},
    onSetKeyboardAccentMode: (KeyboardAccentMode) -> Unit = {},
    onSetKeyboardFrostMode: (KeyboardFrostMode) -> Unit = {},
    onSetKeyboardFontStyle: (KeyboardFontStyle) -> Unit = {},
    onSetKeyboardHapticLevel: (KeyboardHapticLevel) -> Unit = {},
    onSetKeyboardShowNumberRow: (Boolean) -> Unit = {},
    onSetKeyboardSuggestionsEnabled: (Boolean) -> Unit = {},
    onSetKeyboardSpellCheckEnabled: (Boolean) -> Unit = {},
    onSetClockFontStyle: (ClockFontStyle) -> Unit = {},
    onSetClockToneMode: (ClockToneMode) -> Unit = {},
    onSetClockScaleMode: (ClockScaleMode) -> Unit = {},
    onSetClockUse24Hour: (Boolean) -> Unit = {},
    onSetClockShowDate: (Boolean) -> Unit = {},
    onSetClockShowSecondsBar: (Boolean) -> Unit = {},
    onReplaceSearchWord: (String) -> Unit = {},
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
    onCycleKeyboardLayoutMode: () -> Unit = {},
    onSetKeyboardKeyPressBehavior: (KeyboardKeyPressBehavior) -> Unit = {},
    onSetKeyboardEnterKeyMode: (KeyboardEnterKeyMode) -> Unit = {},
    onSetBatteryWidgetEnabled: (Boolean) -> Unit = {},
    onSetBatteryWidgetStyle: (BatteryWidgetStyle) -> Unit = {},
    onSetBatteryWidgetShowStatus: (Boolean) -> Unit = {},
    canUninstallApp: (InstalledApp) -> Boolean = { true },
    onUninstallApp: (InstalledApp) -> Unit = {},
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
    onSwapHomeApps: (InstalledApp, InstalledApp) -> Unit = { _, _ -> },
    onMergeAppsIntoFolder: (InstalledApp, InstalledApp) -> Unit = { _, _ -> },
    onMoveAppIntoFolder: (InstalledApp, String) -> Unit = { _, _ -> },
    availableWidgets: List<AvailableWidgetProvider> = emptyList(),
    onOpenWidgetPicker: () -> Unit = {},
    onCloseWidgetPicker: () -> Unit = {},
    onSelectWidgetProvider: (AvailableWidgetProvider) -> Unit = {},
    onResizeWidget: (Int) -> Unit = {},
    onRemoveWidget: (Int) -> Unit = {},
    widgetHostViewFactory: ((Sl8WidgetEntry) -> AppWidgetHostView?)? = null,
    onSetKeyboardPrecisionTyping: (Boolean) -> Unit = {},
    onAddCustomDictionaryWord: (String) -> Unit = {},
    onRemoveCustomDictionaryWord: (String) -> Unit = {},
    onClearCustomDictionary: () -> Unit = {},
    onSetChargingAnimationEnabled: (Boolean) -> Unit = {},
    onSetChargingAnimationStyle: (ChargingAnimationStyle) -> Unit = {},
    onSetChargingAnimationDurationSec: (Int) -> Unit = {},
    onPreviewChargingAnimation: () -> Unit = {},
    onDismissChargingAnimation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val activeWallpaperPreset = (uiState as? LauncherUiState.Ready)?.preferences?.wallpaperPreset
        ?: Sl8WallpaperPreset.OBSIDIAN_HORIZON
    val useSystemWallpaper = activeWallpaperPreset == Sl8WallpaperPreset.SYSTEM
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
            .background(if (useSystemWallpaper) Color.Transparent else sl8Colors.background)
    ) {
        // Futuristic Cyber Wallpaper Layer (Custom Photo / Preinstalled Live Animation / Preinstalled Static Art)
        val bitmapToRender = customWallpaperBitmap
        when {
            useSystemWallpaper -> Unit
            bitmapToRender != null -> {
                Image(
                    bitmap = bitmapToRender,
                    contentDescription = stringResource(R.string.cd_backdrop),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_wallpaper_image")
                )
            }
            activeWallpaperPreset.isAnimated -> {
                Sl8AnimatedWallpaperCanvas(
                    preset = activeWallpaperPreset,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val presetRes = when (activeWallpaperPreset) {
                    Sl8WallpaperPreset.CYBER_GRID -> R.drawable.sl8_wall_grid_1794786497496
                    Sl8WallpaperPreset.ORBITAL_VOID -> R.drawable.sl8_wall_orbital_1794786498097
                    Sl8WallpaperPreset.MONOLITH_MESH -> R.drawable.sl8_wall_monolith_1794786498633
                    else -> R.drawable.img_sl8_backdrop_1794664369862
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
        }

        // High-contrast scrim ensuring crisp readability for white/cyan cyber HUD
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            sl8Colors.background.copy(alpha = if (useSystemWallpaper) 0.22f else 0.78f),
                            Color.Transparent,
                            sl8Colors.background.copy(alpha = if (useSystemWallpaper) 0.12f else 0.56f),
                            sl8Colors.background.copy(alpha = if (useSystemWallpaper) 0.35f else 0.92f)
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
                        color = themeAccent,
                        trackColor = sl8Colors.onSurfaceVariant.copy(alpha = 0.2f),
                        strokeWidth = 2.dp
                    )
                }
            }

            is LauncherUiState.Ready -> {
                val context = LocalContext.current
                val view = LocalView.current
                val density = LocalDensity.current
                val hapticEngine = remember(context) { Sl8HapticEngine.getInstance(context) }
                val longPressLabel = stringResource(R.string.cd_home_long_press_settings)

                // Drag-and-Drop Folder Creation State
                var rootOrigin by remember { mutableStateOf(Offset.Zero) }
                val appBoundsMap = remember { mutableStateMapOf<String, Rect>() }
                val folderBoundsMap = remember { mutableStateMapOf<String, Rect>() }
                var draggedApp by remember { mutableStateOf<InstalledApp?>(null) }
                var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
                var dragStartRoot by remember { mutableStateOf(Offset.Zero) }
                var hoveredTargetAppKey by remember { mutableStateOf<String?>(null) }
                var hoveredTargetFolderId by remember { mutableStateOf<String?>(null) }

                var depthTouchApp by remember { mutableStateOf<InstalledApp?>(null) }
                var dragStartedAt by remember { mutableStateOf(0L) }
                var folderHoverReady by remember { mutableStateOf(false) }
                LaunchedEffect(hoveredTargetAppKey, draggedApp) {
                    folderHoverReady = false
                    if (hoveredTargetAppKey != null && draggedApp != null) {
                        kotlinx.coroutines.delay(900)
                        folderHoverReady = true
                    }
                }
                val latestOnSwapHomeApps by rememberUpdatedState(onSwapHomeApps)
                val latestHomeApps by rememberUpdatedState(uiState.homeApps)
                val latestOnMergeApps by rememberUpdatedState(onMergeAppsIntoFolder)
                val latestOnMoveToFolder by rememberUpdatedState(onMoveAppIntoFolder)
                val latestOnAppLongPress by rememberUpdatedState(onAppLongPress)
                val latestOnOpenDrawer by rememberUpdatedState(onOpenDrawer)
                val latestMediaApps by rememberUpdatedState(uiState.allApps)
                val latestLaunchMedia by rememberUpdatedState(onLaunchImmediate)
                val latestOnExpandNotifications by rememberUpdatedState(onExpandNotificationShade)

                fun resolveHoverTarget(sourceKey: String, pointerRoot: Offset) {
                    val folderHit = folderBoundsMap.entries.firstOrNull { (_, rect) ->
                        rect.inflate(10f).contains(pointerRoot)
                    }?.key
                    if (folderHit != null) {
                        hoveredTargetFolderId = folderHit
                        hoveredTargetAppKey = null
                        return
                    }
                    val appHit = appBoundsMap.entries.firstOrNull { (key, rect) ->
                        key != sourceKey && rect.inflate(10f).contains(pointerRoot)
                    }?.key
                    hoveredTargetFolderId = null
                    if (hoveredTargetAppKey != appHit) folderHoverReady = false
                    hoveredTargetAppKey = appHit
                }

                val dragDistanceThresholdPx = with(density) { 18.dp.toPx() }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            rootOrigin = coords.positionInRoot()
                        }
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
                            var cumulativeDragX = 0f
                            var cumulativeDragY = 0f
                            var gestureDispatched = false
                            detectDragGestures(
                                onDragStart = {
                                    cumulativeDragX = 0f
                                    cumulativeDragY = 0f
                                    gestureDispatched = false
                                },
                                onDrag = { _, dragAmount ->
                                    if (draggedApp != null || gestureDispatched) return@detectDragGestures
                                    cumulativeDragX += dragAmount.x
                                    cumulativeDragY += dragAmount.y
                                    if (cumulativeDragX < -44f && abs(cumulativeDragX) > abs(cumulativeDragY)) {
                                        gestureDispatched = true
                                        latestOnOpenDrawer(false)
                                    } else if (cumulativeDragX > 44f && abs(cumulativeDragX) > abs(cumulativeDragY)) {
                                        gestureDispatched = true
                                        val media = latestMediaApps.firstOrNull { it.label.contains("ZHD2", ignoreCase = true) }
                                        if (media != null) latestLaunchMedia(media)
                                        else android.widget.Toast.makeText(context, "ZHD2 is not installed", android.widget.Toast.LENGTH_SHORT).show()
                                    } else if (cumulativeDragY > 44f && abs(cumulativeDragY) > abs(cumulativeDragX)) {
                                        gestureDispatched = true
                                        latestOnExpandNotifications()
                                    }
                                }
                            )
                        }
                        .testTag("home_long_press_surface"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val homeMaxWidth = when {
                        maxWidth >= 840.dp -> 1080.dp
                        maxWidth >= 600.dp -> 820.dp
                        else -> 680.dp
                    }
                    Column(
                        modifier = Modifier
                            .widthIn(max = homeMaxWidth)
                            .fillMaxSize()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                    ) {
                        HudHeader(
                            telemetry = uiState.telemetry,
                            preferences = uiState.preferences,
                            isWeatherLoading = uiState.isWeatherLoading,
                            onWeatherClick = onWeatherClick,
                            onMediaKey = onMediaKey
                        )

                        val inscription = com.example.ui.theme.LocalSl8Personalization.current?.inscription.orEmpty()
                        if (inscription.isNotBlank()) {
                            Text(text = inscription, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        // Drag-and-Drop Folder Status Banner
                        if (draggedApp != null) {
                            val bannerText = when {
                                hoveredTargetFolderId != null -> stringResource(R.string.drag_hint_add_folder)
                                hoveredTargetAppKey != null && folderHoverReady -> stringResource(R.string.drag_hint_create_folder)
                                hoveredTargetAppKey != null -> "Release to swap • Hold to create folder"
                                else -> stringResource(R.string.drag_hint_release_options)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .background(themeAccent.copy(alpha = 0.15f), RectangleShape)
                                    .border(1.dp, themeAccent, RectangleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("drag_folder_hint_banner"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = bannerText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = themeAccent
                                )
                            }
                        }

                        // Main Sharp Rectangular Home Grid (Widgets + Folders + Draggable Apps)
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
                                        tint = themeAccent.copy(alpha = 0.65f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.home_empty_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sl8Colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.home_empty_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = sl8Colors.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(uiState.preferences.gridColumns),
                                    contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.onGloballyPositioned { coords ->
                                                    folderBoundsMap[folder.id] = coords.boundsInRoot()
                                                }
                                            ) {
                                                Sl8FolderTile(
                                                    folder = folder,
                                                    previewApps = folderPreviewApps,
                                                    iconTone = uiState.preferences.iconTone,
                                                    iconRenderMode = uiState.preferences.iconRenderMode,
                                                    iconOverrides = uiState.preferences.iconOverrides,
                                                    isDropTarget = hoveredTargetFolderId == folder.id,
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
                                        var itemOriginRoot by remember(app.uniqueKey) { mutableStateOf(Offset.Zero) }
                                        val isThisDragged = draggedApp?.uniqueKey == app.uniqueKey
                                        val isThisDropTarget = hoveredTargetAppKey == app.uniqueKey

                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .onGloballyPositioned { coords ->
                                                    val rect = coords.boundsInRoot()
                                                    appBoundsMap[app.uniqueKey] = rect
                                                    itemOriginRoot = coords.positionInRoot()
                                                }
                                                .pointerInput(app.uniqueKey) {
                                                    detectTapGestures(
                                                        onTap = { onAppTap(app, slotKey) }
                                                    )
                                                }
                                                .pointerInput(app.uniqueKey) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = { localOffset ->
                                                            hapticEngine.trigger(Sl8HapticStrength.KEY_ACTION, view)
                                                            val startRoot = itemOriginRoot + localOffset
                                                            dragStartedAt = android.os.SystemClock.uptimeMillis()
                                                            depthTouchApp = null
                                                            draggedApp = app
                                                            dragStartRoot = startRoot
                                                            dragPointerRoot = startRoot
                                                            hoveredTargetAppKey = null
                                                            hoveredTargetFolderId = null
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPointerRoot += dragAmount
                                                            resolveHoverTarget(app.uniqueKey, dragPointerRoot)
                                                        },
                                                        onDragCancel = {
                                                            draggedApp = null
                                                            hoveredTargetAppKey = null
                                                            hoveredTargetFolderId = null
                                                        },
                                                        onDragEnd = {
                                                            val currentDragged = draggedApp
                                                            val targetFolderId = hoveredTargetFolderId
                                                            val targetAppKey = hoveredTargetAppKey
                                                            val createFolder = folderHoverReady
                                                            val travel = hypot(
                                                                (dragPointerRoot.x - dragStartRoot.x).toDouble(),
                                                                (dragPointerRoot.y - dragStartRoot.y).toDouble()
                                                            ).toFloat()

                                                            draggedApp = null
                                                            hoveredTargetAppKey = null
                                                            hoveredTargetFolderId = null

                                                            if (currentDragged != null) {
                                                                when {
                                                                    targetFolderId != null -> {
                                                                        latestOnMoveToFolder(currentDragged, targetFolderId)
                                                                    }
                                                                    targetAppKey != null -> {
                                                                        val targetApp = latestHomeApps.firstOrNull {
                                                                            it.uniqueKey == targetAppKey
                                                                        }
                                                                        if (targetApp != null) {
                                                                            if (createFolder) latestOnMergeApps(currentDragged, targetApp)
                                                                            else latestOnSwapHomeApps(currentDragged, targetApp)
                                                                        }
                                                                    }
                                                                    travel < dragDistanceThresholdPx -> {
                                                                        if (android.os.SystemClock.uptimeMillis() - dragStartedAt >= 400L) {
                                                                            latestOnAppLongPress(currentDragged, SlotLocation.HOME)
                                                                        } else {
                                                                            depthTouchApp = currentDragged
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                        ) {
                                            GlowingAppIcon(
                                                app = app,
                                                iconTone = uiState.preferences.iconTone,
                                                iconRenderMode = uiState.preferences.iconRenderMode,
                                                iconOverride = uiState.preferences.iconOverrides[app.uniqueKey],
                                                isGlowing = uiState.glowingSlotKey == slotKey,
                                                isDropTarget = isThisDropTarget,
                                                isBeingDragged = isThisDragged,
                                                enableCombinedClick = false,
                                                onTap = { onAppTap(app, slotKey) },
                                                onLongPress = { onAppLongPress(app, SlotLocation.HOME) },
                                                modifier = Modifier.semantics {
                                                    onClick {
                                                        onAppTap(app, slotKey)
                                                        true
                                                    }
                                                    onLongClick {
                                                        onAppLongPress(app, SlotLocation.HOME)
                                                        true
                                                    }
                                                },
                                                testTag = "home_icon_${app.packageName}"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Sharp Rectangular Floating Cyber Dock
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

                    // Right-Edge Cyber Pull Handle for All Apps Drawer (sits cleanly inside 16dp right gutter)
                    val rightEdgeDesc = stringResource(R.string.cd_right_edge_drawer_handle)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 110.dp)
                            .width(16.dp)
                            .height(96.dp)
                            .semantics { contentDescription = rightEdgeDesc }
                            .clickable { onOpenDrawer(false) }
                            .pointerInput(Unit) {
                                var dragX = 0f
                                var dispatched = false
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        dragX = 0f
                                        dispatched = false
                                    },
                                    onHorizontalDrag = { _, amount ->
                                        if (dispatched) return@detectHorizontalDragGestures
                                        dragX += amount
                                        if (dragX < -24f) {
                                            dispatched = true
                                            latestOnOpenDrawer(false)
                                        }
                                    }
                                )
                            }
                            .testTag("home_right_drawer_edge_handle"),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(64.dp)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            themeAccent.copy(alpha = 0.85f),
                                            sl8Colors.onSurface.copy(alpha = 0.80f),
                                            themeAccent.copy(alpha = 0.85f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = RectangleShape
                                )
                        )
                    }

                    // Floating Drag Ghost Tile Overlay following the finger during Drag-and-Drop
                    val activeDrag = draggedApp
                    if (activeDrag != null) {
                        val ghostHalfPx = with(density) { 33.dp.toPx() }
                        val localPos = dragPointerRoot - rootOrigin
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset {
                                    IntOffset(
                                        x = (localPos.x - ghostHalfPx).roundToInt(),
                                        y = (localPos.y - ghostHalfPx).roundToInt()
                                    )
                                }
                                .size(66.dp)
                                .background(sl8Colors.surfaceVariant.copy(alpha = 0.92f), RectangleShape)
                                .border(1.5.dp, themeAccent, RectangleShape)
                                .testTag("drag_ghost_tile"),
                            contentAlignment = Alignment.Center
                        ) {
                            SingleColorGlyph(
                                app = activeDrag,
                                tint = themeAccent,
                                iconRenderMode = uiState.preferences.iconRenderMode,
                                iconOverride = uiState.preferences.iconOverrides[activeDrag.uniqueKey],
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                depthTouchApp?.let { app ->
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { depthTouchApp = null },
                        title = { Text(app.label) },
                        text = {
                            Column {
                                androidx.compose.material3.TextButton(onClick = {
                                    depthTouchApp = null
                                    onLaunchImmediate(app)
                                }) { Text("Open application") }
                                androidx.compose.material3.TextButton(onClick = {
                                    depthTouchApp = null
                                    onOpenAppInfo(app)
                                }) { Text("Application info") }
                                androidx.compose.material3.TextButton(onClick = {
                                    depthTouchApp = null
                                    onAppLongPress(app, SlotLocation.HOME)
                                }) { Text("Manage application") }
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(onClick = { depthTouchApp = null }) { Text("Close") }
                        }
                    )
                }

                // All-Apps Matrix Drawer Overlay with Floating Transparent Glass Cyber Keyboard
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
                    onReplaceSearchWord = onReplaceSearchWord,
                    onAddDictionaryWord = onAddCustomDictionaryWord,
                    onOpenKeyboardSettings = onOpenKeyboardSettings,
                    onCycleKeyboardLayout = onCycleKeyboardLayoutMode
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
                        onAddToFolder = { onOpenFolderAssignPicker(contextApp) },
                        canUninstall = canUninstallApp(contextApp),
                        onUninstallApp = { onUninstallApp(contextApp) }
                    )
                }

                // Independent Homescreen Settings Modal
                if (uiState.isSettingsOpen) {
                    HomeSettingsSheet(
                        preferences = uiState.preferences,
                        isDefaultLauncher = uiState.isDefaultLauncher,
                        onIconToneChange = onSetIconTone,
                        onIconRenderModeChange = onSetIconRenderMode,
                        onGridColumnsChange = onSetGridColumns,
                        onGlowDurationChange = onSetGlowDuration,
                        onClockFontStyleChange = onSetClockFontStyle,
                        onClockToneModeChange = onSetClockToneMode,
                        onClockScaleModeChange = onSetClockScaleMode,
                        onClockUse24HourChange = onSetClockUse24Hour,
                        onClockShowDateChange = onSetClockShowDate,
                        onClockShowSecondsBarChange = onSetClockShowSecondsBar,
                        onWallpaperPresetChange = onSetWallpaperPreset,
                        onPickCustomWallpaper = onPickCustomWallpaper,
                        onWeatherEnabledChange = onSetWeatherEnabled,
                        onWeatherUseFahrenheitChange = onSetWeatherUseFahrenheit,
                        onSyncWeatherGps = onSyncWeatherGps,
                        onSyncWeatherCity = onSyncWeatherCity,
                        onBatteryWidgetEnabledChange = onSetBatteryWidgetEnabled,
                        onBatteryWidgetStyleChange = onSetBatteryWidgetStyle,
                        onBatteryWidgetShowStatusChange = onSetBatteryWidgetShowStatus,
                        onChargingAnimationEnabledChange = onSetChargingAnimationEnabled,
                        onChargingAnimationStyleChange = onSetChargingAnimationStyle,
                        onChargingAnimationDurationChange = onSetChargingAnimationDurationSec,
                        onPreviewChargingAnimation = onPreviewChargingAnimation,
                        onCreateFolder = onCreateFolder,
                        onOpenWidgetPicker = onOpenWidgetPicker,
                        onOpenMappings = onOpenMappings,
                        onOpenKeyboardSettings = onOpenKeyboardSettings,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onResetLayout = onResetLayout,
                        onDismiss = onCloseSettings
                    )
                }

                // Independent Keyboard Settings Modal
                if (uiState.isKeyboardSettingsOpen) {
                    KeyboardSettingsSheet(
                        preferences = uiState.preferences,
                        isImeEnabled = uiState.isImeEnabled,
                        isImeDefault = uiState.isImeDefault,
                        onSetupSystemKeyboard = onSetupSystemKeyboard,
                        onKeyboardLayoutModeChange = onSetKeyboardLayoutMode,
                        onKeyboardFrostModeChange = onSetKeyboardFrostMode,
                        onKeyboardAccentModeChange = onSetKeyboardAccentMode,
                        onKeyboardKeyShapeChange = onSetKeyboardKeyShape,
                        onKeyboardHeightModeChange = onSetKeyboardHeightMode,
                        onKeyboardFontStyleChange = onSetKeyboardFontStyle,
                        onKeyboardShowNumberRowChange = onSetKeyboardShowNumberRow,
                        onKeyboardSoundChange = onSetKeyboardSoundEnabled,
                        onKeyboardSoundProfileChange = onSetKeyboardSoundProfile,
                        onKeyboardHapticChange = onSetKeyboardHapticEnabled,
                        onKeyboardHapticLevelChange = onSetKeyboardHapticLevel,
                        onKeyboardSwipeEnabledChange = onSetKeyboardSwipeEnabled,
                        onKeyboardSuggestionsEnabledChange = onSetKeyboardSuggestionsEnabled,
                        onKeyboardSpellCheckEnabledChange = onSetKeyboardSpellCheckEnabled,
                        onKeyboardKeyPressBehaviorChange = onSetKeyboardKeyPressBehavior,
                        onKeyboardEnterKeyModeChange = onSetKeyboardEnterKeyMode,
                        onKeyboardPrecisionTypingChange = onSetKeyboardPrecisionTyping,
                        onAddCustomDictionaryWord = onAddCustomDictionaryWord,
                        onRemoveCustomDictionaryWord = onRemoveCustomDictionaryWord,
                        onClearCustomDictionary = onClearCustomDictionary,
                        onDismiss = onCloseKeyboardSettings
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

                // Assign App to Folder Picker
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

                // Default Launcher Setup Dialog when SL8 is not default launcher
                if (uiState.showDefaultLauncherDialog) {
                    Sl8DefaultLauncherDialog(
                        preferences = uiState.preferences,
                        isImeEnabled = uiState.isImeEnabled,
                        isImeDefault = uiState.isImeDefault,
                        onIconRenderModeChange = onSetIconRenderMode,
                        onIconToneChange = onSetIconTone,
                        onGridColumnsChange = onSetGridColumns,
                        onGlowDurationChange = onSetGlowDuration,
                        onOpenOverrides = onOpenMappings,
                        onSetupSystemKeyboard = onSetupSystemKeyboard,
                        onSetDefaultLauncher = onSetDefaultLauncher,
                        onDismiss = onDismissDefaultDialog
                    )
                }

                // Custom Cyber Charging Animation Overlay (plug-in or live preview)
                Sl8ChargingAnimationOverlay(
                    visible = uiState.showChargingAnimation,
                    batteryPercent = uiState.telemetry.batteryPercent,
                    powerSourceLabel = uiState.telemetry.powerSourceLabel,
                    style = uiState.preferences.chargingAnimationStyle,
                    durationSec = uiState.preferences.chargingAnimationDurationSec,
                    onDismiss = onDismissChargingAnimation
                )
            }
        }
    }
}
