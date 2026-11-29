package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CamScannerEmerald
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted

enum class AppNavTab(val title: String) {
    HOME("Home"),
    TOOLS("Tools"),
    FILES("Files"),
    ME("Me")
}

@Composable
fun BottomNavWithFab(
    currentTab: AppNavTab,
    onTabSelected: (AppNavTab) -> Unit,
    onCameraFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_nav_with_fab"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bottom bar surface matching Color(0xFF1C2428)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shadowElevation = 8.dp,
            color = DarkSurface
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Home
                NavItem(
                    title = "Home",
                    icon = if (currentTab == AppNavTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    isSelected = currentTab == AppNavTab.HOME,
                    onClick = { onTabSelected(AppNavTab.HOME) },
                    modifier = Modifier.weight(1f)
                )

                // Tools
                NavItem(
                    title = "Tools",
                    icon = if (currentTab == AppNavTab.TOOLS) Icons.Filled.Build else Icons.Outlined.Build,
                    isSelected = currentTab == AppNavTab.TOOLS,
                    onClick = { onTabSelected(AppNavTab.TOOLS) },
                    modifier = Modifier.weight(1f)
                )

                // Space for centered docked FAB
                Spacer(modifier = Modifier.weight(1.2f))

                // Files
                NavItem(
                    title = "Files",
                    icon = if (currentTab == AppNavTab.FILES) Icons.Filled.Folder else Icons.Outlined.Folder,
                    isSelected = currentTab == AppNavTab.FILES,
                    onClick = { onTabSelected(AppNavTab.FILES) },
                    modifier = Modifier.weight(1f)
                )

                // Me
                NavItem(
                    title = "Me",
                    icon = if (currentTab == AppNavTab.ME) Icons.Filled.Person else Icons.Outlined.Person,
                    isSelected = currentTab == AppNavTab.ME,
                    onClick = { onTabSelected(AppNavTab.ME) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Central Docked FloatingActionButton with Color(0xFF00A884)
        FloatingActionButton(
            onClick = onCameraFabClick,
            shape = CircleShape,
            containerColor = CamScannerEmerald,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp, pressedElevation = 10.dp),
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(58.dp)
                .testTag("central_camera_fab")
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Scan Document",
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun NavItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("nav_item_${title.lowercase()}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) CamScannerEmerald else TextMuted,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) CamScannerEmerald else TextMuted
            )
        }
    }
}
