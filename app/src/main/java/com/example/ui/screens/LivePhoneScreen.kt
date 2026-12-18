package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.VirtualAppCatalog
import com.example.ui.CloudPhoneUiState
import com.example.ui.CloudPhoneViewModel
import com.example.ui.components.VirtualAppStoreApp
import com.example.ui.components.VirtualBrowserApp
import com.example.ui.components.VirtualDialerApp
import com.example.ui.components.VirtualFilesAndClipboardApp
import com.example.ui.components.VirtualMonitorApp
import com.example.ui.components.VirtualNotesApp
import com.example.ui.components.VirtualTerminalApp
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CloudIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun LivePhoneScreen(
    uiState: CloudPhoneUiState,
    viewModel: CloudPhoneViewModel,
    modifier: Modifier = Modifier
) {
    val activePhone = uiState.activePhone
    val haptic = LocalHapticFeedback.current
    var showSnapshotDialog by remember { mutableStateOf(false) }
    var snapshotLabel by remember { mutableStateOf("") }

    fun triggerHaptic() {
        if (uiState.settings.hapticKeys) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    if (activePhone != null && (uiState.isRecentsOpen || activePhone.activeAppId.isNotEmpty() || uiState.isFullscreenPhone)) {
        BackHandler {
            when {
                uiState.isRecentsOpen -> viewModel.setRecentsOpen(false)
                activePhone.activeAppId.isNotEmpty() -> viewModel.pressVirtualBack()
                uiState.isFullscreenPhone -> viewModel.toggleFullscreenPhone()
            }
        }
    }

    if (activePhone == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Provisioning your cloud phone...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val isWideLayout = maxWidth >= 680.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Instant No-Reload Node Switcher Strip
            if (!uiState.isFullscreenPhone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.phones.forEach { phone ->
                        val selected = phone.id == activePhone.id
                        Surface(
                            onClick = {
                                triggerHaptic()
                                viewModel.selectPhoneInstant(phone.id)
                            },
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (selected) ElectricCyan else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .testTag("device_switcher_${phone.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (phone.keepAliveEnabled) EmeraldLive else AmberWarm)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = phone.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${phone.pingMs}ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            // Live Zero-Reload Status & Quick Controls Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = if (activePhone.keepAliveEnabled) {
                        EmeraldLive.copy(alpha = 0.14f)
                    } else {
                        AmberWarm.copy(alpha = 0.14f)
                    },
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = if (activePhone.keepAliveEnabled) EmeraldLive.copy(alpha = 0.4f) else AmberWarm.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(99.dp)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Zero-reload indicator",
                            tint = if (activePhone.keepAliveEnabled) EmeraldLive else AmberWarm,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (activePhone.keepAliveEnabled) {
                                "${stringResource(R.string.no_reload_locked)} · ${uiState.settings.targetFps}fps"
                            } else {
                                "STANDARD SESSION"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activePhone.keepAliveEnabled) EmeraldLive else AmberWarm
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            triggerHaptic()
                            snapshotLabel = "${activePhone.name} · ${VirtualAppCatalog.titleFor(activePhone.activeAppId)}"
                            showSnapshotDialog = true
                        },
                        modifier = Modifier.testTag("quick_snapshot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Capture instant snapshot",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            triggerHaptic()
                            viewModel.toggleWakeState()
                        },
                        modifier = Modifier.testTag("power_wake_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = if (activePhone.isAwake) "Standby cloud screen" else "Wake cloud screen",
                            tint = if (activePhone.isAwake) EmeraldLive else AmberWarm,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            triggerHaptic()
                            viewModel.toggleFullscreenPhone()
                        },
                        modifier = Modifier.testTag("fullscreen_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isFullscreenPhone) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = if (uiState.isFullscreenPhone) "Exit expanded view" else "Expand phone screen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Main Interactive Virtual Phone Frame + Side/Bottom Controls
            if (isWideLayout && !uiState.isFullscreenPhone) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VirtualPhoneFrame(
                        phone = activePhone,
                        uiState = uiState,
                        viewModel = viewModel,
                        onHaptic = ::triggerHaptic,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 390.dp)
                    )
                    VirtualHardwareControlsColumn(
                        warmAppsCount = activePhone.openApps.size,
                        onBack = { triggerHaptic(); viewModel.pressVirtualBack() },
                        onHome = { triggerHaptic(); viewModel.pressVirtualHome() },
                        onRecents = { triggerHaptic(); viewModel.setRecentsOpen(!uiState.isRecentsOpen) },
                        onSnapshot = {
                            triggerHaptic()
                            snapshotLabel = "${activePhone.name} · ${VirtualAppCatalog.titleFor(activePhone.activeAppId)}"
                            showSnapshotDialog = true
                        }
                    )
                }
            } else {
                VirtualPhoneFrame(
                    phone = activePhone,
                    uiState = uiState,
                    viewModel = viewModel,
                    onHaptic = ::triggerHaptic,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                VirtualHardwareControlsRow(
                    warmAppsCount = activePhone.openApps.size,
                    onBack = { triggerHaptic(); viewModel.pressVirtualBack() },
                    onHome = { triggerHaptic(); viewModel.pressVirtualHome() },
                    onRecents = { triggerHaptic(); viewModel.setRecentsOpen(!uiState.isRecentsOpen) }
                )
            }
        }
    }

    if (showSnapshotDialog) {
        AlertDialog(
            onDismissRequest = { showSnapshotDialog = false },
            title = { Text("Capture Zero-Reload Snapshot") },
            text = {
                Column {
                    Text(
                        text = "Freezes open apps, notes, shell history, and browser tab for instant 0ms restore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = snapshotLabel,
                        onValueChange = { snapshotLabel = it },
                        label = { Text("Snapshot label") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("snapshot_label_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.captureSnapshot(snapshotLabel)
                        showSnapshotDialog = false
                    },
                    modifier = Modifier.testTag("confirm_snapshot_button")
                ) {
                    Text("Capture")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSnapshotDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun VirtualPhoneFrame(
    phone: CloudPhoneInstance,
    uiState: CloudPhoneUiState,
    viewModel: CloudPhoneViewModel,
    onHaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF0A0E17),
        tonalElevation = 8.dp,
        modifier = modifier.border(
            width = 2.dp,
            brush = Brush.linearGradient(
                colors = listOf(ElectricCyan.copy(alpha = 0.55f), Color(0xFF28354D), CloudIndigo.copy(alpha = 0.45f))
            ),
            shape = RoundedCornerShape(30.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF070B12))
        ) {
            // Virtual Phone Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF080D16))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CLOUD · ${phone.region.substringBefore(" ")}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFCBD5E1)
                )
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF151E2E))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = "Cloud signal",
                        tint = EmeraldLive,
                        modifier = Modifier.size(13.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = "Cloud AC power",
                        tint = ElectricCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "100%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }

            // Virtual Phone Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (!phone.isAwake) {
                    // Always-On Warm Standby Screen (0ms wake)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF04070D))
                            .clickable {
                                onHaptic()
                                viewModel.toggleWakeState()
                            }
                            .testTag("standby_wake_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Warm standby",
                                tint = ElectricCyan,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = phone.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFF1F5F9)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "RAM PINNED · ${phone.openApps.size} WARM APPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldLive
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                color = ElectricCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "Tap to Resume (0ms No Reload)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                } else if (uiState.isRecentsOpen) {
                    VirtualRecentsSwitcher(
                        phone = phone,
                        onOpenApp = {
                            onHaptic()
                            viewModel.openVirtualApp(it)
                        },
                        onCloseApp = {
                            onHaptic()
                            viewModel.closeVirtualAppFromRecents(it)
                        },
                        onDismiss = {
                            onHaptic()
                            viewModel.setRecentsOpen(false)
                        }
                    )
                } else {
                    AnimatedContent(
                        targetState = phone.id to phone.activeAppId,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "virtual_os_screen"
                    ) { (_, appId) ->
                        when (appId) {
                            "notes" -> VirtualNotesApp(phone = phone, onNotesChanged = viewModel::updateNotes)
                            "terminal" -> VirtualTerminalApp(phone = phone, onRunCommand = viewModel::runTerminalCommand)
                            "browser" -> VirtualBrowserApp(phone = phone, onNavigateUrl = viewModel::navigateBrowser)
                            "files" -> VirtualFilesAndClipboardApp(
                                phone = phone,
                                onUpdateClipboard = viewModel::updateClipboard,
                                onSaveFile = viewModel::saveVirtualFile,
                                onDeleteFile = viewModel::deleteVirtualFile
                            )
                            "dialer" -> VirtualDialerApp(
                                phone = phone,
                                onNumberChange = viewModel::updateDialerNumber,
                                onAction = viewModel::placeVirtualCallOrSms
                            )
                            "monitor" -> VirtualMonitorApp(
                                phone = phone,
                                cpuHistory = uiState.cpuHistory,
                                netHistory = uiState.netHistory,
                                onToggleKeepAlive = { viewModel.toggleKeepAlive(phone) },
                                onChangeWallpaper = viewModel::changeWallpaper
                            )
                            "store" -> VirtualAppStoreApp(
                                phone = phone,
                                onToggleInstall = viewModel::toggleInstallVirtualApp,
                                onOpenApp = viewModel::openVirtualApp
                            )
                            else -> VirtualHomeLauncher(
                                phone = phone,
                                onOpenApp = {
                                    onHaptic()
                                    viewModel.openVirtualApp(it)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualHomeLauncher(
    phone: CloudPhoneInstance,
    onOpenApp: (String) -> Unit
) {
    val installedCatalog = VirtualAppCatalog.allApps.filter { phone.installedApps.contains(it.id) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (phone.wallpaperStyle) {
            "indigo" -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF171A3E), Color(0xFF0B1120), Color(0xFF091B2C))
                        )
                    )
            )
            "emerald" -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF072923), Color(0xFF09121C), Color(0xFF070C14))
                        )
                    )
            )
            else -> Image(
                painter = painterResource(id = R.drawable.img_cloud_wallpaper_aurora),
                contentDescription = "Cloud phone wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Scrim for crystal-clear icon contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050810).copy(alpha = 0.35f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Virtual OS Hero Clock & Session Card
            Surface(
                color = Color(0xFF0B1220).copy(alpha = 0.72f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = phone.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${phone.androidVersion} · ${phone.ipAddress}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                    Surface(
                        color = EmeraldLive.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = "${phone.openApps.size} Warm",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldLive,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Installed Virtual Apps Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(installedCatalog, key = { it.id }) { app ->
                    val isWarm = phone.openApps.contains(app.id)
                    VirtualAppIconTile(
                        appId = app.id,
                        title = app.title,
                        isWarm = isWarm,
                        onClick = { onOpenApp(app.id) }
                    )
                }
            }

            // Bottom Dock inside Virtual Phone
            Surface(
                color = Color(0xFF0B1220).copy(alpha = 0.78f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("notes", "terminal", "browser", "files").forEach { dockId ->
                        IconButton(
                            onClick = { onOpenApp(dockId) },
                            modifier = Modifier.testTag("dock_app_$dockId")
                        ) {
                            Icon(
                                imageVector = iconForApp(dockId),
                                contentDescription = VirtualAppCatalog.titleFor(dockId),
                                tint = tintForApp(dockId),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualAppIconTile(
    appId: String,
    title: String,
    isWarm: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("virtual_app_$appId")
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(tintForApp(appId).copy(alpha = 0.28f), Color(0xFF151E30))
                        )
                    )
                    .border(1.dp, tintForApp(appId).copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForApp(appId),
                    contentDescription = title,
                    tint = tintForApp(appId),
                    modifier = Modifier.size(26.dp)
                )
            }
            if (isWarm) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(EmeraldLive)
                        .border(1.5.dp, Color(0xFF070B12), CircleShape)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VirtualRecentsSwitcher(
    phone: CloudPhoneInstance,
    onOpenApp: (String) -> Unit,
    onCloseApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A101B))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Warm Memory Apps (${phone.openApps.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFF1F5F9)
            )
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
        Text(
            text = "All warm apps stay pinned in RAM with 0ms resume.",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldLive
        )
        Spacer(Modifier.height(12.dp))

        if (phone.openApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No apps open yet. Tap Home to launch one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                phone.openApps.forEach { appId ->
                    Surface(
                        onClick = { onOpenApp(appId) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF151E30),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF28354D), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = iconForApp(appId),
                                contentDescription = null,
                                tint = tintForApp(appId),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = VirtualAppCatalog.titleFor(appId),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFFF1F5F9)
                                )
                                Text(
                                    text = "NO-RELOAD PINNED · 0ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive
                                )
                            }
                            IconButton(onClick = { onCloseApp(appId) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close ${VirtualAppCatalog.titleFor(appId)}",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualHardwareControlsRow(
    warmAppsCount: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(99.dp),
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(99.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("virtual_nav_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Virtual phone back",
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onHome,
                modifier = Modifier.testTag("virtual_nav_home")
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Virtual phone home",
                    tint = ElectricCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = onRecents,
                modifier = Modifier.testTag("virtual_nav_recents")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Warm apps switcher",
                        modifier = Modifier.size(20.dp)
                    )
                    if (warmAppsCount > 0) {
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "$warmAppsCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualHardwareControlsColumn(
    warmAppsCount: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit,
    onSnapshot: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Virtual back")
            }
            IconButton(onClick = onHome) {
                Icon(Icons.Default.Home, contentDescription = "Virtual home", tint = ElectricCyan)
            }
            IconButton(onClick = onRecents) {
                Icon(Icons.Default.Layers, contentDescription = "Warm apps ($warmAppsCount)")
            }
            IconButton(onClick = onSnapshot) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Snapshot", tint = EmeraldLive)
            }
        }
    }
}

private fun iconForApp(appId: String): ImageVector = when (appId) {
    "notes" -> Icons.Default.EditNote
    "terminal" -> Icons.Default.Terminal
    "browser" -> Icons.Default.Public
    "files" -> Icons.Default.FolderOpen
    "dialer" -> Icons.Default.Call
    "monitor" -> Icons.Default.Memory
    "store" -> Icons.Default.Apps
    else -> Icons.Default.Apps
}

private fun tintForApp(appId: String): Color = when (appId) {
    "notes" -> Color(0xFF38BDF8)
    "terminal" -> Color(0xFF10B981)
    "browser" -> Color(0xFF818CF8)
    "files" -> Color(0xFFF59E0B)
    "dialer" -> Color(0xFF34D399)
    "monitor" -> Color(0xFFF472B6)
    "store" -> Color(0xFF60A5FA)
    else -> ElectricCyan
}
