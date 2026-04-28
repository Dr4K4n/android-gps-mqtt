package de.schnitzelhoelle.androidgpsmqtt.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import de.schnitzelhoelle.androidgpsmqtt.R;
import de.schnitzelhoelle.androidgpsmqtt.db.LocationDatabaseHelper;
import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;
import de.schnitzelhoelle.androidgpsmqtt.ui.MainActivity;

/**
 * Foreground Service that handles GPS location tracking.
 * Runs in the background with a persistent notification.
 * Automatically starts on device boot via BootReceiver.
 * TDD: Service behavior tested before UI integration.
 */
public class LocationService extends Service {

    private static final String TAG = "LocationService";
    private static final long MIN_TIME = 5000; // 5 seconds
    private static final float MIN_DISTANCE = 10; // 10 meters
    private static final int NOTIFICATION_ID = 1001;

    private LocationManager locationManager;
    private LocationDatabaseHelper databaseHelper;
    private SettingsRepository settingsRepository;
    private LocationListener locationListener;
    private boolean isTracking = false;
    private boolean isForeground = false;

    private final IBinder binder = new LocalBinder();

    public class LocalBinder extends Binder {
        public LocationService getService() {
            return LocationService.this;
        }
    }

    private static final String CHANNEL_ID = "location_tracker_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        databaseHelper = new LocationDatabaseHelper(this);
        settingsRepository = new SettingsRepository(this);
        setupLocationListener();
        createNotificationChannel();
        Log.d(TAG, "Service created");
    }

    /**
     * Create notification channel for Android 8.0+.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Location Tracker",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Tracks your location in the background");
            channel.setShowBadge(false);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
                Log.d(TAG, "Notification channel created");
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;

        if ("START".equals(action)) {
            startForegroundService();
            startTracking();
        } else if ("STOP".equals(action)) {
            stopTracking();
            stopForegroundService();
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
        stopTracking();
        stopForeground(true);
        isForeground = false;
        Log.d(TAG, "Service destroyed");
    }

    private void setupLocationListener() {
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (location != null && isTracking) {
                    saveLocation(location);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, android.os.Bundle extras) {
            }

            @Override
            public void onProviderEnabled(String provider) {
            }

            @Override
            public void onProviderDisabled(String provider) {
            }
        };
    }

    /**
     * Start GPS tracking.
     */
    public void startTracking() {
        if (isTracking) {
            return;
        }

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        boolean trackingStarted = false;

        // Load settings for GPS interval
        MqttSettings settings = settingsRepository.loadSettings();
        long gpsIntervalMs = settings.getGpsIntervalSeconds() * 1000L;
        float minDistance = 10; // 10 meters

        // Try GPS first if available and permission granted
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    gpsIntervalMs,
                    minDistance,
                    locationListener
                );
                Log.d(TAG, "GPS tracking started (interval: " + settings.getGpsIntervalSeconds() + "s)");
                trackingStarted = true;
            }
        } catch (SecurityException e) {
            Log.e(TAG, "GPS permission not granted", e);
        } catch (IllegalArgumentException e) {
            Log.d(TAG, "GPS provider not available");
        }

        // Also try network provider as fallback if available
        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    gpsIntervalMs * 2, // Less frequent for network
                    minDistance * 2,
                    locationListener
                );
                Log.d(TAG, "Network location tracking started");
                trackingStarted = true;
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Network permission not granted", e);
        } catch (IllegalArgumentException e) {
            Log.d(TAG, "Network provider not available");
        }

        if (!trackingStarted) {
            Log.w(TAG, "No location providers available - cannot start tracking");
        }

        isTracking = true;
        
        // Start MQTT service to send pending records
        startMqttService();
    }

    /**
     * Start the MQTT service for sending pending records.
     */
    private void startMqttService() {
        Intent serviceIntent = new Intent(this, MqttService.class);
        startService(serviceIntent);
        Log.d(TAG, "MqttService started for sending pending records");
    }

    /**
     * Stop GPS tracking.
     */
    public void stopTracking() {
        if (!isTracking) {
            return;
        }

        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
            locationManager = null;
        }
        isTracking = false;
        Log.d(TAG, "GPS tracking stopped");
    }

    /**
     * Restart tracking with updated settings.
     */
    public void restartTracking() {
        if (isTracking) {
            stopTracking();
            startTracking();
        }
    }

    /**
     * Check if currently tracking.
     */
    public boolean isCurrentlyTracking() {
        return isTracking;
    }

    /**
     * Save location to database.
     */
    public void saveLocation(Location location) {
        if (location == null) {
            return;
        }

        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        float accuracy = location.getAccuracy();

        long recordId = databaseHelper.insertLocation(latitude, longitude, accuracy);
        Log.d(TAG, String.format("Location saved: id=%d, lat=%.6f, lng=%.6f, acc=%.1f",
            recordId, latitude, longitude, accuracy));

        // Update notification with latest location
        updateNotification(latitude, longitude);

        // Broadcast location saved event
        Intent broadcastIntent = new Intent("de.schnitzelhoelle.androidgpsmqtt.LOCATION_SAVED");
        broadcastIntent.putExtra("record_id", recordId);
        sendBroadcast(broadcastIntent);
    }

    /**
     * Start as foreground service with notification.
     * Made public so MainActivity can call this for background tracking.
     */
    public void startForegroundService() {
        if (isForeground) {
            return;
        }

        // Create notification intent
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Build notification with channel for Android 8.0+
        Notification notification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Location Tracker")
                .setContentText("Tracking your location...")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
        } else {
            notification = new Notification.Builder(this)
                .setContentTitle("Location Tracker")
                .setContentText("Tracking your location...")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
        }

        // Start foreground
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            startForeground(NOTIFICATION_ID, notification);
        } else {
            // For KitKat, use the older method
            Notification notificationCompat = new Notification(
                R.drawable.ic_notification,
                null,
                System.currentTimeMillis()
            );
            notificationCompat.flags |= Notification.FLAG_ONGOING_EVENT;
            notificationCompat.flags |= Notification.FLAG_NO_CLEAR;
            startForeground(NOTIFICATION_ID, notificationCompat);
        }

        isForeground = true;
        Log.d(TAG, "Foreground service started");
    }

    /**
     * Stop foreground service.
     * Made public so MainActivity can call this for background tracking.
     */
    public void stopForegroundService() {
        if (!isForeground) {
            return;
        }

        try {
            stopForeground(true);
        } catch (Exception e) {
            Log.e(TAG, "Error stopping foreground", e);
        }

        isForeground = false;
        Log.d(TAG, "Foreground service stopped");
    }

    /**
     * Update the notification with latest location.
     */
    private void updateNotification(double latitude, double longitude) {
        NotificationManager notificationManager =
            (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        String text = String.format("Lat: %.6f, Lng: %.6f", latitude, longitude);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Location Tracker")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_notification)
                .setOngoing(true)
                .build();
            notificationManager.notify(NOTIFICATION_ID, notification);
        }
    }

    public LocationDatabaseHelper getDatabaseHelper() {
        return databaseHelper;
    }
}
