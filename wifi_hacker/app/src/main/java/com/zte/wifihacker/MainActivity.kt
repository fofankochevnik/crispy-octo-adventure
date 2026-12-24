package com.zte.wifihacker

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.zte.wifihacker.databinding.ActivityMainBinding
import com.zte.wifihacker.interfaces.NetworkAdapter
import com.zte.wifihacker.interfaces.Logger
import com.zte.wifihacker.interfaces.WifiScanner
import com.zte.wifihacker.models.NetworkInfo
import com.zte.wifihacker.utils.Constants
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

/**
 * Основная активити приложения.
 */
class MainActivity : AppCompatActivity(), Logger {
    
    companion object {
        private const val TAG = "MainActivity"
        private val MAIN_HANDLER = Handler(Looper.getMainLooper())
    }
    
    private lateinit var binding: ActivityMainBinding
    private var networkAdapter: NetworkAdapter? = null
    private var networkScanner: WifiScanner? = null
    private var isSchoolModeActive = false
    private var currentNetwork: NetworkInfo? = null
    private val networkCallback: (NetworkInfo) -> Unit = { onNetworkDetected(it) }
    
    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            startWifiScan()
        } else {
            Toast.makeText(this, "Недостаточно разрешений", Toast.LENGTH_SHORT).show()
        }
    }
    
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupRecyclerView()
        setupListeners()
        
        // Создаём сервис
        startWifiService()
    }
    
    override fun onResume() {
        super.onResume()
        checkPermissions()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        networkAdapter?.close()
        networkScanner?.unregisterCallback(networkCallback)
    }
    
    private fun setupUI() {
        // Material 3 темы
        setTheme(R.style.Theme_WiFiHacker)
        
        binding.recyclerViewNetworks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = NetworkAdapterRecyclerViewAdapter()
        }
        
        // Кнопка режима Школа
        binding.btnSchoolMode.setOnClickListener {
            if (isSchoolModeActive) {
                stopSchoolMode()
            } else {
                startSchoolMode()
            }
        }
    }
    
    private fun setupRecyclerView() {
        // Adapter уже создан
    }
    
    private fun setupListeners() {
        // Слушатели будут установлены позже
    }
    
    private fun startWifiService() {
        WifiService.startService(this)
    }
    
    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+
            permissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_WIFI_STATE,
                    Manifest.permission.CHANGE_WIFI_STATE,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        } else {
            // Android 9 и ниже
            permissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_WIFI_STATE,
                    Manifest.permission.CHANGE_WIFI_STATE,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    
    private fun startWifiScan() {
        if (networkScanner == null) {
            networkScanner = NetworkScanner(applicationContext)
        }
        
        networkScanner?.registerCallback(networkCallback)
        networkScanner?.startScan()
        
        updateProgress(true)
    }
    
    private fun stopWifiScan() {
        networkScanner?.stopScan()
        updateProgress(false)
    }
    
    private fun startSchoolMode() {
        isSchoolModeActive = true
        binding.btnSchoolMode.text = "Остановить режим Школа"
        
        // Здесь будет запуск SchoolMode activity
        // Для now - просто показываем toast
        Toast.makeText(this, "Режим Школа запущен", Toast.LENGTH_SHORT).show()
    }
    
    private fun stopSchoolMode() {
        isSchoolModeActive = false
        binding.btnSchoolMode.text = "Начать режим Школа"
    }
    
    // Callbacks
    
    override fun info(message: String) = onLog(message)
    override fun warning(message: String) = onLog("WARN: $message")
    override fun error(message: String) = onLog("ERROR: $message")
    override fun success(message: String) = onLog("OK: $message")
    override fun phase(phaseName: String, message: String) = onPhase(phaseName, message)

    fun onNetworkDetected(network: NetworkInfo) {
        updateNetworkList(network)
    }
    
    fun onLog(message: String) {
        MAIN_HANDLER.post {
            binding.tvStatus.text = "${binding.tvStatus.text}\n$message"
        }
    }
    
    fun onPhase(phase: String, message: String) {
        MAIN_HANDLER.post {
            binding.tvStatus.text = "${binding.tvStatus.text}\n>>> $phase: $message"
        }
    }
    
    fun onProgress(scanned: Int, total: Int, status: String) {
        MAIN_HANDLER.post {
            binding.tvStatus.text = "${binding.tvStatus.text}\nСканировано: $scanned/$total - $status"
        }
    }
    
    fun onResult(title: String, content: String) {
        MAIN_HANDLER.post {
            val message = "$title\n\n$content"
            binding.tvStatus.text = "${binding.tvStatus.text}\n$message"
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }
    
    private fun updateNetworkList(network: NetworkInfo) {
        val adapter = binding.recyclerViewNetworks.adapter as? NetworkAdapterRecyclerViewAdapter
        adapter?.addNetwork(network)
    }
    
    private fun updateProgress(isScanning: Boolean) {
        binding.btnScanNetworks.text = if (isScanning) "Стоп" else "Сканировать"
    }
}

/**
 * Adapter для RecyclerView сетей.
 */
class NetworkAdapterRecyclerViewAdapter : RecyclerView.Adapter<NetworkAdapterRecyclerViewAdapter.NetworkViewHolder>() {
    
    private val networks = mutableListOf<NetworkInfo>()
    
    inner class NetworkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSsid: androidx.appcompat.widget.AppCompatTextView = itemView.findViewById(R.id.tvSsid)
        val tvSignal: androidx.appcompat.widget.AppCompatTextView = itemView.findViewById(R.id.tvSignal)
        val ivSecurity: androidx.appcompat.widget.AppCompatImageView = itemView.findViewById(R.id.ivSecurity)
    }
    
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): NetworkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_network, parent, false)
        return NetworkViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: NetworkViewHolder, position: Int) {
        val network = networks[position]
        
        holder.tvSsid.text = network.ssid
        holder.tvSignal.text = "${network.signalLevel} dBm"
        
        val iconResId = when {
            network.security.contains("WPA3", ignoreCase = true) -> R.drawable.ic_security_wpa3
            network.security.contains("WPA2", ignoreCase = true) -> R.drawable.ic_security_wpa2
            network.security.contains("WPA", ignoreCase = true) -> R.drawable.ic_security_wpa
            else -> R.drawable.ic_security_open
        }
        holder.ivSecurity.setImageResource(iconResId)
    }
    
    override fun getItemCount(): Int = networks.size
    
    fun addNetwork(network: NetworkInfo) {
        networks.add(0, network)
        notifyDataSetChanged()
    }
}
