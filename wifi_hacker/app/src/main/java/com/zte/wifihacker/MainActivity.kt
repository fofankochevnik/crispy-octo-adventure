package com.zte.wifihacker

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var wifiService: WifiService
    private lateinit var statusText: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnDeauth: Button
    private lateinit var btnCrack: Button
    private lateinit var btnPmkid: Button

    private var deauthHandler: Handler? = null
    private var deauthRunnable: Runnable? = null
    private var captureHandler: Handler? = null
    private var captureRunnable: Runnable? = null

    private val permissions = arrayOf(
        Manifest.permission.ROOT,
        Manifest.permission.ACCESS_WIFI_STATE,
        Manifest.permission.CHANGE_WIFI_STATE
    )

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startService()
        } else {
            statusText.text = "Недостаточно прав"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wifiService = WifiService(this)

        statusText = findViewById(R.id.statusText)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnDeauth = findViewById(R.id.btnDeauth)
        btnCrack = findViewById(R.id.btnCrack)
        btnPmkid = findViewById(R.id.btnPmkid)

        setupButtons()
        requestPermissions()
    }

    private fun requestPermissions() {
        val neededPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (neededPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(neededPermissions.toTypedArray())
        } else {
            startService()
        }
    }

    private fun setupButtons() {
        btnStart.setOnClickListener {
            if (wifiService.isRunning) {
                stopCapture()
            } else {
                startCapture()
            }
        }

        btnStop.setOnClickListener {
            stopCapture()
        }

        btnDeauth.setOnClickListener {
            startDeauth()
        }

        btnCrack.setOnClickListener {
            startCrack()
        }

        btnPmkid.setOnClickListener {
            startPmkid()
        }
    }

    private fun startCapture() {
        statusText.text = "Запуск мониторинга..."
        wifiService.startCapture()
    }

    private fun stopCapture() {
        wifiService.stopCapture()
        statusText.text = "Остановлено"
        stopDeauth()
        stopCrack()
    }

    private fun startDeauth() {
        stopDeauth()
        statusText.text = "Запуск Deauth атака..."
        
        deauthHandler = Handler(Looper.getMainLooper())
        deauthRunnable = Runnable {
            wifiService.sendDeauth()
            deauthHandler?.postDelayed(this, 2000L)
        }
        
        deauthHandler?.post(deauthRunnable!!)
    }

    private fun stopDeauth() {
        deauthRunnable?.let {
            deauthHandler?.removeCallbacks(it)
        }
    }

    private fun startCrack() {
        statusText.text = "Запуск dictionary attack..."
    }

    private fun stopCrack() {
        captureRunnable?.let {
            captureHandler?.removeCallbacks(it)
        }
    }

    private fun startPmkid() {
        statusText.text = "PMKID обнаружение..."
        wifiService.findPmkids()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopDeauth()
        stopCrack()
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiService.ACTION_STATE_CHANGED -> {
                    statusText.text = intent.getStringExtra(WifiService.EXTRA_STATUS)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter()
        filter.addAction(WifiService.ACTION_STATE_CHANGED)
        registerReceiver(receiver, filter)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }
}
