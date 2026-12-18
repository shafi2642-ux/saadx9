package com.example.data.repository

import com.example.data.local.CloudPhoneDao
import com.example.data.local.EnginePreferencesRepository
import com.example.data.local.EngineSettings
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.PhoneSnapshot
import com.example.data.model.VirtualFile
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CloudPhoneRepository(
    private val dao: CloudPhoneDao,
    private val prefs: EnginePreferencesRepository
) {
    val phonesFlow: Flow<List<CloudPhoneInstance>> = dao.observeAllPhones()
    val snapshotsFlow: Flow<List<PhoneSnapshot>> = dao.observeAllSnapshots()
    val settingsFlow: Flow<EngineSettings> = prefs.settingsFlow

    suspend fun ensureSeeded() {
        if (dao.getPhoneCount() == 0) {
            seedDefaultFleet()
        }
    }

    suspend fun seedDefaultFleet() {
        val now = System.currentTimeMillis()
        val defaults = listOf(
            CloudPhoneInstance(
                id = "node-us-west-01",
                name = "Pixel Cloud Pro",
                region = "US-West 2 (Oregon)",
                androidVersion = "Android 15 · ARM64",
                ramTotalGb = 12,
                ramUsedMb = 4120,
                cpuCores = 8,
                cpuUsagePercent = 24,
                pingMs = 11,
                ipAddress = "10.84.19.104",
                keepAliveEnabled = true,
                isAwake = true,
                activeAppId = "",
                openAppsCsv = "notes,terminal,browser",
                installedAppsCsv = "notes,terminal,browser,files,dialer,monitor,store",
                wallpaperStyle = "aurora",
                notesContent = "Zero-Reload Cloud Workspace\n• Build release pipeline verified\n• Staging token synced to Vault\n• Keep-alive memory lock active (0ms resume)",
                browserUrl = "https://status.cloudphone.internal/nodes/us-west-01",
                browserTabTitle = "US-West 2 Node Telemetry",
                terminalLog = "$ uname -a\nLinux cloudphone-usw2 6.6.14-arm64 #1 SMP PREEMPT\n$ keepalive --status\n[OK] Zero-Reload RAM lock ENGAGED · 0ms resume",
                clipboardText = "ssh -i ~/.ssh/cloud_node deploy@10.84.19.104",
                dialerNumber = "+1 415 890 4210",
                callLogCsv = "Outgoing · +1 415 890 4210 · 04:12;;SMS · Build Bot: Deploy #418 passed;;Incoming · Team Bridge · 18:40",
                virtualFilesData = "boot.conf::keepalive=true\\nreload_policy=never\\nram_pin=4096mb\ndeploy_notes.md::Staging environment is warm and pinned in memory.\nsession.lock::active_pid=1094",
                uptimeMinutes = 4280L,
                lastActiveEpochMs = now
            ),
            CloudPhoneInstance(
                id = "node-eu-central-02",
                name = "Work Sandbox",
                region = "EU-Central 1 (Frankfurt)",
                androidVersion = "Android 15 · ARM64",
                ramTotalGb = 8,
                ramUsedMb = 2890,
                cpuCores = 6,
                cpuUsagePercent = 16,
                pingMs = 26,
                ipAddress = "10.92.4.58",
                keepAliveEnabled = true,
                isAwake = true,
                activeAppId = "notes",
                openAppsCsv = "notes,files,monitor",
                installedAppsCsv = "notes,terminal,browser,files,monitor,store",
                wallpaperStyle = "indigo",
                notesContent = "EU Compliance Sandbox\n• Audit checklist reviewed\n• Browser tab kept warm with zero reload\n• Clipboard isolated per instance",
                browserUrl = "https://console.cloudphone.internal/eu-central",
                browserTabTitle = "Frankfurt Sandbox Console",
                terminalLog = "$ uptime\n14:22:09 up 5 days, 11:04, 1 user, load average: 0.14\n$ free -h\nMem: 8.0Gi total, 2.8Gi used, 5.2Gi warm-free",
                clipboardText = "EU-SANDBOX-KEY-9482",
                dialerNumber = "+49 30 5550192",
                callLogCsv = "SMS · Ops Alert: EU-Central latency 26ms",
                virtualFilesData = "audit_summary.txt::All policies passed zero-reload check.\nkeys_ref.txt::Managed securely inside isolated sandbox",
                uptimeMinutes = 7864L,
                lastActiveEpochMs = now - 60_000L
            ),
            CloudPhoneInstance(
                id = "node-ap-east-03",
                name = "Tokyo Dev Node",
                region = "AP-Northeast 1 (Tokyo)",
                androidVersion = "Android 16 Beta · ARM64",
                ramTotalGb = 16,
                ramUsedMb = 6480,
                cpuCores = 12,
                cpuUsagePercent = 38,
                pingMs = 34,
                ipAddress = "10.105.77.21",
                keepAliveEnabled = true,
                isAwake = true,
                activeAppId = "terminal",
                openAppsCsv = "terminal,browser,monitor",
                installedAppsCsv = "notes,terminal,browser,files,dialer,monitor,store",
                wallpaperStyle = "emerald",
                notesContent = "APAC Low-Latency Node\n• Running continuous websocket relay\n• Snapshot before kernel tweak",
                browserUrl = "https://benchmark.cloudphone.internal/tokyo",
                browserTabTitle = "APAC GPU & Frame Pacing",
                terminalLog = "$ ps aux | head -n 4\nPID  STAT  MEM   CMD\n101  Ss    420M  surfaceflinger-cloud\n144  Ssl   610M  app_process64 --keep-warm\n$ ping -c 2 edge-relay\n2 packets transmitted, 2 received, 0% loss, time 11ms",
                clipboardText = "adb-cloud://10.105.77.21:5555",
                dialerNumber = "+81 3 5550 8821",
                callLogCsv = "SMS · CI Runner: ARM64 build ready",
                virtualFilesData = "bench_results.csv::fps=60,frame_drop=0.0%,resume_ms=0\nconfig.yaml::mode: no_reload_persistent",
                uptimeMinutes = 1940L,
                lastActiveEpochMs = now - 120_000L
            )
        )
        dao.insertPhones(defaults)
        prefs.setSelectedPhoneId(defaults.first().id)

        val initialSnapshots = listOf(
            PhoneSnapshot(
                id = "snap-initial-01",
                phoneId = "node-us-west-01",
                phoneName = "Pixel Cloud Pro",
                label = "Clean Release Workspace",
                activeAppId = "notes",
                notesContent = defaults[0].notesContent,
                browserUrl = defaults[0].browserUrl,
                browserTabTitle = defaults[0].browserTabTitle,
                terminalLog = defaults[0].terminalLog,
                clipboardText = defaults[0].clipboardText,
                installedAppsCsv = defaults[0].installedAppsCsv,
                openAppsCsv = defaults[0].openAppsCsv,
                virtualFilesData = defaults[0].virtualFilesData,
                ramUsedMb = defaults[0].ramUsedMb,
                createdAtEpochMs = now - 1_800_000L
            ),
            PhoneSnapshot(
                id = "snap-initial-02",
                phoneId = "node-ap-east-03",
                phoneName = "Tokyo Dev Node",
                label = "Shell & Benchmark Warm State",
                activeAppId = "terminal",
                notesContent = defaults[2].notesContent,
                browserUrl = defaults[2].browserUrl,
                browserTabTitle = defaults[2].browserTabTitle,
                terminalLog = defaults[2].terminalLog,
                clipboardText = defaults[2].clipboardText,
                installedAppsCsv = defaults[2].installedAppsCsv,
                openAppsCsv = defaults[2].openAppsCsv,
                virtualFilesData = defaults[2].virtualFilesData,
                ramUsedMb = defaults[2].ramUsedMb,
                createdAtEpochMs = now - 900_000L
            )
        )
        dao.insertSnapshots(initialSnapshots)
    }

    suspend fun resetDemoFleet() {
        dao.clearAllPhones()
        dao.clearAllSnapshots()
        seedDefaultFleet()
    }

    suspend fun selectPhone(phoneId: String) {
        prefs.setSelectedPhoneId(phoneId)
    }

    suspend fun updatePhone(phone: CloudPhoneInstance) {
        dao.updatePhone(phone.copy(lastActiveEpochMs = System.currentTimeMillis()))
    }

    suspend fun createPhone(
        name: String,
        region: String,
        androidVersion: String,
        ramTotalGb: Int,
        cpuCores: Int,
        wallpaperStyle: String
    ): CloudPhoneInstance {
        val now = System.currentTimeMillis()
        val id = "node-${UUID.randomUUID().toString().take(8)}"
        val octet3 = (10..240).random()
        val octet4 = (10..240).random()
        val ping = when {
            region.contains("US-West") -> 12
            region.contains("US-East") -> 19
            region.contains("EU") -> 28
            else -> 36
        }
        val phone = CloudPhoneInstance(
            id = id,
            name = name.trim(),
            region = region,
            androidVersion = androidVersion,
            ramTotalGb = ramTotalGb,
            ramUsedMb = 1420,
            cpuCores = cpuCores,
            cpuUsagePercent = 9,
            pingMs = ping,
            ipAddress = "10.88.$octet3.$octet4",
            keepAliveEnabled = true,
            isAwake = true,
            activeAppId = "",
            openAppsCsv = "notes,monitor",
            installedAppsCsv = "notes,terminal,browser,files,dialer,monitor,store",
            wallpaperStyle = wallpaperStyle,
            notesContent = "$name — Ready with Zero-Reload RAM Lock.\nNotes typed here stay live across switches and restarts.",
            browserUrl = "https://status.cloudphone.internal/nodes/$id",
            browserTabTitle = "$name · Live Node",
            terminalLog = "$ uname -a\nLinux $id 6.6.14-arm64 #1 SMP PREEMPT\n$ keepalive --enable\n[OK] Zero-Reload memory pin active",
            clipboardText = "cloudphone://$id",
            dialerNumber = "",
            callLogCsv = "System · Cloud phone provisioned with 0ms resume",
            virtualFilesData = "welcome.txt::Welcome to $name! Files here persist with zero reload.",
            uptimeMinutes = 1L,
            lastActiveEpochMs = now
        )
        dao.insertPhone(phone)
        prefs.setSelectedPhoneId(id)
        return phone
    }

    suspend fun deletePhone(phoneId: String) {
        dao.deletePhone(phoneId)
    }

    suspend fun captureSnapshot(phone: CloudPhoneInstance, label: String): PhoneSnapshot {
        val snap = PhoneSnapshot(
            id = "snap-${UUID.randomUUID().toString().take(8)}",
            phoneId = phone.id,
            phoneName = phone.name,
            label = label.ifBlank { "Snapshot · ${phone.name}" },
            activeAppId = phone.activeAppId,
            notesContent = phone.notesContent,
            browserUrl = phone.browserUrl,
            browserTabTitle = phone.browserTabTitle,
            terminalLog = phone.terminalLog,
            clipboardText = phone.clipboardText,
            installedAppsCsv = phone.installedAppsCsv,
            openAppsCsv = phone.openAppsCsv,
            virtualFilesData = phone.virtualFilesData,
            ramUsedMb = phone.ramUsedMb,
            createdAtEpochMs = System.currentTimeMillis()
        )
        dao.insertSnapshot(snap)
        return snap
    }

    suspend fun restoreSnapshot(snapshot: PhoneSnapshot, targetPhone: CloudPhoneInstance): CloudPhoneInstance {
        val restored = targetPhone.copy(
            activeAppId = snapshot.activeAppId,
            notesContent = snapshot.notesContent,
            browserUrl = snapshot.browserUrl,
            browserTabTitle = snapshot.browserTabTitle,
            terminalLog = snapshot.terminalLog,
            clipboardText = snapshot.clipboardText,
            installedAppsCsv = snapshot.installedAppsCsv,
            openAppsCsv = snapshot.openAppsCsv,
            virtualFilesData = snapshot.virtualFilesData,
            ramUsedMb = snapshot.ramUsedMb,
            isAwake = true,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        dao.updatePhone(restored)
        prefs.setSelectedPhoneId(restored.id)
        return restored
    }

    suspend fun deleteSnapshot(snapshotId: String) {
        dao.deleteSnapshot(snapshotId)
    }

    suspend fun setDarkTheme(enabled: Boolean) = prefs.setDarkTheme(enabled)
    suspend fun setAutoKeepAlive(enabled: Boolean) = prefs.setAutoKeepAlive(enabled)
    suspend fun setClipboardBridge(enabled: Boolean) = prefs.setClipboardBridge(enabled)
    suspend fun setHapticKeys(enabled: Boolean) = prefs.setHapticKeys(enabled)
    suspend fun setTargetFps(fps: Int) = prefs.setTargetFps(fps)

    companion object {
        fun encodeVirtualFiles(files: List<VirtualFile>): String {
            return files.joinToString("\n") { file ->
                val safeName = file.name.replace("::", "_").replace("\n", "")
                val safeContent = file.content.replace("\n", "\\n")
                "$safeName::$safeContent"
            }
        }
    }
}
