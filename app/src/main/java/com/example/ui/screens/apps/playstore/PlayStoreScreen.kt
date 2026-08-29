package com.example.ui.screens.apps.playstore

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AppItemEntity
import com.example.ui.SystemAppId
import com.example.ui.WordOsUiState
import com.example.ui.theme.*

@Composable
fun PlayStoreScreen(
    uiState: WordOsUiState,
    allApps: List<AppItemEntity>,
    onToggleInstall: (AppItemEntity) -> Unit,
    onOpenApp: (SystemAppId) -> Unit,
    onRunPlayProtectScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val tabs = listOf("For you", "Top charts", "Play Protect", "Manage")

    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) allApps
        else allApps.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.category.contains(searchQuery, ignoreCase = true) ||
            it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .testTag("play_store_screen")
    ) {
        // Play Store Header & Search
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Search Bar in Play Store
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Apps",
                        tint = NeonGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search apps & games in Google Play...",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("play_store_search_input"),
                        singleLine = true
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(CyberTeal.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberTeal
                            )
                        )
                    }
                }

                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceDark,
                    contentColor = NeonGreen,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedTab == index) NeonGreen else TextSecondary
                                    )
                                )
                            },
                            modifier = Modifier.testTag("play_store_tab_$index")
                        )
                    }
                }
            }
        }

        // Body Content
        when (selectedTab) {
            0, 1 -> {
                // Apps Grid / List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Play Services Compatibility Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeonGreen.copy(alpha = 0.4f))),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreen.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = NeonGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Google Play Services Compatible",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    )
                                    Text(
                                        text = "Full Android 16 API support, Play Integrity & SafetyNet certified.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (selectedTab == 0) "Recommended for Word OS" else "Top Charts",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(filteredApps, key = { it.id }) { app ->
                        PlayStoreAppRow(
                            app = app,
                            onToggleInstall = { onToggleInstall(app) },
                            onOpenApp = {
                                val systemId = SystemAppId.entries.find { it.iconKey == app.iconKey }
                                if (systemId != null) {
                                    onOpenApp(systemId)
                                }
                            }
                        )
                    }
                }
            }

            2 -> {
                // Play Protect Scanner Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Play Protect",
                            tint = NeonGreen,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Text(
                        text = "Google Play Protect",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )

                    Text(
                        text = uiState.playProtectStatusText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (uiState.isPlayProtectScanning) CyberTeal else TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Text(
                        text = "Last scan: ${uiState.lastScanTimestamp}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onRunPlayProtectScan,
                        enabled = !uiState.isPlayProtectScanning,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("run_play_protect_scan_btn")
                    ) {
                        if (uiState.isPlayProtectScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = DeepNavy
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanning Device...", color = DeepNavy, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Device Now", color = DeepNavy, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Security Highlights
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Text("Play Integrity API: Passed (MEETS_DEVICE_INTEGRITY)", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Text("APK Signing: Scheme v4 Verified", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Text("Play Services Engine: v24.26.16 Active", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                            }
                        }
                    }
                }
            }

            3 -> {
                // Manage Apps Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Installed on this device (${allApps.count { it.isInstalled }})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }

                    items(allApps.filter { it.isInstalled }, key = { it.id }) { app ->
                        PlayStoreAppRow(
                            app = app,
                            onToggleInstall = { onToggleInstall(app) },
                            onOpenApp = {
                                val systemId = SystemAppId.entries.find { it.iconKey == app.iconKey }
                                if (systemId != null) {
                                    onOpenApp(systemId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayStoreAppRow(
    app: AppItemEntity,
    onToggleInstall: () -> Unit,
    onOpenApp: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SurfaceCardElevated)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("play_app_item_${app.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // App Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when (app.category) {
                            "System" -> CyberTeal.copy(alpha = 0.2f)
                            "Google Services" -> NeonGreen.copy(alpha = 0.2f)
                            "Productivity" -> AccentPurple.copy(alpha = 0.2f)
                            else -> SurfaceCardElevated
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (app.iconKey) {
                        "assistant" -> Icons.Default.AutoAwesome
                        "playstore" -> Icons.Default.Shop
                        "docs" -> Icons.Default.Description
                        "settings" -> Icons.Default.Settings
                        "files" -> Icons.Default.Folder
                        "terminal" -> Icons.Default.Terminal
                        "phone" -> Icons.Default.Phone
                        "calc" -> Icons.Default.Calculate
                        "photos" -> Icons.Default.PhotoLibrary
                        "maps" -> Icons.Default.Map
                        "youtube" -> Icons.Default.PlayArrow
                        "gmail" -> Icons.Default.Mail
                        else -> Icons.Default.Apps
                    },
                    contentDescription = null,
                    tint = when (app.category) {
                        "System" -> CyberTeal
                        "Google Services" -> NeonGreen
                        "Productivity" -> AccentPurple
                        else -> TextPrimary
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "${app.category} • ★ ${app.rating} • ${app.downloadSize}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                )
                if (app.description.isNotBlank()) {
                    Text(
                        text = app.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextTertiary,
                            fontSize = 10.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            // Action Button
            if (app.isInstalled) {
                if (app.isSystemApp) {
                    Button(
                        onClick = onOpenApp,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Open", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = onToggleInstall,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Uninstall", color = NeonCoral, fontSize = 11.sp)
                    }
                }
            } else {
                Button(
                    onClick = onToggleInstall,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Install", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
