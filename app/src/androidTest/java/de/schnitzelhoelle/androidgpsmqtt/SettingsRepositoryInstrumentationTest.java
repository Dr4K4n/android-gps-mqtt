package de.schnitzelhoelle.androidgpsmqtt;

import android.content.Context;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;

import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;
import de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Instrumentation tests for SettingsRepository.
 * Runs on actual Android device/emulator.
 */
@RunWith(AndroidJUnit4.class)
public class SettingsRepositoryInstrumentationTest {

    private SettingsRepository repository;
    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getContext();
        context.getSharedPreferences("mqtt_settings", Context.MODE_PRIVATE)
            .edit().clear().apply();
        repository = new SettingsRepository(context);
    }

    @After
    public void tearDown() {
        context.getSharedPreferences("mqtt_settings", Context.MODE_PRIVATE)
            .edit().clear().apply();
    }

    @Test
    public void testSaveAndLoadSettings() {
        MqttSettings settings = new MqttSettings("broker.test.com", 1883, "test/topic", "user", "pass");
        repository.saveSettings(settings);

        MqttSettings loaded = repository.loadSettings();
        assertEquals("broker.test.com", loaded.getHost());
        assertEquals(1883, loaded.getPort());
        assertEquals("test/topic", loaded.getTopic());
        assertEquals("user", loaded.getUsername());
        assertEquals("pass", loaded.getPassword());
    }

    @Test
    public void testHasSettings() {
        assertFalse(repository.hasSettings());

        repository.saveSettings(new MqttSettings());
        assertTrue(repository.hasSettings());
    }
}
