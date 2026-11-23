package com.example.ui.components

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppIconOverride
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.model.LauncherPreferences
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalSilver
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver

@Composable
fun AppMatrixDrawer(
    isOpen: Boolean,
    isKeyboardOpen: Boolean,
    apps: List<InstalledApp>,
    searchQuery: String,
    gridColumns: Int,
    iconTone: IconToneMode,
    iconRenderMode: IconRenderMode,
    iconOverrides: Map<String, AppIconOverride>,
    glowingSlotKey: String?,
    onShowKeyboard: () -> Unit,
    onHideKeyboard: () -> Unit,
    onToggleKeyboard: () -> Unit,
    onAppendChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearSearch: () -> Unit,
    onSubmitSearch: () -> Unit,
    onAppTap: (InstalledApp, String) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onClose: () -> Unit,
    keyboardSoundEnabled: Boolean = true,
    onToggleKeyboardSound: (() -> Unit)? = null,
    keyboardHapticEnabled: Boolean = true,
    preferences: LauncherPreferences = LauncherPreferences(),
    searchCursorIndex: Int = searchQuery.length,
    onBackspaceWord: () -> Unit = onBackspace,
    onMoveCursor: (Int) -> Unit = {},
    onVoiceClick: (() -> Unit)? = null,
    isVoiceListening: Boolean = false,
    onReplaceSearchWord: (String) -> Unit = {},
    onOpenKeyboardSettings: (() -> Unit)? = null,
    onCycleKeyboardLayout: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isOpen) {
        if (isKeyboardOpen) {
            onHideKeyboard()
        } else {
            onClose()
        }
    }

    val cursorTransition = rememberInfiniteTransition(label = "search_cursor")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_blink"
    )

    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.84f),
                            ObsidianSurface.copy(alpha = 0.88f),
                            ObsidianVoid.copy(alpha = 0.92f)
                        )
                    )
                )
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            Column(
                modifier = Modifier
                    .widthIn(max = if (isLandscape) 860.dp else 680.dp)
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    // Sharp drag handle to dismiss All Apps drawer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { _, dragAmount ->
                                    if (dragAmount > 28f) onClose()
                                }
                            }
                            .padding(
                                top = if (isLandscape) 4.dp else 10.dp,
                                bottom = if (isLandscape) 4.dp else 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(3.dp)
                                .background(GunmetalSilver, RectangleShape)
                        )
                    }

                    // Sharp Cyber Search Bar + Keyboard Toggle + Independent Keyboard Settings + Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(if (isLandscape) 42.dp else 48.dp)
                                .background(ObsidianElevated, RectangleShape)
                                .border(
                                    width = if (isKeyboardOpen || searchQuery.isNotEmpty()) 1.dp else 0.85.dp,
                                    color = if (isKeyboardOpen || searchQuery.isNotEmpty()) {
                                        ElectricCyan.copy(alpha = 0.82f)
                                    } else {
                                        HairlineSilver
                                    },
                                    shape = RectangleShape
                                )
                                .clickable { onShowKeyboard() }
                                .padding(start = 12.dp, end = 6.dp)
                                .testTag("drawer_search_input"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val clampedCursor = searchCursorIndex.coerceIn(0, searchQuery.length)
                                if (searchQuery.isEmpty()) {
                                    if (isKeyboardOpen) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(16.dp)
                                                .background(ElectricCyan.copy(alpha = cursorAlpha))
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.drawer_search_placeholder),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TitaniumSilver.copy(alpha = 0.65f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    val beforeCursor = searchQuery.substring(0, clampedCursor)
                                    val afterCursor = searchQuery.substring(clampedCursor)
                                    if (beforeCursor.isNotEmpty()) {
                                        Text(
                                            text = beforeCursor,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyberWhite,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    if (isKeyboardOpen) {
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 1.dp)
                                                .width(2.dp)
                                                .height(16.dp)
                                                .background(ElectricCyan.copy(alpha = cursorAlpha))
                                        )
                                    }
                                    if (afterCursor.isNotEmpty()) {
                                        Text(
                                            text = afterCursor,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyberWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearSearch,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                        tint = TitaniumSilver,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Built-In Keyboard Toggle Button
                        IconButton(
                            onClick = onToggleKeyboard,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("drawer_keyboard_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(if (isKeyboardOpen) CyanSubtle else ObsidianElevated, RectangleShape)
                                    .border(
                                        width = if (isKeyboardOpen) 1.dp else 0.75.dp,
                                        color = if (isKeyboardOpen) ElectricCyan else HairlineSilver,
                                        shape = RectangleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Keyboard,
                                    contentDescription = stringResource(R.string.cd_keyboard_toggle),
                                    tint = if (isKeyboardOpen) ElectricCyan else CyberWhite,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Independent Keyboard Settings Shortcut
                        if (onOpenKeyboardSettings != null) {
                            IconButton(
                                onClick = onOpenKeyboardSettings,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("drawer_keyboard_settings_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(ObsidianElevated, RectangleShape)
                                        .border(0.75.dp, HairlineSilver, RectangleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = stringResource(R.string.cd_keyboard_settings_button),
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Close All Apps Drawer
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_drawer_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(ObsidianElevated, RectangleShape)
                                    .border(0.75.dp, HairlineSilver, RectangleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.cd_close_drawer),
                                    tint = CyberWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 14.dp))

                    if (apps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Widgets,
                                    contentDescription = null,
                                    tint = TitaniumSilver.copy(alpha = 0.55f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.drawer_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.drawer_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TitaniumSilver
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("drawer_app_grid")
                        ) {
                            items(
                                items = apps,
                                key = { it.uniqueKey }
                            ) { app ->
                                val slotKey = "drawer:${app.uniqueKey}"
                                Box(contentAlignment = Alignment.Center) {
                                    GlowingAppIcon(
                                        app = app,
                                        iconTone = iconTone,
                                        iconRenderMode = iconRenderMode,
                                        iconOverride = iconOverrides[app.uniqueKey],
                                        isGlowing = glowingSlotKey == slotKey,
                                        onTap = { onAppTap(app, slotKey) },
                                        onLongPress = { onAppLongPress(app) },
                                        testTag = "drawer_icon_${app.packageName}"
                                    )
                                }
                            }
                        }
                    }
                }

                val appLabels = remember(apps) { apps.map { it.label } }
                val textBeforeCursor = remember(searchQuery, searchCursorIndex) {
                    searchQuery.substring(0, searchCursorIndex.coerceIn(0, searchQuery.length))
                }
                val drawerRichSuggestions = remember(
                    textBeforeCursor,
                    appLabels,
                    preferences.keyboardSuggestionsEnabled,
                    preferences.keyboardSpellCheckEnabled
                ) {
                    if (preferences.keyboardSuggestionsEnabled) {
                        Sl8WordSuggester.suggestRich(
                            textBeforeCursor = textBeforeCursor,
                            extraVocabulary = appLabels,
                            spellCheckEnabled = preferences.keyboardSpellCheckEnabled
                        )
                    } else {
                        emptyList()
                    }
                }

                // Floating Transparent Glass Cyber Keyboard
                AnimatedVisibility(
                    visible = isKeyboardOpen,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Sl8BuiltInKeyboard(
                        onKeyPress = onAppendChar,
                        onBackspace = onBackspace,
                        onBackspaceWord = onBackspaceWord,
                        onMoveCursor = onMoveCursor,
                        swipeEnabled = preferences.keyboardSwipeEnabled,
                        onSwipeWord = { topWord, _ ->
                            val spacer = if (textBeforeCursor.isNotEmpty() && !textBeforeCursor.last().isWhitespace()) " " else ""
                            onAppendChar(spacer + topWord)
                        },
                        onVoiceClick = onVoiceClick,
                        onOpenKeyboardSettings = onOpenKeyboardSettings,
                        isVoiceListening = isVoiceListening,
                        extraVocabulary = appLabels,
                        onClear = onClearSearch,
                        onSubmit = onSubmitSearch,
                        onHide = onHideKeyboard,
                        matchCount = apps.size,
                        submitEnabled = apps.isNotEmpty(),
                        soundEnabled = keyboardSoundEnabled,
                        onToggleSound = onToggleKeyboardSound,
                        hapticEnabled = keyboardHapticEnabled,
                        hapticLevel = preferences.keyboardHapticLevel,
                        heightMode = preferences.keyboardHeightMode,
                        accentMode = preferences.keyboardAccentMode,
                        frostMode = preferences.keyboardFrostMode,
                        fontStyle = preferences.keyboardFontStyle,
                        showNumberRow = preferences.keyboardShowNumberRow,
                        suggestionsEnabled = preferences.keyboardSuggestionsEnabled,
                        richSuggestions = drawerRichSuggestions,
                        onSuggestionSelected = onReplaceSearchWord,
                        soundProfile = preferences.keyboardSoundProfile,
                        keyShape = preferences.keyboardKeyShape,
                        layoutMode = preferences.keyboardLayoutMode,
                        keyPressBehavior = preferences.keyboardKeyPressBehavior,
                        onCycleLayout = onCycleKeyboardLayout
                    )
                }
            }
        }
    }
}
