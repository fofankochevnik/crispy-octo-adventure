package com.zte.wifihacker.interfaces

import android.os.ParcelFileDescriptor
import java.io.Closeable

/**
 * Интерфейс для работы с радиомодулем.
 * Обеспечивает switch to monitor mode через radiotap0 и чтение пакетов.
 */
interface NetworkAdapter : Closeable {
    val isInitialized: Boolean
    val supportedAdapters: List<String>
    val isMonitorModeSupported: Boolean
    
    /**
     * Инициализация адаптера.
     */
    fun initialize(): Boolean
    
    /**
     * Переключение в режим мониторинга через radiotap0.
     * Возвращает ParcelFileDescriptor для чтения pcap.
     */
    fun switchToMonitor(): Result<ParcelFileDescriptor>
    
    /**
     * Возврат в managed mode.
     */
    fun switchToManaged(): Boolean
    
    /**
     * Остановка мониторинга.
     */
    fun stop(): Boolean
}
