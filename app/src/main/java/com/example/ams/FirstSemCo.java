package com.example.ams;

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

public class FirstSemCo extends AppCompatActivity {

    private Button btnAddCo, btnEditCo, saveButton, avg;
    private TableLayout tableLayout;
    private DatabaseHelperCo databaseHelperCo;
    private AttCo db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_sem_co);

        databaseHelperCo = new DatabaseHelperCo(this);
        db = new AttCo(this);
        tableLayout = findViewById(R.id.tableLayout);

        btnAddCo = findViewById(R.id.btnAddCo);
        btnEditCo = findViewById(R.id.btneditco);
        saveButton = findViewById(R.id.btnSave);
        avg = findViewById(R.id.btnavg);

        btnAddCo.setOnClickListener(view -> {
            Toast.makeText(FirstSemCo.this, "Add Student Clicked", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(FirstSemCo.this, AddStudentCo.class));
        });

        btnEditCo.setOnClickListener(view -> {
            Toast.makeText(FirstSemCo.this, "Edit Student Clicked", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(FirstSemCo.this, EditCo.class));
        });

        saveButton.setOnClickListener(v -> {
            String currentDate = getCurrentDate();
            Log.d("Attendance", "Save Button Clicked, Current Date: " + currentDate);

            for (int i = 1; i < tableLayout.getChildCount(); i++) {
                TableRow row = (TableRow) tableLayout.getChildAt(i);

                TextView tvRollNo = (TextView) row.getChildAt(0);
                String rollNo = tvRollNo.getText().toString();

                TextView tvName = (TextView) row.getChildAt(1);
                String name = tvName.getText().toString();

                RadioGroup radioGroup = (RadioGroup) row.getChildAt(2);
                int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                RadioButton radioButton = row.findViewById(selectedRadioButtonId);
                String attendance = radioButton.getText().toString();

                boolean isUpdated = db.updateAttendance(rollNo, attendance, name, currentDate);

                if (isUpdated) {
                    Toast.makeText(FirstSemCo.this, "Attendance saved for Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(FirstSemCo.this, "Failed to save attendance for Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
                }
            }

            exportAttendanceToCSV(currentDate);
        });

        avg.setOnClickListener(view -> {
            Intent i = new Intent(FirstSemCo.this, AverageCo.class);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentsIntoTable();
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(new Date());
    }

    private void exportAttendanceToCSV(String date) {
        StringBuilder csvData = new StringBuilder();
        csvData.append("Roll No, Name, Attendance\n");

        Cursor cursor = db.getAllStudentsForDate(date);
        while (cursor.moveToNext()) {
            String rollNo = cursor.getString(1);
            String name = cursor.getString(2);
            String attendance = cursor.getInt(3) == 1 ? "Present" : "Absent";
            csvData.append(rollNo).append(", ").append(name).append(", ").append(attendance).append("\n");
        }

        cursor.close();

        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File computerDir = new File(documentsDir, "Computer");

            if (!computerDir.exists()) {
                boolean dirCreated = computerDir.mkdirs();
                if (!dirCreated) {
                    Log.d("Directory", "Failed to create Computer directory.");
                }
            }

            File file = new File(computerDir, "fyattendance_data_co_" + date + ".csv");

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
