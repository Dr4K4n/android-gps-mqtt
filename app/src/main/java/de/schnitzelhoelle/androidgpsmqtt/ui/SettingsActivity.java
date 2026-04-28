package de.schnitzelhoelle.androidgpsmqtt.ui;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import de.schnitzelhoelle.androidgpsmqtt.R;
import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Settings Activity for configuring app settings.
 * TDD: Settings UI tested before integration.
 */
public class SettingsActivity extends Activity implements View.OnClickListener {

    // GPS Settings
    private EditText etGpsInterval;
    
    // MQTT Settings
    private EditText etMqttInterval;
    private EditText etHost;
    private EditText etPort;
    private EditText etTopic;
    private EditText etUsername;
    private EditText etPassword;
    private Button btnSave;
    private Button btnTest;
    private TextView tvConnectionStatus;

    // Dark Mode Settings
    private Spinner spinnerDarkMode;
    private TextView tvDarkModeSummary;

    private SettingsRepository settingsRepository;
    private boolean isTesting = false;

    public SettingsRepository getSettingsRepository() {
        return settingsRepository;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        settingsRepository = new SettingsRepository(this);
        loadSettings();
        setupClickListeners();
    }

    private void initViews() {
        etGpsInterval = findViewById(R.id.etGpsInterval);
        etMqttInterval = findViewById(R.id.etMqttInterval);
        etHost = findViewById(R.id.etMqttHost);
        etPort = findViewById(R.id.etMqttPort);
        etTopic = findViewById(R.id.etMqttTopic);
        etUsername = findViewById(R.id.etMqttUsername);
        etPassword = findViewById(R.id.etMqttPassword);
        btnSave = findViewById(R.id.btnSaveSettings);
        btnTest = findViewById(R.id.btnTestConnection);
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus);
        
        // Dark Mode Settings
        spinnerDarkMode = findViewById(R.id.spinnerDarkMode);
        tvDarkModeSummary = findViewById(R.id.tvDarkModeSummary);
        setupDarkModeSpinner();
    }

    /**
     * Setup the dark mode spinner with adapter and listener.
     */
    private void setupDarkModeSpinner() {
        // Create ArrayAdapter for dark mode options
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.dark_mode_entries, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDarkMode.setAdapter(adapter);

        // Set OnItemSelectedListener
        spinnerDarkMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] values = getResources().getStringArray(R.array.dark_mode_values);
                String selectedValue = values[position];
                updateDarkModeSummary(selectedValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    /**
     * Update the dark mode summary text based on selection.
     */
    private void updateDarkModeSummary(String value) {
        int summaryResId;
        switch (value) {
            case SettingsRepository.DARK_MODE_SYSTEM:
                summaryResId = R.string.dark_mode_summary_system;
                break;
            case SettingsRepository.DARK_MODE_OFF:
                summaryResId = R.string.dark_mode_summary_off;
                break;
            case SettingsRepository.DARK_MODE_ON:
                summaryResId = R.string.dark_mode_summary_on;
                break;
            default:
                summaryResId = R.string.dark_mode_summary_system;
                break;
        }
        tvDarkModeSummary.setText(summaryResId);
    }

    private void loadSettings() {
        MqttSettings settings = settingsRepository.loadSettings();
        etGpsInterval.setText(String.valueOf(settings.getGpsIntervalSeconds()));
        etMqttInterval.setText(String.valueOf(settings.getMqttCheckIntervalSeconds()));
        etHost.setText(settings.getHost());
        etPort.setText(String.valueOf(settings.getPort()));
        etTopic.setText(settings.getTopic());
        etUsername.setText(settings.getUsername());
        etPassword.setText(settings.getPassword());

        // Load dark mode preference
        String darkMode = settingsRepository.getDarkModePreference();
        String[] values = getResources().getStringArray(R.array.dark_mode_values);
        int position = 0; // Default to system
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(darkMode)) {
                position = i;
                break;
            }
        }
        spinnerDarkMode.setSelection(position);
        updateDarkModeSummary(darkMode);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(this);
        btnTest.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == btnSave) {
            saveSettings();
        } else if (v == btnTest) {
            testConnection();
        }
    }

    private void saveSettings() {
        // Validate GPS interval
        String gpsIntervalStr = etGpsInterval.getText().toString().trim();
        int gpsInterval = 5; // Default
        try {
            gpsInterval = Integer.parseInt(gpsIntervalStr);
            if (gpsInterval < 1 || gpsInterval > 3600) {
                etGpsInterval.setError("Must be 1-3600 seconds");
                etGpsInterval.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etGpsInterval.setError("Invalid number");
            etGpsInterval.requestFocus();
            return;
        }

        // Validate MQTT interval
        String mqttIntervalStr = etMqttInterval.getText().toString().trim();
        int mqttInterval = 30; // Default
        try {
            mqttInterval = Integer.parseInt(mqttIntervalStr);
            if (mqttInterval < 5 || mqttInterval > 3600) {
                etMqttInterval.setError("Must be 5-3600 seconds");
                etMqttInterval.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etMqttInterval.setError("Invalid number");
            etMqttInterval.requestFocus();
            return;
        }

        // Validate MQTT host
        String host = etHost.getText().toString().trim();
        if (host.isEmpty()) {
            etHost.setError("Host is required");
            etHost.requestFocus();
            return;
        }

        // Validate MQTT port
        String portStr = etPort.getText().toString().trim();
        int port = 1883; // Default
        try {
            port = Integer.parseInt(portStr);
            if (port <= 0 || port > 65535) {
                etPort.setError("Port must be 1-65535");
                etPort.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etPort.setError("Invalid port number");
            etPort.requestFocus();
            return;
        }

        // Validate MQTT topic
        String topic = etTopic.getText().toString().trim();
        if (topic.isEmpty()) {
            etTopic.setError("Topic is required");
            etTopic.requestFocus();
            return;
        }

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Get dark mode preference
        String[] values = getResources().getStringArray(R.array.dark_mode_values);
        String darkMode = values[spinnerDarkMode.getSelectedItemPosition()];

        // Save settings
        MqttSettings settings = new MqttSettings(host, port, topic, username, password);
        settings.setGpsIntervalSeconds(gpsInterval);
        settings.setMqttCheckIntervalSeconds(mqttInterval);
        settingsRepository.saveSettings(settings);
        
        // Save dark mode preference
        settingsRepository.saveDarkModePreference(darkMode);

        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void testConnection() {
        String host = etHost.getText().toString().trim();
        String portStr = etPort.getText().toString().trim();

        if (host.isEmpty()) {
            etHost.setError("Host is required");
            etHost.requestFocus();
            showConnectionStatus(false);
            return;
        }

        int port = 1883; // Default
        try {
            port = Integer.parseInt(portStr);
            if (port <= 0 || port > 65535) {
                etPort.setError("Port must be 1-65535");
                etPort.requestFocus();
                showConnectionStatus(false);
                return;
            }
        } catch (NumberFormatException e) {
            etPort.setError("Invalid port number");
            etPort.requestFocus();
            showConnectionStatus(false);
            return;
        }

        // Disable test button during test
        btnTest.setEnabled(false);
        btnTest.setText("Testing...");
        tvConnectionStatus.setVisibility(View.VISIBLE);
        tvConnectionStatus.setText("");

        // Test connection in background thread
        final String testHost = host;
        final int testPort = port;
        
        new Thread(() -> {
            boolean connected = false;
            Socket socket = null;
            
            try {
                socket = new Socket();
                socket.connect(new InetSocketAddress(testHost, testPort), 5000); // 5 second timeout
                connected = true;
            } catch (IOException e) {
                connected = false;
            } finally {
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        // Ignore
                    }
                }
            }

            // Update UI on main thread
            final boolean testResult = connected;
            new Handler(Looper.getMainLooper()).post(() -> {
                showConnectionStatus(testResult);
                btnTest.setEnabled(true);
                btnTest.setText("Test Connection");
            });
        }).start();
    }

    private void showConnectionStatus(boolean success) {
        if (success) {
            tvConnectionStatus.setText("\u2705"); // Green check mark
            tvConnectionStatus.setTextColor(0xFF4CAF50); // Green color
            Toast.makeText(this, "Connection successful!", Toast.LENGTH_SHORT).show();
        } else {
            tvConnectionStatus.setText("\u274C"); // Red X mark
            tvConnectionStatus.setTextColor(0xFFF44336); // Red color
            Toast.makeText(this, "Connection failed. Check host and port.", Toast.LENGTH_LONG).show();
        }
    }
}
