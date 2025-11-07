package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton btnHikes = findViewById(R.id.btnHikes);
        MaterialButton btnUsers = findViewById(R.id.btnUsers);
        MaterialButton btnObservations = findViewById(R.id.btnObservations);

        btnHikes.setOnClickListener(v ->
                startActivity(new Intent(this, HikesActivity.class))
        );
        btnUsers.setOnClickListener(v ->
                startActivity(new Intent(this, UsersActivity.class))
        );
        btnObservations.setOnClickListener(v ->
                startActivity(new Intent(this, ObservationsActivity.class))
        );
    }
}