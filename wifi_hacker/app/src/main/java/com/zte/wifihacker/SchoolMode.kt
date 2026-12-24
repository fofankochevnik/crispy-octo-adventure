package com.zte.wifihacker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.zte.wifihacker.databinding.ActivitySchoolBinding
import com.zte.wifihacker.interfaces.Logger
import com.zte.wifihacker.interfaces.WifiAttacker
import com.zte.wifihacker.models.NetworkInfo
import java.lang.ref.WeakReference

/**
 * Режим "Школа" - упрощённый интерфейс для быстрого взлома WPA-сетеи.
 */
class SchoolMode : AppCompatActivity(), Logger {
    
    companion object {
        private const val TAG = "SchoolMode"
    }
    
    private lateinit var binding: ActivitySchoolBinding
    private var networkAdapter: NetworkAdapter? = null
    private var wifiAttacker: WifiAttacker? = null
    
    private val targetNetworks = mutableListOf<NetworkInfo>()
    private val selectedNetworkIndex = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySchoolBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupRecyclerView()
        setupListeners()
        
        // Создаём backend-компоненты
        networkAdapter = NetworkAdapter(applicationContext)
        wifiAttacker = DictionaryAttacker(applicationContext)
        
        // Инициализируем сети
        networkAdapter?.initialize()
    }
    
    private fun setupUI() {
        // Скрываем прогресс бар по умолчанию
        binding.progressBar.visibility = android.view.View.GONE
        binding.scrollView.visibility = android.view.View.VISIBLE
        
        // Запрещаем back button пока не закончится работа
        onBackPressedDispatcher.addCallback(this) {
            if (wifiAttacker?.isCapturing == true) {
                Toast.makeText(this, "Завершите текущую атаку", Toast.LENGTH_SHORT).show()
                return@addCallback
            }
            finish()
        }
    }
    
    private fun setupRecyclerView() {
        binding.recyclerViewTargets.apply {
            layoutManager = LinearLayoutManager(this@SchoolMode)
            adapter = TargetNetworkAdapter(targetNetworks)
        }
    }
    
    private fun setupListeners() {
        binding.btnStart.setOnClickListener {
            startAttack()
        }
        
        binding.btnStop.setOnClickListener {
            stopAttack()
        }
    }
    
    private fun startAttack() {
        if (targetNetworks.isEmpty()) {
            Toast.makeText(this, "Выберите сеть", Toast.LENGTH_SHORT).show()
            return
        }
        
        val network = targetNetworks[selectedNetworkIndex]
        
        // Обновляем UI
        binding.btnStart.visibility = android.view.View.GONE
        binding.btnStop.visibility = android.view.View.VISIBLE
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.scrollView.visibility = android.view.View.GONE
        
        // Логирование
        log("Начало атаки: ${network.ssid} (${network.bssid})")
        
        // Запуск атаки
        startAttackProcess(network)
    }
    
    private fun stopAttack() {
        // Остановка
        wifiAttacker?.stopAttack()
        
        binding.btnStart.visibility = android.view.View.VISIBLE
        binding.btnStop.visibility = android.view.View.GONE
        binding.progressBar.visibility = android.view.View.GONE
        binding.scrollView.visibility = android.view.View.VISIBLE
        
        log("Атака остановлена")
    }
    
    private fun startAttackProcess(network: NetworkInfo) {
        // Здесь будет реализация реальной атаки
        // 1. Переключаем адаптер в monitor mode
        // 2. Сканируем сети
        // 3. Ищем handshake
        // 4. Атакуюем
        
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        
        object : Thread() {
            override fun run() {
                try {
                    // Имитация процесса (в реальности здесь будет настоящий алгоритм)
                    handler.post {
                        updateProgress(25, "Поиск сетей...")
                    }
                    
                    Thread.sleep(1000)
                    
                    handler.post {
                        updateProgress(50, "Захват handshake...")
                    }
                    
                    Thread.sleep(1000)
                    
                    handler.post {
                        updateProgress(75, "Расшифровка ключа...")
                    }
                    
                    Thread.sleep(1000)
                    
                    handler.post {
                        updateProgress(100, "Готово!")
                        log("Атака завершена успешно!")
                        
                        binding.btnStart.visibility = android.view.View.VISIBLE
                        binding.btnStop.visibility = android.view.View.GONE
                        binding.progressBar.visibility = android.view.View.GONE
                        binding.scrollView.visibility = android.view.View.VISIBLE
                    }
                } catch (e: Exception) {
                    log("Ошибка: ${e.message}")
                }
            }
        }.start()
    }
    
    private fun updateProgress(current: Int, status: String) {
        binding.progressBar2.progress = current
        binding.tvProgressStatus.text = status
    }
    
    override fun onLog(message: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            binding.tvLogText.text = "${binding.tvLogText.text ?: ""}\n$message"
        }
    }
    
    private fun log(message: String) {
        onLog(message)
    }
    
    override fun onBackPressed() {
        if (wifiAttacker?.isCapturing == true) {
            Toast.makeText(this, "Завершите текущую атаку", Toast.LENGTH_SHORT).show()
            return
        }
        super.onBackPressed()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        networkAdapter?.close()
        wifiAttacker?.close()
    }
}

/**
 * Adapter для списка целей в режиме Школа.
 */
class TargetNetworkAdapter(
    private val targets: List<NetworkInfo>
) : RecyclerView.Adapter<TargetNetworkAdapter.NetworkViewHolder>() {
    
    inner class NetworkViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val tvSsid: androidx.appcompat.widget.AppCompatTextView = itemView.findViewById(android.R.id.text1)
        val tvBssid: androidx.appcompat.widget.AppCompatTextView = itemView.findViewById(android.R.id.text2)
        val tvSignal: androidx.appcompat.widget.AppCompatTextView = itemView.findViewById(android.R.id.message)
    }
    
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): NetworkViewHolder {
        val view = android.view.LayoutInflater.from(parent.context).inflate(R.layout.item_network, parent, false)
        return NetworkViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: NetworkViewHolder, position: Int) {
        val network = targets[position]
        
        holder.tvSsid.text = network.ssid
        holder.tvBssid.text = network.bssid
        holder.tvSignal.text = "${network.signalLevel} dBm"
    }
    
    override fun getItemCount(): Int = targets.size
}
