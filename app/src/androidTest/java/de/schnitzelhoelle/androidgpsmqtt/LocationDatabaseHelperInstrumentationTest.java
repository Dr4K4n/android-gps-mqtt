package de.schnitzelhoelle.androidgpsmqtt;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;

import de.schnitzelhoelle.androidgpsmqtt.db.LocationDatabaseHelper;
import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Instrumentation tests for LocationDatabaseHelper.
 * Runs on actual Android device/emulator.
 */
@RunWith(AndroidJUnit4.class)
public class LocationDatabaseHelperInstrumentationTest {

    private LocationDatabaseHelper dbHelper;
    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getContext();
        dbHelper = new LocationDatabaseHelper(context);
        // Clean up
        context.deleteDatabase("location_tracker.db");
        dbHelper = new LocationDatabaseHelper(context);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase("location_tracker.db");
    }

    @Test
    public void testInsertAndRetrieveLocation() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        assertTrue(id > 0);

        List<LocationRecord> records = dbHelper.getLastRecords(1);
        assertEquals(1, records.size());
        assertEquals(37.7749, records.get(0).getLatitude(), 0.0001);
        assertEquals(-122.4194, records.get(0).getLongitude(), 0.0001);
        assertEquals(10.5f, records.get(0).getAccuracy(), 0.001f);
        assertEquals(LocationRecord.Status.PENDING, records.get(0).getStatus());
    }

    @Test
    public void testMarkAsSent() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.markAsSent(id);

        List<LocationRecord> records = dbHelper.getLastRecords(1);
        assertEquals(LocationRecord.Status.SENT, records.get(0).getStatus());
    }

    @Test
    public void testGetPendingRecords() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        dbHelper.markAsSent(1);

        List<LocationRecord> pending = dbHelper.getPendingRecords();
        assertEquals(1, pending.size());
    }

    @Test
    public void testGetPendingCount() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        dbHelper.markAsSent(1);

        assertEquals(1, dbHelper.getPendingCount());
    }

    @Test
    public void testDatabaseTableExists() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='locations'",
            null
        );
        assertTrue(cursor.moveToFirst());
        cursor.close();
    }
}
