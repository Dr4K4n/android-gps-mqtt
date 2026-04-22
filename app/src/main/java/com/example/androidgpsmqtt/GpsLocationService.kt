package com.example.androidgpsmqtt

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

class GpsLocationService : Service() {

    companion object {
        private const val TAG = "GpsLocationService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "gps_tracker_channel"
        const val ACTION_START = "com.example.androidgpsmqtt.ACTION_START"
        const val ACTION_STOP = "com.example.androidgpsmqtt.ACTION_STOP"
        const val EXTRA_BROKER = "broker"
        const val EXTRA_PORT = "port"
        const val EXTRA_TOPIC = "topic"
        const val EXTRA_USERNAME = "username"
        const val EXTRA_PASSWORD = "password"
        const val EXTRA_INTERVAL = "interval"
    }

    private val fusedLocation by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private val mqttHelper = MqttHelper()
    private lateinit var configManager: ConfigManager
    private var locationCallback: LocationCallback? = null
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        configManager = ConfigManager(this)
        Log.d(TAG, "Service created")
        createNotificationChannel()
        setupMqttCallbacks()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTracking()
            ACTION_STOP -> stopTracking()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopTracking()
    }

    private fun setupMqttCallbacks() {
        mqttHelper.setOnStatusChange { status ->
            updateNotification(status)
        }
        mqttHelper.setOnPublish { msg ->
            Log.d(TAG, msg)
        }
    }

    private fun startTracking() {
        if (isRunning) return

        val config = configManager.load()
        isRunning = true

        startForeground(NOTIFICATION_ID, buildNotification("Connecting to MQTT..."))

        if (!mqttHelper.isConnected()) {
            mqttHelper.connect(config)
        }

        startLocationUpdates(config.intervalSeconds)
    }

    private fun stopTracking() {
        isRunning = false
        locationCallback?.let {
            fusedLocation.removeLocationUpdates(it)
            locationCallback = null
        }
        mqttHelper.disconnect()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startLocationUpdates(intervalSeconds: Int) {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e(TAG, "Location permission not granted")
            updateNotification("Permission denied")
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            (intervalSeconds * 1000).toLong()
        ).apply {
            setMinUpdateIntervalMillis((intervalSeconds * 500).toLong())
            setWaitForAccurateLocation(false)
        }.build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    handleLocation(location)
                }
            }
        }

        fusedLocation.requestLocationUpdates(
            request,
            locationCallback!!,
            Looper.getMainLooper()
        )

        Log.d(TAG, "Location updates started with ${intervalSeconds}s interval")
        updateNotification("Tracking — waiting for first fix")
    }

    private fun handleLocation(location: Location) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(System.currentTimeMillis())

        val json = JSONObject().apply {
            put("lat", location.latitude)
            put("lon", location.longitude)
            put("alt", location.altitude)
            put("acc", location.accuracy)
            put("ts", timestamp)
        }

        val locationStr = json.toString()
        Log.d(TAG, "Location: $locationStr")
        updateNotification("Lat: ${"%.4f".format(location.latitude)}, Lon: ${"%.4f".format(location.longitude)}")

        mqttHelper.publish(locationStr)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val notification = buildNotification(text)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
