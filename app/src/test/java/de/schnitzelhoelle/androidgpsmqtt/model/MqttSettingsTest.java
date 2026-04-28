package de.schnitzelhoelle.androidgpsmqtt.model;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for MqttSettings model.
 * TDD: Tests define validation and default behavior expectations.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 19)
public class MqttSettingsTest {

    private MqttSettings settings;

    @Before
    public void setUp() {
        settings = new MqttSettings();
    }

    @Test
    public void testDefaultConstructor() {
        assertEquals("", settings.getHost());
        assertEquals(1883, settings.getPort());
        assertEquals("location/updates", settings.getTopic());
        assertEquals("", settings.getUsername());
        assertEquals("", settings.getPassword());
        assertEquals(5, settings.getGpsIntervalSeconds());
        assertEquals(30, settings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testConstructorWithParameters() {
        MqttSettings customSettings = new MqttSettings(
            "mybroker.com", 8883, "my/topic", "user", "pass"
        );

        assertEquals("mybroker.com", customSettings.getHost());
        assertEquals(8883, customSettings.getPort());
        assertEquals("my/topic", customSettings.getTopic());
        assertEquals("user", customSettings.getUsername());
        assertEquals("pass", customSettings.getPassword());
        assertEquals(5, customSettings.getGpsIntervalSeconds());
        assertEquals(30, customSettings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testSetters() {
        settings.setHost("newhost.com");
        assertEquals("newhost.com", settings.getHost());

        settings.setPort(9001);
        assertEquals(9001, settings.getPort());

        settings.setTopic("custom/topic");
        assertEquals("custom/topic", settings.getTopic());

        settings.setUsername("myuser");
        assertEquals("myuser", settings.getUsername());

        settings.setPassword("mypassword");
        assertEquals("mypassword", settings.getPassword());
    }

    @Test
    public void testGpsIntervalSetters() {
        settings.setGpsIntervalSeconds(10);
        assertEquals(10, settings.getGpsIntervalSeconds());

        settings.setGpsIntervalSeconds(1);
        assertEquals(1, settings.getGpsIntervalSeconds());

        settings.setGpsIntervalSeconds(3600);
        assertEquals(3600, settings.getGpsIntervalSeconds());
    }

    @Test
    public void testMqttIntervalSetters() {
        settings.setMqttCheckIntervalSeconds(60);
        assertEquals(60, settings.getMqttCheckIntervalSeconds());

        settings.setMqttCheckIntervalSeconds(5);
        assertEquals(5, settings.getMqttCheckIntervalSeconds());

        settings.setMqttCheckIntervalSeconds(3600);
        assertEquals(3600, settings.getMqttCheckIntervalSeconds());
    }

    @Test
    public void testIsValidWithDefaultSettings() {
        // Default settings have empty host, so should be invalid
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidWithCustomSettings() {
        MqttSettings customSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        assertTrue(customSettings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenHostIsEmpty() {
        settings.setHost("broker.com");
        assertTrue(settings.isValid());
        
        settings.setHost("");
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenHostIsNull() {
        settings.setHost("broker.com");
        assertTrue(settings.isValid());
        
        settings.setHost(null);
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenPortIsZero() {
        settings.setHost("broker.com");
        settings.setPort(0);
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenPortIsNegative() {
        settings.setHost("broker.com");
        settings.setPort(-1);
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenPortExceedsMax() {
        settings.setHost("broker.com");
        settings.setPort(65536);
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenTopicIsEmpty() {
        settings.setHost("broker.com");
        settings.setTopic("");
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidReturnsFalseWhenTopicIsNull() {
        settings.setHost("broker.com");
        settings.setTopic(null);
        assertFalse(settings.isValid());
    }

    @Test
    public void testIsValidWithValidUsernameAndPassword() {
        MqttSettings authSettings = new MqttSettings("broker.com", 1883, "topic", "user", "pass");
        assertTrue(authSettings.isValid());
    }

    @Test
    public void testIsValidWithEmptyCredentials() {
        MqttSettings noAuthSettings = new MqttSettings("broker.com", 1883, "topic", "", "");
        assertTrue(noAuthSettings.isValid());
    }

    @Test
    public void testToString() {
        settings.setHost("broker.com");
        settings.setPort(1883);
        settings.setTopic("location/updates");
        settings.setUsername("testuser");
        settings.setPassword("testpass");
        settings.setGpsIntervalSeconds(10);
        settings.setMqttCheckIntervalSeconds(60);

        String stringRepresentation = settings.toString();
        assertNotNull(stringRepresentation);
        assertTrue(stringRepresentation.contains("broker.com"));
        assertTrue(stringRepresentation.contains("1883"));
        assertTrue(stringRepresentation.contains("location/updates"));
        assertTrue(stringRepresentation.contains("10")); // GPS interval
        assertTrue(stringRepresentation.contains("60")); // MQTT interval
    }
}
