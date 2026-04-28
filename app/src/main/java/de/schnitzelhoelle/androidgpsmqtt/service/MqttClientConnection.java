package de.schnitzelhoelle.androidgpsmqtt.service;

import org.eclipse.paho.client.mqttv3.*;

/**
 * Wrapper class for Eclipse Paho MQTT Client.
 * Provides a simpler interface for the core module.
 */
public class MqttClientConnection {

    private org.eclipse.paho.client.mqttv3.MqttClient client;

    public MqttClientConnection(String serverUri, String clientId) {
        try {
            client = new org.eclipse.paho.client.mqttv3.MqttClient(serverUri, clientId);
        } catch (MqttException e) {
            throw new RuntimeException("Failed to create MQTT client", e);
        }
    }

    public void setCallback(MqttCallback callback) {
        client.setCallback(callback);
    }

    public void connect(MqttConnectOptions options) throws MqttException {
        client.connect(options);
    }

    public void disconnect() throws MqttException {
        client.disconnect();
    }

    public void publish(String topic, MqttMessage message) throws MqttException {
        client.publish(topic, message);
    }

    public boolean isConnected() {
        return client.isConnected();
    }

    public void close() throws MqttException {
        client.close();
    }
}
