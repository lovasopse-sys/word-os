package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WordOsDao {

    // Notes & Documents
    @Query("SELECT * FROM notes_docs ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteDocEntity>>

    @Query("SELECT * FROM notes_docs WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteDocEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteDocEntity): Long

    @Update
    suspend fun updateNote(note: NoteDocEntity)

    @Delete
    suspend fun deleteNote(note: NoteDocEntity)

    // Chat History
    @Query("SELECT * FROM chat_messages WHERE conversationId = :convoId ORDER BY timestamp ASC")
    fun getMessages(convoId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE conversationId = :convoId")
    suspend fun clearMessages(convoId: String)

    // Apps Management
    @Query("SELECT * FROM installed_apps ORDER BY isSystemApp DESC, name ASC")
    fun getAllApps(): Flow<List<AppItemEntity>>

    @Query("SELECT * FROM installed_apps WHERE isInstalled = 1 ORDER BY isSystemApp DESC, name ASC")
    fun getInstalledApps(): Flow<List<AppItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppItemEntity>)

    @Update
    suspend fun updateApp(app: AppItemEntity)

    // System Logs
    @Query("SELECT * FROM system_logs ORDER BY timestamp DESC LIMIT 100")
    fun getSystemLogs(): Flow<List<SystemLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SystemLogEntity)

    // Community Apps & Dynamic App Studio
    @Query("SELECT * FROM community_apps ORDER BY createdAt DESC")
    fun getAllCommunityApps(): Flow<List<CommunityAppEntity>>

    @Query("SELECT * FROM community_apps WHERE isInstalledOnWordOs = 1 ORDER BY createdAt DESC")
    fun getInstalledCommunityApps(): Flow<List<CommunityAppEntity>>

    @Query("SELECT * FROM community_apps WHERE id = :id")
    suspend fun getCommunityAppById(id: String): CommunityAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityApp(app: CommunityAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityApps(apps: List<CommunityAppEntity>)

    @Update
    suspend fun updateCommunityApp(app: CommunityAppEntity)

    @Delete
    suspend fun deleteCommunityApp(app: CommunityAppEntity)

    // Secure Vault Items
    @Query("SELECT * FROM secure_vault_items ORDER BY updatedAt DESC")
    fun getAllVaultItems(): Flow<List<SecureVaultItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: SecureVaultItemEntity): Long

    @Delete
    suspend fun deleteVaultItem(item: SecureVaultItemEntity)

    // App Permissions
    @Query("SELECT * FROM app_permissions ORDER BY appName ASC, permissionName ASC")
    fun getAllAppPermissions(): Flow<List<AppPermissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPermissions(permissions: List<AppPermissionEntity>)

    @Update
    suspend fun updatePermission(permission: AppPermissionEntity)

    @Query("UPDATE app_permissions SET isGranted = :isGranted WHERE packageName = :packageName AND permissionName = :permissionName")
    suspend fun setPermission(packageName: String, permissionName: String, isGranted: Boolean)

    @Query("UPDATE app_permissions SET isGranted = 0 WHERE permissionName = :permissionName")
    suspend fun revokeAllOfPermission(permissionName: String)
}
