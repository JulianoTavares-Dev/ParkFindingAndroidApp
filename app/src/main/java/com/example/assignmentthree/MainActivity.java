package com.example.assignmentthree;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * mainActivity serves as the entry pointt of the app
 * displays a splash screen with a logo and  button to start the main map screen
 */
public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // sets the ui layout from XML
        setContentView(R.layout.activity_main);

        // Gets a reference to the start button from the layout
        AppCompatButton startButton = findViewById(R.id.startButton);

        // Set a click listener for the start button
        startButton.setOnClickListener(v -> {
            // Create an Intent to navigate from MainActivity to MapActivity
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            // Launch the MapActivity
            startActivity(intent);
        });

    }


}




