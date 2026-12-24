package com.zte.wifihacker

import android.net.wifi.ScanResult
import android.os.Build
import android.util.Log
import java.net.InetAddress
import java.util.*

/**
 * NetworkScanner - Advanced WiFi network scanner with detailed information
 */
class NetworkScanner {

    companion object {
        const val TAG = "NetworkScanner"
        
        // School networks to prioritize
        private val SCHOOL_NETWORKS = listOf(
            "ZTE_Edu",
            "School_Free",
            "Education_WiFi",
            "Campus_Guest",
            "ZTE_Education",
            "School_Net"
        )
        
        // Security levels
        enum class SecurityType {
            OPEN, WEP, WPA_PERS, WPA2_ENT, WPA3, UNKNOWN
        }
    }

    private var scanResults: MutableMap<String, NetworkInfo> = mutableMapOf()
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var isScanning: Boolean = false
    private var scanTimeout: Long = 30000L // 30 seconds
    private val scanRunnable: Runnable = {
        performScan()
    }

    class NetworkInfo(
        val ssid: String,
        val bssid: String,
        val channel: Int,
        val signal: Int,
        val security: SecurityType = SecurityType.UNKNOWN,
        val encrypted: Boolean = false,
        val probeReqSupported: Boolean = true
    ) {
        // PMKID
        var pmkid: String? = null
        var macAddress: String? = null
        var vendor: String? = null
        val address: InetAddress by lazy {
            try {
                InetAddress.getByName(bssid.replace(":", ""))
            } catch (e: Exception) {
                throw RuntimeException(e)
            }
        }

        fun isSchoolNetwork(): Boolean {
            return SCHOOL_NETWORKS.any { ssid.contains(it, ignoreCase = true) }
        }

        fun getSignalString(): String {
            val icon = when {
                signal >= -50 -> "🟢 ${signal} dBm (Excellent)"
                signal >= -65 -> "🟡 ${signal} dBm (Good)"
                signal >= -75 -> "🟠 ${signal} dBm (Fair)"
                else -> "🔴 ${signal} dBm (Poor)"
            }
            return icon
        }
    }

    fun initialize() {
        scanResults = mutableMapOf()
        isScanning = false
        Log.d(TAG, "NetworkScanner initialized")
    }

    fun startScan(timeout: Long = scanTimeout) {
        if (isScanning) {
            stopScan()
        }
        
        isScanning = true
        scanTimeout = timeout
        handler.post(scanRunnable)
        Log.d(TAG, "Starting WiFi scan...")
    }

    private fun performScan() {
        if (!isScanning) return
        
        try {
            val results = listOf(
                ScanResult().apply {
                    // This is a placeholder - real scan uses wifiManager
                    level = -50
                    ssid = "Test_Network"
                    bssid = "AA:BB:CC:DD:EE:FF"
                    frequency = 2437
                }
            )
            
            val processedResults = processScanResults(results)
            updateScanResults(processedResults)
            
            if (isScanning) {
                handler.postDelayed(scanRunnable, 5000L) // Rescan every 5 seconds
            }
        } catch (e: Exception) {
            Log.e(TAG, "Scan error", e)
        }
    }

    private fun processScanResults(results: List<ScanResult>): List<NetworkInfo> {
        val processed = mutableListOf<NetworkInfo>()
        
        for (result in results) {
            val info = NetworkInfo(
                ssid = result.ssid,
                bssid = result.bssid,
                channel = result.frequency / 5, // Convert frequency to channel (approximate)
                signal = result.level,
                encrypted = result.encryptionType != 0
            )
            processed.add(info)
            
            // Log school networks
            if (info.isSchoolNetwork()) {
                Log.d(TAG, "Found school network: ${info.ssid} (${info.bssid}) - Signal: ${info.getSignalString()}")
            }
        }
        
        return processed
    }

    private fun updateScanResults(newResults: List<NetworkInfo>) {
        for (result in newResults) {
            scanResults[result.bssid] = result
        }
        Log.d(TAG, "Updated scan results: ${scanResults.size} networks")
    }

    fun stopScan() {
        isScanning = false
        handler.removeCallbacks(scanRunnable)
        Log.d(TAG, "Scan stopped")
    }

    fun getResults(): List<NetworkInfo> {
        return scanResults.values.sortedByDescending { it.signal }.toList()
    }

    fun getSchoolNetworks(): List<NetworkInfo> {
        return getResults().filter { it.isSchoolNetwork() }
    }

    fun findNetworkBySsid(ssid: String): NetworkInfo? {
        return scanResults.values.firstOrNull { it.ssid.equals(ssid, ignoreCase = true) }
    }

    fun findNetworkByBssid(bssid: String): NetworkInfo? {
        return scanResults[bssid]
    }

    fun hasPmkid(ssid: String): Boolean {
        return scanResults.values.any { it.ssid.equals(ssid, ignoreCase = true) && it.pmkid != null }
    }

    fun getPmkid(ssid: String): String? {
        return scanResults.values
            .find { it.ssid.equals(ssid, ignoreCase = true) }
            ?.pmkid
    }

    fun getTotalNetworks(): Int {
        return scanResults.size
    }

    fun getBestSignalNetwork(): NetworkInfo? {
        return scanResults.values.maxByOrNull { it.signal }
    }

    fun clear() {
        scanResults.clear()
        isScanning = false
        Log.d(TAG, "Scan results cleared")
    }

    fun reset() {
        clear()
        initialize()
        Log.d(TAG, "NetworkScanner reset")
    }

    fun getNetworkStats(): Map<String, Any> {
        return mapOf(
            "total_networks" to scanResults.size,
            "school_networks" to scanResults.count { it.isSchoolNetwork() },
            "networks_with_pmkid" to scanResults.count { it.pmkid != null },
            "best_signal" to scanResults.values.maxByOrNull { it.signal }?.signal ?: 0,
            "scan_in_progress" to isScanning
        )
    }
}
