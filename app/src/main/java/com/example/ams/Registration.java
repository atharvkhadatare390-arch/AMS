package com.example.ams;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.mindrot.jbcrypt.BCrypt;

public class Registration extends AppCompatActivity {

    EditText etName, etUsername, etPassword, etRetypePassword, etMobile, etEmail;
    Button btnRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);
    }

    public void onRegister(View v) {
        etName = findViewById(R.id.nameEditText);
        etUsername = findViewById(R.id.usernameEditText);
        etPassword = findViewById(R.id.editTextNumberPassword);
        etRetypePassword = findViewById(R.id.retypePasswordEditText);
        etMobile = findViewById(R.id.mobileNoEditText);
        etEmail = findViewById(R.id.emailEditText);
        btnRegister = findViewById(R.id.registerButton);
        db = new DatabaseHelper(this);

        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String retypePassword = etRetypePassword.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || retypePassword.isEmpty() || mobile.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password
        String passwordPattern = "^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[@#$%^&+=!])([A-Z])[A-Za-z\\d@#$%^&+=!]{7,}$";
        if (!password.matches(passwordPattern)) {
            Toast.makeText(this, "Password must start with a capital letter, include letters, numbers, and special characters, and be at least 8 characters long.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!password.equals(retypePassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.isUserExists(username)) {
            Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        boolean inserted = db.insertData(name, username, hashedPassword, mobile, email);
        if (inserted) {
            Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
        }
    }
}
