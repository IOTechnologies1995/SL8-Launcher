package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppIconOverride
import com.example.model.GlyphCategory
import com.example.model.IconOverrideType
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlowingAppIcon(
    app: InstalledApp,
    iconTone: IconToneMode,
    isGlowing: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    iconRenderMode: IconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
    iconOverride: AppIconOverride? = null,
    tileSize: Dp = 62.dp,
    glyphSize: Dp = 28.dp,
    isDropTarget: Boolean = false,
    isBeingDragged: Boolean = false,
    enableCombinedClick: Boolean = true,
    testTag: String = "app_icon_${app.packageName}"
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val glass = com.example.ui.theme.LocalSl8Personalization.current?.glassIcons == true
    val accent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val bright = if (accent == ElectricCyan) CyanBright else androidx.compose.ui.graphics.lerp(accent, Color.White, 0.35f)
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val launchDesc = stringResource(R.string.cd_app_icon, app.label)

    val activeHighlight = isGlowing || isDropTarget

    val glowProgress by animateFloatAsState(
        targetValue = if (activeHighlight) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (activeHighlight) 140 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "sl8_glow_progress"
    )

    val restingGlyphColor = when (iconTone) {
        IconToneMode.SILVER -> sl8Colors.onSurface
        IconToneMode.CYAN -> accent
    }

    val activeGlyphColor by animateColorAsState(
        targetValue = if (activeHighlight) bright else restingGlyphColor,
        animationSpec = tween(durationMillis = 120),
        label = "sl8_glyph_tint"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isDropTarget -> bright
            isGlowing -> accent
            else -> if (glass) Color.White.copy(alpha = 0.38f) else sl8Colors.outlineVariant
        },
        animationSpec = tween(durationMillis = 120),
        label = "sl8_border_color"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            isDropTarget -> accent.copy(alpha = 0.24f)
            isGlowing -> accent.copy(alpha = 0.16f)
            else -> if (glass) Color.White.copy(alpha = 0.06f) else sl8Colors.surface.copy(alpha = 0.80f)
        },
        animationSpec = tween(durationMillis = 120),
        label = "sl8_container_color"
    )

    Box(
        modifier = modifier
            .size(tileSize + 14.dp)
            .graphicsLayer {
                alpha = if (isBeingDragged) 0.28f else 1f
            },
        contentAlignment = Alignment.Center
    ) {
        // Multi-layered electric cyan rectangular aura & shockwave frame rendered behind the sharp tile
        if (glowProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension * 0.70f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.56f * glowProgress),
                            accent.copy(alpha = 0.20f * glowProgress),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxRadius
                    ),
                    radius = maxRadius,
                    center = center
                )

                val ringInset = (1f - glowProgress) * 5.dp.toPx()
                drawRect(
                    color = bright.copy(alpha = 0.85f * glowProgress),
                    topLeft = Offset(ringInset, ringInset),
                    size = Size(
                        width = size.width - ringInset * 2f,
                        height = size.height - ringInset * 2f
                    ),
                    style = Stroke(width = (1.8f * glowProgress).dp.toPx())
                )
            }
        }

        val clickModifier = if (enableCombinedClick) {
            Modifier.combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = accent
                ),
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTap()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
        } else {
            Modifier
        }

        // Sharp Rectangular Cyber App Tile (Zero rounded corners, crisp corner ticks)
        Box(
            modifier = Modifier
                .size(tileSize)
                .minimumInteractiveComponentSize()
                .graphicsLayer {
                    val scale = 1f + (if (isDropTarget) 0.08f else 0.10f * glowProgress)
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RectangleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (glass) Color.White.copy(alpha = if (activeHighlight) 0.22f else 0.14f) else sl8Colors.surfaceVariant.copy(alpha = if (activeHighlight) 0.94f else 0.78f),
                            containerColor
                        )
                    )
                )
                .border(
                    width = if (isDropTarget) 1.8.dp else if (isGlowing) 1.4.dp else 0.8.dp,
                    color = borderColor,
                    shape = RectangleShape
                )
                .drawBehind {
                    // Subtle cyber corner accent ticks on top-left and bottom-right
                    val tick = 5.dp.toPx()
                    val stroke = 1.4.dp.toPx()
                    val tickColor = if (activeHighlight) accent else accent.copy(alpha = 0.45f)
                    drawLine(tickColor, Offset(0f, stroke / 2f), Offset(tick, stroke / 2f), stroke)
                    drawLine(tickColor, Offset(stroke / 2f, 0f), Offset(stroke / 2f, tick), stroke)
                    drawLine(
                        tickColor,
                        Offset(size.width - tick, size.height - stroke / 2f),
                        Offset(size.width, size.height - stroke / 2f),
                        stroke
                    )
                    drawLine(
                        tickColor,
                        Offset(size.width - stroke / 2f, size.height - tick),
                        Offset(size.width - stroke / 2f, size.height),
                        stroke
                    )
                }
                .semantics { contentDescription = launchDesc }
                .testTag(testTag)
                .then(clickModifier),
            contentAlignment = Alignment.Center
        ) {
            SingleColorGlyph(
                app = app,
                tint = activeGlyphColor,
                iconRenderMode = iconRenderMode,
                iconOverride = iconOverride,
                modifier = Modifier
                    .padding(4.dp)
                    .size(glyphSize)
            )
        }
    }
}

@Composable
fun SingleColorGlyph(
    app: InstalledApp,
    tint: Color,
    modifier: Modifier = Modifier,
    iconRenderMode: IconRenderMode = IconRenderMode.MINIMAL_INTERPRETED,
    iconOverride: AppIconOverride? = null
) {
    val effectiveOverride = iconOverride?.takeIf { it.type != IconOverrideType.AUTO }

    if (effectiveOverride != null) {
        when (effectiveOverride.type) {
            IconOverrideType.GLYPH -> {
                val vec = effectiveOverride.glyphCategory?.let { categoryVector(it) }
                    ?: Icons.Outlined.Widgets
                Icon(
                    imageVector = vec,
                    contentDescription = null,
                    tint = tint,
                    modifier = modifier
                )
                return
            }

            IconOverrideType.ACTUAL_MONOCHROME -> {
                val bmp = app.monochromeBitmap ?: app.originalBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(tint),
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                    )
                    return
                }
            }

            IconOverrideType.DEFAULT_ORIGINAL -> {
                val bmp = app.originalBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                    )
                    return
                }
            }

            IconOverrideType.AUTO -> Unit
        }
    }

    when (iconRenderMode) {
        IconRenderMode.DEFAULT_ORIGINAL -> {
            if (app.originalBitmap != null) {
                Image(
                    bitmap = app.originalBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = modifier
                )
            } else {
                Icon(
                    imageVector = categoryVector(app.glyphCategory) ?: Icons.Outlined.Widgets,
                    contentDescription = null,
                    tint = tint,
                    modifier = modifier
                )
            }
        }

        IconRenderMode.ACTUAL_MONOCHROME -> {
            val bmp = app.monochromeBitmap ?: app.originalBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(tint),
                    contentScale = ContentScale.Fit,
                    modifier = modifier
                )
            } else {
                Icon(
                    imageVector = categoryVector(app.glyphCategory) ?: Icons.Outlined.Widgets,
                    contentDescription = null,
                    tint = tint,
                    modifier = modifier
                )
            }
        }

        IconRenderMode.MINIMAL_INTERPRETED -> {
            val vector = categoryVector(app.glyphCategory)
            when {
                vector != null -> {
                    Icon(
                        imageVector = vector,
                        contentDescription = null,
                        tint = tint,
                        modifier = modifier
                    )
                }

                app.monochromeBitmap != null -> {
                    Image(
                        bitmap = app.monochromeBitmap,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(tint),
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                    )
                }

                app.originalBitmap != null -> {
                    Image(
                        bitmap = app.originalBitmap,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(tint),
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                    )
                }

                else -> {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = null,
                        tint = tint,
                        modifier = modifier
                    )
                }
            }
        }
    }
}

fun categoryVector(category: GlyphCategory): ImageVector? {
    return when (category) {
        GlyphCategory.PHONE -> Icons.Outlined.Call
        GlyphCategory.MESSAGES -> Icons.Outlined.ChatBubbleOutline
        GlyphCategory.BROWSER -> Icons.Outlined.Language
        GlyphCategory.CAMERA -> Icons.Outlined.CameraAlt
        GlyphCategory.SETTINGS -> Icons.Outlined.Settings
        GlyphCategory.CLOCK -> Icons.Outlined.Alarm
        GlyphCategory.CALENDAR -> Icons.Outlined.CalendarToday
        GlyphCategory.CALCULATOR -> Icons.Outlined.Calculate
        GlyphCategory.CONTACTS -> Icons.Outlined.Contacts
        GlyphCategory.GALLERY -> Icons.Outlined.Photo
        GlyphCategory.MEDIA -> Icons.Outlined.GraphicEq
        GlyphCategory.MAPS -> Icons.Outlined.LocationOn
        GlyphCategory.MAIL -> Icons.Outlined.MailOutline
        GlyphCategory.FILES -> Icons.Outlined.Folder
        GlyphCategory.STORE -> Icons.Outlined.ShoppingBag
        GlyphCategory.NOTES -> Icons.Outlined.Description
        GlyphCategory.TERMINAL -> Icons.Outlined.Terminal
        GlyphCategory.WEATHER -> Icons.Outlined.Cloud
        GlyphCategory.CUSTOM_EXTRACTED -> null
    }
}
