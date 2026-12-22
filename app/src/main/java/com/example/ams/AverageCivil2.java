package com.example.ams;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.Calendar;

public class AverageCivil2 extends AppCompatActivity {
    private CardView cardView1, cardView2, cardView3;
    private Button buttonSelectDate;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_average_civil2); // Adjust the layout file name accordingly

        // Initialize UI components
        buttonSelectDate = findViewById(R.id.buttonSelectDate);
        cardView1 = findViewById(R.id.cardview1);
        cardView2 = findViewById(R.id.cardview2);
        cardView3 = findViewById(R.id.cardview3);

        // Set up the button to trigger DatePickerDialog
        buttonSelectDate.setOnClickListener(v -> showDatePickerDialog());

        // Set onClick listeners for the card views
        cardView1.setOnClickListener(v -> {
            Intent intent = new Intent( AverageCivil2.this, TotalCivil2.class);
            startActivity(intent);
        });
        cardView2.setOnClickListener(v -> {
            Intent intent = new Intent( AverageCivil2.this, PresentCivil2.class);
            startActivity(intent);
        });
        cardView3.setOnClickListener(v -> {
            Intent intent = new Intent( AverageCivil2.this, AbsentCivil2.class);
            startActivity(intent);
        });
    }

    // Method to show DatePickerDialog to select a date
    private void showDatePickerDialog() {
        // Get the current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                AverageCivil2.this,
                (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                    // Format the selected date to "yyyy-MM-dd"
                    selectedDate = formatDate(selectedYear, selectedMonth, selectedDayOfMonth);
                    // Fetch and display the attendance data for the selected date
                    fetchDataForDate(selectedDate);
                },
                year, month, dayOfMonth // Initialize with current date
        );

        datePickerDialog.show();
    }

    // Method to format the selected date to "yyyy-MM-dd"
    private String formatDate(int year, int month, int dayOfMonth) {
        // Month is 0-indexed, so we need to add 1 to it
        month = month + 1;
        return year + "-" + (month < 10 ? "0" + month : month) + "-" + (dayOfMonth < 10 ? "0" + dayOfMonth : dayOfMonth);
    }

    // Method to query data for the specific date entered by the user
    private void fetchDataForDate(String date) {
        // Use the AttCo class (which is your SQLite helper) to fetch attendance data for the selected date
        AttCivil2 dbHelper = new AttCivil2(this); // Your database helper class
        Cursor cursor = dbHelper.getAllStudentsForDate(date);  // Query for all students' data on the selected date

        if (cursor != null && cursor.moveToFirst()) {
            // Process the data (e.g., total number of students, total present/absent students)
            int totalStudents = cursor.getCount();
            int totalPresent = 0;
            int totalAbsent = 0;

            do {
                int attendance = cursor.getInt(cursor.getColumnIndex("attendance"));
                if (attendance == 1) {
                    totalPresent++;
                } else {
                    totalAbsent++;
                }
            } while (cursor.moveToNext());

            // Update your UI with the results
            updateUI(totalStudents, totalPresent, totalAbsent);
        } else {
            Log.e("AverageCo", "No data found for the selected date: " + date); // Log the error for debugging
            Toast.makeText( AverageCivil2.this, "No data found for the selected date", Toast.LENGTH_SHORT).show();
        }

        // Close cursor after use
        if (cursor != null) {
            cursor.close();
        }
    }

    // Method to update UI with the results
    private void updateUI(int totalStudents, int totalPresent, int totalAbsent) {
        // Assuming you have TextViews with the IDs 'totalStudentsTextView', 'totalPresentTextView', etc.
        TextView totalStudentsTextView = findViewById(R.id.totalStudentsTextView);
        totalStudentsTextView.setText(String.valueOf(totalStudents));

        TextView totalPresentTextView = findViewById(R.id.totalPresentStudentsTextView);
        totalPresentTextView.setText(String.valueOf(totalPresent));

        TextView totalAbsentTextView = findViewById(R.id.totalAbsentStudentsTextView);
        totalAbsentTextView.setText(String.valueOf(totalAbsent));

        // Calculate percentages
        float presentPercentage = (totalStudents > 0) ? (totalPresent / (float) totalStudents) * 100 : 0;
        float absentPercentage = (totalStudents > 0) ? (totalAbsent / (float) totalStudents) * 100 : 0;

        // Update the percentage TextViews
        TextView presentPercentageTextView = findViewById(R.id.totalPresentStudentsPercentageTextView);
        presentPercentageTextView.setText(String.format("%.2f%%", presentPercentage));

        TextView absentPercentageTextView = findViewById(R.id.totalAbsentStudentsPercentageTextView);
        absentPercentageTextView.setText(String.format("%.2f%%", absentPercentage));
        // This represents the total students
    }
}
