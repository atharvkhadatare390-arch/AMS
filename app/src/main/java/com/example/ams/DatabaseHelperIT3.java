package com.example.ams;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelperIT3 extends SQLiteOpenHelper {

    private static final String DATABASE_NAME_Co = "TYStudentDBIT.db";
    private static final int DATABASE_VERSIONCO = 1;
    private static final String TABLE_SNAMECO = "Studentsco";
    private static final String COLUMN_SIDCO = "idco";
    private static final String COLUMN_SNAMECO = "nameco";
    private static final String COLUMN_ROLLNOCO = "rollnoco";
    private static final String COLUMN_MOBILECO = "mobileco";
    private static final String COLUMN_EMAILCO = "emailco";

    public DatabaseHelperIT3(Context context) {
        super(context, DATABASE_NAME_Co, null, DATABASE_VERSIONCO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SNAMECO + " (" +
                COLUMN_SIDCO + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ROLLNOCO + " TEXT, " +
                COLUMN_SNAMECO + " TEXT, " +
                COLUMN_EMAILCO + " TEXT, " +
                COLUMN_MOBILECO + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SNAMECO);
        onCreate(db);
    }

    // Check if student exists by roll number (String format)
    public boolean isStudentExists(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SNAMECO, new String[]{COLUMN_ROLLNOCO},
                COLUMN_ROLLNOCO + "=?", new String[]{rollNo},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    // Add student with optional mobile and email
    public void addStudent(String name, String rollNo, String mobileNo, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SNAMECO, name);
        values.put(COLUMN_ROLLNOCO, rollNo);

        // Only insert mobile number if provided
        if (mobileNo != null && !mobileNo.isEmpty()) {
            values.put(COLUMN_MOBILECO, mobileNo);
        }

        // Only insert email if provided
        if (email != null && !email.isEmpty()) {
            values.put(COLUMN_EMAILCO, email);
        }

        long result = db.insert(TABLE_SNAMECO, null, values);
        if (result == -1) {
            Log.e("DatabaseHelperIT3", "Failed to insert student: " + rollNo);
        } else {
            Log.d("DatabaseHelperIT3", "Successfully inserted student: " + rollNo);
        }
    }

    // Get all students from the database
    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_SNAMECO + " ORDER BY " + COLUMN_ROLLNOCO + " ASC";
        return db.rawQuery(query, null);
    }

    // Check if student exists by roll number (String format)
    public boolean isStudentExists1(String rollNo) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_SNAMECO,
                new String[]{COLUMN_ROLLNOCO}, // Only need to check the roll number
                COLUMN_ROLLNOCO + "=?", // WHERE clause
                new String[]{rollNo}, // Arguments for the WHERE clause
                null,
                null,
                null
        );

        boolean exists = cursor.getCount() > 0; // Check if any rows are returned
        cursor.close();
        db.close();
        return exists;
    }

    // Check if student exists by roll number (int format)
    public boolean studentExists(int roll) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SNAMECO, null, COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Update student details with optional mobile and email
    public boolean updateStudentDetails(int roll, String name, String email, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_SNAMECO, name);

        // Only update email if provided
        if (email != null && !email.isEmpty()) {
            contentValues.put(COLUMN_EMAILCO, email);
        }

        // Only update mobile number if provided
        if (mobile != null && !mobile.isEmpty()) {
            contentValues.put(COLUMN_MOBILECO, mobile);
        }

        int result = db.update(TABLE_SNAMECO, contentValues, COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)});
        db.close();
        return result > 0;
    }

    // Delete student by roll number
    public boolean deleteStudent(int roll) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SNAMECO, COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)});
        db.close();
        return result > 0;
    }

    // Delete all students from the database
    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SNAMECO, null, null);
    }
}
