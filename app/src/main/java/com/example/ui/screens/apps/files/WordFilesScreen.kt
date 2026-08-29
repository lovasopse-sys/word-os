package com.example.ui.screens.apps.files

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class VirtualFile(
    val name: String,
    val path: String,
    val size: String,
    val isDirectory: Boolean,
    val modifiedDate: String,
    val iconType: String
)

@Composable
fun WordFilesScreen(
    modifier: Modifier = Modifier
) {
    var currentPath by remember { mutableStateOf("/sdcard") }
    var selectedCategory by remember { mutableStateOf("All") }

    val mockFiles = remember {
        listOf(
            VirtualFile("Documents", "/sdcard/Documents", "4 items", true, "Today", "folder"),
            VirtualFile("Download", "/sdcard/Download", "12 items", true, "Yesterday", "folder"),
            VirtualFile("Android", "/sdcard/Android", "18 items", true, "Aug 2026", "folder"),
            VirtualFile("DCIM", "/sdcard/DCIM", "84 items", true, "Today", "folder"),
            VirtualFile("word_os_kernel_config.json", "/sdcard/word_os_kernel_config.json", "24 KB", false, "Aug 28", "code"),
            VirtualFile("play_integrity_token.jwt", "/sdcard/play_integrity_token.jwt", "4.2 KB", false, "Aug 28", "key"),
            VirtualFile("gemini_system_manifest.xml", "/sdcard/gemini_system_manifest.xml", "12.8 KB", false, "Aug 27", "code"),
            VirtualFile("system_wallpaper_carbon.webp", "/sdcard/system_wallpaper_carbon.webp", "1.8 MB", false, "Aug 25", "image")
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNavy)
            .testTag("word_files_screen")
    ) {
        // App Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentAmber.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                }

                Column {
                    Text(
                        text = "Word Files",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = currentPath,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }

        // Storage Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Internal Shared Storage", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                    Text("95.6 GB free", style = MaterialTheme.typography.labelSmall.copy(color = CyberTeal))
                }
                LinearProgressIndicator(
                    progress = { 0.25f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = CyberTeal,
                    trackColor = SurfaceDark
                )
                Text("32.4 GB / 128 GB used", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
            }
        }

        // Files List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mockFiles) { file ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (file.isDirectory) AccentAmber.copy(alpha = 0.2f) else CyberTeal.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (file.isDirectory) Icons.Default.Folder else Icons.Default.InsertDriveFile,
                                contentDescription = null,
                                tint = if (file.isDirectory) AccentAmber else CyberTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = file.name, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold), maxLines = 1)
                            Text(text = "${file.size} • ${file.modifiedDate}", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
                        }

                        IconButton(onClick = {}, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextTertiary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
