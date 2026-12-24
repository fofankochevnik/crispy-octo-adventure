package com.zte.wifihacker

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.zte.wifihacker.interfaces.Logger
import com.zte.wifihacker.utils.AdvancedLogger
import java.lang.ref.WeakReference

/**
 * Фон-сервис для долгоживущих операций (сканирование, атака).
 */
class WifiService : Service() {
    
    companion object {
        private const val TAG = "WifiService"
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "wifi_hacker_service"
        private const val NOTIFICATION_TITLE = "WiFi Hacker"
        private const val NOTIFICATION_TEXT = "Работает в фоновом режиме"

        fun startService(context: Context) {
            val intent = Intent(context, WifiService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
    
    private val logger = AdvancedLogger(TAG)
    private var context: WeakReference<Context>? = null
    private var isForeground = false
    
    override fun onCreate() {
        super.onCreate()
        logger.info("WifiService создан")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        context = WeakReference(this)
        
        logger.phase("SERVICE_START", "Сервис запущен")
        
        // Создаём notification channel (Android O+)
        createNotificationChannel()
        
        // Создаём и запускаем notification
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)
        
        isForeground = true
        logger.success("Сервис в foreground")
        
        return START_STICKY
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                NOTIFICATION_TITLE,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Уведомления от WiFi Hacker"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(NOTIFICATION_TITLE)
            .setContentText(NOTIFICATION_TEXT)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        logger.info("WifiService уничтожен")
        isForeground = false
    }
}
