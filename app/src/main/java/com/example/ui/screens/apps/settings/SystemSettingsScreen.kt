package com.example.ui.screens.apps.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.firebase.AuthUserState
import com.example.data.remote.firebase.CloudSyncStatus
import com.example.ui.WordOsUiState
import com.example.ui.theme.*

@Composable
fun SystemSettingsScreen(
    uiState: WordOsUiState,
    authState: AuthUserState,
    syncState: CloudSyncStatus,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleMobileData: () -> Unit,
    onClearRam: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .testTag("system_settings_screen")
    ) {
        // App Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedSection != null) {
                    IconButton(
                        onClick = { selectedSection = null }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyberTeal.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = CyberTeal, modifier = Modifier.size(20.dp))
                    }
                }

                Column {
                    Text(
                        text = selectedSection ?: "Word OS Settings",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Android 16 • Google Play Certified",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonGreen,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Google Account & Firebase Auth Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CyberTeal.copy(alpha = 0.4f))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_google_account_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (authState.isLoggedIn) NeonGreen.copy(alpha = 0.2f)
                                            else SurfaceCardElevated
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (authState.isLoggedIn) Icons.Default.AccountCircle else Icons.Default.PersonOutline,
                                        contentDescription = null,
                                        tint = if (authState.isLoggedIn) NeonGreen else TextSecondary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = authState.displayName ?: "Word OS Explorer",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    )
                                    Text(
                                        text = authState.email ?: "Sign in with Google Account",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            if (authState.isLoggedIn) {
                                OutlinedButton(
                                    onClick = onSignOutGoogle,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Sign out", color = NeonCoral, fontSize = 11.sp)
                                }
                            } else {
                                Button(
                                    onClick = onSignInGoogle,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("google_sign_in_btn")
                                ) {
                                    Text("Sign in", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        // Play Services Cloud status
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CloudSync, contentDescription = null, tint = CyberTeal, modifier = Modifier.size(14.dp))
                                Text("Firestore Cloud Sync", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            }
                            Text(
                                text = syncState.syncMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NeonGreen,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }

            // Category: System Info & About Word OS
            item {
                SettingsCategoryHeader(title = "About Device")
            }

            item {
                SettingsOptionRow(
                    icon = Icons.Default.Info,
                    title = "About Word OS",
                    subtitle = "WordOS v36.2.0 'Carbon' • Android 16",
                    onClick = {}
                )
            }

            item {
                SettingsOptionRow(
                    icon = Icons.Default.Security,
                    title = "Google Play Services & Security",
                    subtitle = "Play Protect certified • Security Patch Aug 2026",
                    onClick = {}
                )
            }

            // Category: Connectivity
            item {
                SettingsCategoryHeader(title = "Network & Connectivity")
            }

            item {
                SettingsSwitchRow(
                    icon = Icons.Default.Wifi,
                    title = "Wi-Fi",
                    subtitle = if (uiState.isWifiEnabled) "Connected to WordOS-Mesh-5G" else "Disconnected",
                    isChecked = uiState.isWifiEnabled,
                    onCheckedChange = { onToggleWifi() }
                )
            }

            item {
                SettingsSwitchRow(
                    icon = Icons.Default.Bluetooth,
                    title = "Bluetooth",
                    subtitle = if (uiState.isBluetoothEnabled) "Ready for devices" else "Off",
                    isChecked = uiState.isBluetoothEnabled,
                    onCheckedChange = { onToggleBluetooth() }
                )
            }

            item {
                SettingsSwitchRow(
                    icon = Icons.Default.SignalCellularAlt,
                    title = "Mobile Network & 5G",
                    subtitle = if (uiState.isMobileDataEnabled) "Word Wireless LTE/5G" else "Off",
                    isChecked = uiState.isMobileDataEnabled,
                    onCheckedChange = { onToggleMobileData() }
                )
            }

            // Category: Performance & Storage
            item {
                SettingsCategoryHeader(title = "Storage & Memory")
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RAM Usage",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                            )
                            Button(
                                onClick = onClearRam,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Optimize", color = DeepNavy, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { uiState.usedRamMb.toFloat() / uiState.totalRamMb.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = CyberTeal,
                            trackColor = SurfaceDark,
                        )

                        Text(
                            text = "${uiState.usedRamMb} MB used of ${uiState.totalRamMb} MB total memory",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }
            }

            item {
                SettingsOptionRow(
                    icon = Icons.Default.Storage,
                    title = "Internal Storage",
                    subtitle = "32.4 GB used of 128 GB (95.6 GB free)",
                    onClick = {}
                )
            }

            item {
                SettingsOptionRow(
                    icon = Icons.Default.BatteryChargingFull,
                    title = "Battery Health",
                    subtitle = "${uiState.batteryPercent}% • Adaptive Battery Enabled",
                    onClick = {}
                )
            }
        }
    }
}

@Composable
fun SettingsCategoryHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = CyberTeal
        ),
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
fun SettingsOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SurfaceCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp))
            }

            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isChecked) CyberTeal.copy(alpha = 0.2f) else SurfaceCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isChecked) CyberTeal else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp))
            }

            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepNavy,
                    checkedTrackColor = CyberTeal,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceDark
                )
            )
        }
    }
}
