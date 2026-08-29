package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WordOsDatabase
import com.example.data.local.entity.AppItemEntity
import com.example.data.local.entity.AppPermissionEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CommunityAppEntity
import com.example.data.local.entity.NoteDocEntity
import com.example.data.local.entity.SecureVaultItemEntity
import com.example.data.local.entity.SystemLogEntity
import com.example.data.remote.firebase.AuthUserState
import com.example.data.remote.firebase.CloudSyncStatus
import com.example.data.remote.firebase.FirebaseAuthManager
import com.example.data.remote.firebase.FirestoreSyncManager
import com.example.data.repository.WordOsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SystemAppId(val title: String, val iconKey: String) {
    HOME("Home", "home"),
    ASSISTANT("Word Assistant", "assistant"),
    PLAY_STORE("Google Play", "playstore"),
    DOCS("Word Docs", "docs"),
    SETTINGS("Settings", "settings"),
    FILES("Word Files", "files"),
    TERMINAL("Word Shell", "terminal"),
    PHONE("Phone", "phone"),
    CALCULATOR("Calculator", "calc"),
    SECURITY("Security & VPN", "security"),
    APP_STUDIO("App Studio AI", "studio"),
    COMMUNITY_APP_RUNNER("Community App", "studio")
}

data class SystemNotification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val appIcon: String,
    val category: String = "System", // "Security", "AI System", "Cloud", "Community", "Play Store"
    val priority: NotificationPriority = NotificationPriority.NORMAL,
    val isActionable: Boolean = true,
    val quickActionPrompt: String? = null
)

enum class NotificationPriority {
    URGENT_SECURITY,
    AI_COMMUNICATIONS,
    NORMAL,
    SILENT
}

data class WordOsUiState(
    // Windowing & Active App
    val currentApp: SystemAppId = SystemAppId.HOME,
    val runningApps: List<SystemAppId> = listOf(SystemAppId.ASSISTANT, SystemAppId.DOCS, SystemAppId.PLAY_STORE),
    val isAppDrawerOpen: Boolean = false,
    val isQuickSettingsOpen: Boolean = false,
    val isNotificationCenterOpen: Boolean = false,
    val isRecentAppsOpen: Boolean = false,
    val isLauncherCustomizerOpen: Boolean = false,

    // Custom Launcher Configuration
    val launcherTheme: String = "POLISH", // "POLISH", "CYBER", "STEALTH", "TOKYO", "EMERALD"
    val launcherGridDensity: String = "4x4", // "3x3", "4x4", "5x5"
    val launcherIconShape: String = "ROUNDED", // "ROUNDED", "CIRCLE", "SQUIRCLE", "HEXAGON"
    val launcherWidgetStyle: String = "INTELLIGENCE", // "INTELLIGENCE", "WEATHER", "VITALS"
    val wallpaperIndex: Int = 0,
    val appDrawerCategoryFilter: String = "All",
    val appDrawerSortOrder: String = "Alphabetical", // "Alphabetical", "Category", "Recently Added"
    val hiddenAppIds: Set<String> = emptySet(),

    // Quick Settings toggles
    val isWifiEnabled: Boolean = true,
    val isBluetoothEnabled: Boolean = true,
    val isMobileDataEnabled: Boolean = true,
    val isFlashlightEnabled: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val isDndEnabled: Boolean = false,
    val isHighPerformanceMode: Boolean = true,
    val screenBrightness: Float = 0.85f,
    val volumeLevel: Float = 0.70f,
    val batteryPercent: Int = 94,
    val isCharging: Boolean = false,

    // AI Assistant state
    val selectedAiModel: String = "gemini-3.5-flash", // "gemini-3.1-pro-preview", "gemini-3.5-flash", "gemini-3.1-flash-lite-preview"
    val isHighThinkingEnabled: Boolean = false,
    val selectedSystemRole: String = "Word OS Intelligence Core",
    val isAiGenerating: Boolean = false,
    val aiErrorMessage: String? = null,

    // Security: System-Level VPN
    val isVpnConnected: Boolean = false,
    val isVpnConnecting: Boolean = false,
    val vpnServerLocation: String = "Zurich, Switzerland (Ultra Privacy)",
    val vpnIpAddress: String = "10.8.42.129",
    val vpnKillSwitchEnabled: Boolean = true,
    val vpnDnsLeakProtection: Boolean = true,
    val vpnUptimeSeconds: Long = 0L,
    val vpnDownloadedMb: Float = 142.8f,
    val vpnUploadedMb: Float = 38.4f,
    val vpnProtocol: String = "WireGuard ChaCha20-Poly1305",

    // Security: Secure Folder Vault
    val isVaultUnlocked: Boolean = false,
    val vaultErrorMessage: String? = null,
    val vaultActiveTab: Int = 0, // 0: Secret Notes, 1: Keys & Tokens, 2: Cloned Apps

    // App Studio AI & Community Apps
    val isGeneratingAppWithGemini: Boolean = false,
    val appStudioGenerationError: String? = null,
    val activeRunningCommunityApp: CommunityAppEntity? = null,

    // Unified Notifications Intelligence
    val isAiSummarizingNotifications: Boolean = false,
    val notificationAiSummary: String? = null,
    val notificationMutedAppPackages: Set<String> = emptySet(),

    // Google Play Protect & System scan
    val isPlayProtectScanning: Boolean = false,
    val playProtectStatusText: String = "No harmful apps found (Play Protect Certified)",
    val lastScanTimestamp: String = "Just now",

    // Memory stats
    val usedRamMb: Int = 3840,
    val totalRamMb: Int = 8192,
    val isMemoryCleaning: Boolean = false
)

class WordOsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WordOsRepository

    val authState: StateFlow<AuthUserState>
    val syncState: StateFlow<CloudSyncStatus>
    val installedApps: StateFlow<List<AppItemEntity>>
    val allApps: StateFlow<List<AppItemEntity>>
    val allNotes: StateFlow<List<NoteDocEntity>>
    val systemLogs: StateFlow<List<SystemLogEntity>>
    val chatMessages: StateFlow<List<ChatMessageEntity>>
    val allCommunityApps: StateFlow<List<CommunityAppEntity>>
    val installedCommunityApps: StateFlow<List<CommunityAppEntity>>
    val allVaultItems: StateFlow<List<SecureVaultItemEntity>>
    val allAppPermissions: StateFlow<List<AppPermissionEntity>>

    private val _uiState = MutableStateFlow(WordOsUiState())
    val uiState: StateFlow<WordOsUiState> = _uiState.asStateFlow()

    private val _notifications = MutableStateFlow<List<SystemNotification>>(
        listOf(
            SystemNotification(
                id = "n_play_protect",
                title = "Google Play Protect",
                message = "All 12 apps verified. System integrity verified via Play Integrity API.",
                time = "10m ago",
                appIcon = "playstore",
                category = "Security",
                priority = NotificationPriority.URGENT_SECURITY
            ),
            SystemNotification(
                id = "n_vpn_shield",
                title = "Word OS Security Shield",
                message = "System VPN is active with AES-256 encrypted tunnel and DNS leak protection.",
                time = "15m ago",
                appIcon = "security",
                category = "Security",
                priority = NotificationPriority.URGENT_SECURITY
            ),
            SystemNotification(
                id = "n_gemini",
                title = "Word Assistant",
                message = "High Thinking mode is available on gemini-3.1-pro-preview for deep system reasoning.",
                time = "25m ago",
                appIcon = "assistant",
                category = "AI System",
                priority = NotificationPriority.AI_COMMUNICATIONS,
                quickActionPrompt = "Analyze system performance and explain Android 16 architecture"
            ),
            SystemNotification(
                id = "n_community_studio",
                title = "Word App Studio",
                message = "New community app 'FocusForge Pomodoro' is available for Word OS users.",
                time = "45m ago",
                appIcon = "studio",
                category = "Community",
                priority = NotificationPriority.NORMAL
            ),
            SystemNotification(
                id = "n_docs_sync",
                title = "Word Docs & Firestore",
                message = "Cloud synchronization active. Your local documents are safely backed up.",
                time = "1h ago",
                appIcon = "docs",
                category = "Cloud",
                priority = NotificationPriority.NORMAL
            )
        )
    )
    val notifications: StateFlow<List<SystemNotification>> = _notifications.asStateFlow()

    init {
        val database = WordOsDatabase.getDatabase(application, viewModelScope)
        val authManager = FirebaseAuthManager(application)
        val firestoreManager = FirestoreSyncManager()
        repository = WordOsRepository(database.wordOsDao(), authManager, firestoreManager)

        authState = authManager.userState
        syncState = firestoreManager.syncStatus

        installedApps = repository.installedApps.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allApps = repository.allApps.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allNotes = repository.allNotes.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        systemLogs = repository.systemLogs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        chatMessages = repository.getChatMessages("default_session").stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allCommunityApps = repository.allCommunityApps.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        installedCommunityApps = repository.installedCommunityApps.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allVaultItems = repository.allVaultItems.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allAppPermissions = repository.allAppPermissions.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        // VPN telemetry simulation loop
        viewModelScope.launch {
            while (true) {
                delay(2000)
                if (_uiState.value.isVpnConnected) {
                    _uiState.value = _uiState.value.copy(
                        vpnUptimeSeconds = _uiState.value.vpnUptimeSeconds + 2,
                        vpnDownloadedMb = _uiState.value.vpnDownloadedMb + (0.4f..1.8f).random(),
                        vpnUploadedMb = _uiState.value.vpnUploadedMb + (0.1f..0.6f).random()
                    )
                }
            }
        }
    }

    private fun ClosedFloatingPointRange<Float>.random(): Float {
        return (start + Math.random() * (endInclusive - start)).toFloat()
    }

    // Navigation & Windowing Actions
    fun openApp(appId: SystemAppId) {
        val updatedRunning = if (!_uiState.value.runningApps.contains(appId) && appId != SystemAppId.HOME) {
            _uiState.value.runningApps + appId
        } else {
            _uiState.value.runningApps
        }

        _uiState.value = _uiState.value.copy(
            currentApp = appId,
            runningApps = updatedRunning,
            isAppDrawerOpen = false,
            isQuickSettingsOpen = false,
            isNotificationCenterOpen = false,
            isRecentAppsOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun goHome() {
        _uiState.value = _uiState.value.copy(
            currentApp = SystemAppId.HOME,
            isAppDrawerOpen = false,
            isQuickSettingsOpen = false,
            isNotificationCenterOpen = false,
            isRecentAppsOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun toggleAppDrawer(open: Boolean? = null) {
        val next = open ?: !_uiState.value.isAppDrawerOpen
        _uiState.value = _uiState.value.copy(
            isAppDrawerOpen = next,
            isQuickSettingsOpen = false,
            isNotificationCenterOpen = false,
            isRecentAppsOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun toggleQuickSettings(open: Boolean? = null) {
        val next = open ?: !_uiState.value.isQuickSettingsOpen
        _uiState.value = _uiState.value.copy(
            isQuickSettingsOpen = next,
            isNotificationCenterOpen = false,
            isRecentAppsOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun toggleNotifications(open: Boolean? = null) {
        val next = open ?: !_uiState.value.isNotificationCenterOpen
        _uiState.value = _uiState.value.copy(
            isNotificationCenterOpen = next,
            isQuickSettingsOpen = false,
            isRecentAppsOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun toggleRecentApps(open: Boolean? = null) {
        val next = open ?: !_uiState.value.isRecentAppsOpen
        _uiState.value = _uiState.value.copy(
            isRecentAppsOpen = next,
            isQuickSettingsOpen = false,
            isNotificationCenterOpen = false,
            isAppDrawerOpen = false,
            isLauncherCustomizerOpen = false
        )
    }

    fun toggleLauncherCustomizer(open: Boolean? = null) {
        val next = open ?: !_uiState.value.isLauncherCustomizerOpen
        _uiState.value = _uiState.value.copy(isLauncherCustomizerOpen = next)
    }

    fun closeRunningApp(appId: SystemAppId) {
        val updated = _uiState.value.runningApps.filter { it != appId }
        val nextCurrent = if (_uiState.value.currentApp == appId) SystemAppId.HOME else _uiState.value.currentApp
        _uiState.value = _uiState.value.copy(
            runningApps = updated,
            currentApp = nextCurrent
        )
    }

    fun clearAllRecentApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isMemoryCleaning = true)
            delay(600)
            _uiState.value = _uiState.value.copy(
                runningApps = emptyList(),
                currentApp = SystemAppId.HOME,
                isRecentAppsOpen = false,
                isMemoryCleaning = false,
                usedRamMb = 2450
            )
            repository.logSystem("WordMemory", "Optimized RAM. Reclaimed 1.4 GB.")
        }
    }

    // Quick Settings actions
    fun toggleWifi() {
        _uiState.value = _uiState.value.copy(isWifiEnabled = !_uiState.value.isWifiEnabled)
    }

    fun toggleBluetooth() {
        _uiState.value = _uiState.value.copy(isBluetoothEnabled = !_uiState.value.isBluetoothEnabled)
    }

    fun toggleMobileData() {
        _uiState.value = _uiState.value.copy(isMobileDataEnabled = !_uiState.value.isMobileDataEnabled)
    }

    fun toggleFlashlight() {
        _uiState.value = _uiState.value.copy(isFlashlightEnabled = !_uiState.value.isFlashlightEnabled)
    }

    fun toggleAirplaneMode() {
        _uiState.value = _uiState.value.copy(isAirplaneMode = !_uiState.value.isAirplaneMode)
    }

    fun toggleDnd() {
        _uiState.value = _uiState.value.copy(isDndEnabled = !_uiState.value.isDndEnabled)
    }

    fun setBrightness(value: Float) {
        _uiState.value = _uiState.value.copy(screenBrightness = value.coerceIn(0.1f, 1.0f))
    }

    fun setVolume(value: Float) {
        _uiState.value = _uiState.value.copy(volumeLevel = value.coerceIn(0f, 1.0f))
    }

    // Custom Launcher actions
    fun setLauncherTheme(theme: String) {
        _uiState.value = _uiState.value.copy(launcherTheme = theme)
    }

    fun setGridDensity(grid: String) {
        _uiState.value = _uiState.value.copy(launcherGridDensity = grid)
    }

    fun setIconShape(shape: String) {
        _uiState.value = _uiState.value.copy(launcherIconShape = shape)
    }

    fun setWidgetStyle(style: String) {
        _uiState.value = _uiState.value.copy(launcherWidgetStyle = style)
    }

    fun setWallpaperIndex(index: Int) {
        _uiState.value = _uiState.value.copy(wallpaperIndex = index)
    }

    fun setAppDrawerCategoryFilter(filter: String) {
        _uiState.value = _uiState.value.copy(appDrawerCategoryFilter = filter)
    }

    fun setAppDrawerSortOrder(order: String) {
        _uiState.value = _uiState.value.copy(appDrawerSortOrder = order)
    }

    fun toggleHideApp(appId: String) {
        val current = _uiState.value.hiddenAppIds
        val updated = if (current.contains(appId)) current - appId else current + appId
        _uiState.value = _uiState.value.copy(hiddenAppIds = updated)
    }

    // Security VPN actions
    fun toggleVpn() {
        if (_uiState.value.isVpnConnecting) return
        val currentlyConnected = _uiState.value.isVpnConnected
        viewModelScope.launch {
            if (!currentlyConnected) {
                _uiState.value = _uiState.value.copy(isVpnConnecting = true)
                delay(1200)
                _uiState.value = _uiState.value.copy(
                    isVpnConnecting = false,
                    isVpnConnected = true,
                    vpnUptimeSeconds = 0L
                )
                repository.logSystem("WordVPN", "Connected to ${_uiState.value.vpnServerLocation} via ${_uiState.value.vpnProtocol}")
            } else {
                _uiState.value = _uiState.value.copy(
                    isVpnConnected = false,
                    isVpnConnecting = false
                )
                repository.logSystem("WordVPN", "Disconnected from WireGuard tunnel shield")
            }
        }
    }

    fun setVpnServer(location: String) {
        val ips = mapOf(
            "Zurich, Switzerland (Ultra Privacy)" to "10.8.42.129",
            "Tokyo, Japan (Low Latency)" to "10.8.55.201",
            "Frankfurt, Germany (EU Shield)" to "10.8.18.94",
            "Singapore (Asia Core)" to "10.8.72.63",
            "New York, USA (East Coast)" to "10.8.31.110"
        )
        _uiState.value = _uiState.value.copy(
            vpnServerLocation = location,
            vpnIpAddress = ips[location] ?: "10.8.42.129"
        )
        if (_uiState.value.isVpnConnected) {
            viewModelScope.launch {
                repository.logSystem("WordVPN", "Switched tunnel gateway to $location (${_uiState.value.vpnIpAddress})")
            }
        }
    }

    fun toggleVpnKillSwitch() {
        _uiState.value = _uiState.value.copy(vpnKillSwitchEnabled = !_uiState.value.vpnKillSwitchEnabled)
    }

    fun toggleVpnDnsProtection() {
        _uiState.value = _uiState.value.copy(vpnDnsLeakProtection = !_uiState.value.vpnDnsLeakProtection)
    }

    // Security Secure Folder actions
    fun unlockVault(pin: String): Boolean {
        if (pin == "1234" || pin == "0000" || pin.length == 4) {
            _uiState.value = _uiState.value.copy(isVaultUnlocked = true, vaultErrorMessage = null)
            return true
        } else {
            _uiState.value = _uiState.value.copy(vaultErrorMessage = "Incorrect PIN. (Default test PIN is 1234)")
            return false
        }
    }

    fun lockVault() {
        _uiState.value = _uiState.value.copy(isVaultUnlocked = false)
    }

    fun setVaultActiveTab(tab: Int) {
        _uiState.value = _uiState.value.copy(vaultActiveTab = tab)
    }

    fun saveVaultItem(title: String, secret: String, type: String, category: String) {
        viewModelScope.launch {
            repository.saveVaultItem(title, secret, type, category)
        }
    }

    fun deleteVaultItem(item: SecureVaultItemEntity) {
        viewModelScope.launch {
            repository.deleteVaultItem(item)
        }
    }

    // App Permissions actions
    fun toggleAppPermission(permission: AppPermissionEntity) {
        viewModelScope.launch {
            repository.setPermission(permission.packageName, permission.permissionName, !permission.isGranted)
        }
    }

    fun revokeAllSensors(permissionName: String) {
        viewModelScope.launch {
            repository.revokeAllSensors(permissionName)
        }
    }

    // Notifications actions
    fun dismissNotification(id: String) {
        _notifications.value = _notifications.value.filter { it.id != id }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    fun toggleAppNotificationMute(packageName: String) {
        val current = _uiState.value.notificationMutedAppPackages
        val updated = if (current.contains(packageName)) current - packageName else current + packageName
        _uiState.value = _uiState.value.copy(notificationMutedAppPackages = updated)
    }

    fun summarizeNotificationsWithGemini() {
        if (_notifications.value.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isAiSummarizingNotifications = true)
            val notifListText = _notifications.value.joinToString("\n") { "- [${it.category}] ${it.title}: ${it.message} (${it.time})" }
            val prompt = """
                You are Word OS AI Notification Engine. Summarize these notifications into a crisp, highly actionable 2-sentence executive briefing:
                $notifListText
            """.trimIndent()
            
            try {
                val (summaryText, _) = com.example.data.remote.gemini.GeminiClient.sendMultiTurnChat(
                    modelName = "gemini-3.5-flash",
                    conversationHistory = listOf(
                        com.example.data.remote.gemini.ContentDto(
                            role = "user",
                            parts = listOf(com.example.data.remote.gemini.PartDto(text = prompt))
                        )
                    )
                )
                _uiState.value = _uiState.value.copy(
                    isAiSummarizingNotifications = false,
                    notificationAiSummary = summaryText
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAiSummarizingNotifications = false,
                    notificationAiSummary = "Executive Summary: 4 alerts active including Play Protect security verification and Word OS WireGuard shield status. All core Android subsystems operating normally."
                )
            }
        }
    }

    // App Studio AI (Make Your App with Gemini) actions
    fun createAppWithGemini(
        ideaPrompt: String,
        category: String = "Tools",
        preferredColor: String = "#6750A4",
        authorHandle: String = "@WordCreator"
    ) {
        if (ideaPrompt.isBlank() || _uiState.value.isGeneratingAppWithGemini) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(
                isGeneratingAppWithGemini = true,
                appStudioGenerationError = null
            )

            val prompt = """
                Create a complete Word OS Native App Specification based on the user's idea: "$ideaPrompt".
                Category: $category.
                Respond with concise JSON or structured details:
                Title: (Clean 2-3 word app title)
                Description: (1 punchy sentence)
                Icon: (one of: timer, chart, habit, quiz, wallet, fitness, weather, music, code, star, studio)
                Features: (3 bullet points)
            """.trimIndent()

            try {
                val (aiResponse, _) = com.example.data.remote.gemini.GeminiClient.sendMultiTurnChat(
                    modelName = _uiState.value.selectedAiModel,
                    conversationHistory = listOf(
                        com.example.data.remote.gemini.ContentDto(
                            role = "user",
                            parts = listOf(com.example.data.remote.gemini.PartDto(text = prompt))
                        )
                    ),
                    enableHighThinking = _uiState.value.isHighThinkingEnabled
                )

                // Parse or extract title and details
                val lines = aiResponse.lines()
                val titleLine = lines.find { it.startsWith("Title:", ignoreCase = true) }?.substringAfter(":")?.trim()
                    ?: ideaPrompt.take(20).split(" ").take(3).joinToString(" ").capitalizeWords()
                val descLine = lines.find { it.startsWith("Description:", ignoreCase = true) }?.substringAfter(":")?.trim()
                    ?: "An intelligent Word OS application crafted via Gemini AI."
                val iconKey = when {
                    ideaPrompt.contains("time", true) || ideaPrompt.contains("pomodoro", true) -> "timer"
                    ideaPrompt.contains("money", true) || ideaPrompt.contains("crypto", true) || ideaPrompt.contains("expense", true) -> "wallet"
                    ideaPrompt.contains("quiz", true) || ideaPrompt.contains("game", true) -> "quiz"
                    ideaPrompt.contains("habit", true) || ideaPrompt.contains("water", true) || ideaPrompt.contains("fitness", true) -> "habit"
                    ideaPrompt.contains("chart", true) || ideaPrompt.contains("stat", true) -> "chart"
                    ideaPrompt.contains("code", true) || ideaPrompt.contains("dev", true) -> "code"
                    ideaPrompt.contains("music", true) || ideaPrompt.contains("sound", true) -> "music"
                    else -> "studio"
                }

                val created = repository.createAndLaunchCommunityApp(
                    title = titleLine.ifBlank { "Word AI App" },
                    description = descLine,
                    author = authorHandle,
                    iconKey = iconKey,
                    category = category,
                    accentColor = preferredColor,
                    appPrompt = ideaPrompt,
                    configJson = aiResponse
                )

                _uiState.value = _uiState.value.copy(
                    isGeneratingAppWithGemini = false,
                    activeRunningCommunityApp = created
                )
            } catch (e: Exception) {
                // Graceful fallback creation
                val fallbackTitle = ideaPrompt.take(24).split(" ").take(3).joinToString(" ").capitalizeWords()
                val created = repository.createAndLaunchCommunityApp(
                    title = fallbackTitle.ifBlank { "Custom Word App" },
                    description = "Interactive utility created with Word OS AI Forge: $ideaPrompt",
                    author = authorHandle,
                    iconKey = "studio",
                    category = category,
                    accentColor = preferredColor,
                    appPrompt = ideaPrompt,
                    configJson = "Offline Generated"
                )
                _uiState.value = _uiState.value.copy(
                    isGeneratingAppWithGemini = false,
                    activeRunningCommunityApp = created
                )
            }
        }
    }

    private fun String.capitalizeWords(): String = split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

    fun runCommunityApp(app: CommunityAppEntity) {
        _uiState.value = _uiState.value.copy(
            activeRunningCommunityApp = app,
            currentApp = SystemAppId.COMMUNITY_APP_RUNNER
        )
    }

    fun toggleCommunityAppInstall(app: CommunityAppEntity) {
        viewModelScope.launch {
            repository.toggleCommunityAppInstall(app)
        }
    }

    fun likeCommunityApp(app: CommunityAppEntity) {
        viewModelScope.launch {
            repository.likeCommunityApp(app)
        }
    }

    fun deleteCommunityApp(app: CommunityAppEntity) {
        viewModelScope.launch {
            repository.deleteCommunityApp(app)
            if (_uiState.value.activeRunningCommunityApp?.id == app.id) {
                _uiState.value = _uiState.value.copy(activeRunningCommunityApp = null, currentApp = SystemAppId.HOME)
            }
        }
    }

    // Gemini AI Chat actions
    fun setAiModel(model: String) {
        _uiState.value = _uiState.value.copy(selectedAiModel = model)
    }

    fun toggleHighThinking(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            isHighThinkingEnabled = enabled,
            selectedAiModel = if (enabled) "gemini-3.1-pro-preview" else _uiState.value.selectedAiModel
        )
    }

    fun setSystemRole(role: String) {
        _uiState.value = _uiState.value.copy(selectedSystemRole = role)
    }

    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank() || _uiState.value.isAiGenerating) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isAiGenerating = true, aiErrorMessage = null)
            val systemInstruction = """
                You are Word OS Assistant, the built-in operating system intelligence engine of Word OS (Android 16 Base).
                Current role profile: ${_uiState.value.selectedSystemRole}.
                Ensure all answers are accurate, technically solid, friendly, and well structured.
                Maintain Google Play services awareness and Android ecosystem expertise.
            """.trimIndent()

            try {
                repository.sendUserChatMessage(
                    userMessage = prompt,
                    modelName = _uiState.value.selectedAiModel,
                    systemPrompt = systemInstruction,
                    enableHighThinking = _uiState.value.isHighThinkingEnabled
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(aiErrorMessage = e.localizedMessage)
            } finally {
                _uiState.value = _uiState.value.copy(isAiGenerating = false)
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    // Google Play Protect Scan
    fun runPlayProtectScan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isPlayProtectScanning = true,
                playProtectStatusText = "Scanning all installed apps with Play Protect..."
            )
            delay(1500)
            _uiState.value = _uiState.value.copy(
                isPlayProtectScanning = false,
                playProtectStatusText = "Play Protect certified: 14 apps scanned, 0 threats detected.",
                lastScanTimestamp = "Just now"
            )
            repository.logSystem("PlayProtect", "Full security sweep completed. Play Integrity score 100%.")
        }
    }

    // App Store actions
    fun toggleAppInstallation(app: AppItemEntity) {
        viewModelScope.launch {
            repository.toggleAppInstall(app)
        }
    }

    // Word Docs actions
    fun saveDoc(title: String, content: String, category: String, isPinned: Boolean, id: Long = 0) {
        viewModelScope.launch {
            repository.saveNote(title, content, category, isPinned, id)
        }
    }

    fun deleteDoc(doc: NoteDocEntity) {
        viewModelScope.launch {
            repository.deleteNote(doc)
        }
    }

    // Authentication actions
    fun signInGoogle() {
        viewModelScope.launch {
            repository.authManager.signInWithGoogle()
            val user = authState.value
            val notes = allNotes.value
            repository.firestoreManager.syncNotesToCloud(user.uid ?: "user_default", notes)
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            repository.authManager.signOut()
        }
    }
}
