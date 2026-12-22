package com.example.ams;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditCo extends AppCompatActivity {

    private EditText edtRoll, edtName, edtEmail, edtMobile;
    private Button btnUpdate, btnDelete, btnAllDelete;
    private DatabaseHelperCo dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_co);

        edtRoll = findViewById(R.id.edtRoll);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtMobile = findViewById(R.id.edtMobile);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnAllDelete = findViewById(R.id.btnAllDelete); // New button

        dbHelper = new DatabaseHelperCo(this);

        // Update student
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rollStr = edtRoll.getText().toString().trim();
                String name = edtName.getText().toString();
                String email = edtEmail.getText().toString();
                String mobile = edtMobile.getText().toString();

                if (rollStr.isEmpty()) {
                    Toast.makeText(EditCo.this, "Enter Roll Number", Toast.LENGTH_SHORT).show();
                    return;
                }

                int roll = Integer.parseInt(rollStr);

                if (dbHelper.studentExists(roll)) {
                    boolean updated = dbHelper.updateStudentDetails(roll, name, email, mobile);
                    if (updated) {
                        Toast.makeText(EditCo.this, "Student details updated successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(EditCo.this, "Failed to update student details.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditCo.this, "Student not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Delete single student
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rollStr = edtRoll.getText().toString().trim();

                if (rollStr.isEmpty()) {
                    Toast.makeText(EditCo.this, "Enter Roll Number", Toast.LENGTH_SHORT).show();
                    return;
                }

                int roll = Integer.parseInt(rollStr);

                if (dbHelper.studentExists(roll)) {
                    boolean deleted = dbHelper.deleteStudent(roll);
                    if (deleted) {
                        Toast.makeText(EditCo.this, "Student deleted successfully!", Toast.LENGTH_SHORT).show();
                        edtName.setText("");
                        edtEmail.setText("");
                        edtMobile.setText("");
                    } else {
                        Toast.makeText(EditCo.this, "Failed to delete student details.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditCo.this, "Student not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Delete all students
        btnAllDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(EditCo.this)
                        .setTitle("Delete All Students")
                        .setMessage("Are you sure you want to delete all student records?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                dbHelper.deleteAllStudents();
                                Toast.makeText(EditCo.this, "All students deleted successfully!", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }
}
