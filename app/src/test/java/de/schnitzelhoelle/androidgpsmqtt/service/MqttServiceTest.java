package de.schnitzelhoelle.androidgpsmqtt.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for MqttService.
 * Tests that the class exists and has the required methods.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MqttServiceTest {

    @Test
    public void testMqttServiceClassExists() {
        assertNotNull(MqttService.class);
    }

    @Test
    public void testMqttServiceExtendsService() {
        assertTrue(android.app.Service.class.isAssignableFrom(MqttService.class));
    }

    @Test
    public void testSendPendingRecordsMethodExists() {
        // Verify the public method exists
        try {
            MqttService.class.getMethod("sendPendingRecords");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("sendPendingRecords method not found");
        }
    }

    @Test
    public void testIsNetworkAvailableMethodExists() {
        // Verify the public method exists
        try {
            MqttService.class.getMethod("isNetworkAvailable");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("isNetworkAvailable method not found");
        }
    }

    @Test
    public void testIsConnectedMethodExists() {
        // Verify the public method exists
        try {
            MqttService.class.getMethod("isConnected");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("isConnected method not found");
        }
    }

    @Test
    public void testSetCallbackMethodExists() {
        // Verify the public method exists
        try {
            MqttService.class.getMethod("setCallback", MqttService.MqttCallback.class);
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("setCallback method not found");
        }
    }

    @Test
    public void testMqttCallbackInterfaceExists() {
        // Verify MqttCallback interface exists
        try {
            Class<?> callbackClass = MqttService.MqttCallback.class;
            assertNotNull(callbackClass);
            assertTrue(true);
        } catch (Exception e) {
            fail("MqttCallback interface not found");
        }
    }

    @Test
    public void testServiceHasLocalBinderClass() {
        // Verify LocalBinder inner class exists
        try {
            Class<?>[] classes = MqttService.class.getDeclaredClasses();
            boolean hasLocalBinder = false;
            for (Class<?> c : classes) {
                if (c.getSimpleName().equals("LocalBinder")) {
                    hasLocalBinder = true;
                    break;
                }
            }
            assertTrue("LocalBinder class should exist", hasLocalBinder);
        } catch (Exception e) {
            fail("Error checking inner classes: " + e.getMessage());
        }
    }

    @Test
    public void testServiceHasCorrectPackage() {
        // Verify package name
        assertEquals("de.schnitzelhoelle.androidgpsmqtt.service", 
            MqttService.class.getPackage().getName());
    }
}
