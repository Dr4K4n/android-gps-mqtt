package de.schnitzelhoelle.androidgpsmqtt.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for LocationDatabaseHelper.
 * TDD: Database operations tested before UI integration.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 19)
public class LocationDatabaseHelperTest {

    private LocationDatabaseHelper dbHelper;
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.application;
        dbHelper = new LocationDatabaseHelper(context);
        // Clean up any existing database
        context.deleteDatabase("location_tracker.db");
        dbHelper = new LocationDatabaseHelper(context);
    }

    @After
    public void tearDown() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        context.deleteDatabase("location_tracker.db");
    }

    @Test
    public void testDatabaseCreation() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        assertNotNull(db);
        db.close();
    }

    @Test
    public void testInsertLocation() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        
        assertTrue(id > 0);
    }

    @Test
    public void testInsertMultipleLocations() {
        long id1 = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        long id2 = dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        long id3 = dbHelper.insertLocation(51.5074, -0.1278, 8.0f);

        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertTrue(id3 > 0);
        assertTrue(id1 != id2);
        assertTrue(id2 != id3);
    }

    @Test
    public void testInsertLocationSetsPendingStatus() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        
        List<LocationRecord> records = dbHelper.getLastRecords(1);
        assertEquals(1, records.size());
        assertEquals(LocationRecord.Status.PENDING, records.get(0).getStatus());
    }

    @Test
    public void testGetLastRecords() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        dbHelper.insertLocation(51.5074, -0.1278, 8.0f);

        List<LocationRecord> records = dbHelper.getLastRecords(10);
        assertEquals(3, records.size());
    }

    @Test
    public void testGetLastRecordsWithLimit() {
        for (int i = 0; i < 20; i++) {
            dbHelper.insertLocation(37.7749 + i * 0.001, -122.4194 + i * 0.001, 10.0f);
        }

        List<LocationRecord> records = dbHelper.getLastRecords(5);
        assertEquals(5, records.size());
    }

    @Test
    public void testGetLastRecordsReturnsNewestFirst() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        dbHelper.insertLocation(51.5074, -0.1278, 8.0f);

        List<LocationRecord> records = dbHelper.getLastRecords(3);
        
        // First record should be the most recent (51.5074)
        assertEquals(51.5074, records.get(0).getLatitude(), 0.0001);
        // Last record should be the oldest (37.7749)
        assertEquals(37.7749, records.get(2).getLatitude(), 0.0001);
    }

    @Test
    public void testGetLastRecordsEmptyDatabase() {
        List<LocationRecord> records = dbHelper.getLastRecords(10);
        assertNotNull(records);
        assertTrue(records.isEmpty());
    }

    @Test
    public void testGetPendingRecords() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        dbHelper.markAsSent(1);

        List<LocationRecord> pending = dbHelper.getPendingRecords();
        assertEquals(1, pending.size());
        assertEquals(2, pending.get(0).getId());
    }

    @Test
    public void testMarkAsSent() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        
        dbHelper.markAsSent(id);
        
        List<LocationRecord> records = dbHelper.getLastRecords(1);
        assertEquals(LocationRecord.Status.SENT, records.get(0).getStatus());
    }

    @Test
    public void testMarkAsError() {
        long id = dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        
        dbHelper.markAsError(id);
        
        List<LocationRecord> records = dbHelper.getLastRecords(1);
        assertEquals(LocationRecord.Status.ERROR, records.get(0).getStatus());
    }

    @Test
    public void testGetPendingCount() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        dbHelper.insertLocation(51.5074, -0.1278, 8.0f);
        dbHelper.markAsSent(1);
        dbHelper.markAsSent(2);

        assertEquals(1, dbHelper.getPendingCount());
    }

    @Test
    public void testGetPendingCountEmptyDatabase() {
        assertEquals(0, dbHelper.getPendingCount());
    }

    @Test
    public void testGetPendingRecordsOrder() {
        dbHelper.insertLocation(37.7749, -122.4194, 10.5f);
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        dbHelper.insertLocation(40.7128, -74.0060, 15.0f);
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        dbHelper.insertLocation(51.5074, -0.1278, 8.0f);

        List<LocationRecord> pending = dbHelper.getPendingRecords();
        
        // Should be in ascending order (oldest first)
        assertEquals(37.7749, pending.get(0).getLatitude(), 0.0001);
        assertEquals(51.5074, pending.get(2).getLatitude(), 0.0001);
    }

    @Test
    public void testDatabaseUpgrade() {
        dbHelper = new LocationDatabaseHelper(context);
        dbHelper.getWritableDatabase().close();
        
        // Create new helper (simulates upgrade)
        dbHelper = new LocationDatabaseHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        assertNotNull(db);
        db.close();
    }
}
