package com.zte.wifihacker

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.zte.wifihacker.databinding.ActivityMainAdvancedBinding
import com.zte.wifihacker.databinding.ActivityMainBinding
import java.io.FileWriter
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainAdvancedBinding
    private lateinit var wifiService: WifiService
    private lateinit var logger: AdvancedLogger
    private lateinit var dictionaryLoader: DictionaryLoader
    private lateinit var networkAdapter: NetworkAdapter

    // WiFi Manager
    private val wifiManager: WifiManager by lazy {
        getSystemService(Context.WIFI_SERVICE) as WifiManager
    }

    // Tabs
    private lateinit var tabLayout: TabLayout

    // School Mode Controller
    private lateinit var schoolMode: SchoolMode
    
    // Network Scanner
    private lateinit var networkScanner: NetworkScanner

    // Logger
    private var liveLog: StringBuilder = StringBuilder()
    private val logHandler = Handler(Looper.getMainLooper())

    // Network list adapter
    private val scanResults = mutableListOf<SchoolMode.NetworkInfo>()
    private lateinit var networkAdapter: NetworkAdapter

    // Dictionary attacker for school mode
    private lateinit var dictionaryAttacker: DictionaryAttacker
    private var currentAttackTarget: SchoolMode.NetworkInfo? = null

    // Broadcast receiver for dictionary attack progress
    private var dictionaryAttackReceiver: BroadcastReceiver? = null

    // Delegation to subagents for complex tasks
    private val zipDesign = { description: String, prompt: String ->
        tools.subagent.zip_dev(description, prompt)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainAdvancedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        wifiService = WifiService(this)
        networkScanner = NetworkScanner()
        schoolMode = SchoolMode()
        dictionaryLoader = DictionaryLoader(this)
        logger = AdvancedLogger()

        // Initialize logger
        logger.initialize()

        // Setup RecyclerView adapter
        setupRecyclerView()

        // Setup tabs
        setupTabs()

        // Setup click listeners
        setupClickListeners()

        // Setup Broadcast Receiver
        setupBroadcastReceiver()

        // Initialize UI
        updateUIState()

        // Setup network adapter
        networkAdapter = NetworkAdapter(scanResults) { networkInfo ->
            startSchoolModeWithNetwork(networkInfo)
        }
        binding.recyclerViewNetworks.adapter = networkAdapter

        Toast.makeText(this, "WiFi Hacker - Школа Mode", Toast.LENGTH_SHORT).show()
        
        // Initialize DictionaryAttacker
        dictionaryAttacker = DictionaryAttacker(dictionaryLoader, this)
    }

    private fun setupRecyclerView() {
        binding.recyclerViewNetworks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity).apply {
                stackFromEnd = true
            }
            adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                    val view = layoutInflater.inflate(
                        com.zte.wifihacker.R.layout.item_network,
                        parent,
                        false
                    )
                    return NetworkViewHolder(view)
                }

                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                    (holder as NetworkViewHolder).bind(scanResults[position])
                }

                override fun getItemCount(): Int = scanResults.size
            }
        }
    }

    private fun setupTabs() {
        tabLayout = binding.tabLayout

        TabLayoutMediator(binding.tabLayout, binding.recyclerViewNetworks) { tab, tabPosition ->
            when (tabPosition) {
                0 -> tab.text = "Школа Mode"
                1 -> tab.text = "Настройки"
                2 -> tab.text = "Результаты"
            }
        }.attach()
    }

    private fun setupClickListeners() {
        // Tab 0: Школа Mode - Start button
        binding.btnStartSchool.setOnClickListener {
            if (schoolMode.isRunning) {
                binding.btnStartSchool.isEnabled = false
                binding.btnStopSchool.isEnabled = true
                schoolMode.stop()
            } else {
                binding.btnStartSchool.isEnabled = false
                binding.btnStopSchool.isEnabled = false
                startSchoolMode()
            }
        }

        // Tab 0: Школа Mode - Stop button
        binding.btnStopSchool.setOnClickListener {
            schoolMode.stop()
            updateUIState()
        }

        // Tab 1: Settings
        binding.btnApplySettings.setOnClickListener {
            saveSettings()
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
        }

        // Tab 2: Results - Export log
        binding.btnExportLog.setOnClickListener {
            val exportPath = logger.exportToFile()
            if (exportPath.isNotEmpty()) {
                Toast.makeText(this, "Экспорт: $exportPath", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Ошибка экспорта", Toast.LENGTH_SHORT).show()
            }
        }

        // Tab 2: Results - Clear log
        binding.btnClearLog.setOnClickListener {
            logger.clearLogs()
            liveLog.setLength(0)
            binding.etLiveLog.text = ""
            Toast.makeText(this, "Лог очищен", Toast.LENGTH_SHORT).show()
        }

        // Network scan button
        binding.btnScanNetworks.setOnClickListener {
            if (!networkScanner.isScanning) {
                startNetworkScan()
            } else {
                stopNetworkScan()
            }
        }

        // Manual phase control
        binding.btnPhaseDeauth.setOnClickListener {
            manualControlPhase(SchoolMode.Phase.DEAUTH)
        }

        binding.btnPhasePmkid.setOnClickListener {
            manualControlPhase(SchoolMode.Phase.PMKID)
        }

        binding.btnPhaseCrack.setOnClickListener {
            manualControlPhase(SchoolMode.Phase.DICTIONARY)
        }
    }

    private fun startSchoolMode() {
        // Get target network from scan results
        val targetNetwork = getBestTargetNetwork()
        
        if (targetNetwork == null) {
            Toast.makeText(this, "Выберите сеть для атаки", Toast.LENGTH_SHORT).show()
            return
        }

        logger.logPhase(SchoolMode.Phase.DEAUTH, "Starting deauth attack")
        schoolMode.start(targetNetwork)

        // Setup callbacks
        schoolMode.onPhaseChange = { phase, _ ->
            updatePhaseUI(phase)
        }

        schoolMode.onProgressUpdate = { phase, progress, phaseName ->
            updateProgressUI(phase, progress, phaseName)
        }

        schoolMode.onLog = { message ->
            addLiveLog(message)
        }

        schoolMode.onResult = { ssid, pmkid ->
            logger.logPmkidFound(ssid, pmkid)
            addLiveLog("PMKID found for: $ssid")
        }

        binding.btnStartSchool.isEnabled = false
        binding.btnStopSchool.isEnabled = true
        showCard(binding.cardSchoolMode, true)
        showCard(binding.cardLog, true)
    }

    private fun getBestTargetNetwork(): SchoolMode.NetworkInfo? {
        // Return first school network or best signal network
        val schoolNetworks = networkScanner.getSchoolNetworks()
        if (schoolNetworks.isNotEmpty()) {
            return schoolNetworks.first()
        }
        return networkScanner.getBestSignalNetwork()
    }

    private fun updatePhaseUI(phase: SchoolMode.Phase) {
        val phaseNames = mapOf(
            SchoolMode.Phase.DEAUTH to "Фаза 1/3: Деаут атака",
            SchoolMode.Phase.PMKID to "Фаза 2/3: PMKID обнаружение",
            SchoolMode.Phase.DICTIONARY to "Фаза 3/3: Dictionary attack"
        )
        binding.phaseStatusText.text = phaseNames[phase] ?: "Ожидание"

        // Update phase status colors
        binding.statusPhase1.text = if (phase == SchoolMode.Phase.DEAUTH) "🔄 Активно" else "⏸ Ожидание"
        binding.statusPhase2.text = if (phase == SchoolMode.Phase.PMKID) "🔄 Активно" else "⏸ Ожидание"
        binding.statusPhase3.text = if (phase == SchoolMode.Phase.DICTIONARY) "🔄 Активно" else "⏸ Ожидание"

        // Update progress bars
        binding.progressDeauth.progress = if (phase == SchoolMode.Phase.DEAUTH) 50 else 0
        binding.progressPmkid.progress = if (phase == SchoolMode.Phase.PMKID) 50 else 0
        binding.progressCrack.progress = if (phase == SchoolMode.Phase.DICTIONARY) 50 else 0

        // Show/hide circular progress
        val activePhase = when (phase) {
            SchoolMode.Phase.DEAUTH -> binding.progressPhase
            SchoolMode.Phase.PMKID -> binding.progressPhase
            SchoolMode.Phase.DICTIONARY -> binding.progressPhase
            else -> null
        }
        activePhase?.visibility = View.VISIBLE

        Log.d("MainActivity", "Phase updated to: $phase")
    }

    private fun updateProgressUI(phase: Int, progress: Int, phaseName: String) {
        when (phase) {
            0 -> binding.progressDeauth.progress = progress
            1 -> binding.progressPmkid.progress = progress
            2 -> binding.progressCrack.progress = progress
        }
        binding.progressBarPhase.progress = progress
        Log.d("MainActivity", "Progress: $phaseName - $progress%")
    }

    private fun startNetworkScan() {
        networkScanner.startScan()
        binding.btnStartScan.text = "Остановить сканирование"
        binding.statusText.text = "Сканирование сетей..."
        showCard(binding.cardNetworkList, true)
    }

    private fun stopNetworkScan() {
        networkScanner.stopScan()
        binding.btnStartScan.text = "Сканировать сети"
        binding.statusText.text = "Сканирование остановлено"
        showCard(binding.cardNetworkList, false)
    }

    private fun manualControlPhase(phase: SchoolMode.Phase) {
        when (phase) {
            SchoolMode.Phase.DEAUTH -> {
                startDeauthAttack()
            }
            SchoolMode.Phase.PMKID -> {
                findPmkids()
            }
            SchoolMode.Phase.DICTIONARY -> {
                startDictionaryAttack()
            }
        }
    }

    private fun startDeauthAttack() {
        val target = getBestTargetNetwork()
        schoolMode.start(target)
        schoolMode.getCurrentPhase().let { phase ->
            Log.d("MainActivity", "Starting deauth - Phase: $phase")
        }
    }

    private fun findPmkids() {
        val target = getBestTargetNetwork()
        schoolMode.start(target)
        Log.d("MainActivity", "Starting PMKID discovery")
    }

    private fun startDictionaryAttack() {
        val target = getBestTargetNetwork()
        if (target != null) {
            performDictionaryAttack(target)
        }
    }

    private fun performDictionaryAttack(network: SchoolMode.NetworkInfo) {
        currentAttackTarget = network
        Log.d("MainActivity", "Starting dictionary attack on: ${network.ssid}")
        
        // Stop current attack if running
        dictionaryAttacker.stopAttack()
        
        // Load and start dictionary attack
        dictionaryAttacker.loadCommonDictionary()
        dictionaryAttacker.startAttack(network.ssid, network.pmkid ?: "")
        
        // Update status
        binding.statusText.text = "Словарная атака: ${network.ssid}..."
    }

    private fun saveSettings() {
        val deauthTimeout = try {
            binding.etDeauthTimeout.text.toString().toLongOrNull() ?: SchoolMode.DEFAULT_DEAUTH_TIMEOUT
        } catch (e: Exception) {
            SchoolMode.DEFAULT_DEAUTH_TIMEOUT
        }

        val pmkidTimeout = try {
            binding.etPmkidTimeout.text.toString().toLongOrNull() ?: SchoolMode.DEFAULT_PMKID_TIMEOUT
        } catch (e: Exception) {
            SchoolMode.DEFAULT_PMKID_TIMEOUT
        }

        val crackTimeout = try {
            binding.etCrackTimeout.text.toString().toLongOrNull() ?: SchoolMode.DEFAULT_CRACK_TIMEOUT
        } catch (e: Exception) {
            SchoolMode.DEFAULT_CRACK_TIMEOUT
        }

        schoolMode.setConfiguration(
            deauthTimeout = deauthTimeout,
            pmkidTimeout = pmkidTimeout,
            crackTimeout = crackTimeout,
            autoStart = binding.checkAutoStart.isChecked,
            manualControl = binding.checkManualControl.isChecked
        )

        Log.d("MainActivity", "Settings saved")
    }

    private fun updateUIState() {
        val isRunning = schoolMode.isRunning

        binding.btnStartSchool.isEnabled = !isRunning
        binding.btnStopSchool.isEnabled = isRunning

        binding.cardSchoolMode.visibility = if (isRunning) View.VISIBLE else View.GONE
        binding.cardNetworkList.visibility = View.GONE
        binding.cardLog.visibility = View.VISIBLE

        // Update progress bars visibility
        binding.progressPhase.visibility = if (isRunning) View.VISIBLE else View.GONE
        binding.progressBarPhase.visibility = if (isRunning) View.VISIBLE else View.GONE

        // Update status
        when {
            isRunning -> {
                binding.statusText.text = schoolMode.getPhaseStatus()
                binding.statusPhase1.text = "🔄 Фаза 1/3: Деаут атака (Активно)"
                binding.statusPhase2.text = "⏸ Фаза 2/3: PMKID обнаружение (Ожидание)"
                binding.statusPhase3.text = "⏸ Фаза 3/3: Dictionary attack (Ожидание)"
            }
            else -> {
                binding.statusText.text = "Готов к работе"
                binding.statusPhase1.text = "⏸ Фаза 1/3: Деаут атака (Ожидание)"
                binding.statusPhase2.text = "⏸ Фаза 2/3: PMKID обнаружение (Ожидание)"
                binding.statusPhase3.text = "⏸ Фаза 3/3: Dictionary attack (Ожидание)"
            }
        }
    }

    private fun addLiveLog(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val logLine = "$timestamp - $message\n"
        
        synchronized(liveLog) {
            liveLog.append(logLine)
        }
        binding.etLiveLog.post {
            binding.etLiveLog.text = liveLog
        }
    }

    private fun showCard(card: View, visible: Boolean) {
        if (visible) {
            card.visibility = View.VISIBLE
        } else {
            card.visibility = View.GONE
        }
    }

    private fun requestPermissions() {
        val neededPermissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ).filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (neededPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(neededPermissions.toTypedArray())
        } else {
            startService()
        }
    }

    private fun startService() {
        // Start WiFi service in background
        wifiService.startCapture()
    }

    private fun setupBroadcastReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    WifiService.ACTION_STATE_CHANGED -> {
                        val status = intent.getStringExtra(WifiService.EXTRA_STATUS)
                        binding.statusText.text = status ?: "WiFi Hacker"
                    }
                    DictionaryAttacker.PROGRESS_UPDATE -> {
                        val progress = intent.getIntExtra("progress", 0)
                        val message = intent.getStringExtra("message") ?: ""
                        updateDictionaryAttackProgress(progress, message)
                    }
                    DictionaryAttacker.ATTACK_COMPLETE -> {
                        val matches = intent.getIntExtra("matches", 0)
                        currentAttackTarget?.let { network ->
                            networkAdapter.notifyPmkidFound(network.bssid)
                            binding.statusText.text = "Атака завершена! Найдено паролей: $matches"
                            addLiveLog("Атака завершена для ${network.ssid}. Найдено паролей: $matches")
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(WifiService.ACTION_STATE_CHANGED)
            addAction(DictionaryAttacker.PROGRESS_UPDATE)
            addAction(DictionaryAttacker.ATTACK_COMPLETE)
        }

        dictionaryAttackReceiver = receiver
        registerReceiver(receiver, filter)
    }

    // Dictionary attack progress update
    fun updateDictionaryAttackProgress(progress: Int, message: String = "") {
        binding.statusText.text = if (message.isEmpty()) "Словарная атака: ${currentAttackTarget?.ssid ?: ""} - $progress%"
        else "Словарная атака: ${currentAttackTarget?.ssid ?: ""} - $message"
    }

    fun onDictionaryAttackComplete(matches: Int) {
        currentAttackTarget?.let { network ->
            // Mark network as hacked
            networkAdapter.notifyPmkidFound(network.bssid)
            binding.statusText.text = "Атака завершена! Найдено паролей: $matches"
            addLiveLog("Атака завершена для ${network.ssid}. Найдено паролей: $matches")
        }
    }

    override fun onResume() {
        super.onResume()
        // Restore UI state
        updateUIState()
    }

    override fun onPause() {
        super.onPause()
        // Clean up
        logger.close()
    }

    override fun onDestroy() {
        super.onDestroy()
        schoolMode.stop()
        networkScanner.stopScan()
        dictionaryAttackReceiver?.let {
            unregisterReceiver(it)
            dictionaryAttackReceiver = null
        }
        logger.close()
        binding.recyclerViewNetworks.post {
            binding.recyclerViewNetworks.adapter?.notifyItemRangeRemoved(0, scanResults.size)
        }
    }

    class NetworkViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val tvSignal: android.widget.TextView = itemView.findViewById(R.id.tvSignal)
        private val tvSsid: android.widget.TextView = itemView.findViewById(R.id.tvSsid)
        private val tvChannel: android.widget.TextView = itemView.findViewById(R.id.tvChannel)
        private val tvBssid: android.widget.TextView = itemView.findViewById(R.id.tvBssid)
        private val tvStatus: android.widget.TextView = itemView.findViewById(R.id.tvStatus)
        private val btnAttack: android.widget.Button = itemView.findViewById(R.id.btnAttackNetwork)

        fun bind(networkInfo: SchoolMode.NetworkInfo) {
            tvSignal.text = networkInfo.getSignalString()
            tvSsid.text = networkInfo.ssid
            tvChannel.text = "Ch: ${networkInfo.channel}"
            tvBssid.text = networkInfo.bssid

            // Update status based on PMKID
            if (networkInfo.pmkid != null) {
                tvStatus.text = "✅ PMKID"
                tvStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_green_light))
            } else {
                tvStatus.text = "🔒"
                tvStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.darker_gray))
            }

            btnAttack.setOnClickListener {
                startSchoolModeWithNetwork(networkInfo)
            }
        }
    }

    private fun startSchoolModeWithNetwork(networkInfo: SchoolMode.NetworkInfo) {
        schoolMode.start(networkInfo)
        Toast.makeText(this, "Школа Mode запущен для: ${networkInfo.ssid}", Toast.LENGTH_SHORT).show()
    }
}
