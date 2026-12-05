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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppIconOverride
import com.example.model.GlyphCategory
import com.example.model.IconOverrideType
import com.example.model.IconRenderMode
import com.example.model.InstalledApp
import com.example.model.LauncherPreferences
import com.example.model.ReassignRequest
import com.example.model.Sl8WallpaperPreset
import com.example.model.SlotLocation
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver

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
    onAddToFolder: () -> Unit = {},
    canUninstall: Boolean = false,
    onUninstallApp: () -> Unit = {}
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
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
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(sl8Colors.surfaceVariant, RectangleShape)
                        .border(0.85.dp, sl8Colors.primary.copy(alpha = 0.65f), RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    SingleColorGlyph(
                        app = app,
                        tint = sl8Colors.primary,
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
                        color = sl8Colors.onSurface
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = sl8Colors.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(10.dp))

            SheetActionRow(
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                label = stringResource(R.string.action_launch_now),
                accent = sl8Colors.primary,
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
                accent = sl8Colors.primary,
                onClick = onAddToFolder,
                testTag = "context_add_to_folder"
            )
            SheetActionRow(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.action_app_info),
                onClick = onOpenAppInfo,
                testTag = "context_app_info"
            )
            if (canUninstall) {
                HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)
                SheetActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = stringResource(R.string.action_uninstall_app),
                    accent = sl8Colors.onSurface,
                    onClick = onUninstallApp,
                    testTag = "context_uninstall_app"
                )
            }
        }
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
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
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
                .heightIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.mappings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = sl8Colors.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.mappings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = sl8Colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)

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
                            .background(sl8Colors.surfaceVariant, RectangleShape)
                            .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(sl8Colors.surface, RectangleShape)
                                .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            SingleColorGlyph(
                                app = app,
                                tint = sl8Colors.primary,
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
                                color = sl8Colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = sl8Colors.onSurfaceVariant,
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
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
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
        shape = RectangleShape,
        containerColor = sl8Colors.surface,
        contentColor = sl8Colors.onSurface,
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
                    color = sl8Colors.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Replacing ${request.location.name} slot: ${request.currentApp.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = sl8Colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .background(sl8Colors.surfaceVariant, RectangleShape)
                        .border(
                            width = if (keyboardVisible) 1.dp else 0.75.dp,
                            color = if (keyboardVisible) sl8Colors.primary else sl8Colors.outlineVariant,
                            shape = RectangleShape
                        )
                        .clickable { keyboardVisible = true }
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = sl8Colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = filter.ifEmpty { stringResource(R.string.drawer_search_placeholder) },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (filter.isEmpty()) sl8Colors.onSurfaceVariant.copy(alpha = 0.6f) else sl8Colors.onSurface,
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
                                tint = sl8Colors.onSurfaceVariant,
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
                            tint = if (keyboardVisible) sl8Colors.primary else sl8Colors.onSurfaceVariant,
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
                                .background(sl8Colors.surfaceVariant, RectangleShape)
                                .border(
                                    width = if (candidate.uniqueKey == request.currentApp.uniqueKey) 1.dp else 0.75.dp,
                                    color = if (candidate.uniqueKey == request.currentApp.uniqueKey) sl8Colors.primary else sl8Colors.outlineVariant,
                                    shape = RectangleShape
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
                                    tint = sl8Colors.onSurface,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = candidate.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sl8Colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = candidate.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sl8Colors.onSurfaceVariant,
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
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glyphOptions = remember {
        GlyphCategory.entries.filter { it != GlyphCategory.CUSTOM_EXTRACTED }
    }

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
                .heightIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.icon_override_title),
                style = MaterialTheme.typography.headlineSmall,
                color = sl8Colors.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${app.label} (${app.packageName})",
                style = MaterialTheme.typography.labelSmall,
                color = sl8Colors.onSurfaceVariant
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
                    label = "STANDARD",
                    selected = currentOverride?.type == IconOverrideType.DEFAULT_ORIGINAL,
                    onClick = { onSelectOverride(AppIconOverride(IconOverrideType.DEFAULT_ORIGINAL)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)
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
                    Box(
                        modifier = Modifier
                            .height(58.dp)
                            .background(if (isSelected) sl8Colors.primaryContainer else sl8Colors.surfaceVariant, RectangleShape)
                            .border(
                                width = if (isSelected) 1.2.dp else 0.75.dp,
                                color = if (isSelected) sl8Colors.primary else sl8Colors.outlineVariant,
                                shape = RectangleShape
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
                            tint = if (isSelected) sl8Colors.primary else sl8Colors.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Shared Cyber Settings UI Primitives ---

@Composable
internal fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RectangleShape)
            .background(sl8Colors.surfaceVariant.copy(alpha = 0.78f))
            .border(0.85.dp, sl8Colors.outlineVariant, RectangleShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(sl8Colors.primaryContainer, RectangleShape)
                    .border(0.75.dp, sl8Colors.primary.copy(alpha = 0.65f), RectangleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = sl8Colors.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    letterSpacing = 1.2.sp
                ),
                color = sl8Colors.primary
            )
        }
        HorizontalDivider(color = sl8Colors.outlineVariant.copy(alpha = 0.55f), thickness = 0.75.dp)
        content()
    }
}

@Composable
internal fun SettingSubGroupLabel(text: String) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = sl8Colors.onSurfaceVariant
    )
}

@Composable
internal fun Sl8MiniActionButton(
    label: String,
    onClick: () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(36.dp)
            .background(sl8Colors.primaryContainer, RectangleShape)
            .border(0.75.dp, sl8Colors.primary.copy(alpha = 0.65f), RectangleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = sl8Colors.primary
        )
    }
}

@Composable
internal fun Sl8OptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RectangleShape)
            .background(if (selected) sl8Colors.primaryContainer else sl8Colors.surface)
            .border(
                width = if (selected) 1.25.dp else 0.75.dp,
                color = if (selected) sl8Colors.primary else sl8Colors.outlineVariant,
                shape = RectangleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) sl8Colors.primary else sl8Colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun SheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    accent: Color = CyberWhite,
    badgeText: String? = null
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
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
                    .background(sl8Colors.primaryContainer, RectangleShape)
                    .border(0.75.dp, sl8Colors.primary.copy(alpha = 0.65f), RectangleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = sl8Colors.primary
                )
            }
        }
    }
}

@Composable
internal fun SheetSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    icon: ImageVector? = null
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 6.dp, vertical = 4.dp)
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
                    tint = if (checked) sl8Colors.primary else sl8Colors.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (checked) sl8Colors.onSurface else sl8Colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = sl8Colors.background,
                checkedTrackColor = sl8Colors.primary,
                checkedBorderColor = sl8Colors.primary,
                uncheckedThumbColor = sl8Colors.onSurfaceVariant,
                uncheckedTrackColor = sl8Colors.surface,
                uncheckedBorderColor = sl8Colors.outlineVariant
            )
        )
    }
}

@Composable
internal fun WallpaperPresetThumb(
    label: String,
    drawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(78.dp)
            .clip(RectangleShape)
            .background(sl8Colors.background)
            .border(
                width = if (selected) 1.5.dp else 0.75.dp,
                color = if (selected) sl8Colors.primary else sl8Colors.outlineVariant,
                shape = RectangleShape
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
                .background(sl8Colors.background.copy(alpha = 0.78f))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.5.sp,
                color = if (selected) sl8Colors.primary else sl8Colors.secondary,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun AnimatedWallpaperPresetThumb(
    label: String,
    preset: Sl8WallpaperPreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RectangleShape)
            .background(sl8Colors.background)
            .border(
                width = if (selected) 1.5.dp else 0.75.dp,
                color = if (selected) sl8Colors.primary else sl8Colors.outlineVariant,
                shape = RectangleShape
            )
            .clickable(onClick = onClick)
    ) {
        Sl8AnimatedWallpaperCanvas(
            preset = preset,
            isThumbnail = true,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .background(sl8Colors.background.copy(alpha = 0.82f), RectangleShape)
                .border(0.6.dp, sl8Colors.primary.copy(alpha = 0.75f), RectangleShape)
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 7.5.sp,
                color = sl8Colors.primary,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(sl8Colors.background.copy(alpha = 0.80f))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.5.sp,
                color = if (selected) sl8Colors.primary else sl8Colors.secondary,
                maxLines = 1
            )
        }
    }
}
