package com.example.androidgpsmqtt

import android.util.Log
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class MqttHelper : MqttCallback {

    companion object {
        private const val TAG = "MqttHelper"
    }

    private var client: MqttClient? = null
    private var isConnected = false
    private var onStatusChange: ((String) -> Unit)? = null
    private var onPublish: ((String) -> Unit)? = null

    fun setOnStatusChange(listener: (String) -> Unit) {
        onStatusChange = listener
    }

    fun setOnPublish(listener: (String) -> Unit) {
        onPublish = listener
    }

    fun connect(config: MqttConfig): Boolean {
        try {
            val serverUri = "${config.broker}:${config.port}"
            val clientId = "android-gps-${System.currentTimeMillis()}"

            client = MqttClient(serverUri, clientId, MemoryPersistence())

            val options = MqttConnectOptions().apply {
                isAutomaticReconnect = true
                isCleanSession = false
                connectionTimeout = 10
                if (config.username.isNotEmpty()) {
                    userName = config.username
                    password = config.password.toCharArray()
                }
            }

            onStatusChange?.invoke("Connecting to $serverUri...")
            client?.connect(options)

            return true
        } catch (e: Exception) {
            Log.e(TAG, "MQTT connect failed", e)
            onStatusChange?.invoke("Connect failed: ${e.message}")
            return false
        }
    }

    fun publish(locationJson: String) {
        try {
            val topic = ConfigManager.DEFAULT_TOPIC
            val payload = locationJson.toByteArray(charset("UTF-8"))
            val message = MqttMessage(payload)
            message.qos = 1
            message.isRetained = false

            client?.publish(topic, message)
            Log.d(TAG, "Published: $locationJson")
            onPublish?.invoke("Published to $topic")
        } catch (e: Exception) {
            Log.e(TAG, "MQTT publish failed", e)
            onStatusChange?.invoke("Publish failed: ${e.message}")
        }
    }

    fun disconnect() {
        try {
            client?.disconnect()
            client?.close()
            isConnected = false
            onStatusChange?.invoke("Disconnected")
        } catch (e: Exception) {
            Log.e(TAG, "MQTT disconnect failed", e)
        }
    }

    fun isConnected(): Boolean = isConnected

    override fun connectionLost(cause: Throwable?) {
        Log.w(TAG, "MQTT connection lost", cause)
        onStatusChange?.invoke("Connection lost — reconnecting...")
    }

    override fun messageArrived(topic: String?, message: MqttMessage?) {
        // Not expecting incoming messages
    }

    override fun deliveryComplete(token: IMqttDeliveryToken?) {
        // Pub/sub with QoS 1 — already acknowledged in publish()
    }
}
