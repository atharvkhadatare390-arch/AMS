package com.example.ams;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Random;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etIdentifier, etOtp, etNewPassword;
    private Button btnSendOtp, btnVerifyOtp, btnChangePassword;
    private TextView tvOtpSent;
    private DatabaseHelper db;
    private String generatedOtp;
   private String registeredMobile;
    private String userIdentifier;

    private static final int SMS_PERMISSION_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        db = new DatabaseHelper(this);

        etIdentifier = findViewById(R.id.etUsername);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        tvOtpSent = findViewById(R.id.tvOtpSent);

        etNewPassword.setVisibility(View.GONE);
        btnChangePassword.setVisibility(View.GONE);

        btnSendOtp.setOnClickListener(v -> {
            userIdentifier = etIdentifier.getText().toString().trim();

            if (userIdentifier.isEmpty()) {
                etIdentifier.setError("Enter username/email/mobile number");
                return;
            }

            registeredMobile = db.getMobileByAny(userIdentifier);

            if (registeredMobile != null) {
                generatedOtp = String.format("%06d", new Random().nextInt(999999));

                // Check and request permission
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    sendOtpSms(registeredMobile, generatedOtp);
                } else {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
                }

            } else {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            }
        });

        btnVerifyOtp.setOnClickListener(v -> {
            String enteredOtp = etOtp.getText().toString().trim();

            if (enteredOtp.equals(generatedOtp)) {
                Toast.makeText(this, "OTP verified. Enter new password.", Toast.LENGTH_SHORT).show();
                etNewPassword.setVisibility(View.VISIBLE);
                btnChangePassword.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Incorrect OTP", Toast.LENGTH_SHORT).show();
            }
        });

        btnChangePassword.setOnClickListener(v -> {
            String newPassword = etNewPassword.getText().toString().trim();

            if (newPassword.length() < 8 || !Character.isUpperCase(newPassword.charAt(0))) {
                etNewPassword.setError("Start with uppercase, min 8 characters, include number & symbol");
                return;
            }

            boolean updated = db.updatePasswordByMobile(registeredMobile, newPassword);

            if (updated) {
                Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendOtpSms(String mobile, String otp) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(mobile, null, "Your OTP is: " + otp, null, null);
            tvOtpSent.setText("OTP sent to " + mobile);
            Toast.makeText(this, "OTP sent successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Retry sending the OTP
                if (registeredMobile != null && generatedOtp != null) {
                    sendOtpSms(registeredMobile, generatedOtp);
                }
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
