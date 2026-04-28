package de.schnitzelhoelle.androidgpsmqtt.db;

import android.content.Context;
import android.content.SharedPreferences;

import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

/**
 * Repository for settings persistence using SharedPreferences.
 * TDD: Settings persistence tested before UI integration.
 */
public class SettingsRepository {

    // Settings keys
    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_HOST = "mqtt_host";
    private static final String KEY_PORT = "mqtt_port";
    private static final String KEY_TOPIC = "mqtt_topic";
    private static final String KEY_USERNAME = "mqtt_username";
    private static final String KEY_PASSWORD = "mqtt_password";
    private static final String KEY_GPS_INTERVAL = "gps_interval_seconds";
    private static final String KEY_MQTT_INTERVAL = "mqtt_check_interval_seconds";
    private static final String KEY_DARK_MODE = "dark_mode_preference";

    // Dark mode constants
    public static final String DARK_MODE_SYSTEM = "system";
    public static final String DARK_MODE_OFF = "off";
    public static final String DARK_MODE_ON = "on";
    public static final String DARK_MODE_DEFAULT = DARK_MODE_SYSTEM;

    private SharedPreferences prefs;

    public SettingsRepository(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Save settings.
     */
    public void saveSettings(MqttSettings settings) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_HOST, settings.getHost());
        editor.putInt(KEY_PORT, settings.getPort());
        editor.putString(KEY_TOPIC, settings.getTopic());
        editor.putString(KEY_USERNAME, settings.getUsername());
        editor.putString(KEY_PASSWORD, settings.getPassword());
        editor.putInt(KEY_GPS_INTERVAL, settings.getGpsIntervalSeconds());
        editor.putInt(KEY_MQTT_INTERVAL, settings.getMqttCheckIntervalSeconds());
        editor.apply();
    }

    /**
     * Load settings. Returns default settings if none saved.
     */
    public MqttSettings loadSettings() {
        MqttSettings settings = new MqttSettings();
        settings.setHost(prefs.getString(KEY_HOST, settings.getHost()));
        settings.setPort(prefs.getInt(KEY_PORT, settings.getPort()));
        settings.setTopic(prefs.getString(KEY_TOPIC, settings.getTopic()));
        settings.setUsername(prefs.getString(KEY_USERNAME, ""));
        settings.setPassword(prefs.getString(KEY_PASSWORD, ""));
        settings.setGpsIntervalSeconds(prefs.getInt(KEY_GPS_INTERVAL, settings.getGpsIntervalSeconds()));
        settings.setMqttCheckIntervalSeconds(prefs.getInt(KEY_MQTT_INTERVAL, settings.getMqttCheckIntervalSeconds()));
        return settings;
    }

    /**
     * Check if any settings have been saved.
     */
    public boolean hasSettings() {
        return prefs.contains(KEY_HOST);
    }

    /**
     * Save dark mode preference.
     */
    public void saveDarkModePreference(String darkMode) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_DARK_MODE, darkMode);
        editor.apply();
    }

    /**
     * Load dark mode preference.
     * Returns "system" by default.
     */
    public String getDarkModePreference() {
        return prefs.getString(KEY_DARK_MODE, DARK_MODE_DEFAULT);
    }
}
