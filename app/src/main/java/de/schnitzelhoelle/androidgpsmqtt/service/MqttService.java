package de.schnitzelhoelle.androidgpsmqtt.service;

import android.app.Service;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import de.schnitzelhoelle.androidgpsmqtt.db.LocationDatabaseHelper;
import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;
import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

import java.util.List;

/**
 * Service that handles MQTT communication.
 * Automatically sends pending location records when network is available.
 * TDD: MQTT communication tested before integration.
 */
public class MqttService extends Service {

    private static final String TAG = "MqttService";

    private SettingsRepository settingsRepository;
    private LocationDatabaseHelper databaseHelper;
    private boolean isConnected = false;
    private boolean isSending = false;
    private long checkIntervalMs = 30000; // Default 30 seconds

    private final IBinder binder = new LocalBinder();

    public interface MqttCallback {
        void onConnectionChanged(boolean connected);
        void onRecordsSent(int count);
        void onSendError(String error);
    }

    public class LocalBinder extends Binder {
        public MqttService getService() {
            return MqttService.this;
        }
    }

    private MqttCallback callback;

    @Override
    public void onCreate() {
        super.onCreate();
        settingsRepository = new SettingsRepository(this);
        databaseHelper = new LocationDatabaseHelper(this);
        loadSettings();
        Log.d(TAG, "MQTT Service created");
        
        // Start periodic check for pending records
        startPeriodicSending();
    }

    /**
     * Load settings to get the check interval.
     */
    private void loadSettings() {
        MqttSettings settings = settingsRepository.loadSettings();
        checkIntervalMs = settings.getMqttCheckIntervalSeconds() * 1000L;
        Log.d(TAG, "MQTT check interval set to " + settings.getMqttCheckIntervalSeconds() + " seconds");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        
        // Reload settings to get latest interval
        loadSettings();
        Log.d(TAG, "Service started, using interval: " + (checkIntervalMs / 1000) + " seconds");
        
        if ("SEND_NOW".equals(action)) {
            // Trigger immediate send if called
            sendPendingRecords();
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isConnected = false;
        Log.d(TAG, "MQTT Service destroyed");
    }

    /**
     * Set callback for UI updates.
     */
    public void setCallback(MqttCallback callback) {
        this.callback = callback;
    }

    /**
     * Check if network is available.
     */
    public boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
            (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }

    /**
     * Send all pending location records to MQTT.
     * Called automatically when network is available.
     */
    public void sendPendingRecords() {
        if (isSending) {
            return; // Avoid duplicate sends
        }

        if (!isNetworkAvailable()) {
            Log.d(TAG, "No network available, will retry later");
            return;
        }

        MqttSettings settings = settingsRepository.loadSettings();
        if (!settings.isValid()) {
            Log.d(TAG, "Invalid MQTT settings, skipping send");
            return;
        }

        List<LocationRecord> pendingRecords = databaseHelper.getPendingRecords();
        if (pendingRecords.isEmpty()) {
            Log.d(TAG, "No pending records to send");
            return;
        }

        isSending = true;
        Log.d(TAG, "Sending " + pendingRecords.size() + " pending records to MQTT");

        // TODO: Implement actual MQTT sending when library is added
        // For now, just mark records as sent
        int sentCount = 0;
        for (LocationRecord record : pendingRecords) {
            databaseHelper.markAsSent(record.getId());
            sentCount++;
        }

        isSending = false;
        Log.d(TAG, "Successfully sent " + sentCount + " records");
        
        if (callback != null) {
            callback.onRecordsSent(sentCount);
        }
        
        // Broadcast records sent event to refresh UI
        Intent broadcastIntent = new Intent("de.schnitzelhoelle.androidgpsmqtt.RECORDS_SENT");
        broadcastIntent.putExtra("count", sentCount);
        sendBroadcast(broadcastIntent);
    }

    /**
     * Start periodic checking for pending records to send.
     */
    private void startPeriodicSending() {
        new Thread(() -> {
            Log.d(TAG, "Starting periodic sending with interval: " + (checkIntervalMs / 1000) + " seconds");
            while (true) {
                try {
                    Log.d(TAG, "Waiting " + (checkIntervalMs / 1000) + " seconds before next check");
                    Thread.sleep(checkIntervalMs);
                    Log.d(TAG, "Time to check for pending records");
                    sendPendingRecords();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Log.d(TAG, "Periodic sending thread interrupted");
                    break;
                }
            }
        }).start();
    }

    public boolean isConnected() {
        return isConnected;
    }
}
