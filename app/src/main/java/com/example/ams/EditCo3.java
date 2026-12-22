package com.example.ams;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;


public class EditCo3 extends AppCompatActivity {
    private EditText edtRoll, edtName, edtEmail, edtMobile;
    private Button btnUpdate, btnDelete,btnAllDelete;
    private DatabaseHelperCo3 dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_co3);

        edtRoll = findViewById(R.id.edtRoll);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtMobile = findViewById(R.id.edtMobile);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnAllDelete = findViewById(R.id.btnAllDelete);
        dbHelper = new DatabaseHelperCo3(this);

        // Update button onClick
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int roll = Integer.parseInt(edtRoll.getText().toString());
                String name = edtName.getText().toString();
                String email = edtEmail.getText().toString();
                String mobile = edtMobile.getText().toString();

                // Check if the student exists
                if (dbHelper.isStudentExists1(String.valueOf(roll))) {
                    // Update the student details
                    boolean updated = dbHelper.updateStudentDetails2(String.valueOf(roll), name, email, mobile);
                    if (updated) {
                        Toast.makeText(EditCo3.this, "Student details updated successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(EditCo3.this, "Failed to update student details.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditCo3.this, "Student not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Delete button onClick
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int roll = Integer.parseInt(edtRoll.getText().toString());

                // Check if the student exists
                if (dbHelper.isStudentExists1(String.valueOf(roll))) {
                    // Delete the student details
                    boolean deleted = dbHelper.deleteStudent2(String.valueOf(roll));
                    if (deleted) {
                        Toast.makeText(EditCo3.this, "Student deleted successfully!", Toast.LENGTH_SHORT).show();
                        // Clear the input fields
                        edtName.setText("");
                        edtEmail.setText("");
                        edtMobile.setText("");
                    } else {
                        Toast.makeText(EditCo3.this, "Failed to delete student details.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditCo3.this, "Student not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnAllDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(EditCo3.this)
                        .setTitle("Delete All Students")
                        .setMessage("Are you sure you want to delete all student records?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                dbHelper.deleteAllStudents();
                                Toast.makeText(EditCo3.this, "All students deleted successfully!", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }


}