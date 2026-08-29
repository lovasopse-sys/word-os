package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.WordOsUiState
import com.example.ui.WordOsViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherCustomizerSheet(
    viewModel: WordOsViewModel,
    uiState: WordOsUiState,
    onDismiss: () -> Unit
) {
    val themes = listOf(
        Pair("POLISH", "Professional Polish"),
        Pair("CYBER", "Cyberpunk Neon"),
        Pair("STEALTH", "Stealth Noir"),
        Pair("TOKYO", "Neo-Tokyo"),
        Pair("EMERALD", "Emerald Forest")
    )

    val iconShapes = listOf(
        Pair("ROUNDED", "Rounded 18dp"),
        Pair("CIRCLE", "Circular"),
        Pair("SQUIRCLE", "Squircle"),
        Pair("HEXAGON", "Hexagon")
    )

    val gridDensities = listOf("3x3", "4x4", "5x5")

    val widgets = listOf(
        Pair("INTELLIGENCE", "Intelligence Glance"),
        Pair("WEATHER", "Weather & Clock"),
        Pair("VITALS", "System Vitals & VPN")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PolishSurfaceCard,
        modifier = Modifier.testTag("launcher_customizer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Word OS Launcher Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Customize appearance, icon shapes, grid & home widgets",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Theme Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "COLOR THEME & SYSTEM PALETTE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary, letterSpacing = 1.2.sp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themes) { (key, label) ->
                        FilterChip(
                            selected = uiState.launcherTheme == key,
                            onClick = { viewModel.setLauncherTheme(key) },
                            label = { Text(label, fontSize = 12.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (key) {
                                                "CYBER" -> Color(0xFF0F4C81)
                                                "STEALTH" -> Color(0xFF212121)
                                                "TOKYO" -> Color(0xFFE91E63)
                                                "EMERALD" -> Color(0xFF2E7D32)
                                                else -> PolishPrimary
                                            }
                                        )
                                )
                            }
                        )
                    }
                }
            }

            // Icon Shapes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "APP ICON SHAPE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary, letterSpacing = 1.2.sp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(iconShapes) { (key, label) ->
                        FilterChip(
                            selected = uiState.launcherIconShape == key,
                            onClick = { viewModel.setIconShape(key) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Grid Density
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "HOME SCREEN GRID LAYOUT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary, letterSpacing = 1.2.sp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    gridDensities.forEach { grid ->
                        FilterChip(
                            selected = uiState.launcherGridDensity == grid,
                            onClick = { viewModel.setGridDensity(grid) },
                            label = { Text(grid, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Widget Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "PRIMARY HOME WIDGET",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary, letterSpacing = 1.2.sp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(widgets) { (key, label) ->
                        FilterChip(
                            selected = uiState.launcherWidgetStyle == key,
                            onClick = { viewModel.setWidgetStyle(key) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Apply Launcher Changes")
            }
        }
    }
}
