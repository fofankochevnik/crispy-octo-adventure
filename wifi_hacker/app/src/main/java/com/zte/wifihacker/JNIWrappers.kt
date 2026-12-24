package com.zte.wifihacker

import android.util.Log
import com.zte.wifihacker.wifi_native.*

/**
 * JNI Wrappers для native библиотеки
 */
object JNIWrappers {
    
    init {
        loadNativeLibrary()
    }
    
    private fun loadNativeLibrary() {
        try {
            System.loadLibrary("wifi_native")
            Log.d("JNIWrappers", "Native library loaded successfully")
        } catch (e: UnsatisfiedLinkError) {
            Log.e("JNIWrappers", "Failed to load libwifi_native.so", e)
        }
    }
    
    // Monitor mode functions
    external fun wifiEnableMonitor(iface: String, channel: Int, width: Int): Int
    external fun wifiDisableMonitor(iface: String, channel: Int, width: Int): Int
    external fun wifiOpenRadiotap(iface: String): Int
    
    // Frame injection functions
    external fun wifiSendProbeRequest(iface: String, ssid: String, channel: Int, bssid: ByteArray): Int
    external fun wifiSendDeauth(iface: String, targetBssid: ByteArray, srcBssid: ByteArray): Int
    
    // Handshake parsing
    external fun wifiCreateHandshake(): Long
    external fun wifiFreeHandshake(handle: Long): Unit
    external fun wifiParseHandshake(packets: Array<ByteArray>): wifi_handshake_t
    
    // Dictionary attack
    external fun wifiStartDictionaryAttack(ssid: String, pmkid: String, passwordList: String): Int
    
    // PCAP writer
    external fun wifiSaveHandshakes(filename: String, handshake: wifi_handshake_t): Int
}

// Native struct definitions for Java bindings
external interface wifi_handshake_t {
    val state: wifi_handshake_state_t
    val ssid: String
    val anonce: ByteArray
    val snonce: ByteArray
    val pmk: String?
    val keyVerified: Boolean
}

enum class wifi_handshake_state_t {
    NONE, DEAUTH_SENT, PACKET_1, PACKET_2, PACKET_3, PACKET_4, COMPLETE
}
