package de.schnitzelhoelle.androidgpsmqtt.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import de.schnitzelhoelle.androidgpsmqtt.model.LocationRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite Database Helper for Location Records.
 * TDD: Database operations tested before UI integration.
 */
public class LocationDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "location_tracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_LOCATIONS = "locations";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_LATITUDE = "latitude";
    private static final String COLUMN_LONGITUDE = "longitude";
    private static final String COLUMN_ACCURACY = "accuracy";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_STATUS = "status";

    private static final String CREATE_TABLE =
        "CREATE TABLE " + TABLE_LOCATIONS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_LATITUDE + " REAL NOT NULL, " +
        COLUMN_LONGITUDE + " REAL NOT NULL, " +
        COLUMN_ACCURACY + " REAL, " +
        COLUMN_TIMESTAMP + " INTEGER NOT NULL, " +
        COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'PENDING')";

    public LocationDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        onCreate(db);
    }

    /**
     * Insert a new location record.
     * @return The row ID of the inserted record
     */
    public long insertLocation(double latitude, double longitude, float accuracy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LATITUDE, latitude);
        values.put(COLUMN_LONGITUDE, longitude);
        values.put(COLUMN_ACCURACY, accuracy);
        values.put(COLUMN_TIMESTAMP, System.currentTimeMillis());
        values.put(COLUMN_STATUS, LocationRecord.Status.PENDING.name());
        long id = db.insert(TABLE_LOCATIONS, null, values);
        db.close();
        return id;
    }

    /**
     * Get the last N location records ordered by timestamp descending.
     */
    public List<LocationRecord> getLastRecords(int count) {
        List<LocationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT * FROM " + TABLE_LOCATIONS + " ORDER BY " + COLUMN_TIMESTAMP + " DESC LIMIT ?",
            new String[]{String.valueOf(count)}
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                records.add(mapCursorToRecord(cursor));
            }
            cursor.close();
        }
        db.close();
        return records;
    }

    /**
     * Get all pending (unsent) location records.
     */
    public List<LocationRecord> getPendingRecords() {
        List<LocationRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT * FROM " + TABLE_LOCATIONS + " WHERE " + COLUMN_STATUS + " = 'PENDING' ORDER BY " + COLUMN_TIMESTAMP + " ASC",
            null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                records.add(mapCursorToRecord(cursor));
            }
            cursor.close();
        }
        db.close();
        return records;
    }

    /**
     * Mark a location record as sent.
     */
    public void markAsSent(long recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, LocationRecord.Status.SENT.name());
        db.update(TABLE_LOCATIONS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(recordId)});
        db.close();
    }

    /**
     * Mark a location record as having an error.
     */
    public void markAsError(long recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, LocationRecord.Status.ERROR.name());
        db.update(TABLE_LOCATIONS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(recordId)});
        db.close();
    }

    /**
     * Get the count of pending records.
     */
    public int getPendingCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + TABLE_LOCATIONS + " WHERE " + COLUMN_STATUS + " = 'PENDING'",
            null
        );
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    /**
     * Map a Cursor row to a LocationRecord object.
     */
    private LocationRecord mapCursorToRecord(Cursor cursor) {
        LocationRecord record = new LocationRecord();
        record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        record.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)));
        record.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE)));
        record.setAccuracy(cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_ACCURACY)));
        record.setTimestamp(new java.util.Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))));
        record.setStatus(LocationRecord.Status.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))));
        return record;
    }
}
