package de.schnitzelhoelle.androidgpsmqtt.ui;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import de.schnitzelhoelle.androidgpsmqtt.R;
import de.schnitzelhoelle.androidgpsmqtt.adapter.LocationRecordAdapter;
import de.schnitzelhoelle.androidgpsmqtt.db.LocationDatabaseHelper;
import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;
import de.schnitzelhoelle.androidgpsmqtt.service.LocationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Activity displaying the last 10 location records.
 * TDD: Main screen behavior tested before implementation.
 */
public class MainActivity extends Activity implements
        AdapterView.OnItemClickListener {

    private static final int MAX_RECORDS = 10;
    private static final int PERMISSION_REQUEST_CODE = 1001;

    // Permission constants
    private static final String[] LOCATION_PERMISSIONS = {
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    };

    // UI Elements
    private Button btnStartStop;
    private Button btnSettings;
    private Button btnGrantPermissions;
    private TextView tvStatus;
    private TextView tvMissingPermissions;
    private ListView lvRecords;
    private TextView tvEmptyState;
    private LinearLayout llPermissionWarning;

    // Adapter and Database
    private LocationRecordAdapter adapter;
    private LocationDatabaseHelper databaseHelper;

    // Services
    private LocationService locationService;
    private boolean locationServiceBound = false;

    // Permission tracking
    private boolean permissionsGranted = false;

    // Settings repository for dark mode
    private SettingsRepository settingsRepository;

    // BroadcastReceiver to listen for location saved events
    private BroadcastReceiver locationSavedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("de.schnitzelhoelle.androidgpsmqtt.LOCATION_SAVED".equals(intent.getAction())) {
                refreshRecords();
            }
        }
    };

    // BroadcastReceiver to listen for records sent events
    private BroadcastReceiver recordsSentReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("de.schnitzelhoelle.androidgpsmqtt.RECORDS_SENT".equals(intent.getAction())) {
                int count = intent.getIntExtra("count", 0);
                if (count > 0) {
                    Toast.makeText(MainActivity.this, count + " records sent to MQTT", Toast.LENGTH_SHORT).show();
                }
                refreshRecords();
            }
        }
    };

    private ServiceConnection locationServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LocationService.LocalBinder binder = (LocationService.LocalBinder) service;
            locationService = binder.getService();
            locationServiceBound = true;
            updateStatus();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            locationServiceBound = false;
            locationService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dark mode theme before super.onCreate()
        applyDarkModeTheme();
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        databaseHelper = new LocationDatabaseHelper(this);
        settingsRepository = new SettingsRepository(this);
        setupAdapter();
        setupClickListeners();
        setupListView();
        checkPermissions();
    }

    /**
     * Apply dark mode theme based on user preference and system settings.
     */
    private void applyDarkModeTheme() {
        // Get user's dark mode preference
        String darkModePreference = getDarkModePreference();
        boolean isDarkMode = false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ (API 29+) - can use system dark mode
            if (SettingsRepository.DARK_MODE_ON.equals(darkModePreference)) {
                isDarkMode = true;
            } else if (SettingsRepository.DARK_MODE_OFF.equals(darkModePreference)) {
                isDarkMode = false;
            } else {
                // System default - check if system is in dark mode
                int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                isDarkMode = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
            }
        } else {
            // Android 9 and below - only manual dark mode
            isDarkMode = SettingsRepository.DARK_MODE_ON.equals(darkModePreference);
        }

        // Apply dark theme if needed
        if (isDarkMode) {
            setTheme(R.style.AppTheme_Dark);
        }
    }

    /**
     * Get the user's dark mode preference from saved settings.
     */
    private String getDarkModePreference() {
        try {
            SettingsRepository repo = new SettingsRepository(this);
            return repo.getDarkModePreference();
        } catch (Exception e) {
            return SettingsRepository.DARK_MODE_DEFAULT;
        }
    }

    private void initViews() {
        btnStartStop = findViewById(R.id.btnStartStop);
        btnSettings = findViewById(R.id.btnSettings);
        btnGrantPermissions = findViewById(R.id.btnGrantPermissions);
        tvStatus = findViewById(R.id.tvStatus);
        tvMissingPermissions = findViewById(R.id.tvMissingPermissions);
        lvRecords = findViewById(R.id.lvLocationRecords);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        llPermissionWarning = findViewById(R.id.llPermissionWarning);
    }

    private void setupAdapter() {
        adapter = new LocationRecordAdapter(this, null);
        lvRecords.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnStartStop.setOnClickListener(v -> toggleLocationTracking());
        btnSettings.setOnClickListener(v -> openSettings());
        btnGrantPermissions.setOnClickListener(v -> requestPermissions());
    }

    private void setupListView() {
        lvRecords.setOnItemClickListener(this);
    }

    /**
     * Check if location permissions are granted.
     */
    private void checkPermissions() {
        permissionsGranted = checkLocationPermissions();
        updatePermissionUI();
    }

    /**
     * Check if location permissions are granted.
     */
    private boolean checkLocationPermissions() {
        boolean fineLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED;
        boolean coarseLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED;
        return fineLocation && coarseLocation;
    }

    /**
     * Request location permissions from user.
     */
    private void requestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                permissionsToRequest.toArray(new String[0]),
                PERMISSION_REQUEST_CODE);
        }
    }

    /**
     * Handle permission request result.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            
            permissionsGranted = allGranted;
            updatePermissionUI();
            
            if (allGranted) {
                Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permissions are required for GPS tracking", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Update the permission warning UI based on permission status.
     */
    private void updatePermissionUI() {
        if (permissionsGranted) {
            llPermissionWarning.setVisibility(View.GONE);
            btnStartStop.setEnabled(true);
        } else {
            llPermissionWarning.setVisibility(View.VISIBLE);
            btnStartStop.setEnabled(false);
            
            // Build list of missing permissions
            List<String> missingPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add("Fine Location (GPS)");
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add("Coarse Location (Network)");
            }
            
            String missingText = "Missing: " + String.join(", ", missingPermissions);
            tvMissingPermissions.setText(missingText);
        }
    }

    /**
     * Start or stop location tracking based on current state.
     * Requests permissions if not already granted.
     */
    private void toggleLocationTracking() {
        // Check and request permissions if needed
        if (!permissionsGranted) {
            requestPermissions();
            return;
        }

        if (!locationServiceBound) {
            bindToLocationService();
        }

        if (locationService != null) {
            if (locationService.isCurrentlyTracking()) {
                // Stop GPS tracking first
                locationService.stopTracking();
                // Then stop foreground service (removes notification)
                locationService.stopForegroundService();
                btnStartStop.setText(R.string.start_tracking);
                Toast.makeText(this, R.string.location_tracking_stopped, Toast.LENGTH_SHORT).show();
            } else {
                // Start as foreground service FIRST (required for background tracking)
                locationService.startForegroundService();
                // Then start GPS tracking
                locationService.startTracking();
                btnStartStop.setText(R.string.stop_tracking);
                Toast.makeText(this, R.string.location_tracking_started, Toast.LENGTH_SHORT).show();
            }
            updateStatus();
        }
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void updateStatus() {
        if (locationService != null) {
            boolean isTracking = locationService.isCurrentlyTracking();
            int pendingCount = databaseHelper.getPendingCount();
            tvStatus.setText(String.format("Tracking: %s | Pending: %d",
                isTracking ? "Running" : "Stopped", pendingCount));
        }
    }

    private void refreshRecords() {
        List<LocationRecord> records = databaseHelper.getLastRecords(MAX_RECORDS);
        adapter.updateData(records);

        if (records.isEmpty()) {
            lvRecords.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            lvRecords.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
        updateStatus();
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        LocationRecord record = adapter.getItem(position);
        if (record != null) {
            Toast.makeText(this,
                String.format("Record #%d: %.6f, %.6f, Status: %s",
                    record.getId(), record.getLatitude(), record.getLongitude(), record.getStatus()),
                Toast.LENGTH_SHORT).show();
        }
    }

    // Service binding
    private void bindToLocationService() {
        Intent intent = new Intent(this, LocationService.class);
        bindService(intent, locationServiceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-check permissions when returning to activity
        checkPermissions();
        refreshRecords();
        // Register receiver for location saved events
        IntentFilter filter = new IntentFilter("de.schnitzelhoelle.androidgpsmqtt.LOCATION_SAVED");
        registerReceiver(locationSavedReceiver, filter);
        
        // Register receiver for records sent events
        IntentFilter recordsFilter = new IntentFilter("de.schnitzelhoelle.androidgpsmqtt.RECORDS_SENT");
        registerReceiver(recordsSentReceiver, recordsFilter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister receiver to prevent memory leaks
        try {
            unregisterReceiver(locationSavedReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver not registered
        }
        try {
            unregisterReceiver(recordsSentReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver not registered
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationServiceBound) {
            unbindService(locationServiceConnection);
            locationServiceBound = false;
        }
    }
}
