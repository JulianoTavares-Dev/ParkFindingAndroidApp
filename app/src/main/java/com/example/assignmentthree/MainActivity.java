package com.example.assignmentthree;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * The entry point of the application. Displays a splash screen with a logo
 * and a "Start" button to navigate to the main map screen.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Find the start button in the layout.
        AppCompatButton startButton = findViewById(R.id.startButton);

        // Set a listener to handle clicks on the start button.
        startButton.setOnClickListener(v -> {
            // When the button is clicked, create an intent to open the MapActivity.
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            startActivity(intent);
        });
    }
}

