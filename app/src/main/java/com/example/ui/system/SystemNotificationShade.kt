package com.example.ui.system

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.NotificationPriority
import com.example.ui.SystemNotification
import com.example.ui.WordOsUiState
import com.example.ui.theme.*

@Composable
fun SystemNotificationShade(
    notifications: List<SystemNotification>,
    uiState: WordOsUiState,
    onClose: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onSummarizeWithAi: () -> Unit,
    onExecuteAiPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    val filteredNotifications = remember(notifications, selectedCategoryFilter) {
        if (selectedCategoryFilter == "ALL") notifications
        else if (selectedCategoryFilter == "SECURITY") notifications.filter { it.priority == NotificationPriority.URGENT_SECURITY }
        else if (selectedCategoryFilter == "AI") notifications.filter { it.priority == NotificationPriority.AI_COMMUNICATIONS }
        else notifications.filter { it.priority == NotificationPriority.NORMAL }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassOverlay)
            .clickable { onClose() }
            .testTag("notification_shade_overlay")
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 36.dp)
                .clickable(enabled = false) {}
                .testTag("notification_shade_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BorderMedium)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Unified Notifications",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "${notifications.size} total alerts • Intelligently Prioritized",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (notifications.isNotEmpty()) {
                            TextButton(
                                onClick = onClearAll,
                                modifier = Modifier.testTag("clear_all_notifications_btn")
                            ) {
                                Text(
                                    text = "Clear all",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PolishPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PolishSurfaceVariant)
                                .testTag("close_notifications_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // AI Summarizer Button & Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PolishPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSummarizeWithAi() }
                        .testTag("ai_summarize_notifications_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PolishPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                if (uiState.isAiSummarizingNotifications) "Gemini is synthesizing alerts..." else "AI Notification Summary Briefing",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary)
                            )
                        }
                        if (uiState.isAiSummarizingNotifications) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = PolishPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = PolishPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // AI Summary Result Box
                if (uiState.notificationAiSummary != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PolishBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            uiState.notificationAiSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, lineHeight = 16.sp),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Category Filter Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedCategoryFilter == "ALL",
                        onClick = { selectedCategoryFilter = "ALL" },
                        label = { Text("All (${notifications.size})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedCategoryFilter == "SECURITY",
                        onClick = { selectedCategoryFilter = "SECURITY" },
                        label = { Text("Security", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedCategoryFilter == "AI",
                        onClick = { selectedCategoryFilter = "AI" },
                        label = { Text("AI & Comms", fontSize = 11.sp) }
                    )
                }

                if (filteredNotifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsNone,
                                contentDescription = "No notifications",
                                tint = TextTertiary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No unread notifications in this category",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredNotifications, key = { it.id }) { item ->
                            NotificationCardItem(
                                notification = item,
                                onDismiss = { onDismissNotification(item.id) },
                                onExecuteAiPrompt = onExecuteAiPrompt
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCardItem(
    notification: SystemNotification,
    onDismiss: () -> Unit,
    onExecuteAiPrompt: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PolishBackground,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_item_${notification.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when (notification.priority) {
                                    NotificationPriority.URGENT_SECURITY -> PolishGreenAccent.copy(alpha = 0.2f)
                                    NotificationPriority.AI_COMMUNICATIONS -> PolishPrimary.copy(alpha = 0.2f)
                                    else -> PolishSecondaryContainer
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (notification.appIcon) {
                                "playstore" -> Icons.Default.Security
                                "security" -> Icons.Default.Shield
                                "assistant" -> Icons.Default.AutoAwesome
                                "studio" -> Icons.Default.RocketLaunch
                                else -> Icons.Default.Info
                            },
                            contentDescription = null,
                            tint = when (notification.priority) {
                                NotificationPriority.URGENT_SECURITY -> PolishGreenAccent
                                NotificationPriority.AI_COMMUNICATIONS -> PolishPrimary
                                else -> TextPrimary
                            },
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = PolishPrimaryContainer
                    ) {
                        Text(
                            text = notification.category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = PolishPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = notification.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = TextTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = notification.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            )

            // AI Smart Action button if available
            notification.quickActionPrompt?.let { prompt ->
                Button(
                    onClick = { onExecuteAiPrompt(prompt) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PolishPrimaryContainer),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("ai_quick_action_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PolishPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Ask Word Assistant to reason",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}
