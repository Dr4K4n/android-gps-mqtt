package de.schnitzelhoelle.androidgpsmqtt.service;

import de.schnitzelhoelle.androidgpsmqtt.db.LocationDatabaseHelper;
import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;
import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.util.List;

/**
 * MQTT Client for sending location records.
 * TDD: MQTT communication tested before integration.
 */
public class MqttLocationClient implements MqttCallback {

    private MqttClientConnection mqttClient;
    private MqttConnectOptions connectOptions;
    private boolean isConnected = false;
    private SettingsRepository settingsRepository;
    private LocationDatabaseHelper databaseHelper;

    public interface Callback {
        void onConnectionChanged(boolean connected);
        void onRecordsSent(int count);
        void onSendError(String error);
    }

    private Callback callback;

    public MqttLocationClient(SettingsRepository settingsRepository, LocationDatabaseHelper databaseHelper) {
        this.settingsRepository = settingsRepository;
        this.databaseHelper = databaseHelper;
    }

    /**
     * Constructor that accepts a pre-created MqttClientConnection (for testing).
     */
    public MqttLocationClient(SettingsRepository settingsRepository, LocationDatabaseHelper databaseHelper, MqttClientConnection mqttClient) {
        this.settingsRepository = settingsRepository;
        this.databaseHelper = databaseHelper;
        this.mqttClient = mqttClient;
    }

    /**
     * Set callback for UI updates.
     */
    public void setCallback(Callback callback) {
        this.callback = callback;
    }

    /**
     * Connect to MQTT broker using saved settings.
     */
    public void connect() {
        MqttSettings settings = settingsRepository.loadSettings();

        if (!settings.isValid()) {
            if (callback != null) {
                callback.onSendError("Invalid MQTT settings");
            }
            return;
        }

        String serverUri = String.format("tcp://%s:%d", settings.getHost(), settings.getPort());
        String clientId = "LocationTracker_" + System.currentTimeMillis();

        try {
            if (mqttClient == null) {
                mqttClient = new MqttClientConnection(serverUri, clientId);
            }
            mqttClient.setCallback(this);

            connectOptions = new MqttConnectOptions();
            connectOptions.setCleanSession(true);
            connectOptions.setAutomaticReconnect(true);
            connectOptions.setConnectionTimeout(10);
            connectOptions.setKeepAliveInterval(60);

            if (settings.getUsername() != null && !settings.getUsername().isEmpty()) {
                connectOptions.setUserName(settings.getUsername());
                if (settings.getPassword() != null) {
                    connectOptions.setPassword(settings.getPassword().toCharArray());
                }
            }

            mqttClient.connect(connectOptions);
            isConnected = true;
            if (callback != null) {
                callback.onConnectionChanged(true);
            }
        } catch (MqttException e) {
            isConnected = false;
            if (callback != null) {
                callback.onConnectionChanged(false);
            }
        }
    }

    /**
     * Disconnect from MQTT broker.
     */
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
            }
        } catch (MqttException e) {
            // Ignore
        }
        isConnected = false;
    }

    /**
     * Send all pending location records to MQTT.
     */
    public void sendPendingRecords() {
        if (!isConnected) {
            connect();
            // In a real app, we would wait for connection
            // For testing, we'll try to connect and send
        }

        List<LocationRecord> pendingRecords = databaseHelper.getPendingRecords();
        if (pendingRecords.isEmpty()) {
            return;
        }

        MqttSettings settings = settingsRepository.loadSettings();
        String topic = settings.getTopic();

        int sentCount = 0;
        for (LocationRecord record : pendingRecords) {
            try {
                MqttMessage message = new MqttMessage(record.toMqttPayload().getBytes());
                message.setQos(1);
                mqttClient.publish(topic, message);
                databaseHelper.markAsSent(record.getId());
                sentCount++;
            } catch (MqttException e) {
                databaseHelper.markAsError(record.getId());
            }
        }

        if (sentCount > 0 && callback != null) {
            callback.onRecordsSent(sentCount);
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        isConnected = false;
        if (callback != null) {
            callback.onConnectionChanged(false);
        }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        // Not used for this application
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Not used for this application
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void close() {
        disconnect();
    }
}
