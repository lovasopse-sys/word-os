package com.example.ui.screens.apps.studio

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CommunityAppEntity
import com.example.ui.WordOsUiState
import com.example.ui.WordOsViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityAppRunnerScreen(
    app: CommunityAppEntity,
    viewModel: WordOsViewModel,
    uiState: WordOsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                app.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = PolishPrimaryContainer
                            ) {
                                Text(
                                    "Word OS Runtime",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PolishPrimary, fontSize = 9.sp),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            "by ${app.author} • ${app.category}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("app_runner_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.likeCommunityApp(app) }) {
                        Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color(0xFFE91E63))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PolishSurfaceCard)
            )
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("community_app_runner_screen")
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PolishBackground)
        ) {
            when (app.id) {
                "community_pomodoro_forge" -> PomodoroAppEngine()
                "community_crypto_pulse" -> CryptoPulseAppEngine()
                "community_habit_spark" -> HabitSparkAppEngine()
                "community_byte_quiz" -> ByteQuizAppEngine()
                else -> GenericDynamicAiAppEngine(app = app, viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

// -------------------------------------------------------------
// APP 1: FOCUSFORGE POMODORO ENGINE
// -------------------------------------------------------------
@Composable
fun PomodoroAppEngine() {
    var isRunning by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(25 * 60) }
    var completedSessions by remember { mutableStateOf(3) }
    var ambientNoise by remember { mutableStateOf("White Noise") }
    val tasks = remember { mutableStateListOf("Review Word OS Architecture", "Design VPN Shield UI", "Submit Play Protect Verification") }
    var newTaskText by remember { mutableStateOf("") }

    LaunchedEffect(isRunning) {
        while (isRunning && secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
        if (secondsLeft == 0 && isRunning) {
            isRunning = false
            completedSessions += 1
            secondsLeft = 25 * 60
        }
    }

    val minutes = secondsLeft / 60
    val secs = secondsLeft % 60
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "FOCUS SESSION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary, letterSpacing = 1.4.sp)
                    )

                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 64.sp
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { isRunning = !isRunning },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary)
                        ) {
                            Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRunning) "Pause" else "Start Focus")
                        }

                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                secondsLeft = 25 * 60
                            },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Sessions", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            Text("$completedSessions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Focus Time", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            Text("${completedSessions * 25}m", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Focus Task Checklist
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FOCUS CHECKLIST", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            placeholder = { Text("Add focus task...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newTaskText.isNotBlank()) {
                                    tasks.add(newTaskText)
                                    newTaskText = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    }

                    tasks.forEachIndexed { index, task ->
                        var isDone by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDone = !isDone }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(checked = isDone, onCheckedChange = { isDone = it })
                            Text(
                                task,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isDone) TextSecondary else TextPrimary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// APP 2: CRYPTOPULSE LIVE SIMULATOR ENGINE
// -------------------------------------------------------------
@Composable
fun CryptoPulseAppEngine() {
    var usdBalance by remember { mutableStateOf(10000.0) }
    var btcBalance by remember { mutableStateOf(0.15) }
    var btcPrice by remember { mutableStateOf(67420.0) }
    var ethPrice by remember { mutableStateOf(3520.0) }
    var solPrice by remember { mutableStateOf(178.5) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            val delta = (-150..150).random().toDouble()
            btcPrice = (btcPrice + delta).coerceAtLeast(1000.0)
        }
    }

    val totalPortfolioUsd = usdBalance + (btcBalance * btcPrice)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Portfolio Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishPrimaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SIMULATED PORTFOLIO VALUE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                    Text(
                        String.format(Locale.getDefault(), "$%,.2f", totalPortfolioUsd),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("USD Cash: $%,.2f".format(usdBalance), style = MaterialTheme.typography.bodySmall)
                        Text("BTC Holdings: %.4f".format(btcBalance), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Live Market Ticker & Instant Trade
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("LIVE TICKER & PAPER TRADING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFF7931A)), contentAlignment = Alignment.Center) {
                                Text("₿", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Column {
                                Text("Bitcoin (BTC)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Live Market Index", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            }
                        }
                        Text(
                            String.format(Locale.getDefault(), "$%,.2f", btcPrice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = PolishGreenAccent)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (usdBalance >= 500.0) {
                                    usdBalance -= 500.0
                                    btcBalance += (500.0 / btcPrice)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PolishGreenAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Buy $500 BTC", color = Color.White)
                        }

                        Button(
                            onClick = {
                                if (btcBalance >= 0.01) {
                                    val sellAmount = 0.01
                                    btcBalance -= sellAmount
                                    usdBalance += (sellAmount * btcPrice)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sell 0.01 BTC", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// APP 3: HABITSPARK DAILY ENGINE
// -------------------------------------------------------------
@Composable
fun HabitSparkAppEngine() {
    var waterGlasses by remember { mutableStateOf(5) }
    var streakDays by remember { mutableStateOf(14) }
    var didWorkout by remember { mutableStateOf(true) }
    var didRead by remember { mutableStateOf(false) }
    var didMeditate by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishPrimaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CURRENT HABIT STREAK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                        Text("$streakDays Days", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold))
                        Text("Top 5% Word OS Habit Champions", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                    }
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(PolishPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        // Hydration Counter
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("DAILY WATER HYDRATION (GOAL: 8 GLASSES)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$waterGlasses / 8 Glasses (${waterGlasses * 250} ml)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { if (waterGlasses > 0) waterGlasses -= 1 }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            IconButton(onClick = { waterGlasses += 1 }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = PolishPrimary)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (waterGlasses / 8.0f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = PolishPrimary,
                        trackColor = PolishPrimary.copy(alpha = 0.15f)
                    )
                }
            }
        }

        // Daily Checklist
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DAILY PROTOCOL", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))

                    HabitRow(title = "Morning 30-min Workout", checked = didWorkout, onToggle = { didWorkout = it })
                    HabitRow(title = "Read 15 Pages of Book", checked = didRead, onToggle = { didRead = it })
                    HabitRow(title = "Diaphragmatic Breath & Meditation", checked = didMeditate, onToggle = { didMeditate = it })
                }
            }
        }
    }
}

@Composable
fun HabitRow(title: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
        Checkbox(checked = checked, onCheckedChange = onToggle)
    }
}

// -------------------------------------------------------------
// APP 4: BYTEQUIZ DEV TRIVIA ENGINE
// -------------------------------------------------------------
@Composable
fun ByteQuizAppEngine() {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswered by remember { mutableStateOf(false) }

    val questions = listOf(
        QuizQuestion(
            question = "Which memory management model does Kotlin Multiplatform and Android 16 utilize for Coroutines?",
            options = listOf("Green Threads", "Structured Concurrency", "Manual Garbage Allocation", "Fork-Join Pool only"),
            correctIndex = 1,
            explanation = "Kotlin coroutines rely on Structured Concurrency to ensure async jobs do not leak or run orphaned."
        ),
        QuizQuestion(
            question = "What is the primary cryptographic algorithm used by WireGuard in Word OS VPN Shield?",
            options = listOf("ChaCha20-Poly1305", "Triple DES", "MD5 Hash", "Blowfish 64"),
            correctIndex = 0,
            explanation = "WireGuard leverages modern ChaCha20 for symmetric encryption and Poly1305 for authentication."
        ),
        QuizQuestion(
            question = "Which Jetpack library manages local SQLite persistence with type-safe compile checks in Word OS?",
            options = listOf("Realm", "Room Database", "SharedPreferences", "SQLiteHelper raw"),
            correctIndex = 1,
            explanation = "Room Database provides an abstraction layer over SQLite with full compile-time query verification."
        )
    )

    val currentQ = questions[currentQuestionIndex % questions.size]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("QUESTION ${currentQuestionIndex + 1} OF ${questions.size}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                        Text("Score: $score", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PolishGreenAccent))
                    }

                    Text(currentQ.question, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currentQ.options.forEachIndexed { index, option ->
                            val isCorrect = index == currentQ.correctIndex
                            val isSelected = selectedOptionIndex == index
                            val containerColor = when {
                                !isAnswered && isSelected -> PolishPrimaryContainer
                                isAnswered && isCorrect -> Color(0xFFC8E6C9)
                                isAnswered && isSelected && !isCorrect -> Color(0xFFFFCDD2)
                                else -> PolishBackground
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = containerColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isAnswered) {
                                        selectedOptionIndex = index
                                        isAnswered = true
                                        if (isCorrect) score += 10
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${('A' + index)}.  $option",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected || (isAnswered && isCorrect)) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (isAnswered) {
                        Text(
                            "💡 ${currentQ.explanation}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )

                        Button(
                            onClick = {
                                isAnswered = false
                                selectedOptionIndex = null
                                currentQuestionIndex = (currentQuestionIndex + 1) % questions.size
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Next Question")
                        }
                    }
                }
            }
        }
    }
}

data class QuizQuestion(val question: String, val options: List<String>, val correctIndex: Int, val explanation: String)

// -------------------------------------------------------------
// GENERIC DYNAMIC AI APP ENGINE
// -------------------------------------------------------------
@Composable
fun GenericDynamicAiAppEngine(
    app: CommunityAppEntity,
    viewModel: WordOsViewModel,
    uiState: WordOsUiState
) {
    var userPromptWithinApp by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("Welcome to ${app.title}!\n\nThis dynamic application runs on the Word OS Gemini execution framework.") }
    var counterValue by remember { mutableStateOf(10) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "AI APP SPECIFICATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary)
                    )
                    Text(app.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(app.description, style = MaterialTheme.typography.bodyMedium)

                    if (app.appPrompt.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(10.dp), color = PolishBackground, modifier = Modifier.fillMaxWidth()) {
                            Text("Prompt: \"${app.appPrompt}\"", style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        // Interactive Component: State Counter
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Active State Variable", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        Text("$counterValue Points", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { counterValue -= 1 }) { Text("-1") }
                        Button(onClick = { counterValue += 1 }) { Text("+1") }
                    }
                }
            }
        }

        // Interactive Component: Dynamic Live Notepad
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("LOCAL APP SCRATCHPAD", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PolishPrimary))
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        minLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
