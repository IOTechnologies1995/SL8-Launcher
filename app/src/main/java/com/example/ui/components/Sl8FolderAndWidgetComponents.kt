package com.example.ui.components

import android.appwidget.AppWidgetHostView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AvailableWidgetProvider
import com.example.model.AppIconOverride
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.model.Sl8AppFolder
import com.example.model.Sl8WidgetEntry
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Sl8FolderTile(
    folder: Sl8AppFolder,
    previewApps: List<InstalledApp>,
    iconTone: IconToneMode,
    iconRenderMode: IconRenderMode,
    iconOverrides: Map<String, AppIconOverride>,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 62.dp,
    isDropTarget: Boolean = false
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val desc = stringResource(R.string.cd_open_folder, folder.name)
    val tint = if (iconTone == IconToneMode.CYAN) sl8Colors.primary else sl8Colors.onSurface
    val borderColor by animateColorAsState(
        targetValue = if (isDropTarget) sl8Colors.onPrimaryContainer else sl8Colors.primary.copy(alpha = 0.65f),
        animationSpec = tween(120),
        label = "folder_drop_border"
    )

    Box(
        modifier = modifier.size(tileSize + 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .minimumInteractiveComponentSize()
                .graphicsLayer {
                    val s = if (isDropTarget) 1.09f else 1f
                    scaleX = s
                    scaleY = s
                }
                .clip(RectangleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDropTarget) sl8Colors.primary.copy(alpha = 0.25f) else sl8Colors.surfaceVariant.copy(alpha = 0.88f),
                            sl8Colors.surface.copy(alpha = 0.90f)
                        )
                    )
                )
                .border(if (isDropTarget) 1.8.dp else 1.dp, borderColor, RectangleShape)
                .semantics { contentDescription = desc }
                .testTag("home_folder_${folder.id}")
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = sl8Colors.primary),
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTap()
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTap()
                    }
                )
                .padding(7.dp),
            contentAlignment = Alignment.Center
        ) {
            if (previewApps.isEmpty()) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = sl8Colors.primary,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                val miniApps = previewApps.take(4)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (rowIdx in 0 until 2) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (colIdx in 0 until 2) {
                                val app = miniApps.getOrNull(rowIdx * 2 + colIdx)
                                if (app != null) {
                                    SingleColorGlyph(
                                        app = app,
                                        tint = tint,
                                        iconRenderMode = iconRenderMode,
                                        iconOverride = iconOverrides[app.uniqueKey],
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .border(0.5.dp, sl8Colors.outlineVariant.copy(alpha = 0.45f), RectangleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sharp cyan square corner indicator
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(5.dp)
                    .background(sl8Colors.primary, RectangleShape)
            )
        }
    }
}

@Composable
fun Sl8FolderOverlay(
    folder: Sl8AppFolder,
    folderApps: List<InstalledApp>,
    iconTone: IconToneMode,
    iconRenderMode: IconRenderMode,
    iconOverrides: Map<String, AppIconOverride>,
    glowingSlotKey: String?,
    onAppTap: (InstalledApp, String) -> Unit,
    onRenameFolder: (String) -> Unit,
    onAddAppsClick: () -> Unit,
    onRemoveAppFromFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onDismiss: () -> Unit
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    var nameDraft by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    var isEditing by remember(folder.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(sl8Colors.background.copy(alpha = 0.76f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .clip(RectangleShape)
                    .background(sl8Colors.surface.copy(alpha = 0.96f))
                    .border(1.dp, sl8Colors.primary.copy(alpha = 0.75f), RectangleShape)
                    .clickable(enabled = false) {}
                    .padding(18.dp)
                    .testTag("sl8_folder_overlay"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Folder,
                        contentDescription = null,
                        tint = sl8Colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { updated ->
                            nameDraft = updated.take(24)
                            onRenameFolder(nameDraft)
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.folder_rename_hint),
                                style = MaterialTheme.typography.titleMedium,
                                color = sl8Colors.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        singleLine = true,
                        shape = RectangleShape,
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = sl8Colors.onSurface),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = sl8Colors.primary,
                            unfocusedBorderColor = sl8Colors.outlineVariant,
                            cursorColor = sl8Colors.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("folder_name_input")
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("folder_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_folder),
                            tint = sl8Colors.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FolderActionPill(
                        icon = Icons.Outlined.Add,
                        label = stringResource(R.string.folder_add_app),
                        highlighted = true,
                        onClick = onAddAppsClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("folder_add_app_button")
                    )
                    FolderActionPill(
                        icon = if (isEditing) Icons.Outlined.Check else Icons.Outlined.Edit,
                        label = stringResource(
                            if (isEditing) R.string.folder_done_toggle else R.string.folder_edit_toggle
                        ),
                        highlighted = isEditing,
                        onClick = { isEditing = !isEditing },
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("folder_edit_toggle_button")
                    )
                    FolderActionPill(
                        icon = Icons.Outlined.DeleteOutline,
                        label = stringResource(R.string.folder_delete),
                        highlighted = false,
                        onClick = onDeleteFolder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("folder_delete_button")
                    )
                }

                HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)

                if (folderApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = null,
                            tint = sl8Colors.primary.copy(alpha = 0.65f),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.folder_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = sl8Colors.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.folder_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = sl8Colors.onSurfaceVariant
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .testTag("folder_apps_grid")
                    ) {
                        items(
                            items = folderApps,
                            key = { it.uniqueKey }
                        ) { app ->
                            val slotKey = "folder:${folder.id}:${app.uniqueKey}"
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    GlowingAppIcon(
                                        app = app,
                                        iconTone = iconTone,
                                        iconRenderMode = iconRenderMode,
                                        iconOverride = iconOverrides[app.uniqueKey],
                                        isGlowing = glowingSlotKey == slotKey,
                                        onTap = {
                                            if (isEditing) {
                                                onRemoveAppFromFolder(app.uniqueKey)
                                            } else {
                                                onAppTap(app, slotKey)
                                            }
                                        },
                                        onLongPress = { isEditing = !isEditing },
                                        testTag = "folder_app_icon_${app.packageName}"
                                    )
                                    if (isEditing) {
                                        IconButton(
                                            onClick = { onRemoveAppFromFolder(app.uniqueKey) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("folder_remove_app_${app.packageName}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .background(sl8Colors.background, RectangleShape)
                                                    .border(1.dp, sl8Colors.primary, RectangleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = stringResource(
                                                        R.string.cd_remove_app_from_folder,
                                                        app.label
                                                    ),
                                                    tint = sl8Colors.primary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sl8Colors.secondary.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RectangleShape)
            .background(if (highlighted) sl8Colors.primaryContainer else sl8Colors.surfaceVariant)
            .border(
                width = if (highlighted) 1.dp else 0.75.dp,
                color = if (highlighted) sl8Colors.primary else sl8Colors.outlineVariant,
                shape = RectangleShape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) sl8Colors.primary else sl8Colors.onSurface,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) sl8Colors.primary else sl8Colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sl8FolderAssignSheet(
    targetApp: InstalledApp,
    folders: List<Sl8AppFolder>,
    onSelectFolder: (Sl8AppFolder) -> Unit,
    onCreateNewFolderWithApp: () -> Unit,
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
                .heightIn(max = 480.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.folder_assign_title),
                style = MaterialTheme.typography.headlineSmall,
                color = sl8Colors.primary
            )
            Text(
                text = targetApp.label,
                style = MaterialTheme.typography.bodySmall,
                color = sl8Colors.onSurfaceVariant
            )
            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(sl8Colors.primaryContainer, RectangleShape)
                    .border(1.dp, sl8Colors.primary, RectangleShape)
                    .clickable(onClick = onCreateNewFolderWithApp)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("folder_assign_create_new"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreateNewFolder,
                    contentDescription = null,
                    tint = sl8Colors.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.folder_create_new),
                    style = MaterialTheme.typography.titleSmall,
                    color = sl8Colors.primary
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = folders,
                    key = { it.id }
                ) { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(sl8Colors.surfaceVariant, RectangleShape)
                            .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape)
                            .clickable { onSelectFolder(folder) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("folder_assign_item_${folder.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = sl8Colors.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = sl8Colors.onSurface
                            )
                        }
                        Text(
                            text = "${folder.appKeys.size} APPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = sl8Colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sl8FolderAddAppsSheet(
    folder: Sl8AppFolder,
    allApps: List<InstalledApp>,
    onToggleApp: (InstalledApp, Boolean) -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.folder_add_apps_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = sl8Colors.primary
                    )
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = sl8Colors.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.cd_close_folder),
                        tint = sl8Colors.primary
                    )
                }
            }
            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = allApps,
                    key = { it.uniqueKey }
                ) { app ->
                    val inFolder = folder.appKeys.contains(app.uniqueKey)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(if (inFolder) sl8Colors.primaryContainer else sl8Colors.surfaceVariant, RectangleShape)
                            .border(
                                width = if (inFolder) 1.dp else 0.75.dp,
                                color = if (inFolder) sl8Colors.primary else sl8Colors.outlineVariant,
                                shape = RectangleShape
                            )
                            .clickable { onToggleApp(app, inFolder) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("folder_pick_app_${app.packageName}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium,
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
                        Icon(
                            imageVector = if (inFolder) Icons.Outlined.Check else Icons.Outlined.Add,
                            contentDescription = null,
                            tint = if (inFolder) sl8Colors.primary else sl8Colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Sl8HomeWidgetCard(
    entry: Sl8WidgetEntry,
    hostViewFactory: ((Sl8WidgetEntry) -> AppWidgetHostView?)?,
    onResizeWidget: () -> Unit,
    onRemoveWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val hostView = remember(entry.appWidgetId, entry.heightDp, hostViewFactory) {
        hostViewFactory?.invoke(entry)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RectangleShape)
            .background(sl8Colors.surface.copy(alpha = 0.78f))
            .border(0.85.dp, sl8Colors.outlineVariant, RectangleShape)
            .testTag("home_widget_card_${entry.appWidgetId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(sl8Colors.surfaceVariant.copy(alpha = 0.70f))
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Widgets,
                    contentDescription = null,
                    tint = sl8Colors.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = entry.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = sl8Colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onResizeWidget,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("widget_resize_${entry.appWidgetId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AspectRatio,
                        contentDescription = stringResource(R.string.widget_resize_cycle),
                        tint = sl8Colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onRemoveWidget,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("widget_remove_${entry.appWidgetId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.widget_remove),
                        tint = sl8Colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(entry.heightDp.dp)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hostView != null) {
                AndroidView(
                    factory = { hostView },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = entry.label.ifBlank { stringResource(R.string.widget_unavailable_label) },
                    style = MaterialTheme.typography.labelMedium,
                    color = sl8Colors.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sl8WidgetPickerSheet(
    providers: List<AvailableWidgetProvider>,
    onSelectProvider: (AvailableWidgetProvider) -> Unit,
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
                .heightIn(max = 580.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .testTag("sl8_widget_picker_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.widget_picker_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = sl8Colors.primary
                    )
                    Text(
                        text = stringResource(R.string.widget_picker_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = sl8Colors.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_settings),
                        tint = sl8Colors.onSurface
                    )
                }
            }

            HorizontalDivider(color = sl8Colors.outlineVariant, thickness = 0.75.dp)

            if (providers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.widget_picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = sl8Colors.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(providers) { index, provider ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .background(sl8Colors.surfaceVariant, RectangleShape)
                                .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape)
                                .clickable { onSelectProvider(provider) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("widget_provider_item_$index"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = provider.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = sl8Colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = provider.appLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sl8Colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${provider.minWidthDp}×${provider.minHeightDp}dp",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = sl8Colors.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
