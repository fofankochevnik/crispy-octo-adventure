package com.zte.wifihacker.utils

/**
 * Константы приложения.
 */
object Constants {
    
    // Временные интервалы
    const val SCAN_INTERVAL_MS = 2000L
    const val DEAUTH_INTERVAL_MS = 1000L
    const val DEAUTH_MAX_INTERVAL_MS = 5000L
    
    // Размеры буферов
    const val MAX_LOG_ENTRIES = 1000
    const val MAX_PACKET_BUFFER = 100
    
    // UI таймауты
    const val SCAN_TIMEOUT_MS = 30000L
    const val ATTACK_TIMEOUT_MS = 60000L
    const val RECONNECT_TIMEOUT_MS = 10000L
    
    // API уровни
    const val MIN_API_FOR_MONITOR = 28
    
    // Форматы файлов
    const val HANDSHAKE_FILE_EXT = ".pcap"
    const val LOG_FILE_EXT = ".log"
    
    // Режимы
    const val MODE_BASIC = "basic"
    const val MODE_ADVANCED = "advanced"
    const val MODE_SCHOOL = "school"
    
    // Типы безопасности
    const val SECURITY_OPEN = "Open"
    const val SECURITY_WEP = "WEP"
    const val SECURITY_WPA = "WPA"
    const val SECURITY_WPA2 = "WPA2"
    const val SECURITY_WPA3 = "WPA3"
}
