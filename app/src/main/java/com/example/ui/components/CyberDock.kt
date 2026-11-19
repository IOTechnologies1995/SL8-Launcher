package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RectangleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianElevated.copy(alpha = 0.86f),
                            ObsidianGlass
                        )
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            HairlineSilver,
                            ElectricCyan.copy(alpha = 0.65f),
                            HairlineSilver
                        )
                    ),
                    shape = RectangleShape
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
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
                        tileSize = 52.dp,
                        glyphSize = 24.dp,
                        testTag = "dock_icon_${app.packageName}"
                    )
                }

                // Sharp Rectangular All Apps Matrix Trigger
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("open_drawer_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RectangleShape)
                            .background(CyanSubtle)
                            .border(
                                width = 1.dp,
                                color = ElectricCyan.copy(alpha = 0.75f),
                                shape = RectangleShape
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = ElectricCyan),
                                role = Role.Button,
                                onClick = onOpenDrawer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = stringResource(R.string.cd_drawer_button),
                            tint = ElectricCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
