package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AppItemEntity
import com.example.ui.SystemAppId
import com.example.ui.theme.*

@Composable
fun AppDrawerSheet(
    allApps: List<AppItemEntity>,
    onOpenApp: (SystemAppId) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "System", "Security", "Google Services", "Productivity", "Tools")

    val filteredApps = remember(allApps, searchQuery, selectedCategory) {
        allApps.filter { app ->
            (selectedCategory == "All" || app.category.equals(selectedCategory, ignoreCase = true)) &&
            (searchQuery.isBlank() || app.name.contains(searchQuery, ignoreCase = true) || app.category.contains(searchQuery, ignoreCase = true))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassOverlay)
            .clickable { onDismiss() }
            .testTag("app_drawer_overlay")
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {}
                .testTag("app_drawer_card"),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderMedium)),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(TextTertiary)
                        .align(Alignment.CenterHorizontally)
                )

                // Gemini App Creator Banner inside drawer
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PolishPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenApp(SystemAppId.APP_STUDIO) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(PolishPrimary), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Build an App with Gemini", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                                Text("Launch instantly on Word OS", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp))
                            }
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = PolishPrimary)
                    }
                }

                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PolishSurfaceVariant)
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = PolishPrimary, modifier = Modifier.size(20.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Word OS apps...", style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)) },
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
                            .testTag("app_drawer_search_field"),
                        singleLine = true
                    )
                }

                // Category Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                // Grid of all installed & system apps
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredApps, key = { it.id }) { app ->
                        val (containerColor, iconColor) = when (app.iconKey) {
                            "security" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                            "studio" -> Color(0xFFF3E5F5) to Color(0xFF7B1FA2)
                            "playstore" -> PolishBlueContainer to PolishBlueAccent
                            "docs" -> PolishRedContainer to PolishRedAccent
                            "files" -> PolishGreenContainer to PolishGreenAccent
                            "settings" -> PolishPurpleContainer to PolishPurpleAccent
                            "assistant" -> PolishSurfaceDark to Color.White
                            "terminal" -> PolishSurfaceDark to PolishGreenAccent
                            "phone" -> PolishGreenContainer to PolishGreenAccent
                            "calc" -> PolishAmberContainer to PolishAmberAccent
                            "photos" -> PolishAmberContainer to PolishAmberAccent
                            "maps" -> PolishGreenContainer to PolishGreenAccent
                            "youtube" -> PolishRedContainer to PolishRedAccent
                            "gmail" -> PolishRedContainer to PolishRedAccent
                            else -> PolishSurfaceVariant to TextPrimary
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clickable {
                                    val systemId = when (app.iconKey) {
                                        "security" -> SystemAppId.SECURITY
                                        "studio" -> SystemAppId.APP_STUDIO
                                        "assistant" -> SystemAppId.ASSISTANT
                                        "playstore" -> SystemAppId.PLAY_STORE
                                        "docs" -> SystemAppId.DOCS
                                        "settings" -> SystemAppId.SETTINGS
                                        "files" -> SystemAppId.FILES
                                        "terminal" -> SystemAppId.TERMINAL
                                        "phone" -> SystemAppId.PHONE
                                        "calc" -> SystemAppId.CALCULATOR
                                        else -> SystemAppId.PLAY_STORE
                                    }
                                    onOpenApp(systemId)
                                }
                                .testTag("drawer_app_icon_${app.iconKey}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(containerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app.iconKey == "assistant") {
                                    Text(
                                        text = "W",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                } else {
                                    Icon(
                                        imageVector = when (app.iconKey) {
                                            "security" -> Icons.Default.Shield
                                            "studio" -> Icons.Default.AutoAwesome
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
                                        contentDescription = app.name,
                                        tint = iconColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
