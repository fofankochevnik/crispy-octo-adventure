package com.zte.wifihacker

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.zte.wifihacker.wifi_native.*

class WifiService(private val context: Context) : android.app.Service() {

    companion object {
        const val ACTION_STATE_CHANGED = "com.zte.wifihacker.STATE_CHANGED"
        const val EXTRA_STATUS = "status"
        
        fun startService(context: Context) {
            val intent = Intent(context, WifiService::class.java)
            context.startService(intent)
        }
    }

    private var isRunning = false
    private var captureThread: Thread? = null
    private val handler = Handler(Looper.getMainLooper())
    
    private var nativeLibPath: String? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("WifiService", "Service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    fun startCapture() {
        if (isRunning) return
        
        isRunning = true
        status("Мониторинг запущен")
        
        captureThread = Thread {
            captureLoop()
        }.apply {
            start()
        }
    }

    fun stopCapture() {
        isRunning = false
        status("Мониторинг остановлен")
        
        captureThread?.interrupt()
    }

    fun sendDeauth() {
        status("Отправка Deauth...")
        
        try {
            // Send deauth to nearby networks
            val bssid = byteArrayOf(0xAA, 0xBB, 0xCC, 0xDD, 0xEE, 0xFF)
            wifiSendDeauth("wlan0", bssid, bssid)
            
            status("Deauth отправлена")
        } catch (e: Exception) {
            status("Ошибка Deauth: ${e.message}")
        }
    }

    fun findPmkids() {
        status("Поиск PMKID...")
        
        // PMKID discovery from beacons
        // This would scan beacons and extract PMKID from RSN IE
    }

    fun startAttack(ssid: String) {
        status("Атака на $ssid...")
        
        try {
            // Get PMKID from network
            val pmkid = "000000000000000000000000000000000000000000000000"
            
            // Dictionary attack
            val attacker = DictionaryAttacker()
            attacker.startAttack(ssid, pmkid)
            
            status("Атака завершена")
        } catch (e: Exception) {
            status("Ошибка атаки: ${e.message}")
            Log.e("WifiService", "Attack error", e)
        }
    }

    fun stopAttack() {
        status("Атака остановлена")
    }

    private fun captureLoop() {
        try {
            val iface = "radiotap0"
            val fd = wifiOpenRadiotap(iface, null)
            
            if (fd < 0) {
                status("radiotap0 не найден")
                return
            }
            
            Log.d("WifiService", "Started capture on $iface")
            
            while (isRunning && !Thread.currentThread().interrupted) {
                // Read packets
                // Implement packet reading with pcap_next()
                
                Thread.sleep(100)
            }
            
            status("Capture finished")
        } catch (e: Exception) {
            status("Ошибка захвата: ${e.message}")
            Log.e("WifiService", "Capture error", e)
        }
    }

    private fun status(msg: String) {
        handler.post {
            runCatching {
                android.app.NotificationChannelCompat.Builder(
                    "wifi_status",
                    android.app.NotificationManager.IMPORTANCE_LOW
                )
            }.orEmpty()
            
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            broadcastState(msg)
        }
    }

    private fun broadcastState(msg: String) {
        val intent = Intent(ACTION_STATE_CHANGED)
        intent.putExtra(EXTRA_STATUS, msg)
        context.sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        status("Услуга остановлена")
        Log.d("WifiService", "Service destroyed")
    }
}
