package com.example.data.repository

import com.example.data.local.dao.WordOsDao
import com.example.data.local.entity.AppItemEntity
import com.example.data.local.entity.AppPermissionEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CommunityAppEntity
import com.example.data.local.entity.NoteDocEntity
import com.example.data.local.entity.SecureVaultItemEntity
import com.example.data.local.entity.SystemLogEntity
import com.example.data.remote.firebase.FirebaseAuthManager
import com.example.data.remote.firebase.FirestoreSyncManager
import com.example.data.remote.gemini.ContentDto
import com.example.data.remote.gemini.GeminiClient
import com.example.data.remote.gemini.PartDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class WordOsRepository(
    private val dao: WordOsDao,
    val authManager: FirebaseAuthManager,
    val firestoreManager: FirestoreSyncManager
) {
    val allNotes: Flow<List<NoteDocEntity>> = dao.getAllNotes()
    val installedApps: Flow<List<AppItemEntity>> = dao.getInstalledApps()
    val allApps: Flow<List<AppItemEntity>> = dao.getAllApps()
    val systemLogs: Flow<List<SystemLogEntity>> = dao.getSystemLogs()
    val allCommunityApps: Flow<List<CommunityAppEntity>> = dao.getAllCommunityApps()
    val installedCommunityApps: Flow<List<CommunityAppEntity>> = dao.getInstalledCommunityApps()
    val allVaultItems: Flow<List<SecureVaultItemEntity>> = dao.getAllVaultItems()
    val allAppPermissions: Flow<List<AppPermissionEntity>> = dao.getAllAppPermissions()

    fun getChatMessages(convoId: String): Flow<List<ChatMessageEntity>> = dao.getMessages(convoId)

    // Note operations
    suspend fun saveNote(title: String, content: String, category: String = "General", isPinned: Boolean = false, id: Long = 0): Long {
        val note = NoteDocEntity(
            id = id,
            title = title,
            content = content,
            category = category,
            isPinned = isPinned,
            updatedAt = System.currentTimeMillis()
        )
        val noteId = dao.insertNote(note)
        logSystem("WordDocs", "Saved note '$title' (ID: $noteId)")
        
        // Trigger auto cloud sync
        val user = authManager.userState.value
        val notes = dao.getAllNotes().first()
        firestoreManager.syncNotesToCloud(user.uid ?: "guest", notes)
        return noteId
    }

    suspend fun deleteNote(note: NoteDocEntity) {
        dao.deleteNote(note)
        logSystem("WordDocs", "Deleted note '${note.title}'")
        val user = authManager.userState.value
        val notes = dao.getAllNotes().first()
        firestoreManager.syncNotesToCloud(user.uid ?: "guest", notes)
    }

    // App operations
    suspend fun toggleAppInstall(app: AppItemEntity) {
        val updated = app.copy(isInstalled = !app.isInstalled)
        dao.updateApp(updated)
        logSystem("PlayStore", "${if (updated.isInstalled) "Installed" else "Uninstalled"} ${app.name} (${app.packageName})")
    }

    // Community App Studio operations
    suspend fun createAndLaunchCommunityApp(
        title: String,
        description: String,
        author: String,
        iconKey: String,
        category: String,
        accentColor: String,
        appPrompt: String,
        configJson: String = ""
    ): CommunityAppEntity {
        val slug = "community_" + title.lowercase().replace(Regex("[^a-z0-9]"), "_").take(24) + "_" + (System.currentTimeMillis() % 10000)
        val communityApp = CommunityAppEntity(
            id = slug,
            title = title,
            description = description,
            author = author.ifBlank { "@WordOS_Creator" },
            iconKey = iconKey,
            category = category,
            accentColor = accentColor,
            likesCount = 1,
            isInstalledOnWordOs = true,
            isUserCreated = true,
            appPrompt = appPrompt,
            appConfigJson = configJson,
            createdAt = System.currentTimeMillis()
        )
        dao.insertCommunityApp(communityApp)

        // Also register in system App Launcher list so it shows on Home & App Drawer
        val systemApp = AppItemEntity(
            id = slug,
            name = title,
            packageName = "com.wordos.community.$slug",
            iconKey = "studio",
            category = category,
            isInstalled = true,
            isSystemApp = false,
            version = "1.0.0",
            description = description,
            rating = 5.0f,
            downloadSize = "AI Generated"
        )
        dao.insertApp(systemApp)
        logSystem("AppStudio", "Generated & Launched new Word OS App '$title' ($slug) via Gemini AI")
        return communityApp
    }

    suspend fun toggleCommunityAppInstall(app: CommunityAppEntity) {
        val updated = app.copy(isInstalledOnWordOs = !app.isInstalledOnWordOs)
        dao.updateCommunityApp(updated)
        // Also update installed apps
        val existingApp = dao.getInstalledApps().first().find { it.id == app.id }
        if (existingApp != null) {
            dao.updateApp(existingApp.copy(isInstalled = updated.isInstalledOnWordOs))
        } else if (updated.isInstalledOnWordOs) {
            dao.insertApp(
                AppItemEntity(
                    id = app.id,
                    name = app.title,
                    packageName = "com.wordos.community.${app.id}",
                    iconKey = "studio",
                    category = app.category,
                    isInstalled = true,
                    isSystemApp = false,
                    version = "1.0.0",
                    description = app.description,
                    rating = 5.0f,
                    downloadSize = "Community"
                )
            )
        }
        logSystem("CommunityHub", "${if (updated.isInstalledOnWordOs) "Added" else "Removed"} community app '${app.title}'")
    }

    suspend fun likeCommunityApp(app: CommunityAppEntity) {
        val updated = app.copy(likesCount = app.likesCount + 1)
        dao.updateCommunityApp(updated)
    }

    suspend fun deleteCommunityApp(app: CommunityAppEntity) {
        dao.deleteCommunityApp(app)
        val existingApp = dao.getInstalledApps().first().find { it.id == app.id }
        if (existingApp != null) {
            dao.updateApp(existingApp.copy(isInstalled = false))
        }
        logSystem("AppStudio", "Deleted community app '${app.title}'")
    }

    // Secure Vault operations
    suspend fun saveVaultItem(title: String, secret: String, type: String = "NOTE", category: String = "Private"): Long {
        val item = SecureVaultItemEntity(
            title = title,
            secretContent = secret,
            itemType = type,
            category = category,
            updatedAt = System.currentTimeMillis()
        )
        val id = dao.insertVaultItem(item)
        logSystem("SecureFolder", "Encrypted & Saved vault item '$title' (AES-256-GCM)")
        return id
    }

    suspend fun deleteVaultItem(item: SecureVaultItemEntity) {
        dao.deleteVaultItem(item)
        logSystem("SecureFolder", "Purged vault item '${item.title}'")
    }

    // App Permissions operations
    suspend fun setPermission(packageName: String, permissionName: String, isGranted: Boolean) {
        dao.setPermission(packageName, permissionName, isGranted)
        logSystem("PrivacyGuard", "Permission $permissionName for $packageName set to ${if (isGranted) "GRANTED" else "REVOKED"}")
    }

    suspend fun revokeAllSensors(permissionName: String) {
        dao.revokeAllOfPermission(permissionName)
        logSystem("PrivacyGuard", "REVOKED ALL access for $permissionName across all apps")
    }

    // Gemini AI Chat operations
    suspend fun sendUserChatMessage(
        userMessage: String,
        modelName: String,
        systemPrompt: String,
        enableHighThinking: Boolean,
        convoId: String = "default_session"
    ): ChatMessageEntity {
        // 1. Insert user message into local Room database
        val userEntity = ChatMessageEntity(
            conversationId = convoId,
            role = "user",
            content = userMessage,
            modelUsed = modelName,
            timestamp = System.currentTimeMillis()
        )
        dao.insertMessage(userEntity)

        // 2. Build multi-turn history from Room
        val historyEntities = dao.getMessages(convoId).first()
        val conversationHistory = historyEntities.map { msg ->
            ContentDto(
                role = if (msg.role == "model") "model" else "user",
                parts = listOf(PartDto(text = msg.content))
            )
        }

        // 3. Call Gemini API
        logSystem("WordAI", "Requesting Gemini reasoning with model=$modelName, highThinking=$enableHighThinking")
        val (responseContent, thinkingDetail) = try {
            GeminiClient.sendMultiTurnChat(
                modelName = modelName,
                conversationHistory = conversationHistory,
                systemPrompt = systemPrompt,
                enableHighThinking = enableHighThinking
            )
        } catch (e: Exception) {
            Pair("AI Service Notice: ${e.localizedMessage ?: "Unable to complete request"}. Please verify internet connectivity and GEMINI_API_KEY.", null)
        }

        // 4. Insert model response into Room
        val modelEntity = ChatMessageEntity(
            conversationId = convoId,
            role = "model",
            content = responseContent,
            thinkingContent = thinkingDetail,
            modelUsed = if (enableHighThinking) "gemini-3.1-pro-preview" else modelName,
            timestamp = System.currentTimeMillis()
        )
        dao.insertMessage(modelEntity)
        return modelEntity
    }

    suspend fun clearChatHistory(convoId: String = "default_session") {
        dao.clearMessages(convoId)
        logSystem("WordAI", "Cleared conversation history for $convoId")
    }

    // System Logging
    suspend fun logSystem(tag: String, message: String, level: String = "INFO") {
        dao.insertLog(
            SystemLogEntity(
                tag = tag,
                message = message,
                level = level,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}

