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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TotalCivil2 extends AppCompatActivity {

    private TableLayout tableLayout;
    private AttCivil2 dbHelper;  // Reference to the database helper
    private Button dateButton, saveButton;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_total_civil2);

        // Initialize the TableLayout, Button for date selection, and the database helper
        tableLayout = findViewById(R.id.tableLayout);
        dateButton = findViewById(R.id.buttonFetch);  // Button to open DatePickerDialog
        dbHelper = new AttCivil2(this);
        saveButton = findViewById(R.id.buttonSave);

        // Set click listener for the date button
        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the DatePickerDialog when the button is clicked
                showDatePickerDialog();
            }
        });

        // Set click listener for the save button
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Save the data to Excel when the button is clicked
                if (selectedDate != null) {
                    exportAttendanceToCSV(selectedDate);
                } else {
                    Toast.makeText(TotalCivil2.this, "Please select a date first", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Method to display the DatePickerDialog
    private void showDatePickerDialog() {
        // Get the current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                TotalCivil2.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDayOfMonth) {
                        // Format the selected date to "yyyy-MM-dd"
                        selectedDate = formatDate(selectedYear, selectedMonth, selectedDayOfMonth);
                        // Fetch and display the attendance data for the selected date
                        fetchAttendanceData(selectedDate);
                    }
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

    // Method to fetch attendance data for a specific date
    private void fetchAttendanceData(String date) {
        // Get the data from the database for the selected date
        Cursor cursor = dbHelper.getAllStudentsForDate(date);

        // Clear any previous data from the table (except the header)
        tableLayout.removeViewsInLayout(1, tableLayout.getChildCount() - 1);

        // Create the table header
        TableRow headerRow = new TableRow(this);

        // Create and style the "Roll No" header
        TextView rollNoHeader = new TextView(this);
        rollNoHeader.setText("Roll No");
        rollNoHeader.setPadding(16, 8, 16, 8);
        rollNoHeader.setTypeface(null, Typeface.BOLD);

        // Create and style the "Name" header
        TextView nameHeader = new TextView(this);
        nameHeader.setText("Name");
        nameHeader.setPadding(56, 8, 26, 8);
        nameHeader.setTypeface(null, Typeface.BOLD);

        // Create and style the "Attendance" header
        TextView attendanceHeader = new TextView(this);
        attendanceHeader.setText("Attendance");
        attendanceHeader.setPadding(8, 8, 8, 8);
        attendanceHeader.setTypeface(null, Typeface.BOLD);

        // Add headers to the header row
        headerRow.addView(rollNoHeader);
        headerRow.addView(nameHeader);
        headerRow.addView(attendanceHeader);

        // Add the header row to the table
        tableLayout.addView(headerRow);

        // Loop through the cursor and add each row to the table
        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Extract the data from the cursor for each student
                String rollNo = cursor.getString(cursor.getColumnIndex("rollNo"));
                String name = cursor.getString(cursor.getColumnIndex("name"));
                String attendance = cursor.getString(cursor.getColumnIndex("attendance"));

                // Create a new TableRow for each student
                TableRow row = new TableRow(this);

                // Create and style the "Roll No" text view
                TextView rollNoTextView = new TextView(this);
                rollNoTextView.setText(rollNo);
                rollNoTextView.setPadding(26, 8, 16, 8);

                // Create and style the "Name" text view
                TextView nameTextView = new TextView(this);
                nameTextView.setText(name);
                nameTextView.setPadding(56, 8, 26, 8);

                // Create and style the "Attendance" text view
                TextView attendanceTextView = new TextView(this);

                // Check attendance value and set the text as "Present" or "Absent"
                if ("1".equals(attendance)) {  // Assuming "1" means Present
                    attendanceTextView.setText("Present");
                } else if ("0".equals(attendance)) {  // Assuming "0" means Absent
                    attendanceTextView.setText("Absent");
                } else {
                    attendanceTextView.setText("N/A");  // Default case for unexpected values
                }

                // Set padding for the attendance TextView
                attendanceTextView.setPadding(56, 8, 26, 8);

                // Add the TextViews to the TableRow
                row.addView(rollNoTextView);
                row.addView(nameTextView);
                row.addView(attendanceTextView);

                // Add the TableRow to the TableLayout
                tableLayout.addView(row);

            } while (cursor.moveToNext());

            cursor.close();  // Close the cursor after use
        }
    }

    private void exportAttendanceToCSV(String date) {
        StringBuilder csvData = new StringBuilder();
        csvData.append("Roll No, Name, Attendance\n");  // Add header

        // Fetch attendance data for the current date
        Cursor cursor1 = dbHelper.getAllStudentsForDate(date); // Fetch students for the specific date
        while (cursor1.moveToNext()) {
            String rollNo = cursor1.getString(1);
            String name = cursor1.getString(2);
            String attendance = cursor1.getInt(3) == 1 ? "Present" : "Absent"; // Convert 1/0 to text

            // Append data to CSV
            csvData.append(rollNo).append(", ").append(name).append(", ").append(attendance).append("\n");
        }

        cursor1.close();
        // Save the CSV to the Documents directory with the date in the filename
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            // Assuming documentsDir is the Documents directory on external storage
            File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);

            // Create the "Computer" directory inside Documents if it doesn't exist
            File computerDir = new File(documentsDir, "Civil");
            if (!computerDir.exists()) {
                boolean dirCreated = computerDir.mkdirs(); // Create the directory
                if (dirCreated) {
                    Log.d("Directory", "Directory created.");
                } else {
                    Log.d("Directory", "Failed to create Computer directory.");
                }
            }

            // Now create the file inside the "Computer" directory
            File file = new File(computerDir, "attendance_civil" + date + ".csv");

            try {
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(csvData.toString().getBytes());
                fos.close();
                Toast.makeText(TotalCivil2.this, "Data exported to " + file.getAbsolutePath() + " successfully!", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(TotalCivil2.this, "Error exporting data to Documents", Toast.LENGTH_SHORT).show();
            }

        }
    }

}
