package com.zte.wifihacker.models

import com.zte.wifihacker.R
import java.io.Serializable

/**
 * Информация о доступной Wi-Fi сети.
 */
data class NetworkInfo(
    val bssid: String,
    val ssid: String,
    val signalLevel: Int,
    val frequency: Int,
    val security: String,
    val channel: Int
) : Serializable {
    
    fun isSecure(): Boolean = security.contains("WPA", ignoreCase = true) || 
                           security.contains("WPA2", ignoreCase = true) ||
                           security.contains("WPA3", ignoreCase = true)
    
    fun getSecurityIconResId(): Int {
        return when {
            security.contains("WPA3", ignoreCase = true) -> R.drawable.ic_security_wpa3
            security.contains("WPA2", ignoreCase = true) -> R.drawable.ic_security_wpa2
            security.contains("WPA", ignoreCase = true) -> R.drawable.ic_security_wpa
            else -> R.drawable.ic_security_open
        }
    }
}
