package com.example.ams;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.mindrot.jbcrypt.BCrypt;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Registration.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "users";

    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_MOBILE = "mobile";
    private static final String COL_EMAIL = "email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT, " +
                COL_MOBILE + " TEXT, " +
                COL_EMAIL + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ALLOW ONLY ONE USER
    public boolean insertData(String name, String username, String hashedPassword, String mobile, String email) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if any user already exists
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count > 0) {
            Log.e("DatabaseHelper", "Only one user is allowed. Insertion blocked.");
            db.close();
            return false;
        }

        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_NAME, name);
        contentValues.put(COL_USERNAME, username);
        contentValues.put(COL_PASSWORD, hashedPassword);
        contentValues.put(COL_MOBILE, mobile);
        contentValues.put(COL_EMAIL, email);

        long result = db.insert(TABLE_NAME, null, contentValues);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COL_PASSWORD + " FROM " + TABLE_NAME + " WHERE " + COL_USERNAME + " = ?", new String[]{username});

            if (cursor.moveToFirst()) {
                String storedHash = cursor.getString(0);
                return BCrypt.checkpw(password, storedHash);
            }
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    public boolean isUserExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + COL_USERNAME + " = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public String getMobileByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_MOBILE + " FROM " + TABLE_NAME + " WHERE " + COL_USERNAME + " = ?", new String[]{username});
        String mobile = null;
        if (cursor.moveToFirst()) {
            mobile = cursor.getString(0);
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return mobile;
    }

    public boolean updatePasswordByMobile(String mobile, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Secure hash
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        values.put(COL_PASSWORD, hashedPassword);

        int result = db.update(TABLE_NAME, values, COL_MOBILE + " = ?", new String[]{mobile});
        db.close();
        return result > 0;
    }

    public String getMobileByAny(String userIdentifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String mobile = null;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT " + COL_MOBILE + " FROM " + TABLE_NAME + " WHERE " + COL_USERNAME + " = ? OR " + COL_EMAIL + " = ? OR " + COL_MOBILE + " = ? LIMIT 1",
                    new String[]{userIdentifier, userIdentifier, userIdentifier}
            );

            if (cursor.moveToFirst()) {
                mobile = cursor.getString(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return mobile;
    }
    public String getMobileByAny1(String identifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String mobile = null;
        Cursor cursor = db.rawQuery("SELECT mobile FROM Users WHERE username = ? OR email = ? OR mobile = ?",
                new String[]{identifier, identifier, identifier});
        if (cursor.moveToFirst()) {
            mobile = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return mobile;
    }
    public String getUsername() {
        SQLiteDatabase db = this.getReadableDatabase();
        String username = "";
        Cursor cursor = db.rawQuery("SELECT username FROM Users WHERE id = 1", null);
        if (cursor.moveToFirst()) {
            username = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return username;
    }
    public String getUsernameByIdentifier(String identifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        String username = null;

        Cursor cursor = db.rawQuery("SELECT username FROM Users WHERE username = ? OR email = ? OR mobile = ?",
                new String[]{identifier, identifier, identifier});

        if (cursor.moveToFirst()) {
            username = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return username;
    }

}
