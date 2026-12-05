package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardCapslock
import androidx.compose.material.icons.outlined.KeyboardHide
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.KeyboardKeyPressBehavior
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.Exo2Family
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TitaniumSilver
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

private enum class ShiftState {
    OFF,
    SINGLE,
    CAPS_LOCK
}

private enum class KeyboardPage {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2
}

private class MultiTouchKeySlot(
    val id: String,
    var label: String,
    var letterChar: Char?,
    var isNumberKey: Boolean,
    var coords: LayoutCoordinates? = null
)

private data class ActiveFingerState(
    val pointerId: PointerId,
    var currentSlotId: String?,
    var lastLabel: String,
    var lastIsNumberKey: Boolean,
    val startLocalPos: Offset,
    var isSwiping: Boolean = false,
    val localPoints: MutableList<Offset> = mutableListOf(),
    val visitedChars: MutableList<Char> = mutableListOf()
)

data class KeyboardVisualPalette(
    val panelBrush: Brush,
    val frostSheenBrush: Brush,
    val keyBg: Color,
    val actionKeyBg: Color,
    val pressedBg: Color,
    val submitBg: Color,
    val accentColor: Color,
    val brightAccentColor: Color,
    val keyBorder: Color,
    val fontFamily: FontFamily
)

fun keyboardFontFamily(style: KeyboardFontStyle): FontFamily {
    return when (style) {
        KeyboardFontStyle.JETBRAINS_MONO -> JetBrainsMonoFamily
        KeyboardFontStyle.JURA -> JuraClockFamily
        KeyboardFontStyle.SPACE_GROTESK -> SpaceGroteskFamily
        KeyboardFontStyle.EXO2 -> Exo2Family
    }
}

fun resolveKeyboardKeyShape(keyShape: KeyboardKeyShape): Shape {
    return when (keyShape) {
        KeyboardKeyShape.SHARP -> RectangleShape
        KeyboardKeyShape.CHAMFER -> CutCornerShape(5.dp)
        KeyboardKeyShape.ROUNDED -> RoundedCornerShape(6.dp)
        KeyboardKeyShape.UNDERLINE -> RectangleShape
    }
}

fun keyboardLetterRows(layoutMode: KeyboardLayoutMode): Triple<List<String>, List<String>, List<String>> {
    return when (layoutMode) {
        KeyboardLayoutMode.QWERTY,
        KeyboardLayoutMode.QWERTY_UK -> Triple(
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
            listOf("Z", "X", "C", "V", "B", "N", "M")
        )
        KeyboardLayoutMode.AZERTY -> Triple(
            listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L", "M"),
            listOf("W", "X", "C", "V", "B", "N")
        )
        KeyboardLayoutMode.QWERTZ_DE -> Triple(
            listOf("Q", "W", "E", "R", "T", "Z", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
            listOf("Y", "X", "C", "V", "B", "N", "M")
        )
        KeyboardLayoutMode.QWERTY_ES -> Triple(
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ñ"),
            listOf("Z", "X", "C", "V", "B", "N", "M")
        )
        KeyboardLayoutMode.COLEMAK -> Triple(
            listOf("Q", "W", "F", "P", "G", "J", "L", "U", "Y"),
            listOf("A", "R", "S", "T", "D", "H", "N", "E", "I", "O"),
            listOf("Z", "X", "C", "V", "B", "K", "M")
        )
        KeyboardLayoutMode.DVORAK -> Triple(
            listOf("'", ",", ".", "P", "Y", "F", "G", "C", "R", "L"),
            listOf("A", "O", "E", "U", "I", "D", "H", "T", "N", "S"),
            listOf("Q", "J", "K", "X", "B", "M", "W", "V", "Z")
        )
    }
}

private fun Modifier.sl8KeySurface(
    keyShape: KeyboardKeyShape,
    backgroundColor: Color,
    borderWidth: Dp,
    borderColor: Color
): Modifier {
    val shape = resolveKeyboardKeyShape(keyShape)
    return if (keyShape == KeyboardKeyShape.UNDERLINE) {
        this
            .clip(shape)
            .background(backgroundColor.copy(alpha = (backgroundColor.alpha * 0.68f).coerceAtLeast(0.12f)))
            .drawBehind {
                val strokePx = borderWidth.toPx().coerceAtLeast(1.25.dp.toPx())
                drawLine(
                    color = borderColor,
                    start = Offset(2.dp.toPx(), size.height - strokePx / 2f),
                    end = Offset(size.width - 2.dp.toPx(), size.height - strokePx / 2f),
                    strokeWidth = strokePx
                )
            }
    } else {
        this
            .clip(shape)
            .background(backgroundColor)
            .border(width = borderWidth, color = borderColor, shape = shape)
    }
}

fun resolveKeyboardPalette(
    accentMode: KeyboardAccentMode,
    frostMode: KeyboardFrostMode,
    fontStyle: KeyboardFontStyle
): KeyboardVisualPalette {
    val (accent, brightAccent) = when (accentMode) {
        KeyboardAccentMode.CYAN -> ElectricCyan to CyanBright
        KeyboardAccentMode.SILVER -> CyberWhite to Color.White
        KeyboardAccentMode.ICE -> CyanBright to Color.White
    }

    // Floating Transparent Glass gradients (Sheer = Crystal Clear Glass, Frosted = Cyber Frosted, Solid = Smoked Glass)
    val panelBrush = when (frostMode) {
        KeyboardFrostMode.SHEER -> Brush.verticalGradient(
            colors = listOf(
                Color(0x400A121C),
                Color(0x5A05090E),
                Color(0x6E020408)
            )
        )
        KeyboardFrostMode.FROSTED -> Brush.verticalGradient(
            colors = listOf(
                Color(0x8A0B131D),
                Color(0xA4060A10),
                Color(0xB8030508)
            )
        )
        KeyboardFrostMode.SOLID -> Brush.verticalGradient(
            colors = listOf(
                Color(0xDC0C131C),
                Color(0xEB05080D),
                Color(0xF5020407)
            )
        )
    }

    val (keyBg, actionKeyBg) = when (frostMode) {
        KeyboardFrostMode.SHEER -> Color(0x36162230) to Color(0x460B1119)
        KeyboardFrostMode.FROSTED -> Color(0x5E162230) to Color(0x700B1119)
        KeyboardFrostMode.SOLID -> Color(0xC8151F2B) to Color(0xDA0A0F16)
    }

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            CyberWhite.copy(alpha = if (frostMode == KeyboardFrostMode.SHEER) 0.13f else 0.08f),
            Color.Transparent,
            accent.copy(alpha = 0.09f)
        )
    )

    return KeyboardVisualPalette(
        panelBrush = panelBrush,
        frostSheenBrush = sheenBrush,
        keyBg = keyBg,
        actionKeyBg = actionKeyBg,
        pressedBg = accent.copy(alpha = 0.34f),
        submitBg = accent.copy(alpha = 0.18f),
        accentColor = accent,
        brightAccentColor = brightAccent,
        keyBorder = Color(0x52E5ECF2),
        fontFamily = keyboardFontFamily(fontStyle)
    )
}

/**
 * Low-latency single-key action touch handler for special keys (Shift, Mode, Punctuation, Return).
 */
private fun Modifier.sl8FastActionTouch(
    enabled: Boolean = true,
    onPressedChange: (Boolean) -> Unit,
    onDownFeedback: () -> Unit = {},
    onTrigger: () -> Unit,
    onLongPressTrigger: (() -> Unit)? = null
): Modifier = composed {
    val latestEnabled by rememberUpdatedState(enabled)
    val latestOnPressed by rememberUpdatedState(onPressedChange)
    val latestOnDownFeedback by rememberUpdatedState(onDownFeedback)
    val latestOnTrigger by rememberUpdatedState(onTrigger)
    val latestOnLongPress by rememberUpdatedState(onLongPressTrigger)

    this
        .semantics {
            role = Role.Button
            onClick {
                if (!latestEnabled) return@onClick false
                latestOnDownFeedback()
                latestOnTrigger()
                true
            }
            val longClickCb = latestOnLongPress
            if (longClickCb != null) {
                onLongClick {
                    if (!latestEnabled) return@onLongClick false
                    longClickCb()
                    true
                }
            }
        }
        .pointerInput(Unit) {
            val tolerancePx = 16.dp.toPx()
            coroutineScope {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestEnabled) return@awaitEachGesture
                    down.consume()
                    latestOnPressed(true)
                    latestOnDownFeedback()

                    var longPressed = false
                    val longPressJob = latestOnLongPress?.let { lp ->
                        launch {
                            delay(420L)
                            longPressed = true
                            runCatching { lp() }
                        }
                    }

                    var releasedInside = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                val pos = change.position
                                releasedInside = change.changedToUp() &&
                                    pos.x >= -tolerancePx &&
                                    pos.x <= size.width + tolerancePx &&
                                    pos.y >= -tolerancePx &&
                                    pos.y <= size.height + tolerancePx
                                change.consume()
                                break
                            }
                        }
                    } finally {
                        longPressJob?.cancel()
                        latestOnPressed(false)
                    }
                    if (releasedInside && !longPressed && latestEnabled) {
                        runCatching { latestOnTrigger() }
                    }
                }
            }
        }
}

@Composable
fun Sl8BuiltInKeyboard(
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
    onBackspaceWord: () -> Unit = onBackspace,
    onMoveCursor: ((Int) -> Unit)? = null,
    onMoveCursor2D: ((dx: Int, dy: Int) -> Unit)? = null,
    precisionTyping: Boolean = true,
    swipeEnabled: Boolean = true,
    onSwipeWord: ((String, List<String>) -> Unit)? = null,
    onVoiceClick: (() -> Unit)? = null,
    onOpenKeyboardSettings: (() -> Unit)? = null,
    isVoiceListening: Boolean = false,
    extraVocabulary: List<String> = emptyList(),
    matchCount: Int? = null,
    submitEnabled: Boolean = true,
    showShiftKey: Boolean = false,
    showSystemSwitch: Boolean = false,
    onSwitchSystemKeyboard: (() -> Unit)? = null,
    onCycleLayout: (() -> Unit)? = null,
    onShowImePicker: (() -> Unit)? = null,
    submitLabel: String? = null,
    soundEnabled: Boolean = true,
    onToggleSound: (() -> Unit)? = null,
    hapticEnabled: Boolean = true,
    hapticLevel: KeyboardHapticLevel = KeyboardHapticLevel.CRISP,
    heightMode: KeyboardHeightMode = KeyboardHeightMode.STANDARD,
    accentMode: KeyboardAccentMode = KeyboardAccentMode.CYAN,
    frostMode: KeyboardFrostMode = KeyboardFrostMode.SHEER,
    fontStyle: KeyboardFontStyle = KeyboardFontStyle.JETBRAINS_MONO,
    showNumberRow: Boolean = false,
    suggestionsEnabled: Boolean = true,
    suggestions: List<String> = emptyList(),
    richSuggestions: List<Sl8SuggestionItem>? = null,
    onSuggestionSelected: ((String) -> Unit)? = null,
    onConfirmWord: ((String) -> Unit)? = null,
    onAddDictionaryWord: ((String) -> Unit)? = null,
    soundProfile: KeyboardSoundProfile = KeyboardSoundProfile.CRYSTAL,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    layoutMode: KeyboardLayoutMode = KeyboardLayoutMode.QWERTY,
    keyPressBehavior: KeyboardKeyPressBehavior = KeyboardKeyPressBehavior.POPUP_MAGNIFY
) {
    val context = LocalContext.current
    val view = LocalView.current
    val soundEngine = remember(context) { Sl8CrystalSoundEngine.getInstance(context) }
    val hapticEngine = remember(context) { Sl8HapticEngine.getInstance(context) }
    val palette = remember(accentMode, frostMode, fontStyle) {
        resolveKeyboardPalette(accentMode, frostMode, fontStyle)
    }

    var page by remember { mutableStateOf(KeyboardPage.LETTERS) }
    var shiftState by remember { mutableStateOf(ShiftState.OFF) }
    var savedDictWordNotice by remember { mutableStateOf<String?>(null) }
    val isUpper = shiftState != ShiftState.OFF

    LaunchedEffect(savedDictWordNotice) {
        if (savedDictWordNotice != null) {
            delay(1300L)
            savedDictWordNotice = null
        }
    }

    fun fireFeedback(
        sound: Sl8KeySound,
        haptic: Sl8HapticStrength = Sl8HapticStrength.KEY_TAP
    ) {
        if (soundEnabled) {
            soundEngine.play(sound, soundProfile)
        }
        if (hapticEnabled) {
            hapticEngine.trigger(haptic, view, level = hapticLevel)
        }
    }

    val numberRowKeys = remember { listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0") }
    val (layoutRow1, layoutRow2, layoutRow3) = remember(layoutMode) {
        keyboardLetterRows(layoutMode)
    }

    val row1 = when (page) {
        KeyboardPage.LETTERS -> layoutRow1.map {
            if (!showShiftKey || isUpper) it else it.lowercase()
        }
        KeyboardPage.SYMBOLS_1 -> if (showNumberRow) {
            listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        }
        KeyboardPage.SYMBOLS_2 -> listOf("~", "`", "|", "\\", "/", "^", "=", "<", ">", "°")
    }

    val row2 = when (page) {
        KeyboardPage.LETTERS -> layoutRow2.map {
            if (!showShiftKey || isUpper) it else it.lowercase()
        }
        KeyboardPage.SYMBOLS_1 -> when (layoutMode) {
            KeyboardLayoutMode.QWERTY_UK -> listOf("@", "£", "$", "%", "&", "-", "+", "(", ")")
            KeyboardLayoutMode.AZERTY -> listOf("é", "è", "ç", "à", "€", "-", "+", "(", ")")
            KeyboardLayoutMode.QWERTZ_DE -> listOf("ü", "ö", "ä", "ß", "€", "-", "+", "(", ")")
            KeyboardLayoutMode.QWERTY_ES -> listOf("á", "é", "í", "ó", "ú", "¿", "¡", "(", ")")
            else -> listOf("@", "#", "$", "%", "&", "-", "+", "(", ")")
        }
        KeyboardPage.SYMBOLS_2 -> listOf("[", "]", "{", "}", "_", "€", "£", "¥", "•")
    }

    val row3 = when (page) {
        KeyboardPage.LETTERS -> layoutRow3.map {
            if (!showShiftKey || isUpper) it else it.lowercase()
        }
        KeyboardPage.SYMBOLS_1 -> listOf("*", "\"", "'", ":", ";", "!", "?")
        KeyboardPage.SYMBOLS_2 -> listOf("§", "÷", "×", "¶", "Δ", "©", "…")
    }

    fun emitChar(raw: String) {
        val output = if (page == KeyboardPage.LETTERS) {
            if (showShiftKey) {
                if (isUpper) raw.uppercase() else raw.lowercase()
            } else {
                raw.lowercase()
            }
        } else {
            raw
        }
        onKeyPress(output)
        if (page == KeyboardPage.LETTERS && shiftState == ShiftState.SINGLE) {
            shiftState = ShiftState.OFF
        }
    }

    val resolvedSuggestions: List<Sl8SuggestionItem> = remember(richSuggestions, suggestions) {
        richSuggestions ?: suggestions.map { Sl8SuggestionItem(word = it, isSpellCorrection = false) }
    }

    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp
    val screenHeightDp = configuration.screenHeightDp.dp
    val density = LocalDensity.current

    // Keep number row presence strictly invariant across LETTERS / SYMBOLS_1 / SYMBOLS_2 so switching ABC <-> ?123 never resizes the keyboard
    val displayNumberRow = showNumberRow
    val hasSuggestions = suggestionsEnabled && resolvedSuggestions.isNotEmpty() &&
        (onSuggestionSelected != null || onConfirmWord != null || onAddDictionaryWord != null)

    // Shared multi-touch registry & pressed map hoisted so enlarged key preview popup can render above the clipped panel
    val keySlots = remember { LinkedHashMap<String, MultiTouchKeySlot>() }
    val pressedKeyIds = remember { mutableStateMapOf<String, Int>() }
    var rootBoxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    // Floating Transparent Glass Container with responsive scaling across phones, foldables, and large tablets
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .onPlaced { rootBoxCoords = it }
            .onGloballyPositioned { rootBoxCoords = it }
            .testTag("sl8_builtin_keyboard"),
        contentAlignment = Alignment.BottomCenter
    ) {
        val containerWidthDp = maxWidth
        val isExpandedDisplay = containerWidthDp >= 800.dp
        val isMediumDisplay = containerWidthDp >= 560.dp && !isExpandedDisplay
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
            (screenWidthDp > screenHeightDp && !isExpandedDisplay)
        val isCompactLandscape = isLandscape && screenHeightDp < 520.dp
        val isNarrowPortrait = !isCompactLandscape && containerWidthDp < 360.dp

        val scaleFactor = when {
            isExpandedDisplay -> 1.28f
            isMediumDisplay -> 1.14f
            else -> 1.0f
        }

        val verticalSpacing = when {
            isCompactLandscape -> 4.dp
            isExpandedDisplay -> 8.dp
            isMediumDisplay -> 7.dp
            else -> 6.dp
        }
        val keyGap = when {
            isNarrowPortrait -> 3.dp
            isExpandedDisplay -> 6.dp
            isMediumDisplay -> 5.dp
            else -> 4.dp
        }
        val verticalPadding = when {
            isCompactLandscape -> 4.dp
            isExpandedDisplay -> 10.dp
            else -> 8.dp
        }
        val headerHeight = when {
            isCompactLandscape -> 28.dp
            isExpandedDisplay -> 48.dp
            else -> 44.dp
        }
        val suggestionHeight = when {
            isCompactLandscape -> 26.dp
            isExpandedDisplay -> 42.dp
            else -> 36.dp
        }
        val numberRowCount = if (displayNumberRow) 1 else 0
        val totalKeyRows = 4 + numberRowCount

        val portraitBaseKeyHeight = when (heightMode) {
            KeyboardHeightMode.COMPACT -> 42.dp * scaleFactor
            KeyboardHeightMode.STANDARD -> 47.dp * scaleFactor
            KeyboardHeightMode.TALL -> 53.dp * scaleFactor
        }

        val keyHeight = if (!isCompactLandscape) {
            val baseH = if (displayNumberRow && heightMode == KeyboardHeightMode.TALL) {
                48.dp * scaleFactor
            } else {
                portraitBaseKeyHeight
            }
            baseH.coerceIn(40.dp, 72.dp)
        } else {
            val heightFactor = when (heightMode) {
                KeyboardHeightMode.COMPACT -> 0.90f
                KeyboardHeightMode.STANDARD -> 1.0f
                KeyboardHeightMode.TALL -> 1.08f
            }
            val maxAllowedTotal = (screenHeightDp * 0.62f * heightFactor).coerceIn(168.dp, 244.dp)
            val overhead = verticalPadding * 2 +
                headerHeight +
                (if (hasSuggestions) suggestionHeight + verticalSpacing else 0.dp) +
                verticalSpacing * totalKeyRows
            val computed = (maxAllowedTotal - overhead) / totalKeyRows.toFloat()
            computed.coerceIn(if (displayNumberRow) 21.dp else 25.dp, 36.dp)
        }

        val numberKeyHeight = if (isCompactLandscape) {
            (keyHeight * 0.88f).coerceAtLeast(20.dp)
        } else {
            (keyHeight * 0.80f).coerceAtLeast(34.dp)
        }

        val keyFontSize = if (isCompactLandscape) 13.5f else 15f * scaleFactor
        val actionFontSize = if (isCompactLandscape) 10f else 11f * scaleFactor
        val headerIconSize = when {
            isCompactLandscape -> 16.dp
            isExpandedDisplay -> 22.dp
            else -> 18.dp
        }
        val row2SideInset = when {
            row2.size >= 10 -> 0.dp
            isCompactLandscape -> 10.dp
            isNarrowPortrait -> 8.dp
            isExpandedDisplay -> 18.dp
            else -> 12.dp
        }
        val maxPanelWidth = when {
            isExpandedDisplay -> (containerWidthDp * 0.95f).coerceIn(760.dp, 1140.dp)
            isMediumDisplay -> (containerWidthDp * 0.96f).coerceIn(540.dp, 820.dp)
            isLandscape -> 860.dp
            else -> 600.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isCompactLandscape) 8.dp else if (isExpandedDisplay) 12.dp else 5.dp,
                    vertical = if (isCompactLandscape) 2.dp else 4.dp
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxPanelWidth)
                    .fillMaxWidth()
                    .testTag("keyboard_panel_container")
                .then(
                    if (isLandscape) {
                        Modifier.windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(RectangleShape)
                .background(palette.panelBrush)
                .background(palette.frostSheenBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            palette.keyBorder,
                            palette.accentColor.copy(alpha = 0.85f),
                            palette.keyBorder
                        )
                    ),
                    shape = RectangleShape
                )
                .padding(
                    horizontal = if (isLandscape) 8.dp else 6.dp,
                    vertical = verticalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
        ) {
            // Compact Cyber Keyboard Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RectangleShape)
                            .background(if (isVoiceListening) CyanBright else palette.accentColor)
                    )
                    Text(
                        text = if (isVoiceListening) {
                            stringResource(R.string.keyboard_voice_listening)
                        } else {
                            stringResource(R.string.keyboard_brand_header)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = palette.fontFamily,
                        color = if (isVoiceListening) palette.accentColor else CyberWhite.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("keyboard_brand_label")
                    )
                    if (savedDictWordNotice != null && !isVoiceListening) {
                        Text(
                            text = "+ ${savedDictWordNotice.orEmpty()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = palette.fontFamily,
                            color = palette.brightAccentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("keyboard_dict_saved_notice")
                        )
                    } else if (matchCount != null && !isVoiceListening) {
                        Text(
                            text = "• $matchCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = palette.fontFamily,
                            color = palette.accentColor,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconBtnWidth = when {
                        isNarrowPortrait -> 38.dp
                        isExpandedDisplay -> 48.dp
                        else -> 42.dp
                    }
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            val clip = clipboard?.primaryClip
                            if (clip != null && clip.itemCount > 0) {
                                val pasted = clip.getItemAt(0).text?.toString()
                                if (!pasted.isNullOrEmpty()) onKeyPress(pasted)
                            }
                        },
                        modifier = Modifier.width(iconBtnWidth).height(headerHeight).testTag("keyboard_clipboard_button")
                    ) {
                        Text("PASTE", color = palette.accentColor, fontSize = 9.sp, maxLines = 1)
                    }
                    if (onVoiceClick != null) {
                        IconButton(
                            onClick = {
                                fireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                                onVoiceClick()
                            },
                            modifier = Modifier
                                .width(iconBtnWidth)
                                .height(headerHeight)
                                .testTag("keyboard_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = stringResource(R.string.cd_keyboard_voice),
                                tint = if (isVoiceListening) palette.brightAccentColor else palette.accentColor,
                                modifier = Modifier.size(headerIconSize)
                            )
                        }
                    }

                    if (onOpenKeyboardSettings != null) {
                        IconButton(
                            onClick = {
                                fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                onOpenKeyboardSettings()
                            },
                            modifier = Modifier
                                .width(iconBtnWidth)
                                .height(headerHeight)
                                .testTag("keyboard_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = stringResource(R.string.cd_keyboard_settings_button),
                                tint = CyberWhite.copy(alpha = 0.88f),
                                modifier = Modifier.size(headerIconSize)
                            )
                        }
                    }

                    if (onToggleSound != null) {
                        IconButton(
                            onClick = {
                                // Sound toggle itself is silent.
                                if (hapticEnabled) {
                                    hapticEngine.trigger(Sl8HapticStrength.KEY_ACTION, view, level = hapticLevel)
                                }
                                onToggleSound()
                            },
                            modifier = Modifier
                                .width(iconBtnWidth)
                                .height(headerHeight)
                                .testTag("keyboard_sound_button")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) {
                                    Icons.AutoMirrored.Outlined.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Outlined.VolumeOff
                                },
                                contentDescription = stringResource(
                                    if (soundEnabled) R.string.cd_keyboard_sound_on else R.string.cd_keyboard_sound_off
                                ),
                                tint = if (soundEnabled) palette.accentColor else TitaniumSilver.copy(alpha = 0.65f),
                                modifier = Modifier.size(headerIconSize)
                            )
                        }
                    }

                    if (onCycleLayout != null || (showSystemSwitch && (onShowImePicker != null || onSwitchSystemKeyboard != null))) {
                        var globePressed by remember { mutableStateOf(false) }
                        val globeDesc = stringResource(R.string.cd_keyboard_switch_ime)
                        Box(
                            modifier = Modifier
                                .width(iconBtnWidth)
                                .height(headerHeight)
                                .semantics { contentDescription = globeDesc }
                                .sl8FastActionTouch(
                                    onPressedChange = { globePressed = it },
                                    onDownFeedback = {
                                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                    },
                                    onTrigger = {
                                        if (onCycleLayout != null) {
                                            onCycleLayout()
                                        } else {
                                            (onShowImePicker ?: onSwitchSystemKeyboard)?.invoke()
                                        }
                                    },
                                    onLongPressTrigger = (onShowImePicker ?: onSwitchSystemKeyboard)?.let { picker ->
                                        {
                                            fireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                                            picker()
                                        }
                                    }
                                )
                                .testTag("keyboard_switch_ime_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = if (globePressed) palette.brightAccentColor else TitaniumSilver,
                                modifier = Modifier.size(headerIconSize)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                            onHide()
                        },
                        modifier = Modifier
                            .width(iconBtnWidth)
                            .height(headerHeight)
                            .testTag("keyboard_hide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardHide,
                            contentDescription = stringResource(R.string.cd_keyboard_hide),
                            tint = CyberWhite,
                            modifier = Modifier.size(headerIconSize)
                        )
                    }
                }
            }

            // Suggested Words, Confirm Typed, Add-to-Dictionary & Spell Check Strip
            if (hasSuggestions) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("keyboard_suggestions_bar"),
                    horizontalArrangement = Arrangement.spacedBy(keyGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    resolvedSuggestions.take(3).forEachIndexed { index, item ->
                        Sl8SuggestionChip(
                            item = item,
                            isPrimary = index == 0,
                            chipHeight = suggestionHeight,
                            keyShape = keyShape,
                            palette = palette,
                            onDownFeedback = {
                                fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                            },
                            onClick = {
                                when (item.type) {
                                    Sl8SuggestionType.ADD_TO_DICTIONARY -> {
                                        onAddDictionaryWord?.invoke(item.word)
                                        savedDictWordNotice = item.word
                                        (onConfirmWord ?: onSuggestionSelected)?.invoke(item.word)
                                    }
                                    Sl8SuggestionType.CONFIRM_TYPED -> {
                                        (onConfirmWord ?: onSuggestionSelected)?.invoke(item.word)
                                    }
                                    Sl8SuggestionType.SPELL_CORRECTION,
                                    Sl8SuggestionType.PREDICTION -> {
                                        onSuggestionSelected?.invoke(item.word)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("suggestion_chip_$index")
                        )
                    }
                }
            }

            // Unified Multi-Finger Simultaneous Touch Engine for Number Row + Rows 1, 2, 3
            val canSwipeLetters = swipeEnabled && page == KeyboardPage.LETTERS && onSwipeWord != null
            val swipeTrailPoints = remember { mutableStateListOf<Offset>() }
            var surfaceCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

            // Clear visual press highlights & swipe trails on mode change, NEVER clear keySlots
            LaunchedEffect(layoutMode, page, displayNumberRow) {
                pressedKeyIds.clear()
                swipeTrailPoints.clear()
            }

            DisposableEffect(Unit) {
                onDispose {
                    pressedKeyIds.clear()
                    swipeTrailPoints.clear()
                }
            }

            val latestCanSwipe by rememberUpdatedState(canSwipeLetters)
            val latestPrecisionTyping by rememberUpdatedState(precisionTyping)
            val latestOnSwipeWord by rememberUpdatedState(onSwipeWord)
            val latestExtraVocab by rememberUpdatedState(extraVocabulary)
            val latestIsUpper by rememberUpdatedState(showShiftKey && isUpper)
            val latestShiftState by rememberUpdatedState(shiftState)
            val latestEmitChar by rememberUpdatedState<(String) -> Unit> { raw -> emitChar(raw) }
            val latestOnKeyPress by rememberUpdatedState(onKeyPress)
            val latestFireFeedback by rememberUpdatedState<(Sl8KeySound, Sl8HapticStrength) -> Unit> { sound, haptic ->
                fireFeedback(sound, haptic)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("keyboard_touch_surface")
                    .onPlaced { coords -> surfaceCoords = coords }
                    .onGloballyPositioned { coords -> surfaceCoords = coords }
                    .pointerInput(Unit) {
                        val standardSwipeSlopPx = 22.dp.toPx()
                        val precisionSwipeSlopPx = 36.dp.toPx()
                        val gapSnapRadiusPx = 14.dp.toPx()
                        val precisionGapSnapRadiusPx = 4.dp.toPx()
                        val precisionSwitchInsetPx = 8.dp.toPx()

                        fun resolveKey(localPt: Offset): MultiTouchKeySlot? {
                            val gridCoords = surfaceCoords?.takeIf { it.isAttached } ?: return null
                            var closest: MultiTouchKeySlot? = null
                            val snapRadius = if (latestPrecisionTyping) precisionGapSnapRadiusPx else gapSnapRadiusPx
                            var bestEdgeDist = snapRadius
                            var bestCenterDist = Float.MAX_VALUE
                            for (slot in keySlots.values) {
                                val childCoords = slot.coords?.takeIf { it.isAttached } ?: continue
                                val r = runCatching {
                                    gridCoords.localBoundingBoxOf(childCoords, clipBounds = false)
                                }.getOrNull() ?: continue
                                if (r.contains(localPt)) {
                                    return slot
                                }
                                val clampedX = localPt.x.coerceIn(r.left, r.right)
                                val clampedY = localPt.y.coerceIn(r.top, r.bottom)
                                val edgeDist = hypot(localPt.x - clampedX, localPt.y - clampedY)
                                if (edgeDist <= snapRadius) {
                                    val centerDist = hypot(localPt.x - r.center.x, localPt.y - r.center.y)
                                    if (edgeDist < bestEdgeDist - 1.5f ||
                                        (abs(edgeDist - bestEdgeDist) <= 1.5f && centerDist < bestCenterDist)
                                    ) {
                                        bestEdgeDist = edgeDist
                                        bestCenterDist = centerDist
                                        closest = slot
                                    }
                                }
                            }
                            return closest
                        }

                        fun isDeepInsideKey(slot: MultiTouchKeySlot, localPt: Offset): Boolean {
                            val gridCoords = surfaceCoords?.takeIf { it.isAttached } ?: return true
                            val childCoords = slot.coords?.takeIf { it.isAttached } ?: return true
                            val r = runCatching {
                                gridCoords.localBoundingBoxOf(childCoords, clipBounds = false)
                            }.getOrNull() ?: return true
                            val insetX = precisionSwitchInsetPx.coerceAtMost(r.width * 0.28f)
                            val insetY = precisionSwitchInsetPx.coerceAtMost(r.height * 0.28f)
                            return localPt.x in (r.left + insetX)..(r.right - insetX) &&
                                localPt.y in (r.top + insetY)..(r.bottom - insetY)
                        }

                        fun incPress(slotId: String?) {
                            if (slotId != null) {
                                pressedKeyIds[slotId] = (pressedKeyIds[slotId] ?: 0) + 1
                            }
                        }

                        fun decPress(slotId: String?) {
                            if (slotId != null) {
                                val next = (pressedKeyIds[slotId] ?: 0) - 1
                                if (next <= 0) pressedKeyIds.remove(slotId) else pressedKeyIds[slotId] = next
                            }
                        }

                        val activeFingers = LinkedHashMap<PointerId, ActiveFingerState>()
                        var multiTouchBurstActive = false

                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Main)

                                // Prune any orphaned pointers dropped without an UP event
                                if (activeFingers.isNotEmpty()) {
                                    val presentIds = HashSet<PointerId>(event.changes.size)
                                    for (c in event.changes) presentIds.add(c.id)
                                    val iter = activeFingers.entries.iterator()
                                    while (iter.hasNext()) {
                                        val entry = iter.next()
                                        if (entry.key !in presentIds) {
                                            decPress(entry.value.currentSlotId)
                                            iter.remove()
                                        }
                                    }
                                    if (activeFingers.isEmpty()) {
                                        multiTouchBurstActive = false
                                        swipeTrailPoints.clear()
                                    }
                                }

                                for (change in event.changes) {
                                    val pid = change.id
                                    val wasDown = activeFingers.containsKey(pid)

                                    // Finger DOWN
                                    if (change.pressed && !wasDown) {
                                        // Respect Shift/Clear/Backspace action keys that consumed this down event
                                        if (change.isConsumed) continue
                                        val hit = resolveKey(change.position)
                                        if (hit != null) {
                                            change.consume()
                                            val finger = ActiveFingerState(
                                                pointerId = pid,
                                                currentSlotId = hit.id,
                                                lastLabel = hit.label,
                                                lastIsNumberKey = hit.isNumberKey,
                                                startLocalPos = change.position
                                            )
                                            finger.localPoints.add(change.position)
                                            hit.letterChar?.let { finger.visitedChars.add(it) }
                                            activeFingers[pid] = finger
                                            incPress(hit.id)
                                            // Zero-latency instant feedback on pointer DOWN
                                            runCatching {
                                                latestFireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                            }

                                            if (activeFingers.size > 1) {
                                                // Simultaneous multi-finger typing: cancel any pending swipe immediately
                                                multiTouchBurstActive = true
                                                swipeTrailPoints.clear()
                                                activeFingers.values.forEach { it.isSwiping = false }
                                            }
                                        }
                                        continue
                                    }

                                    val finger = activeFingers[pid] ?: continue

                                    // Finger MOVE
                                    if (change.pressed) {
                                        change.consume()
                                        val pos = change.position
                                        val hit = resolveKey(pos)
                                        val isPrecision = latestPrecisionTyping
                                        val activeSwipeSlop = if (isPrecision) precisionSwipeSlopPx else standardSwipeSlopPx
                                        val canSwipeThisFinger = latestCanSwipe &&
                                            !multiTouchBurstActive &&
                                            activeFingers.size == 1 &&
                                            finger.visitedChars.isNotEmpty()

                                        if (canSwipeThisFinger) {
                                            val travel = hypot(
                                                pos.x - finger.startLocalPos.x,
                                                pos.y - finger.startLocalPos.y
                                            )
                                            val reachedDistinctKey = hit?.letterChar != null &&
                                                hit.letterChar != finger.visitedChars.firstOrNull()
                                            val shouldBeginSwipe = if (isPrecision) {
                                                travel >= activeSwipeSlop && reachedDistinctKey
                                            } else {
                                                travel >= activeSwipeSlop
                                            }
                                            if (!finger.isSwiping && shouldBeginSwipe) {
                                                finger.isSwiping = true
                                                swipeTrailPoints.clear()
                                                swipeTrailPoints.addAll(finger.localPoints)
                                                hit?.letterChar?.let { ch ->
                                                    if (finger.visitedChars.lastOrNull() != ch) {
                                                        finger.visitedChars.add(ch)
                                                    }
                                                }
                                            }
                                            if (finger.isSwiping) {
                                                val last = finger.localPoints.lastOrNull()
                                                if (last == null || hypot(pos.x - last.x, pos.y - last.y) >= 4f) {
                                                    finger.localPoints.add(pos)
                                                    swipeTrailPoints.add(pos)
                                                    hit?.letterChar?.let { ch ->
                                                        if (finger.visitedChars.lastOrNull() != ch) {
                                                            finger.visitedChars.add(ch)
                                                        }
                                                    }
                                                }
                                            } else {
                                                finger.localPoints.add(pos)
                                            }
                                        }

                                        // Precision Typing hysteresis: ignore accidental border thumb-roll when releasing
                                        if (!finger.isSwiping && hit != null && hit.id != finger.currentSlotId) {
                                            val allowSwitch = !isPrecision
                                            if (allowSwitch) {
                                                decPress(finger.currentSlotId)
                                                finger.currentSlotId = hit.id
                                                finger.lastLabel = hit.label
                                                finger.lastIsNumberKey = hit.isNumberKey
                                                incPress(hit.id)
                                            }
                                        }
                                        continue
                                    }

                                    // Finger UP (or OS ACTION_CANCEL where change.isConsumed is already true)
                                    val wasCancelled = !change.changedToUp()
                                    change.consume()
                                    activeFingers.remove(pid)
                                    decPress(finger.currentSlotId)

                                    if (!wasCancelled) {
                                        runCatching {
                                            if (finger.isSwiping && finger.visitedChars.size >= 2) {
                                                val gridCoords = surfaceCoords?.takeIf { it.isAttached }
                                                val w = (gridCoords?.size?.width ?: 1).toFloat().coerceAtLeast(1f)
                                                val h = (gridCoords?.size?.height ?: 1).toFloat().coerceAtLeast(1f)
                                                val normalizedPts = finger.localPoints.map { pt ->
                                                    (pt.x / w).coerceIn(0f, 1f) to (pt.y / h).coerceIn(0f, 1f)
                                                }
                                                val normalizedCenters = buildMap<Char, Pair<Float, Float>> {
                                                    if (gridCoords != null) {
                                                        keySlots.values.forEach { s ->
                                                            val ch = s.letterChar ?: return@forEach
                                                            val childCoords = s.coords?.takeIf { it.isAttached } ?: return@forEach
                                                            val r = runCatching {
                                                                gridCoords.localBoundingBoxOf(childCoords, clipBounds = false)
                                                            }.getOrNull() ?: return@forEach
                                                            val c = r.center
                                                            put(ch, (c.x / w).coerceIn(0f, 1f) to (c.y / h).coerceIn(0f, 1f))
                                                        }
                                                    }
                                                }
                                                val matches = Sl8WordSuggester.decodeSwipePath(
                                                    visitedKeys = finger.visitedChars,
                                                    normalizedPoints = normalizedPts,
                                                    keyCenters = normalizedCenters,
                                                    extraVocabulary = latestExtraVocab,
                                                    limit = 3
                                                ).map { word ->
                                                    if (latestIsUpper) {
                                                        if (latestShiftState == ShiftState.CAPS_LOCK) word.uppercase()
                                                        else word.replaceFirstChar { it.uppercase() }
                                                    } else {
                                                        word
                                                    }
                                                }
                                                val top = matches.firstOrNull()
                                                if (!top.isNullOrEmpty()) {
                                                    latestFireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                                                    latestOnSwipeWord?.invoke(top, matches)
                                                    if (latestShiftState == ShiftState.SINGLE) {
                                                        shiftState = ShiftState.OFF
                                                    }
                                                }
                                            } else {
                                                val liveSlot = finger.currentSlotId?.let { keySlots[it] }
                                                val emitLabel = liveSlot?.label ?: finger.lastLabel
                                                val isNum = liveSlot?.isNumberKey ?: finger.lastIsNumberKey
                                                if (isNum) {
                                                    latestOnKeyPress(emitLabel)
                                                } else {
                                                    latestEmitChar(emitLabel)
                                                }
                                            }
                                        }
                                    }

                                    if (activeFingers.isEmpty()) {
                                        multiTouchBurstActive = false
                                        swipeTrailPoints.clear()
                                    }
                                }
                            }
                        }
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing)
                ) {
                    // Optional Dedicated Number Row (1–0) participating in multi-touch engine
                    if (displayNumberRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("keyboard_number_row"),
                            horizontalArrangement = Arrangement.spacedBy(keyGap)
                        ) {
                            numberRowKeys.forEachIndexed { idx, digit ->
                                val slotId = "num_$idx"
                                val slot = keySlots.getOrPut(slotId) {
                                    MultiTouchKeySlot(
                                        id = slotId,
                                        label = digit,
                                        letterChar = null,
                                        isNumberKey = true
                                    )
                                }
                                slot.label = digit
                                slot.letterChar = null
                                slot.isNumberKey = true
                                DisposableEffect(slotId) {
                                    onDispose {
                                        keySlots.remove(slotId)
                                        pressedKeyIds.remove(slotId)
                                    }
                                }
                                Sl8MultiTouchKeyCap(
                                    label = digit,
                                    keyHeight = numberKeyHeight,
                                    fontSizeSp = if (isCompactLandscape) 12f else 13.5f * scaleFactor,
                                    keyShape = keyShape,
                                    palette = palette,
                                    isPressed = (pressedKeyIds[slotId] ?: 0) > 0,
                                    keyPressBehavior = keyPressBehavior,
                                    isActionStyle = true,
                                    onAccessibleClick = {
                                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                        onKeyPress(digit)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .onPlaced { coords -> slot.coords = coords }
                                        .onGloballyPositioned { coords -> slot.coords = coords }
                                        .testTag(keyTestTag(digit))
                                )
                            }
                        }
                    }

                    // Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(keyGap)
                    ) {
                        row1.forEachIndexed { idx, key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            val slotId = "r1_$idx"
                            val slot = keySlots.getOrPut(slotId) {
                                MultiTouchKeySlot(
                                    id = slotId,
                                    label = key,
                                    letterChar = letterChar,
                                    isNumberKey = false
                                )
                            }
                            slot.label = key
                            slot.letterChar = letterChar
                            slot.isNumberKey = false
                            DisposableEffect(slotId) {
                                onDispose {
                                    keySlots.remove(slotId)
                                    pressedKeyIds.remove(slotId)
                                }
                            }
                            val resolvedTag = if (page == KeyboardPage.LETTERS && letterChar == null) {
                                "key_top_${keyTestTag(key)}"
                            } else {
                                keyTestTag(key)
                            }
                            Sl8MultiTouchKeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isPressed = (pressedKeyIds[slotId] ?: 0) > 0,
                                keyPressBehavior = keyPressBehavior,
                                onAccessibleClick = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                    emitChar(key)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .onPlaced { coords -> slot.coords = coords }
                                    .onGloballyPositioned { coords -> slot.coords = coords }
                                    .testTag(resolvedTag)
                            )
                        }
                    }

                    // Row 2
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = row2SideInset),
                        horizontalArrangement = Arrangement.spacedBy(keyGap)
                    ) {
                        row2.forEachIndexed { idx, key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            val slotId = "r2_$idx"
                            val slot = keySlots.getOrPut(slotId) {
                                MultiTouchKeySlot(
                                    id = slotId,
                                    label = key,
                                    letterChar = letterChar,
                                    isNumberKey = false
                                )
                            }
                            slot.label = key
                            slot.letterChar = letterChar
                            slot.isNumberKey = false
                            DisposableEffect(slotId) {
                                onDispose {
                                    keySlots.remove(slotId)
                                    pressedKeyIds.remove(slotId)
                                }
                            }
                            Sl8MultiTouchKeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isPressed = (pressedKeyIds[slotId] ?: 0) > 0,
                                keyPressBehavior = keyPressBehavior,
                                onAccessibleClick = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                    emitChar(key)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .onPlaced { coords -> slot.coords = coords }
                                    .onGloballyPositioned { coords -> slot.coords = coords }
                                    .testTag(keyTestTag(key))
                            )
                        }
                    }

                    // Row 3: Shift/Clear + Keys + Backspace
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(keyGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val rowSideWeight = if (row3.size >= 9) 1.25f else 1.45f
                        when (page) {
                            KeyboardPage.LETTERS -> {
                                if (showShiftKey) {
                                    Sl8ShiftKeyCap(
                                        shiftState = shiftState,
                                        keyHeight = keyHeight,
                                        keyShape = keyShape,
                                        palette = palette,
                                        onDownFeedback = {
                                            fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                        },
                                        onClick = {
                                            shiftState = when (shiftState) {
                                                ShiftState.OFF -> ShiftState.SINGLE
                                                ShiftState.SINGLE -> ShiftState.CAPS_LOCK
                                                ShiftState.CAPS_LOCK -> ShiftState.OFF
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(rowSideWeight)
                                            .testTag("key_shift")
                                    )
                                } else {
                                    Sl8ActionKeyCap(
                                        label = stringResource(R.string.keyboard_clear_label),
                                        isAccent = false,
                                        keyHeight = keyHeight,
                                        fontSizeSp = actionFontSize,
                                        keyShape = keyShape,
                                        palette = palette,
                                        onDownFeedback = {
                                            fireFeedback(Sl8KeySound.DELETE, Sl8HapticStrength.KEY_ACTION)
                                        },
                                        onClick = onClear,
                                        modifier = Modifier
                                            .weight(rowSideWeight)
                                            .testTag("key_clear")
                                    )
                                }
                            }

                            KeyboardPage.SYMBOLS_1 -> {
                                Sl8ActionKeyCap(
                                    label = "=\\<",
                                    isAccent = true,
                                    keyHeight = keyHeight,
                                    fontSizeSp = actionFontSize,
                                    keyShape = keyShape,
                                    palette = palette,
                                    onDownFeedback = {
                                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                    },
                                    onClick = { page = KeyboardPage.SYMBOLS_2 },
                                    modifier = Modifier
                                        .weight(rowSideWeight)
                                        .testTag("key_symbols_more")
                                )
                            }

                            KeyboardPage.SYMBOLS_2 -> {
                                Sl8ActionKeyCap(
                                    label = "123",
                                    isAccent = true,
                                    keyHeight = keyHeight,
                                    fontSizeSp = actionFontSize,
                                    keyShape = keyShape,
                                    palette = palette,
                                    onDownFeedback = {
                                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                    },
                                    onClick = { page = KeyboardPage.SYMBOLS_1 },
                                    modifier = Modifier
                                        .weight(rowSideWeight)
                                        .testTag("key_symbols_more")
                                )
                            }
                        }

                        row3.forEachIndexed { idx, key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            val slotId = "r3_$idx"
                            val slot = keySlots.getOrPut(slotId) {
                                MultiTouchKeySlot(
                                    id = slotId,
                                    label = key,
                                    letterChar = letterChar,
                                    isNumberKey = false
                                )
                            }
                            slot.label = key
                            slot.letterChar = letterChar
                            slot.isNumberKey = false
                            DisposableEffect(slotId) {
                                onDispose {
                                    keySlots.remove(slotId)
                                    pressedKeyIds.remove(slotId)
                                }
                            }
                            Sl8MultiTouchKeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isPressed = (pressedKeyIds[slotId] ?: 0) > 0,
                                keyPressBehavior = keyPressBehavior,
                                onAccessibleClick = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                    emitChar(key)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .onPlaced { coords -> slot.coords = coords }
                                    .onGloballyPositioned { coords -> slot.coords = coords }
                                    .testTag(keyTestTag(key))
                            )
                        }

                        Sl8BackspaceKeyCap(
                            keyHeight = keyHeight,
                            keyShape = keyShape,
                            palette = palette,
                            onDownFeedback = {
                                fireFeedback(Sl8KeySound.DELETE, Sl8HapticStrength.KEY_ACTION)
                            },
                            onBackspace = onBackspace,
                            onBackspaceWord = onBackspaceWord,
                            modifier = Modifier
                                .weight(rowSideWeight)
                                .testTag("key_backspace")
                        )
                    }
                }

                // Glowing electric cyan swipe-to-type trajectory overlay
                if (swipeTrailPoints.size >= 2) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val path = Path().apply {
                            moveTo(swipeTrailPoints.first().x, swipeTrailPoints.first().y)
                            for (i in 1 until swipeTrailPoints.size) {
                                lineTo(swipeTrailPoints[i].x, swipeTrailPoints[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = palette.accentColor.copy(alpha = 0.30f),
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = path,
                            color = palette.brightAccentColor,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }

            // Row 4: ?123/ABC + Comma + Clean Spacebar (Cursor Trackpad) + Period + Submit/Return
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sl8ActionKeyCap(
                    label = if (page == KeyboardPage.LETTERS) "?123" else "ABC",
                    isAccent = page != KeyboardPage.LETTERS,
                    keyHeight = keyHeight,
                    fontSizeSp = actionFontSize,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                    },
                    onClick = {
                        page = if (page == KeyboardPage.LETTERS) KeyboardPage.SYMBOLS_1 else KeyboardPage.LETTERS
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("key_mode_toggle")
                )

                Sl8FastActionKeyCap(
                    label = ",",
                    keyHeight = keyHeight,
                    fontSizeSp = if (isCompactLandscape) 15f else 17f * scaleFactor,
                    keyShape = keyShape,
                    palette = palette,
                    keyPressBehavior = keyPressBehavior,
                    isActionStyle = true,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onClick = { onKeyPress(",") },
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("key_COMMA")
                )

                Sl8SpaceKeyCap(
                    keyHeight = keyHeight,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.SPACE, Sl8HapticStrength.KEY_ACTION)
                    },
                    onCursorTickFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onSpacePress = { onKeyPress(" ") },
                    onMoveCursor = onMoveCursor,
                    onMoveCursor2D = onMoveCursor2D,
                    modifier = Modifier
                        .weight(4.1f)
                        .testTag("key_space")
                )

                Sl8FastActionKeyCap(
                    label = ".",
                    keyHeight = keyHeight,
                    fontSizeSp = if (isCompactLandscape) 15f else 17f * scaleFactor,
                    keyShape = keyShape,
                    palette = palette,
                    keyPressBehavior = keyPressBehavior,
                    isActionStyle = true,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onClick = { onKeyPress(".") },
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("key_PERIOD")
                )

                Sl8SubmitKeyCap(
                    label = submitLabel ?: stringResource(R.string.keyboard_launch_label),
                    enabled = submitEnabled,
                    keyHeight = keyHeight,
                    fontSizeSp = actionFontSize,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                    },
                    onClick = onSubmit,
                    modifier = Modifier
                        .weight(1.6f)
                        .testTag("key_submit")
                )
            }
        }
        }

        // Floating Enlarged Key Press Preview Overlay (when POPUP_MAGNIFY behavior is active)
        if (keyPressBehavior == KeyboardKeyPressBehavior.POPUP_MAGNIFY && pressedKeyIds.isNotEmpty()) {
            val rootCoords = rootBoxCoords?.takeIf { it.isAttached }
            if (rootCoords != null) {
                val rootWidthPx = rootCoords.size.width.toFloat()
                val minPopupWPx = with(density) { (56.dp * scaleFactor).toPx() }
                val minPopupHPx = with(density) { (60.dp * scaleFactor).toPx() }
                val gapAbovePx = with(density) { 6.dp.toPx() }
                val edgePadPx = with(density) { 4.dp.toPx() }

                pressedKeyIds.entries
                    .filter { it.value > 0 }
                    .forEach { (slotId, _) ->
                        val slot = keySlots[slotId] ?: return@forEach
                        val childCoords = slot.coords?.takeIf { it.isAttached } ?: return@forEach
                        val rect = runCatching {
                            rootCoords.localBoundingBoxOf(childCoords, clipBounds = false)
                        }.getOrNull() ?: return@forEach

                        val popupWPx = (rect.width * 1.48f).coerceAtLeast(minPopupWPx)
                        val popupHPx = (rect.height * 1.38f).coerceAtLeast(minPopupHPx)
                        val rawX = rect.center.x - popupWPx / 2f
                        val clampedX = rawX.coerceIn(edgePadPx, (rootWidthPx - popupWPx - edgePadPx).coerceAtLeast(edgePadPx))
                        val clampedY = (rect.top - popupHPx - gapAbovePx).coerceAtLeast(edgePadPx)

                        val popupWDp = with(density) { popupWPx.toDp() }
                        val popupHDp = with(density) { popupHPx.toDp() }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                                .zIndex(20f)
                                .size(width = popupWDp, height = popupHDp)
                                .sl8KeySurface(
                                    keyShape = keyShape,
                                    backgroundColor = ObsidianVoid.copy(alpha = 0.96f),
                                    borderWidth = 1.6.dp,
                                    borderColor = palette.brightAccentColor
                                )
                                .testTag("key_press_preview_popup"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(palette.accentColor)
                            )
                            Text(
                                text = slot.label,
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = palette.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (keyFontSize * 1.75f).sp,
                                color = palette.brightAccentColor,
                                maxLines = 1
                            )
                        }
                    }
            }
        }
    }
}

private fun keyTestTag(key: String): String {
    return when (key) {
        "," -> "key_COMMA"
        "." -> "key_PERIOD"
        "'" -> "key_APOSTROPHE"
        "\"" -> "key_QUOTE"
        "?" -> "key_QUESTION"
        "!" -> "key_EXCLAMATION"
        "@" -> "key_AT"
        "#" -> "key_HASH"
        "$" -> "key_DOLLAR"
        "%" -> "key_PERCENT"
        "&" -> "key_AMP"
        "-" -> "key_MINUS"
        "+" -> "key_PLUS"
        "(" -> "key_LPAREN"
        ")" -> "key_RPAREN"
        "*" -> "key_ASTERISK"
        ":" -> "key_COLON"
        ";" -> "key_SEMICOLON"
        "/" -> "key_SLASH"
        "\\" -> "key_BACKSLASH"
        "=" -> "key_EQUALS"
        "<" -> "key_LT"
        ">" -> "key_GT"
        "_" -> "key_UNDERSCORE"
        else -> "key_${key.uppercase()}"
    }
}

@Composable
private fun Sl8SuggestionChip(
    item: Sl8SuggestionItem,
    isPrimary: Boolean,
    chipHeight: Dp,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val isAddDict = item.type == Sl8SuggestionType.ADD_TO_DICTIONARY
    val isConfirmTyped = item.type == Sl8SuggestionType.CONFIRM_TYPED
    val isCorrection = item.type == Sl8SuggestionType.SPELL_CORRECTION || item.isSpellCorrection

    val bgColor = when {
        isPressed -> palette.pressedBg
        isCorrection -> palette.accentColor.copy(alpha = 0.24f)
        isAddDict -> palette.accentColor.copy(alpha = 0.14f)
        isConfirmTyped -> palette.submitBg
        isPrimary -> palette.submitBg
        else -> palette.actionKeyBg
    }
    val borderColor = when {
        isPressed || isCorrection -> palette.brightAccentColor
        isAddDict -> palette.accentColor.copy(alpha = 0.85f)
        isConfirmTyped || isPrimary -> palette.accentColor.copy(alpha = 0.65f)
        else -> palette.keyBorder.copy(alpha = 0.65f)
    }
    val customDesc = when {
        isAddDict -> stringResource(R.string.cd_add_dictionary_word, item.word)
        isConfirmTyped -> stringResource(R.string.cd_confirm_typed_word, item.word)
        else -> item.word
    }

    Row(
        modifier = modifier
            .height(chipHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = bgColor,
                borderWidth = if (isPressed || isPrimary || isCorrection || isAddDict) 1.dp else 0.7.dp,
                borderColor = borderColor
            )
            .semantics { contentDescription = customDesc }
            .sl8FastActionTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            )
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            isCorrection -> {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = palette.brightAccentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            isAddDict -> {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = palette.brightAccentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
        }
        Text(
            text = if (isConfirmTyped || isAddDict) "“${item.word}”" else item.word,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = palette.fontFamily,
            fontSize = if (chipHeight <= 28.dp) 11.sp else 12.5.sp,
            color = when {
                isPressed || isCorrection || isAddDict -> palette.brightAccentColor
                isConfirmTyped || isPrimary -> palette.accentColor
                else -> CyberWhite
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Sl8MultiTouchKeyCap(
    label: String,
    keyHeight: Dp,
    fontSizeSp: Float,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    isPressed: Boolean,
    onAccessibleClick: () -> Unit,
    modifier: Modifier = Modifier,
    keyPressBehavior: KeyboardKeyPressBehavior = KeyboardKeyPressBehavior.POPUP_MAGNIFY,
    isActionStyle: Boolean = false
) {
    val bgColor = when {
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.HIGH_CONTRAST -> CyberWhite
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.SUBTLE -> if (isActionStyle) palette.actionKeyBg else palette.keyBg
        isPressed -> palette.pressedBg
        isActionStyle -> palette.actionKeyBg
        else -> palette.keyBg
    }
    val borderColor = if (isPressed) palette.accentColor else palette.keyBorder
    val borderWidth = when {
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.SUBTLE -> 1.35.dp
        isPressed -> 1.25.dp
        else -> 0.75.dp
    }
    val labelColor = when {
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.HIGH_CONTRAST -> ObsidianVoid
        isPressed -> palette.brightAccentColor
        else -> CyberWhite
    }

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = bgColor,
                borderWidth = borderWidth,
                borderColor = borderColor
            )
            .semantics {
                role = Role.Button
                onClick {
                    onAccessibleClick()
                    true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = labelColor
        )
    }
}

@Composable
private fun Sl8FastActionKeyCap(
    label: String,
    keyHeight: Dp,
    fontSizeSp: Float,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    keyPressBehavior: KeyboardKeyPressBehavior = KeyboardKeyPressBehavior.POPUP_MAGNIFY,
    isActionStyle: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }
    val bgColor = when {
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.HIGH_CONTRAST -> CyberWhite
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.SUBTLE -> if (isActionStyle) palette.actionKeyBg else palette.keyBg
        isPressed -> palette.pressedBg
        isActionStyle -> palette.actionKeyBg
        else -> palette.keyBg
    }
    val borderColor = if (isPressed) palette.accentColor else palette.keyBorder
    val labelColor = when {
        isPressed && keyPressBehavior == KeyboardKeyPressBehavior.HIGH_CONTRAST -> ObsidianVoid
        isPressed -> palette.brightAccentColor
        else -> CyberWhite
    }

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = bgColor,
                borderWidth = if (isPressed) 1.25.dp else 0.75.dp,
                borderColor = borderColor
            )
            .sl8FastActionTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = labelColor
        )
    }
}

@Composable
private fun Sl8ShiftKeyCap(
    shiftState: ShiftState,
    keyHeight: Dp,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val isActive = shiftState != ShiftState.OFF
    val bgColor = when {
        isPressed -> palette.pressedBg
        shiftState == ShiftState.CAPS_LOCK -> palette.accentColor.copy(alpha = 0.24f)
        isActive -> palette.submitBg
        else -> palette.actionKeyBg
    }
    val borderColor = if (isActive || isPressed) palette.accentColor else palette.keyBorder

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = bgColor,
                borderWidth = if (isActive || isPressed) 1.15.dp else 0.75.dp,
                borderColor = borderColor
            )
            .sl8FastActionTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.KeyboardCapslock,
            contentDescription = "Shift",
            tint = if (isActive || isPressed) palette.brightAccentColor else CyberWhite,
            modifier = Modifier.size(if (keyHeight <= 30.dp) 16.dp else 20.dp)
        )
        if (shiftState == ShiftState.CAPS_LOCK) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(12.dp)
                    .height(2.dp)
                    .background(palette.accentColor)
            )
        }
    }
}

@Composable
private fun Sl8BackspaceKeyCap(
    keyHeight: Dp,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onBackspace: () -> Unit,
    onBackspaceWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val desc = stringResource(R.string.cd_keyboard_backspace)
    val latestOnDownFeedback by rememberUpdatedState(onDownFeedback)
    val latestOnBackspace by rememberUpdatedState(onBackspace)
    val latestOnBackspaceWord by rememberUpdatedState(onBackspaceWord)

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = if (isPressed) palette.pressedBg else palette.actionKeyBg,
                borderWidth = if (isPressed) 1.2.dp else 0.75.dp,
                borderColor = if (isPressed) palette.accentColor else palette.keyBorder
            )
            .semantics {
                contentDescription = desc
                role = Role.Button
                onClick {
                    latestOnDownFeedback()
                    latestOnBackspace()
                    true
                }
                onLongClick {
                    latestOnDownFeedback()
                    latestOnBackspaceWord()
                    true
                }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        isPressed = true
                        latestOnDownFeedback()

                        var didWordRepeat = false
                        val repeatJob = launch {
                            delay(380L)
                            didWordRepeat = true
                            while (true) {
                                runCatching {
                                    latestOnDownFeedback()
                                    latestOnBackspaceWord()
                                }
                                delay(165L)
                            }
                        }

                        var releasedNormally = false
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    releasedNormally = change.changedToUp()
                                    change.consume()
                                    break
                                }
                            }
                        } finally {
                            repeatJob.cancel()
                            isPressed = false
                        }
                        if (releasedNormally && !didWordRepeat) {
                            runCatching { latestOnBackspace() }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Backspace,
            contentDescription = null,
            tint = if (isPressed) palette.brightAccentColor else CyberWhite,
            modifier = Modifier.size(if (keyHeight <= 30.dp) 15.dp else 18.dp)
        )
    }
}

@Composable
private fun Sl8SpaceKeyCap(
    keyHeight: Dp,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onCursorTickFeedback: () -> Unit,
    onSpacePress: () -> Unit,
    onMoveCursor: ((Int) -> Unit)?,
    onMoveCursor2D: ((dx: Int, dy: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var isSlidingCursor by remember { mutableStateOf(false) }
    var cursorDirectionLabel by remember { mutableStateOf("") }
    val desc = stringResource(R.string.cd_keyboard_space)
    val latestOnDownFeedback by rememberUpdatedState(onDownFeedback)
    val latestOnCursorTick by rememberUpdatedState(onCursorTickFeedback)
    val latestOnSpacePress by rememberUpdatedState(onSpacePress)
    val latestOnMoveCursor by rememberUpdatedState(onMoveCursor)
    val latestOnMoveCursor2D by rememberUpdatedState(onMoveCursor2D)

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    isSlidingCursor -> palette.accentColor.copy(alpha = 0.28f)
                    isPressed -> palette.pressedBg
                    else -> palette.keyBg
                },
                borderWidth = if (isPressed || isSlidingCursor) 1.2.dp else 0.75.dp,
                borderColor = if (isPressed || isSlidingCursor) palette.accentColor else palette.keyBorder
            )
            .semantics {
                contentDescription = desc
                role = Role.Button
                onClick {
                    latestOnDownFeedback()
                    latestOnSpacePress()
                    true
                }
            }
            .pointerInput(Unit) {
                val slideStartThresholdPx = 14.dp.toPx()
                val stepXPx = 14.dp.toPx()
                val stepYPx = 16.dp.toPx()
                val tolerancePx = 18.dp.toPx()

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isPressed = true
                    isSlidingCursor = false
                    cursorDirectionLabel = ""
                    latestOnDownFeedback()

                    val startX = down.position.x
                    val startY = down.position.y
                    var lastStepX = startX
                    var lastStepY = startY
                    var consumedAsSlide = false
                    var releasedInside = false

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                val pos = change.position
                                releasedInside = change.changedToUp() &&
                                    pos.x >= -tolerancePx &&
                                    pos.x <= size.width + tolerancePx &&
                                    pos.y >= -tolerancePx &&
                                    pos.y <= size.height + tolerancePx
                                change.consume()
                                break
                            }

                            val cursor2D = latestOnMoveCursor2D
                            val cursor1D = latestOnMoveCursor
                            if (cursor2D != null || cursor1D != null) {
                                val curX = change.position.x
                                val curY = change.position.y
                                val totalTravel = hypot(curX - startX, curY - startY)
                                if (!consumedAsSlide && totalTravel >= slideStartThresholdPx) {
                                    consumedAsSlide = true
                                    isSlidingCursor = true
                                    lastStepX = startX
                                    lastStepY = startY
                                }
                                if (consumedAsSlide) {
                                    val deltaX = curX - lastStepX
                                    val deltaY = curY - lastStepY
                                    val stepsX = (deltaX / stepXPx).toInt()
                                    val stepsY = (deltaY / stepYPx).toInt()
                                    if (stepsX != 0 || stepsY != 0) {
                                        cursorDirectionLabel = when {
                                            stepsY < 0 -> "▲"
                                            stepsY > 0 -> "▼"
                                            stepsX < 0 -> "◀"
                                            else -> "▶"
                                        }
                                        runCatching {
                                            if (cursor2D != null) {
                                                cursor2D(stepsX, stepsY)
                                            } else if (stepsX != 0) {
                                                cursor1D?.invoke(stepsX)
                                            }
                                            latestOnCursorTick()
                                        }
                                        if (stepsX != 0) lastStepX += stepsX * stepXPx
                                        if (stepsY != 0) lastStepY += stepsY * stepYPx
                                    }
                                    change.consume()
                                }
                            }
                        }
                    } finally {
                        isPressed = false
                        isSlidingCursor = false
                        cursorDirectionLabel = ""
                    }
                    if (!consumedAsSlide && releasedInside) {
                        runCatching { latestOnSpacePress() }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isSlidingCursor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "◀ ▲ ▼ ▶",
                    fontFamily = palette.fontFamily,
                    fontSize = 10.sp,
                    color = palette.brightAccentColor
                )
                if (cursorDirectionLabel.isNotEmpty()) {
                    Text(
                        text = cursorDirectionLabel,
                        fontFamily = palette.fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberWhite
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(2.dp)
                    .background(
                        if (isPressed) {
                            palette.brightAccentColor
                        } else {
                            palette.accentColor.copy(alpha = 0.55f)
                        }
                    )
            )
        }
    }
}

@Composable
private fun Sl8ActionKeyCap(
    label: String,
    isAccent: Boolean,
    keyHeight: Dp,
    fontSizeSp: Float,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    isPressed -> palette.pressedBg
                    isAccent -> palette.submitBg
                    else -> palette.actionKeyBg
                },
                borderWidth = if (isPressed || isAccent) 1.1.dp else 0.75.dp,
                borderColor = if (isPressed || isAccent) palette.accentColor else palette.keyBorder
            )
            .sl8FastActionTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = if (isAccent || isPressed) palette.accentColor else TitaniumSilver
        )
    }
}

@Composable
private fun Sl8SubmitKeyCap(
    label: String,
    enabled: Boolean,
    keyHeight: Dp,
    fontSizeSp: Float,
    keyShape: KeyboardKeyShape,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val bgColor = when {
        !enabled -> palette.actionKeyBg
        isPressed -> palette.pressedBg
        else -> palette.submitBg
    }
    val borderColor = when {
        !enabled -> palette.keyBorder
        isPressed -> palette.brightAccentColor
        else -> palette.accentColor
    }

    Row(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = bgColor,
                borderWidth = if (enabled) 1.15.dp else 0.75.dp,
                borderColor = borderColor
            )
            .sl8FastActionTouch(
                enabled = enabled,
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardReturn,
            contentDescription = null,
            tint = if (enabled) palette.brightAccentColor else TitaniumSilver.copy(alpha = 0.45f),
            modifier = Modifier.size(if (keyHeight <= 30.dp) 13.dp else 15.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = if (enabled) palette.brightAccentColor else TitaniumSilver.copy(alpha = 0.45f)
        )
    }
}
