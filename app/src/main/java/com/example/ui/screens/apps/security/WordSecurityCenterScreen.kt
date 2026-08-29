package com.example.ui.screens.apps.security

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AppPermissionEntity
import com.example.data.local.entity.SecureVaultItemEntity
import com.example.ui.SystemAppId
import com.example.ui.WordOsUiState
import com.example.ui.WordOsViewModel
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordSecurityCenterScreen(
    viewModel: WordOsViewModel,
    uiState: WordOsUiState,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Word VPN Shield", "Privacy & Permissions", "Secure Folder Vault")

    val permissions by viewModel.allAppPermissions.collectAsState()
    val vaultItems by viewModel.allVaultItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Word OS Security Center",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Google Play Protect & Hardware Shield Certified",
                            style = MaterialTheme.typography.labelSmall.copy(color = PolishGreenAccent)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier.testTag("security_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.runPlayProtectScan() }) {
                        Icon(Icons.Default.SecurityUpdateGood, contentDescription = "Scan", tint = PolishPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PolishSurfaceCard
                )
            )
        },
        modifier = modifier
            .fillMaxSize()
            .testTag("word_security_center_screen")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PolishBackground)
        ) {
            // Tab Selector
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
                0 -> VpnShieldTab(viewModel = viewModel, uiState = uiState)
                1 -> PrivacyPermissionsTab(
                    permissions = permissions,
                    onToggle = { viewModel.toggleAppPermission(it) },
                    onRevokeAll = { viewModel.revokeAllSensors(it) }
                )
                2 -> SecureFolderVaultTab(
                    uiState = uiState,
                    vaultItems = vaultItems,
                    onUnlock = { viewModel.unlockVault(it) },
                    onLock = { viewModel.lockVault() },
                    onSaveItem = { title, secret, type, cat -> viewModel.saveVaultItem(title, secret, type, cat) },
                    onDeleteItem = { viewModel.deleteVaultItem(it) }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 1: SYSTEM-LEVEL VPN SHIELD
// -------------------------------------------------------------
@Composable
fun VpnShieldTab(
    viewModel: WordOsViewModel,
    uiState: WordOsUiState
) {
    var showServerDialog by remember { mutableStateOf(false) }
    val servers = listOf(
        "Zurich, Switzerland (Ultra Privacy)",
        "Tokyo, Japan (Low Latency)",
        "Frankfurt, Germany (EU Shield)",
        "Singapore (Asia Core)",
        "New York, USA (East Coast)"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero VPN Shield Status Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.isVpnConnected) PolishPrimaryContainer else PolishSurfaceCard
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(
                                if (uiState.isVpnConnected) PolishGreenAccent.copy(alpha = 0.2f)
                                else PolishPrimary.copy(alpha = 0.12f)
                            )
                            .clickable { viewModel.toggleVpn() }
                            .testTag("vpn_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (uiState.isVpnConnected) Icons.Default.VpnKey else Icons.Default.VpnLock,
                            contentDescription = "VPN",
                            tint = if (uiState.isVpnConnected) PolishGreenAccent else PolishPrimary,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (uiState.isVpnConnecting) "ESTABLISHING SECURE TUNNEL..."
                            else if (uiState.isVpnConnected) "VPN SHIELD ACTIVE"
                            else "VPN SHIELD DISCONNECTED",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = if (uiState.isVpnConnected) PolishGreenAccent else TextPrimary
                            )
                        )
                        Text(
                            text = if (uiState.isVpnConnected) "All Word OS & Android system traffic encrypted (AES-256 / ChaCha20)"
                            else "Tap the shield above to encrypt your device network traffic",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    // Connect / Disconnect button
                    Button(
                        onClick = { viewModel.toggleVpn() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.isVpnConnected) MaterialTheme.colorScheme.error else PolishPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isVpnConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connecting...")
                        } else {
                            Icon(
                                if (uiState.isVpnConnected) Icons.Default.PowerSettingsNew else Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (uiState.isVpnConnected) "Disconnect Shield" else "Connect Word VPN")
                        }
                    }
                }
            }
        }

        // Live Telemetry & Server Node
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "TUNNEL TELEMETRY & GATEWAY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = PolishPrimary,
                            letterSpacing = 1.2.sp
                        )
                    )

                    // Gateway location selector
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PolishBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showServerDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = PolishPrimary)
                                Column {
                                    Text("Gateway Node", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                    Text(uiState.vpnServerLocation, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
                        }
                    }

                    // Metrics Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            title = "Encrypted IP",
                            value = if (uiState.isVpnConnected) uiState.vpnIpAddress else "Protected",
                            icon = Icons.Default.Dns,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Protocol",
                            value = "WireGuard",
                            icon = Icons.Default.Lock,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            title = "Downloaded",
                            value = String.format(Locale.getDefault(), "%.1f MB", uiState.vpnDownloadedMb),
                            icon = Icons.Default.ArrowDownward,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Uploaded",
                            value = String.format(Locale.getDefault(), "%.1f MB", uiState.vpnUploadedMb),
                            icon = Icons.Default.ArrowUpward,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Advanced System Security Options
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "SYSTEM SECURITY CONTROLS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = PolishPrimary,
                            letterSpacing = 1.2.sp
                        )
                    )

                    SecurityToggleRow(
                        title = "Always-On Kill Switch",
                        subtitle = "Block all internet traffic if VPN connection drops unexpectedly",
                        checked = uiState.vpnKillSwitchEnabled,
                        onCheckedChange = { viewModel.toggleVpnKillSwitch() }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    SecurityToggleRow(
                        title = "Encrypted DNS Leak Shield",
                        subtitle = "Route all DNS queries through Word OS Cloudflare DoH resolvers",
                        checked = uiState.vpnDnsLeakProtection,
                        onCheckedChange = { viewModel.toggleVpnDnsProtection() }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    SecurityToggleRow(
                        title = "Google Play Services Bypass",
                        subtitle = "Allow Google Play Services split tunneling for optimal background sync",
                        checked = true,
                        onCheckedChange = {}
                    )
                }
            }
        }
    }

    if (showServerDialog) {
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Select VPN Server Node") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    servers.forEach { server ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.vpnServerLocation == server) PolishPrimaryContainer else PolishSurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setVpnServer(server)
                                    showServerDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    server,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (uiState.vpnServerLocation == server) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                                if (uiState.vpnServerLocation == server) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = PolishPrimary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showServerDialog = false }) { Text("Close") }
            }
        )
    }
}

// -------------------------------------------------------------
// TAB 2: GRANULAR PRIVACY & PERMISSIONS DASHBOARD
// -------------------------------------------------------------
@Composable
fun PrivacyPermissionsTab(
    permissions: List<AppPermissionEntity>,
    onToggle: (AppPermissionEntity) -> Unit,
    onRevokeAll: (String) -> Unit
) {
    var selectedSensorFilter by remember { mutableStateOf("ALL") }

    val cameraCount = permissions.count { it.permissionName == "CAMERA" && it.isGranted }
    val micCount = permissions.count { it.permissionName == "MICROPHONE" && it.isGranted }
    val locCount = permissions.count { it.permissionName == "LOCATION" && it.isGranted }
    val notifCount = permissions.count { it.permissionName == "NOTIFICATIONS" && it.isGranted }

    val filteredPermissions = remember(permissions, selectedSensorFilter) {
        if (selectedSensorFilter == "ALL") permissions
        else permissions.filter { it.permissionName == selectedSensorFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Privacy Sensor Overview Tiles
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "SENSOR ACCESS (LAST 24 HOURS)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Text(
                            "Privacy Shield Active",
                            style = MaterialTheme.typography.labelSmall.copy(color = PolishGreenAccent, fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SensorTile(
                            name = "Camera",
                            count = "$cameraCount apps",
                            icon = Icons.Default.CameraAlt,
                            isSelected = selectedSensorFilter == "CAMERA",
                            onClick = { selectedSensorFilter = if (selectedSensorFilter == "CAMERA") "ALL" else "CAMERA" },
                            modifier = Modifier.weight(1f)
                        )
                        SensorTile(
                            name = "Microphone",
                            count = "$micCount apps",
                            icon = Icons.Default.Mic,
                            isSelected = selectedSensorFilter == "MICROPHONE",
                            onClick = { selectedSensorFilter = if (selectedSensorFilter == "MICROPHONE") "ALL" else "MICROPHONE" },
                            modifier = Modifier.weight(1f)
                        )
                        SensorTile(
                            name = "Location",
                            count = "$locCount apps",
                            icon = Icons.Default.LocationOn,
                            isSelected = selectedSensorFilter == "LOCATION",
                            onClick = { selectedSensorFilter = if (selectedSensorFilter == "LOCATION") "ALL" else "LOCATION" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Granular App Permission Table
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "INSTALLED APP PERMISSIONS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.2.sp
                    )
                )
                if (selectedSensorFilter != "ALL") {
                    TextButton(onClick = { onRevokeAll(selectedSensorFilter) }) {
                        Text("Revoke All $selectedSensorFilter", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        items(filteredPermissions) { perm ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PolishSecondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (perm.permissionName) {
                                    "CAMERA" -> Icons.Default.CameraAlt
                                    "MICROPHONE" -> Icons.Default.Mic
                                    "LOCATION" -> Icons.Default.LocationOn
                                    "NOTIFICATIONS" -> Icons.Default.Notifications
                                    "CONTACTS" -> Icons.Default.Contacts
                                    else -> Icons.Default.FolderShared
                                },
                                contentDescription = null,
                                tint = PolishPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(perm.appName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "${perm.permissionName} • Last accessed: ${perm.lastAccessedTime}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                        }
                    }

                    Switch(
                        checked = perm.isGranted,
                        onCheckedChange = { onToggle(perm) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PolishPrimary
                        )
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: KNOX-GRADE SECURE FOLDER VAULT
// -------------------------------------------------------------
@Composable
fun SecureFolderVaultTab(
    uiState: WordOsUiState,
    vaultItems: List<SecureVaultItemEntity>,
    onUnlock: (String) -> Boolean,
    onLock: () -> Unit,
    onSaveItem: (String, String, String, String) -> Unit,
    onDeleteItem: (SecureVaultItemEntity) -> Unit
) {
    var pinText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    if (!uiState.isVaultUnlocked) {
        // Locked PIN Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PolishPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Vault Locked", tint = PolishPrimary, modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Word OS Secure Folder",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                "Hardware Keystore Encrypted Container (AES-256-GCM)",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = pinText,
                onValueChange = { if (it.length <= 6) pinText = it },
                label = { Text("Enter Vault PIN (Default: 1234)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_pin_input")
            )

            if (uiState.vaultErrorMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    uiState.vaultErrorMessage,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onUnlock(pinText) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_unlock_button")
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unlock Secure Vault")
            }
        }
    } else {
        // Unlocked Vault Container
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "ENCRYPTED VAULT STORAGE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PolishPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Text(
                            "Protected by Word OS Hardware TEE",
                            style = MaterialTheme.typography.labelSmall.copy(color = PolishGreenAccent)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Item", fontSize = 12.sp)
                        }

                        IconButton(onClick = onLock) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock Vault", tint = PolishPrimary)
                        }
                    }
                }
            }

            items(vaultItems) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PolishSurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = if (item.itemType == "TOKEN") Icons.Default.Key else Icons.Default.Notes,
                                    contentDescription = null,
                                    tint = PolishPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }

                            IconButton(onClick = { onDeleteItem(item) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PolishBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                item.secretContent,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    color = TextPrimary
                                ),
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Text(
                            "Encrypted with ${item.encryptionStandard}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newSecret by remember { mutableStateOf("") }
        var newType by remember { mutableStateOf("NOTE") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Encrypted Vault Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title / Identifier") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newSecret,
                        onValueChange = { newSecret = it },
                        label = { Text("Secret Content (Key, Note, Seed)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank() && newSecret.isNotBlank()) {
                            onSaveItem(newTitle, newSecret, newType, "Private")
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Save & Encrypt")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// -------------------------------------------------------------
// Helper UI Components
// -------------------------------------------------------------
@Composable
fun MetricBox(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PolishBackground,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = PolishPrimary, modifier = Modifier.size(16.dp))
                Text(title, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
            }
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun SecurityToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PolishPrimary)
        )
    }
}

@Composable
fun SensorTile(name: String, count: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) PolishPrimaryContainer else PolishBackground,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = name, tint = if (isSelected) PolishPrimary else TextSecondary, modifier = Modifier.size(20.dp))
            Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
            Text(count, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 9.sp))
        }
    }
}
