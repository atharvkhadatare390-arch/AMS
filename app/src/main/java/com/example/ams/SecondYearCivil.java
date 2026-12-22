package com.example.ams;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SecondYearCivil extends AppCompatActivity {

    private Button btnAddIT, btnEditIT, saveButton,avg;
    private TableLayout tableLayout;
    private DatabaseHelperCivil2 databaseHelperCo;
    private AttCivil2 db;  // Make sure to initialize this properly in your code.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second_year_civil);

        // Initialize views and database helper
        databaseHelperCo = new DatabaseHelperCivil2(this);
        db = new AttCivil2(this); // Assuming AttCo is your database handler for attendance.
        tableLayout = findViewById(R.id.tableLayout);

        btnAddIT = findViewById(R.id.btnAddCo);
        btnEditIT = findViewById(R.id.btneditco);
        saveButton = findViewById(R.id.btnSave);
        avg=findViewById(R.id.btnavg);

        // Load data into the table

        // Set listeners for buttons
        btnAddIT.setOnClickListener(view -> {
            Toast.makeText(SecondYearCivil.this, "Button Clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SecondYearCivil.this, AddCivil2.class);
            startActivity(intent);
        });

        btnEditIT.setOnClickListener(view -> {
            Toast.makeText(SecondYearCivil.this, "Button Clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SecondYearCivil.this, EditCivil2.class);
            startActivity(intent);
        });

        // Save button listener
        saveButton.setOnClickListener(v -> {
            String currentDate = getCurrentDate();
            Log.d("Attendance", "Save Button Clicked, Current Date: " + currentDate);

            // Loop through each row in the TableLayout
            for (int i = 1; i < tableLayout.getChildCount(); i++) {
                TableRow row = (TableRow) tableLayout.getChildAt(i);

                // Skip header row

                // Get Roll No
                TextView tvRollNo = (TextView) row.getChildAt(0);
                String rollNo = tvRollNo.getText().toString();

                TextView tvName = (TextView) row.getChildAt(1);
                String name = tvName.getText().toString();
                // Get selected attendance
                RadioGroup radioGroup = (RadioGroup) row.getChildAt(2);
                int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                RadioButton radioButtonYes = row.findViewById(selectedRadioButtonId);
                String attendance = radioButtonYes.getText().toString();

                Log.d("Attendance", "Roll No: " + rollNo + ", Attendance: " + attendance);

                // Save attendance to database
                boolean isUpdated = db.updateAttendance(rollNo, attendance,name, currentDate);

                if (isUpdated) {
                    Log.d("Attendance", "Attendance saved for Roll No: " + rollNo);
                    Toast.makeText(SecondYearCivil.this, "Attendance saved for Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
                } else {
                    Log.d("Attendance", "Failed to save attendance for Roll No: " + rollNo);
                    Toast.makeText(SecondYearCivil.this, "Failed to save attendance for Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
                }
            }

            // Export to CSV
            exportAttendanceToCSV(currentDate);
        });
        avg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i=new Intent(SecondYearCivil.this,AverageCivil2.class);
                startActivity(i);
            }
        });

    }
    @Override
    protected void onResume() {
        super.onResume();
        loadStudentsIntoTable();
    }
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Correct SimpleDateFormat import
        return sdf.format(new Date()); // Get the current date in yyyy-MM-dd format
    }

    private void exportAttendanceToCSV(String date) {
        StringBuilder csvData = new StringBuilder();
        csvData.append("Roll No, Name, Attendance\n");  // Add header

        // Fetch attendance data for the current date
        Cursor cursor1 = db.getAllStudentsForDate(date); // Fetch students for the specific date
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
            File itDir = new File(documentsDir, "Civil");
            if (!itDir.exists()) {
                boolean dirCreated = itDir.mkdirs(); // Create the directory
                if (dirCreated) {
                    Log.d("Directory", "Directory created.");
                } else {
                    Log.d("Directory", "Failed to create Computer directory.");
                }
            }

// Now create the file inside the "Computer" directory
            File file = new File(itDir, "Sy_civil" + date + ".csv");

            try {
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(csvData.toString().getBytes());
                fos.close();
                Toast.makeText(SecondYearCivil.this, "Data exported to " + file.getAbsolutePath() + " successfully!", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(SecondYearCivil.this, "Error exporting data to Documents", Toast.LENGTH_SHORT).show();
            }

        }
    }
    private void loadStudentsIntoTable() {
        Cursor cursor = databaseHelperCo.getAllStudents();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No student records found.", Toast.LENGTH_SHORT).show();
            return;
        }

        tableLayout.removeAllViews(); // Clear all views including any previous headers

        // ✅ Add header row first
        TableRow headerRow = new TableRow(this);

        TextView headerRollNo = createHeaderTextView("Roll No");
        TextView headerName = createHeaderTextView("Name");
        TextView headerAttendance = createHeaderTextView("Attendance");

        headerRow.addView(headerRollNo);
        headerRow.addView(headerName);
        headerRow.addView(headerAttendance);
        tableLayout.addView(headerRow); // Add header to table

        // ✅ Now load student data rows
        while (cursor.moveToNext()) {
            TableRow row = new TableRow(this);

            String rollNo = cursor.getString(1);
            String name = cursor.getString(2);
            String attendance = cursor.getInt(3) == 1 ? "Present" : "Absent";

            TextView tvRollNo = createTextView(rollNo);
            TextView tvName = createTextView(name);

            RadioGroup radioGroup = new RadioGroup(this);
            radioGroup.setOrientation(RadioGroup.VERTICAL);
            radioGroup.setPadding(10, 8, 10, 8);

            RadioButton radioButtonYes = new RadioButton(this);
            radioButtonYes.setText("Present");
            radioGroup.addView(radioButtonYes);

            RadioButton radioButtonNo = new RadioButton(this);
            radioButtonNo.setText("Absent");
            radioGroup.addView(radioButtonNo);

            if (attendance.equals("Absent")) {
                radioButtonYes.setChecked(true);
                row.setBackgroundColor(Color.GREEN);
            } else {
                radioButtonNo.setChecked(true);
                row.setBackgroundColor(Color.RED);
            }

            radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                String selectedOption = checkedId == radioButtonYes.getId() ? "Present" : "Absent";
                row.setBackgroundColor(selectedOption.equals("Present") ? Color.GREEN : Color.RED);
            });

            row.addView(tvRollNo);
            row.addView(tvName);
            row.addView(radioGroup);
            tableLayout.addView(row);
        }

        cursor.close();
    }


    private TextView createTextView(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(8, 8, 8, 8);
        textView.setGravity(Gravity.CENTER);
        return textView;
    }
    private TextView createHeaderTextView(String text) {
        TextView header = new TextView(this);
        header.setText(text);
        header.setGravity(Gravity.CENTER);
        header.setPadding(12, 12, 12, 12);
        header.setBackgroundColor(Color.LTGRAY);
        return header;
    }
}
