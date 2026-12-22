package com.example.ams;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ams.R;

public class Home extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Add click listeners for buttons
         Button btnComputer = findViewById(R.id.btnCo);
        Button btnINT = findViewById(R.id.btnIT);
        Button btnCivilE = findViewById(R.id.btnCivil);
        Button btnElectrical = findViewById(R.id.btnEE);
        Button btnElectronics = findViewById(R.id.btnENTC);
        Button btnMechanical = findViewById(R.id.btnMech);


        btnComputer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("ButtonClick", "Button clicked!");
                Toast.makeText(getApplicationContext(), "Button Clicked", Toast.LENGTH_SHORT).show();

                Intent i = new Intent(getApplicationContext(), ComputerEngineering.class);
                startActivity(i);
            }
        });


        btnINT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), InformationTechnology.class);
                startActivity(i);
            }
        });
        btnCivilE.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), CivilEngineering.class);
                startActivity(i);
            }
        });
        btnElectrical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ElectricalEngineering.class);
                startActivity(i);
            }
        });
        btnElectronics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ElectronicsandTelecommunicationEngineering.class);
                startActivity(i);
            }
        });
        btnMechanical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), MechanicalEngineering.class);
                startActivity(i);
            }
        });
    }

    private void navigateToBranch(String branch) {
        // Navigate to a new activity or display a message
        // Example: Display the selected branch in a Toast
        Toast.makeText(this, "Selected: " + branch, Toast.LENGTH_SHORT).show();
    }
}
