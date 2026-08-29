package com.example.ui.screens.apps.docs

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
import com.example.data.local.entity.NoteDocEntity
import com.example.data.remote.firebase.CloudSyncStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WordDocsScreen(
    notes: List<NoteDocEntity>,
    syncStatus: CloudSyncStatus,
    onSaveDoc: (title: String, content: String, category: String, isPinned: Boolean, id: Long) -> Unit,
    onDeleteDoc: (NoteDocEntity) -> Unit,
    onAiPolishRequest: (prompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var selectedNote by remember { mutableStateOf<NoteDocEntity?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editContent by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("General") }
    var isPinned by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    val categories = listOf("All", "General", "System", "Ideas", "Tasks", "Code")

    val filteredNotes = remember(notes, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All") notes
        else notes.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .testTag("word_docs_screen")
    ) {
        // App Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isEditing) {
                            IconButton(
                                onClick = {
                                    isEditing = false
                                    selectedNote = null
                                }
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AccentPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(20.dp))
                            }
                        }

                        Column {
                            Text(
                                text = if (isEditing) "Edit Document" else "Word Docs",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = syncStatus.syncMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (syncStatus.isOnline) NeonGreen else TextSecondary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isEditing) {
                            // AI Polish Button
                            FilledTonalButton(
                                onClick = {
                                    onAiPolishRequest("Improve, polish and format this Word document:\nTitle: $editTitle\nContent: $editContent")
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = CyberTeal.copy(alpha = 0.15f)),
                                modifier = Modifier.testTag("ai_polish_doc_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberTeal, modifier = Modifier.size(14.dp))
                                    Text("AI Polish", color = CyberTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Save Button
                            Button(
                                onClick = {
                                    if (editTitle.isNotBlank() || editContent.isNotBlank()) {
                                        onSaveDoc(
                                            editTitle.ifBlank { "Untitled Note" },
                                            editContent,
                                            editCategory,
                                            isPinned,
                                            selectedNote?.id ?: 0L
                                        )
                                        isEditing = false
                                        selectedNote = null
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("save_doc_btn")
                            ) {
                                Text("Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            // New Note Button
                            Button(
                                onClick = {
                                    selectedNote = null
                                    editTitle = ""
                                    editContent = ""
                                    editCategory = "General"
                                    isPinned = false
                                    isEditing = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("create_new_doc_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(16.dp))
                                    Text("New Doc", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                if (!isEditing) {
                    // Category filter chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(categories) { cat ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedCategoryFilter == cat) CyberTeal.copy(alpha = 0.2f) else SurfaceCard,
                                border = if (selectedCategoryFilter == cat) CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CyberTeal)) else null,
                                modifier = Modifier.clickable { selectedCategoryFilter = cat }
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (selectedCategoryFilter == cat) CyberTeal else TextSecondary,
                                        fontWeight = if (selectedCategoryFilter == cat) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body: Edit Mode vs List Mode
        if (isEditing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    placeholder = { Text("Document Title", style = MaterialTheme.typography.titleMedium.copy(color = TextTertiary)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("doc_title_input")
                )

                // Category selector and Pin toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("General", "System", "Ideas", "Tasks").forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (editCategory == cat) AccentPurple.copy(alpha = 0.3f) else SurfaceCard,
                                modifier = Modifier.clickable { editCategory = cat }
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (editCategory == cat) AccentPurple else TextTertiary,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { isPinned = !isPinned }
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin",
                            tint = if (isPinned) AccentAmber else TextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isPinned) "Pinned" else "Pin",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isPinned) AccentAmber else TextTertiary
                            ),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                TextField(
                    value = editContent,
                    onValueChange = { editContent = it },
                    placeholder = { Text("Write your document, code or notes here...", style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("doc_content_input")
                )

                // Stats Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val wordCount = editContent.split(Regex("\\s+")).filter { it.isNotBlank() }.size
                    Text(
                        text = "$wordCount words • ${editContent.length} chars",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary)
                    )
                    Text(
                        text = "Persisted in Room & Synced via Firestore",
                        style = MaterialTheme.typography.labelSmall.copy(color = NeonGreen, fontSize = 10.sp)
                    )
                }
            }
        } else {
            if (filteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No documents found",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                        Button(
                            onClick = {
                                selectedNote = null
                                editTitle = ""
                                editContent = ""
                                editCategory = "General"
                                isPinned = false
                                isEditing = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal)
                        ) {
                            Text("Create first note", color = DeepNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        DocCardItem(
                            note = note,
                            onClick = {
                                selectedNote = note
                                editTitle = note.title
                                editContent = note.content
                                editCategory = note.category
                                isPinned = note.isPinned
                                isEditing = true
                            },
                            onDelete = { onDeleteDoc(note) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DocCardItem(
    note: NoteDocEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(note.updatedAt) {
        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(note.updatedAt))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (note.isPinned) AccentAmber.copy(alpha = 0.5f) else SurfaceCardElevated
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("doc_item_${note.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (note.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = AccentAmber,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceDark)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = note.category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = CyberTeal
                            )
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = TextTertiary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    lineHeight = 16.sp
                ),
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = TextTertiary
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = "Synced", tint = NeonGreen, modifier = Modifier.size(12.dp))
                    Text("Synced", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = NeonGreen))
                }
            }
        }
    }
}
