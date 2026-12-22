package com.example.ams;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelperCo2 extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SyStudentDBCo.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "Studentsco";
    private static final String COLUMN_ID = "idco";
    private static final String COLUMN_NAME = "nameco";
    private static final String COLUMN_ROLL_NO = "rollnoco";
    private static final String COLUMN_MOBILE = "mobileco";
    private static final String COLUMN_EMAIL = "emailco";

    public DatabaseHelperCo2(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ROLL_NO + " TEXT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_MOBILE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void addStudent(String name, String rollNo, String mobileNo, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_ROLL_NO, rollNo);
        values.put(COLUMN_MOBILE, mobileNo); // can be null or empty
        values.put(COLUMN_EMAIL, email);     // can be null or empty

        long result = db.insert(TABLE_NAME, null, values);
        if (result == -1) {
            Log.e("DatabaseHelperCo2", "Failed to insert student: " + rollNo);
        } else {
            Log.d("DatabaseHelperCo2", "Successfully inserted student: " + rollNo);
        }
    }

    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_ROLL_NO + " ASC";
        return db.rawQuery(query, null);
    }

    public boolean isStudentExists(String rollNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{COLUMN_ROLL_NO},
                COLUMN_ROLL_NO + " = ?",
                new String[]{rollNo},
                null, null, null
        );

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }

    public boolean updateStudent(String rollNo, String name, String email, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_MOBILE, mobile);

        int result = db.update(TABLE_NAME, values, COLUMN_ROLL_NO + " = ?", new String[]{rollNo});
        db.close();
        return result > 0;
    }

    public boolean deleteStudent(String rollNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COLUMN_ROLL_NO + " = ?", new String[]{rollNo});
        db.close();
        return result > 0;
    }

    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
        db.close();
    }
}
