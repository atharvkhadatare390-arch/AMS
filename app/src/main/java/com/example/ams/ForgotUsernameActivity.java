package com.example.ams;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Random;

public class ForgotUsernameActivity extends AppCompatActivity {

    EditText etIdentifier, etOtp, etUsernameRecovered;
    Button btnSendOtp, btnVerifyOtp;
    TextView tvOtpSent;
    DatabaseHelper db;
    String generatedOtp;
    String registeredMobile;
    String userIdentifier;

    private static final int SMS_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_username);

        db = new DatabaseHelper(this);

        etIdentifier = findViewById(R.id.etIdentifier);
        etOtp = findViewById(R.id.etOtp);
        etUsernameRecovered = findViewById(R.id.etUsernameRecovered);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        tvOtpSent = findViewById(R.id.tvOtpSent);

        etUsernameRecovered.setVisibility(View.GONE);

        btnSendOtp.setOnClickListener(v -> {
            userIdentifier = etIdentifier.getText().toString().trim();

            if (userIdentifier.isEmpty()) {
                etIdentifier.setError("Enter username/email/mobile number");
                return;
            }

            registeredMobile = db.getMobileByAny1(userIdentifier);

            if (registeredMobile != null) {
                generatedOtp = String.format("%06d", new Random().nextInt(999999));

                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                        == PackageManager.PERMISSION_GRANTED) {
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
                Toast.makeText(this, "OTP verified!", Toast.LENGTH_SHORT).show();
                etUsernameRecovered.setVisibility(View.VISIBLE);
                String username = db.getUsernameByIdentifier(userIdentifier);
                etUsernameRecovered.setText(username);
            } else {
                Toast.makeText(this, "Incorrect OTP", Toast.LENGTH_SHORT).show();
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
                if (registeredMobile != null && generatedOtp != null) {
                    sendOtpSms(registeredMobile, generatedOtp);
                }
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
