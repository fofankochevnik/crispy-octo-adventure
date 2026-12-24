package com.zte.wifihacker.interfaces

import com.zte.wifihacker.models.NetworkInfo

/**
 * Интерфейс для сканирования доступных сетей.
 */
interface WifiScanner {
    val isScanning: Boolean
    
    /**
     * Начало сканирования сетей.
     */
    fun startScan(): Boolean
    
    /**
     * Остановка сканирования.
     */
    fun stopScan(): Boolean
    
    /**
     * Получение результатов сканирования.
     */
    fun getNetworks(): List<NetworkInfo>
    
    /**
     * Слушатель обновлений.
     */
    fun registerCallback(callback: (NetworkInfo) -> Unit)
    fun unregisterCallback(callback: (NetworkInfo) -> Unit)
}
