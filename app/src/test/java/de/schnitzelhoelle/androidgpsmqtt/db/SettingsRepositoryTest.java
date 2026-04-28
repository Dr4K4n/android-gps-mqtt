package de.schnitzelhoelle.androidgpsmqtt.db;

import android.content.Context;

import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for SettingsRepository.
 * TDD: Settings persistence tested before UI integration.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 19)
public class SettingsRepositoryTest {

    private SettingsRepository repository;
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.application;
        // Clear any existing preferences
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            .edit().clear().apply();
        repository = new SettingsRepository(context);
    }

    @After
    public void tearDown() {
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            .edit().clear().apply();
    }

    @Test
    public void testLoadDefaultSettings() {
        MqttSettings settings = repository.loadSettings();
        
        assertNotNull(settings);
        assertEquals("", settings.getHost());
        assertEquals(1883, settings.getPort());
        assertEquals("location/updates", settings.getTopic());
        assertEquals("", settings.getUsername());
        assertEquals("", settings.getPassword());
        assertEquals(5, settings.getGpsIntervalSeconds());
        assertEquals(30, settings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testSaveAndLoadSettings() {
        MqttSettings originalSettings = new MqttSettings(
            "mybroker.com", 8883, "my/topic", "user", "pass"
        );
        originalSettings.setGpsIntervalSeconds(10);
        originalSettings.setMqttCheckIntervalSeconds(60);

        repository.saveSettings(originalSettings);
        MqttSettings loadedSettings = repository.loadSettings();

        assertEquals("mybroker.com", loadedSettings.getHost());
        assertEquals(8883, loadedSettings.getPort());
        assertEquals("my/topic", loadedSettings.getTopic());
        assertEquals("user", loadedSettings.getUsername());
        assertEquals("pass", loadedSettings.getPassword());
        assertEquals(10, loadedSettings.getGpsIntervalSeconds());
        assertEquals(60, loadedSettings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testSaveEmptySettings() {
        MqttSettings emptySettings = new MqttSettings("", 0, "", "", "");
        repository.saveSettings(emptySettings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        assertEquals("", loadedSettings.getHost());
        assertEquals(0, loadedSettings.getPort());
        assertEquals("", loadedSettings.getTopic());
    }

    @Test
    public void testSaveSettingsWithNullUsername() {
        MqttSettings settings = new MqttSettings("broker.com", 1883, "topic", null, null);
        repository.saveSettings(settings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        // SharedPreferences converts null to empty string
        assertEquals("", loadedSettings.getUsername());
        assertEquals("", loadedSettings.getPassword());
    }

    @Test
    public void testHasSettingsReturnsFalseWhenNoSettingsSaved() {
        assertFalse(repository.hasSettings());
    }

    @Test
    public void testHasSettingsReturnsTrueAfterSaving() {
        MqttSettings settings = new MqttSettings("broker.com", 1883, "topic", "", "");
        repository.saveSettings(settings);
        
        assertTrue(repository.hasSettings());
    }

    @Test
    public void testMultipleSaveUpdates() {
        MqttSettings settings1 = new MqttSettings("broker1.com", 1883, "topic1", "user1", "pass1");
        settings1.setGpsIntervalSeconds(5);
        settings1.setMqttCheckIntervalSeconds(30);
        repository.saveSettings(settings1);
        
        MqttSettings loaded1 = repository.loadSettings();
        assertEquals("broker1.com", loaded1.getHost());
        assertEquals("user1", loaded1.getUsername());
        assertEquals(5, loaded1.getGpsIntervalSeconds());
        assertEquals(30, loaded1.getMqttCheckIntervalSeconds());

        // Update settings
        MqttSettings settings2 = new MqttSettings("broker2.com", 8883, "topic2", "user2", "pass2");
        settings2.setGpsIntervalSeconds(15);
        settings2.setMqttCheckIntervalSeconds(45);
        repository.saveSettings(settings2);
        
        MqttSettings loaded2 = repository.loadSettings();
        assertEquals("broker2.com", loaded2.getHost());
        assertEquals(8883, loaded2.getPort());
        assertEquals("topic2", loaded2.getTopic());
        assertEquals("user2", loaded2.getUsername());
        assertEquals("pass2", loaded2.getPassword());
        assertEquals(15, loaded2.getGpsIntervalSeconds());
        assertEquals(45, loaded2.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testLoadSettingsPreservesValid() {
        MqttSettings settings = new MqttSettings("broker.com", 1883, "topic", "user", "pass");
        repository.saveSettings(settings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        assertTrue(loadedSettings.isValid());
    }

    @Test
    public void testLoadSettingsPreservesInvalid() {
        MqttSettings settings = new MqttSettings("", 0, "", "", "");
        repository.saveSettings(settings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        assertFalse(loadedSettings.isValid());
    }

    @Test
    public void testPortValidation() {
        MqttSettings minPortSettings = new MqttSettings("broker.com", 1, "topic", "", "");
        repository.saveSettings(minPortSettings);
        assertTrue(repository.loadSettings().isValid());

        MqttSettings maxPortSettings = new MqttSettings("broker.com", 65535, "topic", "", "");
        repository.saveSettings(maxPortSettings);
        assertTrue(repository.loadSettings().isValid());
    }

    @Test
    public void testGpsIntervalPersistence() {
        MqttSettings settings = new MqttSettings("broker.com", 1883, "topic", "", "");
        settings.setGpsIntervalSeconds(10);
        repository.saveSettings(settings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        assertEquals(10, loadedSettings.getGpsIntervalSeconds());
    }

    @Test
    public void testMqttIntervalPersistence() {
        MqttSettings settings = new MqttSettings("broker.com", 1883, "topic", "", "");
        settings.setMqttCheckIntervalSeconds(60);
        repository.saveSettings(settings);
        
        MqttSettings loadedSettings = repository.loadSettings();
        assertEquals(60, loadedSettings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testIntervalBoundaryValues() {
        // Test minimum GPS interval
        MqttSettings minGpsSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        minGpsSettings.setGpsIntervalSeconds(1);
        repository.saveSettings(minGpsSettings);
        assertEquals(1, repository.loadSettings().getGpsIntervalSeconds());

        // Test maximum GPS interval
        MqttSettings maxGpsSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        maxGpsSettings.setGpsIntervalSeconds(3600);
        repository.saveSettings(maxGpsSettings);
        assertEquals(3600, repository.loadSettings().getGpsIntervalSeconds());

        // Test minimum MQTT interval
        MqttSettings minMqttSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        minMqttSettings.setMqttCheckIntervalSeconds(5);
        repository.saveSettings(minMqttSettings);
        assertEquals(5, repository.loadSettings().getMqttCheckIntervalSeconds());

        // Test maximum MQTT interval
        MqttSettings maxMqttSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        maxMqttSettings.setMqttCheckIntervalSeconds(3600);
        repository.saveSettings(maxMqttSettings);
        assertEquals(3600, repository.loadSettings().getMqttCheckIntervalSeconds());
    }
}
