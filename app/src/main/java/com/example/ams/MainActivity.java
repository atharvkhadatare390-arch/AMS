package com.example.ams;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etLoginUsername, etLoginPassword;
    Button btnLogin, btnNewUser, btnForgotPassword,btnForgotUsername;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        etLoginUsername = findViewById(R.id.usernameEditText1);
        etLoginPassword = findViewById(R.id.passwordEditText1);
        btnLogin = findViewById(R.id.loginButton);
        btnNewUser = findViewById(R.id.newUserButton);
        btnForgotPassword = findViewById(R.id.ForgotUserButton);
        btnForgotUsername=findViewById(R.id.ForgotUsernameButton);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = etLoginUsername.getText().toString();
                String password = etLoginPassword.getText().toString();

                // Define password pattern
                String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@#$%^&+=!]).{6,}$";

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if password meets the pattern requirement
                if (!password.matches(passwordPattern)) {
                    Toast.makeText(MainActivity.this, "Password must contain letters, numbers, special characters and be at least 6 characters long", Toast.LENGTH_LONG).show();
                    return;
                }

                // Verify user credentials with database
                boolean isUserValid = db.checkUser(username, password);

                if (isUserValid) {
                    Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(getApplicationContext(), Home.class));
                    finish(); // Optional: Close the login activity after successful login
                } else {
                    Toast.makeText(MainActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                }
            }
        });


        btnNewUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), Registration.class));
            }
        });
        btnForgotUsername.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ForgotUsernameActivity.class));
            }
        });
        btnForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class));
            }
        });

        etLoginPassword.setOnTouchListener(new View.OnTouchListener() {
            boolean isPasswordVisible = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int DRAWABLE_END = 2; // Index for right drawable
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (event.getRawX() >= (etLoginPassword.getRight() - etLoginPassword.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {

                        if (isPasswordVisible) {
                            // Hide password
                            etLoginPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                            etLoginPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility_off, 0);
                        } else {
                            // Show password
                            etLoginPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                            etLoginPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0);
                        }

                        isPasswordVisible = !isPasswordVisible;
                        etLoginPassword.setSelection(etLoginPassword.getText().length()); // Keep cursor at end
                        return true;
                    }
                }
                return false;
            }
        });

    }

}