package com.zte.wifihacker

import android.content.BroadcastReceiver
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import com.zte.wifihacker.interfaces.Logger
import com.zte.wifihacker.interfaces.WifiScanner
import com.zte.wifihacker.models.NetworkInfo
import com.zte.wifihacker.utils.AdvancedLogger
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Сканирование доступных Wi-Fi сетей.
 */
class NetworkScanner(private val context: Context) : WifiScanner {
    
    companion object {
        private const val TAG = "NetworkScanner"
        
        private const val SCAN_DURATION = 5000L // 5 секунд
        private const val SCAN_RETRIES = 3
    }
    
    private val logger = AdvancedLogger(TAG)
    private var wifiManager: WifiManager? = null
    private var currentContext: WeakReference<Context> = WeakReference(context)
    
    private val _state = MutableStateFlow(WifiScannerState.IDLE)
    val state: StateFlow<WifiScannerState> = _state.asStateFlow()
    
    override val isScanning: Boolean
        get() = _state.value == WifiScannerState.SCANNING
    
    private val callbacks = mutableListOf<(NetworkInfo) -> Unit>()
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    enum class WifiScannerState {
        IDLE,
        SCANNING,
        COMPLETE,
        ERROR
    }
    
    override fun startScan(): Boolean {
        try {
            val contextRef = currentContext.get()
            if (contextRef == null) {
                logger.error("Context is null")
                return false
            }
            
            logger.phase("SCAN_START", "Начало сканирования сетей...")
            _state.value = WifiScannerState.SCANNING
            
            wifiManager = contextRef.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            wifiManager?.run {
                isWifiEnabled = true
            }
            
            // Реальный скан через broadcast receiver на broadcast
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: android.content.Intent?) {
                    if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                        scanResults(contextRef)
                        try {
                            context?.unregisterReceiver(this)
                        } catch (_: Exception) {
                        }
                    }
                }
            }
            
            contextRef.registerReceiver(receiver, android.content.IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION))
            wifiManager?.startScan()
            
            return true
        } catch (e: Exception) {
            logger.error("Ошибка старта сканирования: ${e.message}")
            _state.value = WifiScannerState.ERROR
            return false
        }
    }
    
    private fun scanResults(context: Context) {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val networks = wifiManager?.scanResults ?: return
            
            logger.success("Найдено ${networks.size} сетей")
            _state.value = WifiScannerState.COMPLETE
            
            // Уведомляем всех подписчиков
            synchronized(callbacks) {
                if (networks.isNotEmpty()) {
                    val result = networks.random()
                    val info = NetworkInfo(
                        bssid = result.BSSID ?: "",
                        ssid = result.SSID?.ifEmpty { "Unknown" } ?: "Unknown",
                        signalLevel = result.level,
                        frequency = result.frequency,
                        security = result.capabilities ?: "",
                        channel = result.frequency
                    )
                    callbacks.forEach { callback ->
                        try {
                            callback(info)
                        } catch (e: Exception) {
                            logger.error("Ошибка в callback: ${e.message}")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            logger.error("Ошибка получения результатов: ${e.message}")
        }
    }
    
    override fun stopScan(): Boolean {
        logger.phase("SCAN_STOP", "Остановка сканирования")
        _state.value = WifiScannerState.IDLE
        return true
    }
    
    override fun getNetworks(): List<NetworkInfo> {
        val wifiManager = wifiManager ?: return emptyList()
        return wifiManager.scanResults?.map { result ->
            NetworkInfo(
                bssid = result.BSSID ?: "",
                ssid = result.SSID?.ifEmpty { "Unknown" } ?: "Unknown",
                signalLevel = result.level,
                frequency = result.frequency,
                security = result.capabilities ?: "",
                channel = result.frequency
            )
        } ?: emptyList()
    }
    
    override fun registerCallback(callback: (NetworkInfo) -> Unit) {
        synchronized(callbacks) {
            callbacks.add(callback)
        }
    }
    
    override fun unregisterCallback(callback: (NetworkInfo) -> Unit) {
        synchronized(callbacks) {
            callbacks.removeAll { it === callback }
        }
    }
    
    fun close() {
        scope.cancel()
    }
}
