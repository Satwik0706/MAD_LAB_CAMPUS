package com.sharanya.bms_college_project;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusHub.db";
    private static final int DATABASE_VERSION = 7; // Increment to 7 to add post_date column

    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_TITLE = "title";
    public static final String COL_EVENT_CLUB = "club";
    public static final String COL_EVENT_START = "start_date";
    public static final String COL_EVENT_END = "end_date";
    public static final String COL_EVENT_FEES = "fees";
    public static final String COL_EVENT_LINK = "form_link";
    public static final String COL_EVENT_STATUS = "status"; 
    public static final String COL_EVENT_VIEWS = "views";
    public static final String COL_EVENT_POSTER_FRONT = "poster_front";
    public static final String COL_EVENT_POSTER_BACK = "poster_back";

    public static final String TABLE_LOST = "lost_items";
    public static final String COL_LOST_ID = "id";
    public static final String COL_LOST_NAME = "item_name";
    public static final String COL_LOST_DESC = "description";
    public static final String COL_LOST_LOC = "found_location";
    public static final String COL_LOST_COLLECT = "collection_point";
    public static final String COL_LOST_DATE = "post_date";

    public static final String TABLE_ENQUIRIES = "enquiries";
    public static final String COL_ENQ_ID = "id";
    public static final String COL_ENQ_NAME = "item_name";
    public static final String COL_ENQ_CAT = "category";
    public static final String COL_ENQ_DESC = "description";
    public static final String COL_ENQ_CONTACT = "contact";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " (" + 
                COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + 
                COL_EVENT_TITLE + " TEXT, " + 
                COL_EVENT_CLUB + " TEXT, " + 
                COL_EVENT_START + " TEXT, " + 
                COL_EVENT_END + " TEXT, " + 
                COL_EVENT_FEES + " TEXT, " + 
                COL_EVENT_LINK + " TEXT, " + 
                COL_EVENT_STATUS + " INTEGER DEFAULT 0, " +
                COL_EVENT_VIEWS + " INTEGER DEFAULT 0, " +
                COL_EVENT_POSTER_FRONT + " TEXT, " +
                COL_EVENT_POSTER_BACK + " TEXT)");
        
        db.execSQL("CREATE TABLE " + TABLE_LOST + " (" + 
                COL_LOST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + 
                COL_LOST_NAME + " TEXT, " + 
                COL_LOST_DESC + " TEXT, " + 
                COL_LOST_LOC + " TEXT, " + 
                COL_LOST_COLLECT + " TEXT, " + 
                COL_LOST_DATE + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_ENQUIRIES + " (" + COL_ENQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_ENQ_NAME + " TEXT, " + COL_ENQ_CAT + " TEXT, " + COL_ENQ_DESC + " TEXT, " + COL_ENQ_CONTACT + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOST);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENQUIRIES);
        onCreate(db);
    }

    public void deleteExpiredEvents() {
        SQLiteDatabase db = this.getWritableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EVENTS, null);
        if (cursor.moveToFirst()) {
            do {
                String endDateStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_END));
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ID));
                try {
                    Date endDate = sdf.parse(endDateStr);
                    Date today = sdf.parse(currentDate);
                    if (endDate != null && endDate.before(today)) {
                        db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(id)});
                    }
                } catch (Exception e) {}
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    public boolean addEvent(String title, String club, String start, String end, String fees, String link, String frontPath, String backPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_EVENT_TITLE, title);
        cv.put(COL_EVENT_CLUB, club);
        cv.put(COL_EVENT_START, start);
        cv.put(COL_EVENT_END, end);
        cv.put(COL_EVENT_FEES, fees);
        cv.put(COL_EVENT_LINK, link);
        cv.put(COL_EVENT_POSTER_FRONT, frontPath);
        cv.put(COL_EVENT_POSTER_BACK, backPath);
        cv.put(COL_EVENT_STATUS, 0); 
        return db.insert(TABLE_EVENTS, null, cv) != -1;
    }

    public void incrementEventViews(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_EVENTS + " SET " + COL_EVENT_VIEWS + " = " + COL_EVENT_VIEWS + " + 1 WHERE " + COL_EVENT_ID + " = " + id);
    }

    public int getTotalViews() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_EVENT_VIEWS + ") FROM " + TABLE_EVENTS, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    public Cursor getPendingEvents() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_STATUS + " = 0", null);
    }

    public Cursor getApprovedEvents() {
        deleteExpiredEvents();
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_STATUS + " = 1", null);
    }

    public Cursor getAllEvents() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EVENTS, null);
    }

    public void updateEventStatus(int id, int status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_EVENT_STATUS, status);
        this.getWritableDatabase().update(TABLE_EVENTS, cv, COL_EVENT_ID + "=?", new String[]{String.valueOf(id)});
    }

    public boolean addLostItem(String name, String desc, String loc, String collect) {
        ContentValues cv = new ContentValues();
        cv.put(COL_LOST_NAME, name);
        cv.put(COL_LOST_DESC, desc);
        cv.put(COL_LOST_LOC, loc);
        cv.put(COL_LOST_COLLECT, collect);
        cv.put(COL_LOST_DATE, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        return this.getWritableDatabase().insert(TABLE_LOST, null, cv) != -1;
    }

    public Cursor getAllLostItems() {
        deleteExpiredLostItems();
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_LOST, null);
    }

    public void deleteLostItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LOST, COL_LOST_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteExpiredLostItems() {
        SQLiteDatabase db = this.getWritableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        long oneWeekMillis = 7L * 24 * 60 * 60 * 1000;
        long currentTime = System.currentTimeMillis();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LOST, null);
        if (cursor.moveToFirst()) {
            do {
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOST_DATE));
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_LOST_ID));
                if (dateStr == null || dateStr.isEmpty()) {
                    // If date is missing for some reason, we could either keep it or delete it.
                    // Let's keep it but skip the expiry check.
                    continue;
                }
                try {
                    Date postDate = sdf.parse(dateStr);
                    if (postDate != null && (currentTime - postDate.getTime()) > oneWeekMillis) {
                        db.delete(TABLE_LOST, COL_LOST_ID + "=?", new String[]{String.valueOf(id)});
                    }
                } catch (Exception e) {}
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    public boolean addEnquiry(String name, String cat, String desc, String contact) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ENQ_NAME, name);
        cv.put(COL_ENQ_CAT, cat);
        cv.put(COL_ENQ_DESC, desc);
        cv.put(COL_ENQ_CONTACT, contact);
        return this.getWritableDatabase().insert(TABLE_ENQUIRIES, null, cv) != -1;
    }

    public Cursor getAllEnquiries() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_ENQUIRIES, null);
    }
}