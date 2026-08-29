package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.SystemAppId
import com.example.ui.WordOsViewModel
import com.example.ui.screens.AppDrawerSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LauncherCustomizerSheet
import com.example.ui.screens.apps.assistant.WordAssistantScreen
import com.example.ui.screens.apps.calc.WordCalcScreen
import com.example.ui.screens.apps.docs.WordDocsScreen
import com.example.ui.screens.apps.files.WordFilesScreen
import com.example.ui.screens.apps.phone.WordPhoneScreen
import com.example.ui.screens.apps.playstore.PlayStoreScreen
import com.example.ui.screens.apps.security.WordSecurityCenterScreen
import com.example.ui.screens.apps.settings.SystemSettingsScreen
import com.example.ui.screens.apps.studio.CommunityAppRunnerScreen
import com.example.ui.screens.apps.studio.WordAppStudioScreen
import com.example.ui.screens.apps.terminal.WordTerminalScreen
import com.example.ui.system.GestureNavBar
import com.example.ui.system.QuickSettingsPanel
import com.example.ui.system.RecentAppsOverview
import com.example.ui.system.SystemNotificationShade
import com.example.ui.system.SystemStatusBar
import com.example.ui.theme.PolishBackground
import com.example.ui.theme.WordOsTheme

class MainActivity : ComponentActivity() {

    private val viewModel: WordOsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WordOsTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val authState by viewModel.authState.collectAsStateWithLifecycle()
                val syncState by viewModel.syncState.collectAsStateWithLifecycle()
                val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
                val allApps by viewModel.allApps.collectAsStateWithLifecycle()
                val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
                val notifications by viewModel.notifications.collectAsStateWithLifecycle()
                val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

                // Intercept Android hardware Back button
                BackHandler(
                    enabled = uiState.currentApp != SystemAppId.HOME ||
                              uiState.isAppDrawerOpen ||
                              uiState.isQuickSettingsOpen ||
                              uiState.isNotificationCenterOpen ||
                              uiState.isRecentAppsOpen ||
                              uiState.isLauncherCustomizerOpen
                ) {
                    when {
                        uiState.isLauncherCustomizerOpen -> viewModel.toggleLauncherCustomizer(false)
                        uiState.isQuickSettingsOpen -> viewModel.toggleQuickSettings(false)
                        uiState.isNotificationCenterOpen -> viewModel.toggleNotifications(false)
                        uiState.isRecentAppsOpen -> viewModel.toggleRecentApps(false)
                        uiState.isAppDrawerOpen -> viewModel.toggleAppDrawer(false)
                        uiState.currentApp != SystemAppId.HOME -> viewModel.goHome()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PolishBackground)
                        .testTag("word_os_root_container")
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // 1. Android / Word OS Status Bar
                        SystemStatusBar(
                            uiState = uiState,
                            unreadNotificationsCount = notifications.size,
                            onStatusClick = { viewModel.toggleQuickSettings() },
                            onNotificationClick = { viewModel.toggleNotifications() }
                        )

                        // 2. Active Screen Area
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = uiState.currentApp,
                                transitionSpec = {
                                    fadeIn() togetherWith fadeOut()
                                },
                                label = "AppSwitchAnimation"
                            ) { activeApp ->
                                when (activeApp) {
                                    SystemAppId.HOME -> {
                                        HomeScreen(
                                            uiState = uiState,
                                            installedApps = installedApps,
                                            onOpenApp = { viewModel.openApp(it) },
                                            onOpenAppDrawer = { viewModel.toggleAppDrawer(true) },
                                            onQuickAiQuery = { prompt ->
                                                viewModel.openApp(SystemAppId.ASSISTANT)
                                                viewModel.sendChatMessage(prompt)
                                            },
                                            onOpenLauncherCustomizer = { viewModel.toggleLauncherCustomizer(true) }
                                        )
                                    }
                                    SystemAppId.SECURITY -> {
                                        WordSecurityCenterScreen(
                                            viewModel = viewModel,
                                            uiState = uiState,
                                            onBackToHome = { viewModel.goHome() }
                                        )
                                    }
                                    SystemAppId.APP_STUDIO -> {
                                        WordAppStudioScreen(
                                            viewModel = viewModel,
                                            uiState = uiState,
                                            onBackToHome = { viewModel.goHome() },
                                            onLaunchCommunityApp = { app -> viewModel.runCommunityApp(app) }
                                        )
                                    }
                                    SystemAppId.COMMUNITY_APP_RUNNER -> {
                                        if (uiState.activeRunningCommunityApp != null) {
                                            CommunityAppRunnerScreen(
                                                app = uiState.activeRunningCommunityApp!!,
                                                viewModel = viewModel,
                                                uiState = uiState,
                                                onBack = { viewModel.goHome() }
                                            )
                                        } else {
                                            HomeScreen(
                                                uiState = uiState,
                                                installedApps = installedApps,
                                                onOpenApp = { viewModel.openApp(it) },
                                                onOpenAppDrawer = { viewModel.toggleAppDrawer(true) },
                                                onQuickAiQuery = { prompt ->
                                                    viewModel.openApp(SystemAppId.ASSISTANT)
                                                    viewModel.sendChatMessage(prompt)
                                                },
                                                onOpenLauncherCustomizer = { viewModel.toggleLauncherCustomizer(true) }
                                            )
                                        }
                                    }
                                    SystemAppId.ASSISTANT -> {
                                        WordAssistantScreen(
                                            uiState = uiState,
                                            messages = chatMessages,
                                            onSendMessage = { viewModel.sendChatMessage(it) },
                                            onSetModel = { viewModel.setAiModel(it) },
                                            onToggleHighThinking = { viewModel.toggleHighThinking(it) },
                                            onSetRole = { viewModel.setSystemRole(it) },
                                            onClearChat = { viewModel.clearChat() }
                                        )
                                    }
                                    SystemAppId.PLAY_STORE -> {
                                        PlayStoreScreen(
                                            uiState = uiState,
                                            allApps = allApps,
                                            onToggleInstall = { viewModel.toggleAppInstallation(it) },
                                            onOpenApp = { viewModel.openApp(it) },
                                            onRunPlayProtectScan = { viewModel.runPlayProtectScan() }
                                        )
                                    }
                                    SystemAppId.DOCS -> {
                                        WordDocsScreen(
                                            notes = allNotes,
                                            syncStatus = syncState,
                                            onSaveDoc = { title, content, category, isPinned, id ->
                                                viewModel.saveDoc(title, content, category, isPinned, id)
                                            },
                                            onDeleteDoc = { viewModel.deleteDoc(it) },
                                            onAiPolishRequest = { prompt ->
                                                viewModel.openApp(SystemAppId.ASSISTANT)
                                                viewModel.sendChatMessage(prompt)
                                            }
                                        )
                                    }
                                    SystemAppId.SETTINGS -> {
                                        SystemSettingsScreen(
                                            uiState = uiState,
                                            authState = authState,
                                            syncState = syncState,
                                            onSignInGoogle = { viewModel.signInGoogle() },
                                            onSignOutGoogle = { viewModel.signOutGoogle() },
                                            onToggleWifi = { viewModel.toggleWifi() },
                                            onToggleBluetooth = { viewModel.toggleBluetooth() },
                                            onToggleMobileData = { viewModel.toggleMobileData() },
                                            onClearRam = { viewModel.clearAllRecentApps() }
                                        )
                                    }
                                    SystemAppId.FILES -> {
                                        WordFilesScreen()
                                    }
                                    SystemAppId.TERMINAL -> {
                                        WordTerminalScreen(
                                            onSendGeminiPrompt = { prompt ->
                                                viewModel.openApp(SystemAppId.ASSISTANT)
                                                viewModel.sendChatMessage(prompt)
                                            }
                                        )
                                    }
                                    SystemAppId.PHONE -> {
                                        WordPhoneScreen()
                                    }
                                    SystemAppId.CALCULATOR -> {
                                        WordCalcScreen()
                                    }
                                }
                            }
                        }

                        // 3. Gesture Pill Navigation Bar
                        GestureNavBar(
                            isAppOpen = uiState.currentApp != SystemAppId.HOME,
                            onBack = {
                                if (uiState.currentApp != SystemAppId.HOME) {
                                    viewModel.goHome()
                                }
                            },
                            onHome = { viewModel.goHome() },
                            onRecents = { viewModel.toggleRecentApps() },
                            onAssistantLongPress = { viewModel.openApp(SystemAppId.ASSISTANT) }
                        )
                    }

                    // Overlays
                    if (uiState.isAppDrawerOpen) {
                        AppDrawerSheet(
                            allApps = allApps,
                            onOpenApp = { viewModel.openApp(it) },
                            onDismiss = { viewModel.toggleAppDrawer(false) }
                        )
                    }

                    if (uiState.isQuickSettingsOpen) {
                        QuickSettingsPanel(
                            uiState = uiState,
                            onClose = { viewModel.toggleQuickSettings(false) },
                            onToggleWifi = { viewModel.toggleWifi() },
                            onToggleBluetooth = { viewModel.toggleBluetooth() },
                            onToggleMobileData = { viewModel.toggleMobileData() },
                            onToggleFlashlight = { viewModel.toggleFlashlight() },
                            onToggleAirplaneMode = { viewModel.toggleAirplaneMode() },
                            onToggleDnd = { viewModel.toggleDnd() },
                            onBrightnessChange = { viewModel.setBrightness(it) },
                            onVolumeChange = { viewModel.setVolume(it) },
                            onOpenSettings = {
                                viewModel.toggleQuickSettings(false)
                                viewModel.openApp(SystemAppId.SETTINGS)
                            }
                        )
                    }

                    if (uiState.isNotificationCenterOpen) {
                        SystemNotificationShade(
                            notifications = notifications,
                            uiState = uiState,
                            onClose = { viewModel.toggleNotifications(false) },
                            onDismissNotification = { viewModel.dismissNotification(it) },
                            onClearAll = { viewModel.clearAllNotifications() },
                            onSummarizeWithAi = { viewModel.summarizeNotificationsWithGemini() },
                            onExecuteAiPrompt = { prompt ->
                                viewModel.toggleNotifications(false)
                                viewModel.openApp(SystemAppId.ASSISTANT)
                                viewModel.sendChatMessage(prompt)
                            }
                        )
                    }

                    if (uiState.isRecentAppsOpen) {
                        RecentAppsOverview(
                            uiState = uiState,
                            onSelectApp = { viewModel.openApp(it) },
                            onCloseApp = { viewModel.closeRunningApp(it) },
                            onClearAll = { viewModel.clearAllRecentApps() },
                            onDismiss = { viewModel.toggleRecentApps(false) }
                        )
                    }

                    if (uiState.isLauncherCustomizerOpen) {
                        LauncherCustomizerSheet(
                            viewModel = viewModel,
                            uiState = uiState,
                            onDismiss = { viewModel.toggleLauncherCustomizer(false) }
                        )
                    }
                }
            }
        }
    }
}
