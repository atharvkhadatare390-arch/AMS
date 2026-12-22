package com.example.ams;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelperCo extends SQLiteOpenHelper {

    private static final String DATABASE_NAME_Co = "StudentDBCo";
    private static final int DATABASE_VERSIONCO = 1;

    private static final String TABLE_SNAMECO = "Studentsco";
    private static final String COLUMN_SIDCO = "idco";
    private static final String COLUMN_SNAMECO = "nameco";
    private static final String COLUMN_ROLLNOCO = "rollnoco";
    private static final String COLUMN_MOBILECO = "mobileco";
    private static final String COLUMN_EMAILCO = "emailco";

    public DatabaseHelperCo(Context context) {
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

    public void addStudent(String name, String rollNo, String mobileNo, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_SNAMECO, name);
        values.put(COLUMN_ROLLNOCO, rollNo);

        // Optional fields
        if (mobileNo != null && !mobileNo.trim().isEmpty()) {
            values.put(COLUMN_MOBILECO, mobileNo);
        }

        if (email != null && !email.trim().isEmpty()) {
            values.put(COLUMN_EMAILCO, email);
        }

        long result = db.insert(TABLE_SNAMECO, null, values);
        if (result == -1) {
            Log.e("DatabaseHelperCo", "Failed to insert student: " + rollNo);
        } else {
            Log.d("DatabaseHelperCo", "Successfully inserted student: " + rollNo);
        }
    }

    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_SNAMECO + " ORDER BY " + COLUMN_ROLLNOCO + " ASC";
        return db.rawQuery(query, null);
    }

    public boolean isStudentExists1(String rollNo) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_SNAMECO,
                new String[]{COLUMN_ROLLNOCO},
                COLUMN_ROLLNOCO + "=?",
                new String[]{rollNo},
                null,
                null,
                null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean studentExists(int roll) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SNAMECO, null,
                COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean updateStudentDetails(int roll, String name, String email, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_SNAMECO, name);

        // Optional fields
        if (email != null && !email.trim().isEmpty()) {
            contentValues.put(COLUMN_EMAILCO, email);
        } else {
            contentValues.putNull(COLUMN_EMAILCO);
        }

        if (mobile != null && !mobile.trim().isEmpty()) {
            contentValues.put(COLUMN_MOBILECO, mobile);
        } else {
            contentValues.putNull(COLUMN_MOBILECO);
        }

        int result = db.update(TABLE_SNAMECO, contentValues,
                COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)});
        db.close();

        return result > 0;
    }

    public boolean deleteStudent(int roll) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SNAMECO,
                COLUMN_ROLLNOCO + " = ?", new String[]{String.valueOf(roll)});
        db.close();
        return result > 0;
    }

    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SNAMECO, null, null);
    }
}
