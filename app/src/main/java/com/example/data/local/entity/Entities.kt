package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes_docs")
data class NoteDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val isPinned: Boolean = false,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String = "default_session",
    val role: String, // "user", "model", "system"
    val content: String,
    val thinkingContent: String? = null,
    val modelUsed: String = "gemini-3.5-flash",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "installed_apps")
data class AppItemEntity(
    @PrimaryKey val id: String, // package or slug
    val name: String,
    val packageName: String,
    val iconKey: String, // e.g. "assistant", "playstore", "docs", "settings", "files", "terminal", "phone", "calculator", "browser"
    val category: String, // "System", "Productivity", "Google Services", "Tools", "Media"
    val isInstalled: Boolean = true,
    val isSystemApp: Boolean = false,
    val version: String = "1.0.0",
    val description: String = "",
    val rating: Float = 4.8f,
    val downloadSize: String = "15 MB",
    val playServicesIntegrated: Boolean = true
)

@Entity(tableName = "system_logs")
data class SystemLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tag: String,
    val message: String,
    val level: String = "INFO",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_apps")
data class CommunityAppEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val author: String = "@WordDev",
    val iconKey: String = "studio", // "timer", "chart", "habit", "quiz", "wallet", "fitness", "weather", "music", "code", "star"
    val category: String = "Tools", // "Productivity", "Tools", "Health", "Finance", "Games", "AI Utilities"
    val accentColor: String = "#6750A4",
    val likesCount: Int = 128,
    val isInstalledOnWordOs: Boolean = true,
    val isUserCreated: Boolean = false,
    val appPrompt: String = "",
    val appConfigJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "secure_vault_items")
data class SecureVaultItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val secretContent: String,
    val itemType: String = "NOTE", // "NOTE", "CREDENTIAL", "TOKEN", "FILE_METADATA"
    val category: String = "Private",
    val encryptionStandard: String = "AES-256-GCM Hardware-Backed",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_permissions")
data class AppPermissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val permissionName: String, // "CAMERA", "MICROPHONE", "LOCATION", "NOTIFICATIONS", "CONTACTS", "STORAGE"
    val isGranted: Boolean = true,
    val lastAccessedTime: String = "Never",
    val accessCount: Int = 0
)

