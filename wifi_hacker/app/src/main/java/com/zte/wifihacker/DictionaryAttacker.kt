package com.zte.wifihacker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Словарная атака паролей.
 */
class DictionaryAttacker(private val context: Context) {
    
    companion object {
        private const val TAG = "DictionaryAttacker"
        const val PROGRESS_UPDATE = "com.zte.wifihacker.DICTIONARY.PROGRESS"
        const val ATTACK_COMPLETE = "com.zte.wifihacker.DICTIONARY.COMPLETE"
    }
    
    private var dictionary: List<String> = emptyList()
    private var isRunning = false
    private var progressHandler: Handler? = null
    private var receiver: BroadcastReceiver? = null
    private var attackThread: Thread? = null
    
    init {
        progressHandler = Handler(Looper.getMainLooper())
    }
    
    /**
     * Загрузка словаря по имени ресурса.
     */
    fun loadDictionary(resourceName: String): List<String> {
        return try {
            val words = mutableListOf<String>()
            val inputStream = context.assets.open(resourceName)
            
            java.io.BufferedReader(java.io.InputStreamReader(inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val cleaned = line?.trim()?.removeSurrounding("\"")?.removeSurrounding("'") ?: continue
                    if (cleaned.isNotEmpty()) {
                        words.add(cleaned.lowercase())
                    }
                }
            }
            dictionary = words
            words
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Загрузка списка слов.
     */
    fun setDictionary(words: List<String>) {
        dictionary = words
    }
    
    /**
     * Начало словарной атаки.
     */
    fun startAttack(ssid: String, pmkid: String) {
        if (isRunning) return
        
        if (dictionary.isEmpty()) {
            Log.w(TAG, "Словарь пуст")
            return
        }
        
        isRunning = true
        Log.d(TAG, "Запуск атаки на $ssid (${dictionary.size} слов)")
        
        attackThread?.interrupt()
        attackThread = Thread {
            performAttack(ssid, pmkid)
        }.apply {
            start()
        }
    }
    
    /**
     * Остановка атаки.
     */
    fun stopAttack() {
        isRunning = false
        attackThread?.interrupt()
    }
    
    /**
     * Проверка пароля по PMKID (демонстрация).
     */
    private fun performAttack(ssid: String, pmkid: String) {
        var matches = 0
        
        Log.d(TAG, "Начато сканирование словаря...")
        
        dictionary.forEachIndexed { index, pwd ->
            if (!isRunning) {
                Log.d(TAG, "Атака остановлена")
                return@forEachIndexed
            }
            
            if (index % 100 == 0) {
                val progress = ((index * 100) / dictionary.size).toInt()
                updateProgress(progress, "${progress}% завершено")
            }
            
            // Имитация проверки (в реальности здесь JNI вызов)
            // Check password against PMKID
            // if (checkPassword(ssid, pwd, pmkid)) {
            //     Log.d(TAG, "FOUND: $pwd")
            //     matches++
            // }
            
            // Демо-логика
            if (pwd.contains(ssid, ignoreCase = true)) {
                Log.d(TAG, "Match (demo): $pwd")
                matches++
            }
        }
        
        val finalMessage = "Атака завершена! Найдено: $matches"
        updateProgress(100, finalMessage)
        sendBroadcast(Intent(ATTACK_COMPLETE).apply {
            putExtra("message", finalMessage)
        })
        
        Log.d(TAG, finalMessage)
    }
    
    private fun updateProgress(progress: Int, message: String) {
        progressHandler?.post {
            sendProgressBroadcast(progress, message)
        }
    }
    
    private fun sendProgressBroadcast(progress: Int, message: String) {
        val intent = Intent(PROGRESS_UPDATE)
        intent.putExtra("progress", progress)
        intent.putExtra("message", message)
        context.sendBroadcast(intent)
    }
    
    private fun sendBroadcast(intent: Intent) {
        context.sendBroadcast(intent)
    }
    
    /**
     * Регистрация broadcast receiver.
     */
    fun registerReceiver(callback: (Int, String) -> Unit) {
        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    PROGRESS_UPDATE -> {
                        val progress = intent.getIntExtra("progress", 0)
                        val message = intent.getStringExtra("message") ?: ""
                        callback(progress, message)
                    }
                    ATTACK_COMPLETE -> {
                        val message = intent.getStringExtra("message") ?: ""
                        callback(100, message)
                    }
                }
            }
        }.apply {
            context.registerReceiver(this, IntentFilter().apply {
                addAction(PROGRESS_UPDATE)
                addAction(ATTACK_COMPLETE)
            })
        }
    }
    
    /**
     * Десрегистрация broadcast receiver.
     */
    fun unregisterReceiver() {
        receiver?.let {
            context.unregisterReceiver(it)
            receiver = null
        }
    }
}
