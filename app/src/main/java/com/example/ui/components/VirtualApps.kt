package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.VirtualAppCatalog
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CloudIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun VirtualNotesApp(
    phone: CloudPhoneInstance,
    onNotesChanged: (String) -> Unit
) {
    var localText by remember(phone.id, phone.notesContent) { mutableStateOf(phone.notesContent) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1522))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cloud Notes",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFF1F5F9)
            )
            Surface(
                color = EmeraldLive.copy(alpha = 0.16f),
                shape = RoundedCornerShape(99.dp)
            ) {
                Text(
                    text = "NO-RELOAD SYNCED",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldLive,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${localText.length} chars · Persists across phone switches & restarts",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF151E30))
                .border(1.dp, Color(0xFF28354D), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            BasicTextField(
                value = localText,
                onValueChange = {
                    localText = it
                    onNotesChanged(it)
                },
                textStyle = TextStyle(
                    color = Color(0xFFF1F5F9),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(ElectricCyan),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("virtual_notes_input")
            )
        }
    }
}

@Composable
fun VirtualTerminalApp(
    phone: CloudPhoneInstance,
    onRunCommand: (String) -> Unit
) {
    var commandInput by remember(phone.id) { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val quickCommands = listOf("status", "uptime", "free -h", "ps", "ping", "ls", "clear")

    LaunchedEffect(phone.terminalLog) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A10))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = "Terminal",
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "ssh ${phone.ipAddress}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
            }
            Text(
                text = "WARM SHELL",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldLive
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0B101A))
                .border(1.dp, Color(0xFF1F2A3E), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text(
                text = phone.terminalLog,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = Color(0xFFD1FAE5),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickCommands.forEach { cmd ->
                Surface(
                    onClick = { onRunCommand(cmd) },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF162033),
                    modifier = Modifier.testTag("terminal_chip_$cmd")
                ) {
                    Text(
                        text = cmd,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                placeholder = { Text("Enter shell command...", fontSize = 12.sp) },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.5.sp,
                    color = Color(0xFFF1F5F9)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = Color(0xFF28354D),
                    focusedContainerColor = Color(0xFF0E1420),
                    unfocusedContainerColor = Color(0xFF0E1420)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input")
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    onRunCommand(commandInput)
                    commandInput = ""
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricCyan)
                    .testTag("terminal_run_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Run shell command",
                    tint = Color(0xFF070B12),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun VirtualBrowserApp(
    phone: CloudPhoneInstance,
    onNavigateUrl: (String, String?) -> Unit
) {
    var urlInput by remember(phone.id, phone.browserUrl) { mutableStateOf(phone.browserUrl) }
    val bookmarks = listOf(
        "Node Status" to "https://status.cloudphone.internal/nodes/${phone.id}",
        "App Relay" to "https://relay.cloudphone.internal/stream",
        "Zero-Reload Docs" to "https://docs.cloudphone.internal/keepalive"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1624))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Secure URL",
                        tint = EmeraldLive,
                        modifier = Modifier.size(16.dp)
                    )
                },
                singleLine = true,
                textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFFF1F5F9)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = Color(0xFF28354D),
                    focusedContainerColor = Color(0xFF151E2E),
                    unfocusedContainerColor = Color(0xFF151E2E)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("browser_url_input")
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { onNavigateUrl(urlInput, null) },
                modifier = Modifier.testTag("browser_go_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open URL",
                    tint = ElectricCyan
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bookmarks.forEach { (label, url) ->
                Surface(
                    onClick = {
                        urlInput = url
                        onNavigateUrl(url, label)
                    },
                    color = if (phone.browserUrl == url) ElectricCyan.copy(alpha = 0.2f) else Color(0xFF1A2438),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (phone.browserUrl == url) ElectricCyan else Color(0xFFCBD5E1),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = Color(0xFF151F32),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, Color(0xFF28354D), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = "Warm Web Page",
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = phone.browserTabTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFF1F5F9),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = phone.browserUrl,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = ElectricCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = EmeraldLive.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Warm Tab",
                            tint = EmeraldLive,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Tab pinned in cloud memory · Zero page reload when switching devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Live Container Diagnostics",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFE2E8F0)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Endpoint: ${phone.ipAddress}\n• Region: ${phone.region}\n• Edge Ping: ${phone.pingMs} ms\n• Render State: Warm DOM Snapshot Cached\n• Keep-Alive Lock: ${if (phone.keepAliveEnabled) "Active" else "Relaxed"}",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 19.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun VirtualFilesAndClipboardApp(
    phone: CloudPhoneInstance,
    onUpdateClipboard: (String) -> Unit,
    onSaveFile: (String, String) -> Unit,
    onDeleteFile: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var clipDraft by remember(phone.id, phone.clipboardText) { mutableStateOf(phone.clipboardText) }
    var newFileName by remember { mutableStateOf("") }
    var newFileContent by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1522))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = Color(0xFF162135),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF28354D), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Synced Cloud Clipboard",
                        style = MaterialTheme.typography.titleSmall,
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = clipDraft,
                        onValueChange = {
                            clipDraft = it
                            onUpdateClipboard(it)
                        },
                        maxLines = 2,
                        textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = Color(0xFFF1F5F9)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = Color(0xFF28354D)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(clipDraft))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy to phone", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("To Device", fontSize = 11.sp)
                        }
                        FilledTonalButton(
                            onClick = {
                                val hostText = clipboardManager.getText()?.text
                                if (!hostText.isNullOrBlank()) {
                                    clipDraft = hostText
                                    onUpdateClipboard(hostText)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Paste from phone", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("From Device", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Virtual Drive (${phone.virtualFiles.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFF1F5F9)
                )
                FilledTonalButton(
                    onClick = { showCreate = !showCreate },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New file", modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCreate) "Cancel" else "New File", fontSize = 11.sp)
                }
            }
        }

        if (showCreate) {
            item {
                Surface(
                    color = Color(0xFF151E30),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        OutlinedTextField(
                            value = newFileName,
                            onValueChange = { newFileName = it },
                            label = { Text("Filename (e.g. env.txt)", fontSize = 11.sp) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFFF1F5F9)),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newFileContent,
                            onValueChange = { newFileContent = it },
                            label = { Text("Contents", fontSize = 11.sp) },
                            minLines = 2,
                            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFFF1F5F9)),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onSaveFile(newFileName, newFileContent)
                                newFileName = ""
                                newFileContent = ""
                                showCreate = false
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save file", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        items(phone.virtualFiles, key = { it.name }) { file ->
            Surface(
                color = Color(0xFF151E30),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = CloudIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.name,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFF1F5F9)
                        )
                        Text(
                            text = file.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onDeleteFile(file.name) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete ${file.name}",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualDialerApp(
    phone: CloudPhoneInstance,
    onNumberChange: (String) -> Unit,
    onAction: (Boolean, String) -> Unit
) {
    var smsText by remember { mutableStateOf("") }
    val digits = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1522))
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cloud Voice · ${phone.region.substringBefore(" ")}",
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF162033))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = phone.dialerNumber.ifBlank { "Enter number" },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 18.sp,
                color = if (phone.dialerNumber.isBlank()) Color(0xFF64748B) else Color(0xFFF1F5F9),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (phone.dialerNumber.isNotEmpty()) {
                        onNumberChange(phone.dialerNumber.dropLast(1))
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Backspace",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            digits.chunked(3).forEach { rowDigits ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowDigits.forEach { d ->
                        Surface(
                            onClick = { onNumberChange(phone.dialerNumber + d) },
                            shape = CircleShape,
                            color = Color(0xFF1A253B),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFF1F5F9)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onAction(false, "") },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF062016)),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Cloud Call", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Call", fontSize = 12.sp)
            }
            FilledTonalButton(
                onClick = {
                    onAction(true, smsText)
                    smsText = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Cloud SMS", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("SMS", fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = smsText,
            onValueChange = { smsText = it },
            placeholder = { Text("Quick SMS payload...", fontSize = 11.sp) },
            singleLine = true,
            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFFF1F5F9)),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))
        phone.callHistory.take(4).forEach { entry ->
            Text(
                text = "• $entry",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
fun VirtualMonitorApp(
    phone: CloudPhoneInstance,
    cpuHistory: List<Float>,
    netHistory: List<Float>,
    onToggleKeepAlive: () -> Unit,
    onChangeWallpaper: (String) -> Unit
) {
    val maxRam = phone.ramTotalGb * 1024f
    val ramProgress = (phone.ramUsedMb / maxRam).coerceIn(0f, 1f)
    val wallpapers = listOf("aurora" to "Aurora", "indigo" to "Indigo", "emerald" to "Matrix")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1522))
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Node Pulse · Zero-Reload Engine",
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFFF1F5F9)
        )

        Surface(
            color = Color(0xFF151E30),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No-Reload RAM Pinning",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFF1F5F9)
                    )
                    Text(
                        text = if (phone.keepAliveEnabled) "Session locked in memory (0ms wake)" else "Standard sleep mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (phone.keepAliveEnabled) EmeraldLive else AmberWarm
                    )
                }
                Switch(
                    checked = phone.keepAliveEnabled,
                    onCheckedChange = { onToggleKeepAlive() }
                )
            }
        }

        Surface(
            color = Color(0xFF151E30),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pinned Memory", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    Text(
                        text = "${phone.ramUsedMb} MB / ${phone.ramTotalGb} GB",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        color = ElectricCyan
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ramProgress },
                    color = ElectricCyan,
                    trackColor = Color(0xFF23304A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
            }
        }

        Surface(
            color = Color(0xFF151E30),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CPU & Network Stream", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    Text(
                        text = "${phone.cpuUsagePercent}% · ${phone.pingMs}ms",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        color = EmeraldLive
                    )
                }
                Spacer(Modifier.height(8.dp))
                SparklineCanvas(
                    primarySeries = cpuHistory,
                    secondarySeries = netHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                )
            }
        }

        Surface(
            color = Color(0xFF151E30),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Virtual OS Wallpaper", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    wallpapers.forEach { (key, title) ->
                        val selected = phone.wallpaperStyle == key
                        Surface(
                            onClick = { onChangeWallpaper(key) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) ElectricCyan.copy(alpha = 0.22f) else Color(0xFF1E293E),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) ElectricCyan else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ElectricCyan else Color(0xFFCBD5E1)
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
fun SparklineCanvas(
    primarySeries: List<Float>,
    secondarySeries: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Subtle horizontal grid lines
        for (i in 1..3) {
            val y = h * (i / 4f)
            drawLine(
                color = Color(0xFF23304A),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
        }

        fun drawSeries(series: List<Float>, color: Color) {
            if (series.size < 2) return
            val path = Path()
            val stepX = w / (series.size - 1)
            series.forEachIndexed { index, value ->
                val x = index * stepX
                val y = h - (value.coerceIn(0.05f, 0.95f) * h)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawSeries(secondarySeries, CloudIndigo.copy(alpha = 0.75f))
        drawSeries(primarySeries, ElectricCyan)
    }
}

@Composable
fun VirtualAppStoreApp(
    phone: CloudPhoneInstance,
    onToggleInstall: (String) -> Unit,
    onOpenApp: (String) -> Unit
) {
    val installed = phone.installedApps
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1522))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Cloud Apps Registry",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFF1F5F9)
            )
            Text(
                text = "Zero-install streaming modules pinned in ${phone.name}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
            Spacer(Modifier.height(4.dp))
        }
        items(VirtualAppCatalog.allApps.filter { it.id != "store" }, key = { it.id }) { app ->
            val isInstalled = installed.contains(app.id)
            Surface(
                color = Color(0xFF151E30),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFF1F5F9)
                        )
                        Text(
                            text = "${app.subtitle} · ${app.ramFootprintMb} MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    if (isInstalled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { onOpenApp(app.id) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Open", fontSize = 11.sp)
                            }
                            if (!app.isSystemCore) {
                                IconButton(onClick = { onToggleInstall(app.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Uninstall ${app.title}",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { onToggleInstall(app.id) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Install", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
