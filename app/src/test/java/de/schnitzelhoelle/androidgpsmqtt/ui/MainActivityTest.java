package de.schnitzelhoelle.androidgpsmqtt.ui;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for MainActivity.
 * Tests that the class exists and has the required methods.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class MainActivityTest {

    @Test
    public void testMainActivityClassExists() {
        assertNotNull(MainActivity.class);
    }

    @Test
    public void testMainActivityExtendsActivity() {
        assertTrue(android.app.Activity.class.isAssignableFrom(MainActivity.class));
    }

    @Test
    public void testToggleLocationTrackingMethodExists() {
        // Verify the toggle method exists (it's private but called from onClick)
        try {
            // The method is called via button click listener
            // We verify the button click handling exists
            java.lang.reflect.Method[] methods = MainActivity.class.getDeclaredMethods();
            boolean hasToggle = false;
            for (java.lang.reflect.Method m : methods) {
                if (m.getName().equals("toggleLocationTracking")) {
                    hasToggle = true;
                    break;
                }
            }
            assertTrue("toggleLocationTracking method should exist", hasToggle);
        } catch (Exception e) {
            fail("Error checking methods: " + e.getMessage());
        }
    }

    @Test
    public void testMainActivityHasRequiredLayout() {
        // Verify the activity has the required layout resource
        try {
            int layoutId = de.schnitzelhoelle.androidgpsmqtt.R.layout.activity_main;
            assertTrue(layoutId > 0);
        } catch (Exception e) {
            fail("Layout resource not found");
        }
    }

    @Test
    public void testMainActivityHasRequiredStrings() {
        // Verify required string resources exist
        try {
            int startId = de.schnitzelhoelle.androidgpsmqtt.R.string.start_tracking;
            int stopId = de.schnitzelhoelle.androidgpsmqtt.R.string.stop_tracking;
            assertTrue(startId > 0);
            assertTrue(stopId > 0);
        } catch (Exception e) {
            fail("String resources not found");
        }
    }

    @Test
    public void testMainActivityImplementsItemClickListener() {
        // Verify MainActivity implements AdapterView.OnItemClickListener
        Class<?>[] interfaces = MainActivity.class.getInterfaces();
        boolean implementsListener = false;
        for (Class<?> iface : interfaces) {
            if (iface.getName().equals("android.widget.AdapterView$OnItemClickListener")) {
                implementsListener = true;
                break;
            }
        }
        assertTrue("MainActivity should implement OnItemClickListener", implementsListener);
    }

    @Test
    public void testOnItemClickMethodExists() {
        // Verify onItemClick method exists
        try {
            java.lang.reflect.Method[] methods = MainActivity.class.getDeclaredMethods();
            boolean hasOnItemClick = false;
            for (java.lang.reflect.Method m : methods) {
                if (m.getName().equals("onItemClick")) {
                    hasOnItemClick = true;
                    break;
                }
            }
            assertTrue("onItemClick method should exist", hasOnItemClick);
        } catch (Exception e) {
            fail("Error checking methods: " + e.getMessage());
        }
    }
}
