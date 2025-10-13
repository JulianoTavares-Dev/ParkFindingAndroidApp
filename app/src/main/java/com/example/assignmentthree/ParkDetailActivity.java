package com.example.assignmentthree;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ParkDetailActivity extends AppCompatActivity {

    private TextView parkNameTextView, addressTextView, hoursTextView,
            weatherTextView, ratingTextView;
    private ImageView parkImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_park_detail);

        initializeViews();
        loadParkData();
        fetchWeatherData();
        fetchStreetViewImage();
    }

    private void initializeViews() {
        parkNameTextView = findViewById(R.id.parkNameTextView);
        addressTextView = findViewById(R.id.addressTextView);
        hoursTextView = findViewById(R.id.hoursTextView);
        weatherTextView = findViewById(R.id.weatherTextView);
        ratingTextView = findViewById(R.id.ratingTextView);
        parkImageView = findViewById(R.id.parkImageView);
    }

    private void loadParkData() {
        // Get park data from intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            Park park = (Park) extras.getSerializable("park");
            if (park != null) {
                displayParkInfo(park);
            } else {
                // If no park data, show sample data for testing
                showSampleData();
            }
        } else {
            // If no extras, show sample data for testing
            showSampleData();
        }
    }

    private void displayParkInfo(Park park) {
        parkNameTextView.setText(park.getName());
        addressTextView.setText(park.getAddress());

        // Handle optional fields
        if (park.getOpeningHours() != null && !park.getOpeningHours().isEmpty()) {
            hoursTextView.setText(park.getOpeningHours());
        } else {
            hoursTextView.setText("Operating hours not available");
        }

        if (park.getRating() > 0) {
            String ratingText = String.format("%.1f stars (%d reviews)",
                    park.getRating(), park.getReviewCount());
            ratingTextView.setText(ratingText);
        } else {
            ratingTextView.setText("No ratings available");
        }
    }

    private void showSampleData() {
        // Show sample data for testing when no real park data is available
        parkNameTextView.setText("Sample Park");
        addressTextView.setText("123 Park Street, City, Country");
        hoursTextView.setText("9:00 AM - 6:00 PM");
        ratingTextView.setText("4.5 stars (120 reviews)");

        Toast.makeText(this, "Showing sample data - no park data received", Toast.LENGTH_LONG).show();
    }

    private void fetchWeatherData() {
        // Temporary implementation - we'll replace this with real API call
        String tempWeather = "Temperature: 15.5°C, Sunny";
        weatherTextView.setText(tempWeather);

        // TODO: Implement actual weather API call using Volley
    }

    private void fetchStreetViewImage() {
        // Temporary implementation - we'll replace this later
        // Using the app logo as placeholder for now
        parkImageView.setImageResource(R.drawable.img_logo_main_park_locator);

        // TODO: Implement Google Street View image loading
    }
}
