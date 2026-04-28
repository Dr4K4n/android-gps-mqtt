package de.schnitzelhoelle.androidgpsmqtt.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * BroadcastReceiver that starts location tracking on device boot.
 * TDD: Boot behavior tested before integration.
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Log.d(TAG, "Device booted, starting location tracking");
            startLocationService(context);
            startMqttService(context);
        } else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            // Also restart on app update
            Log.d(TAG, "App updated, starting location tracking");
            startLocationService(context);
            startMqttService(context);
        }
    }

    private void startLocationService(Context context) {
        Intent serviceIntent = new Intent(context, LocationService.class);
        serviceIntent.setAction("START");
        context.startService(serviceIntent);
        Log.d(TAG, "LocationService started");
    }

    private void startMqttService(Context context) {
        Intent serviceIntent = new Intent(context, MqttService.class);
        serviceIntent.setAction("CONNECT");
        context.startService(serviceIntent);
        Log.d(TAG, "MqttService started");
    }
}
