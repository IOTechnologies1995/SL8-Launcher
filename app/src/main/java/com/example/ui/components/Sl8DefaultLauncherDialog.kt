package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.LauncherPreferences
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TitaniumSilver

@Composable
fun Sl8DefaultLauncherDialog(
    preferences: LauncherPreferences,
    isImeEnabled: Boolean,
    isImeDefault: Boolean,
    onIconRenderModeChange: (IconRenderMode) -> Unit,
    onIconToneChange: (IconToneMode) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onGlowDurationChange: (Long) -> Unit,
    onOpenOverrides: () -> Unit,
    onSetupSystemKeyboard: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clip(RectangleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianElevated,
                                ObsidianSurface,
                                ObsidianVoid
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.78f),
                                HairlineSilver
                            )
                        ),
                        shape = RectangleShape
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
                    .testTag("default_launcher_dialog"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .background(CyanSubtle, RectangleShape)
                        .border(0.75.dp, ElectricCyan.copy(alpha = 0.6f), RectangleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(ElectricCyan, RectangleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.default_dialog_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }

                Text(
                    text = stringResource(R.string.default_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberWhite
                )

                // Standard vs Monochromatic Cyber Icon Style
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.default_dialog_icon_question),
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberWhite
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DialogOptionPill(
                            label = stringResource(R.string.settings_style_minimal),
                            selected = preferences.iconRenderMode == IconRenderMode.MINIMAL_INTERPRETED,
                            onClick = { onIconRenderModeChange(IconRenderMode.MINIMAL_INTERPRETED) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_iconset_sl8")
                        )
                        DialogOptionPill(
                            label = stringResource(R.string.settings_style_default),
                            selected = preferences.iconRenderMode == IconRenderMode.DEFAULT_ORIGINAL,
                            onClick = { onIconRenderModeChange(IconRenderMode.DEFAULT_ORIGINAL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_iconset_default")
                        )
                        DialogOptionPill(
                            label = stringResource(R.string.settings_style_mono_raw),
                            selected = preferences.iconRenderMode == IconRenderMode.ACTUAL_MONOCHROME,
                            onClick = { onIconRenderModeChange(IconRenderMode.ACTUAL_MONOCHROME) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_iconset_custom")
                        )
                    }

                    val hintRes = when (preferences.iconRenderMode) {
                        IconRenderMode.MINIMAL_INTERPRETED -> R.string.default_dialog_icon_hint_sl8
                        IconRenderMode.DEFAULT_ORIGINAL -> R.string.default_dialog_icon_hint_default
                        IconRenderMode.ACTUAL_MONOCHROME -> R.string.default_dialog_icon_hint_custom
                    }
                    Text(
                        text = stringResource(hintRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_icon_tone),
                        style = MaterialTheme.typography.labelMedium,
                        color = TitaniumSilver
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DialogOptionPill(
                            label = stringResource(R.string.settings_tone_silver),
                            selected = preferences.iconTone == IconToneMode.SILVER,
                            onClick = { onIconToneChange(IconToneMode.SILVER) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_tone_silver")
                        )
                        DialogOptionPill(
                            label = stringResource(R.string.settings_tone_cyan),
                            selected = preferences.iconTone == IconToneMode.CYAN,
                            onClick = { onIconToneChange(IconToneMode.CYAN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_tone_cyan")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_grid_columns),
                        style = MaterialTheme.typography.labelMedium,
                        color = TitaniumSilver
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 4, 5).forEach { cols ->
                            DialogOptionPill(
                                label = "$cols COL",
                                selected = preferences.gridColumns == cols,
                                onClick = { onGridColumnsChange(cols) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_glow_pulse),
                        style = MaterialTheme.typography.labelMedium,
                        color = TitaniumSilver
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(240L to "FAST", 320L to "SYNC", 460L to "DEEP").forEach { (ms, label) ->
                            DialogOptionPill(
                                label = label,
                                selected = preferences.glowDurationMs == ms,
                                onClick = { onGlowDurationChange(ms) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val overrideCount = preferences.iconOverrides.size
                val overrideLabel = if (overrideCount > 0) {
                    "${stringResource(R.string.default_dialog_customize_apps)} ($overrideCount)"
                } else {
                    stringResource(R.string.default_dialog_customize_apps)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(ObsidianElevated, RectangleShape)
                        .border(0.85.dp, ElectricCyan.copy(alpha = 0.55f), RectangleShape)
                        .clickable(onClick = onOpenOverrides)
                        .padding(horizontal = 14.dp)
                        .testTag("dialog_customize_overrides_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = overrideLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberWhite
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = TitaniumSilver,
                        modifier = Modifier.size(16.dp)
                    )
                }

                val imeActionLabel = when {
                    isImeDefault -> stringResource(R.string.ime_status_default)
                    isImeEnabled -> stringResource(R.string.settings_select_ime)
                    else -> stringResource(R.string.settings_enable_ime)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(ObsidianElevated, RectangleShape)
                        .border(
                            width = 0.85.dp,
                            color = if (isImeDefault) ElectricCyan else HairlineSilver,
                            shape = RectangleShape
                        )
                        .clickable(onClick = onSetupSystemKeyboard)
                        .padding(horizontal = 14.dp)
                        .testTag("dialog_setup_keyboard_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Keyboard,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = imeActionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isImeDefault) ElectricCyan else CyberWhite
                        )
                    }
                    Text(
                        text = "IME",
                        style = MaterialTheme.typography.labelSmall,
                        color = TitaniumSilver
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(ElectricCyan, RectangleShape)
                            .clickable(onClick = onSetDefaultLauncher)
                            .testTag("dialog_set_default_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = null,
                            tint = ObsidianVoid,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.default_dialog_set_default),
                            style = MaterialTheme.typography.labelMedium,
                            color = ObsidianVoid
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(ObsidianElevated, RectangleShape)
                            .border(0.85.dp, HairlineSilver, RectangleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("dialog_apply_continue_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.default_dialog_apply),
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RectangleShape)
            .background(if (selected) CyanSubtle else ObsidianElevated)
            .border(
                width = if (selected) 1.2.dp else 0.75.dp,
                color = if (selected) ElectricCyan else HairlineSilver,
                shape = RectangleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ElectricCyan else CyberWhite
        )
    }
}
