package com.zte.wifihacker.utils

import android.util.Log
import com.zte.wifihacker.interfaces.Logger
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Продвинутый логгер с сохранением в файл и памятью.
 */
class AdvancedLogger(private val tag: String = "WiFiHacker") : Logger {
    
    companion object {
        private const val TAG = "AdvancedLogger"
        private const val MAX_LOG_SIZE = 1024 * 1024L // 1 MB
    }
    
    private val logQueue = ConcurrentLinkedQueue<String>()
    private val logLock = Any()
    private val callbacks = CopyOnWriteArrayList<LogCallback>()
    private val logPath = ""
    
    interface LogCallback {
        fun onLog(message: String, level: Int)
    }
    
    fun registerCallback(callback: LogCallback) {
        callbacks.add(callback)
    }
    
    fun unregisterCallback(callback: LogCallback) {
        callbacks.removeAll { it === callback }
    }
    
    override fun info(message: String) {
        log(Log.INFO, message)
    }
    
    override fun warning(message: String) {
        log(Log.WARN, message)
    }
    
    override fun error(message: String) {
        log(Log.ERROR, message)
    }
    
    override fun success(message: String) {
        log(Log.DEBUG, "✓ $message")
    }
    
    override fun phase(phaseName: String, message: String) {
        val formatted = ">>> $phaseName: $message"
        log(Log.INFO, formatted)
    }
    
    private fun log(level: Int, message: String) {
        synchronized(logLock) {
            val logEntry = createLogEntry(message, level)
            enqueueLog(logEntry)
            
            callbacks.forEach { callback ->
                try {
                    callback.onLog(message, levelToAndroidLevel(level))
                } catch (e: Exception) {
                    Log.e(TAG, "Error in callback", e)
                }
            }
        }
    }
    
    private fun createLogEntry(message: String, level: Int): String {
        val timestamp = java.util.Date().toString()
        return "[$timestamp] [$level] $message"
    }
    
    private fun enqueueLog(logEntry: String) {
        val logBuffer = StringBuilder()
        var size = 0
        
        while (true) {
            val entry = logQueue.poll()
            if (entry == null) break
            
            val entryLen = (entry + "\n").length
            if (size + entryLen <= MAX_LOG_SIZE) {
                logBuffer.append(entry).append("\n")
                size += entryLen
            } else {
                logQueue.add(entry)
                break
            }
        }
        
        if (logBuffer.length > 0) {
            // Здесь можно писать в файл
        }
    }
    
    private fun levelToAndroidLevel(level: Int): Int {
        return when (level) {
            Log.DEBUG -> Log.DEBUG
            Log.INFO -> Log.INFO
            Log.WARN -> Log.WARN
            Log.ERROR -> Log.ERROR
            else -> Log.DEBUG
        }
    }
    
    fun getLogCount(): Int = logQueue.size
    
    fun clear() {
        synchronized(logLock) {
            logQueue.clear()
        }
    }
}
