package com.example.assignmentthree;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    // Launcher to handle the result from the Places Autocomplete search activity
    private final ActivityResultLauncher<Intent> searchResultLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                Place place = Autocomplete.getPlaceFromIntent(data);
                                Log.d(TAG, "Place selected: " + place.getName());

                                // Handle the selected destination (place marker, move camera)
                                onDestinationSelected(place);
                            }
                        } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                            Log.d(TAG, "Autocomplete search cancelled.");
                        } else {
                            Log.e(TAG, "Autocomplete failed with code: " + result.getResultCode());
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        Log.d(TAG, "onCreate: Activity created.");

        // 1. Initialize Location and Places Services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize the Places SDK using the key from BuildConfig
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), BuildConfig.GOOGLE_MAPS_API_KEY);
        }

        // 2. Load the Map Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "onCreate: Error! MapFragment not found!");
            Toast.makeText(this, "Map Error: Fragment missing.", Toast.LENGTH_SHORT).show();
        }

        // 3. Link the Search Functionality (Assuming your XML has an element with ID 'search_input')
        // Replace R.id.search_input with the actual ID of your search view element.
        findViewById(R.id.searchEditText).setOnClickListener(v -> startPlaceSearch());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        Log.d(TAG, "onMapReady: Map is ready. Checking permissions.");

        // Start the permission check flow
        checkLocationPermission();
    }

    /*
     * LOCATION PERMISSION AND RETRIEVAL LOGIC
     */
    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "Location permission denied. Using default map location.", Toast.LENGTH_LONG).show();
                // Default location if permission is denied
                LatLng defaultLocation = new LatLng(-37.7870, 175.2793);
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f));
            }
        }
    }

    private void enableMyLocation() throws SecurityException {
        if (mMap == null) return;

        mMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                        // Center map on user location
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));

                        // Add the required permanent user marker (blue marker is default)
                        mMap.addMarker(new MarkerOptions()
                                .position(currentLatLng)
                                .title("Your Current Location"));
                    } else {
                        Toast.makeText(this, "Could not find current location.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to get location: " + e.getMessage()));
    }


    /*
     * PLACES AUTOCOMPLETE SEARCH LOGIC
     */
    private void startPlaceSearch() {
        // Define the fields to retrieve (Name, Lat/Lng, Address are essential)
        List<Place.Field> fields = Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS);

        // Build the Autocomplete Intent
        Intent intent = new Autocomplete.IntentBuilder(
                AutocompleteActivityMode.OVERLAY, fields)
                .setCountry("NZ") // Optional: Restrict search to New Zealand
                .build(this);

        searchResultLauncher.launch(intent);
    }

    /**
     * Called when a destination is successfully selected via the search bar.
     */
    private void onDestinationSelected(Place place) {
        LatLng destinationLatLng = place.getLatLng();
        if (destinationLatLng == null) return;

        // Clear the map of previous search results (but keep the user's location marker)
        // Note: For simplicity, this clears ALL markers. You might need to refine this
        // if you want multiple fixed markers. For now, this is sufficient.
        mMap.clear();

        // Place a RED marker for the destination (as required by the assignment)
        mMap.addMarker(new MarkerOptions()
                .position(destinationLatLng)
                .title("Destination: " + place.getName())
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        // Move the camera to the destination
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 15f));

        // *** NEXT CRITICAL STEP *** //
        // Now that you have the destination, you must find the 10 nearest parks.
        findNearbyParks(destinationLatLng);
    }

    /**
     * Stub for the next major implementation step: finding parks using Google Places Search API.
     */
    private void findNearbyParks(LatLng center) {
        Log.d(TAG, "Starting search for nearby parks near: " + center.toString());

        // Define search parameters
        String locationString = center.latitude + "," + center.longitude;
        int radius = 5000; // Search within 5km

        // Construct the full URL using BuildConfig for the API Key
        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                "location=" + locationString +
                "&radius=" + radius +
                "&type=park" +
                "&key=" + BuildConfig.GOOGLE_MAPS_API_KEY;

        Log.d(TAG, "Places Search URL: " + url);

        JsonObjectRequest parksRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    Log.d(TAG, "Nearby Search Success. Parsing parks.");
                    parseAndDisplayParks(response);
                },
                error -> {
                    Log.e(TAG, "Nearby Search Error: " + error.toString());
                    Toast.makeText(this, "Failed to load parks: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );

        // Add the request to the RequestQueue
        Volley.newRequestQueue(this).add(parksRequest);
    }

    private void parseAndDisplayParks(JSONObject response) {
        try {
            // The results are usually in a JSON Array named "results"
            if (response.getString("status").equals("OK")) {
                JSONArray results = response.getJSONArray("results");

                int parksCount = 0;
                // Iterate and display a maximum of 10 parks
                for (int i = 0; i < results.length() && parksCount < 10; i++) {
                    JSONObject park = results.getJSONObject(i);

                    // Extract Name and Location
                    String name = park.getString("name");
                    JSONObject location = park.getJSONObject("geometry").getJSONObject("location");
                    double lat = location.getDouble("lat");
                    double lng = location.getDouble("lng");
                    String placeId = park.getString("place_id"); // Crucial for getting details later

                    LatLng parkLatLng = new LatLng(lat, lng);

                    // Place a GREEN marker (HUE_GREEN is the required color)
                    Marker parkMarker = mMap.addMarker(new MarkerOptions()
                            .position(parkLatLng)
                            .title(name)
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

                    // Store the Place ID with the marker for use in DetailActivity
                    parkMarker.setTag(placeId);

                    Log.d(TAG, "Park found: " + name);
                    parksCount++;
                }
                Toast.makeText(this, "Found and displayed " + parksCount + " nearby parks.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Google Places API returned status: " + response.getString("status"), Toast.LENGTH_LONG).show();
            }
        } catch (JSONException e) {
            Log.e(TAG, "JSON Parsing Error: " + e.getMessage());
            Toast.makeText(this, "Error parsing park data.", Toast.LENGTH_LONG).show();
        }

        // Set a listener for when a green park marker is clicked
        mMap.setOnMarkerClickListener(marker -> {
            // Check if the clicked marker is a park (green marker)
            if (marker.getTag() != null) {
                // This is a park marker, start the DetailActivity
                String placeId = (String) marker.getTag();
                String parkName = marker.getTitle();
                startDetailActivity(placeId, parkName);
                return true; // Consume the event
            }
            return false; // Let the default behavior occur (show info window)
        });
    }

    // NOTE: You must create the DetailActivity.java file!
    private void startDetailActivity(String placeId, String parkName) {
        Intent intent = new Intent(MapActivity.this, ParkDetailActivity.class);
        // Pass the Place ID and Name to the DetailActivity
        intent.putExtra("PLACE_ID", placeId);
        intent.putExtra("PARK_NAME", parkName);
        startActivity(intent);
    }
}