package com.zte.wifihacker

import android.util.Log

/**
 * Dictionary Password Attacker
 */
class DictionaryAttacker {
    
    private var dictionary: List<String> = emptyList()
    private var currentPassword: String = ""
    
    fun loadDictionary(file: String) {
        // Load passwords from file
        dictionary = readLines()
        Log.d("DictionaryAttacker", "Loaded ${dictionary.size} passwords")
    }
    
    fun startAttack(ssid: String, pmkid: String) {
        if (dictionary.isEmpty()) {
            Log.w("DictionaryAttacker", "Dictionary is empty")
            return
        }
        
        Log.d("DictionaryAttacker", "Starting attack on $ssid")
        
        // Send EAPOL packets with each password
        dictionary.forEach { pwd ->
            currentPassword = pwd
            sendEapol(ssid, pwd, pmkid)
        }
    }
    
    private fun sendEapol(ssid: String, pwd: String, pmkid: String) {
        // Send EAPOL packet with password
        // This would use JNI to call wifiSendEapol
    }
}
