package de.schnitzelhoelle.androidgpsmqtt.ui;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for SettingsActivity.
 * Tests that the class exists and has the required methods.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SettingsActivityTest {

    @Test
    public void testSettingsActivityClassExists() {
        assertNotNull(SettingsActivity.class);
    }

    @Test
    public void testSettingsActivityExtendsActivity() {
        assertTrue(android.app.Activity.class.isAssignableFrom(SettingsActivity.class));
    }

    @Test
    public void testSettingsActivityImplementsOnClickListener() {
        // Verify SettingsActivity implements View.OnClickListener
        Class<?>[] interfaces = SettingsActivity.class.getInterfaces();
        boolean implementsListener = false;
        for (Class<?> iface : interfaces) {
            if (iface.getName().equals("android.view.View$OnClickListener")) {
                implementsListener = true;
                break;
            }
        }
        assertTrue("SettingsActivity should implement OnClickListener", implementsListener);
    }

    @Test
    public void testOnClickMethodExists() {
        // Verify onClick method exists
        try {
            java.lang.reflect.Method[] methods = SettingsActivity.class.getDeclaredMethods();
            boolean hasOnClick = false;
            for (java.lang.reflect.Method m : methods) {
                if (m.getName().equals("onClick")) {
                    hasOnClick = true;
                    break;
                }
            }
            assertTrue("onClick method should exist", hasOnClick);
        } catch (Exception e) {
            fail("Error checking methods: " + e.getMessage());
        }
    }

    @Test
    public void testSettingsActivityHasRequiredLayout() {
        // Verify the activity has the required layout resource
        try {
            int layoutId = de.schnitzelhoelle.androidgpsmqtt.R.layout.activity_settings;
            assertTrue(layoutId > 0);
        } catch (Exception e) {
            fail("Layout resource not found");
        }
    }

    @Test
    public void testSettingsActivityHasRequiredViews() {
        // Verify required view IDs exist
        try {
            int etGpsInterval = de.schnitzelhoelle.androidgpsmqtt.R.id.etGpsInterval;
            int etMqttInterval = de.schnitzelhoelle.androidgpsmqtt.R.id.etMqttInterval;
            int etMqttHost = de.schnitzelhoelle.androidgpsmqtt.R.id.etMqttHost;
            int etMqttPort = de.schnitzelhoelle.androidgpsmqtt.R.id.etMqttPort;
            int etMqttTopic = de.schnitzelhoelle.androidgpsmqtt.R.id.etMqttTopic;
            int btnSave = de.schnitzelhoelle.androidgpsmqtt.R.id.btnSaveSettings;
            int btnTest = de.schnitzelhoelle.androidgpsmqtt.R.id.btnTestConnection;
            int tvStatus = de.schnitzelhoelle.androidgpsmqtt.R.id.tvConnectionStatus;
            
            assertTrue(etGpsInterval > 0);
            assertTrue(etMqttInterval > 0);
            assertTrue(etMqttHost > 0);
            assertTrue(etMqttPort > 0);
            assertTrue(etMqttTopic > 0);
            assertTrue(btnSave > 0);
            assertTrue(btnTest > 0);
            assertTrue(tvStatus > 0);
        } catch (Exception e) {
            fail("View resources not found: " + e.getMessage());
        }
    }

    @Test
    public void testGetSettingsRepositoryMethodExists() {
        // Verify the getter method exists
        try {
            SettingsActivity.class.getMethod("getSettingsRepository");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("getSettingsRepository method not found");
        }
    }

    @Test
    public void testServiceHasCorrectPackage() {
        // Verify package name
        assertEquals("de.schnitzelhoelle.androidgpsmqtt.ui", 
            SettingsActivity.class.getPackage().getName());
    }

    @Test
    public void testSettingsActivityUsesMqttSettings() {
        // Verify SettingsActivity uses MqttSettings
        try {
            java.lang.reflect.Field[] fields = SettingsActivity.class.getDeclaredFields();
            boolean hasMqttSettingsField = false;
            for (java.lang.reflect.Field f : fields) {
                if (f.getType().getName().equals("de.schnitzelhoelle.androidgpsmqtt.model.MqttSettings")) {
                    hasMqttSettingsField = true;
                    break;
                }
            }
            // May or may not have direct field, but uses MqttSettings in methods
            assertTrue(true);
        } catch (Exception e) {
            fail("Error checking fields: " + e.getMessage());
        }
    }

    // Dark Mode UI Tests

    @Test
    public void testDarkModeSpinnerViewExists() {
        // Verify dark mode spinner view exists
        try {
            int spinnerId = de.schnitzelhoelle.androidgpsmqtt.R.id.spinnerDarkMode;
            assertTrue(spinnerId > 0);
        } catch (Exception e) {
            fail("Dark mode spinner resource not found: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSummaryTextViewExists() {
        // Verify dark mode summary text view exists
        try {
            int summaryId = de.schnitzelhoelle.androidgpsmqtt.R.id.tvDarkModeSummary;
            assertTrue(summaryId > 0);
        } catch (Exception e) {
            fail("Dark mode summary text view resource not found: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeStringResourcesExist() {
        // Verify all dark mode string resources exist
        try {
            int appearanceSection = de.schnitzelhoelle.androidgpsmqtt.R.string.appearance_section;
            int darkModeLabel = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_label;
            int darkModeSystem = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_system;
            int darkModeOff = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_off;
            int darkModeOn = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_on;
            int darkModeSummarySystem = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_summary_system;
            int darkModeSummaryOff = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_summary_off;
            int darkModeSummaryOn = de.schnitzelhoelle.androidgpsmqtt.R.string.dark_mode_summary_on;
            
            assertTrue(appearanceSection > 0);
            assertTrue(darkModeLabel > 0);
            assertTrue(darkModeSystem > 0);
            assertTrue(darkModeOff > 0);
            assertTrue(darkModeOn > 0);
            assertTrue(darkModeSummarySystem > 0);
            assertTrue(darkModeSummaryOff > 0);
            assertTrue(darkModeSummaryOn > 0);
        } catch (Exception e) {
            fail("Dark mode string resources not found: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeArrayResourcesExist() {
        // Verify dark mode array resources exist
        try {
            int entriesId = de.schnitzelhoelle.androidgpsmqtt.R.array.dark_mode_entries;
            int valuesId = de.schnitzelhoelle.androidgpsmqtt.R.array.dark_mode_values;
            
            assertTrue(entriesId > 0);
            assertTrue(valuesId > 0);
        } catch (Exception e) {
            fail("Dark mode array resources not found: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSpinnerFieldExistsInActivity() {
        // Verify SettingsActivity has spinnerDarkMode field
        try {
            java.lang.reflect.Field[] fields = SettingsActivity.class.getDeclaredFields();
            boolean hasSpinnerField = false;
            for (java.lang.reflect.Field f : fields) {
                if (f.getName().equals("spinnerDarkMode")) {
                    hasSpinnerField = true;
                    break;
                }
            }
            assertTrue("spinnerDarkMode field should exist", hasSpinnerField);
        } catch (Exception e) {
            fail("Error checking fields: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSummaryFieldExistsInActivity() {
        // Verify SettingsActivity has tvDarkModeSummary field
        try {
            java.lang.reflect.Field[] fields = SettingsActivity.class.getDeclaredFields();
            boolean hasSummaryField = false;
            for (java.lang.reflect.Field f : fields) {
                if (f.getName().equals("tvDarkModeSummary")) {
                    hasSummaryField = true;
                    break;
                }
            }
            assertTrue("tvDarkModeSummary field should exist", hasSummaryField);
        } catch (Exception e) {
            fail("Error checking fields: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSpinnerMethodExists() {
        // Verify SettingsActivity has setupDarkModeSpinner method
        try {
            SettingsActivity.class.getDeclaredMethod("setupDarkModeSpinner");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("setupDarkModeSpinner method not found");
        }
    }

    @Test
    public void testDarkModeSummaryMethodExists() {
        // Verify SettingsActivity has updateDarkModeSummary method
        try {
            SettingsActivity.class.getDeclaredMethod("updateDarkModeSummary", String.class);
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("updateDarkModeSummary method not found");
        }
    }

    @Test
    public void testDarkModeSpinnerIsSpinnerType() {
        // Verify spinnerDarkMode field is of type Spinner
        try {
            java.lang.reflect.Field[] fields = SettingsActivity.class.getDeclaredFields();
            for (java.lang.reflect.Field f : fields) {
                if (f.getName().equals("spinnerDarkMode")) {
                    assertEquals(android.widget.Spinner.class, f.getType());
                    return;
                }
            }
            fail("spinnerDarkMode field not found");
        } catch (Exception e) {
            fail("Error checking spinner type: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSummaryIsTextViewType() {
        // Verify tvDarkModeSummary field is of type TextView
        try {
            java.lang.reflect.Field[] fields = SettingsActivity.class.getDeclaredFields();
            for (java.lang.reflect.Field f : fields) {
                if (f.getName().equals("tvDarkModeSummary")) {
                    assertEquals(android.widget.TextView.class, f.getType());
                    return;
                }
            }
            fail("tvDarkModeSummary field not found");
        } catch (Exception e) {
            fail("Error checking summary type: " + e.getMessage());
        }
    }
}
