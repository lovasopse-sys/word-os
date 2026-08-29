package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AppItemEntity
import com.example.ui.SystemAppId
import com.example.ui.WordOsUiState
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    uiState: WordOsUiState,
    installedApps: List<AppItemEntity>,
    onOpenApp: (SystemAppId) -> Unit,
    onOpenAppDrawer: () -> Unit,
    onQuickAiQuery: (String) -> Unit,
    onOpenLauncherCustomizer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dayOfWeek = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()) }
    val monthAndDay = remember { SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date()) }

    // Primary Home grid apps
    val homeApps = listOf(
        SystemAppId.SECURITY,
        SystemAppId.APP_STUDIO,
        SystemAppId.PLAY_STORE,
        SystemAppId.DOCS,
        SystemAppId.FILES,
        SystemAppId.SETTINGS,
        SystemAppId.ASSISTANT,
        SystemAppId.TERMINAL
    )

    // Bottom Dock apps
    val dockApps = listOf(
        SystemAppId.PHONE,
        SystemAppId.SECURITY,
        SystemAppId.APP_STUDIO,
        SystemAppId.ASSISTANT,
        SystemAppId.CALCULATOR
    )

    // Dynamic Wallpaper background based on launcher theme
    val wallpaperGradient = when (uiState.launcherTheme) {
        "CYBER" -> Brush.verticalGradient(listOf(Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFF0F4C81)))
        "STEALTH" -> Brush.verticalGradient(listOf(Color(0xFF121212), Color(0xFF1E1E1E), Color(0xFF282828)))
        "TOKYO" -> Brush.verticalGradient(listOf(Color(0xFF1A1A2E), Color(0xFF16213E), Color(0xFF0F3460)))
        "EMERALD" -> Brush.verticalGradient(listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFFA5D6A7)))
        else -> Brush.verticalGradient(listOf(PolishBackground, PolishSurfaceVariant.copy(alpha = 0.5f), PolishBackground))
    }

    val iconShape: Shape = when (uiState.launcherIconShape) {
        "CIRCLE" -> CircleShape
        "SQUIRCLE" -> RoundedCornerShape(20.dp)
        "HEXAGON" -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(18.dp)
    }

    val gridCols = when (uiState.launcherGridDensity) {
        "3x3" -> 3
        "5x5" -> 5
        else -> 4
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperGradient)
            .testTag("word_os_home_screen"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Content Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Search Bar with Launcher Customizer Trigger
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable { onOpenApp(SystemAppId.ASSISTANT) }
                    .testTag("universal_search_bar"),
                color = PolishSurfaceVariant,
                shape = CircleShape,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Search Word OS or Gemini...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onOpenLauncherCustomizer,
                            modifier = Modifier.size(28.dp).testTag("launcher_customize_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Launcher Theme",
                                tint = PolishPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini",
                            tint = PolishPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Dynamic Widget (Intelligence Glance / Weather / System Vitals)
            when (uiState.launcherWidgetStyle) {
                "WEATHER" -> WeatherClockWidget(dayOfWeek = dayOfWeek, monthAndDay = monthAndDay, onOpenAppDrawer = onOpenAppDrawer)
                "VITALS" -> SystemVitalsWidget(uiState = uiState, onOpenApp = onOpenApp)
                else -> IntelligenceGlanceWidget(dayOfWeek = dayOfWeek, monthAndDay = monthAndDay, uiState = uiState, onOpenAppDrawer = onOpenAppDrawer)
            }

            // 3. Grid of Main OS Apps
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridCols),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(homeApps) { appId ->
                    HomeAppGridItem(
                        appId = appId,
                        iconShape = iconShape,
                        onClick = { onOpenApp(appId) }
                    )
                }
            }
        }

        // 4. Professional Polish Bottom Dock
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_dock"),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = PolishSurfaceCard,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { appId ->
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(iconShape)
                                .clickable { onOpenApp(appId) }
                                .testTag("dock_app_${appId.iconKey}"),
                            shape = iconShape,
                            color = PolishPrimaryContainer,
                            shadowElevation = 3.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getIconForApp(appId),
                                    contentDescription = appId.title,
                                    tint = PolishOnPrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                // All Apps Indicator pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PolishBackground.copy(alpha = 0.8f),
                    modifier = Modifier
                        .clickable { onOpenAppDrawer() }
                        .testTag("app_drawer_handle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Swipe up for all apps",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Apps",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// WIDGET 1: INTELLIGENCE GLANCE
// -------------------------------------------------------------
@Composable
fun IntelligenceGlanceWidget(
    dayOfWeek: String,
    monthAndDay: String,
    uiState: WordOsUiState,
    onOpenAppDrawer: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSecondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("at_a_glance_widget")
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WORD OS • INTELLIGENCE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        fontSize = 11.sp,
                        color = PolishPrimary
                    )
                )

                if (uiState.isVpnConnected) {
                    Surface(shape = RoundedCornerShape(6.dp), color = PolishGreenAccent.copy(alpha = 0.2f)) {
                        Text(
                            "VPN SHIELD ON",
                            style = MaterialTheme.typography.labelSmall.copy(color = PolishGreenAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = dayOfWeek,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 38.sp,
                    color = TextPrimary
                )
            )

            Text(
                text = "$monthAndDay • 72°F Sunny",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PolishGreenAccent))
                    Text(
                        "Play Protect & Security Certified",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PolishBackground.copy(alpha = 0.7f),
                    modifier = Modifier.clickable { onOpenAppDrawer() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "All Apps",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PolishPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = PolishPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// WIDGET 2: WEATHER & CLOCK
// -------------------------------------------------------------
@Composable
fun WeatherClockWidget(
    dayOfWeek: String,
    monthAndDay: String,
    onOpenAppDrawer: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PolishPrimaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(22.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("10:42 AM", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold))
                Text("$dayOfWeek, $monthAndDay", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(36.dp))
                Text("72°F", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("San Francisco", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
            }
        }
    }
}

// -------------------------------------------------------------
// WIDGET 3: SYSTEM VITALS
// -------------------------------------------------------------
@Composable
fun SystemVitalsWidget(
    uiState: WordOsUiState,
    onOpenApp: (SystemAppId) -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
        modifier = Modifier.fillMaxWidth().clickable { onOpenApp(SystemAppId.SECURITY) }
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SYSTEM VITALS & SECURITY", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                Text("Tap for Security Center", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("RAM", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text("${uiState.usedRamMb} / ${uiState.totalRamMb} MB", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
                Column {
                    Text("Battery", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text("${uiState.batteryPercent}% Healthy", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
                Column {
                    Text("VPN", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text(if (uiState.isVpnConnected) "Encrypted" else "Off", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = if (uiState.isVpnConnected) PolishGreenAccent else TextSecondary))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// HOME APP GRID ITEM
// -------------------------------------------------------------
@Composable
fun HomeAppGridItem(
    appId: SystemAppId,
    iconShape: Shape,
    onClick: () -> Unit
) {
    val (containerColor, iconColor) = when (appId) {
        SystemAppId.SECURITY -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
        SystemAppId.APP_STUDIO -> Pair(Color(0xFFF3E5F5), Color(0xFF7B1FA2))
        SystemAppId.PLAY_STORE -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        SystemAppId.DOCS -> Pair(Color(0xFFEDE7F6), PolishPrimary)
        SystemAppId.SETTINGS -> Pair(Color(0xFFECEFF1), Color(0xFF455A64))
        SystemAppId.FILES -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
        SystemAppId.TERMINAL -> Pair(Color(0xFF212121), Color(0xFF00E676))
        SystemAppId.ASSISTANT -> Pair(PolishSecondaryContainer, PolishPrimary)
        else -> Pair(PolishPrimaryContainer, PolishOnPrimaryContainer)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(6.dp)
            .testTag("home_app_${appId.iconKey}")
    ) {
        Surface(
            modifier = Modifier.size(54.dp),
            shape = iconShape,
            color = containerColor,
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getIconForApp(appId),
                    contentDescription = appId.title,
                    tint = iconColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Text(
            text = appId.title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ),
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

fun getIconForApp(appId: SystemAppId): ImageVector = when (appId) {
    SystemAppId.HOME -> Icons.Default.Home
    SystemAppId.SECURITY -> Icons.Default.Shield
    SystemAppId.APP_STUDIO -> Icons.Default.AutoAwesome
    SystemAppId.ASSISTANT -> Icons.Default.AutoAwesome
    SystemAppId.PLAY_STORE -> Icons.Default.Shop
    SystemAppId.DOCS -> Icons.Default.Description
    SystemAppId.SETTINGS -> Icons.Default.Settings
    SystemAppId.FILES -> Icons.Default.Folder
    SystemAppId.TERMINAL -> Icons.Default.Terminal
    SystemAppId.PHONE -> Icons.Default.Phone
    SystemAppId.CALCULATOR -> Icons.Default.Calculate
    SystemAppId.COMMUNITY_APP_RUNNER -> Icons.Default.Apps
}
