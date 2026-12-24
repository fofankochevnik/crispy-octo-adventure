package com.zte.wifihacker

import android.util.Log
import com.zte.wifihacker.wifi_native.*

object WifiNative {
    
    init {
        loadNativeLibrary()
    }
    
    private fun loadNativeLibrary() {
        try {
            System.loadLibrary("wifi_native")
            Log.d("WifiNative", "Native library loaded")
        } catch (e: UnsatisfiedLinkError) {
            Log.e("WifiNative", "Failed to load native library", e)
        }
    }
}
