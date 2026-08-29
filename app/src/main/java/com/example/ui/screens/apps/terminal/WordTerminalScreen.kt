package com.example.ui.screens.apps.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

data class TerminalLine(
    val prompt: String? = null,
    val output: String,
    val isError: Boolean = false,
    val isSuccess: Boolean = false
)

@Composable
fun WordTerminalScreen(
    onSendGeminiPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var commandInput by remember { mutableStateOf("") }
    val lines = remember {
        mutableStateListOf(
            TerminalLine(output = "Word OS Shell v36.2.0 [Android 16 Base / Linux 6.6.21-word-os-arm64]", isSuccess = true),
            TerminalLine(output = "Google Play Services Integration: ACTIVE (v24.26.16)"),
            TerminalLine(output = "Type 'help' for a list of internal commands, or 'gemini <query>' for AI reasoning.\n")
        )
    }

    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    fun executeCommand(rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isBlank()) return

        lines.add(TerminalLine(prompt = "root@wordos:~# $cmd", output = ""))

        when {
            cmd.equals("help", ignoreCase = true) -> {
                lines.add(TerminalLine(output = """Available Commands:
  • play-services status - Display Play Services & Play Protect health
  • pm list packages     - List installed Word OS system & user packages
  • uname -a             - Print kernel & OS architecture
  • free                 - Display memory & RAM statistics
  • top                  - Display active system tasks
  • date                 - Show current system date & time
  • gemini <prompt>      - Query built-in Gemini Assistant reasoning
  • clear                - Clear the terminal screen"""))
            }
            cmd.equals("clear", ignoreCase = true) -> {
                lines.clear()
            }
            cmd.equals("uname -a", ignoreCase = true) -> {
                lines.add(TerminalLine(output = "Linux wordos-device 6.6.21-wordos-android16 #1 SMP PREEMPT Aug 2026 aarch64 GNU/Linux (Word OS 16.0)"))
            }
            cmd.equals("play-services status", ignoreCase = true) -> {
                lines.add(TerminalLine(output = """[PLAY SERVICES DIAGNOSTICS]
  Google Play Services: v24.26.16-all [0] [PR] 654928192
  Play Protect Engine: CERTIFIED (Score 100/100)
  Play Integrity API: MEETS_BASIC_INTEGRITY | MEETS_DEVICE_INTEGRITY | MEETS_STRONG_INTEGRITY
  Google Sign-in: ENABLED (Credential Manager 1.3.0)
  Firebase Firestore Sync: CONNECTED (word_os_users)
  Status: FULL COMPATIBILITY VERIFIED""", isSuccess = true))
            }
            cmd.equals("pm list packages", ignoreCase = true) -> {
                lines.add(TerminalLine(output = """package:com.wordos.assistant
package:com.android.vending (Google Play Store)
package:com.wordos.docs
package:com.android.settings
package:com.wordos.files
package:com.wordos.terminal
package:com.google.android.gms (Google Play Services)
package:com.google.android.dialer
package:com.google.android.calculator"""))
            }
            cmd.equals("free", ignoreCase = true) -> {
                lines.add(TerminalLine(output = """              total        used        free      shared  buff/cache   available
Mem:        8192000     3840120     4351880       34200     1420500     4120300
Swap:       4194304           0     4194304"""))
            }
            cmd.equals("top", ignoreCase = true) -> {
                lines.add(TerminalLine(output = """Tasks: 142 total,   1 running, 141 sleeping,   0 stopped,   0 zombie
%Cpu(s):  3.2 us,  1.1 sy,  0.0 ni, 95.7 id,  0.0 wa,  0.0 hi,  0.0 si
PID  USER   PR  NI    VIRT    RES    SHR S  %CPU  %MEM     TIME+ COMMAND
1001 root   20   0 1450200 182400  98200 S   2.4   2.2   0:14.20 wordos.system
1042 user   20   0  982100 120400  64100 S   1.8   1.4   0:08.12 gemini.service
 412 system 20   0  540200  84100  42000 S   0.6   1.0   0:02.40 gms.playcore"""))
            }
            cmd.equals("date", ignoreCase = true) -> {
                lines.add(TerminalLine(output = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.getDefault()).format(Date())))
            }
            cmd.startsWith("gemini ", ignoreCase = true) -> {
                val prompt = cmd.removePrefix("gemini ").trim()
                lines.add(TerminalLine(output = "[Word Assistant] Forwarding prompt to Gemini reasoning engine...", isSuccess = true))
                onSendGeminiPrompt(prompt)
            }
            else -> {
                lines.add(TerminalLine(output = "sh: command not found: $cmd. Type 'help' for commands.", isError = true))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .testTag("word_terminal_screen")
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF0F172A),
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CyberTeal.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = CyberTeal, modifier = Modifier.size(18.dp))
                }

                Column {
                    Text(
                        text = "Word Shell (root@wordos)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Text(
                        text = "Android 16 Dev Shell • BASH Mode",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonGreen,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }

        // Terminal Content Output
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(lines) { line ->
                if (line.prompt != null) {
                    Text(
                        text = line.prompt,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CyberTeal,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }
                if (line.output.isNotBlank()) {
                    Text(
                        text = line.output,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when {
                                line.isError -> NeonCoral
                                line.isSuccess -> NeonGreen
                                else -> TextPrimary
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }

        // Input Prompt
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF0F172A)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = NeonGreen,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                )

                TextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    placeholder = {
                        Text(
                            text = "type 'help' or command...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextTertiary,
                                fontFamily = FontFamily.Monospace
                            )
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
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val cmd = commandInput
                            commandInput = ""
                            executeCommand(cmd)
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("terminal_input_field"),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        val cmd = commandInput
                        commandInput = ""
                        executeCommand(cmd)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = NeonGreen, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
