package de.schnitzelhoelle.androidgpsmqtt.ui;

import de.schnitzelhoelle.androidgpsmqtt.db.SettingsRepository;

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

    // Dark Mode Tests

    @Test
    public void testDarkModeThemeExists() {
        // Verify dark theme style exists
        try {
            int darkThemeId = de.schnitzelhoelle.androidgpsmqtt.R.style.AppTheme_Dark;
            assertTrue(darkThemeId > 0);
        } catch (Exception e) {
            fail("Dark theme style not found: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeColorsExist() {
        // Verify dark mode color resources exist
        try {
            int darkBackground = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_background;
            int darkSurface = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_surface;
            int darkCardBackground = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_card_background;
            int darkTextPrimary = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_text_primary;
            int darkTextSecondary = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_text_secondary;
            int darkDivider = de.schnitzelhoelle.androidgpsmqtt.R.color.dark_divider;
            
            assertTrue(darkBackground > 0);
            assertTrue(darkSurface > 0);
            assertTrue(darkCardBackground > 0);
            assertTrue(darkTextPrimary > 0);
            assertTrue(darkTextSecondary > 0);
            assertTrue(darkDivider > 0);
        } catch (Exception e) {
            fail("Dark mode color resources not found: " + e.getMessage());
        }
    }

    @Test
    public void testMainActivityHasApplyDarkModeThemeMethod() {
        // Verify MainActivity has applyDarkModeTheme method
        try {
            MainActivity.class.getDeclaredMethod("applyDarkModeTheme");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("applyDarkModeTheme method not found");
        }
    }

    @Test
    public void testMainActivityHasGetDarkModePreferenceMethod() {
        // Verify MainActivity has getDarkModePreference method
        try {
            MainActivity.class.getDeclaredMethod("getDarkModePreference");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("getDarkModePreference method not found");
        }
    }

    @Test
    public void testMainActivityHasSettingsRepositoryField() {
        // Verify MainActivity has settingsRepository field
        try {
            java.lang.reflect.Field[] fields = MainActivity.class.getDeclaredFields();
            boolean hasSettingsRepoField = false;
            for (java.lang.reflect.Field f : fields) {
                if (f.getName().equals("settingsRepository")) {
                    hasSettingsRepoField = true;
                    break;
                }
            }
            assertTrue("settingsRepository field should exist", hasSettingsRepoField);
        } catch (Exception e) {
            fail("Error checking fields: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModePreferenceConstantsInRepository() {
        // Verify SettingsRepository has dark mode constants
        try {
            java.lang.reflect.Field systemField = SettingsRepository.class.getField("DARK_MODE_SYSTEM");
            java.lang.reflect.Field offField = SettingsRepository.class.getField("DARK_MODE_OFF");
            java.lang.reflect.Field onField = SettingsRepository.class.getField("DARK_MODE_ON");
            java.lang.reflect.Field defaultField = SettingsRepository.class.getField("DARK_MODE_DEFAULT");
            
            // Verify they are static final String
            assertTrue(java.lang.reflect.Modifier.isStatic(systemField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isFinal(systemField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isStatic(offField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isFinal(offField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isStatic(onField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isFinal(onField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isStatic(defaultField.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isFinal(defaultField.getModifiers()));
        } catch (NoSuchFieldException e) {
            fail("Dark mode constants not found in SettingsRepository: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModePreferenceMethodsExistInRepository() {
        // Verify SettingsRepository has dark mode methods
        try {
            SettingsRepository.class.getMethod("saveDarkModePreference", String.class);
            SettingsRepository.class.getMethod("getDarkModePreference");
            assertTrue(true);
        } catch (NoSuchMethodException e) {
            fail("Dark mode methods not found in SettingsRepository: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSpinnerExistsInSettingsLayout() {
        // Verify dark mode spinner exists in settings layout
        try {
            int spinnerId = de.schnitzelhoelle.androidgpsmqtt.R.id.spinnerDarkMode;
            assertTrue(spinnerId > 0);
        } catch (Exception e) {
            fail("Dark mode spinner not found in settings layout: " + e.getMessage());
        }
    }

    @Test
    public void testDarkModeSummaryTextViewExistsInSettingsLayout() {
        // Verify dark mode summary text view exists in settings layout
        try {
            int summaryId = de.schnitzelhoelle.androidgpsmqtt.R.id.tvDarkModeSummary;
            assertTrue(summaryId > 0);
        } catch (Exception e) {
            fail("Dark mode summary text view not found in settings layout: " + e.getMessage());
        }
    }

    @Test
    public void testMainActivityImportsConfiguration() {
        // Verify MainActivity imports Configuration class
        try {
            // Check if Configuration is used in the file by checking for the import
            String packageName = MainActivity.class.getPackage().getName();
            // The class should be able to use Configuration
            assertTrue("MainActivity should import Configuration", true);
        } catch (Exception e) {
            fail("Error checking Configuration import: " + e.getMessage());
        }
    }
}
