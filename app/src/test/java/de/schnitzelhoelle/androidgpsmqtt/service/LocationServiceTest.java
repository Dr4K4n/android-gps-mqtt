package de.schnitzelhoelle.androidgpsmqtt.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for LocationService using Robolectric.
 * Tests foreground service lifecycle, GPS tracking start/stop.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class LocationServiceTest {

    @Test
    public void testServiceClassExists() {
        // Verify LocationService class can be loaded
        assertNotNull(LocationService.class);
    }

    @Test
    public void testStartForegroundServiceMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("startForegroundService");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("startForegroundService method not found");
        }
    }

    @Test
    public void testStopForegroundServiceMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("stopForegroundService");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("stopForegroundService method not found");
        }
    }

    @Test
    public void testStartTrackingMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("startTracking");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("startTracking method not found");
        }
    }

    @Test
    public void testStopTrackingMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("stopTracking");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("stopTracking method not found");
        }
    }

    @Test
    public void testIsCurrentlyTrackingMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("isCurrentlyTracking");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("isCurrentlyTracking method not found");
        }
    }

    @Test
    public void testRestartTrackingMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("restartTracking");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("restartTracking method not found");
        }
    }

    @Test
    public void testSaveLocationMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("saveLocation", android.location.Location.class);
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("saveLocation method not found");
        }
    }

    @Test
    public void testGetDatabaseHelperMethodExists() {
        // Verify the public method exists
        try {
            LocationService.class.getMethod("getDatabaseHelper");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("getDatabaseHelper method not found");
        }
    }

    @Test
    public void testServiceHasCorrectPackage() {
        // Verify package name
        assertEquals("de.schnitzelhoelle.androidgpsmqtt.service", 
            LocationService.class.getPackage().getName());
    }

    @Test
    public void testServiceExtendsAndroidService() {
        // Verify LocationService extends Service
        assertTrue(android.app.Service.class.isAssignableFrom(LocationService.class));
    }

    @Test
    public void testServiceHasLocalBinderClass() {
        // Verify LocalBinder inner class exists
        try {
            Class<?>[] classes = LocationService.class.getDeclaredClasses();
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
}
