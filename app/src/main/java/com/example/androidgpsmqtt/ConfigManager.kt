package com.example.androidgpsmqtt

import android.content.Context
import android.content.SharedPreferences

class ConfigManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "mqtt_config"
        const val KEY_BROKER = "broker"
        const val KEY_PORT = "port"
        const val KEY_TOPIC = "topic"
        const val KEY_USERNAME = "username"
        const val KEY_PASSWORD = "password"
        const val KEY_INTERVAL = "interval"
        const val DEFAULT_BROKER = "tcp://broker.example.com:1883"
        const val DEFAULT_PORT = 1883
        const val DEFAULT_TOPIC = "gps/track"
        const val DEFAULT_INTERVAL = 5
    }

    fun save(config: MqttConfig) {
        prefs.edit().apply {
            putString(KEY_BROKER, config.broker)
            putInt(KEY_PORT, config.port)
            putString(KEY_TOPIC, config.topic)
            putString(KEY_USERNAME, config.username)
            putString(KEY_PASSWORD, config.password)
            putInt(KEY_INTERVAL, config.intervalSeconds)
            apply()
        }
    }

    fun load(): MqttConfig {
        return MqttConfig(
            broker = prefs.getString(KEY_BROKER, DEFAULT_BROKER) ?: DEFAULT_BROKER,
            port = prefs.getInt(KEY_PORT, DEFAULT_PORT),
            topic = prefs.getString(KEY_TOPIC, DEFAULT_TOPIC) ?: DEFAULT_TOPIC,
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            password = prefs.getString(KEY_PASSWORD, "") ?: "",
            intervalSeconds = prefs.getInt(KEY_INTERVAL, DEFAULT_INTERVAL)
        )
    }
}
