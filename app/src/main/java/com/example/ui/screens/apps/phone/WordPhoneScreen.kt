package com.example.ui.screens.apps.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.ui.theme.*

@Composable
fun WordPhoneScreen(
    modifier: Modifier = Modifier
) {
    var dialNumber by remember { mutableStateOf("") }
    var callStatus by remember { mutableStateOf<String?>(null) }

    val keypad = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "", "0" to "+", "#" to "")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .padding(20.dp)
            .testTag("word_phone_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top display
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Phone • Word OS",
                style = MaterialTheme.typography.labelMedium.copy(color = CyberTeal, fontWeight = FontWeight.Bold)
            )

            Text(
                text = dialNumber.ifBlank { "Dial Number" },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (dialNumber.isNotBlank()) TextPrimary else TextTertiary
                ),
                maxLines = 1
            )

            callStatus?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = NeonGreen,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Keypad Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            keypad.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row.forEach { (num, sub) ->
                        Surface(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (dialNumber.length < 15) {
                                        dialNumber += num
                                    }
                                }
                                .testTag("dial_btn_$num"),
                            shape = CircleShape,
                            color = SurfaceCard
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = TextTertiary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons: Call & Backspace
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(56.dp))

            // Call Button
            IconButton(
                onClick = {
                    if (dialNumber.isNotBlank()) {
                        callStatus = "Calling $dialNumber via Word 5G..."
                    }
                },
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(NeonGreen)
                    .testTag("dial_call_btn")
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", tint = DeepNavy, modifier = Modifier.size(30.dp))
            }

            // Backspace Button
            IconButton(
                onClick = {
                    if (dialNumber.isNotEmpty()) {
                        dialNumber = dialNumber.dropLast(1)
                        if (dialNumber.isEmpty()) callStatus = null
                    }
                },
                modifier = Modifier
                    .size(56.dp)
                    .testTag("dial_backspace_btn")
            ) {
                Icon(Icons.Default.Backspace, contentDescription = "Backspace", tint = TextSecondary, modifier = Modifier.size(24.dp))
            }
        }
    }
}
