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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver
import kotlinx.coroutines.launch
import java.util.Locale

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
    onAddDictionaryWord: (String) -> Unit = {},
    onOpenKeyboardSettings: (() -> Unit)? = null,
    onCycleKeyboardLayout: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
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
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            sl8Colors.background,
                            sl8Colors.surface,
                            sl8Colors.background
                        )
                    )
                )
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            val coroutineScope = rememberCoroutineScope()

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
                    // Sharp cyber top bar — swipe left-to-right to dismiss drawer back to Home
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                var totalDragX = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDragX = 0f },
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDragX += dragAmount
                                        if (totalDragX > 48f) {
                                            totalDragX = 0f
                                            onClose()
                                        }
                                    }
                                )
                            }
                            .padding(
                                top = if (isLandscape) 4.dp else 10.dp,
                                bottom = if (isLandscape) 4.dp else 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(3.dp)
                                    .background(themeAccent.copy(alpha = 0.72f), RectangleShape)
                            )
                        }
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
                                .background(sl8Colors.surfaceVariant, RectangleShape)
                                .border(
                                    width = if (isKeyboardOpen || searchQuery.isNotEmpty()) 1.dp else 0.85.dp,
                                    color = if (isKeyboardOpen || searchQuery.isNotEmpty()) {
                                        themeAccent.copy(alpha = 0.82f)
                                    } else {
                                        sl8Colors.outlineVariant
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
                                tint = themeAccent,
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
                                                .background(themeAccent.copy(alpha = cursorAlpha))
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.drawer_search_placeholder),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = sl8Colors.onSurfaceVariant.copy(alpha = 0.65f),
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
                                            color = sl8Colors.onSurface,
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
                                                .background(themeAccent.copy(alpha = cursorAlpha))
                                        )
                                    }
                                    if (afterCursor.isNotEmpty()) {
                                        Text(
                                            text = afterCursor,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = sl8Colors.onSurface,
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
                                        tint = sl8Colors.onSurfaceVariant,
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
                                    .background(if (isKeyboardOpen) themeAccent.copy(alpha = 0.15f) else sl8Colors.surfaceVariant, RectangleShape)
                                    .border(
                                        width = if (isKeyboardOpen) 1.dp else 0.75.dp,
                                        color = if (isKeyboardOpen) themeAccent else sl8Colors.outlineVariant,
                                        shape = RectangleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Keyboard,
                                    contentDescription = stringResource(R.string.cd_keyboard_toggle),
                                    tint = if (isKeyboardOpen) themeAccent else sl8Colors.onSurface,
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
                                        .background(sl8Colors.surfaceVariant, RectangleShape)
                                        .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = stringResource(R.string.cd_keyboard_settings_button),
                                        tint = themeAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Close All Apps Drawer (slides back to right edge)
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_drawer_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(sl8Colors.surfaceVariant, RectangleShape)
                                    .border(0.75.dp, sl8Colors.outlineVariant, RectangleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_close_drawer),
                                    tint = sl8Colors.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 12.dp))

                    if (apps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Widgets,
                                    contentDescription = null,
                                    tint = sl8Colors.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.drawer_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sl8Colors.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.drawer_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sl8Colors.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        BoxWithConstraints(
                            modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_app_grid")
                        ) {
                            val rows = ((maxHeight.value - 34f) / 120f).toInt().coerceIn(1, 6)
                            val columns = remember(apps, rows) { apps.chunked(rows) }
                            val state = androidx.compose.foundation.lazy.rememberLazyListState()
                            LaunchedEffect(searchQuery) { if (columns.isNotEmpty()) state.scrollToItem(0) }
                            Column(Modifier.fillMaxSize()) {
                                androidx.compose.foundation.lazy.LazyRow(
                                    state = state,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(columns.size) { index ->
                                        Column(Modifier.width(88.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            columns[index].forEach { app ->
                                                val slotKey = "drawer:${app.uniqueKey}"
                                                Column(Modifier.fillMaxWidth().height(110.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        GlowingAppIcon(
                                                            app = app,
                                                            iconTone = iconTone,
                                                            iconRenderMode = iconRenderMode,
                                                            iconOverride = iconOverrides[app.uniqueKey],
                                                            isGlowing = glowingSlotKey == slotKey,
                                                            onTap = { onAppTap(app, slotKey) },
                                                            onLongPress = { onAppLongPress(app) },
                                                            tileSize = 68.dp,
                                                            glyphSize = 36.dp,
                                                            testTag = "drawer_icon_${app.packageName}"
                                                        )
                                                        Text(app.label, modifier = Modifier.fillMaxWidth().height(36.dp), color = sl8Colors.onSurface, fontSize = 12.sp, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                                }
                                            }
                                        }
                                    }
                                }
                                BoxWithConstraints(Modifier.fillMaxWidth().height(24.dp)) {
                                    val total = columns.size.coerceAtLeast(1)
                                val visible = state.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
                                val fraction = (visible.toFloat() / total).coerceIn(0.08f, 1f)
                                val progress = if (!state.canScrollForward && state.canScrollBackward) 1f else ((state.firstVisibleItemIndex + state.firstVisibleItemScrollOffset / (state.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 1).coerceAtLeast(1).toFloat()) / (total - visible).coerceAtLeast(1)).coerceIn(0f, 1f)
                                    Box(Modifier.fillMaxWidth().height(4.dp).align(Alignment.CenterStart).background(sl8Colors.outline))
                                    Box(Modifier.align(Alignment.CenterStart).offset(x = maxWidth * (1f - fraction) * progress).width(maxWidth * fraction).height(4.dp).background(themeAccent))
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
                    preferences.keyboardSpellCheckEnabled,
                    preferences.keyboardCustomDictionary
                ) {
                    if (preferences.keyboardSuggestionsEnabled) {
                        Sl8WordSuggester.suggestRich(
                            textBeforeCursor = textBeforeCursor,
                            extraVocabulary = appLabels,
                            spellCheckEnabled = preferences.keyboardSpellCheckEnabled,
                            customDictionary = preferences.keyboardCustomDictionary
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
                        precisionTyping = preferences.keyboardPrecisionTyping,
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
                        onConfirmWord = onReplaceSearchWord,
                        onAddDictionaryWord = onAddDictionaryWord,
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
