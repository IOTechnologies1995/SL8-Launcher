package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TitaniumSilver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyboardSettingsSheet(
    preferences: LauncherPreferences,
    isImeEnabled: Boolean,
    isImeDefault: Boolean,
    onSetupSystemKeyboard: () -> Unit,
    onKeyboardLayoutModeChange: (KeyboardLayoutMode) -> Unit,
    onKeyboardFrostModeChange: (KeyboardFrostMode) -> Unit,
    onKeyboardAccentModeChange: (KeyboardAccentMode) -> Unit,
    onKeyboardKeyShapeChange: (KeyboardKeyShape) -> Unit,
    onKeyboardHeightModeChange: (KeyboardHeightMode) -> Unit,
    onKeyboardFontStyleChange: (KeyboardFontStyle) -> Unit,
    onKeyboardShowNumberRowChange: (Boolean) -> Unit,
    onKeyboardSoundChange: (Boolean) -> Unit,
    onKeyboardSoundProfileChange: (KeyboardSoundProfile) -> Unit,
    onKeyboardHapticChange: (Boolean) -> Unit,
    onKeyboardHapticLevelChange: (KeyboardHapticLevel) -> Unit,
    onKeyboardSwipeEnabledChange: (Boolean) -> Unit,
    onKeyboardSuggestionsEnabledChange: (Boolean) -> Unit,
    onKeyboardSpellCheckEnabledChange: (Boolean) -> Unit,
    onKeyboardKeyPressBehaviorChange: (KeyboardKeyPressBehavior) -> Unit = {},
    onKeyboardEnterKeyModeChange: (KeyboardEnterKeyMode) -> Unit = {},
    onKeyboardPrecisionTypingChange: (Boolean) -> Unit = {},
    onAddCustomDictionaryWord: (String) -> Unit = {},
    onRemoveCustomDictionaryWord: (String) -> Unit = {},
    onClearCustomDictionary: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RectangleShape,
        containerColor = ObsidianSurface,
        contentColor = CyberWhite,
        dragHandle = null
    ) {
        KeyboardSettingsContent(
            preferences = preferences,
            isImeEnabled = isImeEnabled,
            isImeDefault = isImeDefault,
            onSetupSystemKeyboard = onSetupSystemKeyboard,
            onKeyboardLayoutModeChange = onKeyboardLayoutModeChange,
            onKeyboardFrostModeChange = onKeyboardFrostModeChange,
            onKeyboardAccentModeChange = onKeyboardAccentModeChange,
            onKeyboardKeyShapeChange = onKeyboardKeyShapeChange,
            onKeyboardHeightModeChange = onKeyboardHeightModeChange,
            onKeyboardFontStyleChange = onKeyboardFontStyleChange,
            onKeyboardShowNumberRowChange = onKeyboardShowNumberRowChange,
            onKeyboardSoundChange = onKeyboardSoundChange,
            onKeyboardSoundProfileChange = onKeyboardSoundProfileChange,
            onKeyboardHapticChange = onKeyboardHapticChange,
            onKeyboardHapticLevelChange = onKeyboardHapticLevelChange,
            onKeyboardSwipeEnabledChange = onKeyboardSwipeEnabledChange,
            onKeyboardSuggestionsEnabledChange = onKeyboardSuggestionsEnabledChange,
            onKeyboardSpellCheckEnabledChange = onKeyboardSpellCheckEnabledChange,
            onKeyboardKeyPressBehaviorChange = onKeyboardKeyPressBehaviorChange,
            onKeyboardEnterKeyModeChange = onKeyboardEnterKeyModeChange,
            onKeyboardPrecisionTypingChange = onKeyboardPrecisionTypingChange,
            onAddCustomDictionaryWord = onAddCustomDictionaryWord,
            onRemoveCustomDictionaryWord = onRemoveCustomDictionaryWord,
            onClearCustomDictionary = onClearCustomDictionary,
            onClose = onDismiss,
            modifier = Modifier.navigationBarsPadding()
        )
    }
}

/**
 * Reusable independent Keyboard Settings screen content — rendered inside both the
 * launcher's [KeyboardSettingsSheet] and the standalone [com.example.ime.KeyboardSettingsActivity].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeyboardSettingsContent(
    preferences: LauncherPreferences,
    isImeEnabled: Boolean,
    isImeDefault: Boolean,
    onSetupSystemKeyboard: () -> Unit,
    onKeyboardLayoutModeChange: (KeyboardLayoutMode) -> Unit,
    onKeyboardFrostModeChange: (KeyboardFrostMode) -> Unit,
    onKeyboardAccentModeChange: (KeyboardAccentMode) -> Unit,
    onKeyboardKeyShapeChange: (KeyboardKeyShape) -> Unit,
    onKeyboardHeightModeChange: (KeyboardHeightMode) -> Unit,
    onKeyboardFontStyleChange: (KeyboardFontStyle) -> Unit,
    onKeyboardShowNumberRowChange: (Boolean) -> Unit,
    onKeyboardSoundChange: (Boolean) -> Unit,
    onKeyboardSoundProfileChange: (KeyboardSoundProfile) -> Unit,
    onKeyboardHapticChange: (Boolean) -> Unit,
    onKeyboardHapticLevelChange: (KeyboardHapticLevel) -> Unit,
    onKeyboardSwipeEnabledChange: (Boolean) -> Unit,
    onKeyboardSuggestionsEnabledChange: (Boolean) -> Unit,
    onKeyboardSpellCheckEnabledChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onKeyboardKeyPressBehaviorChange: (KeyboardKeyPressBehavior) -> Unit = {},
    onKeyboardEnterKeyModeChange: (KeyboardEnterKeyMode) -> Unit = {},
    onKeyboardPrecisionTypingChange: (Boolean) -> Unit = {},
    onAddCustomDictionaryWord: (String) -> Unit = {},
    onRemoveCustomDictionaryWord: (String) -> Unit = {},
    onClearCustomDictionary: () -> Unit = {}
) {
    val previewContext = LocalContext.current
    val soundEngine = remember(previewContext) { Sl8CrystalSoundEngine.getInstance(previewContext) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
            .testTag("keyboard_settings_sheet"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.keyboard_settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.keyboard_settings_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("close_keyboard_settings_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(ObsidianElevated, RectangleShape)
                        .border(0.85.dp, HairlineSilver, RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_settings),
                        tint = CyberWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Live Floating Glass Preview
        KeyboardLivePreviewBox(preferences = preferences)

        // 01 // COUNTRY & KEYBOARD LAYOUT
        SettingsSectionCard(
            title = stringResource(R.string.kb_section_layout),
            icon = Icons.Outlined.Language
        ) {
            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_layout))

            // Row 1: International Country Layouts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "US QWERTY",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.QWERTY,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.QWERTY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_qwerty_pill")
                )
                Sl8OptionPill(
                    label = "UK QWERTY",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.QWERTY_UK,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.QWERTY_UK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_qwerty_uk_pill")
                )
                Sl8OptionPill(
                    label = "FR AZERTY",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.AZERTY,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.AZERTY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_azerty_pill")
                )
            }

            // Row 2: European & Alternate Ergonomic Layouts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "DE QWERTZ",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.QWERTZ_DE,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.QWERTZ_DE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_qwertz_de_pill")
                )
                Sl8OptionPill(
                    label = "ES QWERTY",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.QWERTY_ES,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.QWERTY_ES) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_qwerty_es_pill")
                )
                Sl8OptionPill(
                    label = "COLEMAK",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.COLEMAK,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.COLEMAK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_colemak_pill")
                )
                Sl8OptionPill(
                    label = "DVORAK",
                    selected = preferences.keyboardLayoutMode == KeyboardLayoutMode.DVORAK,
                    onClick = { onKeyboardLayoutModeChange(KeyboardLayoutMode.DVORAK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_layout_dvorak_pill")
                )
            }
        }

        // 02 // FLOATING GLASS & GEOMETRY
        SettingsSectionCard(
            title = stringResource(R.string.kb_section_glass),
            icon = Icons.Outlined.BlurOn
        ) {
            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_frost))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "CLEAR GLASS",
                    selected = preferences.keyboardFrostMode == KeyboardFrostMode.SHEER,
                    onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.SHEER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_frost_sheer_pill")
                )
                Sl8OptionPill(
                    label = "FROSTED",
                    selected = preferences.keyboardFrostMode == KeyboardFrostMode.FROSTED,
                    onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.FROSTED) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_frost_frosted_pill")
                )
                Sl8OptionPill(
                    label = "SMOKED",
                    selected = preferences.keyboardFrostMode == KeyboardFrostMode.SOLID,
                    onClick = { onKeyboardFrostModeChange(KeyboardFrostMode.SOLID) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_frost_solid_pill")
                )
            }

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_accent))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "CYAN",
                    selected = preferences.keyboardAccentMode == KeyboardAccentMode.CYAN,
                    onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.CYAN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_accent_cyan_pill")
                )
                Sl8OptionPill(
                    label = "WHITE",
                    selected = preferences.keyboardAccentMode == KeyboardAccentMode.SILVER,
                    onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.SILVER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_accent_silver_pill")
                )
                Sl8OptionPill(
                    label = "ICE",
                    selected = preferences.keyboardAccentMode == KeyboardAccentMode.ICE,
                    onClick = { onKeyboardAccentModeChange(KeyboardAccentMode.ICE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_accent_ice_pill")
                )
            }

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_key_shape))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "SHARP",
                    selected = preferences.keyboardKeyShape == KeyboardKeyShape.SHARP,
                    onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.SHARP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_shape_sharp_pill")
                )
                Sl8OptionPill(
                    label = "CHAMFER",
                    selected = preferences.keyboardKeyShape == KeyboardKeyShape.CHAMFER,
                    onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.CHAMFER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_shape_chamfer_pill")
                )
                Sl8OptionPill(
                    label = "ROUND",
                    selected = preferences.keyboardKeyShape == KeyboardKeyShape.ROUNDED,
                    onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.ROUNDED) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_shape_rounded_pill")
                )
                Sl8OptionPill(
                    label = "LINE",
                    selected = preferences.keyboardKeyShape == KeyboardKeyShape.UNDERLINE,
                    onClick = { onKeyboardKeyShapeChange(KeyboardKeyShape.UNDERLINE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_shape_underline_pill")
                )
            }

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_height))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "COMPACT",
                    selected = preferences.keyboardHeightMode == KeyboardHeightMode.COMPACT,
                    onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.COMPACT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_height_compact_pill")
                )
                Sl8OptionPill(
                    label = "STANDARD",
                    selected = preferences.keyboardHeightMode == KeyboardHeightMode.STANDARD,
                    onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.STANDARD) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_height_standard_pill")
                )
                Sl8OptionPill(
                    label = "TALL",
                    selected = preferences.keyboardHeightMode == KeyboardHeightMode.TALL,
                    onClick = { onKeyboardHeightModeChange(KeyboardHeightMode.TALL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_height_tall_pill")
                )
            }

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_font))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "MONO",
                    selected = preferences.keyboardFontStyle == KeyboardFontStyle.JETBRAINS_MONO,
                    onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.JETBRAINS_MONO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_font_mono_pill")
                )
                Sl8OptionPill(
                    label = "JURA",
                    selected = preferences.keyboardFontStyle == KeyboardFontStyle.JURA,
                    onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.JURA) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_font_jura_pill")
                )
                Sl8OptionPill(
                    label = "SPACE",
                    selected = preferences.keyboardFontStyle == KeyboardFontStyle.SPACE_GROTESK,
                    onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.SPACE_GROTESK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_font_space_pill")
                )
                Sl8OptionPill(
                    label = "EXO 2",
                    selected = preferences.keyboardFontStyle == KeyboardFontStyle.EXO2,
                    onClick = { onKeyboardFontStyleChange(KeyboardFontStyle.EXO2) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_font_exo2_pill")
                )
            }

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_key_press_behavior))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "PREVIEW",
                    selected = preferences.keyboardKeyPressBehavior == KeyboardKeyPressBehavior.POPUP_MAGNIFY,
                    onClick = { onKeyboardKeyPressBehaviorChange(KeyboardKeyPressBehavior.POPUP_MAGNIFY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_press_popup_pill")
                )
                Sl8OptionPill(
                    label = "GLOW",
                    selected = preferences.keyboardKeyPressBehavior == KeyboardKeyPressBehavior.GLOW_HIGHLIGHT,
                    onClick = { onKeyboardKeyPressBehaviorChange(KeyboardKeyPressBehavior.GLOW_HIGHLIGHT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_press_glow_pill")
                )
                Sl8OptionPill(
                    label = "INVERT",
                    selected = preferences.keyboardKeyPressBehavior == KeyboardKeyPressBehavior.HIGH_CONTRAST,
                    onClick = { onKeyboardKeyPressBehaviorChange(KeyboardKeyPressBehavior.HIGH_CONTRAST) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_press_invert_pill")
                )
                Sl8OptionPill(
                    label = "MINIMAL",
                    selected = preferences.keyboardKeyPressBehavior == KeyboardKeyPressBehavior.SUBTLE,
                    onClick = { onKeyboardKeyPressBehaviorChange(KeyboardKeyPressBehavior.SUBTLE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_press_subtle_pill")
                )
            }
            Text(
                text = preferences.keyboardKeyPressBehavior.description,
                style = MaterialTheme.typography.labelSmall,
                color = TitaniumSilver,
                modifier = Modifier.padding(top = 2.dp)
            )

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            SheetSwitchRow(
                label = stringResource(R.string.settings_keyboard_number_row),
                checked = preferences.keyboardShowNumberRow,
                onCheckedChange = onKeyboardShowNumberRowChange,
                testTag = "toggle_keyboard_number_row"
            )
        }

        // 03 // KEY TONE & HAPTICS
        SettingsSectionCard(
            title = stringResource(R.string.kb_section_feedback),
            icon = Icons.Outlined.Vibration
        ) {
            SheetSwitchRow(
                icon = if (preferences.keyboardSoundEnabled) {
                    Icons.AutoMirrored.Outlined.VolumeUp
                } else {
                    Icons.AutoMirrored.Outlined.VolumeOff
                },
                label = stringResource(R.string.settings_keyboard_sound),
                checked = preferences.keyboardSoundEnabled,
                onCheckedChange = onKeyboardSoundChange,
                testTag = "toggle_keyboard_sound_row"
            )

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_sound_profile))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Sl8OptionPill(
                    label = "CRYSTAL",
                    selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.CRYSTAL,
                    onClick = {
                        if (preferences.keyboardSoundEnabled) soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.CRYSTAL)
                        onKeyboardSoundProfileChange(KeyboardSoundProfile.CRYSTAL)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_sound_crystal_pill")
                )
                Sl8OptionPill(
                    label = "MECH",
                    selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.MECH,
                    onClick = {
                        if (preferences.keyboardSoundEnabled) soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.MECH)
                        onKeyboardSoundProfileChange(KeyboardSoundProfile.MECH)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_sound_mech_pill")
                )
                Sl8OptionPill(
                    label = "QUANTUM",
                    selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.QUANTUM,
                    onClick = {
                        if (preferences.keyboardSoundEnabled) soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.QUANTUM)
                        onKeyboardSoundProfileChange(KeyboardSoundProfile.QUANTUM)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_sound_quantum_pill")
                )
                Sl8OptionPill(
                    label = "SOFT",
                    selected = preferences.keyboardSoundProfile == KeyboardSoundProfile.SOFT_TICK,
                    onClick = {
                        if (preferences.keyboardSoundEnabled) soundEngine.play(Sl8KeySound.STANDARD, KeyboardSoundProfile.SOFT_TICK)
                        onKeyboardSoundProfileChange(KeyboardSoundProfile.SOFT_TICK)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_sound_soft_pill")
                )
            }

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            SheetSwitchRow(
                icon = Icons.Outlined.Vibration,
                label = stringResource(R.string.settings_keyboard_haptic),
                checked = preferences.keyboardHapticEnabled,
                onCheckedChange = onKeyboardHapticChange,
                testTag = "toggle_keyboard_haptic_row"
            )

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_haptic_level))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "SOFT",
                    selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.SOFT,
                    onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.SOFT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_haptic_soft_pill")
                )
                Sl8OptionPill(
                    label = "CRISP",
                    selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.CRISP,
                    onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.CRISP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_haptic_crisp_pill")
                )
                Sl8OptionPill(
                    label = "SURGE",
                    selected = preferences.keyboardHapticLevel == KeyboardHapticLevel.SURGE,
                    onClick = { onKeyboardHapticLevelChange(KeyboardHapticLevel.SURGE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_haptic_surge_pill")
                )
            }
        }

        // 04 // SWIPE, SPELL CHECK & IME
        SettingsSectionCard(
            title = stringResource(R.string.kb_section_intelligence),
            icon = Icons.Outlined.AutoFixHigh
        ) {
            SheetSwitchRow(
                icon = Icons.Outlined.GpsFixed,
                label = stringResource(R.string.settings_keyboard_precision),
                checked = preferences.keyboardPrecisionTyping,
                onCheckedChange = onKeyboardPrecisionTypingChange,
                testTag = "toggle_keyboard_precision_row"
            )
            SheetSwitchRow(
                icon = Icons.Outlined.Gesture,
                label = stringResource(R.string.settings_keyboard_swipe),
                checked = preferences.keyboardSwipeEnabled,
                onCheckedChange = onKeyboardSwipeEnabledChange,
                testTag = "toggle_keyboard_swipe_row"
            )
            SheetSwitchRow(
                label = stringResource(R.string.settings_keyboard_suggestions),
                checked = preferences.keyboardSuggestionsEnabled,
                onCheckedChange = onKeyboardSuggestionsEnabledChange,
                testTag = "toggle_keyboard_suggestions_row"
            )
            SheetSwitchRow(
                icon = Icons.Outlined.Spellcheck,
                label = stringResource(R.string.settings_keyboard_spellcheck),
                checked = preferences.keyboardSpellCheckEnabled,
                onCheckedChange = onKeyboardSpellCheckEnabledChange,
                testTag = "toggle_keyboard_spellcheck_row"
            )

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            // Personal Dictionary Manager
            var dictWordInput by remember { mutableStateOf("") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Book,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    SettingSubGroupLabel(
                        "${stringResource(R.string.settings_keyboard_dictionary_title)} (${preferences.keyboardCustomDictionary.size})"
                    )
                }
                if (preferences.keyboardCustomDictionary.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.settings_keyboard_dictionary_clear).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier
                            .clickable { onClearCustomDictionary() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("kb_dict_clear_button")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = dictWordInput,
                    onValueChange = { dictWordInput = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.settings_keyboard_dictionary_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TitaniumSilver.copy(alpha = 0.65f)
                        )
                    },
                    singleLine = true,
                    shape = RectangleShape,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = CyberWhite),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = HairlineSilver,
                        cursorColor = ElectricCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_dict_word_input")
                )
                Sl8OptionPill(
                    label = stringResource(R.string.settings_keyboard_dictionary_add).uppercase(),
                    selected = dictWordInput.isNotBlank(),
                    onClick = {
                        val trimmed = dictWordInput.trim()
                        if (trimmed.isNotEmpty()) {
                            onAddCustomDictionaryWord(trimmed)
                            dictWordInput = ""
                        }
                    },
                    modifier = Modifier
                        .width(74.dp)
                        .testTag("kb_dict_add_button")
                )
            }

            if (preferences.keyboardCustomDictionary.isEmpty()) {
                Text(
                    text = stringResource(R.string.settings_keyboard_dictionary_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumSilver.copy(alpha = 0.78f)
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    preferences.keyboardCustomDictionary.sorted().forEach { savedWord ->
                        Row(
                            modifier = Modifier
                                .background(ObsidianElevated, RectangleShape)
                                .border(0.75.dp, ElectricCyan.copy(alpha = 0.55f), RectangleShape)
                                .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = savedWord,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberWhite
                            )
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.cd_remove_dictionary_word, savedWord),
                                tint = TitaniumSilver,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onRemoveCustomDictionaryWord(savedWord) }
                                    .testTag("kb_dict_remove_$savedWord")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            SettingSubGroupLabel(stringResource(R.string.settings_keyboard_enter_mode))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sl8OptionPill(
                    label = "SMART AUTO",
                    selected = preferences.keyboardEnterKeyMode == KeyboardEnterKeyMode.SMART_AUTO,
                    onClick = { onKeyboardEnterKeyModeChange(KeyboardEnterKeyMode.SMART_AUTO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_enter_smart_pill")
                )
                Sl8OptionPill(
                    label = "ALWAYS NEW LINE",
                    selected = preferences.keyboardEnterKeyMode == KeyboardEnterKeyMode.ALWAYS_NEWLINE,
                    onClick = { onKeyboardEnterKeyModeChange(KeyboardEnterKeyMode.ALWAYS_NEWLINE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kb_enter_newline_pill")
                )
            }

            HorizontalDivider(color = HairlineSilver.copy(alpha = 0.55f), thickness = 0.75.dp)

            val imeLabel = when {
                isImeDefault -> stringResource(R.string.settings_system_keyboard)
                isImeEnabled -> stringResource(R.string.settings_select_ime)
                else -> stringResource(R.string.settings_enable_ime)
            }
            SheetActionRow(
                icon = Icons.Outlined.Keyboard,
                label = imeLabel,
                badgeText = if (isImeDefault) "ACTIVE" else if (isImeEnabled) "SELECT" else "SETUP",
                accent = if (isImeDefault) ElectricCyan else CyberWhite,
                onClick = onSetupSystemKeyboard,
                testTag = "setup_system_keyboard_row"
            )
        }
    }
}

@Composable
private fun KeyboardLivePreviewBox(preferences: LauncherPreferences) {
    val palette = remember(
        preferences.keyboardAccentMode,
        preferences.keyboardFrostMode,
        preferences.keyboardFontStyle
    ) {
        resolveKeyboardPalette(
            accentMode = preferences.keyboardAccentMode,
            frostMode = preferences.keyboardFrostMode,
            fontStyle = preferences.keyboardFontStyle
        )
    }
    val previewKeyHeight = when (preferences.keyboardHeightMode) {
        KeyboardHeightMode.COMPACT -> 28.dp
        KeyboardHeightMode.STANDARD -> 34.dp
        KeyboardHeightMode.TALL -> 40.dp
    }
    val previewKeyShape = remember(preferences.keyboardKeyShape) {
        resolveKeyboardKeyShape(preferences.keyboardKeyShape)
    }
    val isUnderline = preferences.keyboardKeyShape == KeyboardKeyShape.UNDERLINE
    val previewKeys = remember(preferences.keyboardLayoutMode) {
        keyboardLetterRows(preferences.keyboardLayoutMode).first.take(7)
    }
    val layoutBadge = when (preferences.keyboardLayoutMode) {
        KeyboardLayoutMode.QWERTY -> "US QWERTY"
        KeyboardLayoutMode.QWERTY_UK -> "UK QWERTY"
        KeyboardLayoutMode.AZERTY -> "FR AZERTY"
        KeyboardLayoutMode.QWERTZ_DE -> "DE QWERTZ"
        KeyboardLayoutMode.QWERTY_ES -> "ES QWERTY"
        KeyboardLayoutMode.COLEMAK -> "COLEMAK"
        KeyboardLayoutMode.DVORAK -> "DVORAK"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.panelBrush, RectangleShape)
            .border(1.dp, palette.accentColor.copy(alpha = 0.65f), RectangleShape)
            .padding(10.dp)
            .testTag("keyboard_preview_box"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GLASS PREVIEW • $layoutBadge",
                fontFamily = palette.fontFamily,
                fontSize = 10.sp,
                color = palette.accentColor
            )
            Text(
                text = "${preferences.keyboardKeyPressBehavior.shortLabel.uppercase()} • ${preferences.keyboardFrostMode.name}",
                fontFamily = palette.fontFamily,
                fontSize = 9.5.sp,
                color = TitaniumSilver
            )
        }

        if (preferences.keyboardShowNumberRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("1", "2", "3", "4", "5", "6", "7").forEach { d ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(previewKeyShape)
                            .background(palette.actionKeyBg)
                            .border(0.6.dp, palette.keyBorder, previewKeyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = d,
                            fontFamily = palette.fontFamily,
                            fontSize = 11.sp,
                            color = CyberWhite
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            previewKeys.forEach { k ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(previewKeyHeight)
                        .clip(previewKeyShape)
                        .background(palette.keyBg)
                        .then(
                            if (isUnderline) {
                                Modifier.drawBehind {
                                    drawLine(
                                        color = palette.keyBorder,
                                        start = Offset(2.dp.toPx(), size.height - 1.dp.toPx()),
                                        end = Offset(size.width - 2.dp.toPx(), size.height - 1.dp.toPx()),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                }
                            } else {
                                Modifier.border(0.75.dp, palette.keyBorder, previewKeyShape)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = k,
                        fontFamily = palette.fontFamily,
                        fontSize = 13.sp,
                        color = CyberWhite
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1.6f)
                    .height(previewKeyHeight)
                    .clip(previewKeyShape)
                    .background(palette.submitBg)
                    .border(0.95.dp, palette.accentColor, previewKeyShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RUN",
                    fontFamily = palette.fontFamily,
                    fontSize = 11.sp,
                    color = palette.accentColor
                )
            }
        }
    }
}
