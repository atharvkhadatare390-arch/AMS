package com.example.ams;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.DatePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

public class TotalCivil extends AppCompatActivity {

    private TableLayout tableLayout;
    private AttCivil dbHelper;
    private Button dateButton, saveButton;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_total_civil);

        tableLayout = findViewById(R.id.tableLayout);
        dateButton = findViewById(R.id.buttonFetch);
        dbHelper = new AttCivil(this);
        saveButton = findViewById(R.id.buttonSave);

        dateButton.setOnClickListener(v -> showDatePickerDialog());

        saveButton.setOnClickListener(v -> {
            if (selectedDate != null) {
                exportAttendanceToCSV(selectedDate);
            } else {
                Toast.makeText(TotalCivil.this, "Please select a date first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                TotalCivil.this,
                (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                    selectedDate = formatDate(selectedYear, selectedMonth, selectedDayOfMonth);
                    fetchAttendanceData(selectedDate);
                },
                year, month, dayOfMonth
        );

        datePickerDialog.show();
    }

    private String formatDate(int year, int month, int dayOfMonth) {
        month = month + 1;
        return year + "-" + (month < 10 ? "0" + month : month) + "-" + (dayOfMonth < 10 ? "0" + dayOfMonth : dayOfMonth);
    }

    private void fetchAttendanceData(String date) {
        Cursor cursor = dbHelper.getAllStudentsForDate(date);

        tableLayout.removeViewsInLayout(1, tableLayout.getChildCount() - 1);

        TableRow headerRow = new TableRow(this);

        TextView rollNoHeader = createHeaderTextView("Roll No");
        TextView nameHeader = createHeaderTextView("Name");
        TextView attendanceHeader = createHeaderTextView("Attendance");

        headerRow.addView(rollNoHeader);
        headerRow.addView(nameHeader);
        headerRow.addView(attendanceHeader);

        tableLayout.addView(headerRow);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String rollNo = cursor.getString(cursor.getColumnIndex("rollNo"));
                String name = cursor.getString(cursor.getColumnIndex("name"));
                String attendance = cursor.getString(cursor.getColumnIndex("attendance"));

                TableRow row = new TableRow(this);

                TextView rollNoTextView = createDataTextView(rollNo);
                rollNoTextView.setPadding(8, 8, 8, 8);

                TextView nameTextView = createDataTextView(name);
                nameTextView.setPadding(8, 8, 8, 8);

                TextView attendanceTextView = new TextView(this);
                attendanceTextView.setTextSize(10); // 👈 Set text size to 10sp
                attendanceTextView.setPadding(8, 8, 8, 8);

                if ("1".equals(attendance)) {
                    attendanceTextView.setText("Present");
                } else if ("0".equals(attendance)) {
                    attendanceTextView.setText("Absent");
                } else {
                    attendanceTextView.setText("N/A");
                }

                row.addView(rollNoTextView);
                row.addView(nameTextView);
                row.addView(attendanceTextView);

                tableLayout.addView(row);

            } while (cursor.moveToNext());

            cursor.close();
        }
    }

    private void exportAttendanceToCSV(String date) {
        StringBuilder csvData = new StringBuilder();
        csvData.append("Roll No, Name, Attendance\n");

        Cursor cursor = dbHelper.getAllStudentsForDate(date);
        while (cursor.moveToNext()) {
            String rollNo = cursor.getString(1);
            String name = cursor.getString(2);
            String attendance = cursor.getInt(3) == 1 ? "Present" : "Absent";

            csvData.append(rollNo).append(", ").append(name).append(", ").append(attendance).append("\n");
        }

        cursor.close();

        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File civilDir = new File(documentsDir, "Civil");

            if (!civilDir.exists()) {
                boolean dirCreated = civilDir.mkdirs();
                if (!dirCreated) {
                    Log.d("Directory", "Failed to create Civil directory.");
                }
            }

            File file = new File(civilDir, "attendance_civil_" + date + ".csv");

            try {
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(csvData.toString().getBytes());
                fos.close();
                Toast.makeText(this, "Data exported to " + file.getAbsolutePath(), Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error exporting data", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Utility method for creating header TextViews with 10sp size and bold
    private TextView createHeaderTextView(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(8, 8, 8, 8);
        textView.setTextSize(10); // 👈 10sp for header
        textView.setTypeface(null, Typeface.BOLD);
        return textView;
    }

    // Utility method for creating regular cell TextViews with 10sp size
    private TextView createDataTextView(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(10); // 👈 10sp for regular cell
        textView.setPadding(8, 8, 8, 8);
        return textView;
    }
}
