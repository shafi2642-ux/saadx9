package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CloudPhoneDatabase
import com.example.data.local.EnginePreferencesRepository
import com.example.data.local.EngineSettings
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.PhoneSnapshot
import com.example.data.model.VirtualAppCatalog
import com.example.data.model.VirtualFile
import com.example.data.repository.CloudPhoneRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainDestination {
    LIVE_PHONE,
    FLEET,
    SNAPSHOTS,
    ENGINE
}

data class CloudPhoneUiState(
    val phones: List<CloudPhoneInstance> = emptyList(),
    val activePhone: CloudPhoneInstance? = null,
    val snapshots: List<PhoneSnapshot> = emptyList(),
    val settings: EngineSettings = EngineSettings(),
    val currentDestination: MainDestination = MainDestination.LIVE_PHONE,
    val isRecentsOpen: Boolean = false,
    val isFullscreenPhone: Boolean = false,
    val cpuHistory: List<Float> = listOf(0.22f, 0.25f, 0.21f, 0.27f, 0.24f, 0.23f, 0.26f, 0.24f),
    val netHistory: List<Float> = listOf(0.35f, 0.42f, 0.39f, 0.48f, 0.44f, 0.40f, 0.46f, 0.43f),
    val isInitialized: Boolean = false
)

class CloudPhoneViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CloudPhoneDatabase.getInstance(application)
    private val prefs = EnginePreferencesRepository(application)
    private val repository = CloudPhoneRepository(database.cloudPhoneDao(), prefs)

    private val _currentDestination = MutableStateFlow(MainDestination.LIVE_PHONE)
    private val _isRecentsOpen = MutableStateFlow(false)
    private val _isFullscreenPhone = MutableStateFlow(false)
    private val _cpuHistory = MutableStateFlow(listOf(0.22f, 0.25f, 0.21f, 0.27f, 0.24f, 0.23f, 0.26f, 0.24f))
    private val _netHistory = MutableStateFlow(listOf(0.35f, 0.42f, 0.39f, 0.48f, 0.44f, 0.40f, 0.46f, 0.43f))
    private val _isInitialized = MutableStateFlow(false)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val dataTupleFlow = combine(
        repository.phonesFlow,
        repository.snapshotsFlow,
        repository.settingsFlow
    ) { phones, snapshots, settings ->
        Triple(phones, snapshots, settings)
    }

    private val navAndTelemetryFlow = combine(
        _currentDestination,
        _isRecentsOpen,
        _isFullscreenPhone,
        _cpuHistory,
        _netHistory
    ) { dest, recents, fullscreen, cpuHist, netHist ->
        NavTelemetryState(dest, recents, fullscreen, cpuHist, netHist)
    }

    val uiState: StateFlow<CloudPhoneUiState> = combine(
        dataTupleFlow,
        navAndTelemetryFlow,
        _isInitialized
    ) { dataTuple, navState, initialized ->
        val (phones, snapshots, settings) = dataTuple
        val active = phones.firstOrNull { it.id == settings.selectedPhoneId } ?: phones.firstOrNull()
        CloudPhoneUiState(
            phones = phones,
            activePhone = active,
            snapshots = snapshots,
            settings = settings,
            currentDestination = navState.destination,
            isRecentsOpen = navState.isRecentsOpen,
            isFullscreenPhone = navState.isFullscreenPhone,
            cpuHistory = navState.cpuHistory,
            netHistory = navState.netHistory,
            isInitialized = initialized
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CloudPhoneUiState()
    )

    private data class NavTelemetryState(
        val destination: MainDestination,
        val isRecentsOpen: Boolean,
        val isFullscreenPhone: Boolean,
        val cpuHistory: List<Float>,
        val netHistory: List<Float>
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isInitialized.value = true
        }
        viewModelScope.launch {
            while (true) {
                delay(2400L)
                val baseCpu = ((uiState.value.activePhone?.cpuUsagePercent ?: 22) / 100f)
                val jitterCpu = (baseCpu + ((-4..4).random() / 100f)).coerceIn(0.06f, 0.95f)
                _cpuHistory.value = (_cpuHistory.value.drop(1) + jitterCpu)

                val jitterNet = (0.35f + (0..30).random() / 100f).coerceIn(0.10f, 0.92f)
                _netHistory.value = (_netHistory.value.drop(1) + jitterNet)
            }
        }
    }

    fun navigateTo(destination: MainDestination) {
        _currentDestination.value = destination
        if (destination != MainDestination.LIVE_PHONE) {
            _isFullscreenPhone.value = false
        }
    }

    fun toggleFullscreenPhone() {
        _isFullscreenPhone.value = !_isFullscreenPhone.value
    }

    fun setRecentsOpen(open: Boolean) {
        _isRecentsOpen.value = open
    }

    fun selectPhoneInstant(phoneId: String, openLiveScreen: Boolean = false) {
        viewModelScope.launch {
            repository.selectPhone(phoneId)
            _isRecentsOpen.value = false
            if (openLiveScreen) {
                _currentDestination.value = MainDestination.LIVE_PHONE
            }
            val name = uiState.value.phones.firstOrNull { it.id == phoneId }?.name ?: "Cloud Phone"
            _toastMessage.tryEmit("Resumed $name in 0ms (No Reload)")
        }
    }

    fun openVirtualApp(appId: String) {
        val phone = uiState.value.activePhone ?: return
        _isRecentsOpen.value = false
        viewModelScope.launch {
            val openList = phone.openApps.toMutableList()
            if (appId.isNotEmpty() && !openList.contains(appId)) {
                openList.add(0, appId)
            }
            val ramDelta = if (appId.isNotEmpty() && !phone.openApps.contains(appId)) {
                VirtualAppCatalog.allApps.firstOrNull { it.id == appId }?.ramFootprintMb ?: 48
            } else 0
            val maxRamMb = phone.ramTotalGb * 1024
            repository.updatePhone(
                phone.copy(
                    activeAppId = appId,
                    isAwake = true,
                    openAppsCsv = openList.joinToString(","),
                    ramUsedMb = (phone.ramUsedMb + ramDelta).coerceAtMost(maxRamMb - 512)
                )
            )
        }
    }

    fun closeVirtualAppFromRecents(appId: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            val openList = phone.openApps.filter { it != appId }
            val nextActive = if (phone.activeAppId == appId) "" else phone.activeAppId
            val freedMb = VirtualAppCatalog.allApps.firstOrNull { it.id == appId }?.ramFootprintMb ?: 48
            repository.updatePhone(
                phone.copy(
                    activeAppId = nextActive,
                    openAppsCsv = openList.joinToString(","),
                    ramUsedMb = (phone.ramUsedMb - freedMb).coerceAtLeast(1100)
                )
            )
        }
    }

    fun pressVirtualBack() {
        if (_isRecentsOpen.value) {
            _isRecentsOpen.value = false
            return
        }
        val phone = uiState.value.activePhone ?: return
        if (phone.activeAppId.isNotEmpty()) {
            // Go back to Virtual Launcher while keeping the app warm in RAM (no reload!)
            viewModelScope.launch {
                repository.updatePhone(phone.copy(activeAppId = ""))
            }
        }
    }

    fun pressVirtualHome() {
        _isRecentsOpen.value = false
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(activeAppId = "", isAwake = true))
        }
    }

    fun toggleWakeState() {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(isAwake = !phone.isAwake))
        }
    }

    fun toggleKeepAlive(phone: CloudPhoneInstance) {
        viewModelScope.launch {
            val next = !phone.keepAliveEnabled
            repository.updatePhone(phone.copy(keepAliveEnabled = next))
            _toastMessage.tryEmit(
                if (next) "${phone.name}: No-Reload RAM Lock enabled"
                else "${phone.name}: RAM Lock relaxed"
            )
        }
    }

    fun updateNotes(newText: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(notesContent = newText))
        }
    }

    fun navigateBrowser(url: String, customTitle: String? = null) {
        val phone = uiState.value.activePhone ?: return
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val host = normalized.removePrefix("https://").removePrefix("http://").substringBefore("/")
        val title = customTitle ?: "Warm Tab · $host"
        viewModelScope.launch {
            repository.updatePhone(phone.copy(browserUrl = normalized, browserTabTitle = title))
        }
    }

    fun runTerminalCommand(rawCommand: String) {
        val phone = uiState.value.activePhone ?: return
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return

        if (cmd == "clear") {
            viewModelScope.launch {
                repository.updatePhone(phone.copy(terminalLog = "$ clear\n[Terminal cleared · session warm]"))
            }
            return
        }

        val output = when {
            cmd == "help" -> "Commands: status, uptime, free -h, ps, ping, whoami, keepalive, ls, date, clear"
            cmd == "status" -> "Node: ${phone.name} (${phone.region})\nState: ONLINE · NO-RELOAD LOCK=${phone.keepAliveEnabled}\nActive App: ${VirtualAppCatalog.titleFor(phone.activeAppId)}"
            cmd == "uptime" -> "up ${phone.uptimeMinutes / 60}h ${phone.uptimeMinutes % 60}m, 0 reloads, load avg: 0.${phone.cpuUsagePercent}"
            cmd == "free -h" -> "Mem: ${phone.ramTotalGb}.0Gi total, ${phone.ramUsedMb}Mi pinned, ${(phone.ramTotalGb * 1024 - phone.ramUsedMb)}Mi free"
            cmd == "ps" -> "PID  APP\n101  cloud-surfaceflinger\n" +
                phone.openApps.mapIndexed { idx, app -> "${200 + idx * 17}  warm://$app" }.joinToString("\n")
            cmd.startsWith("ping") -> "PING cloud-gateway (${phone.ipAddress}): 56 data bytes\n64 bytes: icmp_seq=1 ttl=64 time=${phone.pingMs}.2 ms"
            cmd == "whoami" -> "cloud-operator@${phone.id}"
            cmd == "keepalive" -> "NO-RELOAD LOCK: ${if (phone.keepAliveEnabled) "ENGAGED (0ms instant resume)" else "STANDBY"}"
            cmd == "ls" -> phone.virtualFiles.joinToString("  ") { it.name }.ifBlank { "(empty)" }
            cmd == "date" -> java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", java.util.Locale.US).format(java.util.Date())
            else -> "bash: ${cmd.substringBefore(" ")}: executed in cloud sandbox (exit 0)"
        }

        val updatedLog = (phone.terminalLog + "\n$ $cmd\n$output")
            .lines()
            .takeLast(45)
            .joinToString("\n")

        viewModelScope.launch {
            repository.updatePhone(phone.copy(terminalLog = updatedLog))
        }
    }

    fun updateClipboard(text: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(clipboardText = text))
        }
    }

    fun saveVirtualFile(name: String, content: String) {
        val phone = uiState.value.activePhone ?: return
        val cleanName = name.trim().ifBlank { "note_${System.currentTimeMillis() % 1000}.txt" }
        val existing = phone.virtualFiles.filterNot { it.name == cleanName }.toMutableList()
        existing.add(0, VirtualFile(cleanName, content))
        viewModelScope.launch {
            repository.updatePhone(
                phone.copy(virtualFilesData = CloudPhoneRepository.encodeVirtualFiles(existing))
            )
            _toastMessage.tryEmit("Saved $cleanName to cloud vault")
        }
    }

    fun deleteVirtualFile(name: String) {
        val phone = uiState.value.activePhone ?: return
        val remaining = phone.virtualFiles.filterNot { it.name == name }
        viewModelScope.launch {
            repository.updatePhone(
                phone.copy(virtualFilesData = CloudPhoneRepository.encodeVirtualFiles(remaining))
            )
        }
    }

    fun updateDialerNumber(number: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(dialerNumber = number))
        }
    }

    fun placeVirtualCallOrSms(isSms: Boolean, messageBody: String = "") {
        val phone = uiState.value.activePhone ?: return
        val target = phone.dialerNumber.ifBlank { "Cloud Voicemail" }
        val entry = if (isSms) {
            "SMS Sent → $target: ${messageBody.ifBlank { "Ping from ${phone.name}" }}"
        } else {
            "Cloud Call → $target · HD VoIP Connected"
        }
        val updatedLogs = (listOf(entry) + phone.callHistory).take(15).joinToString(";;")
        viewModelScope.launch {
            repository.updatePhone(phone.copy(callLogCsv = updatedLogs))
            _toastMessage.tryEmit(entry)
        }
    }

    fun toggleInstallVirtualApp(appId: String) {
        val phone = uiState.value.activePhone ?: return
        val current = phone.installedApps.toMutableList()
        val installed = if (current.contains(appId)) {
            current.remove(appId)
            false
        } else {
            current.add(appId)
            true
        }
        val openUpdated = if (!installed) phone.openApps.filter { it != appId } else phone.openApps
        val nextActive = if (!installed && phone.activeAppId == appId) "" else phone.activeAppId
        viewModelScope.launch {
            repository.updatePhone(
                phone.copy(
                    installedAppsCsv = current.joinToString(","),
                    openAppsCsv = openUpdated.joinToString(","),
                    activeAppId = nextActive
                )
            )
            val title = VirtualAppCatalog.titleFor(appId)
            _toastMessage.tryEmit(if (installed) "Installed $title" else "Removed $title")
        }
    }

    fun changeWallpaper(style: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.updatePhone(phone.copy(wallpaperStyle = style))
        }
    }

    fun createPhone(
        name: String,
        region: String,
        androidVersion: String,
        ramTotalGb: Int,
        cpuCores: Int,
        wallpaperStyle: String
    ) {
        viewModelScope.launch {
            val created = repository.createPhone(
                name = name,
                region = region,
                androidVersion = androidVersion,
                ramTotalGb = ramTotalGb,
                cpuCores = cpuCores,
                wallpaperStyle = wallpaperStyle
            )
            _currentDestination.value = MainDestination.LIVE_PHONE
            _toastMessage.tryEmit("Provisioned ${created.name} · Zero-Reload Active")
        }
    }

    fun deletePhone(phone: CloudPhoneInstance) {
        if (uiState.value.phones.size <= 1) {
            _toastMessage.tryEmit("Keep at least one active cloud phone")
            return
        }
        viewModelScope.launch {
            repository.deletePhone(phone.id)
            _toastMessage.tryEmit("Decommissioned ${phone.name}")
        }
    }

    fun captureSnapshot(label: String) {
        val phone = uiState.value.activePhone ?: return
        viewModelScope.launch {
            val snap = repository.captureSnapshot(phone, label)
            _toastMessage.tryEmit("Captured '${snap.label}' (${snap.ramUsedMb} MB state)")
        }
    }

    fun restoreSnapshot(snapshot: PhoneSnapshot) {
        val target = uiState.value.phones.firstOrNull { it.id == snapshot.phoneId }
            ?: uiState.value.activePhone ?: return
        viewModelScope.launch {
            repository.restoreSnapshot(snapshot, target)
            _currentDestination.value = MainDestination.LIVE_PHONE
            _toastMessage.tryEmit("Restored '${snapshot.label}' in 0ms (No Reload)")
        }
    }

    fun deleteSnapshot(snapshotId: String) {
        viewModelScope.launch {
            repository.deleteSnapshot(snapshotId)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun setAutoKeepAlive(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoKeepAlive(enabled) }
    }

    fun setClipboardBridge(enabled: Boolean) {
        viewModelScope.launch { repository.setClipboardBridge(enabled) }
    }

    fun setHapticKeys(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticKeys(enabled) }
    }

    fun setTargetFps(fps: Int) {
        viewModelScope.launch { repository.setTargetFps(fps) }
    }

    fun resetDemoFleet() {
        viewModelScope.launch {
            repository.resetDemoFleet()
            _toastMessage.tryEmit("Fleet reset to 3 default cloud nodes")
        }
    }
}
