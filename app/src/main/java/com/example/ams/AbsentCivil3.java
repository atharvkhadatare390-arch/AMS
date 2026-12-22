package com.example.ams;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AbsentCivil3 extends AppCompatActivity {

    private EditText editTextRollNo;
    private Button submitButton;
    private TableLayout tableLayout;
    private AttCivil3 dbHelper;
    private String selectedDate = "";
    private TextView absentPercentageText; // TextView for displaying absent percentage

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_absent_civil3);

        // Initialize views
        submitButton = findViewById(R.id.buttonSelectDate);
        tableLayout = findViewById(R.id.tableLayout1);
        // Initialize the absent percentage TextView
        dbHelper = new AttCivil3(this);

        // Handle the submit button click event
        submitButton.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                AbsentCivil3.this,
                (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                    selectedDate = formatDate(selectedYear, selectedMonth, selectedDayOfMonth);
                    fetchDataForDate(selectedDate);
                },
                year, month, dayOfMonth
        );

        datePickerDialog.show();
    }

    private String formatDate(int year, int month, int dayOfMonth) {
        month += 1;
        return year + "-" + (month < 10 ? "0" + month : month) + "-" +
                (dayOfMonth < 10 ? "0" + dayOfMonth : dayOfMonth);
    }

    private void fetchDataForDate(String selectedDate) {
        // Clear previous table data (except headers, if any)
        int childCount = tableLayout.getChildCount();
        if (childCount > 1) {
            tableLayout.removeViews(1, childCount - 1);
        }

        // Add table headers (optional: you can check if headers already exist)
        if (tableLayout.getChildCount() == 0) {
            TableRow headerRow = new TableRow(this);

            TextView rollNoHeader = new TextView(this);
            rollNoHeader.setText("Roll No");
            rollNoHeader.setPadding(8, 8, 8, 8);
            headerRow.addView(rollNoHeader);

            TextView nameHeader = new TextView(this);
            nameHeader.setText("Name");
            nameHeader.setPadding(8, 8, 8, 8);
            headerRow.addView(nameHeader);

            TextView dateHeader = new TextView(this);
            dateHeader.setText("Date");
            dateHeader.setPadding(8, 8, 8, 8);
            headerRow.addView(dateHeader);

            TextView statusHeader = new TextView(this);
            statusHeader.setText("Status");
            statusHeader.setPadding(8, 8, 8, 8);
            headerRow.addView(statusHeader);

            tableLayout.addView(headerRow);
        }

        Cursor cursor = dbHelper.getAbsentStudentsForDate1(selectedDate);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String rollNo = cursor.getString(cursor.getColumnIndexOrThrow("rollNo"));
                String studentName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String attendanceDate = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                TableRow row = new TableRow(this);

                TextView rollNoText = new TextView(this);
                rollNoText.setText(rollNo);
                rollNoText.setPadding(8, 8, 8, 8);
                row.addView(rollNoText);

                TextView nameText = new TextView(this);
                nameText.setText(studentName);
                nameText.setPadding(8, 8, 8, 8);
                row.addView(nameText);

                TextView dateText = new TextView(this);
                dateText.setText(attendanceDate);
                dateText.setPadding(8, 8, 8, 8);
                row.addView(dateText);

                TextView statusText = new TextView(this);
                statusText.setText("Absent");
                statusText.setPadding(8, 8, 8, 8);
                row.addView(statusText);

                tableLayout.addView(row);
            } while (cursor.moveToNext());
        } else {
            Log.e("AbsentCivil", "No data found for the selected date: " + selectedDate);
            Toast.makeText(AbsentCivil3.this, "No data found for the selected date", Toast.LENGTH_SHORT).show();
        }

        if (cursor != null) {
            cursor.close();
        }
    }
}
