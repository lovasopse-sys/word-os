package com.example.ui.screens.apps.calc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
fun WordCalcScreen(
    modifier: Modifier = Modifier
) {
    var display by remember { mutableStateOf("0") }
    var previousValue by remember { mutableStateOf<Double?>(null) }
    var currentOp by remember { mutableStateOf<String?>(null) }
    var isNewNumber by remember { mutableStateOf(true) }

    fun onDigit(d: String) {
        if (isNewNumber) {
            display = d
            isNewNumber = false
        } else {
            display = if (display == "0") d else display + d
        }
    }

    fun onOp(op: String) {
        val current = display.toDoubleOrNull() ?: 0.0
        previousValue = current
        currentOp = op
        isNewNumber = true
    }

    fun onEquals() {
        val prev = previousValue
        val op = currentOp
        val current = display.toDoubleOrNull() ?: 0.0
        if (prev != null && op != null) {
            val result = when (op) {
                "+" -> prev + current
                "-" -> prev - current
                "×" -> prev * current
                "÷" -> if (current != 0.0) prev / current else Double.NaN
                else -> current
            }
            display = if (result.isNaN()) "Error" else if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
            previousValue = null
            currentOp = null
            isNewNumber = true
        }
    }

    fun onClear() {
        display = "0"
        previousValue = null
        currentOp = null
        isNewNumber = true
    }

    val buttons = listOf(
        listOf("C" to SurfaceCardElevated, "±" to SurfaceCardElevated, "%" to SurfaceCardElevated, "÷" to CyberTeal),
        listOf("7" to SurfaceCard, "8" to SurfaceCard, "9" to SurfaceCard, "×" to CyberTeal),
        listOf("4" to SurfaceCard, "5" to SurfaceCard, "6" to SurfaceCard, "-" to CyberTeal),
        listOf("1" to SurfaceCard, "2" to SurfaceCard, "3" to SurfaceCard, "+" to CyberTeal),
        listOf("0" to SurfaceCard, "." to SurfaceCard, "=" to NeonGreen)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .padding(20.dp)
            .testTag("word_calc_screen"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, end = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (currentOp != null && previousValue != null) {
                Text(
                    text = "${previousValue} $currentOp",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextTertiary)
                )
            }
            Text(
                text = display,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                maxLines = 1
            )
        }

        // Keypad
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row.forEach { (label, bg) ->
                        val isWide = label == "0"
                        Surface(
                            modifier = Modifier
                                .weight(if (isWide) 2f else 1f)
                                .height(64.dp)
                                .clip(CircleShape)
                                .clickable {
                                    when (label) {
                                        "C" -> onClear()
                                        "+", "-", "×", "÷" -> onOp(label)
                                        "=" -> onEquals()
                                        "±" -> {
                                            val v = display.toDoubleOrNull() ?: 0.0
                                            display = (-v).toString()
                                        }
                                        "%" -> {
                                            val v = display.toDoubleOrNull() ?: 0.0
                                            display = (v / 100.0).toString()
                                        }
                                        "." -> {
                                            if (!display.contains(".")) display += "."
                                        }
                                        else -> onDigit(label)
                                    }
                                }
                                .testTag("calc_btn_$label"),
                            shape = CircleShape,
                            color = bg
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (bg == NeonGreen || bg == CyberTeal) DeepNavy else TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
