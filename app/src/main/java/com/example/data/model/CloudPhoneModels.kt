package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloud_phones")
data class CloudPhoneInstance(
    @PrimaryKey val id: String,
    val name: String,
    val region: String,
    val androidVersion: String,
    val ramTotalGb: Int,
    val ramUsedMb: Int,
    val cpuCores: Int,
    val cpuUsagePercent: Int,
    val pingMs: Int,
    val ipAddress: String,
    val keepAliveEnabled: Boolean,
    val isAwake: Boolean,
    val activeAppId: String,
    val openAppsCsv: String,
    val installedAppsCsv: String,
    val wallpaperStyle: String,
    val notesContent: String,
    val browserUrl: String,
    val browserTabTitle: String,
    val terminalLog: String,
    val clipboardText: String,
    val dialerNumber: String,
    val callLogCsv: String,
    val virtualFilesData: String,
    val uptimeMinutes: Long,
    val lastActiveEpochMs: Long
) {
    val openApps: List<String>
        get() = openAppsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val installedApps: List<String>
        get() = installedAppsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val virtualFiles: List<VirtualFile>
        get() = virtualFilesData.split("\n")
            .filter { it.contains("::") }
            .map { line ->
                val idx = line.indexOf("::")
                VirtualFile(
                    name = line.substring(0, idx),
                    content = line.substring(idx + 2).replace("\\n", "\n")
                )
            }

    val callHistory: List<String>
        get() = callLogCsv.split(";;").map { it.trim() }.filter { it.isNotEmpty() }
}

data class VirtualFile(
    val name: String,
    val content: String
)

@Entity(tableName = "phone_snapshots")
data class PhoneSnapshot(
    @PrimaryKey val id: String,
    val phoneId: String,
    val phoneName: String,
    val label: String,
    val activeAppId: String,
    val notesContent: String,
    val browserUrl: String,
    val browserTabTitle: String,
    val terminalLog: String,
    val clipboardText: String,
    val installedAppsCsv: String,
    val openAppsCsv: String,
    val virtualFilesData: String,
    val ramUsedMb: Int,
    val createdAtEpochMs: Long
)

data class VirtualAppCatalogItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val ramFootprintMb: Int,
    val isSystemCore: Boolean = false
)

object VirtualAppCatalog {
    val allApps: List<VirtualAppCatalogItem> = listOf(
        VirtualAppCatalogItem("notes", "Cloud Notes", "Zero-reload scratchpad", "Productivity", 64, true),
        VirtualAppCatalogItem("terminal", "Cloud Shell", "Persistent SSH & bash", "Developer", 92, true),
        VirtualAppCatalogItem("browser", "Relay Browser", "Warm-tab web inspector", "Internet", 240, true),
        VirtualAppCatalogItem("files", "Vault & Clip", "Virtual drive & clipboard", "Storage", 78, true),
        VirtualAppCatalogItem("dialer", "Cloud Voice", "VoIP dialer & SMS log", "Comms", 88, false),
        VirtualAppCatalogItem("monitor", "Node Pulse", "Live CPU, RAM & latency", "System", 52, true),
        VirtualAppCatalogItem("store", "Cloud Apps", "Install virtual apps", "System", 44, true)
    )

    fun titleFor(appId: String): String =
        if (appId.isEmpty()) "Home Launcher"
        else allApps.firstOrNull { it.id == appId }?.title ?: appId.replaceFirstChar { it.uppercase() }
}
