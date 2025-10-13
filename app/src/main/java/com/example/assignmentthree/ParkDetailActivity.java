package com.example.assignmentthree;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Volley Imports
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

// Picasso Import
import com.squareup.picasso.Picasso;

public class ParkDetailActivity extends AppCompatActivity {

    private static final String TAG = "ParkDetailActivity";

    private TextView parkNameTextView, addressTextView, hoursTextView,
            weatherTextView, ratingTextView, review1TextView, review2TextView,
            review3TextView, review4TextView, review5TextView;
    private ImageView parkImageView;

    private String currentPlaceId;
    private double parkLat = 0.0;
    private double parkLng = 0.0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_park_detail);

        initializeViews();
        loadParkData();
    }

    private void initializeViews() {
        parkNameTextView = findViewById(R.id.parkNameTextView);
        addressTextView = findViewById(R.id.addressTextView);
        hoursTextView = findViewById(R.id.hoursTextView);
        weatherTextView = findViewById(R.id.weatherTextView);
        ratingTextView = findViewById(R.id.ratingTextView);
        parkImageView = findViewById(R.id.parkImageView);

        //5 Reviews
        review1TextView = findViewById(R.id.review1TextView);
        review2TextView = findViewById(R.id.review2TextView);
        review3TextView = findViewById(R.id.review3TextView);
        review4TextView = findViewById(R.id.review4TextView);
        review5TextView = findViewById(R.id.review5TextView);
    }

    // Get PLACE_ID and initiate Details API call
    private void loadParkData() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            // Retrieve the PLACE_ID passed from MapActivity
            currentPlaceId = extras.getString("PLACE_ID");
            String parkName = extras.getString("PARK_NAME");

            if (currentPlaceId != null) {
                parkNameTextView.setText(parkName);
                fetchParkDetails(currentPlaceId);
                return;
            }
        }
        // If PLACE_ID is missing or null
        showSampleData("No park data received.");
    }

    // Fetch detailed park information using the Place ID
    private void fetchParkDetails(String placeId) {
        // Define ALL fields required for the assignment (address, hours, rating, location)
        String fields = "name,formatted_address,opening_hours,rating,user_ratings_total,reviews,geometry";

        String url = "https://maps.googleapis.com/maps/api/place/details/json?" +
                "place_id=" + placeId +
                "&fields=" + fields +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Details URL: " + url);

        JsonObjectRequest detailsRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getString("status").equals("OK")) {
                            JSONObject result = response.getJSONObject("result");
                            displayParkInfo(result);
                        } else {
                            showSampleData("Place Details API returned: " + response.getString("status"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Details JSON Parsing Error: " + e.getMessage());
                        showSampleData("Error processing park details.");
                    }
                },
                error -> {
                    Log.e(TAG, "Place Details API Error: " + error.toString());
                    showSampleData("Failed to load park details.");
                }
        );
        Volley.newRequestQueue(this).add(detailsRequest);
    }

    // Parse and display details, then trigger the next two network calls
    private void displayParkInfo(JSONObject result) throws JSONException {
        // Park Name (update just in case)
        parkNameTextView.setText(result.optString("name", "Name Not Available"));

        // Address
        addressTextView.setText(result.optString("formatted_address", "Address Not Available"));

        // Hours
        JSONObject openingHours = result.optJSONObject("opening_hours");
        if (openingHours != null) {
            // Get the first entry of the weekly schedule for display
            JSONArray weekdayText = openingHours.optJSONArray("weekday_text");
            if (weekdayText != null && weekdayText.length() > 0) {
                hoursTextView.setText(weekdayText.optString(0));
            } else {
                hoursTextView.setText("Operating hours not available");
            }
        } else {
            hoursTextView.setText("Operating hours not available");
        }

        // Rating and Reviews
        double rating = result.optDouble("rating", 0.0);
        int reviewCount = result.optInt("user_ratings_total", 0);

        if (rating > 0) {
            String ratingText = String.format("%.1f stars (%d reviews)", rating, reviewCount);
            ratingTextView.setText(ratingText);
        } else {
            ratingTextView.setText("No ratings available");
        }

        //Reviews
        JSONArray reviewsArray = result.optJSONArray("reviews");
        if (reviewsArray != null) {
            displayReviews(reviewsArray);
        } else {
            // If no reviews are available in the JSON, hide the header/views if needed
            Log.d(TAG, "No reviews found for this park.");
        }

        // Extract coordinates (CRITICAL for next steps)
        JSONObject location = result.getJSONObject("geometry").getJSONObject("location");
        parkLat = location.getDouble("lat");
        parkLng = location.getDouble("lng");

        // Trigger Next Network calls
        fetchWeatherData(parkLat, parkLng);
        fetchStreetViewImage(parkLat, parkLng);
    }

    // Load a sample data set if the API fails
    private void showSampleData(String message) {
        parkNameTextView.setText("Sample Park (Debug)");
        addressTextView.setText("123 Park Street, City, Country");
        hoursTextView.setText("9:00 AM - 6:00 PM");
        ratingTextView.setText("4.5 stars (120 reviews) - Sample");
        weatherTextView.setText("Weather: N/A"); // Clear/set placeholder

        // Load the placeholder image
        parkImageView.setImageResource(R.drawable.img_logo_main_park_locator);

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    // Fetch Weather Data
    private void fetchWeatherData(double lat, double lng) {
        // Construct the query string (lat,lng format)
        String locationQuery = lat + "," + lng;

        // Construct the URL using the current endpoint, API key from BuildConfig, and coordinates
        String url = "https://api.weatherapi.com/v1/" + "current.json?key=" +
                BuildConfig.WEATHER_API_KEY + "&q=" + locationQuery;

        Log.d(TAG, "Weather URL: " + url);

        JsonObjectRequest weatherRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        // The current weather data is typically under the "current" object
                        JSONObject current = response.getJSONObject("current");

                        // Extract temperature in Celsius
                        double tempC = current.getDouble("temp_c");

                        // Extract the condition description text
                        String condition = current.getJSONObject("condition").getString("text");

                        // Format and update the TextView
                        String weatherInfo = String.format("Current Weather: %.1f°C, %s", tempC, condition);
                        weatherTextView.setText(weatherInfo);

                        Log.d(TAG, "Weather fetched successfully: " + weatherInfo);
                    } catch (JSONException e) {
                        Log.e(TAG, "Weather JSON Parsing Error: " + e.getMessage());
                        weatherTextView.setText("Weather data unavailable (Parse Error)");
                    }
                },
                error -> {
                    Log.e(TAG, "Weather API Error: " + error.toString());
                    weatherTextView.setText("Failed to load weather data");
                }
        );
        // Add the request to the Volley queue
        Volley.newRequestQueue(this).add(weatherRequest);
    }

    // Fetch Street View Image (Uses Picasso)
    private void fetchStreetViewImage(double lat, double lng) {
        int width = 600;
        int height = 300;

        // Construct the URL for the Street View Static API
        String url = "https://maps.googleapis.com/maps/api/streetview?" +
                "size=" + width + "x" + height +
                "&location=" + lat + "," + lng +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Street View URL: " + url);

        // Use Picasso to asynchronously load the image into the ImageView
        // Placeholder and error image should be replaced with R.drawable.park_placeholder
        Picasso.get().load(url)
                .placeholder(R.drawable.img_logo_main_park_locator)
                .error(R.drawable.img_logo_main_park_locator)
                .into(parkImageView);
    }

    // New method to process and display up to 5 reviews
    private void displayReviews(JSONArray reviewsArray) throws JSONException {
        // Collect all review TextViews into an array for easy iteration
        TextView[] reviewTextViews = {
                review1TextView, review2TextView, review3TextView,
                review4TextView, review5TextView
        };

        // 1. Loop through the maximum number of reviews to display (5)
        for (int i = 0; i < reviewTextViews.length; i++) {
            TextView currentReviewView = reviewTextViews[i];

            // 2. Check if the reviews array has an entry at this index
            if (i < reviewsArray.length()) {
                JSONObject review = reviewsArray.getJSONObject(i);

                String author = review.optString("author_name", "Anonymous");
                String text = review.optString("text", "No review text available.");
                int rating = review.optInt("rating", -1); // Optional: if you want to display star rating

                // Format the review text: Author, Rating, and the content
                String reviewText = author;
                if (rating != -1) {
                    reviewText += String.format(" (%d/5 stars)", rating);
                }
                reviewText += ": " + text;

                currentReviewView.setText(reviewText);
                // Make the TextView visible since it has content
                currentReviewView.setVisibility(android.view.View.VISIBLE);
            } else {
                // If we run out of reviews, ensure the remaining TextViews are hidden
                currentReviewView.setVisibility(android.view.View.GONE);
            }
        }
    }
}
