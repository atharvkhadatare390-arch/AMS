package com.example.ams;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ElectronicsandTelecommunicationEngineering extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_electronicsand_telecommunication_engineering);

        // Initialize Buttons
        Button btnFirstYear = findViewById(R.id.btnFirstYear);
        Button btnSecondYear = findViewById(R.id.btnSecondYear);
        Button btnThirdYear = findViewById(R.id.btnThirdYear);

        // Set Click Listeners
        btnFirstYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for First Year
                Intent intent = new Intent(ElectronicsandTelecommunicationEngineering.this, FirstYearENTC.class);
                startActivity(intent);
                Toast.makeText(ElectronicsandTelecommunicationEngineering.this, "First Semester clicked", Toast.LENGTH_SHORT).show();
            }
        });

        btnSecondYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for Second Year
                Intent intent = new Intent(ElectronicsandTelecommunicationEngineering.this, SecondYearENTC.class);
                startActivity(intent);
            }
        });

        btnThirdYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for Third Year
                Intent intent = new Intent(ElectronicsandTelecommunicationEngineering.this, ThirdYearENTC.class);
                startActivity(intent);
            }
        });
    }
}