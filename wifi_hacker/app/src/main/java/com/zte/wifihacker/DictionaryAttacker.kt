package com.zte.wifihacker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.zte.wifihacker.wifi_native.*

/**
 * Словарная атака паролей
 */
class DictionaryAttacker(private val dictionaryLoader: DictionaryLoader, private val context: Context) {

    private var dictionary: List<String> = emptyList()
    private var attackThread: Thread? = null
    private var isRunning = false
    private var progressHandler: Handler? = null

    init {
        progressHandler = Handler(Looper.getMainLooper())
    }

    fun loadCommonDictionary(): List<String> {
        dictionary = dictionaryLoader.loadCommonDictionary()
        Log.d("DictionaryAttacker", "Загружено ${dictionary.size} паролей")
        return dictionary
    }

    fun loadCustomDictionary(filename: String): List<String> {
        dictionary = dictionaryLoader.loadCustomDictionary(filename)
        Log.d("DictionaryAttacker", "Загружено ${dictionary.size} паролей из $filename")
        return dictionary
    }

    fun startAttack(ssid: String, pmkid: String) {
        if (isRunning) return
        
        if (dictionary.isEmpty()) {
            dictionary = loadCommonDictionary()
        }

        if (dictionary.isEmpty()) {
            Log.w("DictionaryAttacker", "Словарь пуст")
            return
        }

        isRunning = true
        Log.d("DictionaryAttacker", "Запуск атаки на $ssid")

        attackThread = Thread {
            performAttack(ssid, pmkid)
        }.apply {
            start()
        }
    }

    fun stopAttack() {
        isRunning = false
    }

    private fun performAttack(ssid: String, pmkid: String) {
        var matches = 0

        Log.d("DictionaryAttacker", "Начато сканирование словаря...")
        Log.d("DictionaryAttacker", "Искомая сеть: $ssid")

        dictionary.forEachIndexed { index, pwd ->
            if (!isRunning) {
                Log.d("DictionaryAttacker", "Атака остановлена")
                return@forEachIndexed
            }

            // В реальном приложении здесь будет проверка пароля
            // Пока имитируем вывод
            if (index % 100 == 0) {
                val progress = ((index * 100) / dictionary.size).toInt()
                updateProgress(progress, "${progress}% завершено")
                Log.d("DictionaryAttacker", "Прогресс: $progress%")
            }

            // В будущем здесь будет JNI вызов для проверки PMKID
            // Check password against PMKID
            // if (pwd_matches_pmkid(ssid, pwd, pmkid)) {
            //     Log.d("DictionaryAttacker", "FOUND: $pwd")
            //     matches++
            //     // Отправить EAPOL packet с найденным паролем
            // }

            // Имитация поиска (для демонстрации)
            if (pwd.contains(ssid, ignoreCase = true)) {
                Log.d("DictionaryAttacker", "Match (demo): $pwd")
                matches++
            }
        }

        // Send completion broadcast
        updateProgress(100, "Атака завершена! Найдено: $matches")

        Log.d("DictionaryAttacker", "Атака завершена. Проверено: ${dictionary.size}, Найдено: $matches")
    }

    private fun updateProgress(progress: Int, message: String) {
        progressHandler?.post {
            val intent = Intent(PROGRESS_UPDATE)
            intent.putExtra("progress", progress)
            intent.putExtra("message", message)
            context.sendBroadcast(intent)
        }
    }

    companion object {
        const val PROGRESS_UPDATE = "com.zte.wifihacker.DICTIONARY.PROGRESS"
        const val ATTACK_COMPLETE = "com.zte.wifihacker.DICTIONARY.COMPLETE"
    }
}
