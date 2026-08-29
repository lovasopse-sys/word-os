package com.example.ui.system

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GestureNavBar(
    isAppOpen: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit,
    onAssistantLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(48.dp)
            .testTag("gesture_nav_bar"),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back Button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("nav_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isAppOpen) TextPrimary else TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Central Gesture Pill (Tap for Home, Long Press for Word AI Assistant)
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(PolishPrimary.copy(alpha = 0.5f))
                    .combinedClickable(
                        onClick = onHome,
                        onLongClick = onAssistantLongPress
                    )
                    .testTag("nav_gesture_pill")
            )

            // Recent Apps Button
            IconButton(
                onClick = onRecents,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("nav_recents_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CropSquare,
                    contentDescription = "Recent Apps",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
