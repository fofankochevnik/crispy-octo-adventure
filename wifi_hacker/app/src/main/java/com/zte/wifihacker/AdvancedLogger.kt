package com.zte.wifihacker

import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * AdvancedLogger - Real-time detailed logging system for WiFi Hacker
 */
class AdvancedLogger {

    companion object {
        const val TAG = "WifiHackerLog"
        
        // Default log file
        const val LOG_FILE_NAME = "wifi_hacker.log"
        
        // Statistics counters
        private var totalPackets: Long = 0
        private var deauthPackets: Long = 0
        private var pmkidFound: Int = 0
        private var passwordsFound: Int = 0
        private var attackAttempts: Int = 0
        private var startTime: Long = System.currentTimeMillis()
    }

    private var logFile: FileWriter? = null
    private var writer: PrintWriter? = null
    private var isLogging: Boolean = false
    private val logQueue: MutableQueue<String> = ConcurrentLinkedQueue()

    fun initialize() {
        close()
        try {
            val logFile = File(System.getProperty("files.dir"), LOG_FILE_NAME)
            val fileWriter = FileWriter(logFile, true)
            val printWriter = PrintWriter(fileWriter)
            
            writer = printWriter
            this.logFile = fileWriter
            isLogging = true
            
            writeLog("=== WiFi Hacker Session Started ===", logLevel = "INFO")
            writeLog("Timestamp: ${getTimestamp()}", logLevel = "INFO")
            
            Log.d(TAG, "Logger initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Logger initialization error", e)
        }
    }

    fun log(message: String, logLevel: String = "LOG") {
        if (!isLogging) return
        
        val timestamp = getTimestamp()
        val logLine = "$timestamp [$logLevel] $message\n"
        
        // Write to file
        synchronized(logFile) {
            try {
                writer?.println(logLine.trim())
                writer?.flush()
            } catch (e: Exception) {
                Log.e(TAG, "Write error", e)
            }
        }
        
        // Also log to Android Log for real-time view
        when (logLevel) {
            "ERROR" -> Log.e(TAG, message)
            "WARN" -> Log.w(TAG, message)
            "DEBUG" -> Log.d(TAG, message)
            else -> Log.i(TAG, message)
        }
    }

    fun logPhase(phase: SchoolMode.Phase, detail: String) {
        val phaseNames = mapOf(
            SchoolMode.Phase.DEAUTH to "Фаза 1/3: Деаут атака",
            SchoolMode.Phase.PMKID to "Фаза 2/3: PMKID обнаружение",
            SchoolMode.Phase.DICTIONARY to "Фаза 3/3: Dictionary attack"
        )
        
        log("$phaseNames[phase.value] - $detail", "LOG")
    }

    fun logPacketSent(count: Int) {
        deauthPackets += count
        totalPackets++
        log("Packets sent: $totalPackets", "DEBUG")
    }

    fun logPmkidFound(ssid: String, pmkid: String) {
        pmkidFound++
        log("PMKID found: $ssid ($pmkid)", "SUCCESS")
    }

    fun logPasswordTest(ssid: String, password: String, result: String) {
        attackAttempts++
        if (result == "SUCCESS") {
            passwordsFound++
            log("✅ SUCCESS! Password: '$password' for network '$ssid'", "SUCCESS")
        } else {
            log("Testing '$password'... (no handshake)", "LOG")
        }
    }

    fun logAttackSent(target: String, type: String) {
        attackAttempts++
        log("Атака: $type для $target", "LOG")
    }

    fun logSessionStart(network: String?) {
        val networkInfo = network ?: "all networks"
        log("Session started - Target: $networkInfo", "INFO")
        startTime = System.currentTimeMillis()
    }

    fun logSessionStats(duration: Long) {
        val formattedDuration = formatDuration(duration)
        log("=== Session Statistics ===", "INFO")
        log("Duration: $formattedDuration", "INFO")
        log("Total packets: $totalPackets", "INFO")
        log("Deauth packets: $deauthPackets", "INFO")
        log("PMKIDs found: $pmkidFound", "INFO")
        log("Passwords found: $passwordsFound", "INFO")
        log("Attack attempts: $attackAttempts", "INFO")
    }

    fun logSchoolModeProgress(phase: SchoolMode.Phase, progress: Int, phaseName: String) {
        val phaseDisplay = when (phase) {
            SchoolMode.Phase.DEAUTH -> "Деаут атака"
            SchoolMode.Phase.PMKID -> "PMKID"
            SchoolMode.Phase.DICTIONARY -> "Dictionary"
            else -> "Unknown"
        }
        log("📊 Школа Mode: $phaseDisplay - $progress%", "LOG")
    }

    fun logExport(data: String) {
        log("📤 Exported: ${data.take(100)}...", "LOG")
    }

    fun formatDuration(ms: Long): String {
        return when {
            ms < 1000 -> "${ms} ms"
            ms < 60000 -> "${ms / 1000}s"
            ms < 3600000 -> "${ms / 60000}m ${ms % 60000 / 1000}s"
            else -> "${ms / 3600000}h ${ms % 3600000 / 60000}m"
        }
    }

    fun getStatistics(): Map<String, Any> {
        return mapOf(
            "total_packets" to totalPackets,
            "deauth_packets" to deauthPackets,
            "pmkid_found" to pmkidFound,
            "passwords_found" to passwordsFound,
            "attack_attempts" to attackAttempts,
            "duration_seconds" to (System.currentTimeMillis() - startTime) / 1000
        )
    }

    fun clearLogs() {
        close()
        try {
            val logFile = File(System.getProperty("files.dir"), LOG_FILE_NAME)
            if (logFile.exists()) {
                logFile.delete()
                Log.d(TAG, "Log file cleared")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing logs", e)
        }
        Log.d(TAG, "Live log cleared")
    }

    fun getLogContent(): String {
        try {
            val logFile = File(System.getProperty("files.dir"), LOG_FILE_NAME)
            return if (logFile.exists()) {
                logFile.readText()
            } else {
                ""
            }
        } catch (e: Exception) {
            return ""
        }
    }

    fun exportToFile(fileName: String? = null): String {
        val outputFile = File(System.getProperty("files.dir"), 
            fileName ?: "wifi_hacker_export_${System.currentTimeMillis()}.log")
        
        try {
            val content = getLogContent()
            outputFile.writeText(content)
            log("📤 Exported log to: ${outputFile.absolutePath}", "INFO")
            
            // Also copy to cache for easy access
            val cacheFile = File(System.getProperty("cache.dir"), 
                "wifi_hacker_${System.currentTimeMillis()}.log")
            if (outputFile.exists()) {
                copyFile(outputFile, cacheFile)
                return cacheFile.absolutePath
            }
        } catch (e: Exception) {
            Log.e(TAG, "Export error", e)
        }
        
        return ""
    }

    private fun copyFile(src: File, dst: File) {
        try {
            if (dst.exists()) dst.delete()
            val inStream = src.inputStream()
            val outStream = dst.outputStream()
            inStream.copyTo(outStream)
            outStream.close()
            inStream.close()
        } catch (e: Exception) {
            Log.e(TAG, "Copy file error", e)
        }
    }

    fun getLogCount(): Long {
        try {
            val logFile = File(System.getProperty("files.dir"), LOG_FILE_NAME)
            if (!logFile.exists()) return 0
            
            val content = logFile.readText()
            val lines = content.split("\n")
            return lines.size.toLong()
        } catch (e: Exception) {
            return 0
        }
    }

    fun close() {
        try {
            writer?.close()
            logFile?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Close error", e)
        }
        isLogging = false
    }

    private fun getTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Create formatted log line with timestamp and level
     */
    private fun writeLog(message: String, logLevel: String) {
        val timestamp = getTimestamp()
        val formattedLine = "[$timestamp] [$logLevel] $message"
        Log.d(TAG, formattedLine)
    }

    /**
     * Add message to queue for processing
     */
    private fun enqueueLog(message: String) {
        logQueue.add(message)
    }

    /**
     * Process queued logs
     */
    fun processQueue() {
        while (logQueue.isNotEmpty()) {
            val message = logQueue.poll()
            log(message)
        }
    }
}
