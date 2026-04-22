package com.example.androidgpsmqtt

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var configManager: ConfigManager
    private val mqttHelper = MqttHelper()

    private lateinit var etBroker: TextInputEditText
    private lateinit var etPort: TextInputEditText
    private lateinit var etTopic: TextInputEditText
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etInterval: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var btnStartStop: Button
    private lateinit var tvStatus: TextView

    private var isTracking = false

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            startService(Intent(this, GpsLocationService::class.java).apply {
                action = GpsLocationService.ACTION_START
            })
            isTracking = true
            updateUi()
        } else {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_LONG).show()
        }
    }

    private val backgroundLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startService(Intent(this, GpsLocationService::class.java).apply {
                action = GpsLocationService.ACTION_START
            })
            isTracking = true
            updateUi()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configManager = ConfigManager(this)
        setContentView(R.layout.activity_main)

        etBroker = findViewById(R.id.etBroker)
        etPort = findViewById(R.id.etPort)
        etTopic = findViewById(R.id.etTopic)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etInterval = findViewById(R.id.etInterval)
        btnSave = findViewById(R.id.btnSave)
        btnStartStop = findViewById(R.id.btnStartStop)
        tvStatus = findViewById(R.id.tvStatus)

        loadConfig()

        btnSave.setOnClickListener {
            saveConfig()
        }

        btnStartStop.setOnClickListener {
            if (isTracking) {
                stopTracking()
            } else {
                requestPermissionsAndStart()
            }
        }

        mqttHelper.setOnStatusChange { status ->
            runOnUiThread {
                tvStatus.text = status
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateUi()
    }

    private fun loadConfig() {
        val config = configManager.load()
        etBroker.setText(config.broker)
        etPort.setText(config.port.toString())
        etTopic.setText(config.topic)
        etUsername.setText(config.username)
        etPassword.setText(config.password)
        etInterval.setText(config.intervalSeconds.toString())
    }

    private fun saveConfig() {
        val broker = etBroker.text?.toString()?.trim() ?: ConfigManager.DEFAULT_BROKER
        val port = etPort.text?.toString()?.toIntOrNull() ?: ConfigManager.DEFAULT_PORT
        val topic = etTopic.text?.toString()?.trim() ?: ConfigManager.DEFAULT_TOPIC
        val username = etUsername.text?.toString()?.trim() ?: ""
        val password = etPassword.text?.toString()?.trim() ?: ""
        val interval = etInterval.text?.toString()?.toIntOrNull() ?: ConfigManager.DEFAULT_INTERVAL

        val config = MqttConfig(broker, port, topic, username, password, interval)
        configManager.save(config)

        Toast.makeText(this, "Config saved", Toast.LENGTH_SHORT).show()
    }

    private fun requestPermissionsAndStart() {
        val foregroundLocationRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

        if (foregroundLocationRequired) {
            // Android 14+ — need FOREGROUND_SERVICE_LOCATION permission
            if (checkSelfPermission(Manifest.permission.FOREGROUND_SERVICE) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS),
                    PERMISSION_CODE
                )
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.FOREGROUND_SERVICE, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS),
                    PERMISSION_CODE
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-13 — need fine location + background location for background tracking
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                backgroundLocationPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    PERMISSION_CODE
                )
            }
        } else {
            // Android 9 and below
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                PERMISSION_CODE
            )
        }
    }

    private fun stopTracking() {
        startService(Intent(this, GpsLocationService::class.java).apply {
            action = GpsLocationService.ACTION_STOP
        })
        isTracking = false
        updateUi()
    }

    private fun updateUi() {
        btnStartStop.text = if (isTracking) getString(R.string.btn_stop) else getString(R.string.btn_start)
        btnSave.isEnabled = !isTracking
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_CODE) {
            val fineGranted = grantResults.getOrNull(0) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (fineGranted) {
                startService(Intent(this, GpsLocationService::class.java).apply {
                    action = GpsLocationService.ACTION_START
                })
                isTracking = true
                updateUi()
            } else {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private const val PERMISSION_CODE = 1001
    }
}
