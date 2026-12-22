package com.example.ams;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class AttCo2 extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "syattendanceco.db";
    private static final int DATABASE_VERSION = 1;

    // Create table SQL query
    private static final String CREATE_TABLE = "CREATE TABLE students (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "rollNo TEXT, " +
            "name TEXT, " +
            "attendance INTEGER, " + // 1 for Present, 0 for Absent
            "date TEXT)";

    public AttCo2(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    // Update the method to insert or update attendance with date
    public boolean updateAttendance2(String rollNo, String attendance, String name, String date) {
        SQLiteDatabase db = null;
        boolean success = false;

        try {
            db = this.getWritableDatabase();
            db.beginTransaction();  // Begin the transaction

            ContentValues contentValues = new ContentValues();
            contentValues.put("rollNo", rollNo);  // Insert roll number
            contentValues.put("attendance", attendance.equals("Present") ? 1 : 0);  // Convert "Present" or "Absent" to 1 or 0
            contentValues.put("name", name);
            contentValues.put("date", date);  // Store the current date

            // Try to update the existing record
            long result = db.update("students", contentValues, "rollNo = ? AND date = ?", new String[]{rollNo, date});

            if (result == 0) {  // No rows updated, try inserting a new record
                long insertResult = db.insert("students", null, contentValues);
                success = insertResult != -1;  // -1 indicates an error in insertion
            } else {
                success = true;
            }

            db.setTransactionSuccessful();  // Mark the transaction as successful
        } catch (SQLException e) {
            Log.e("Attendance", "Error updating attendance", e);  // Log the error message
        } finally {
            if (db != null) {
                db.endTransaction();  // End the transaction
                db.close();  // Always close the database to avoid memory leaks
            }
        }

        return success;
    }

    // Fetch all students for a specific date
    public Cursor getAllStudentsForDate2(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM students WHERE date = ? ORDER BY rollNo ASC", new String[]{date});

        } catch (SQLException e) {
            e.printStackTrace();  // Log any errors
        }
        return cursor;
    }
    public Cursor getAllStudents2() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("students", null, null, null, null, null, null);
        if (cursor == null || cursor.getCount() == 0) {
            // Handle the case where there are no students
        }
        return cursor;
    }
    public Cursor getStudentByRollNop2(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Modify the query to filter for only Present students (attendance = 1)
        String query = "SELECT * FROM students WHERE rollNo = ? AND attendance = 1";
        return db.rawQuery(query, new String[]{rollNo});
    }
    public Cursor getStudentByRollNoa2(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Modify the query to filter for only Present students (attendance = 1)
        String query = "SELECT * FROM students WHERE rollNo = ? AND attendance = 0";
        return db.rawQuery(query, new String[]{rollNo});
    }
    public Cursor getStudentByRollNo1(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Modify the query to filter for only Present students (attendance = 1)
        String query = "SELECT * FROM students WHERE rollNo = ?";
        return db.rawQuery(query, new String[]{rollNo});
    }
    public Cursor getStudentAttendanceByRollNo(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM students WHERE rollNo = ?", new String[]{rollNo});
    }
    public Cursor getAbsentStudentsForDate1(String date) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Replace 'attendance_table' with your actual table name
        // Replace 'status' with the actual column name that stores 'Absent' or 'Present'
        return db.rawQuery(
                "SELECT * FROM students WHERE date = ? AND attendance = 0 ",
                new String[]{date}
        );
    }
    public Cursor getPresentStudentsForDate1(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM students WHERE date = ? AND attendance = 1 ",
                new String[]{date}
        );
    }
}
