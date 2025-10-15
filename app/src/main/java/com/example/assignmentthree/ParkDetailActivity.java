package com.example.assignmentthree;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

/**
 * Displays detailed information about a specific park, including its address,
 * hours, rating, reviews, current weather, and a Street View image.
 */
public class ParkDetailActivity extends AppCompatActivity {

    private static final String TAG = "ParkDetailActivity";

    // UI elements for displaying park information.
    private TextView parkNameTextView, addressTextView, hoursTextView,
            weatherTextView, ratingTextView;
    private RatingBar parkRatingBar;
    private ImageView parkImageView;
    private TextView[] reviewTextViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_park_detail);

        initializeViews();
        loadInitialData();
    }

    /**
     * Binds the activity's variables to the views defined in the XML layout.
     */
    private void initializeViews() {
        parkNameTextView = findViewById(R.id.parkNameTextView);
        addressTextView = findViewById(R.id.addressTextView);
        hoursTextView = findViewById(R.id.hoursTextView);
        weatherTextView = findViewById(R.id.weatherTextView);
        ratingTextView = findViewById(R.id.ratingTextView);
        parkRatingBar = findViewById(R.id.parkRatingBar);
        parkImageView = findViewById(R.id.parkImageView);

        // Group the review TextViews into an array for easier access.
        reviewTextViews = new TextView[]{
                findViewById(R.id.review1TextView),
                findViewById(R.id.review2TextView),
                findViewById(R.id.review3TextView),
                findViewById(R.id.review4TextView),
                findViewById(R.id.review5TextView)
        };
    }

    /**
     * Retrieves the Place ID from the intent that started this activity
     * and initiates the process of fetching the park's details.
     */
    private void loadInitialData() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String placeId = extras.getString("PLACE_ID");
            String parkName = extras.getString("PARK_NAME");

            if (placeId != null) {
                // Set the park name immediately while the rest of the data loads.
                parkNameTextView.setText(parkName);
                // Begin the network request for all other details.
                fetchParkDetails(placeId);
                return;
            }
        }
        // If no Place ID was passed, show an error message.
        Toast.makeText(this, "Error: No park data received.", Toast.LENGTH_LONG).show();
    }

    // --- NETWORK REQUESTS AND DATA HANDLING ---

    /**
     * Fetches detailed information for a place using its unique Place ID.
     * This is the primary data source for this screen.
     * @param placeId The Google Place ID of the park.
     */
    private void fetchParkDetails(String placeId) {
        // Specify all the data fields required for the assignment.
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
                        if (Objects.equals(response.getString("status"), "OK")) {
                            JSONObject result = response.getJSONObject("result");
                            // If the request is successful, parse and display the data.
                            displayAllParkInfo(result);
                        } else {
                            Toast.makeText(this, "Place Details API returned: " + response.getString("status"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Details JSON Parsing Error: " + e.getMessage());
                        Toast.makeText(this, "Error processing park details.", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Place Details API Error: " + error.toString());
                    Toast.makeText(this, "Failed to load park details.", Toast.LENGTH_LONG).show();
                }
        );
        Volley.newRequestQueue(this).add(detailsRequest);
    }

    /**
     * Fetches the current weather for a given latitude and longitude from the WeatherAPI.
     * @param lat The latitude of the park.
     * @param lng The longitude of the park.
     */
    private void fetchWeatherData(double lat, double lng) {
        String locationQuery = lat + "," + lng;
        String url = "https://api.weatherapi.com/v1/" + "current.json?key=" +
                BuildConfig.WEATHER_API_KEY + "&q=" + locationQuery;

        Log.d(TAG, "Weather URL: " + url);

        JsonObjectRequest weatherRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject current = response.getJSONObject("current");
                        double tempC = current.getDouble("temp_c");
                        String condition = current.getJSONObject("condition").getString("text");
                        String iconUrl = current.getJSONObject("condition").getString("icon");

                        // Create a WeatherData object to hold the parsed data.
                        WeatherData weather = new WeatherData(tempC, condition, iconUrl);
                        // Update the UI with the new data object.
                        displayWeatherData(weather);

                    } catch (JSONException e) {
                        Log.e(TAG, "Weather JSON Parsing Error: " + e.getMessage());
                        weatherTextView.setText("Weather data unavailable.");
                    }
                },
                error -> {
                    Log.e(TAG, "Weather API Error: " + error.toString());
                    weatherTextView.setText("Failed to load weather data.");
                }
        );
        Volley.newRequestQueue(this).add(weatherRequest);
    }

    /**
     * Constructs a URL for the Google Street View Static API and uses the Picasso
     * library to load the image into the park's ImageView.
     * @param lat The latitude of the park.
     * @param lng The longitude of the park.
     */
    private void fetchStreetViewImage(double lat, double lng) {
        int width = 800;
        int height = 400;

        String url = "https://maps.googleapis.com/maps/api/streetview?" +
                "size=" + width + "x" + height +
                "&location=" + lat + "," + lng +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Street View URL: " + url);

        // Use Picasso to asynchronously load the image.
        // It will show a placeholder while loading and an error image if it fails.
        Picasso.get().load(url)
                .placeholder(R.drawable.img_logo_main_park_locator) // Image shown while loading
                .error(R.drawable.img_logo_main_park_locator)       // Image shown on error
                .into(parkImageView);
    }

    // --- UI DISPLAY LOGIC ---

    /**
     * The main method for populating all UI elements from the parsed JSON object.
     * It also triggers the subsequent network calls for weather and the image.
     * @param result The "result" JSONObject from the Place Details API response.
     */
    private void displayAllParkInfo(JSONObject result) throws JSONException {
        // Update basic text views.
        parkNameTextView.setText(result.optString("name", "Name Not Available"));
        addressTextView.setText(result.optString("formatted_address", "Address Not Available"));

        // Display opening hours if available.
        JSONObject openingHours = result.optJSONObject("opening_hours");
        if (openingHours != null && openingHours.has("weekday_text")) {
            JSONArray weekdayText = openingHours.optJSONArray("weekday_text");
            if (weekdayText != null && weekdayText.length() > 0) {
                // This is a simplification; for a real app, you'd find the current day.
                hoursTextView.setText(String.join("\n", weekdayText.toString().replace("\"", "").split(",")));
            }
        } else {
            hoursTextView.setText("Operating hours not available");
        }

        // Display rating information.
        double rating = result.optDouble("rating", 0.0);
        int reviewCount = result.optInt("user_ratings_total", 0);
        if (rating > 0) {
            parkRatingBar.setRating((float) rating);
            String ratingText = String.format("%.1f stars (%d reviews)", rating, reviewCount);
            ratingTextView.setText(ratingText);
        } else {
            ratingTextView.setText("No ratings available");
        }

        // Display up to 5 user reviews.
        JSONArray reviewsArray = result.optJSONArray("reviews");
        if (reviewsArray != null) {
            displayReviews(reviewsArray);
        }

        // Extract coordinates to use for weather and Street View requests.
        JSONObject location = result.getJSONObject("geometry").getJSONObject("location");
        double parkLat = location.getDouble("lat");
        double parkLng = location.getDouble("lng");

        // Now that we have coordinates, trigger the final two network calls.
        fetchWeatherData(parkLat, parkLng);
        fetchStreetViewImage(parkLat, parkLng);
    }

    /**
     * Populates the weather TextView using a formatted string from a WeatherData object.
     * @param weather The WeatherData object containing parsed weather info.
     */
    private void displayWeatherData(WeatherData weather) {
        weatherTextView.setText(weather.getFormattedWeather());
    }

    /**
     * Iterates through the reviews from the API and populates the dedicated TextViews.
     * Hides any TextViews that are not needed.
     * @param reviewsArray The JSONArray of review objects from the API.
     */
    private void displayReviews(JSONArray reviewsArray) throws JSONException {
        // Loop through the 5 TextViews reserved for reviews.
        for (int i = 0; i < reviewTextViews.length; i++) {
            TextView currentReviewView = reviewTextViews[i];

            // Check if the API provided enough reviews to populate this view.
            if (i < reviewsArray.length()) {
                JSONObject review = reviewsArray.getJSONObject(i);
                String author = review.optString("author_name", "Anonymous");
                String text = review.optString("text", "").trim();

                // Format the review and set it, then make the view visible.
                String reviewText = String.format("\"%s\" - %s", text, author);
                currentReviewView.setText(reviewText);
                currentReviewView.setVisibility(View.VISIBLE);
            } else {
                // If there are no more reviews, hide the leftover TextViews.
                currentReviewView.setVisibility(View.GONE);
            }
        }
    }
}
