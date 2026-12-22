package com.example.ams;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class AddCivil3 extends AppCompatActivity {

    private EditText etFullNameco, etRollNoco, etMobileNoco, etEmailco;
    private Button btnRegisterco, btnUploadCsv, btnSampleFile;
    private DatabaseHelperCivil3 dbHelperco;

    private static final int PICK_FILE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_civil3);

        etFullNameco = findViewById(R.id.et_fullnameco);
        etRollNoco = findViewById(R.id.et_rollnoco);
        etMobileNoco = findViewById(R.id.et_mobilenoco);
        etEmailco = findViewById(R.id.et_emailco);
        btnRegisterco = findViewById(R.id.registerButtonCo);
        btnUploadCsv = findViewById(R.id.uploadButtonCo);
        btnSampleFile = findViewById(R.id.sampleButtonCo);

        dbHelperco = new DatabaseHelperCivil3(this);

        btnRegisterco.setOnClickListener(v -> registerStudent());
        btnUploadCsv.setOnClickListener(v -> checkPermissions());
        btnSampleFile.setOnClickListener(v -> downloadSampleCSV());
    }

    private void registerStudent() {
        String name = etFullNameco.getText().toString().trim();
        String rollNo = etRollNoco.getText().toString().trim();
        String mobileNo = etMobileNoco.getText().toString().trim();
        String email = etEmailco.getText().toString().trim();

        if (name.isEmpty() || rollNo.isEmpty()) {
            Toast.makeText(this, "Name and Roll No are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelperco.isStudentExists1(rollNo)) {
            Toast.makeText(this, "Student with this Roll Number already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate email only if it's entered
        if (!email.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate mobile only if it's entered
        if (!mobileNo.isEmpty() && !mobileNo.matches("\\d{10}")) {
            Toast.makeText(this, "Please enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelperco.addStudent(name, rollNo, mobileNo, email);
        Toast.makeText(this, "Student registered successfully", Toast.LENGTH_SHORT).show();
        clearFields();
    }

    private void clearFields() {
        etFullNameco.setText("");
        etRollNoco.setText("");
        etMobileNoco.setText("");
        etEmailco.setText("");
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                openFilePicker();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                openFilePicker();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openFilePicker();
            } else {
                Toast.makeText(this, "Permission denied! Redirecting to settings.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            }
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select a CSV File"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri fileUri = data.getData();
            if (fileUri != null) {
                try (InputStream inputStream = getContentResolver().openInputStream(fileUri)) {
                    processCsvFile(inputStream);
                } catch (Exception e) {
                    Log.e("FileUpload", "Error reading file", e);
                    Toast.makeText(this, "Error reading file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void processCsvFile(InputStream inputStream) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            int addedStudents = 0;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) continue; // Skip header

                String[] columns = line.split(",");
                if (columns.length >= 2) { // At least roll no and name are required
                    String rollNo = columns[0].trim();
                    String name = columns[1].trim();
                    String mobileNo = (columns.length >= 3) ? columns[2].trim() : "";
                    String email = (columns.length >= 4) ? columns[3].trim() : "";

                    if (!dbHelperco.isStudentExists(rollNo)) {
                        dbHelperco.addStudent(name, rollNo, mobileNo, email);
                        addedStudents++;
                    }
                }
            }

            reader.close();
            Toast.makeText(this, addedStudents + " students added from CSV", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error processing CSV file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    private void downloadSampleCSV() {
        try {
            String sampleData = "roll no,name,mobile,email\n" +
                    "101,John Doe,9876543210,john@example.com\n" +
                    "102,Jane Smith,9123456789,jane@example.com\n" +
                    "103,David Lee,9988776655,david@example.com\n";

            File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadDir.exists()) downloadDir.mkdirs();

            File outFile = new File(downloadDir, "sample_students.csv");
            FileOutputStream out = new FileOutputStream(outFile);
            out.write(sampleData.getBytes());
            out.close();

            Toast.makeText(this, "Sample file saved in Downloads folder", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save sample file", Toast.LENGTH_SHORT).show();
        }
    }

}
