package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.WordOsDao
import com.example.data.local.entity.AppItemEntity
import com.example.data.local.entity.AppPermissionEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CommunityAppEntity
import com.example.data.local.entity.NoteDocEntity
import com.example.data.local.entity.SecureVaultItemEntity
import com.example.data.local.entity.SystemLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NoteDocEntity::class,
        ChatMessageEntity::class,
        AppItemEntity::class,
        SystemLogEntity::class,
        CommunityAppEntity::class,
        SecureVaultItemEntity::class,
        AppPermissionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WordOsDatabase : RoomDatabase() {

    abstract fun wordOsDao(): WordOsDao

    companion object {
        @Volatile
        private var INSTANCE: WordOsDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): WordOsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordOsDatabase::class.java,
                    "word_os_database"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.wordOsDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: WordOsDao) {
                // Pre-populate core default Word OS apps
                val defaultApps = listOf(
                    AppItemEntity(
                        id = "app_assistant",
                        name = "Word Assistant",
                        packageName = "com.wordos.assistant",
                        iconKey = "assistant",
                        category = "System",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "3.1.0",
                        description = "Intelligent multi-turn AI reasoning engine with High Thinking mode.",
                        rating = 5.0f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_playstore",
                        name = "Google Play",
                        packageName = "com.android.vending",
                        iconKey = "playstore",
                        category = "Google Services",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "39.4.2",
                        description = "Official Google Play store ecosystem with Play Protect security.",
                        rating = 4.9f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_docs",
                        name = "Word Docs",
                        packageName = "com.wordos.docs",
                        iconKey = "docs",
                        category = "Productivity",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "2.4.0",
                        description = "Word editor and smart notes with AI polish & Firestore cloud sync.",
                        rating = 4.8f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_settings",
                        name = "Settings",
                        packageName = "com.android.settings",
                        iconKey = "settings",
                        category = "System",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "16.0.1",
                        description = "Word OS system preferences, Play Services & security configuration.",
                        rating = 4.7f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_files",
                        name = "Word Files",
                        packageName = "com.wordos.files",
                        iconKey = "files",
                        category = "Tools",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "2.0.0",
                        description = "Internal file explorer, storage visualizer & cloud backup.",
                        rating = 4.8f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_terminal",
                        name = "Word Shell",
                        packageName = "com.wordos.terminal",
                        iconKey = "terminal",
                        category = "Tools",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "1.5.0",
                        description = "Android command-line environment and Play Services diagnostics.",
                        rating = 4.9f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_phone",
                        name = "Phone",
                        packageName = "com.google.android.dialer",
                        iconKey = "phone",
                        category = "System",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "120.0",
                        description = "Word OS communication, Google Contacts & Emergency SOS.",
                        rating = 4.7f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_calc",
                        name = "Calculator",
                        packageName = "com.google.android.calculator",
                        iconKey = "calc",
                        category = "Tools",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "8.6.0",
                        description = "Scientific calculator with calculation history.",
                        rating = 4.6f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_security",
                        name = "Security & VPN",
                        packageName = "com.wordos.security",
                        iconKey = "security",
                        category = "Security",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "4.2.0",
                        description = "WireGuard system VPN, Knox-grade Secure Folder & App Privacy Dashboard.",
                        rating = 5.0f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_studio",
                        name = "App Studio AI",
                        packageName = "com.wordos.studio",
                        iconKey = "studio",
                        category = "Tools",
                        isInstalled = true,
                        isSystemApp = true,
                        version = "3.5.0",
                        description = "Create and launch AI-powered native Word OS apps with Gemini.",
                        rating = 5.0f,
                        downloadSize = "Internal"
                    ),
                    AppItemEntity(
                        id = "app_photos",
                        name = "Google Photos",
                        packageName = "com.google.android.apps.photos",
                        iconKey = "photos",
                        category = "Google Services",
                        isInstalled = false,
                        isSystemApp = false,
                        version = "6.88.0",
                        description = "Cloud photo storage, AI magic eraser, and Google Play Services backup.",
                        rating = 4.7f,
                        downloadSize = "48 MB"
                    ),
                    AppItemEntity(
                        id = "app_maps",
                        name = "Google Maps",
                        packageName = "com.google.android.apps.maps",
                        iconKey = "maps",
                        category = "Google Services",
                        isInstalled = false,
                        isSystemApp = false,
                        version = "11.125.0",
                        description = "Real-time navigation, transit & explore with Google Location Services.",
                        rating = 4.8f,
                        downloadSize = "56 MB"
                    ),
                    AppItemEntity(
                        id = "app_youtube",
                        name = "YouTube",
                        packageName = "com.google.android.youtube",
                        iconKey = "youtube",
                        category = "Media",
                        isInstalled = false,
                        isSystemApp = false,
                        version = "19.20.0",
                        description = "Watch high-definition videos, shorts, and subscribe to creators.",
                        rating = 4.6f,
                        downloadSize = "62 MB"
                    ),
                    AppItemEntity(
                        id = "app_gmail",
                        name = "Gmail",
                        packageName = "com.google.android.gm",
                        iconKey = "gmail",
                        category = "Google Services",
                        isInstalled = false,
                        isSystemApp = false,
                        version = "2024.05.0",
                        description = "Secure, fast, organized Google email with spam protection.",
                        rating = 4.7f,
                        downloadSize = "35 MB"
                    )
                )
                dao.insertApps(defaultApps)

                // Seed initial Community Apps (Created by Word OS users with Gemini)
                val initialCommunityApps = listOf(
                    CommunityAppEntity(
                        id = "community_pomodoro_forge",
                        title = "FocusForge Pomodoro",
                        description = "Smart 25/5 interval productivity timer with ambient sound generators and session streak telemetry.",
                        author = "@NeonPioneer",
                        iconKey = "timer",
                        category = "Productivity",
                        accentColor = "#FF5252",
                        likesCount = 342,
                        isInstalledOnWordOs = true,
                        isUserCreated = false,
                        appPrompt = "Create a modern Pomodoro productivity app with customizable 25/5 timers, session counters, and task focus checklist."
                    ),
                    CommunityAppEntity(
                        id = "community_crypto_pulse",
                        title = "CryptoPulse Live",
                        description = "Real-time cryptocurrency ticker, simulated paper-trading portfolio, and market sentiment indicator.",
                        author = "@SatoshiWord",
                        iconKey = "wallet",
                        category = "Finance",
                        accentColor = "#00E5FF",
                        likesCount = 512,
                        isInstalledOnWordOs = true,
                        isUserCreated = false,
                        appPrompt = "A simulated crypto trading portfolio with real-time price feeds, buy/sell buttons, and profit analytics."
                    ),
                    CommunityAppEntity(
                        id = "community_habit_spark",
                        title = "HabitSpark Daily",
                        description = "Daily hydration, workout, and reading habit tracker with streak multipliers and milestone badges.",
                        author = "@HabitMaster",
                        iconKey = "habit",
                        category = "Health",
                        accentColor = "#00E676",
                        likesCount = 289,
                        isInstalledOnWordOs = true,
                        isUserCreated = false,
                        appPrompt = "A daily habit tracker with water hydration counter, workout checkboxes, and streak visualizer."
                    ),
                    CommunityAppEntity(
                        id = "community_byte_quiz",
                        title = "ByteQuiz Dev Trivia",
                        description = "Interactive computer science and Kotlin trivia game with timer, scoring, and instant explanations.",
                        author = "@KotlinGuru",
                        iconKey = "quiz",
                        category = "Games",
                        accentColor = "#8B5CF6",
                        likesCount = 410,
                        isInstalledOnWordOs = true,
                        isUserCreated = false,
                        appPrompt = "A developer trivia quiz with score counters, animated questions, and answer feedback."
                    )
                )
                dao.insertCommunityApps(initialCommunityApps)

                // Seed initial Secure Vault Item
                dao.insertVaultItem(
                    SecureVaultItemEntity(
                        title = "Word OS Master Keystore Key",
                        secretContent = "kex_2026_wos_sec_993881472_chacha20_poly1305_hardware_shield",
                        itemType = "TOKEN",
                        category = "Security"
                    )
                )
                dao.insertVaultItem(
                    SecureVaultItemEntity(
                        title = "Encrypted Personal Recovery Seed",
                        secretContent = "solar matrix quantum gravity orbit horizon cyber pulse vector apex neon galaxy",
                        itemType = "NOTE",
                        category = "Private"
                    )
                )

                // Seed App Permissions
                val initialPermissions = listOf(
                    AppPermissionEntity(packageName = "com.wordos.assistant", appName = "Word Assistant", permissionName = "MICROPHONE", isGranted = true, lastAccessedTime = "2m ago", accessCount = 14),
                    AppPermissionEntity(packageName = "com.wordos.assistant", appName = "Word Assistant", permissionName = "NOTIFICATIONS", isGranted = true, lastAccessedTime = "5m ago", accessCount = 22),
                    AppPermissionEntity(packageName = "com.wordos.assistant", appName = "Word Assistant", permissionName = "STORAGE", isGranted = true, lastAccessedTime = "1h ago", accessCount = 8),
                    AppPermissionEntity(packageName = "com.google.android.apps.maps", appName = "Google Maps", permissionName = "LOCATION", isGranted = true, lastAccessedTime = "15m ago", accessCount = 38),
                    AppPermissionEntity(packageName = "com.google.android.apps.photos", appName = "Google Photos", permissionName = "STORAGE", isGranted = true, lastAccessedTime = "40m ago", accessCount = 19),
                    AppPermissionEntity(packageName = "com.google.android.apps.photos", appName = "Google Photos", permissionName = "CAMERA", isGranted = true, lastAccessedTime = "3h ago", accessCount = 5),
                    AppPermissionEntity(packageName = "com.google.android.dialer", appName = "Phone", permissionName = "CONTACTS", isGranted = true, lastAccessedTime = "1h ago", accessCount = 12),
                    AppPermissionEntity(packageName = "com.google.android.dialer", appName = "Phone", permissionName = "MICROPHONE", isGranted = true, lastAccessedTime = "1d ago", accessCount = 4),
                    AppPermissionEntity(packageName = "com.wordos.security", appName = "Security & VPN", permissionName = "NOTIFICATIONS", isGranted = true, lastAccessedTime = "Just now", accessCount = 45),
                    AppPermissionEntity(packageName = "com.wordos.docs", appName = "Word Docs", permissionName = "STORAGE", isGranted = true, lastAccessedTime = "30m ago", accessCount = 31)
                )
                dao.insertPermissions(initialPermissions)

                // Default initial Welcome document
                dao.insertNote(
                    NoteDocEntity(
                        title = "Welcome to Word OS 16",
                        content = """# Word OS v36.2.0 "Carbon"
Welcome to your next-generation Android operating system experience!

### Key Features:
1. **Google Play Services Integration**: Maintains full compatibility with Google Play Services, Play Protect security scanner, Play Store, and Google authentication.
2. **Word Assistant (Gemini AI)**: Multi-turn reasoning agent powered by `gemini-3.1-pro-preview` (with High Thinking mode), `gemini-3.5-flash`, and `gemini-3.1-flash-lite`.
3. **Word Docs & Files**: Offline-first document editing persisted locally in Room and synced with Firebase Firestore.
4. **Android System Controls**: Complete Quick Settings shade, interactive system notifications, gesture bar, and terminal dev tools.
""".trimIndent(),
                        category = "System",
                        isPinned = true
                    )
                )

                // Initial system log
                dao.insertLog(
                    SystemLogEntity(
                        tag = "WordOS_Init",
                        message = "Word OS Kernel initialized with Android 16 Base and Google Play Services v24.26.",
                        level = "INFO"
                    )
                )
            }
        }
    }
}
