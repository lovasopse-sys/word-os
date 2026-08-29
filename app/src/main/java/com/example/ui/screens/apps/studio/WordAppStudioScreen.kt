package com.example.ui.screens.apps.studio

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.data.local.entity.CommunityAppEntity
import com.example.ui.SystemAppId
import com.example.ui.WordOsUiState
import com.example.ui.WordOsViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordAppStudioScreen(
    viewModel: WordOsViewModel,
    uiState: WordOsUiState,
    onBackToHome: () -> Unit,
    onLaunchCommunityApp: (CommunityAppEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Community Store", "AI App Forge (Gemini)", "My Apps")

    val communityApps by viewModel.allCommunityApps.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Word App Studio",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PolishPrimaryContainer
                            ) {
                                Text(
                                    "Word OS Exclusive",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PolishPrimary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            "Build with Gemini & Launch Exclusively on Word OS",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PolishSurfaceCard)
            )
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("word_app_studio_screen")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PolishBackground)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PolishSurfaceCard,
                contentColor = PolishPrimary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> CommunityStoreTab(
                    communityApps = communityApps,
                    onLaunch = onLaunchCommunityApp,
                    onToggleInstall = { viewModel.toggleCommunityAppInstall(it) },
                    onLike = { viewModel.likeCommunityApp(it) },
                    onOpenForge = { selectedTab = 1 }
                )
                1 -> AiAppForgeTab(
                    uiState = uiState,
                    onCreateApp = { prompt, cat, color, author ->
                        viewModel.createAppWithGemini(prompt, cat, color, author)
                    },
                    onLaunchCreated = {
                        if (uiState.activeRunningCommunityApp != null) {
                            onLaunchCommunityApp(uiState.activeRunningCommunityApp)
                        }
                    }
                )
                2 -> MyAppsTab(
                    myApps = communityApps.filter { it.isUserCreated },
                    onLaunch = onLaunchCommunityApp,
                    onDelete = { viewModel.deleteCommunityApp(it) },
                    onOpenForge = { selectedTab = 1 }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 1: COMMUNITY APP STORE
// -------------------------------------------------------------
@Composable
fun CommunityStoreTab(
    communityApps: List<CommunityAppEntity>,
    onLaunch: (CommunityAppEntity) -> Unit,
    onToggleInstall: (CommunityAppEntity) -> Unit,
    onLike: (CommunityAppEntity) -> Unit,
    onOpenForge: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Productivity", "Tools", "Health", "Finance", "Games", "AI Utilities")

    val filteredApps = remember(communityApps, searchQuery, selectedCategory) {
        communityApps.filter { app ->
            (selectedCategory == "All" || app.category.equals(selectedCategory, ignoreCase = true)) &&
            (searchQuery.isBlank() || app.title.contains(searchQuery, ignoreCase = true) || app.description.contains(searchQuery, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Creation Banner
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "CREATE WITH GEMINI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Text(
                            "Build your dream app in seconds and share with Word OS users",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Button(
                        onClick = onOpenForge,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("App Forge")
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Word OS Community Apps...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
            }
        }

        items(filteredApps) { app ->
            CommunityAppCard(
                app = app,
                onLaunch = { onLaunch(app) },
                onToggleInstall = { onToggleInstall(app) },
                onLike = { onLike(app) }
            )
        }
    }
}

@Composable
fun CommunityAppCard(
    app: CommunityAppEntity,
    onLaunch: () -> Unit,
    onToggleInstall: () -> Unit,
    onLike: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(PolishPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (app.iconKey) {
                                "timer" -> Icons.Default.Timer
                                "wallet" -> Icons.Default.AccountBalanceWallet
                                "habit" -> Icons.Default.FitnessCenter
                                "quiz" -> Icons.Default.Quiz
                                "chart" -> Icons.Default.BarChart
                                "code" -> Icons.Default.Code
                                else -> Icons.Default.Apps
                            },
                            contentDescription = null,
                            tint = PolishPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(app.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            if (app.isUserCreated) {
                                Surface(shape = RoundedCornerShape(4.dp), color = PolishSecondaryContainer) {
                                    Text("You", style = MaterialTheme.typography.labelSmall.copy(color = PolishPrimary, fontSize = 9.sp), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                }
                            }
                        }
                        Text(
                            "${app.category} • by ${app.author}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onLike) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color(0xFFE91E63), modifier = Modifier.size(18.dp))
                            Text("${app.likesCount}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp))
                        }
                    }
                }
            }

            Text(
                app.description,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLaunch,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Launch App")
                }

                OutlinedButton(
                    onClick = onToggleInstall,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (app.isInstalledOnWordOs) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (app.isInstalledOnWordOs) "In Launcher" else "Add to Launcher", fontSize = 12.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: AI APP FORGE (GEMINI APP CREATOR)
// -------------------------------------------------------------
@Composable
fun AiAppForgeTab(
    uiState: WordOsUiState,
    onCreateApp: (String, String, String, String) -> Unit,
    onLaunchCreated: () -> Unit
) {
    var promptInput by remember { mutableStateOf("") }
    var authorInput by remember { mutableStateOf("@MyWordAlias") }
    var selectedCategory by remember { mutableStateOf("Productivity") }
    val categories = listOf("Productivity", "Tools", "Health", "Finance", "Games", "AI Utilities")

    val quickPrompts = listOf(
        "Focus Pomodoro Timer with interval alarms",
        "Crypto & Stock Paper Trading Simulator",
        "Daily Habit, Water & Workout Streak Tracker",
        "Developer Kotlin & Computer Science Trivia Quiz",
        "Dinner Bill & Tip Calculator with custom currency",
        "AI Mindset & Idea Brainstorm Generator"
    )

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
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "WORD OS AI APP FORGE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PolishPrimary, modifier = Modifier.size(16.dp))
                            Text(uiState.selectedAiModel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    Text(
                        "Describe any app idea. Gemini will generate the native logic, interactive UI state, and launch it directly into Word OS.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text("e.g. A daily water intake and workout counter with progress badges...") },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_forge_prompt_input")
                    )

                    // Quick Prompt Chips
                    Text("Quick Idea Inspirations:", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickPrompts) { quick ->
                            SuggestionChip(
                                onClick = { promptInput = quick },
                                label = { Text(quick, fontSize = 11.sp) }
                            )
                        }
                    }

                    // Category Selector
                    Text("Category:", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    // Author Handle
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        label = { Text("Author Handle") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Generate Button
                    Button(
                        onClick = {
                            if (promptInput.isNotBlank()) {
                                onCreateApp(promptInput, selectedCategory, "#6750A4", authorInput)
                            }
                        },
                        enabled = !uiState.isGeneratingAppWithGemini && promptInput.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_app_button")
                    ) {
                        if (uiState.isGeneratingAppWithGemini) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini is Crafting Your App...")
                        } else {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate & Launch on Word OS")
                        }
                    }
                }
            }
        }

        // Live Generated App Preview Card
        if (uiState.activeRunningCommunityApp != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PolishSecondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PolishGreenAccent)
                            Text("App Built Successfully!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Text(
                            uiState.activeRunningCommunityApp.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(uiState.activeRunningCommunityApp.description, style = MaterialTheme.typography.bodyMedium)

                        Button(
                            onClick = onLaunchCreated,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PolishPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open ${uiState.activeRunningCommunityApp.title}")
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: MY CREATED APPS
// -------------------------------------------------------------
@Composable
fun MyAppsTab(
    myApps: List<CommunityAppEntity>,
    onLaunch: (CommunityAppEntity) -> Unit,
    onDelete: (CommunityAppEntity) -> Unit,
    onOpenForge: () -> Unit
) {
    if (myApps.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PolishPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Code, contentDescription = null, tint = PolishPrimary, modifier = Modifier.size(36.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("No Created Apps Yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(
                "Use the AI App Forge to build custom applications with Gemini and launch them on Word OS.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onOpenForge, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open App Forge")
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(myApps) { app ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            IconButton(onClick = { onDelete(app) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
                            }
                        }
                        Text(app.description, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { onLaunch(app) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Launch App")
                        }
                    }
                }
            }
        }
    }
}
