package com.example.androidgpsmqtt

data class MqttConfig(
    val broker: String,
    val port: Int,
    val topic: String,
    val username: String,
    val password: String,
    val intervalSeconds: Int
)
