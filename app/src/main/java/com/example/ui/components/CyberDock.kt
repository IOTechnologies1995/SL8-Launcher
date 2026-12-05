package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppIconOverride
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.ui.theme.CyanSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianGlass

@Composable
fun CyberDock(
    dockApps: List<InstalledApp>,
    iconTone: IconToneMode,
    iconRenderMode: IconRenderMode,
    iconOverrides: Map<String, AppIconOverride>,
    glowingSlotKey: String?,
    onAppTap: (InstalledApp, String) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sl8Colors = androidx.compose.material3.MaterialTheme.colorScheme
    val themeAccent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val availableW = maxWidth
        val isExpanded = availableW >= 800.dp
        val isMedium = availableW >= 560.dp && !isExpanded

        val dockMaxWidth = when {
            isExpanded -> (availableW * 0.92f).coerceIn(720.dp, 980.dp)
            isMedium -> (availableW * 0.94f).coerceIn(540.dp, 740.dp)
            else -> 520.dp
        }
        val tileSize = when {
            isExpanded -> 68.dp
            isMedium -> 60.dp
            else -> 52.dp
        }
        val glyphSize = when {
            isExpanded -> 32.dp
            isMedium -> 28.dp
            else -> 24.dp
        }
        val drawerSlotSize = when {
            isExpanded -> 84.dp
            isMedium -> 74.dp
            else -> 66.dp
        }
        val innerPadH = when {
            isExpanded -> 16.dp
            isMedium -> 12.dp
            else -> 8.dp
        }
        val innerPadV = when {
            isExpanded -> 10.dp
            isMedium -> 8.dp
            else -> 6.dp
        }

        Box(
            modifier = Modifier
                .widthIn(max = dockMaxWidth)
                .fillMaxWidth()
                .clip(RectangleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            sl8Colors.surfaceVariant.copy(alpha = 0.86f),
                            sl8Colors.surface.copy(alpha = 0.77f)
                        )
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            sl8Colors.outlineVariant,
                            themeAccent.copy(alpha = 0.65f),
                            sl8Colors.outlineVariant
                        )
                    ),
                    shape = RectangleShape
                )
                .padding(horizontal = innerPadH, vertical = innerPadV)
                .testTag("cyber_dock_container")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.take(4).forEach { app ->
                    val slotKey = "dock:${app.uniqueKey}"
                    GlowingAppIcon(
                        app = app,
                        iconTone = iconTone,
                        iconRenderMode = iconRenderMode,
                        iconOverride = iconOverrides[app.uniqueKey],
                        isGlowing = glowingSlotKey == slotKey,
                        onTap = { onAppTap(app, slotKey) },
                        onLongPress = { onAppLongPress(app) },
                        tileSize = tileSize,
                        glyphSize = glyphSize,
                        testTag = "dock_icon_${app.packageName}"
                    )
                }

                // Sharp Rectangular All Apps Matrix Trigger
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(drawerSlotSize)
                        .minimumInteractiveComponentSize()
                        .testTag("open_drawer_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(tileSize)
                            .clip(RectangleShape)
                            .background(themeAccent.copy(alpha = 0.15f))
                            .border(
                                width = 1.dp,
                                color = themeAccent.copy(alpha = 0.75f),
                                shape = RectangleShape
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = themeAccent),
                                role = Role.Button,
                                onClick = onOpenDrawer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = stringResource(R.string.cd_drawer_button),
                            tint = themeAccent,
                            modifier = Modifier.size(glyphSize)
                        )
                    }
                }
            }
        }
    }
}
