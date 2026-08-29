package com.example.ui.system

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WordOsUiState
import com.example.ui.theme.*

@Composable
fun QuickSettingsPanel(
    uiState: WordOsUiState,
    onClose: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleMobileData: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleAirplaneMode: () -> Unit,
    onToggleDnd: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassOverlay)
            .clickable { onClose() }
            .testTag("quick_settings_overlay")
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 40.dp)
                .clickable(enabled = false) {}
                .testTag("quick_settings_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderMedium)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header: Title & Close / Settings button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Word OS Control Center",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Android 16 • Play Services v24.26 Active",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PolishGreenAccent,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PolishSurfaceVariant)
                                .testTag("qs_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = PolishPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PolishSurfaceVariant)
                                .testTag("qs_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Shade",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Grid of Quick Setting Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileItem(
                        icon = Icons.Default.Wifi,
                        label = "Wi-Fi",
                        subtitle = if (uiState.isWifiEnabled) "WordOS-Ultra" else "Off",
                        isActive = uiState.isWifiEnabled,
                        onClick = onToggleWifi,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileItem(
                        icon = Icons.Default.Bluetooth,
                        label = "Bluetooth",
                        subtitle = if (uiState.isBluetoothEnabled) "Connected" else "Off",
                        isActive = uiState.isBluetoothEnabled,
                        onClick = onToggleBluetooth,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileItem(
                        icon = Icons.Default.SignalCellularAlt,
                        label = "5G Data",
                        subtitle = if (uiState.isMobileDataEnabled) "Word Mobile" else "Off",
                        isActive = uiState.isMobileDataEnabled,
                        onClick = onToggleMobileData,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileItem(
                        icon = Icons.Default.FlashlightOn,
                        label = "Torch",
                        subtitle = if (uiState.isFlashlightEnabled) "On" else "Off",
                        isActive = uiState.isFlashlightEnabled,
                        onClick = onToggleFlashlight,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileItem(
                        icon = Icons.Default.AirplanemodeActive,
                        label = "Airplane",
                        subtitle = if (uiState.isAirplaneMode) "Active" else "Disabled",
                        isActive = uiState.isAirplaneMode,
                        onClick = onToggleAirplaneMode,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileItem(
                        icon = Icons.Default.DoNotDisturbOn,
                        label = "Do Not Disturb",
                        subtitle = if (uiState.isDndEnabled) "Priority Only" else "Off",
                        isActive = uiState.isDndEnabled,
                        onClick = onToggleDnd,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Brightness Slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Default.BrightnessMedium,
                                contentDescription = "Brightness",
                                tint = AccentAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Display Brightness",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                            )
                        }
                        Text(
                            text = "${(uiState.screenBrightness * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                    Slider(
                        value = uiState.screenBrightness,
                        onValueChange = onBrightnessChange,
                        colors = SliderDefaults.colors(
                            thumbColor = PolishPrimary,
                            activeTrackColor = PolishPrimary,
                            inactiveTrackColor = PolishSurfaceVariant
                        ),
                        modifier = Modifier.testTag("brightness_slider")
                    )
                }

                // Volume Slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Volume",
                                tint = PolishPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Media Volume",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                            )
                        }
                        Text(
                            text = "${(uiState.volumeLevel * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                    Slider(
                        value = uiState.volumeLevel,
                        onValueChange = onVolumeChange,
                        colors = SliderDefaults.colors(
                            thumbColor = PolishPrimary,
                            activeTrackColor = PolishPrimary,
                            inactiveTrackColor = PolishSurfaceVariant
                        ),
                        modifier = Modifier.testTag("volume_slider")
                    )
                }
            }
        }
    }
}

@Composable
fun QuickTileItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("tile_${label.lowercase()}"),
        color = if (isActive) PolishPrimaryContainer else PolishSurfaceVariant,
        border = if (isActive) CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(PolishPrimary.copy(alpha = 0.4f))) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isActive) PolishPrimary else PolishSurfaceCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) Color.White else TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) PolishOnPrimaryContainer else TextPrimary
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = if (isActive) PolishOnPrimaryContainer.copy(alpha = 0.8f) else TextTertiary
                    )
                )
            }
        }
    }
}
