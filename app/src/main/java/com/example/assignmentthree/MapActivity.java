package com.example.assignmentthree;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Temporary message to confirm it's working
        Toast.makeText(this, "MapActivity loaded!", Toast.LENGTH_SHORT).show();
    }
}