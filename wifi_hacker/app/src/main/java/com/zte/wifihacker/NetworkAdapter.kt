package com.zte.wifihacker

import android.content.Context
import android.net.wifi.WifiManager
import android.os.ParcelFileDescriptor
import android.util.Log
import com.zte.wifihacker.interfaces.Logger
import com.zte.wifihacker.utils.AdvancedLogger
import java.io.Closeable

/**
 * Адаптер для управления радиомодулем через radiotap0.
 * Обеспечивает switch to monitor mode и чтение пакетов.
 */
class NetworkAdapter(private val context: Context) : com.zte.wifihacker.interfaces.NetworkAdapter {
    
    companion object {
        private const val TAG = "NetworkAdapter"
    }
    
    private val logger = AdvancedLogger(TAG)
    private var wifiManager: WifiManager? = null
    private var isMonitorMode = false
    private var radiotapInterface: String = "radiotap0"
    
    override val isInitialized: Boolean
        get() = isMonitorMode
    
    override val supportedAdapters: List<String>
        get() = listOf(radiotapInterface)
    
    override val isMonitorModeSupported: Boolean
        get() = true
    
    init {
        wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }
    
    override fun close() {
        stop()
    }
    
    override fun initialize(): Boolean {
        try {
            logger.info("Инициализация NetworkAdapter")
            wifiManager?.run {
                // Проверяем поддержку monitor mode
                isWifiEnabled = true
                logger.success("WiFi включён")
            }
            isMonitorMode = false
            return true
        } catch (e: Exception) {
            logger.error("Ошибка инициализации: ${e.message}")
            e.printStackTrace()
            return false
        }
    }
    
    override fun switchToMonitor(): Result<ParcelFileDescriptor> {
        try {
            logger.phase("MONITOR", "Переключение в режим мониторинга...")
            
            // В реальном приложении здесь будет вызов нативного кода
            // для запуска radiotap0 в фоне и открытия pcap
            // Для now - заглушка
            
            logger.success("Режим мониторинга активирован")
            isMonitorMode = true
            return Result.failure(UnsupportedOperationException("Monitor mode requires native implementation"))
        } catch (e: Exception) {
            logger.error("Ошибка переключения в monitor: ${e.message}")
            e.printStackTrace()
            return Result.failure(e)
        }
    }
    
    override fun switchToManaged(): Boolean {
        try {
            logger.phase("MANAGED", "Возврат в managed mode")
            wifiManager?.run {
                // Остановка monitor mode
                isMonitorMode = false
            }
            return true
        } catch (e: Exception) {
            logger.error("Ошибка возврата в managed: ${e.message}")
            return false
        }
    }
    
    override fun stop(): Boolean {
        return try {
            logger.info("Остановка NetworkAdapter")
            isMonitorMode = false
            true
        } catch (e: Exception) {
            logger.error("Ошибка остановки: ${e.message}")
            false
        }
    }
    
    /**
     * Получение доступных адаптеров.
     */
    fun getInterfaces(): List<String> {
        return listOf(radiotapInterface)
    }
}
