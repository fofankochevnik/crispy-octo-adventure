package com.zte.wifihacker.interfaces

import com.zte.wifihacker.models.Handshake

/**
 * Интерфейс для атак (PMKID, деоутх) и захвата рукопожатий.
 */
interface WifiAttacker {
    val isCapturing: Boolean
    val isAttacking: Boolean
    
    /**
     * Захват рукопожатия для BSSID.
     */
    fun captureHandshake(bssid: String): Boolean
    
    /**
     * PMKID атака.
     */
    fun pmkidAttack(ssid: String, pmkid: String): Boolean
    
    /**
     * Деаутх атака.
     */
    fun deauthAttack(bssid: String, ssid: String, interval: Int): Boolean
    
    /**
     * Получение последнего захваченного рукопожатия.
     */
    fun getLastHandshake(): Handshake?
    
    /**
     * Слушатель событий.
     */
    fun registerCallback(callback: (String) -> Unit)
    fun unregisterCallback(callback: (String) -> Unit)
}
