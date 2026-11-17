package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.KeyboardCapslock
import androidx.compose.material.icons.outlined.KeyboardHide
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.Exo2Family
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.JuraClockFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TitaniumSilver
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
        KeyboardKeyShape.CHAMFER -> CutCornerShape(6.dp)
        KeyboardKeyShape.ROUNDED -> RoundedCornerShape(8.dp)
        KeyboardKeyShape.UNDERLINE -> RectangleShape
    }
}

fun keyboardLetterRows(layoutMode: KeyboardLayoutMode): Triple<List<String>, List<String>, List<String>> {
    return when (layoutMode) {
        KeyboardLayoutMode.QWERTY -> Triple(
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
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
        KeyboardLayoutMode.AZERTY -> Triple(
            listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L", "M"),
            listOf("W", "X", "C", "V", "B", "N")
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
            .background(backgroundColor.copy(alpha = (backgroundColor.alpha * 0.72f).coerceAtLeast(0.16f)))
            .drawBehind {
                val strokePx = borderWidth.toPx().coerceAtLeast(1.25.dp.toPx())
                drawLine(
                    color = borderColor,
                    start = Offset(3.dp.toPx(), size.height - strokePx / 2f),
                    end = Offset(size.width - 3.dp.toPx(), size.height - strokePx / 2f),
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
        KeyboardAccentMode.SILVER -> BrushedSilver to Color.White
        KeyboardAccentMode.ICE -> CyanBright to Color.White
    }

    val panelBrush = when (frostMode) {
        KeyboardFrostMode.SHEER -> Brush.verticalGradient(
            colors = listOf(
                Color(0x5E0D1520),
                Color(0x78060A10),
                Color(0x8E030509)
            )
        )
        KeyboardFrostMode.FROSTED -> Brush.verticalGradient(
            colors = listOf(
                Color(0x9E0D1520),
                Color(0xB8060A10),
                Color(0xCC030509)
            )
        )
        KeyboardFrostMode.SOLID -> Brush.verticalGradient(
            colors = listOf(
                Color(0xE80D1520),
                Color(0xF2060A10),
                Color(0xF8030509)
            )
        )
    }

    val (keyBg, actionKeyBg) = when (frostMode) {
        KeyboardFrostMode.SHEER -> Color(0x4216202C) to Color(0x520B1017)
        KeyboardFrostMode.FROSTED -> Color(0x6616202C) to Color(0x780B1017)
        KeyboardFrostMode.SOLID -> Color(0xCC16202C) to Color(0xDE0B1017)
    }

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            BrushedSilver.copy(alpha = if (frostMode == KeyboardFrostMode.SHEER) 0.11f else 0.08f),
            Color.Transparent,
            accent.copy(alpha = 0.07f)
        )
    )

    return KeyboardVisualPalette(
        panelBrush = panelBrush,
        frostSheenBrush = sheenBrush,
        keyBg = keyBg,
        actionKeyBg = actionKeyBg,
        pressedBg = accent.copy(alpha = 0.30f),
        submitBg = accent.copy(alpha = 0.15f),
        accentColor = accent,
        brightAccentColor = brightAccent,
        keyBorder = Color(0x4AD8E0EA),
        fontFamily = keyboardFontFamily(fontStyle)
    )
}

/**
 * Low-latency keyboard touch handler:
 * - Highlights & triggers audio/haptic immediately on pointer DOWN (zero frame lag).
 * - Ignores touchSlop cancellation so fast two-thumb rolling taps never drop characters.
 * - Keeps standard semantics onClick intact for accessibility and Compose UI tests.
 */
private fun Modifier.sl8FastKeyTouch(
    enabled: Boolean = true,
    isSwipeBlocking: () -> Boolean = { false },
    onPressedChange: (Boolean) -> Unit,
    onDownFeedback: () -> Unit = {},
    onTrigger: () -> Unit,
    onLongPressTrigger: (() -> Unit)? = null
): Modifier = composed {
    val latestEnabled by rememberUpdatedState(enabled)
    val latestIsSwipeBlocking by rememberUpdatedState(isSwipeBlocking)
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
                            if (!latestIsSwipeBlocking()) {
                                longPressed = true
                                lp()
                            }
                        }
                    }

                    var releasedInside = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            val pos = change.position
                            releasedInside = change.changedToUpIgnoreConsumed() &&
                                pos.x >= -tolerancePx &&
                                pos.x <= size.width + tolerancePx &&
                                pos.y >= -tolerancePx &&
                                pos.y <= size.height + tolerancePx
                            change.consume()
                            break
                        }
                    }

                    longPressJob?.cancel()
                    latestOnPressed(false)
                    if (releasedInside && !longPressed && !latestIsSwipeBlocking() && latestEnabled) {
                        latestOnTrigger()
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
    swipeEnabled: Boolean = true,
    onSwipeWord: ((String, List<String>) -> Unit)? = null,
    onVoiceClick: (() -> Unit)? = null,
    isVoiceListening: Boolean = false,
    extraVocabulary: List<String> = emptyList(),
    matchCount: Int? = null,
    submitEnabled: Boolean = true,
    showShiftKey: Boolean = false,
    showSystemSwitch: Boolean = false,
    onSwitchSystemKeyboard: (() -> Unit)? = null,
    submitLabel: String? = null,
    soundEnabled: Boolean = true,
    onToggleSound: (() -> Unit)? = null,
    hapticEnabled: Boolean = true,
    hapticLevel: KeyboardHapticLevel = KeyboardHapticLevel.CRISP,
    heightMode: KeyboardHeightMode = KeyboardHeightMode.STANDARD,
    accentMode: KeyboardAccentMode = KeyboardAccentMode.CYAN,
    frostMode: KeyboardFrostMode = KeyboardFrostMode.FROSTED,
    fontStyle: KeyboardFontStyle = KeyboardFontStyle.JETBRAINS_MONO,
    showNumberRow: Boolean = false,
    suggestionsEnabled: Boolean = true,
    suggestions: List<String> = emptyList(),
    onSuggestionSelected: ((String) -> Unit)? = null,
    soundProfile: KeyboardSoundProfile = KeyboardSoundProfile.CRYSTAL,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    layoutMode: KeyboardLayoutMode = KeyboardLayoutMode.QWERTY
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
    val isUpper = shiftState != ShiftState.OFF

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
        KeyboardPage.SYMBOLS_1 -> listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        KeyboardPage.SYMBOLS_2 -> listOf("~", "`", "|", "\\", "/", "^", "=", "<", ">", "°")
    }

    val row2 = when (page) {
        KeyboardPage.LETTERS -> layoutRow2.map {
            if (!showShiftKey || isUpper) it else it.lowercase()
        }
        KeyboardPage.SYMBOLS_1 -> listOf("@", "#", "$", "%", "&", "-", "+", "(", ")")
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

    // Use screen configuration orientation & aspect ratio directly so portrait constrained parents
    // (such as IME frames or bottom sheets) never falsely trigger landscape compact sizing.
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp
    val screenHeightDp = configuration.screenHeightDp.dp
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
        screenWidthDp > screenHeightDp
    val isNarrowPortrait = !isLandscape && screenWidthDp < 360.dp

    val hasSuggestions = suggestionsEnabled && suggestions.isNotEmpty() && onSuggestionSelected != null
    val displayNumberRow = showNumberRow && page == KeyboardPage.LETTERS

    val verticalSpacing = if (isLandscape) 4.dp else 7.dp
    val keyGap = if (isNarrowPortrait) 4.dp else 5.dp
    val verticalPadding = if (isLandscape) 4.dp else 9.dp
    val headerHeight = if (isLandscape) 28.dp else 48.dp
    val suggestionHeight = if (isLandscape) 26.dp else 38.dp
    val numberRowCount = if (displayNumberRow) 1 else 0
    val totalKeyRows = 4 + numberRowCount

    val portraitBaseKeyHeight = when (heightMode) {
        KeyboardHeightMode.COMPACT -> 42.dp
        KeyboardHeightMode.STANDARD -> 47.dp
        KeyboardHeightMode.TALL -> 54.dp
    }

    val keyHeight = if (!isLandscape) {
        if (displayNumberRow && heightMode == KeyboardHeightMode.TALL) 49.dp else portraitBaseKeyHeight
    } else {
        // In horizontal view, keep full keyboard + header + suggestions comfortably inside screen height
        val heightFactor = when (heightMode) {
            KeyboardHeightMode.COMPACT -> 0.90f
            KeyboardHeightMode.STANDARD -> 1.0f
            KeyboardHeightMode.TALL -> 1.08f
        }
        val maxAllowedTotal = (screenHeightDp * 0.62f * heightFactor).coerceIn(168.dp, 236.dp)
        val overhead = verticalPadding * 2 +
            headerHeight +
            (if (hasSuggestions) suggestionHeight + verticalSpacing else 0.dp) +
            verticalSpacing * totalKeyRows
        val computed = (maxAllowedTotal - overhead) / totalKeyRows.toFloat()
        computed.coerceIn(if (displayNumberRow) 21.dp else 25.dp, 34.dp)
    }

    val numberKeyHeight = if (isLandscape) {
        (keyHeight * 0.88f).coerceAtLeast(20.dp)
    } else {
        (keyHeight * 0.78f).coerceAtLeast(34.dp)
    }

    val keyFontSize = if (isLandscape) 13.5f else 15f
    val actionFontSize = if (isLandscape) 10f else 11f
    val row2SideInset = when {
        row2.size >= 10 -> 0.dp
        isLandscape -> 10.dp
        isNarrowPortrait -> 10.dp
        else -> 14.dp
    }
    val maxPanelWidth = if (isLandscape) 860.dp else 600.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sl8_builtin_keyboard"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxPanelWidth)
                .fillMaxWidth()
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
                            palette.accentColor.copy(alpha = 0.78f),
                            palette.keyBorder
                        )
                    ),
                    shape = RectangleShape
                )
                .padding(
                    horizontal = if (isLandscape) 10.dp else if (isNarrowPortrait) 6.dp else 8.dp,
                    vertical = verticalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
        ) {
            // Compact HUD Keyboard Header Bar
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
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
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
                        color = if (isVoiceListening) palette.accentColor else BrushedSilver.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (matchCount != null && !isVoiceListening) {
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
                    val iconBtnWidth = if (isNarrowPortrait) 40.dp else 44.dp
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
                                modifier = Modifier.size(if (isLandscape) 16.dp else 18.dp)
                            )
                        }
                    }

                    if (onToggleSound != null) {
                        IconButton(
                            onClick = {
                                if (!soundEnabled) {
                                    soundEngine.play(Sl8KeySound.STANDARD, soundProfile)
                                }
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
                                modifier = Modifier.size(if (isLandscape) 16.dp else 18.dp)
                            )
                        }
                    }

                    if (showSystemSwitch && onSwitchSystemKeyboard != null) {
                        IconButton(
                            onClick = {
                                fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                                onSwitchSystemKeyboard()
                            },
                            modifier = Modifier
                                .width(iconBtnWidth)
                                .height(headerHeight)
                                .testTag("keyboard_switch_ime_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = stringResource(R.string.cd_keyboard_switch_ime),
                                tint = TitaniumSilver,
                                modifier = Modifier.size(if (isLandscape) 16.dp else 18.dp)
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
                            tint = BrushedSilver,
                            modifier = Modifier.size(if (isLandscape) 16.dp else 18.dp)
                        )
                    }
                }
            }

            // Suggested Words Strip (Sharp Rectangular Frosted Chips)
            if (hasSuggestions) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("keyboard_suggestions_bar"),
                    horizontalArrangement = Arrangement.spacedBy(keyGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    suggestions.take(3).forEachIndexed { index, word ->
                        Sl8SuggestionChip(
                            word = word,
                            isPrimary = index == 0,
                            chipHeight = suggestionHeight,
                            keyShape = keyShape,
                            palette = palette,
                            onDownFeedback = {
                                fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_ACTION)
                            },
                            onClick = { onSuggestionSelected?.invoke(word) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("suggestion_chip_$index")
                        )
                    }
                }
            }

            // Optional Dedicated Number Row (1–0)
            if (displayNumberRow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("keyboard_number_row"),
                    horizontalArrangement = Arrangement.spacedBy(keyGap)
                ) {
                    numberRowKeys.forEach { digit ->
                        Sl8KeyCap(
                            label = digit,
                            keyHeight = numberKeyHeight,
                            fontSizeSp = if (isLandscape) 12f else 13.5f,
                            keyShape = keyShape,
                            palette = palette,
                            isActionStyle = true,
                            onDownFeedback = {
                                fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                            },
                            onClick = { onKeyPress(digit) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag(keyTestTag(digit))
                        )
                    }
                }
            }

            val canSwipeLetters = swipeEnabled && page == KeyboardPage.LETTERS && onSwipeWord != null
            val letterBoundsRoot = remember { mutableStateMapOf<Char, Rect>() }
            LaunchedEffect(layoutMode, page) {
                letterBoundsRoot.clear()
            }
            var lettersRootOrigin by remember { mutableStateOf(Offset.Zero) }
            var lettersBoxSize by remember { mutableStateOf(IntSize.Zero) }
            val swipeTrailPoints = remember { mutableStateListOf<Offset>() }
            var isSwipeGestureActive by remember { mutableStateOf(false) }

            val latestCanSwipe by rememberUpdatedState(canSwipeLetters)
            val latestOnSwipeWord by rememberUpdatedState(onSwipeWord)
            val latestExtraVocab by rememberUpdatedState(extraVocabulary)
            val latestIsUpper by rememberUpdatedState(showShiftKey && isUpper)
            val latestShiftState by rememberUpdatedState(shiftState)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        lettersRootOrigin = coords.positionInRoot()
                        lettersBoxSize = coords.size
                    }
                    .pointerInput(Unit) {
                        val swipeSlopPx = 18.dp.toPx()
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            if (!latestCanSwipe) return@awaitEachGesture

                            val trackingId: PointerId = down.id
                            val startPos = down.position
                            var engaged = false
                            var abortedMultiTouch = false
                            val localPoints = mutableListOf(startPos)
                            val visitedChars = mutableListOf<Char>()

                            fun hitLetter(localPt: Offset): Char? {
                                val rootPt = lettersRootOrigin + localPt
                                return letterBoundsRoot.entries.firstOrNull { (_, rect) ->
                                    rect.contains(rootPt)
                                }?.key
                            }

                            hitLetter(startPos)?.let { visitedChars.add(it) }

                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount > 1 && !engaged) {
                                    // Two-thumb fast rolling tap detected: never treat as swipe
                                    abortedMultiTouch = true
                                    break
                                }
                                val change = event.changes.firstOrNull { it.id == trackingId } ?: break
                                if (!change.pressed) {
                                    break
                                }
                                val pos = change.position
                                val travel = hypot(pos.x - startPos.x, pos.y - startPos.y)
                                if (!engaged && travel >= swipeSlopPx) {
                                    engaged = true
                                    isSwipeGestureActive = true
                                    swipeTrailPoints.clear()
                                    swipeTrailPoints.addAll(localPoints)
                                }
                                if (engaged) {
                                    val last = localPoints.lastOrNull()
                                    if (last == null || hypot(pos.x - last.x, pos.y - last.y) >= 4f) {
                                        localPoints.add(pos)
                                        swipeTrailPoints.add(pos)
                                        hitLetter(pos)?.let { ch ->
                                            if (visitedChars.lastOrNull() != ch) {
                                                visitedChars.add(ch)
                                            }
                                        }
                                    }
                                } else {
                                    localPoints.add(pos)
                                }
                            }

                            if (!abortedMultiTouch && engaged && visitedChars.size >= 2) {
                                val w = lettersBoxSize.width.toFloat().coerceAtLeast(1f)
                                val h = lettersBoxSize.height.toFloat().coerceAtLeast(1f)
                                val normalizedPts = localPoints.map { pt ->
                                    (pt.x / w).coerceIn(0f, 1f) to (pt.y / h).coerceIn(0f, 1f)
                                }
                                val normalizedCenters = letterBoundsRoot.mapValues { (_, rect) ->
                                    val c = rect.center - lettersRootOrigin
                                    (c.x / w).coerceIn(0f, 1f) to (c.y / h).coerceIn(0f, 1f)
                                }
                                val matches = Sl8WordSuggester.decodeSwipePath(
                                    visitedKeys = visitedChars,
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
                                    fireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                                    latestOnSwipeWord?.invoke(top, matches)
                                    if (latestShiftState == ShiftState.SINGLE) {
                                        shiftState = ShiftState.OFF
                                    }
                                }
                            }

                            isSwipeGestureActive = false
                            swipeTrailPoints.clear()
                        }
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing)
                ) {
                    // Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(keyGap)
                    ) {
                        row1.forEach { key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            val resolvedTag = if (page == KeyboardPage.LETTERS && letterChar == null) {
                                "key_top_${keyTestTag(key)}"
                            } else {
                                keyTestTag(key)
                            }
                            Sl8KeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isSwipeBlocking = { isSwipeGestureActive },
                                onDownFeedback = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                },
                                onClick = { emitChar(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (letterChar != null) {
                                            Modifier.onGloballyPositioned { coords ->
                                                letterBoundsRoot[letterChar] = coords.boundsInRoot()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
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
                        row2.forEach { key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            Sl8KeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isSwipeBlocking = { isSwipeGestureActive },
                                onDownFeedback = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                },
                                onClick = { emitChar(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (letterChar != null) {
                                            Modifier.onGloballyPositioned { coords ->
                                                letterBoundsRoot[letterChar] = coords.boundsInRoot()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag(keyTestTag(key))
                            )
                        }
                    }

                    // Row 3: Shift/Clear (LETTERS) or Secondary Symbol Page (=\< / 123) + Keys + Backspace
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

                        row3.forEach { key ->
                            val letterChar = if (page == KeyboardPage.LETTERS) {
                                key.firstOrNull()?.takeIf { it.isLetter() }?.lowercaseChar()
                            } else null
                            Sl8KeyCap(
                                label = key,
                                keyHeight = keyHeight,
                                fontSizeSp = keyFontSize,
                                keyShape = keyShape,
                                palette = palette,
                                isSwipeBlocking = { isSwipeGestureActive },
                                onDownFeedback = {
                                    fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                                },
                                onClick = { emitChar(key) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (letterChar != null) {
                                            Modifier.onGloballyPositioned { coords ->
                                                letterBoundsRoot[letterChar] = coords.boundsInRoot()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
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
                            onWordRepeatFeedback = {
                                fireFeedback(Sl8KeySound.DELETE, Sl8HapticStrength.KEY_TAP)
                            },
                            onBackspace = onBackspace,
                            onBackspaceWord = onBackspaceWord,
                            modifier = Modifier
                                .weight(rowSideWeight)
                                .testTag("key_backspace")
                        )
                    }
                }

                // Glowing Swipe-to-Type Trail Overlay
                if (isSwipeGestureActive && swipeTrailPoints.size >= 2) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val trailPath = Path().apply {
                            moveTo(swipeTrailPoints.first().x, swipeTrailPoints.first().y)
                            for (i in 1 until swipeTrailPoints.size) {
                                lineTo(swipeTrailPoints[i].x, swipeTrailPoints[i].y)
                            }
                        }
                        drawPath(
                            path = trailPath,
                            color = palette.accentColor.copy(alpha = 0.28f),
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = trailPath,
                            color = palette.brightAccentColor,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }

            // Row 4: Mode Toggle (123/ABC) + Comma (,) + Blank Frosted Spacebar Trackpad + Period (.) + Submit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sl8ActionKeyCap(
                    label = if (page == KeyboardPage.LETTERS) "123" else "ABC",
                    isAccent = page != KeyboardPage.LETTERS,
                    keyHeight = keyHeight,
                    fontSizeSp = actionFontSize,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.RETURN, Sl8HapticStrength.KEY_ACTION)
                    },
                    onClick = {
                        page = if (page == KeyboardPage.LETTERS) {
                            KeyboardPage.SYMBOLS_1
                        } else {
                            KeyboardPage.LETTERS
                        }
                    },
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("key_mode_toggle")
                )

                Sl8KeyCap(
                    label = ",",
                    keyHeight = keyHeight,
                    fontSizeSp = if (isLandscape) 15f else 17f,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onClick = { emitChar(",") },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("key_COMMA")
                )

                Sl8SpaceKeyCap(
                    keyHeight = keyHeight,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.SPACE, Sl8HapticStrength.KEY_TAP)
                    },
                    onCursorStepFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onClick = { onKeyPress(" ") },
                    onMoveCursor = onMoveCursor,
                    modifier = Modifier
                        .weight(3.2f)
                        .testTag("key_space")
                )

                Sl8KeyCap(
                    label = ".",
                    keyHeight = keyHeight,
                    fontSizeSp = if (isLandscape) 15f else 17f,
                    keyShape = keyShape,
                    palette = palette,
                    onDownFeedback = {
                        fireFeedback(Sl8KeySound.STANDARD, Sl8HapticStrength.KEY_TAP)
                    },
                    onClick = { emitChar(".") },
                    modifier = Modifier
                        .weight(0.9f)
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
                        .weight(1.65f)
                        .testTag("key_submit")
                )
            }
        }
    }
}

private fun keyTestTag(key: String): String {
    return when (key) {
        "," -> "key_COMMA"
        "." -> "key_PERIOD"
        ";" -> "key_SEMICOLON"
        ":" -> "key_COLON"
        "'" -> "key_APOSTROPHE"
        "\"" -> "key_QUOTE"
        "!" -> "key_EXCLAIM"
        "?" -> "key_QUESTION"
        "@" -> "key_AT"
        "#" -> "key_HASH"
        "$" -> "key_DOLLAR"
        "%" -> "key_PERCENT"
        "&" -> "key_AMP"
        "-" -> "key_MINUS"
        "+" -> "key_PLUS"
        "(" -> "key_LPAREN"
        ")" -> "key_RPAREN"
        "*" -> "key_STAR"
        "~" -> "key_TILDE"
        "`" -> "key_BACKTICK"
        "|" -> "key_PIPE"
        "\\" -> "key_BACKSLASH"
        "/" -> "key_SLASH"
        "^" -> "key_CARET"
        "=" -> "key_EQUALS"
        "<" -> "key_LT"
        ">" -> "key_GT"
        "[" -> "key_LBRACKET"
        "]" -> "key_RBRACKET"
        "{" -> "key_LBRACE"
        "}" -> "key_RBRACE"
        "_" -> "key_UNDERSCORE"
        else -> "key_${key.uppercase()}"
    }
}

@Composable
private fun Sl8SuggestionChip(
    word: String,
    isPrimary: Boolean,
    chipHeight: Dp = 38.dp,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(chipHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    isPressed -> palette.pressedBg
                    isPrimary -> palette.submitBg
                    else -> palette.actionKeyBg
                },
                borderWidth = if (isPressed || isPrimary) 0.9.dp else 0.75.dp,
                borderColor = if (isPressed || isPrimary) palette.accentColor.copy(alpha = 0.78f) else palette.keyBorder
            )
            .sl8FastKeyTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = word,
            fontFamily = palette.fontFamily,
            fontSize = if (chipHeight < 32.dp) 11.sp else 12.sp,
            color = if (isPrimary || isPressed) palette.accentColor else BrushedSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Sl8SpaceKeyCap(
    keyHeight: Dp = 47.dp,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onCursorStepFeedback: () -> Unit = {},
    onClick: () -> Unit,
    onMoveCursor: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var isTrackpadActive by remember { mutableStateOf(false) }
    val spaceDesc = stringResource(R.string.cd_keyboard_space)
    val latestOnDownFeedback by rememberUpdatedState(onDownFeedback)
    val latestOnStepFeedback by rememberUpdatedState(onCursorStepFeedback)
    val latestOnClick by rememberUpdatedState(onClick)
    val latestOnMoveCursor by rememberUpdatedState(onMoveCursor)

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    isTrackpadActive -> palette.submitBg
                    isPressed -> palette.pressedBg
                    else -> palette.keyBg
                },
                borderWidth = if (isPressed || isTrackpadActive) 1.2.dp else 0.75.dp,
                borderColor = if (isPressed || isTrackpadActive) palette.accentColor else palette.keyBorder
            )
            .semantics {
                role = Role.Button
                contentDescription = spaceDesc
                onClick {
                    latestOnDownFeedback()
                    latestOnClick()
                    true
                }
            }
            .pointerInput(Unit) {
                val tolerancePx = 18.dp.toPx()
                val engageDragPx = 12.dp.toPx()
                val stepPx = 14.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isPressed = true
                    latestOnDownFeedback()

                    val moveCallback = latestOnMoveCursor
                    val startX = down.position.x
                    var accumDx = 0f
                    var lastX = startX
                    var trackpadEngaged = false
                    var releasedInside = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            val pos = change.position
                            releasedInside = change.changedToUpIgnoreConsumed() &&
                                pos.x >= -tolerancePx &&
                                pos.x <= size.width + tolerancePx &&
                                pos.y >= -tolerancePx &&
                                pos.y <= size.height + tolerancePx
                            change.consume()
                            break
                        }

                        if (moveCallback != null) {
                            val curX = change.position.x
                            if (!trackpadEngaged && abs(curX - startX) >= engageDragPx) {
                                trackpadEngaged = true
                                isTrackpadActive = true
                                accumDx = curX - startX
                            } else if (trackpadEngaged) {
                                accumDx += (curX - lastX)
                            }
                            lastX = curX

                            if (trackpadEngaged) {
                                change.consume()
                                while (abs(accumDx) >= stepPx) {
                                    val dir = if (accumDx > 0f) 1 else -1
                                    latestOnStepFeedback()
                                    moveCallback(dir)
                                    accumDx -= dir * stepPx
                                }
                            }
                        }
                    }

                    isPressed = false
                    isTrackpadActive = false
                    if (!trackpadEngaged && releasedInside) {
                        latestOnClick()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isTrackpadActive) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "<",
                    fontFamily = palette.fontFamily,
                    fontSize = 11.sp,
                    color = palette.accentColor
                )
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(palette.brightAccentColor)
                )
                Text(
                    text = ">",
                    fontFamily = palette.fontFamily,
                    fontSize = 11.sp,
                    color = palette.accentColor
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(if (isPressed) palette.accentColor else BrushedSilver.copy(alpha = 0.5f))
            )
        }
    }
}

@Composable
private fun Sl8ShiftKeyCap(
    shiftState: ShiftState,
    keyHeight: Dp = 47.dp,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val active = shiftState != ShiftState.OFF || isPressed

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = if (active) palette.pressedBg else palette.actionKeyBg,
                borderWidth = if (shiftState == ShiftState.CAPS_LOCK) 1.4.dp else if (active) 1.dp else 0.75.dp,
                borderColor = if (active) palette.accentColor else palette.keyBorder
            )
            .sl8FastKeyTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.KeyboardCapslock,
            contentDescription = "Shift",
            tint = if (active) palette.accentColor else BrushedSilver,
            modifier = Modifier.size(if (keyHeight < 36.dp) 17.dp else 19.dp)
        )
    }
}

@Composable
private fun Sl8KeyCap(
    label: String,
    keyHeight: Dp = 47.dp,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSwipeBlocking: () -> Boolean = { false },
    fontSizeSp: Float = 15f,
    isActionStyle: Boolean = false,
    textColor: Color = BrushedSilver
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    isPressed -> palette.pressedBg
                    isActionStyle -> palette.actionKeyBg
                    else -> palette.keyBg
                },
                borderWidth = if (isPressed) 1.2.dp else 0.75.dp,
                borderColor = if (isPressed) palette.accentColor else palette.keyBorder
            )
            .sl8FastKeyTouch(
                isSwipeBlocking = isSwipeBlocking,
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = if (isPressed) palette.brightAccentColor else textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun Sl8ActionKeyCap(
    label: String,
    isAccent: Boolean,
    keyHeight: Dp = 47.dp,
    fontSizeSp: Float = 11f,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val lit = isAccent || isPressed

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = if (lit) palette.pressedBg else palette.actionKeyBg,
                borderWidth = if (lit) 1.dp else 0.75.dp,
                borderColor = if (lit) palette.accentColor else palette.keyBorder
            )
            .sl8FastKeyTouch(
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = if (lit) palette.accentColor else BrushedSilver.copy(alpha = 0.85f),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun Sl8BackspaceKeyCap(
    keyHeight: Dp = 47.dp,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onWordRepeatFeedback: () -> Unit = onDownFeedback,
    onBackspace: () -> Unit,
    onBackspaceWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val desc = stringResource(R.string.cd_keyboard_backspace)
    val latestOnDownFeedback by rememberUpdatedState(onDownFeedback)
    val latestOnWordRepeatFeedback by rememberUpdatedState(onWordRepeatFeedback)
    val latestOnBackspace by rememberUpdatedState(onBackspace)
    val latestOnBackspaceWord by rememberUpdatedState(onBackspaceWord)

    Box(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = if (isPressed) palette.pressedBg else palette.actionKeyBg,
                borderWidth = if (isPressed) 1.dp else 0.75.dp,
                borderColor = if (isPressed) palette.accentColor else palette.keyBorder
            )
            .semantics {
                role = Role.Button
                contentDescription = desc
                onClick {
                    latestOnDownFeedback()
                    latestOnBackspace()
                    true
                }
                onLongClick {
                    latestOnWordRepeatFeedback()
                    latestOnBackspaceWord()
                    true
                }
            }
            .pointerInput(Unit) {
                val tolerancePx = 16.dp.toPx()
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        isPressed = true
                        latestOnDownFeedback()

                        var repeatedWord = false
                        val repeatJob = launch {
                            delay(380L)
                            repeatedWord = true
                            while (true) {
                                latestOnWordRepeatFeedback()
                                latestOnBackspaceWord()
                                delay(115L)
                            }
                        }

                        var releasedInside = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                val pos = change.position
                                releasedInside = change.changedToUpIgnoreConsumed() &&
                                    pos.x >= -tolerancePx &&
                                    pos.x <= size.width + tolerancePx &&
                                    pos.y >= -tolerancePx &&
                                    pos.y <= size.height + tolerancePx
                                change.consume()
                                break
                            }
                        }

                        repeatJob.cancel()
                        isPressed = false
                        if (!repeatedWord && releasedInside) {
                            latestOnBackspace()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Backspace,
            contentDescription = null,
            tint = if (isPressed) palette.accentColor else BrushedSilver,
            modifier = Modifier.size(if (keyHeight < 36.dp) 16.dp else 18.dp)
        )
    }
}

@Composable
private fun Sl8SubmitKeyCap(
    label: String,
    enabled: Boolean,
    keyHeight: Dp = 47.dp,
    fontSizeSp: Float = 11f,
    keyShape: KeyboardKeyShape = KeyboardKeyShape.SHARP,
    palette: KeyboardVisualPalette,
    onDownFeedback: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(keyHeight)
            .sl8KeySurface(
                keyShape = keyShape,
                backgroundColor = when {
                    !enabled -> palette.actionKeyBg
                    isPressed -> palette.accentColor.copy(alpha = 0.34f)
                    else -> palette.submitBg
                },
                borderWidth = if (enabled) 1.1.dp else 0.75.dp,
                borderColor = if (enabled) palette.accentColor else palette.keyBorder
            )
            .sl8FastKeyTouch(
                enabled = enabled,
                onPressedChange = { isPressed = it },
                onDownFeedback = onDownFeedback,
                onTrigger = onClick
            )
            .padding(horizontal = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardReturn,
            contentDescription = null,
            tint = if (enabled) palette.accentColor else TitaniumSilver.copy(alpha = 0.5f),
            modifier = Modifier.size(if (keyHeight < 36.dp) 13.dp else 14.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            fontFamily = palette.fontFamily,
            fontSize = fontSizeSp.sp,
            color = if (enabled) palette.accentColor else TitaniumSilver.copy(alpha = 0.5f),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}
