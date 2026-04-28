package de.schnitzelhoelle.androidgpsmqtt.model;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Date;

import static org.junit.Assert.*;

/**
 * Unit tests for LocationRecord model.
 * TDD: Tests written first to define expected behavior.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 19)
public class LocationRecordTest {

    private LocationRecord record;

    @Before
    public void setUp() {
        record = new LocationRecord(37.7749, -122.4194, 10.5f);
    }

    @Test
    public void testDefaultConstructor() {
        LocationRecord emptyRecord = new LocationRecord();
        assertNotNull(emptyRecord.getTimestamp());
        assertEquals(LocationRecord.Status.PENDING, emptyRecord.getStatus());
    }

    @Test
    public void testConstructorWithCoordinates() {
        assertEquals(37.7749, record.getLatitude(), 0.0001);
        assertEquals(-122.4194, record.getLongitude(), 0.0001);
        assertEquals(10.5f, record.getAccuracy(), 0.001f);
        assertEquals(LocationRecord.Status.PENDING, record.getStatus());
        assertNotNull(record.getTimestamp());
    }

    @Test
    public void testConstructorWithAllFields() {
        Date testDate = new Date();
        LocationRecord fullRecord = new LocationRecord(1, 37.7749, -122.4194, 10.5f, testDate, LocationRecord.Status.SENT);
        
        assertEquals(1, fullRecord.getId());
        assertEquals(37.7749, fullRecord.getLatitude(), 0.0001);
        assertEquals(-122.4194, fullRecord.getLongitude(), 0.0001);
        assertEquals(10.5f, fullRecord.getAccuracy(), 0.001f);
        assertEquals(testDate, fullRecord.getTimestamp());
        assertEquals(LocationRecord.Status.SENT, fullRecord.getStatus());
    }

    @Test
    public void testSetters() {
        record.setId(42);
        assertEquals(42, record.getId());

        record.setLatitude(40.7128);
        assertEquals(40.7128, record.getLatitude(), 0.0001);

        record.setLongitude(-74.0060);
        assertEquals(-74.0060, record.getLongitude(), 0.0001);

        record.setAccuracy(15.0f);
        assertEquals(15.0f, record.getAccuracy(), 0.001f);

        record.setStatus(LocationRecord.Status.SENT);
        assertEquals(LocationRecord.Status.SENT, record.getStatus());
    }

    @Test
    public void testToMqttPayload() {
        record.setId(1);
        String payload = record.toMqttPayload();
        
        assertNotNull(payload);
        assertTrue(payload.contains("\"id\":1"));
        assertTrue(payload.contains("\"lat\":"));
        assertTrue(payload.contains("\"lng\":"));
        assertTrue(payload.contains("\"acc\":"));
        assertTrue(payload.contains("\"ts\":"));
        assertTrue(payload.contains("\"status\":\"PENDING\""));
    }

    @Test
    public void testToMqttPayloadWithSentStatus() {
        record.setId(1);
        record.setStatus(LocationRecord.Status.SENT);
        String payload = record.toMqttPayload();
        
        assertTrue(payload.contains("\"status\":\"SENT\""));
    }

    @Test
    public void testStatusEnum() {
        assertEquals("PENDING", LocationRecord.Status.PENDING.name());
        assertEquals("SENT", LocationRecord.Status.SENT.name());
        assertEquals("ERROR", LocationRecord.Status.ERROR.name());
    }

    @Test
    public void testToString() {
        record.setId(1);
        String stringRepresentation = record.toString();
        
        assertNotNull(stringRepresentation);
        assertTrue(stringRepresentation.contains("LocationRecord"));
        assertTrue(stringRepresentation.contains("id=1"));
        assertTrue(stringRepresentation.contains("status=PENDING"));
    }
}
