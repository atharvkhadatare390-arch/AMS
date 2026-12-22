package com.example.ams;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ComputerEngineering extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_computer_engineering);

        // Initialize Buttons
        Button btnFirstYear = findViewById(R.id.btnFirstYear);
        Button btnSecondYear = findViewById(R.id.btnSecondYear);
        Button btnThirdYear = findViewById(R.id.btnThirdYear);

        // Set Click Listeners
        btnFirstYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for First Year
                Intent intent = new Intent(ComputerEngineering.this, FirstSemCo.class);
                startActivity(intent);
                Toast.makeText(ComputerEngineering.this, "First Semester clicked", Toast.LENGTH_SHORT).show();
            }
        });

        btnSecondYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for Second Year
                Intent intent = new Intent(ComputerEngineering.this, SecondYearCo.class);
                startActivity(intent);
            }
        });

        btnThirdYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent for Third Year
                Intent intent = new Intent(ComputerEngineering.this, ThirdYearCo.class);
                startActivity(intent);
            }
        });
    }
}
