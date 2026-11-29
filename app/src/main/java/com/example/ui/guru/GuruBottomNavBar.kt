package com.example.ui.guru

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.Slate500

enum class GuruTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    DASHBOARD(
        label = "Dashboard",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_dashboard",
    ),
    KELOLA(
        label = "Kelola",
        selectedIcon = Icons.Rounded.ManageAccounts,
        unselectedIcon = Icons.Outlined.ManageAccounts,
        testTag = "nav_tab_kelola",
    ),
    MATERI(
        label = "Materi",
        selectedIcon = Icons.Rounded.FolderCopy,
        unselectedIcon = Icons.Outlined.FolderCopy,
        testTag = "nav_tab_materi",
    ),
}

@Composable
fun GuruBottomNavBar(
    selectedTab: GuruTab,
    isWaliKelas: Boolean,
    onSelectTab: (GuruTab) -> Unit,
) {
    val tabs = if (isWaliKelas) {
        listOf(GuruTab.DASHBOARD, GuruTab.KELOLA, GuruTab.MATERI)
    } else {
        listOf(GuruTab.DASHBOARD, GuruTab.MATERI)
    }

    Column {
        HorizontalDivider(thickness = 1.dp, color = CardBorder)
        NavigationBar(
            containerColor = CardWhite,
            tonalElevation = 0.dp,
        ) {
            tabs.forEach { tab ->
                val selected = tab == selectedTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalBlue,
                        selectedTextColor = RoyalBlue,
                        indicatorColor = RoyalBlueSoft,
                        unselectedIconColor = Slate500,
                        unselectedTextColor = Slate500,
                    ),
                )
            }
        }
    }
}
