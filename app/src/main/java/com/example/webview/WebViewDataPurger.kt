package com.example.webview

import android.content.Context
import com.example.data.PreferencesManager
import java.io.File

/**
 * Dọn sạch dữ liệu WebView trên đĩa TRƯỚC KHI Chromium WebView khởi tạo trong tiến trình.
 * Tuyệt đối không import android.webkit.* trong tệp này để tránh nạp libwebviewchromium sớm.
 */
object WebViewDataPurger {

    private val REPAIR_DIR_NAMES = setOf(
        "Cache", "Code Cache", "GPUCache", "GrShaderCache",
        "ShaderCache", "CacheStorage", "DawnCache", "DawnWebGPUCache",
        "Shared Dictionary", "Service Worker"
    )

    private val REPAIR_FILE_NAMES = setOf(
        "Network Persistent State",
        "TransportSecurity",
        "Trust Tokens", "Trust Tokens-journal",
        "Reporting and NEL", "Reporting and NEL-journal",
        "QuotaManager", "QuotaManager-journal",
        "Web Data", "Web Data-journal"
    )

    fun purgeOnAppStartIfNeeded(context: Context, prefs: PreferencesManager) {
        val pendingFullPurge = prefs.isPendingDiskWebPurge()
        val needsRepair = !prefs.isV1014RepairDone()
        if (!pendingFullPurge && !needsRepair) return

        runCatching {
            if (pendingFullPurge) {
                purgeFullDiskWebState(context)
                prefs.setPendingDiskWebPurge(false)
                prefs.setV1014RepairDone(true)
            } else {
                repairCorruptedNetworkState(context)
                if (prefs.getWebProfileEpoch() == 0) {
                    prefs.incrementWebProfileEpoch()
                }
                prefs.setV1014RepairDone(true)
            }
        }
    }

    private fun purgeFullDiskWebState(context: Context) {
        runCatching {
            context.cacheDir?.listFiles()?.forEach { child ->
                runCatching { child.deleteRecursively() }
            }
        }
        runCatching {
            context.codeCacheDir?.listFiles()?.forEach { child ->
                if (child.name.contains("webview", ignoreCase = true) ||
                    child.name in REPAIR_DIR_NAMES
                ) {
                    runCatching { child.deleteRecursively() }
                }
            }
        }
        val dataRoot = context.filesDir?.parentFile
        if (dataRoot != null && dataRoot.exists()) {
            dataRoot.listFiles()?.forEach { child ->
                if (child.isDirectory && child.name.startsWith("app_webview")) {
                    child.listFiles()?.forEach { inner ->
                        runCatching { inner.deleteRecursively() }
                    }
                } else if (child.isDirectory && child.name == "databases") {
                    child.listFiles()?.forEach { dbFile ->
                        if (dbFile.name.startsWith("webview", ignoreCase = true) ||
                            dbFile.name.startsWith("http_auth", ignoreCase = true)
                        ) {
                            runCatching { dbFile.deleteRecursively() }
                        }
                    }
                }
            }
        }
        runCatching {
            context.noBackupFilesDir?.listFiles()?.forEach { child ->
                if (child.isDirectory && child.name.startsWith("app_webview")) {
                    child.listFiles()?.forEach { inner ->
                        runCatching { inner.deleteRecursively() }
                    }
                }
            }
        }
    }

    private fun repairCorruptedNetworkState(context: Context) {
        runCatching {
            context.cacheDir?.listFiles()?.forEach { child ->
                runCatching { child.deleteRecursively() }
            }
        }
        val dataRoot = context.filesDir?.parentFile ?: return
        if (!dataRoot.exists()) return
        fun cleanDir(dir: File?) {
            if (dir == null || !dir.exists() || !dir.isDirectory) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                val name = child.name
                when {
                    child.isDirectory && name in REPAIR_DIR_NAMES ->
                        runCatching { child.deleteRecursively() }
                    child.isFile && name in REPAIR_FILE_NAMES ->
                        runCatching { child.delete() }
                    child.isDirectory -> cleanDir(child)
                }
            }
        }
        dataRoot.listFiles()?.forEach { child ->
            if (child.isDirectory && child.name.startsWith("app_webview")) {
                cleanDir(child)
            }
        }
    }
}
